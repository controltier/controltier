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
// $Id: LockInput.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;


/**
 * The LockInput action class for the Lock action.
 * <p/>
 * This bean loads the Entity data, and checks if the history is locked, passes that data to the web tier.  Sets the
 * doLockAction property of the InstanceForm bean to true.
 *
 * @author Greg Schueler
 */
public class LockInput extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(LockInput.class.getName());

    /**
     * Retrieve Instance Form LockInput from User
     */
    public Object go() throws Exception {

        String projectName = getFrameworkProject() == null ? getResourceEntity().getProject() : getFrameworkProject();
        if (null == projectName) {
            throw new ParameterException("Project name not specified");
        }
        String resourceType = getResourceType() == null ? getResourceEntity().getResourceType() : getResourceType();
        if (null == resourceType) {
            throw new ParameterException("Type not specified");
        }

        String maprefUri = getMaprefUri() == null ? getResourceEntity().getMaprefUri() : getMaprefUri();
        if (null == maprefUri) {
            throw new ParameterException("Mapref not specified");
        }
        // object to return
        // re-consititute the existing instance
        boolean isListing = false;
        Bean entity = Access.getInstance(maprefUri, projectName, this, isListing);
        
        //if locked set the bean's history locked value
        entity.setHistoryLocked(
                com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(projectName, entity.getMaprefUri()));
        
        //the action performed should be LOCK
        entity.setDoLockAction(true);
        
        // Package it for the web tier
        ProcessResult result = new ProcessResultBase(entity);
        result.setName("instanceForm");
        result.setScope("request");
        result.setSingleForm(true);
        result.setData(entity);

        return (Object) result;
    }
} 

