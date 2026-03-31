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
 * QueryImpl.java
 * 
 * User: greg
 * Created: Jun 3, 2005 3:40:07 PM
 * $Id: QueryImpl.java 9478 2009-09-25 01:24:32Z gschueler $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.rdql.QueryBuilder;
import org.opendepo.services.metadata.Workbench;

import java.util.*;


/**
 * QueryImpl is the default Query instance, and implements the BuilderContext and QueryMaker interfaces
 * for use in those aspects when building the query.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9478 $
 */
class QueryImpl implements Query, BuilderContext, QueryMaker {
    public static Logger logger = Logger.getLogger(QueryImpl.class);
    private QueryBuilder builder;
    private String absoluteEntityVarName;
    private HashMap queryParamsMap;
    private HashMap revqMap;
    int varCount = 1;
    private HashSet vars;
    private Resource queryType;
    private ArrayList tempq=new ArrayList();

    public QueryImpl() {
        this(null);
    }

    public QueryImpl(Resource queryType) {
        this.queryType=queryType;
        setBuilder(QueryBuilder.newQuery());
        queryParamsMap = new HashMap();
        revqMap = new HashMap();
        vars = new HashSet();
        setAbsoluteEntityVarName(getDefaultParam());
    }

    /**
     * Add a collection of Restriction instances.
     *
     * @param col
     */
    public Query forRestrictions(Collection col) {
        addRestrictions(col);
        return this;
    }

    public void addRestrictions(Collection restrictions) {

        for (Iterator i = restrictions.iterator(); i.hasNext();) {
            Restriction restriction = (Restriction) i.next();
            builder.add(restriction.apply(this));

        }

    }

    public String createVar() {
        return createVar("var");
    }

    private String createVar(String pref) {
        while (vars.contains(pref + varCount)) {
            varCount++;
        }
        vars.add(pref + varCount);
        return pref + varCount;
    }

    public String getQueryParamForKey(String key) {
        return (String) queryParamsMap.get(key);
    }

    public String getDefaultParam() {
        return getQueryEntityParamInternal(Query.DEFAULT_KEY);
    }

    public BuilderContext getEntitySubContext(Keyed r) {
        final String var = getQueryEntityParam(r);
        return new BuilderContext() {
            public String getEntityVarName() {
                return var;
            }

            public String getQueryEntityParam(Keyed r) {
                return QueryImpl.this.getQueryEntityParam(r);
            }

            public BuilderContext getEntitySubContext(Keyed r) {
                return QueryImpl.this.getEntitySubContext(r);
            }

            public String createVar() {
                return QueryImpl.this.createVar();
            }
        }
            ;
    }

    private void addSelectPart(String var) {
        if(null!=queryType){
            if(queryType.equals(Types.Resource)){
                //query is for a resource entity
                // we add clauses to make sure that instance is an instance of Resource,
                // and that it is not deleted.
                String tvar = createVar();
                tempq.add(QueryBuilder.wherePart("?"+var, RDF.type, Types.Resource));
                if(!Workbench.archiveAllHistory()){
                    tempq.add(QueryBuilder.wherePart("?"+var, KM.last_revision_type, "?" + tvar));
                    tempq.add(QueryBuilder.andPart("?" + tvar + " ne 'delete'"));
                }
            }
        }
    }

    public String getQueryEntityParam(Keyed r) {
        if(null==r.getKey()){
            return getQueryEntityParamInternal((Object)r);
        }else{
            return getQueryEntityParamInternal(r.getKey());
        }
    }

     String getQueryEntityParamInternal(Object key) {
        if (queryParamsMap.containsKey(key)) {
            return (String) queryParamsMap.get(key);
        } else {

            String ent = createVar("ent");
            queryParamsMap.put(key, ent);
            if(key instanceof String){
                revqMap.put(ent, key);
                builder.select(ent);
                addSelectPart(ent);
            }
            return ent;
        }
    }

    public String getRDQL() {
        return builder.toString(tempq.size() > 0 ? tempq : null);
    }

    /**
     * Uses the queryresults bindings to create a Collection of Map instances.  Each
     * Map maps param to URI, where param is a named entity restriction "key", and URI
     * is the URI of the resource bound to that restriction.  The default restriction key is "default".
     * @param result
     * @return
     */
    public Collection processResult(QueryResults result) {
        if (null != builder.getInterpreter()) {
            return builder.getInterpreter().interpretResults(result);
        }

        //get results.  map key->uri, where the key for
        // a result binding param comes from the entity query restrictions.
        HashSet seen = new HashSet();
        while (result.hasNext()) {
            ResultBinding rb = (ResultBinding) result.next();
            HashMap hm = new HashMap();
            for (Iterator i = revqMap.keySet().iterator(); i.hasNext();) {
                String key = (String) i.next();

                String param = (String) revqMap.get(key);
                if (null == param) {
                    continue;
                }
                RDFNode val = (RDFNode) rb.get(key);
//                logger.warn("result binding: key: " + key + ", param: " + param + ", val: " + val);
                if (null == val) {
                    throw new NullPointerException("expected result value is missing");
                }
                if (val.canAs(Resource.class)) {
                    Resource res = (Resource) val.as(Resource.class);
                    String uri = res.getURI();
                    hm.put(param, uri);
                }
            }
            seen.add(hm);
        }
        return seen;
    }


    public QueryBuilder getBuilder() {
        return builder;
    }

    public void setBuilder(QueryBuilder builder) {
        this.builder = builder;
    }

    public String getEntityVarName() {
        return absoluteEntityVarName;
    }

    public void setAbsoluteEntityVarName(String absoluteEntityVarName) {
        this.absoluteEntityVarName = absoluteEntityVarName;
    }
}
