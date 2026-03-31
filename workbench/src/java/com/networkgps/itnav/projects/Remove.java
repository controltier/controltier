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
// $Id: Remove.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;
import org.apache.commons.scaffold.lang.ResourceException;



/**
* Insert or update a ProjectDoc 
*
* @author Alex Honor
*/
public class Remove extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Remove.class.getName());

    public boolean shouldForkProcess(){
        return true;
    }
    
    public String getProcessDescription(){
        return "Archiving and removing project "+getFrameworkProject();
    }
    public String getProcessTitle(){
        return "Removing Project";
    }
    
    /**
    *  Remove a ProjectDoc by its document ID
    */
    public Object go() throws Exception {

        // obtain parameters
        String name = getFrameworkProject();
        if ( null==name ) {
            throw new ParameterException("Project name not specified");
        }
        setAuthor(getContext().getUserName());

        // Call the biz layer to remove the doc, if runtime exception is caught, log error and retry.
        // throw ResourceException if necessary.
        try {
           Access.removeProject( this );
        } catch (RuntimeException e1) {
           String msg = "XMLDB RuntimeException during removal of project " + name
	       + " error: " +
                         e1.getMessage() + " retrying removal";
           logger.error(msg, e1);
           try {
              Access.removeProject( this );
           } catch (RuntimeException e2) {
              logger.error("XMLDB RuntimeException, 2nd try, can't remove project " + 
                            name + " error: " + e2.getMessage(), e2);
              throw new ResourceException("Runtime Exception during removal of project "
					  + name, e2);
           }

        } 
        //update the context as necessary
        getContext().refreshProject();

        ProcessResult result = new ProcessResultBase(this);
        result.setName("projectForm");
        result.setData( this );
        result.setScope("request");
        result.setSingleForm(false);

        // Reset the PROJECT list
        ArrayList projectList = new ArrayList();
        //saveResult("PROJECT", Access.getFrameworkProjects(), projectList);

        projectList.add( result );
        ProcessResult results = new ProcessResultBase(projectList);
        results.setAggregate(true);
        return results;
    }

    private void saveResult(String name, java.util.List items, java.util.List list) {
        ProcessResult result = new ProcessResultBase(items);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.APPLICATION);
        list.add(result);
    }
} 

