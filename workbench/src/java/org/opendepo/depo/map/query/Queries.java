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
 * Queries.java
 * 
 * User: greg
 * Created: Aug 23, 2004 5:19:12 PM
 * $Id: Queries.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.rdql.QueryBuilder;
import org.opendepo.utils.rdql.ResultInterpreter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;


/**
 * Queries is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public class Queries {
    private static Logger logger = Logger.getLogger(Queries.class);

    /**
     * Case insensitive search for any instances which match a list of names.
     *
     * @param instNames names to search for
     *
     * @return QueryBuilder for the query
     */
    public static QueryBuilder instancesByNameQuery(Collection instNames) {
        QueryBuilder qb = QueryBuilder.newQuery();
        qb.select("?uri");
        qb.where("?uri", RDFS.label, "?label");
        StringBuffer sb = new StringBuffer();
        boolean t = false;
        for (Iterator i = instNames.iterator(); i.hasNext();) {
            String name = (String) i.next();
            String escaped = name.replaceAll("/", "\\\\/");
            if (t) {
                sb.append("\n|| ");
            }
            sb.append(" ?label =~ /").append(escaped).append("/i");
            t = true;
        }
        qb.and(sb.toString());
        logger.debug("instancesByNameQuery RDQL:" + qb.toString());
        return qb;
    }

    private static class interpreterA implements ResultInterpreter {
        private int proximity;

        public interpreterA(int proximity) {
            this.proximity = proximity;
        }

        public Collection interpretResults(QueryResults result) {
            HashSet seen = new HashSet();
            ArrayList list = new ArrayList();
            while (result.hasNext()) {
                String[] uris = new String[proximity + 2];
                ResultBinding res = (ResultBinding) result.next();
                StringBuffer keyb = new StringBuffer();
                Resource res1 = (Resource) ((RDFNode) res.get("uri")).as(Resource.class);
                uris[0] = res1.getURI();
                keyb.append(uris[0]);
                res1 = (Resource) ((RDFNode) res.get("uri0")).as(Resource.class);
                uris[1] = res1.getURI();
                keyb.append("|").append(uris[1]);

                if (proximity > 1) {
                    res1 = (Resource) ((RDFNode) res.get("uri1")).as(Resource.class);
                    uris[2] = res1.getURI();
                    keyb.append("|").append(uris[2]);
                }
                Resource tres = (Resource) ((RDFNode) res.get("bType")).as(Resource.class);
                uris[proximity + 1] = tres.getURI();
                keyb.append("|").append(uris[proximity + 1]);
                if (seen.contains(keyb.toString())) {
                    continue;
                }
                list.add(uris);
                seen.add(keyb.toString());
            }
            return list;
        }
    }

    private static class interpreterB implements ResultInterpreter {

        public interpreterB(int proximity) {
        }

        public Collection interpretResults(QueryResults result) {
            HashSet seen = new HashSet();
            ArrayList list = new ArrayList();
            HashSet children = new HashSet();
            while (result.hasNext()) {
                String[] uris = new String[4];
                ResultBinding res = (ResultBinding) result.next();
                StringBuffer keyb = new StringBuffer();
                Resource res1 = (Resource) ((RDFNode) res.get("uri")).as(Resource.class);
                uris[0] = res1.getURI();
                keyb.append(uris[0]);
                res1 = (Resource) ((RDFNode) res.get("uri0")).as(Resource.class);
                uris[1] = res1.getURI();
                keyb.append("|").append(uris[1]);
                children.add(uris[1]);

                res1 = (Resource) ((RDFNode) res.get("uri1")).as(Resource.class);
                uris[2] = res1.getURI();
                keyb.append("|").append(uris[2]);
                Resource tres = (Resource) ((RDFNode) res.get("bType")).as(Resource.class);
                uris[3] = tres.getURI();
                keyb.append("|").append(uris[3]);
                if (seen.contains(keyb.toString())) {
                    continue;
                }
                list.add(uris);
                seen.add(keyb.toString());
            }
            //filter out results where the replacement resource has been seen to be a child of the targe already
            ArrayList results = new ArrayList();
            for (Iterator i = list.iterator(); i.hasNext();) {
                String[] x = (String[]) i.next();
                if (!children.contains(x[2])) {
                    results.add(x);
                }

            }
            return results;
        }
    }

    /**
     * Search for instances of a particular type, which have resource at distance proximity which have any of the types
     * in the list.
     *
     * @param typeUri   type for the target entity
     * @param resTypes  types for the resource entities
     * @param proximity proximity of the resource entities
     *
     * @return QueryBuilder for the query
     */
    public static QueryBuilder instancesByTypesAndResources(String typeUri,
                                                            Collection resTypes,
                                                            int proximity) {

        return instancesByTypesAndResources(typeUri, resTypes, proximity, null);
    }

    /**
     * Search for instances of a particular type, which have resource at distance proximity which have any of the types
     * in the list.
     *
     * @param typeUri   type for the target entity
     * @param resTypes  types for the resource entities
     * @param proximity proximity of the resource entities
     *
     * @return QueryBuilder for the query
     */
    public static QueryBuilder instancesAndResourcesOfSameType(String typeUri,
                                                               int proximity,
                                                               String targetUri) {
        if (proximity > 1) {
            proximity = 1;
        }
        QueryBuilder qb = QueryBuilder.newQuery(new interpreterB(proximity));

        String[] sel = new String[]{"?uri", "?uri0", "?uri1", "?bType"};


        qb.select(sel)
            .whereIf(null != typeUri, "?uri", RDF.type, QueryBuilder.uri(typeUri))
            .where("?uri", Types.resources, "?uri0")
            .where("?uri0", RDF.type, "?bType")
            .where("?uri1", RDF.type, "?bType");

        StringBuffer andSb = new StringBuffer();
        boolean t = false;
        if (null != targetUri) {
            andSb.append("?uri eq <").append(targetUri).append("> && ( ");
        }
        andSb.append("?uri0 ne ?uri1");
        if (null != targetUri) {
            andSb.append(" )");
        }
        qb.and(andSb.toString());
        logger.debug("instancesAndResourcesOfSameType RDQL:" + qb.toString());
        return qb;
    }


    /**
     * Search for instances of a particular type, which have resource at distance proximity which have any of the types
     * in the list.
     *
     * @param typeUri   type for the target entity
     * @param resTypes  types for the resource entities
     * @param proximity proximity of the resource entities
     *
     * @return QueryBuilder for the query
     */
    public static QueryBuilder instancesByTypesAndResources(String typeUri,
                                                            Collection resTypes,
                                                            int proximity,
                                                            String targetUri) {
        if (proximity > 2) {
            proximity = 2;
        }
        QueryBuilder qb = QueryBuilder.newQuery(new interpreterA(proximity));

        String[] sel = new String[proximity + 2];

        sel[0] = "?uri";
        for (int i = 0; i < proximity; i++) {
            sel[i + 1] = "?uri" + i;
        }
        sel[proximity + 1] = "?bType";

        qb.select(sel)
            .whereIf(null != typeUri, "?uri", RDF.type, QueryBuilder.uri(typeUri))
            .where("?uri", Types.resources, "?uri0");

        if (proximity > 1) {
            qb.where("?uri0", Types.resources, "?uri1");
        }

        String subUri = "?uri" + (proximity - 1);

        qb.where(subUri, RDF.type, "?bType");
        StringBuffer andSb = new StringBuffer();
        boolean t = false;
        if (null != targetUri) {
            andSb.append("?uri eq <").append(targetUri).append("> && ( ");

        }
        for (Iterator i = resTypes.iterator(); i.hasNext();) {
            String uri = (String) i.next();
            if (t) {
                andSb.append("\n|| ");
            }
            andSb.append("?bType eq <").append(uri).append(">");
            t = true;
        }
        if (null != targetUri) {
            andSb.append(" )");
        }
        qb.and(andSb.toString());
        logger.debug("instancesByTypesAndResources RDQL:" + qb.toString());
        return qb;
    }
}
