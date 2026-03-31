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
// $Id: FindByClass.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * FindByClass all Instances
 *
 * @author Alex Honor
 */
public class FindByClass extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(FindByClass.class.getName());

    /*
     *  Find all instances for specified class and project
     */
    public Object go() throws Exception {

        // obtain parameters
        String project = getFrameworkProject();
        String resourceType = getResourceType();
        if (null == project || null == resourceType) {
            throw new ParameterException("Entity type not specified");
        }

        //update the context as necessary
        getContext().updateContext(project, resourceType);


        ArrayList instances = new ArrayList();
        //saveResult("INSTANCES", getDirectInstances(), instances);
        saveResult("INSTANCES", getInstances(), instances);
        saveResult("SUBCLASSES", getSubclasses(), instances);
        saveResult("SUPERCLASSES", getSuperclasses(), instances);

        // Create a ResourceEntity used by the Menu template
        boolean isListing = false;
        Bean b = Access.createResourceEntity((String) null, resourceType, project, this, isListing);
        b.setResourceType(resourceType);
        ProcessResult pr = new ProcessResultBase(b);
        pr.setName("instanceForm");
        instances.add(pr);

        addToRequest("searchType", "srchresult");
        // package them up data for the web 
        ProcessResult results = new ProcessResultBase(instances);
        results.setAggregate(true);
        return (Object) results;
    }

    private void saveResult(String name, java.util.List items, java.util.List classes) {
        ProcessResult result = new ProcessResultBase(items);
        logger.debug("adding " + name + " to result");
        result.setName(name);
        result.setScope("request");
        classes.add(result);
    }

    private java.util.List getSubclasses() throws ResourceException {
        java.util.List subclasses = new ArrayList();
        Collection found = com.networkgps.itnav.classes.Access.getDirectSubclasses(getResourceType(), getFrameworkProject());
        logger.debug("found " + found.size() + " subclasses");
        for (Iterator iter = found.iterator(); iter.hasNext();) {
            Bean ent = (Bean) iter.next();
            subclasses.add(ent);
        }
        return subclasses;
    }

    private java.util.List getSuperclasses() throws ResourceException {
        java.util.List supers = new ArrayList();
        Bean superclass = com.networkgps.itnav.classes.Access.getSuperclass(getResourceType(), getFrameworkProject());
        supers.add(superclass);

        return supers;
    }

    private java.util.List getDirectInstances() throws ResourceException {
        java.util.List instances = new ArrayList();
        Collection found = Access.getDirectInstances(getResourceType(), getFrameworkProject());
        for (Iterator iter = found.iterator(); iter.hasNext();) {
            Bean ent = (Bean) iter.next();
            instances.add(ent);
        }
        return instances;
    }

    private java.util.List getInstances() throws ResourceException {
        Collection found = Access.getInstances(getResourceType(), getFrameworkProject());
        logger.debug("got " + found.size() + " instances of class: " + getResourceType());
        return new ArrayList(found);
    }
} 

