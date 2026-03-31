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
// $Id: ResourceNameResourceTypeQuery.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.EntityInstance;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;


/**
 * Query the Map for any direct instances of specified class
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class ResourceNameResourceTypeQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(ResourceNameResourceTypeQuery.class.getName());

    private String entityName;
    private ClsMapRef cls;

    // Constructor
    public ResourceNameResourceTypeQuery(ExtMap map, Model model, ClsMapRef cls, String entityName) {
        super(map, model);
        this.entityName = entityName;
        this.cls = cls;
    }

    // Query string constructor
    public String getQueryString() {
        QueryBuilder qb = QueryBuilder.newQuery()
            .select("?instanceUri")

            .where("?instanceUri", RDF.type, QueryBuilder.uri(cls.getMaprefUri()))
            .where("?instanceUri", RDFS.label, entityName);
        applyFilters(qb, "?instanceUri");
        String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    // returns a Collection of EntityCls objects 
    public synchronized Collection exec() {
        Collection instances = new ArrayList();

        Query query = new Query(getQueryString());
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource instRes = (Resource) res.get("instanceUri");
            // create a new cls instance
            logger.debug("found matching instance: " + entityName);
            instances.add(new EntityInstance(getMap(), instRes.toString(), entityName));
        }

        return new InstancesSortFilter(instances).getResults();
        //return instances;
    }
}

