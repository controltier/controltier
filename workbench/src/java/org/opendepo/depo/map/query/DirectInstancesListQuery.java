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
// $Id: DirectInstancesListQuery.java 8332 2008-06-19 18:05:11Z gschueler $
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
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsRef;
import org.opendepo.depo.map.EntityInstance;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.DepoException;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * Queries the map for direct instances of a list of class types in a
 * single query.
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class DirectInstancesListQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(DirectInstancesListQuery.class.getName());
    private Collection supers;
    // Constructor
    public DirectInstancesListQuery(ExtMap map, Model model, Collection supers) {
        super(map, model);
        this.supers = supers;

    }

    // Query string constructor
    public String getQueryString() {

        QueryBuilder qb = 
                QueryBuilder.newQuery()
                .select("?instanceUri", "?label", "?type")

//                .where("?instanceUri", KM.version_history, "?vh")
                .where("?instanceUri", RDF.type, "?type")
                .where("?instanceUri", RDFS.label, "?label")
//                .where("?vh",KM.head_revision,"?head")
//                .where("?head",KM.revision_type,"?rtype")
//                .and("?rtype ne 'delete'")
                ;
        Iterator i = supers.iterator();
        if(i.hasNext()){
            ClsRef cls= (ClsRef) i.next();
            StringBuffer sb = new StringBuffer();
            sb.append("?type eq <").append(getMap().getTypeURI(cls.getName())).append(">");
            while(i.hasNext()){
                cls = (ClsRef) i.next();
                sb.append("\n|| ?type eq <").append(getMap().getTypeURI(cls.getName())).append(">");
            }
            qb.and(sb.toString());
        }
        applyFilters(qb, "?instanceUri");
        final String queryString = qb.toString();
        logger.debug("template query string set to:\n" + queryString);
        return queryString;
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
            try {
                if(getMap().instanceExists(Utility.instanceRef(instRes.getURI()))){
                    instances.add(new EntityInstance(getMap(), instRes.toString(), label.toString()));
                }
            } catch (DepoException e) {
                logger.warn(e);
            }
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

