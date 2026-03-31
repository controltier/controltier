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

/* $Id: QueryBuilder.java 8329 2008-06-19 17:57:45Z gschueler $
 * QueryBuilder.java
 *
 * Created on October 31, 2002, 6:54 PM
 */

//package org.opendepo.services.viewer.rdql;
package org.opendepo.utils.rdql;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.ResourceFactory;
import org.apache.commons.collections.Predicate;
import org.opendepo.utils.Mapper;

import java.util.*;

/**
 * RDQL Query builder.  Easily streamlineable.  It improves maintainability and readability of Java source code, and
 * with the use of an RDF vocabulary class provides for compile-time typo catching. Example usage:<br> Using Java
 * Strings and straight RDQL:<Br>
 * <code><pre>
 * String qString =
 * "SELECT ?allowedClass ?allowedClassName\n"+
 * "    WHERE\n"+
 * "    (?rUri, &lt;rdf:type&gt;, &lt;a:OverridingProperty&gt;),\n"+
 * "    (?rUri, &lt;a:overriddenProperty&gt;, &lt;"+propertyMaprefUri+"&gt;),\n"+
 * "    (?rUri, &lt;a:domain&gt;, &lt;"+clsMaprefUri+"&gt;),\n"+
 * "    (?rUri, &lt;rdfs:range&gt;, ?range),\n"+
 * "    (?rUri, &lt;a:allowedClasses&gt;, ?allowedClass),\n"+
 * "    (?allowedClass, &lt;rdfs:label&gt;, ?allowedClassName)\n"+
 * "    USING\n"+
 * "    d FOR &lt;http://www.opendepo.org/DepOnt#&gt; ,\n"+
 * "    rdf FOR &lt;http://www.w3.org/1999/02/22-rdf-syntax-ns#&gt;,\n"+
 * "    rdfs FOR &lt;http://www.w3.org/2000/01/rdf-schema#&gt;,\n"+
 * "    a FOR &lt;http://protege.stanford.edu/system#&gt;";
 * </pre></code>
 * <br> The same rdql query using the QueryBuilder class:<br>
 * <code><pre>
 * String qString = QueryBuilder.newQuery()
 *
 * .select("?allowedClass", "?allowedClassName")
 *
 * .where("?rUri",         RDF.type,                       Protege.OverridingProperty)
 * .where("?rUri",         Protege.overriddenProperty,     QueryBuilder.uri(propertyMaprefUri))
 * .where("?rUri",         Protege.domain,                 QueryBuilder.uri(clsMaprefUri))
 * .where("?rUri",         RDFS.range,                     "?range")
 * .where("?rUri",         Protege.allowedClasses,         "?allowedClass")
 * .where("?allowedClass", RDFS.label,                     "?allowedClassName")
 *
 * .toString()
 * ;
 * </pre></code>
 * <br>For even better typo catching of the "?var" variables, declare these vars as Java strings beforehand and let the
 * compiler check the typoes. This is cleaner than String appending.<br>
 * <code><pre>
 * String allowedClassVar =        "?allowedClass";
 * String allowedClassNameVar =    "?allowedClassName";
 * String rUriVar =                "?rUri";
 * String rangeVar                 "?range";
 *
 * String qString = QueryBuilder.newQuery()
 * //...
 * .where(rUriVar,         RDFS.range, rangeVar)
 * .where(allowedClassVar, RDFS.label, allowedClassNameVar)
 * .toString()
 * ;
 * </pre></code>
 *
 * Note: In all of the "where(...)" and "wherePart(...)" methods, the <i>subject</i>, <i>predicate</i>, and <i>object</i>
 * arguments can be specified as any combination of Jena types (Resource, Predicate, Literal) and String.  When
 * Strings are used, you must be careful how they are used, because a String could be either
 * a resource URI or a RDQL variable.  For <i>subject</i> and <i>predicate</i> positions, any string starting with "?"
 * is treated as a variable, and any string wrapped in angle brackets (&lt;,&gt;) is treated as a wrapped URI; any other
 * string is assumed to be a URI.
 * <br>
 * Examples:
 * <code><pre>
 *  query.where("?var","any://kind/of/uri",value);
 *  query.where("uri","&lt;uri&gt;",value2);
 * </pre></code>
 * <br>
 * For the <i>object</i>
 * argument, URIs <b>must</b> be wrapped in brackets to be treated correctly; any string not starting with "?" or
 * wrapped in brackets is treated as a string literal.  If the <i>object</i> value starts with a double-quote
 * (<code>"value"</code>, or even <code>"value"^^&lt;datatypeUri&gt;</code>) it will be explicitly treat it as a
 * literal.
 * <br>
 * Examples:
 * <code><pre>
 *   query.where(a,b,"literal");
 *   query.where(a,b,"http://myorg.com/this/is/a/literal");
 *   query.where(a,b,"?aVariable");
 *   query.where(a,b,"&lt;http://myorg.com/this/is/a/proper/URI&gt;");
 *   query.where(a,b,"&lt;another:uri&gt;");
 *   query.where(a,b,"\"&lt;explicitly:literal&gt;\"");
 *   query.where(a,b,"\"?alsoALiteral\"");
 * </pre></code>
 * <br>
 * Rather than manually wrap URIs in angle brackets, the utility method {@link #uri(String)} takes a URI String and creates
 * a Jena Resource, so as in the example above, resource URIs used in the <i>object</i> position could wrapped
 * in this way:
 * <br>
 * <code><pre>
 *   query.where(a,b,QueryBuilder.uri("http://myorg.com/this/is/a/proper/URI"));
 *   query.where(a,b,QueryBuilder.uri("another:uri"));
 *
 * </pre></code>
 * @author greg
 */
public class QueryBuilder {
    private Vector select;
    private Vector where;
    private Vector and;
    private Vector using;
    private ResultInterpreter interpreter;

    /**
     * Creates a new instance of QueryBuilder
     *
     * @param an int
     */
    public QueryBuilder(ResultInterpreter interpreter) {
        this();
        setInterpreter(interpreter);

    }

    /**
     * Creates a new instance of Query
     */
    public QueryBuilder() {
        select = new Vector();
        where = new Vector();
        and = new Vector();
        using = new Vector();
    }

    /**
     * Utility method to create a Jena Resource for the given URI.
     * @param uri the URI string
     * @return a Resource with the URI.
     */
    public static Resource uri(String uri){
        return ResourceFactory.createResource(uri);
    }

    /**
     * add a part to the SELECT clause
     *
     * @param selectVar the variable name (with or without "?" prefix)
     *
     * @return this Query object
     */
    public QueryBuilder select(String selectVar) {
        return select(new String[]{selectVar});
    }

    /**
     * add a part to the SELECT clause
     *
     * @param selectVar the variable name (with or without "?" prefix)
     *
     * @return this Query object
     */
    public QueryBuilder select(String selectVar, String selectVar2) {
        return select(new String[]{selectVar, selectVar2});
    }

    /**
     * add a part to the SELECT clause
     *
     * @param selectVar the variable name (with or without "?" prefix)
     *
     * @return this Query object
     */
    public QueryBuilder select(String selectVar, String selectVar2, String selectVar3) {
        return select(new String[]{selectVar, selectVar2, selectVar3});
    }

    /**
     * add a part to the SELECT clause
     *
     * @param selectVar the variable name (with or without "?" prefix)
     *
     * @return this Query object
     */
    public QueryBuilder select(String selectVar, String selectVar2, String selectVar3, String selectVar4) {
        return select(new String[]{selectVar, selectVar2, selectVar3, selectVar4});
    }

    /**
     * add a part to the SELECT clause
     *
     * @param selectVar the variable name (with or without "?" prefix)
     *
     * @return this Query object
     */
    public QueryBuilder select(String selectVar,
                               String selectVar2,
                               String selectVar3,
                               String selectVar4,
                               String selectVar5) {
        return select(new String[]{selectVar, selectVar2, selectVar3, selectVar4, selectVar5});
    }

    /**
     * add a part to the SELECT clause
     *
     * @param selectVar the variable name (with or without "?" prefix)
     *
     * @return this Query object
     */
    public QueryBuilder select(String selectVar,
                               String selectVar2,
                               String selectVar3,
                               String selectVar4,
                               String selectVar5,
                               String selectVar6) {
        return select(new String[]{selectVar, selectVar2, selectVar3, selectVar4, selectVar5, selectVar6});
    }

    /**
     * add parts to the SELECT clause
     *
     * @param selectVars the variable names (with or without "?" prefixes)
     *
     * @return this Query object
     */
    public QueryBuilder select(String[] selectVars) {
        for (int i = 0; i < selectVars.length; i++) {
            select.add(new SelectPart(selectVars[i]));
        }
        return this;
    }
    private volatile int uniq=0;

    /**
     * Generate a select variable that has not yet be used in a select clause.
     * @return
     */
    public synchronized String generateUniqueSelectVar() {
        String p = "?tkey";
        SelectPart sp = new SelectPart(p + uniq);
        while(select.contains(sp)){
            uniq++;
            sp = new SelectPart(p + uniq);
        }
        String result = p + uniq;
        uniq++;
        return result;
    }

    /**
     * Create a new QueryBuilder instance to begin a query.
     */
    public static QueryBuilder newQuery() {
        return new QueryBuilder();
    }

    /**
     * Create a new QueryBuilder instance to begin a query.
     */
    public static QueryBuilder newQuery(ResultInterpreter interpreter) {
        return new QueryBuilder(interpreter);
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(String subject, String predicate, String object) {
        where.add(new WherePart(subject, predicate, object));
        return this;
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(Resource r, String pred, String obj) {
        return where("<" + r.getURI() + ">", pred, obj);
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(Resource r, Property p, String obj) {
        return where("<"+r.getURI()+">", "<" + p.getURI() + ">", obj);
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(Resource r, Property p, Resource o) {
        return where("<" + r.getURI() + ">", "<" + p.getURI() + ">", "<"+o.getURI()+">");
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(String subject, Property p, Resource o) {
        return where(subject, "<" + p.getURI() + ">", "<" + o.getURI() + ">");
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(String subject, String predicate, Resource o) {
        return where(subject, predicate, "<" + o.getURI() + ">");
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(String subject, Property p, String obj) {
        return where(subject, "<" + p.getURI() + ">", obj);
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(Resource r, String predicate, Resource o) {
        return where("<" + r.getURI() + ">", predicate, "<" + o.getURI() + ">");
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param o         a literal
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(Resource r, String predicate, Literal o) {
        String lex = (null == o.getDatatype() ? "\"" + o.getLexicalForm() + "\"" :
                      "\"" + o.getLexicalForm() + "\"^^<" + o.getDatatypeURI() + ">");
        return where("<" + r.getURI() + ">", predicate, lex);
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param o         a literal
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(String subject, Property p, Literal o) {
        String lex = (null == o.getDatatype() ? "\"" + o.getLexicalForm() + "\"" :
                      "\"" + o.getLexicalForm() + "\"^^<" + o.getDatatypeURI() + ">");
        return where(subject, "<" + p.getURI() + ">", lex);
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param o         a literal
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(String subject, String predicate, Literal o) {
        String lex = (null == o.getDatatype() ? "\"" + o.getLexicalForm() + "\"" :
                      "\"" + o.getLexicalForm() + "\"^^<" + o.getDatatypeURI() + ">");
        return where(subject, predicate, lex);
    }

    /**
     * add a part to the WHERE clause
     *
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param o         a literal
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder where(Resource r, Property p, Literal o) {
        String lex = (null == o.getDatatype() ? "\"" + o.getLexicalForm() + "\"" :
                      "\"" + o.getLexicalForm() + "\"^^<" + o.getDatatypeURI() + ">");
        return where("<" + r.getURI() + ">", "<" + p.getURI() + ">", lex);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, String subject, String predicate, String object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, Resource subject, String predicate, String object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, Resource subject, Property predicate, String object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, Resource subject, Property predicate, Resource object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, String subject, Property predicate, Resource object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, String subject, String predicate, Resource object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, String subject, Property predicate, String object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * possibly add a part to the WHERE clause
     *
     * @param test      a boolean value.  if this value is true, the subject, predicate, and object will be added to the
     *                  WHERE clause as in the {@link #where(String, String, String)} methods
     * @param subject   the subject URI or resource, or a variable name with optional "?" prefix
     * @param predicate the predicate URI or property, or a variable name with optional "?" prefix
     * @param object    the object URI or property, or a variable name with REQUIRED "?" prefix, or a string literal
     *                  without quotes
     *
     * @return this QueryBuilder object, for streamlined method calls
     */
    public QueryBuilder whereIf(boolean test, Resource subject, String predicate, Resource object) {
        return (test ? where(subject, predicate, object) : this);
    }

    /**
     * add a part to the AND clause
     *
     * @param andString an expression for the AND clause
     *
     * @return this Query object
     */
    public QueryBuilder and(String andString) {
        and.add(andString);
        return this;
    }

    /**
     * add a part to the AND clause, if the doif parameter is true.
     *
     * @param doif      boolean value
     * @param andString an expression for the AND clause
     *
     * @return this Query object
     */
    public QueryBuilder andIf(boolean doif, String andString) {
        if (doif) {
            and.add(andString);
        }
        return this;
    }


    /**
     * add a part to the USING clause
     *
     * @param abbrev abbreviation for the URI namespace
     * @param URI    the URI to be abbreviated
     *
     * @return this Query object
     */
    public QueryBuilder using(String abbrev, String URI) {
        using.add(new UsingPart(abbrev, URI));
        return this;
    }

    private StringBuffer serialize(StringBuffer sb, Vector elements, String pre, String sep, String suf) {
        if(elements.size()>0){
            sb.append(pre);
            for (int i = 0; i < elements.size(); i++) {
                if (i != 0) {
                    sb.append(sep);
                }
                sb.append(elements.elementAt(i));
            }
            sb.append(suf);
        }
        return sb;
    }

    private StringBuffer serialize(StringBuffer sb, Collection elements, String pre, String sep, String suf) {
        if(elements.size()>0){
            sb.append(pre);
            int i = 0;
            for ( Iterator j = elements.iterator(); j.hasNext(); i++) {
                if (i != 0) {
                    sb.append(sep);
                }
                sb.append(j.next());
            }
            sb.append(suf);
        }
        return sb;
    }

    /**
     * return String of the RDQL query
     */
    public String toString() {
        return toString(null);
    }

    /** predicate that checks whether objects are instances of a given class */
    private static class instanceOfPredicate implements Predicate{
        private Class c;
        public instanceOfPredicate(Class c){
            this.c = c;
        }

        public boolean evaluate(Object o) {
            return c.isInstance(o);
        }
    }

    private static Mapper selectCheck = Mapper.filterMapper(new instanceOfPredicate(SelectPart.class));
    private static Mapper whereCheck = Mapper.filterMapper(new instanceOfPredicate(WherePart.class));
    private static Mapper andCheck = Mapper.filterMapper(new instanceOfPredicate(AndPart.class));
    private static Mapper usingCheck = Mapper.filterMapper(new instanceOfPredicate(UsingPart.class));
    /**
     * return String of the RDQL query
     * @param temp temporary query parts to include in the RDQL
     */
    public String toString(Collection temp) {

        StringBuffer sb = new StringBuffer(1000);
        
        //SELECT clause
        ArrayList tselect = new ArrayList();
        if (select.size() > 0) {
            tselect.addAll(Collections.list(select.elements()));
        }
        if(null!=temp){
            tselect.addAll(selectCheck.apply(temp));
        }
        serialize(sb, tselect, "SELECT ", ", ", "\n");
        //SOURCE clause
        //no support yet
        
        //WHERE clause
        ArrayList twhere = new ArrayList();
        if (where.size() > 0) {
            twhere.addAll(Collections.list(where.elements()));
        }
        if(null!=temp){
            twhere.addAll(whereCheck.apply(temp));
        }

        serialize(sb, twhere, "WHERE\n", ",\n", "\n");


        //AND clause
        ArrayList tand = new ArrayList();
        if (and.size() > 0) {
            tand.addAll(Collections.list(and.elements()));
        }
        if(null!=temp){
            tand.addAll(andCheck.apply(temp));
        }
        serialize(sb, tand, "AND\n", ", \n", "\n");


        //USING clause
        ArrayList tusing = new ArrayList();
        if (using.size() > 0) {
            tusing.addAll(Collections.list(using.elements()));
        }
        if(null!=temp){
            tusing.addAll(usingCheck.apply(temp));
        }
        serialize(sb, tusing, "USING\n", ", \n", "");

        return sb.toString();
    }

    public ResultInterpreter getInterpreter() {
        return interpreter;
    }

    public void setInterpreter(ResultInterpreter interpreter) {
        this.interpreter = interpreter;
    }

    /** get SELECT part */
    public static Object selectPart(String select){
        return new SelectPart(select);
    }

    /**
     * get USING part
     */
    public static Object usingPart(String abbrev, String uri){
        return new UsingPart(abbrev, uri);
    }

    /**
     * get WHERE part
     */
    public static Object wherePart(String subject, String predicate, String object){
        return new WherePart(subject, predicate, object);
    }

    /**
     * get WHERE part
     */
    public static Object wherePart(String subject, Property predicate, String object){
        return new WherePart(subject, "<" + predicate.getURI() + ">", object);
    }

    /**
     * get WHERE part
     */
    public static Object wherePart(Resource subject, Property predicate, String object){
        return new WherePart("<" + subject.getURI() + ">", "<" + predicate.getURI() + ">", object);
    }

    /**
     * get WHERE part
     */
    public static Object wherePart(String subject, Property predicate, Resource object) {
        if (!object.isAnon()) {
            return new WherePart(subject,
                                 "<" + predicate.getURI() + ">",
                                 "<" + ((Resource) object.as(Resource.class)).getURI() + ">");
        }else{
            throw new IllegalArgumentException("Resource must not be anonymous");
        }
    }

    /**
     * get AND part
     */
    public static Object andPart(String and){
        return new AndPart(and);
    }

    /**
     * add a collection of parts
     */
    public void add(Collection parts){
        if(null!=parts){
            for (Iterator i = parts.iterator(); i.hasNext();) {
                Object o = i.next();
                add(o);
            }
        }
    }

    /**
     * add a single part, created from the get* factory methods
     */
    public void add(Object part){
        if(part instanceof SelectPart){
            select.add(part);
        }else if(part instanceof UsingPart){
            using.add(part);
        }else if(part instanceof WherePart){
            where.add(part);
        }else if(part instanceof AndPart){
            and.add(part.toString());
        }else if(part instanceof String){
            //treat as And part
            and.add(part);
        }else{
            //not a valid part
            throw new IllegalArgumentException("Not a valid query part instance");
        }
    }
    private static class AndPart {
        private String andString;
        public AndPart(String string){
            andString=string;
        }
        public String toString() {
            return "( " + andString + " )";
        }
    }
    private static class SelectPart {
        private String select;

        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            SelectPart part = (SelectPart) o;

            if (select != null ? !select.equals(part.select) : part.select != null) {
                return false;
            }

            return true;
        }

        public int hashCode() {
            return (select != null ? select.hashCode() : 0);
        }

        public SelectPart(String select) {
            if (select.startsWith("?")) {
                this.select = select;
            } else {
                this.select = "?" + select;
            }
        }

        public String toString() {
            return select;
        }
    }

    private static class UsingPart  {
        private String abbrev;
        private String uri;

        public UsingPart(String abbrev, String uri) {
            this.abbrev = abbrev;
            this.uri = uri;
        }

        public String toString() {
            return abbrev + " FOR <" + uri + ">";
        }
    }

    private static class WherePart {
        private String subject;
        private String predicate;
        private String object;

        public WherePart(String subject, String predicate, String object) {
            if ((subject.startsWith("<") && subject.endsWith(">")) ||subject.startsWith("?"))  {
                //is quoted URI or prefixed var
                this.subject = subject;
            } else {
                this.subject = "<" + subject + ">";
            }

            if ((predicate.startsWith("<") && predicate.endsWith(">")) || predicate.startsWith("?")) {
                this.predicate = predicate;
            } else {
                this.predicate = "<" + predicate + ">";
            }

            if ((object.startsWith("<") && object.endsWith(">")) || object.startsWith("?")) //quoted URI or variable
            {
                this.object = object;
            } else if (object.length() > 0 && '"' == object.charAt(0)) //quoted literal
            {
                this.object = object;
            } else //treat as literal
            {
                this.object = '"' + object + '"';
            }
        }

        public String toString() {
            return new StringBuffer().append("( ").append(subject).append(", ")
                .append(predicate).append(", ").append(object).append(" )").toString();
        }
    }
}
