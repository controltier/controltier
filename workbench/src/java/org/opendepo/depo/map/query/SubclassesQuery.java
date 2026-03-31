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
// $Id: SubclassesQuery.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.hp.hpl.jena.shared.JenaException;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.EntityCls;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;


/**
 * Query the Map for any child classes of specified class
 *
 * @author Chuck Scott
 * @version %I%, %G%
 */

public class SubclassesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(SubclassesQuery.class.getName());

    // Class object we'll use to use as starting point of reference for recursive query
    private ClsMapRef rootCls = null;

    // returnable list of subclasses of rootCls
    private Collection subclasses = null;

    // Constructor, map and rootCls
    public SubclassesQuery(ExtMap map, Model model, ClsMapRef rootCls) {
        super(map, model);

        // set the rootCls
        this.rootCls = rootCls;

        // initialize the returnable subclasses data member
        subclasses = new ArrayList();
    }

    // Query string constructor based on uri of a class
    public String getTemplateQueryString(String classUri) {
        QueryBuilder qb = QueryBuilder.newQuery()
            .select("?classUri", "?label")

            .where("?classUri", RDF.type, RDFS.Class)
            .where("?classUri", RDFS.label, "?label")
            .where("?classUri", RDFS.subClassOf, QueryBuilder.uri(classUri));
        applyFilters(qb, "?classUri");
        String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    // returns a Collection of EntityCls objects 
    public synchronized Collection exec() {

        String classUri = this.rootCls.getMaprefUri();

        // start the recursive query operation at rootCls
        rexec(this.rootCls);

        return InstancesSortFilter.sort(subclasses, new ClsRefComparator());

        //return this.subclasses;
    }

    private void rexec(ClsMapRef rootCls) {

        // construct a query object and run query based on passed rootCls
        Query query = new Query(getTemplateQueryString(rootCls.getMaprefUri()));
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();

        // bail out if results is empty to prevent infinite recursion
        if (!results.hasNext()) {
            //System.out.println("results is empty");
            return;
        }

        // loop thru direct child classes
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource classRes = (Resource) res.get("classUri");
            Literal label = (Literal) res.get("label");
            // Check for circular relationships
            if ((rootCls.getMaprefUri()).equals(classRes.toString())) {
                continue;
            }
            // Create an resourceType for each child
            EntityCls resourceType = new EntityCls(getMap(), label.toString(), classRes.toString());
            String desc = null;
            if (classRes.hasProperty(RDFS.comment)) {
                desc = classRes.getProperty(RDFS.comment).getString();
            }
            String orderName;
            if (classRes.hasProperty(Types.order)) {
                Resource ordRes = classRes.getProperty(Types.order).getResource();

                if(ordRes.hasProperty(RDFS.label)){
                    orderName = ordRes.getProperty(RDFS.label).getString();
                }else {
                    orderName = ordRes.getLocalName();
                }
            } else {
                throw new JenaException("failed looking up order for type: "+ classRes.toString());
            }
            if(classRes.hasProperty(RDFS.subClassOf)){
                Resource supCls = classRes.getProperty(RDFS.subClassOf).getResource();
                if(supCls.hasProperty(RDFS.label)){
                    String superCls = supCls.getProperty(RDFS.label).getString();
                    resourceType.setSuperclassName(superCls);
                }
            }
            resourceType.setComment(desc);
            resourceType.setOrderName(orderName);

            // add to list of subclasses before recursive query
            this.subclasses.add(resourceType); 

            // make recursive query to this method with new rootCls
            this.rexec(resourceType);
        }
    }
}

