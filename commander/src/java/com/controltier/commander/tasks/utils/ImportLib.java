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

/*
* ImportLib.java
* 
* User: greg
* Created: Jul 27, 2007 12:12:23 PM
* $Id$
*/
package com.controltier.commander.tasks.utils;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Logger;

import java.io.File;
import java.util.HashMap;


/**
 * ImportLib uploads a Library (seed) Jar file to Workbench to be imported.  The "file" attribute should contain
 * the path to the Jar file.   The "project" attribute should identify the project to import the library into.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5690 $
 * @ant.task name="import-lib"
 */
public class ImportLib extends CommanderTaskBase {
    private static final String ITNAV_ACTION_PATH = "/projects/CommanderUploadSeed.do";
    public static final Logger logger = Logger.getLogger(ImportLib.class);

    private File file;

    public void validateAttributes(){
        setComment("");
        super.validateAttributes();
        if(null== getFile() || !getFile().exists()){
            throw new CtlException("libFile attribute must point to a library jar file");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        
        if (file.length() > Integer.MAX_VALUE) {
            throw new CtlException("Par file is larger than MAX_INT bytes: " + Integer.MAX_VALUE);
        }
        HashMap params = new HashMap();
        params.put("project", getFrameworkProject());

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, params, null, file);
        if (null == result) {
            setResponse(RESULT_FAILURE_CODE);
            if(isFailonerror()){
                throw new CtlException("Server response was empty");
            }
        } else if (result instanceof Wrapper) {

            if (!((Wrapper) result).booleanType()) {
                setResponse(RESULT_FAILURE_CODE);
                if(isFailonerror()){
                    throw new CtlException("Response was unexpected data type: " + result);
                }
            }else{
                boolean success = ((Wrapper)result).booleanValue();
                if(success){
                    if (null != getResponseMessage()) {
                        logger.info("Response: " + getResponseMessage());
                    }
                    setResponse(RESULT_SUCCESS_CODE);
                }else{
                    if (null != getResponseMessage()) {
                        logger.error("Response: " + getResponseMessage());
                    }
                    setResponse(RESULT_FAILURE_CODE);
                }
                
            }

        } else {
            setResponse(RESULT_FAILURE_CODE);
            if(isFailonerror()){
                throw new CtlException("Server response was unexpected type: " + result);
            }
        }
    }

    public File getFile() {
        return file;
    }

    public void setFile(File file) {
        this.file = file;
    }

}
