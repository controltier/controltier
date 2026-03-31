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
// $Id: Store.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.properties;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

/**
* Store action class 
*
* @author Alex Honor
*/
public class Store extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Store.class.getName());

    /**
    * Store the selected property to the map
    */
    public Object go() throws Exception {

        String project = getFrameworkProject();
        if ( null==project || "".equals(project.trim()) ) throw new ParameterException("project name not specified");
        String maprefUri = getMaprefUri();
        if ( null==maprefUri ) throw new ParameterException("property maprefUri not specified");
        String domainCls = getPropertyEntity().getDomainCls();
        if ( null==domainCls ) throw new ParameterException("property domain type not specified");

        logger.debug("storing property '"+maprefUri+"' to map for project: "+project);
        getPropertyEntity().setAuthor(getContext().getUserName());
        Access.store(this);

        //getContext().updateContext(getFrameworkProject(),domainCls);

	    setResourceType(domainCls);
        ProcessResult result = new ProcessResultBase(this);
        result.setData(this);
        result.setName("propertyForm");
        result.setScope("request");
        result.setSingleForm(true);
        addToRequest("SELECT_TAB", "property");
        
        return (Object) result;
    }     
} 

