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
// $Id: ClassOfQuery.java 9886 2010-04-13 01:26:19Z ahonor $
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
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.Map;
import org.opendepo.depo.map.Utility;


/**
 * Query the Map checking to see if specified class is subclass of specified parent class. Assumes single inheritance
 * model!
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class ClassOfQuery {
    static Logger logger = Logger.getLogger(ClassOfQuery.class.getName());

    // reference to a map populated with schema data
    private Map map = null;
    private Model model = null;
    // Class objects we'll use to use as starting point and reference for recursive query
    private ClsMapRef rootCls = null;
    private ClsMapRef childCls = null;
    // boolean returned
    private boolean isClassOf = false;


    /*
     * Constructor, map, childCls and rootCls
     */
    public ClassOfQuery(Map map, Model model, ClsMapRef childCls, ClsMapRef rootCls) {
        setMap(map);
        setModel(model);
        this.childCls = childCls;
        this.rootCls = rootCls;
    }

    void setMap(Map map) {
        this.map = map;
    }

    Map getMap() {
        return this.map;
    }

    void setModel(Model model) {
        this.model = model;
    }

    Model getModel() {
        return model;
    }

    /*
     *returns a true if child class is a subclass of parent class
     */
    public synchronized boolean exec() throws DepoException {
        try {
            Resource childClsResource = getModel().getResource(this.childCls.getMaprefUri());
            // check to first see child class is indeed a subclass
            if (getModel().contains(childClsResource, RDFS.subClassOf)) {
                // recursively go up the inheritance hierarchy
                rexec(this.childCls);
            } else {
                return isClassOf; // return default false. no point in continuing
            }
        } catch (RDFException e) {
            logger.error("Failed querying for parent class:" + e.toString());
            throw new DepoException(DepoErrorCodes.MAP_QUERY_ERROR, 0, e.toString());
        }
        return isClassOf;
    }

    /*
     * recursive function to iterate up the inheritance hierarchy
     * TODO: use Jena RDFS reasoner to do it
     */
    private void rexec(ClsMapRef cls) throws RDFException {
        // construct a query object and run query based on passed cls
        Resource clsResource = getModel().getResource(cls.getMaprefUri());
        Resource parentCls = null;
        if (clsResource.hasProperty(RDFS.subClassOf)) {
            Statement stmt = clsResource.getProperty(RDFS.subClassOf);
            parentCls = stmt.getResource();
        } else {
            // if no parent found, then bail out to prevent infinite recursion
            //logger.debug(this.childCls.getMaprefUri() +" not classOf "+ this.rootCls.getMaprefUri());
            return;
        }

        // If you have a parent class and it matches the one we are looking for, we're done.
        String clsUri = clsResource.getURI();
        if (clsUri.equals(this.rootCls.getMaprefUri())) {
            this.isClassOf = true;
        } else {
            if(parentCls.getLocalName().equals(clsResource.getLocalName())) {
                return;
            }
            // make recursive query to this method with next parent class
            this.rexec(Utility.clsMapRef(parentCls.getLocalName(), parentCls.getURI()));
        }
    }
}

