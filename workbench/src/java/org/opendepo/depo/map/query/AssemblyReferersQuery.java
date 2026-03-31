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
// $Id: AssemblyReferersQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.*;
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

public class AssemblyReferersQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(AssemblyReferersQuery.class.getName());

    private Collection referers = null;
    private String instanceMaprefUri;

    public AssemblyReferersQuery(ExtMap map, Model model, InstanceRef instance) {
        super(map, model);
        instanceMaprefUri = instance.getMaprefUri();
        this.referers = (Collection) new ArrayList();
    }

    // Query string constructor
    public String getQueryString(){
        QueryBuilder qb = QueryBuilder.newQuery()

            .select("?assemblyUri", "?label")

            .where("?assemblyUri", Types.resources, QueryBuilder.uri(instanceMaprefUri))
            .where("?assemblyUri", RDFS.label, "?label");
        applyFilters(qb, "?assemblyUri");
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
            Resource resourceRes = (Resource) res.get("assemblyUri");
            Literal label = (Literal) res.get("label");
            // create a new instance
            this.referers.add(new EntityInstance(getMap(), resourceRes.toString(), label.toString()));
            logger.debug("found instance: " + label.toString());
        }

        return new InstancesSortFilter(this.referers).getResults();
        //return this.referers;
    }
}

