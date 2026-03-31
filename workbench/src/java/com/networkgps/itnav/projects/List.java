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
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import java.util.Vector;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;


/**
 * List all Projects
 *
 * @author Alex Honor
 */
public class List extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(List.class.getName());
    
    /**
     *  Find a ViewDoc by its document ID
     */
    public Object go() throws Exception {
        String projectName = getFrameworkProject();
        
        if ( null==projectName ) {
            throw new ParameterException();
        }
         // Call the biz logic layer to list all documents in the ViewDoc project
 
        ProcessResult result = new ProcessResultBase(this);
        result.setName("projectForm");
        result.setScope("request");
        result.setSingleForm(true);
        return result;
    }     
} 

