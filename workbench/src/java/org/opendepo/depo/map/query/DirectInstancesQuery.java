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
// $Id: DirectInstancesQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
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
import java.util.Iterator;


/**
 * Query the Map for any direct instances of specified class
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class DirectInstancesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(DirectInstancesQuery.class.getName());
    private String classUri;

    // Constructor
    public DirectInstancesQuery(ExtMap map, Model model, ClsMapRef cls) {
        super(map, model);
        classUri = cls.getMaprefUri();

    }

    // Query string constructor
    public String getQueryString() {
        QueryBuilder qb = QueryBuilder.newQuery()
            .select("?instanceUri", "?label")

            .where("?instanceUri", RDF.type, QueryBuilder.uri(classUri))
            .where("?instanceUri", RDFS.label, "?label");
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
        while(results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource instRes = (Resource) res.get("instanceUri");
            Literal label = (Literal) res.get("label");
            // create a new cls instance
            logger.debug("found matching instance: " + label.toString());
            instances.add(new EntityInstance(getMap(), instRes.toString(), label.toString()));
        }

        //Collection sortedInstances = instances;
        //Comparator instanceComparator = (Comparator)new InstanceComparator();
        //TreeSet treeSet = new TreeSet(instanceComparator);
        //treeSet.addAll(sortedInstances);

        //return (Collection)treeSet;
        //return instances;

        return new InstancesSortFilter(instances).getResults();
    }
}

