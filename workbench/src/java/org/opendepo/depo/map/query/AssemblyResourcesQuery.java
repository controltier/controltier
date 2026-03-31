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
// $Id: AssemblyResourcesQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.Query;
import com.hp.hpl.jena.rdql.QueryEngine;
import com.hp.hpl.jena.rdql.QueryExecution;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.EntityInstance;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.InstanceRef;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * Query the Map to lookup the order for a given class
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class AssemblyResourcesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(AssemblyResourcesQuery.class.getName());

    private Collection resources = null;
    private String instanceMaprefUri;

    // Constructor
    public AssemblyResourcesQuery(ExtMap map, Model model, InstanceRef instance) {
        super(map, model);
        instanceMaprefUri = instance.getMaprefUri();
        this.resources = new ArrayList();
    }

    // Query string constructor
    public String getQueryString() {
        QueryBuilder qb = QueryBuilder.newQuery()

            .select("?resourceMaprefUri", "?resourceLabel")

            .where(instanceMaprefUri, Types.resources, "?resourceMaprefUri")
            .where("?resourceMaprefUri", RDFS.label, "?resourceLabel");
        applyFilters(qb, "?resourceMaprefUri");
        String templateQueryString = qb.toString();

        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    // returns a Collection of Instance objects 
    public synchronized Collection exec() {

        Query query = new Query(getQueryString());
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();
        while(results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource resourceRes = (Resource) res.get("resourceMaprefUri");
            Literal label = (Literal) res.get("resourceLabel");
            // create a new instance
            this.resources.add(new EntityInstance(getMap(), resourceRes.toString(), label.toString()));
            logger.debug("found resource named: " + label.toString());
        }

        return new InstancesSortFilter(this.resources).getResults();
        //return this.resources;
    }
}

