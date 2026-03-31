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
// $Id: AllowedClsesQuery.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;


/**
 * Query the Map to lookup the allowed classes for a given property (ie, the facet)
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class AllowedClsesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(AllowedClsesQuery.class.getName());

    private ClsMapRef cls = null;
    private String propertyMaprefUri;
    private String clsMaprefUri;


    public AllowedClsesQuery(ExtMap map, Model model, PropertyRef property, ClsMapRef cls) {
        super(map, model);
        this.cls = cls;
        propertyMaprefUri = property.getMaprefUri();
        clsMaprefUri = cls.getMaprefUri();
    }

    public com.hp.hpl.jena.rdf.model.Property getOverriddenConstraintPredicate() {
        return Protege.allowedClasses;
    }

    // Query string constructor
    public String getQueryString() {

        QueryBuilder qb = QueryBuilder.newQuery()
            .select("?allowedClass", "?allowedClassName")
            .where(clsMaprefUri, Types.propertyOverride, "?rUri")
            .where("?rUri", Protege.overriddenProperty, QueryBuilder.uri(propertyMaprefUri))
            .where("?rUri", getOverriddenConstraintPredicate(), "?allowedClass")
            .where("?allowedClass", RDFS.label, "?allowedClassName");
        applyFilters(qb, "?allowedClass");
        String templateQueryString = qb.toString();

        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    public synchronized Collection exec() {
        HashMap hashmap = new HashMap();
        QueryResults results = performQuery();
        while(results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource allowed = (Resource) res.get("allowedClass");
            Literal label = (Literal) res.get("allowedClassName");
            // create a new instance
            EntityCls resourceType = new EntityCls(getMap(), label.toString(), allowed.toString());

            String desc = null;
            if (allowed.hasProperty(RDFS.comment)) {
                desc = allowed.getProperty(RDFS.comment).getString();
            }
            if(!allowed.hasProperty(Types.order)){
                logger.error("Order for type: " + allowed.getURI() + " is missing");
                continue;
            }
            Resource orderRes = allowed.getProperty(Types.order).getResource();

            String orderName = null;
            if(!orderRes.hasProperty(RDFS.label)) {
                orderName = orderRes.getLocalName();
            }else {
                orderName = orderRes.getProperty(RDFS.label).getString();
            }
            if(null==orderName) {
                logger.error("Order for allowed type: " + allowed.getURI() + " of type "+cls.getName()+" is missing ");
                continue;
            }
            if (allowed.hasProperty(RDFS.subClassOf)) {
                Resource supCls = allowed.getProperty(RDFS.subClassOf).getResource();
                if (supCls.hasProperty(RDFS.label)) {
                    String superCls = supCls.getProperty(RDFS.label).getString();
                    resourceType.setSuperclassName(superCls);
                }
            }else {
                logger.error("subClassOf for allowed type: " + allowed.getURI() + " of type " + cls.getName() + " is missing");
                continue;
            }
            resourceType.setComment(desc);
            resourceType.setOrderName(orderName);
            hashmap.put(allowed.toString(), resourceType);
            logger.debug("found allowed class: " + label.toString());
        }

        //return (Collection) hashmap.values();
        return InstancesSortFilter.sort((Collection) hashmap.values(), new ClsRefComparator());

    }
}

