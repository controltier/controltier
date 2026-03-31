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

//
// $Id: AllowedParentsQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;

import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.EntityCls;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.PropertyRef;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.Collection;
import java.util.HashMap;


/**
* Query the Map to lookup the allowed classes for a given property (ie, the facet)
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 */

public class AllowedParentsQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(AllowedParentsQuery.class.getName());
    private String propertyMaprefUri;
    private String clsMaprefUri;

    // Constructor
    public AllowedParentsQuery(ExtMap map, Model m, PropertyRef property, ClsMapRef cls) {
        super(map, m);
        propertyMaprefUri = property.getMaprefUri();
        clsMaprefUri = cls.getMaprefUri();
    }

    public String getQueryString() {
        String templateQueryString = null;
        /*"SELECT ?allowedParent ?allowedParentName\n"+
        "    WHERE\n"+
        "    (?rUri, <rdf:type>, <a:OverridingProperty>),\n"+
        "    (?rUri, <a:overriddenProperty>, <"+propertyMaprefUri+">),\n"+
        "    (?rUri, <a:domain>, <"+clsMaprefUri+">),\n"+
        "    (?rUri, <rdfs:range>, <rdfs:Class>),\n"+
        "    (?rUri, <a:allowedParents>, ?allowedParent),\n"+
        "    (?allowedParent, <rdfs:label>, ?allowedParentName)\n"+
        "    USING\n"+
        "    d FOR <http://www.opendepo.org/DepOnt#> ,\n"+
        "    rdf FOR <http://www.w3.org/1999/02/22-rdf-syntax-ns#>,\n"+
        "    rdfs FOR <http://www.w3.org/2000/01/rdf-schema#>,\n"+
        "    a FOR <http://protege.stanford.edu/system#>";
        */
        QueryBuilder qb = QueryBuilder.newQuery()
            .select("?allowedParent", "?allowedParentName")
                .where(clsMaprefUri, Types.propertyOverride, "?rUri")
                .where("?rUri", RDF.type, Protege.OverridingProperty)
                .where("?rUri", Protege.overriddenProperty, QueryBuilder.uri(propertyMaprefUri))
                .where("?rUri", RDFS.range, RDFS.Class)
                .where("?rUri", Protege.allowedParents, "?allowedParent")
                .where("?allowedParent", RDFS.label, "?allowedParentName");
        applyFilters(qb, "?allowedParent");
        templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    // returns a Collection of Instance objects 
    public synchronized Collection exec() {
        HashMap hashmap = new HashMap();
        /*Query query = new Query(getQueryString());
        query.setSource( getMap().getModel() );
        QueryExecution qe = new QueryEngine(query);*/
        QueryResults results = performQuery();
        while(results.hasNext() ) {
            ResultBinding res = (ResultBinding)results.next();
            Resource allowed = (Resource)res.get("allowedParent");
            Literal label = (Literal)res.get("allowedParentName");
            // create a new instance
            EntityCls clsEntity = new EntityCls(getMap(), label.toString(), allowed.getURI());
            String desc = null;
            if (allowed.hasProperty(RDFS.comment)) {
                desc = allowed.getProperty(RDFS.comment).getString();
            }
            String orderName = allowed.getProperty(Types.order).getResource()
                    .getProperty(RDFS.label).getString();
            if(allowed.hasProperty(RDFS.subClassOf)){
                Resource supCls = allowed.getProperty(RDFS.subClassOf).getResource();
                if(supCls.hasProperty(RDFS.label)){
                    String superCls = supCls.getProperty(RDFS.label).getString();
                    clsEntity.setSuperclassName(superCls);
                }
            }
            
            clsEntity.setComment(desc);
            clsEntity.setOrderName(orderName);
            hashmap.put( allowed.toString(), clsEntity );
            logger.debug("found allowed parent class: " + label.toString() );
        }

        //return (Collection) hashmap.values();
        return InstancesSortFilter.sort(((Collection)hashmap.values()),new ClsRefComparator());

    }
}

