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
// $Id: Input.java 9759 2010-01-27 22:02:40Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;


/**
 * Retrieve Instance Form Input from User
 *
 * @author Alex Honor
 */
public class Input extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Input.class.getName());

    /**
     * Find an entity instance
     */
    public Object go() throws Exception {

        String projectName = getFrameworkProject();
        String resourceType = getResourceType();
        String maprefUri = getMaprefUri();
        String resourceOrder = getResourceOrder();
        if (null == projectName) {
            throw new ParameterException("FrameworkProject not specified");
        }
        if (null != getResourceName() && null != getResourceType()) {
            maprefUri = Access.getMaprefUri(getResourceName(), getResourceType(), getFrameworkProject());
        }

        ArrayList aggregate = new ArrayList();

        // object to return
        Bean entity = null;
        logger.debug("execute called in " + this.getClass().getName());
        // Check if a new entity should be created
        if (null == maprefUri && null != resourceType) {

            // Create a new instance bean
            boolean isListing = false;
            entity = Access.createResourceEntity(maprefUri,
                                                 resourceType,
                                                 projectName, this, isListing);
            if (null == entity.getResourceEntity().getResourceName()
                    || "".equals(entity.getResourceEntity().getResourceName())) {
                String instanceName = "a" + resourceType + "Instance";
                entity.getResourceEntity().setResourceName(instanceName);

                if (resourceOrder.equals("Node")) {
                    entity.getNodeEntity().setHostname(instanceName);
                }
            }

            if (null == entity.getResourceEntity().getDescription()
                    || "".equals(entity.getResourceEntity().getDescription())) {
                entity.getResourceEntity().setDescription("NONE");
            }
            if (resourceOrder.equals("Setting")) {
                com.networkgps.itnav.classes.Bean b = new com.networkgps.itnav.classes.Bean();
                b = com.networkgps.itnav.classes.Access.getClsFull(resourceType, projectName, b);
                entity.getSettingEntity().setSettingValueEncrypted(b.getClassEntity()
                                                                   .isSettingValueEncryptedDefaultTrue());
            }
        } else if (maprefUri != null) {
            logger.debug("instances.Input checking maprefuri: '" + maprefUri + "'");
            // re-consititute the existing instance
            boolean isListing = false;
            entity = Access.getInstance(maprefUri, projectName, this, isListing);
            // update context
            getContext().updateContext(projectName,

                                       entity.getResourceType(),
                                       maprefUri);

            if(entity.getResourceOrder().equals("Setting")){
                SettingEntity set = entity.getSettingEntity();
                if(set.isSettingValueEncrypted()){
                    String decrypted = Access.getSettingValueDecrypted(set.getMaprefUri(), set.getProject());
                    addToRequest("SETTING_VALUE_DECRYPTED", decrypted);
                }
            }

            Collection sc =  com.networkgps.itnav.autodoc.Access.find(projectName, maprefUri);
            logger.debug("Found " + sc.size() + " related transforms for this object");
            if (sc.size() > 0) {
                ProcessResult res = new ProcessResultBase(sc);
                res.setName("OBJECT_XFORMS_COL");
                res.setScope("request");
                aggregate.add(res);
            }
            int vcount=5;
            Collection vc = com.networkgps.itnav.version.Access.getObjectVersionHistory(projectName, maprefUri, vcount);
            logger.debug("Found " + vc.size() + " revisions for this object");
            if (vc.size() > 0) {
                ProcessResult res = new ProcessResultBase(vc);
                res.setName("VERSIONS");
                res.setScope("request");
                aggregate.add(res);
            }
            
        } else {
            throw new ParameterException("unknown paramater combination");
        }
        


        // Package it for the web tier
        ProcessResult result = new ProcessResultBase(entity);
        result.setName("instanceForm");
        result.setData(entity);
        result.setScope("request");
        result.setSingleForm(true);
        aggregate.add(result);

        //add bean to results to signal that the instance is locked
        if (maprefUri != null &&
                com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(projectName,
                                                                                 maprefUri)) {
            entity.setHistoryLocked(true);
        }


        ProcessResult aggResult = new ProcessResultBase(aggregate);
        aggResult.setAggregate(true);
        return (Object) aggResult;

    } //execute

} // Input

