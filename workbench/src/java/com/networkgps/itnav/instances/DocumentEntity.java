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
// $Id: DocumentEntity.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.Cls;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.HashMap;
import java.util.Iterator;


/**
 * DocumentEntity
 *
 * @author Alex Honor
 * @version $Revision: 9673 $ $Date: 2010-01-10 19:09:08 +0100 (Sun, 10 Jan 2010) $
 */
public class DocumentEntity extends ResourceEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(DocumentEntity.class.getName());

    /**
     * Constructor
     *
     * @param view
     *
     * @since			JDK1.3
     */

    public DocumentEntity(String maprefUri) {
        super(maprefUri);
    }

    private String createDate = "";

    public String getCreateDate() {return this.createDate;}

    public void setCreateDate(String date) {this.createDate = date;}

    private String docName = "";

    public String getDocName() {return this.docName;}

    public void setDocName(String name) {this.docName = name;}

    private String docType = "";

    public String getDocType() {return this.docType;}

    public void setDocType(String type) {this.docType = type;}

    private String proximityConstraint = "";

    public String getProximityConstraint() {return this.proximityConstraint;}

    public void setProximityConstraint(String length) {this.proximityConstraint = length;}

    private String directionConstraint = "";

    public String getDirectionConstraint() {return this.directionConstraint;}

    public void setDirectionConstraint(String orientation) {this.directionConstraint = orientation;}

    private String about = "";

    public String getAbout() {return this.about;}

    public void setAbout(String about) {this.about = about;}

    // Use ContextPath ?
    private String targetClass = "";

    public String getTargetClass() {return this.targetClass;}

    public void setTargetClass(String targetClass) {this.targetClass = targetClass;}

    private String targetInstance = "";

    public String getTargetInstance() {return this.targetInstance;}

    public void setTargetInstance(String targetInstance) {this.targetInstance = targetInstance;}

    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateProperties(ExtMap map) throws ResourceException {
        super.populateProperties(map);

        for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

            HashMap hashMap = (HashMap) iter.next();

            String pred = (String) hashMap.get("predicate");

            if (pred.equals(KM.document_file_created.getURI())) {
                setCreateDate((String) hashMap.get("label"));
            }
            if (pred.equals(KM.document_file_name.getURI())) {
                setDocName((String) hashMap.get("label"));
            }
//            ???
//            if ( pred.equals( ONTOLOGY + "docType" ) ) {
//                setDocType( (String)hashMap.get( "label" ) ) ;
//            }
            if (pred.equals(KM.context_proximity.getURI())) {
                setProximityConstraint((String) hashMap.get("label"));
            }
            if (pred.equals(KM.context_direction.getURI())) {
                setDirectionConstraint((String) hashMap.get("label"));
            }
//            ???
//            if ( pred.equals( ONTOLOGY + "about" ) ) {
//                setAbout( (String)hashMap.get( "maprefUri" ) ) ;
//            }

            if (pred.equals(KM.context_target.getURI())) {
                try {
                    String targetUri = (String) hashMap.get("maprefUri");
                    Instance in = map.getInstance(Utility.instanceRef(targetUri));
                    String tClass = in.getResourceType();
                    setTargetClass(tClass);
                    setTargetInstance(targetUri);
                } catch (DepoException e) {
                    logger.debug("Error retrieving transform target: " + e.getMessage(), e);
                    throw new ResourceException(e);
                }

            }
        }
    }


    public void store(ExtMap map) throws ResourceException {
        super.store(map);
        try {
            Instance inst = map.getInstance(Utility.instanceRef(getMaprefUri()));
            Cls orderCls = map.getCls(KM.Transform.getURI());
            inst.setProperty(map.getProp(Types.Resource.getURI()), orderCls);
//REFACTOR
//            inst.setProperty(map.getProp( ONTOLOGY + "create-date" ),
//                                            getCreateDate() );
//            inst.setProperty(map.getProp( ONTOLOGY + "docName" ),
//                                            getDocName() );
//            inst.setProperty(map.getProp( ONTOLOGY + "docType" ),
//                                            getDocType() );
//            inst.setProperty(map.getProp( ONTOLOGY + "proximityConstraint" ),
//                                            getProximityConstraint() );
//            inst.setProperty(map.getProp( ONTOLOGY + "directionConstraint" ),
//                                            getDirectionConstraint() );
//            inst.setProperty(map.getProp( ONTOLOGY + "about" ),
//                                            getAbout() );
//            inst.setProperty(map.getProp( ONTOLOGY + "targetClass" ),
//                                            getTargetClass() );
//            inst.setProperty(map.getProp( ONTOLOGY + "targetInstance" ),
//                                            getTargetInstance() );

        } catch (DepoException e) {
            throw new ResourceException("Failed storing document entity: " + e.getMessage());
        }
    }


}

