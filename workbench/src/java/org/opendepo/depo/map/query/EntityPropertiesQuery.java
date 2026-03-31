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
// $Id: EntityPropertiesQuery.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.MapRef;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;


/**
 * Query the Map to lookup the order for a given class
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class EntityPropertiesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(EntityPropertiesQuery.class.getName());

    // Class object we'll use to use as point of reference for query
    private Collection properties = null;
    private String resourceMaprefUri = null;

    // Constructor
    public EntityPropertiesQuery(ExtMap map, Model model, MapRef instance) {
        super(map, model);
        this.resourceMaprefUri = instance.getMaprefUri();

        this.properties = new ArrayList();
    }

    // returns a Collection of HashMap objects
    public synchronized Collection exec() {

        Model model = getModel();

        // get resource entity from this object's resourceMaprefUri in one big fat try block, thanks to jena!
        try {
            Resource anEntity = model.getResource(this.resourceMaprefUri);

            // get a list of this resource's properties and interate
            StmtIterator iter = anEntity.listProperties();
            while (iter.hasNext()) {

                // get each property as a statement and break it down to subj, pred, and obj.
                Statement stmt = iter.nextStatement();
                Resource subject = stmt.getSubject();
                Property predicate = stmt.getPredicate();
                RDFNode object = stmt.getObject();

                if (predicate.equals(RDF.type)) {
                    continue;
                }
                // hash values which will be keyed by type, label, and maprefUri respectively
                String rdfType = null;
                String rdfPred = null;
                String rdfLabel = null;
                String rdfMaprefUri = null;

                // determine whether resource or literal and determine hash values
                // if resource, rdfType is "resource", rdfMaprefUri is the resource's string rep
                //    and rdfLabel is the rdf:type's object string rep of subject rdfMaprefUri.
                // if literal, rdfType is "literal", rdfMaprefUri is null, and rdfLabel is object string rep
                //    of this literal.
                if (predicate.getURI().equals(Types.resources.getURI()) && object.canAs(Resource.class)) {
                    Resource nextResource = (Resource) object.as(Resource.class);
                    logger.debug("EntityPropertiesQuery.exec(): encountered RDF Resource: " + object.toString());
                    rdfType = "resource";
                    rdfPred = predicate.toString();
                    rdfMaprefUri = nextResource.getURI();
                    if(nextResource.hasProperty(RDF.type)){
                        rdfLabel = nextResource.getProperty(RDF.type).getObject().toString();
                    }
                    // should be throw exception if we can't determine label here?
                    if (rdfLabel == null) {
                        logger.debug("EntityPropertiesQuery.exec(): Unable to determine type for this resource");
                    } else {
                        logger.debug("EntityPropertiesQuery.exec(): this resource has type:  " + rdfLabel);
                    }
                } else  if (predicate.getURI().equals(Types.references.getURI()) && object.canAs(Resource.class)) {
                    Resource nextResource = (Resource) object.as(Resource.class);
                    logger.debug("EntityPropertiesQuery.exec(): encountered RDF Resource: " + object.toString());
                    rdfType = "resource";
                    rdfPred = predicate.toString();
                    rdfMaprefUri = nextResource.getURI();
                    if(nextResource.hasProperty(RDF.type)){
                        rdfLabel = nextResource.getProperty(RDF.type).getObject().toString();
                    }
                    // should be throw exception if we can't determine label here?
                    if (rdfLabel == null) {
                        logger.debug("EntityPropertiesQuery.exec(): Unable to determine type for this resource");
                    } else {
                        logger.debug("EntityPropertiesQuery.exec(): this resource has type:  " + rdfLabel);
                    }
                } else if (object.canAs(Literal.class)) {
                    logger.debug(
                            "EntityPropertiesQuery.exec(): " + predicate.toString() + " RDF Literal: " + object.toString());
                    rdfType = "literal";
                    rdfPred = predicate.toString();
                    rdfMaprefUri = null;
                    rdfLabel = ((Literal)object.as(Literal.class)).getValue().toString();
                } else {
                    // this should never happen!!
                    assert false:"EntityPropertiesQuery.exec(): encountered unknown RDF object: " + object.toString();
                    logger.debug("EntityPropertiesQuery.exec(): encountered unknown RDF object: " + object.toString());
                    continue;
                }

                // create hash and add to property list
                HashMap hashMap = new HashMap();
                hashMap.put("type", rdfType);
                hashMap.put("predicate", rdfPred);
                hashMap.put("label", rdfLabel);
                hashMap.put("maprefUri", rdfMaprefUri);
                this.properties.add(hashMap);
            }
        } catch (RDFException e) {
            logger.debug("EntityPropertiesQuery.exec(): caught RDFException model.getResource() for uri " +
                         this.resourceMaprefUri);
            logger.error("EntityPropertiesQuery.exec(): message " + e.getMessage());
        }


        return new HashedResourcesSortFilter(this.properties).getResults();
        //return this.properties;
    }

}
