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
// $Id: UnlockInput.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;


/**
 * The UnlockInput action class for the Unlock action.
 * <p/>
 * This bean loads the Entity data, and checks if the history is locked. Sets the doLockAction property of the
 * InstanceForm bean to false to perform an UNLOCK operation.
 *
 * @author Greg Schueler
 */
public class UnlockInput extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(UnlockInput.class.getName());

    /**
     * Retrieve a comment from the user in the Instance Form for unlocking the version history for an instance.
     */
    public Object go() throws Exception {

        String projectName = getFrameworkProject();
        if (null == projectName) {
            throw new ParameterException("Project name not specified");
        }
        String resourceType = getResourceType();
        if (null == resourceType) {
            throw new ParameterException("Type not specified");
        }

        String maprefUri = getMaprefUri();
        if (null == maprefUri) {
            throw new ParameterException("Mapref not specified");
        }
        // object to return
        // re-consititute the existing instance
        boolean isListing = false;
        Bean entity = Access.getInstance(maprefUri, projectName, this, isListing);
        //if locked set the bean
        entity.setHistoryLocked(
                com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(projectName, entity.getMaprefUri()));
        
        //perform an UNLOCK
        entity.setDoLockAction(false);
  
        // Package it for the web tier
        ProcessResult result = new ProcessResultBase(entity);
        result.setName("instanceForm");
        result.setScope("request");
        result.setSingleForm(true);
        result.setData(entity);

        return (Object) result;
    }
} 

