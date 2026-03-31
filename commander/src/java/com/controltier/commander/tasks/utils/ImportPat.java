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
 * $Id: ImportPat.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.utils;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.UploadPatRequestImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Logger;

import java.io.File;


/**
 * ImportPat uploads a PAT file to Workbench to be imported.  The "patFile" attribute should contain
 * the path to the PAT file.  The "project" attribute should be the name of the project.
 * Referrers and Resources can be automatically matched via setting the autoReferrersMatch
 * and autoResourcesMatch attributes to "true". The
 * "resultProperty" attribute is used as the name of a project property which is set to the name of the newly
 * imported pattern if it was successful.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 * @ant.task name="import-pat"
 */
public class ImportPat extends CommanderTaskBase{
    private static final String ITNAV_ACTION_PATH = "/patterns/CommanderImportPat.do";
    public static final Logger logger = Logger.getLogger(ImportPat.class);

    private File patFile;
    private boolean autoResourceMatch;
    private boolean autoReferrerMatch;

    public void validateAttributes(){
        if(null==getFrameworkProject() || "".equals(getFrameworkProject().trim())){
            throw new CtlException("project attribute is missing or invalid");
        }
        if(null==getPatFile() || !getPatFile().exists()){
            throw new CtlException("patFile attribute must point to a pat file");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        UploadPatRequestImpl im = new UploadPatRequestImpl();
        im.setHistoryComment(getComment());
        im.setProject(getFrameworkProject());
        im.setAutomaticReferrerMatch(isAutoReferrerMatch());
        im.setAutomaticResourceMatch(isAutoResourceMatch());

        if (patFile.length() > Integer.MAX_VALUE) {
            throw new CtlException("file is larger than MAX_INT bytes: " + Integer.MAX_VALUE);
        }

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, im, patFile);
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

    public File getPatFile() {
        return patFile;
    }

    public void setPatFile(File patFile) {
        this.patFile = patFile;
    }

    public boolean isAutoResourceMatch() {
        return autoResourceMatch;
    }

    public void setAutoResourceMatch(boolean autoResourceMatch) {
        this.autoResourceMatch = autoResourceMatch;
    }

    public boolean isAutoReferrerMatch() {
        return autoReferrerMatch;
    }

    public void setAutoReferrerMatch(boolean autoReferrerMatch) {
        this.autoReferrerMatch = autoReferrerMatch;
    }
}
