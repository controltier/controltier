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
// $Id: List.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.instances;

import org.apache.log4j.Logger;

import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;
import org.apache.commons.scaffold.util.LabelValueBean;


/**
 * List all Instances
 *
 * @author Alex Honor
 */
public class List extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(List.class.getName());
    
    /*
     *  Find all instances for specified class and project
     */
    public Object go() throws Exception {

        String project = getFrameworkProject();
        if ( null==project ) {
            throw new ParameterException("Project not specified");
        }

        ArrayList instances = new ArrayList();
        saveResult("INSTANCES", getInstances(), instances);
        
        // package it up data for the web 
        ProcessResult results = new ProcessResultBase(instances);
        results.setAggregate(true);
        return (Object) results;
    }

    private void saveResult(String name, java.util.List items, java.util.List classes) {
        ProcessResult result = new ProcessResultBase(items);
        logger.debug("adding "+name+" to result");
        result.setName(name);
        result.setScope("request");
        classes.add(result);
    }

    private java.util.List getInstances() throws ResourceException {
        java.util.List instances = new ArrayList();
        Collection found = Access.list( getFrameworkProject() );
        for (Iterator iter = found.iterator(); iter.hasNext(); ) {
            Bean ent = (Bean)iter.next();
            instances.add( ent );
        }
        return instances;
    }
} 

