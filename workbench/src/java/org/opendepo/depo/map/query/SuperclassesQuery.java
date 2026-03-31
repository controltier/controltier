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
// $Id: SuperclassesQuery.java 9372 2009-08-03 20:10:08Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.RDFException;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.Statement;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;


/**
 * Query the Map looking for all parent classes of specified class. Assumes single inheritance model!
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class SuperclassesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(SuperclassesQuery.class.getName());

    // reference to a map populated with schema data
    private Map map = null;
    // Class objects we'll use to use as starting point and reference for recursive query
    private ClsMapRef childCls = null;
    // boolean returned
    private Collection superclasses;


    /*
     * Constructor: map, childCls 
     */
    public SuperclassesQuery(ExtMap map, Model model, ClsMapRef childCls) {
        super(map, model);
        this.map = map;
        this.childCls = childCls;
        superclasses = Collections.synchronizedList(new ArrayList());
    }

    /*
     *returns a true if child class is a subclass of parent class
     */
    public synchronized Collection exec() throws DepoException {
        try {
            Resource childClsResource = getModel().getResource(this.childCls.getMaprefUri());
            // check to first see child class is indeed a subclass of anything
            if (getModel().contains(childClsResource, RDFS.subClassOf)) {
                // recursively go up the inheritance hierarchy
                rexec(this.childCls);
            } else {
                return superclasses; // return. no point in continuing
            }
        } catch (RDFException e) {
            logger.error("Failed querying for parent class:" + e.toString());
            throw new DepoException(DepoErrorCodes.MAP_QUERY_ERROR, 0, e.toString());
        }
        return InstancesSortFilter.sort(superclasses, new ClsRefComparator());
        //return superclasses;
    }

    /*
     * recursive function to iterate up the inheritance hierarchy
     */
    private void rexec(ClsMapRef cls) throws RDFException, DepoException {
        // construct a query object and run query based on passed cls
        Resource clsResource = getModel().getResource(cls.getMaprefUri());
        Resource parentCls;
        if (clsResource.hasProperty(RDFS.subClassOf)) {
            Statement stmt = clsResource.getProperty(RDFS.subClassOf);
            parentCls = stmt.getResource();
            if (parentCls.equals(RDFS.Resource)) {
                logger.debug("Reached top of inheritance hierarchy at RDFS.Resource");
                return;
            }
            if(parentCls.getURI().equals(clsResource.getURI())) {
                logger.error("Found self reference in rdfs:subClassOf: " + clsResource.getURI());
                return;
            }
            if (parentCls.hasProperty(RDFS.label)) {
                String label = parentCls.getProperty(RDFS.label).getString();
                superclasses.add(new EntityCls(getMap(), label, parentCls.toString()));
            } else {
                throw new DepoException(DepoErrorCodes.MAP_QUERY_ERROR, 0,
                        "no label found for parent class resource: " + parentCls.toString());
            }
        } else {
            // if no parent found, then bail out to prevent infinite recursion
            return;
        }
        String label = parentCls.getProperty(RDFS.label).getString();
        // make recursive query to this method with next parent class
        Cls pCls = new EntityCls(this.map, label, parentCls.toString());
        this.rexec(pCls);
    }
}

