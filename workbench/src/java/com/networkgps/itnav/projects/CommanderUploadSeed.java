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
* CommanderUploadSeed.java
* 
* User: greg
* Created: Jul 27, 2007 11:54:14 AM
* $Id$
*/
package com.networkgps.itnav.projects;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.log4j.Logger;
import org.apache.struts.upload.FormFile;
import org.opendepo.services.project.SeedImportParameters;


/**
* Processbean for importing a Seed/library jar via a commander request
* @author Greg Schueler
*/
public class CommanderUploadSeed extends Bean implements SeedImportParameters {

    // the log4j logging object
    static Logger logger = Logger.getLogger(CommanderUploadSeed.class.getName());

    /**
    *  Retrieve Instance Form ImportProject from User
    */
    public Object go() throws Exception {

        logger.debug("go(), entering");

        FormFile uploadFile = getUploadFile();

        if( null==uploadFile ) {
            throw new ParameterException("No file was uploaded");
        }


        setAuthor(getContext().getUserName());

        Access.installSeed(uploadFile.getInputStream(), this);


        addColonyResponse(Boolean.TRUE, "Library uploaded successfully");

        return null;

    }

    public String getProject() {
        return getFrameworkProject();
    }

    public String getAuthorName() {
        return getAuthor();
    }
}
