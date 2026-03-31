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
// $Id: GetInstanceCountIndirect.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.log4j.Logger;
import org.apache.struts.action.ActionErrors;


/**
 * Adds the TYPE_INSTANCE_COUNT bean to the request, containing an Integer with the number of instances of the current
 * entity class.
 * @author Greg Schueler
 */

public class GetInstanceCountIndirect extends Bean {



    // the log4j logging object
    static Logger logger = Logger.getLogger(GetInstanceCountIndirect.class.getName());

    /**
     *
     */
    public Object go() throws Exception {

        ActionErrors errors = new ActionErrors();
        

        String resourceType = getResourceType();
        String project = getFrameworkProject();

        if (null == project || null == resourceType) {
            throw new ParameterException("project and resourceType params incomplete");
        }
        
        //Don't update context

        Integer count = new Integer(com.networkgps.itnav.instances.Access.indirectCountByType(project, resourceType));

        addToRequest("TYPE_INSTANCE_COUNT", count);

        return null;

    }

}

