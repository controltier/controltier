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
// $Id: Archive.java 7989 2008-03-26 23:30:52Z gschueler $
//
package com.networkgps.itnav.projects;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;



/**
* 
*
* @author Chuck Scott
*/
public class Archive extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Archive.class.getName());

    public boolean shouldForkProcess(){
        return true;
    }
    
    public String getProcessDescription(){
        return "Creating PAR archive of project "+getName();
    }
    
    public String getProcessTitle(){
        return "Creating Project Archive";
    }
    
    /**
    *  Archive a Project 
    */
    public Object go() throws Exception {
        String name = getName();
        if ( null==name ) {
            throw new ParameterException("Project name not specified");
        }

        // Call the biz layer to archive the doc
        logger.debug("Archiving project " + name);
        setAuthor(getContext().getUserName());
        String archiveId = Access.archiveProject(name, getContext().getUserName(), this);
        this.setArchiveId(archiveId);
        ProcessResult result = new ProcessResultBase(this);
        result.setName("projectForm");
        result.setData( this );
        result.setScope("request");
        result.setSingleForm(false);

        // Reset the DIRENT list
        List archiveList = new ArrayList();
        List l = Access.getArchiveDirParEnts(name);
        saveResult("DIRENT", l , archiveList);
        archiveList.add( result );
        ProcessResult results = new ProcessResultBase(archiveList);
        results.setAggregate(true);
        return results;
    }

    private void saveResult(String name, List items, List list) {
        ProcessResult result = new ProcessResultBase(items);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.REQUEST);
        list.add(result);
    }


} 

