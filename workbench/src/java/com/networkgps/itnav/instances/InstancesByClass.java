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
// $Id: InstancesByClass.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * Adds a list of RESOURCES to the request containing the direct instances for a give type.  Does NOT update the context.
 * Used by /instances/TypeInstancesFragment action. 
 *
 * @author Greg Schueler
 */
public class InstancesByClass extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(InstancesByClass.class.getName());

    private boolean includeIndirectInstances;
    /*
     *  Find all instances for specified class and project
     */
    public Object go() throws Exception {
        validProject();
        // obtain parameters
        String project = getFrameworkProject();
        String resourceType = getResourceType();
        if (null == project || null == resourceType) {
            throw new ParameterException("Entity type not specified");
        }

        //note: don't update the context

        Collection instances = isIncludeIndirectInstances()
                               ? Access.getInstances(getResourceType(), getFrameworkProject(), true, true)
                               : Access.getDirectInstances(getResourceType(), getFrameworkProject(), true, true);
        ;
        addToRequest("RESOURCES", instances);

        // Create a ResourceEntity used by the Menu template
        boolean isListing = false;
        Bean b = Access.createResourceEntity((String) null, resourceType, project, this, isListing);
        b.setResourceType(resourceType);

        addToRequest("instanceForm", b);
        
        return null;
    }


    public boolean isIncludeIndirectInstances() {
        return includeIndirectInstances;
    }

    public void setIncludeIndirectInstances(boolean includeIndirectInstances) {
        this.includeIndirectInstances = includeIndirectInstances;
    }
}

