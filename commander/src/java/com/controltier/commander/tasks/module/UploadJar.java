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
 * UploadJar.java
 * 
 * User: greg
 * Created: Feb 21, 2005 1:01:24 PM
 * $Id: UploadJar.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.module;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.CtlException;
import com.networkgps.mbuilder.colony.UploadModuleJarImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.networkgps.itnav.colony.Marshallable;

import java.util.*;
import java.io.*;

import org.apache.log4j.Category;
import com.controltier.ctl.CtlException;


/**
 * UploadJar task uploads a module jar to be imported by Module Builder.
 * attribute "jarFile" points to a jar file.  attribute "resultproperty" is used as the name
 * of a property set to the name of the uploaded module.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @ant.task name="module-uploadjar"
 * @version $Revision: 9657 $
 */
public class UploadJar extends CommanderTaskBase{
    static Category logger = Category.getInstance(UploadJar.class.getName());
    private final static String ITNAV_ACTION_PATH = "/mbuilder/modules/colony/import/JarUpload.do";

    private File jarFile;

    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if(null==jarFile || !jarFile.exists()){
            throw new CtlException("Jar file is not specified or does not exist");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        UploadModuleJarImpl im = new UploadModuleJarImpl();
        im.setProject(getFrameworkProject());
        im.setHistoryComment(getComment());
        if(jarFile.length() > Integer.MAX_VALUE){
            throw new CtlException("Jar file is larger than MAX_INT bytes: " + Integer.MAX_VALUE);
        }
        int len = (int) jarFile.length();
        byte[] data = new byte[len];
        int off=0;
        try {
            InputStream is = new FileInputStream(jarFile);
            int r = is.read(data, off, len - off);
            while(r>0 && off<len-1){
                off+=r;
                r=is.read(data, off, len - off);
            }
            is.close();
            im.setModuleJarData(data);

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, im);
        if(null!=getResponseMessage()){
            logger.info("Response: " + getResponseMessage());
        }
        if(null==result){
            throw new CtlException("Server response was empty");
        }
        else if (result instanceof Wrapper) {
            setResponse(RESULT_SUCCESS_CODE);
            if(!((Wrapper)result).stringType()){
                throw new CtlException("Response was unexpected data type: " + result);
            }
            String jarname = ((Wrapper) result).stringValue();
            if(null!=getResultproperty()){
                getProject().setProperty(getResultproperty(), jarname);
            }
        }else{
            throw new CtlException("Server response was unexpected type: " + result);
        }
    }

    public File getJarFile() {
        return jarFile;
    }

    public void setJarFile(File jarFile) {
        this.jarFile = jarFile;
    }

}
