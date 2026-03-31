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
// $Id: ColonyUpdate.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.classes;

import com.networkgps.itnav.instances.ClassEntity;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;

import java.util.ArrayList;
import java.util.List;

/**
 * Colony action bean for storing a class definition.
 * @author alexh
 */

public class ColonyUpdate extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ColonyUpdate.class.getName());
    
    public Object go() throws Exception {


        String project = getFrameworkProject();
        if (null==project) {
            throw new ParameterException("project param not specified.");
        }

        String resourceType = getResourceType();
	if (null==resourceType) {
	    throw new ParameterException("resourceType param not specified.");
	}

       String resourceSupertype = getResourceSupertype();
	if (null==resourceSupertype) {
	    throw new ParameterException("resourceSupertype param not specified.");
	}
        // don't allow any circular relations
        if (resourceType.equals(resourceSupertype)) {
            throw new ParameterException("Can't have type that has itself as its Supertype.");
        }




        ClassEntity ce = getClassEntity();
        // strip white space off name
        ce.setResourceType(removeWhitespace(resourceType));

	// check to see if it  exists
        boolean exists = Access.existsCls(project, resourceType);
	if (!exists) {
	   logger.error("Failed updating type. Type '" + resourceType + "' does not exist." );
	   throw new ResourceException("Failed updating type. Type '" + resourceType
				       + "' does not exist.");
	}

	// check to see if it is locked.
       if (com.networkgps.itnav.version.Access.isTypeVersionHistoryLocked(project,
									  resourceType)) {
	   logger.debug("Cannot modify type: version history is locked");
	   throw new ResourceException("Cannot modify type " + resourceType,
				       new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
							 "Version History is locked for Type: "
							 + resourceType));
       } 
       
       List resultAggregation = new ArrayList(); // to contain results
       try {
           Access.storeCls(this, getContext().getUserName(), ce.getComment());
           ProcessResult result = new ProcessResultBase(this);
           result.setName("clsForm");
           result.setData(this);
           result.setScope("request");
           resultAggregation.add(result);
           addColonyResponse(Boolean.TRUE, "Type updated successfully.",
                             resultAggregation);
       } catch (ResourceException e) {
	   logger.error("Failed updating type: " + e.getMessage());
	   throw new ResourceException("Failed updating type: " +e.getMessage());
       }


       
        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;

    }
    
} 

