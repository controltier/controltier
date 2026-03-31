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
// $Id: Remove.java 9711 2010-01-15 21:16:10Z ahonor $
//
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;


/**
 * Remove class definition
 *
 * @author Alex Honor
 */
public class Remove extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Remove.class.getName());

    /**
     * Remove the specified class
     */
    public Object go() throws Exception {

        String project = getFrameworkProject();
        String resourceType = getResourceType();
        if (null == project || null == resourceType) {
            throw new ParameterException();
        }
        this.getClassEntity().setResourceType(resourceType);
        this.getClassEntity().setProject(project);
        this.getClassEntity().setAuthor(getContext().getUserName());
        if (com.networkgps.itnav.version.Access.isTypeVersionHistoryLocked(project, resourceType)) {

            logger.debug("attempted to remove class, but version history is locked");
            throw new ResourceException("Cannot remove Class " + resourceType + ": version History is locked");
        }
        //Check if there are direct instances before removing
        Collection found =
                com.networkgps.itnav.instances.Access.getDirectInstances(getResourceType(), getFrameworkProject());
        if (found.size() > 0) {
            //Objects of this class still exist...
            throw new ResourceException("Cannot remove Type " + resourceType + ": Objects of this Type still exist");
        }
        //Check if there are subclasses before removing
        Collection subclasses = Access.getDirectSubclasses(resourceType, project);
        if (null != subclasses && subclasses.size() > 0) {
            throw new ResourceException("Cannot remove Type " + resourceType + ": Subtypes of this Type still exist");
        }
        //Determine supertype
        Bean superbean = Access.getSuperclass(getResourceType(), getFrameworkProject());
        Access.removeCls(this);
        getContext().updateContext(getFrameworkProject(), superbean.getResourceType());
        ArrayList classes = new ArrayList();

        logger.debug("SetDepot setting menu tree");

        ProcessResult result = new ProcessResultBase(this);
        result.setName("clsForm");
        result.setData(superbean);
        result.setScope("request");
        classes.add(result);

        // Package it for the web tier
        ProcessResult results = new ProcessResultBase(classes);
        results.setAggregate(true);
        return (Object) results;
    }

} 

