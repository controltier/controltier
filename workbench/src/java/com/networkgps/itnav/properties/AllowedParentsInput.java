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
// $Id: AllowedParentsInput.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.properties;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

import org.apache.log4j.Logger;

import org.apache.commons.scaffold.lang.Tokens;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.LabelValueBean;


/**
* AllowedParentsInput action class
*
* @author Alex Honor
*/
public class AllowedParentsInput extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(AllowedParentsInput.class.getName());

    /**
    *  Find an entity instance and retrieve it so its resources can be edited
    */
    public Object go() throws Exception {

        String project = getFrameworkProject();
        String maprefUri = getMaprefUri();
        String resourceType = getResourceType();
        if ( null==project )
            throw new ParameterException("Project parameter unspecified");
        if ( null==maprefUri )
            throw new ParameterException("Property maprefUri unspecified");
        if ( null==resourceType )
            throw new ParameterException("Type name not specified");

        List resultAggregation = new ArrayList();

        Bean property = Access.getInstanceWithAllowedParents(maprefUri, resourceType, project);
        // Package it for the web tier
        ProcessResult result = new ProcessResultBase(property);
        result.setData(property);
        result.setName("propertyForm");
        result.setScope("request");
        result.setSingleForm(true);
        resultAggregation.add( result );

        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
    }
    
} 

