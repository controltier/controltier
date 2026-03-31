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

package com.controltier.commander.tasks.document;

import com.networkgps.itnav.colony.wrap.*;
import com.networkgps.itnav.colony.*;
import com.controltier.commander.tasks.*;
import com.controltier.ctl.CtlException;
import com.controltier.commander.types.Template;
import com.controltier.commander.utils.*;
import com.controltier.ctl.CtlException;

import java.util.Vector;
import java.util.Map;
import java.util.HashMap;

import org.apache.log4j.Category;
import com.controltier.ctl.CtlException;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;

/**
 * This Ant Task creates a template file on the server's DAV share, uploading
 * the contents of a "bootstrap" file as the content of the template.
 * <br>
 * @ant.task name="template-create"
 */
public class TemplateCreate extends CommanderTaskBase {
    
    static Category logger = Category.getInstance(TemplateCreate.class.getName());
    
    // nested command element
    private Template template;
    // nested settings element
    
    /**
     * Create a Template instance for Ant.
     */
    public Template createTemplate() throws CtlException {
        
        logger.debug("createTemplate(), entering");
        
        if (null != this.template) {
            logger.error("only one template allowed");
            throw new CtlException("only one template allowed");
        }
        Template template = new Template();
        this.template=template;
        
        logger.debug("createTemplate(), returning");
        
        return this.template;
    }
    
    /**
     * validate the attributes of this task.
     * the Template object needs to have a valid file set as the
     * bootstrapfile attribute.
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if(template==null)
            throw new CtlException("a template is required");
        template.validAttributes();
        if(template.getBootstrapfile()==null)
            throw new CtlException("bootstrap content is required for template");
        else if (!template.getBootstrapfile().exists() || !template.getBootstrapfile().canRead())
            throw new CtlException("bootstrap file does not exist or cannot be read: "+template.getBootstrapfile().toString());
    }
    
    
    /**
     * Make the request to the ItNav workbench.
     */
    public void executeTask() throws CtlException {
        
        logger.debug("execute(), entering");
        
        this.validateAttributes();
        DocumentDefImpl ddi = new DocumentDefImpl();
        ddi.setFrameworkProject(getFrameworkProject());
        ddi.setName(template.getFile());
        ddi.setTemplateFileName(template.getFile());
        ddi.setTemplateFileDir(template.getDir());
        ddi.setTemplateFileType(template.getType());
        byte[] fileContent=null;
        try{
            fileContent=readFile(template.getBootstrapfile());
        }catch (java.io.IOException exc){
            log("Couldn't read file: "+template.getBootstrapfile().getAbsolutePath());
            throw new CtlException("Couldn't read bootstrapfile "+template.getBootstrapfile().getAbsolutePath()+": "+exc.getMessage());
        }
        ddi.setNewContent(fileContent);
        
        Marshallable result = makeCommanderRequest("/do/autodoc/CreateTemplate", null, ddi);
        setResponse(RESULT_SUCCESS_CODE);
        log("Template Created: "+template.getDir()+"/"+template.getFile()+": "+getResponseMessage());
    }
}
