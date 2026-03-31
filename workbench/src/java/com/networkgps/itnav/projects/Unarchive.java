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
// $Id: Unarchive.java 9659 2010-01-09 23:24:18Z ahonor $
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



/**
* Unarchive's selected par, by identified by project name and archiveId and importing it
*
* @author Chuck Scott
*/
public class Unarchive extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Unarchive.class.getName());

    public boolean shouldForkProcess(){
        return true;
    }
    public String getProcessTitle(){
        return "Importing Project Archive";
    }
    public String getProcessDescription(){
        return "Importing project "+getImportName()+" from archive "+getArchiveId();
    }
    /**
    *  Unarchive a Project 
    */
    public Object go() throws Exception {
        // obtain parameters
        String impName = getImportName();
        if ( null==impName ) {
            throw new ParameterException("Project name not specified");
        }
        String archiveId = getArchiveId();
        if ( null==archiveId ) {
            throw new ParameterException("Project archiveId not specified");
        }
        String importOption = getImportOption();
        if(null==importOption || "".equals(importOption) ||
            (!"new".equals(importOption) && !"overwrite".equals(importOption) && !"replace".equals(importOption))){
                importOption="new";
        }
        setAuthor(getContext().getUserName());

        // Call the biz layer to unarchive the par
        logger.debug("Unarchiving project id" + archiveId + " with option "+importOption);
        Access.unarchiveProject( impName, archiveId,  importOption, this );
        getContext().updateContext(impName);
        ProcessResult result = new ProcessResultBase(this);
        result.setName("projectForm");
        result.setData( this );
        result.setScope("request");
        result.setSingleForm(false);

        // Reset the PROJECT list
        List projectList = new ArrayList();
        saveResult("PROJECT", Access.getFrameworkProjects(), projectList);

        projectList.add( result );
        ProcessResult results = new ProcessResultBase(projectList);
        results.setAggregate(true);
        return results;
    }

    private void saveResult(String name, List items, List list) {
        ProcessResult result = new ProcessResultBase(items);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.APPLICATION);
        list.add(result);
    }


} 

