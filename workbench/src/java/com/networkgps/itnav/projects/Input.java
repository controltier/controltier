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
// $Id: Input.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import java.util.Vector;


import org.apache.commons.scaffold.lang.Tokens;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.LabelValueBean;


/**
* Retrieve Project Form Input from User
*
* @author Chuck Scott
*/
public class Input extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Input.class.getName());

    /**
    *  Find an resource project
    */
    public Object go() throws Exception {

        Bean entity = new Bean();
        
        // Package it for the web tier
        ProcessResult result = new ProcessResultBase(this);
        result.setName("projectForm");
        //result.setData(this);
        result.setScope("request");
        result.setSingleForm(true);
        result.setData(entity);
        
        return (Object) result;
    }
    
} 

