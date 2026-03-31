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
 * ImportPar.java
 * 
 * User: greg
 * Created: Aug 2, 2005 3:33:23 PM
 * $Id: ImportPar.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.tasks.utils;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.UploadParRequestImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Logger;

import java.io.File;
import java.util.HashMap;


/**
 * ImportPar uploads a PAR file to Workbench to be imported.  The "parFile" attribute should contain
 * the path to the PAR file.  The "overwrite" attribute should be either true or false (default false). The
 * "resultProperty" attribute is used as the name of a project property which is set to the name of the newly
 * imported project if it was successful.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 * @ant.task name="import-par"
 */
public class ImportPar extends CommanderTaskBase{
    private static final String ITNAV_ACTION_PATH = "/projects/CommanderUploadPar.do";
    public static final Logger logger = Logger.getLogger(ImportPar.class);

    private File parFile;
    private boolean overwrite;

    public void validateAttributes(){
        if(null==getParFile() || !getParFile().exists()){
            throw new CtlException("parFile attribute must point to a par file");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        UploadParRequestImpl im = new UploadParRequestImpl();
        im.setHistoryComment(getComment());
        im.setOverwrite(isOverwrite());

        if (parFile.length() > Integer.MAX_VALUE) {
            throw new CtlException("Par file is larger than MAX_INT bytes: " + Integer.MAX_VALUE);
        }
        
        HashMap params = new HashMap();
        params.put("historyComment", getComment());
        if(isOverwrite()){
            params.put("importOption", "overwrite");
        }

        /*
         * Send the request bean and the file as a multipart request.
         */
        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, im, parFile);
        if (null != getResponseMessage()) {
            logger.info("Response: " + getResponseMessage());
        }
        if (null == result) {
            throw new CtlException("Server response was empty");
        } else if (result instanceof Wrapper) {
            setResponse(RESULT_SUCCESS_CODE);
            if (!((Wrapper) result).stringType()) {
                throw new CtlException("Response was unexpected data type: " + result);
            }
            String projectName = ((Wrapper) result).stringValue();
            if (null != getResultproperty()) {
                getProject().setProperty(getResultproperty(), projectName);
            }
        } else {
            throw new CtlException("Server response was unexpected type: " + result);
        }
    }

    public File getParFile() {
        return parFile;
    }

    public void setParFile(File parFile) {
        this.parFile = parFile;
    }

    public boolean isOverwrite() {
        return overwrite;
    }

    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }
}
