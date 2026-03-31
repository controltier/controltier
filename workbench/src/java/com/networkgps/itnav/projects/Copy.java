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
// $Id: Copy.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import java.util.ArrayList;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;
import org.apache.commons.scaffold.util.LabelValueBean;

import org.opendepo.depo.context.ContextPath;

/**
* Copy a project. 
*
* @author Alex Honor
*/
public class Copy extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Store.class.getName());

    public boolean shouldForkProcess(){
        return true;
    }
    
    public String getProcessDescription(){
        return "Copying Project \""+getFrameworkProject() +"\" to new Project \""+getName()+"\"";
    }
    
    public String getProcessTitle(){
        return "Copying Project";
    }
    /**
    *  Find a ViewDoc by its document ID
    */
    public Object go() throws Exception {
        String depoName = getFrameworkProject(); // the project to copy
        String name = getName(); // the name of the new project
        String author = getAuthor();
        String copyContent = getCopyContent();
        String description = getDescription();
        if (  null==depoName || null==name) {
            throw new ParameterException("Parameters incomplete");
        }

        if ( null==author || author.equals("") ) {
            throw new ParameterException("Author not specified");
        }

        logger.debug("Source project name: "+depoName+" New project name: "+name+" Copy format: "+copyContent);
        Access.copyProject(this);
        Bean docbean = Access.deserializeProjectDoc(name);
        getContext().updateContext(name);
        Integer nAutoDocs = new Integer( Access.countAutoDocs(name) );
        LabelValueBean autodocCountBean = new LabelValueBean("AutoDocs", nAutoDocs.toString());

        ArrayList resultList = new ArrayList();
        saveResult("autodocCount", autodocCountBean, resultList);

        // Reset the PROJECT list
        saveResult("PROJECT", Access.getFrameworkProjects(), resultList);

        ProcessResult result = new ProcessResultBase(docbean);
        result.setName("projectForm");
        result.setData( docbean );
        result.setScope("request");
        resultList.add( result );

        ProcessResult results = new ProcessResultBase(resultList);
        results.setAggregate(true);

        return results;
    }

    private void saveResult(String name, java.util.List items, java.util.List list) {
        ProcessResult result = new ProcessResultBase(items);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.APPLICATION);
        list.add(result);
    }

    private void saveResult(String name, LabelValueBean bean, java.util.List list) {
        ProcessResult result = new ProcessResultBase(bean);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.REQUEST);
        list.add(result);
    }

    
}
