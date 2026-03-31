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
 * ExportPar.java
 * 
 * User: greg
 * Created: Aug 8, 2005 2:48:57 PM
 * $Id: ExportPar.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.utils;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Logger;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.HashMap;


/**
 * ExportPar retrieves a PAR file for a project and writes it to a local file.
 * Required attribute: 'outputFile', the destination of the PAR file; 'project' the name of the project.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 */
public class ExportPar extends CommanderTaskBase{
    private static Logger logger = Logger.getLogger(ExportPar.class);

    private static final String ITNAV_PATH = "/projects/ExportProjectSynchronous.do";
    private static final String CONTENT_TYPE = "application/X-controltier-PAR";

    private File outputFile;

    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if (null == getOutputFile()) {
            throw new CtlException("attribute outputFile cannot be null");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        HashMap params = new HashMap();
        params.put("name", getFrameworkProject());
        params.put("project", getFrameworkProject());
        boolean success=false;
        try {
            makeWorkbenchRequest(ITNAV_PATH, params, new FileOutputStream(outputFile), CONTENT_TYPE);
            success = true;
            setResponse(RESULT_SUCCESS_CODE);
        } catch (FileNotFoundException e) {
            throw new CtlException("Unable to write to given filepath: " + outputFile.getAbsolutePath(), e);
        } finally{
            if(!success & outputFile.exists()){
                outputFile.delete();
            }
        }

    }

    public File getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(File outputFile) {
        this.outputFile = outputFile;
    }
}
