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
// $Id: Create.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.log4j.Logger;


/**
 * Retrieve Instance Form Input from User
 *
 * @author Alex Honor
 */
public class Create extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Input.class.getName());

    /**
     * Find an entity instance
     */
    public Object go() throws Exception {

        // obtain parameters
        String projectName = getFrameworkProject();
        String resourceType = getResourceType();
        validProject();

        if (null == resourceType || "".equals(resourceType.trim())) {
            throw new ParameterException("unknown paramater combination");
        }
        // object to return
        Bean entity = null;

        // a new entity should be created
            
        // Create a new instance bean
        boolean isListing = false;
        entity = Access.createResourceEntity(null, resourceType, projectName, this, isListing);
        if (null == entity.getResourceEntity().getResourceName()
                || "".equals(entity.getResourceEntity().getResourceName())) {
            entity.getResourceEntity().setResourceName("a" + resourceType + "Instance");
            if (null != entity.getNodeEntity()) {
                entity.getNodeEntity().setResourceName("a" + resourceType + "Node");
                entity.getNodeEntity().setHostname("a" + resourceType + "Node");
            }
        }

        if (entity.getResourceOrder().equals("Setting")) {
            com.networkgps.itnav.classes.Bean b = new com.networkgps.itnav.classes.Bean();
            b = com.networkgps.itnav.classes.Access.getClsFull(resourceType, projectName, b);
            entity.getSettingEntity().setSettingValueEncrypted(b.getClassEntity()
                                                               .isSettingValueEncryptedDefaultTrue());
        }
        // Initialize description to Type's if possible
        if (null == entity.getResourceEntity().getDescription()
                || "".equals(entity.getResourceEntity().getDescription())) {
            final String clsDesc = entity.getClassEntity().getDescription();
            if (null != clsDesc || ! "".equals(clsDesc)) {
                entity.getResourceEntity().setDescription(clsDesc);
            } else {
               entity.getResourceEntity().setDescription("NONE");
            }
        }

        if(null!=getDispatchForward()){
            entity.setDispatchForward(getDispatchForward());
        }else{
            entity.setDispatchForward("type");
        }
        addToRequest("instanceForm", entity);

        return null;
    }

}

