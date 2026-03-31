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
// $Id: CommanderUploadPar.java 7769 2008-02-07 00:50:23Z gschueler $
//
package com.networkgps.itnav.projects;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.log4j.Logger;
import org.apache.struts.upload.FormFile;


/**
* Processbean for importing a PAR project archive via a commander request
* @author Greg Schueler
*/
public class CommanderUploadPar extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(CommanderUploadPar.class.getName());

    /**
    *  Retrieve Instance Form ImportProject from User
    */
    public Object go() throws Exception {

        logger.debug("execute(), entering");
 
        // force a new import rather than allow user to overwrite or replace
        String importOption = getImportOption();
        FormFile uploadFile = getUploadFile();

        if( null==uploadFile ) {
            throw new ParameterException("No file was uploaded");
        }
        if ( null==importOption || "".equals(importOption) ||
            (!"overwrite".equals(importOption) && !"replace".equals(importOption) && !"new".equals(importOption))) {
            setImportOption("new");
        }

        // Import the PAR file
        String projectName = Access.importData(getImportOption(), uploadFile.getInputStream(), this);
        addColonyResponse(projectName, "Project uploaded successfully");

        return null;

    }


}

