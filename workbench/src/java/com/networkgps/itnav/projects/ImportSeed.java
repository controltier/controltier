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
// $Id: ImportSeed.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.projects;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.log4j.Logger;
import org.apache.struts.upload.FormFile;
import org.opendepo.services.project.SeedImportParameters;
import org.opendepo.utils.Format;

/**
* Processbean for importing a Seed jar file.
* @author Chuck Scott
*/
public class ImportSeed extends Bean implements SeedImportParameters {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ImportSeed.class.getName());

    public boolean shouldForkProcess(){
        return true;
    }
    public String getProcessTitle(){
        return "Installing Seed";
    }
    public String getProcessDescription(){
        return "Installing uploaded Seed JAR file"+(null!= getUploadFile()? "("+Format.filesize(getUploadFile().getFileSize())+")":"");
    }
    public Object go() throws Exception {

        FormFile uploadFile = getUploadFile();
        if( null==uploadFile ) {
            throw new ParameterException("No file was uploaded");
        }
        setAuthor(getContext().getUserName());
        
        Access.installSeed(this,this);
        addToRequest("projectForm", this);
        return null;
    }

    public String getProject() {
        return getFrameworkProject();
    }

    public String getAuthorName() {
        return getAuthor();
    }
}

