/*
 * Copyright 2003-2006 ControlTier Software, Inc. (http://www.controltier.com)
 * All Rights Reserved.
 *
 * Licensed under the Open Software License, Version 2.1 (the "License"); you may
 * not use this file except in compliance with the License. You may obtain
 * a copy of the License at:
 *
 * http://www.controltier.com/OSL21.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES, either express or implied.
 * See the License for the specific language governing
 * permissions and limitations under the License.
 *
 * More information on this software can be found at: http://open.controltier.com
 *
 */

/*
 * QueryService.java
 * 
 * User: greg
 * Created: Jun 3, 2005 12:58:51 PM
 * $Id: QueryService.java 7989 2008-03-26 23:30:52Z gschueler $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.datatypes.xsd.XSDDatatype;
import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.DepoQuery;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.Format;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * QueryService is the simple service facade for creating Query instances.  It can construct
 * Queries either from a Jena Model representing the query, or from a java Map.
 * Each key in the map is a String containing a name for the restriction property, the type of the
 * restriction value, and the operators for comparison, in this form:<bR>
 * <code>XYZname</code>, where X is the equality operator, either <code>=</code> (equals) or <code>!</code> (not equals),
 * Z is a character representing the data type: T for text, R for resource, D for date, and E for another set of entity
 * restrictions.
 * Y is the comparison operator, one of <code>= ~ - &lt; &gt;</code>, which are equals, pattern match, reverse, less-than,
 * and greater-than.  Only some operators are valid for each particular data type. T (text) can use <code>=</code> and
 * <code>~</code>, R can use <code>=</code> and <code>-</code>, D can use <code>=</code>, <code>&lt;</code> and <code>&gt;</code>,
 * and E can use the same as R.
 * <br>
 * The restriction names are as follows:<br>
 * <ul><li>Text
 *  <ul><li>label</li> <li>description</li> <li>resource-tag</li> <li>referrer-tag</li> <li>last-author</li>
 *  <li>last-comment</li> <li>original-author</li> </ul>
 * </li>
 * <li>Date
 *  <ul><li>last-modified</li> <li>creation-date</li></ul>
 * </li>
 * <li>Resource
 *  <ul><li>type</li> <li>order</li> <li>resources</li> <li>depends-on</li> <li>deployments</li> <li>nodes</li> <li>settings</li>
 *  <li>packages</li> <li>assemblies</li> <li>statistics</li>
 * </ul>
 * </li>
 * <li>Entity relation
 *  <ul><li>type</li> <li>order</li> <li>resources</li> <li>depends-on</li> <li>deployments</li> <li>nodes</li> <li>settings</li>
 *  <li>packages</li> <li>assemblies</li> <li>statistics</li>
 * <li>
 * </ul>
 * </li>
 *
 * </ul>
 *
 * The values in the Map may be either Collections or arrays containing multiple values, or a single value.  The value type
 * depends on the type of the restriction:
 * Text: String, Date: {@link Date}, Long (milliseconds), or String ("yyyyMMddHHmmss"),
 * Resource: a Jena Resource, Entity relation: a Map containing another set of restrictions.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class QueryService {
    public static Logger logger = Logger.getLogger(QueryService.class);

    static QueryMakerFactory factory;

    /** get the QueryMaker for the default type: entity Resource */
    public static QueryMaker getQueryMaker() {
        return getQueryMakerFactory().instance(Types.Resource);
    }

    /** get the QueryMaker for queries for Entities */
    public static QueryMaker getEntityQueryMaker() {
        return getQueryMakerFactory().instance(Types.Resource);
    }
    public static void setQueryMakerFactory(QueryMakerFactory factory){
        QueryService.factory=factory;
    }
    private  static QueryMakerFactory getQueryMakerFactory(){
        if(null==factory){
            factory = new DefaultQueryMakerFactory();
        }
        return factory;
    }

    /**
     * Create a query using the default QueryMaker and the input Model restrictions.
     * @param input
     * @return
     * @throws InvalidQueryException
     */
    public static Query getQuery(Model input) throws InvalidQueryException {
        return getQueryMaker().forRestrictions(makeRestrictions(input));
    }
    /**
     * Create a query using the default QueryMaker and the input Map restrictions.
     * @param input
     * @return
     * @throws InvalidQueryException
     */
    public static Query getQuery(Map input) throws InvalidQueryException {
        return getQueryMaker().forRestrictions(makeRestrictions(input));
    }


    /**
     * Construct the query restrictions from RDF input.
     * @param input
     * @return
     * @throws InvalidQueryException
     */
    public static Collection makeRestrictions(Model input) throws InvalidQueryException {
        //construct restrictions from a model containing a Query.

        ResIterator rei = input.listSubjectsWithProperty(RDF.type, DepoQuery.Query);
        Resource qres;
        if(rei.hasNext()){
            qres = rei.nextResource();
        }else{
            throw new InvalidQueryException("No Query resource found in the input model");
        }
        rei.close();
        return subRestrictions(input, qres);

    }
    /**
     * Query was not formulated correctly.
     */
    public static class InvalidQueryException extends Exception{
        public InvalidQueryException() {
            super();
        }

        public InvalidQueryException(String s) {
            super(s);
        }

        public InvalidQueryException(String s, Throwable throwable) {
            super(s, throwable);
        }

        public InvalidQueryException(Throwable throwable) {
            super(throwable);
        }
    }
    private static Collection subRestrictions(Model input, Resource source) throws InvalidQueryException{
        ArrayList rs = new ArrayList();

        for (NodeIterator nei = input.listObjectsOfProperty(source,DepoQuery.restriction); nei.hasNext();) {
            RDFNode n = nei.nextNode();

            if(!n.canAs(Resource.class)){
                continue;
            }
            Resource rest = (Resource) n.as(Resource.class);
            if(rest.hasProperty(RDF.type,DepoQuery.RelationRestriction)){
                //relation
                Resource rp = rest.getRequiredProperty(DepoQuery.restriction_property).getResource();
                Property p = input.getProperty(rp.getURI());
                boolean reversed = rest.hasProperty(DepoQuery.restriction_reverse, true);
                RelationshipRestriction rel = RestrictionFactory.createRelationshipRestriction(p,
                                                                             reversed,
                                                                             subRestrictions(input, rest));
                if(rest.hasProperty(RDFS.label)){
                    rel.setKey(rest.getProperty(RDFS.label).getString());
                }
                rs.add(rel);
            }else if(rest.hasProperty(RDF.type,DepoQuery.Restriction)){
                Resource rp = rest.getRequiredProperty(DepoQuery.restriction_property).getResource();
                Property p = input.getProperty(rp.getURI());
                RDFNode nd = rest.getRequiredProperty(DepoQuery.restriction_value).getObject();

                boolean negated = rest.hasProperty(DepoQuery.restriction_negate, true);

                if(nd.canAs(Resource.class)){
                    //resource property
                    Resource r = (Resource) nd.as(Resource.class);
                    boolean reversed = rest.hasProperty(DepoQuery.restriction_reverse, true);
                    rs.add(RestrictionFactory.createResourceRestriction(p, r, negated, reversed));
                }else if(nd.canAs(Literal.class)){
                    Literal l = (Literal) nd.as(Literal.class);
                    if ( null==l.getDatatype()||l.getDatatype().equals(XSDDatatype.XSDstring)) {
                        String operator = rest.getRequiredProperty(DepoQuery.restriction_operator).getString();
                        //string
                        String val = l.getString();
                        rs.add(RestrictionFactory.createTextRestriction("~".equals(operator), negated, p, val));
                    }else if( l.getDatatype().equals(XSDDatatype.XSDdateTime)){
                        String operator = rest.getRequiredProperty(DepoQuery.restriction_operator).getString();
                        Date val = ((XSDDateTime) l.getValue()).asCalendar().getTime();
                        int direction = "=".equals(operator) ? 0 : "<".equals(operator) ? -1 : 1;

                        rs.add(RestrictionFactory.createDateRestriction(val, p, direction, negated));
                    }else if( l.getDatatype().equals(XSDDatatype.XSDlong)){
                        String operator = rest.getRequiredProperty(DepoQuery.restriction_operator).getString();
                        long stamp = l.getLong();
                        int direction = "=".equals(operator) ? 0 : "<".equals(operator) ? -1 : 1;
                        rs.add(RestrictionFactory.createDateRestriction(new Date(stamp), p, direction, negated));
                    }else{
                        //unknown value type
                        throw new InvalidQueryException(
                            "Unknown literal datatype for restriction value: " + l.getDatatype());
                    }
                }

            }
        }


        return rs;
    }
    /**
     * Create a set of restrictions from java Map input.
     * The Map keys are of the form "XYname", where X is either "!" or "=", and Y is either "=" or "~" (or "-").
     * e.g. "!=label", "==date", "=~description", "=-resources".
     * The Map values are strings, or Collections or arrays of Strings.  They are interpreted depending
     * on whether the restriction name is expecting a string literal, a URI, or a numeric value.
     * When the restriction is a Relationship restriction, the value is a Map (or list of Maps for multiple
     * restrictions of the same type.)  That map is reinterpreted as another set of restriction information.
     * The exception is that a key of name "KEY" in that map is used as the identifier key for the relation.
     *
     * @param input
     * @return
     * @throws InvalidQueryException
     */
    public static Collection makeRestrictions(Map input) throws InvalidQueryException {
        ArrayList rs = new ArrayList();
        //keys are of the form "XYname", where X is either "!" or "=", and Y is either "=" or "~" (or "-").
        //e.g. "!=label", "==date", "=~description", "=-resources"
        Pattern p = Pattern.compile("^(!|=)(=|~|-|<|>)(.*?)$");
        for (Iterator i = input.keySet().iterator(); i.hasNext();) {
            String s = (String) i.next();
            Object val = input.get(s);
            Collection valcol=null;
            if(val instanceof Object[] ){
                valcol = Arrays.asList((Object[]) val);
            }else if(val instanceof Collection){
                valcol = (Collection) val;
            }else{
                valcol = new ArrayList();
                valcol.add(val);
            }
            Matcher m = p.matcher(s);
            boolean negated;
            boolean matches;
            boolean reverse;
            String name;
            int dir;
            if(m.matches()){
                String a = m.group(1);
                String b = m.group(2);
                name = m.group(3);
                negated = "!".equals(a);

                matches = "~".equals(b);
                reverse = "-".equals(b);
                dir = "=".equals(b) ? 0 :
                      ("<".equals(b) ? -1 : 1);
            }else{
                continue;
            }

            if(null!=QueryConstants.getTextProperty(name)){
                Property prop = QueryConstants.getTextProperty(name);
                for (Iterator j = valcol.iterator(); j.hasNext();) {
                    Object valobj = j.next();
                    rs.add(RestrictionFactory.createTextRestriction(matches, negated, prop, (String) valobj));
                }

            }else if(null!=QueryConstants.getResourceProperty(name)){
                Property prop = QueryConstants.getResourceProperty(name);
                for (Iterator j = valcol.iterator();j.hasNext();) {
                    Object valobj = j.next();
                    rs.add(
                        RestrictionFactory.createResourceRestriction(prop,
                                              ResourceFactory.createResource((String) valobj),
                                              negated,
                                              reverse));
                }
            } else if (null!=QueryConstants.getDateProperty(name)) {
                Property prop = QueryConstants.getDateProperty(name);
                for (Iterator j = valcol.iterator(); j.hasNext();) {
                    Object valobj = j.next();
                    Date valdate=null;
                    if(valobj instanceof Date){
                        valdate=(Date) valobj;
                    }else if(valobj instanceof Long){
                        valdate = new Date(((Long) valobj).longValue());
                    }else if(valobj instanceof String){
                        try {
                            valdate = new SimpleDateFormat(Format.stampFormatString).parse((String) valobj);
                        } catch (ParseException e) {
                            throw new InvalidQueryException("value for date query parameter not parseable as date: " + valobj);
                        }
                    }else{
                        throw new InvalidQueryException("value for date query parameter not a date or date string:" + valobj);
                    }
                    rs.add(RestrictionFactory.createDateRestriction(valdate, prop, dir, negated));
                }
            }else if(null!=QueryConstants.getRelationProperty(name)){
                Property prop = QueryConstants.getRelationProperty(name);
                for (Iterator j = valcol.iterator();j.hasNext();) {
                    Map restrictions = (Map) j.next();
                    String key=null;
                    if (null != restrictions.get("KEY")) {
                        key = (String) restrictions.remove("KEY");
                    }

                    RelationshipRestriction rr = RestrictionFactory.createRelationshipRestriction(prop,
                                                                                                  reverse,
                                                                                                  makeRestrictions(
                                                                                                      restrictions));
                    rr.setKey(key);
                    rs.add(rr);
                }

            }
        }
        return rs;
    }

}
