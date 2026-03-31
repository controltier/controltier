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
 * $Id: TransformCreate.java 9657 2010-01-09 23:08:48Z ahonor $
 *
 */
package com.controltier.commander.tasks.document;
import com.controltier.commander.tasks.*;
import com.controltier.ctl.CtlException;
import com.controltier.commander.types.*;
import com.controltier.commander.utils.*;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.wrap.DocumentDefImpl;
import com.networkgps.itnav.colony.Marshallable;
import java.util.Vector;
import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Category;
import com.controltier.ctl.types.Context;
import com.controltier.ctl.CtlException;

/**
 * TransformCreate defines a Transform in the workbench.
 *
 * @ant.task name="transform-create"
 */
public class TransformCreate extends CommanderTaskBase {
    
    static Category logger = Category.getInstance(TransformCreate.class.getName());
    
    public static final String ITNAV_ACTION_PATH="/do/autodoc/Store";
    
    private Document document;
    private Template template;
    private Context context;
    
    /**
     * Create a Document sub element
     */
    public Document createDocument() throws CtlException {
        
        
        if (null != this.document) {
            logger.error("only one document allowed");
            throw new CtlException("only one document allowed");
        }
        this.document=new Document();
        return this.document;
    }
    
    /**
     * Create a Template instance for Ant.
     */
    public Template createTemplate() throws CtlException {
        if (null != this.template) {
            logger.error("only one template allowed");
            throw new CtlException("only one template allowed");
        }
        this.template= new Template();
        return this.template;
    }
    /**
     * Create a Template instance for Ant.
     */
    public Context createContext() throws CtlException {
        if (null != this.context) {
            logger.error("only one context allowed");
            throw new CtlException("only one context allowed");
        }
        this.context=new Context();
        return this.context;
    }
    
    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        this.document.validFile();
        this.document.validType();
        this.template.validAttributes();
        this.context.validAttributes();
    }
    
    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        this.validateAttributes();
        
        //create bean to send in request
        
        DocumentDefImpl ddi = new DocumentDefImpl();
        ddi.setAuthor(getLogin());
        ddi.setFrameworkProject(getFrameworkProject());
        ddi.setDirectionConstraint(context.getDirection().getValue());
        ddi.setMaprefUri(context.getMaprefUri());
        ddi.setName(document.getFile());
        ddi.setOutputDir(document.getDir());
        ddi.setOutputFileType(document.getType());
        ddi.setProximityConstraint(context.getProximity().intValue());
        ddi.setTemplateFileDir(template.getDir());
        ddi.setTemplateFileName(template.getFile());
        ddi.setTemplateFileType(template.getType());
        final Map queryParams = new HashMap();
        queryParams.put("description", getComment());
        queryParams.put("origName", document.getFile());
        queryParams.put("origDir", document.getDir());
        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, queryParams, ddi);
        if(result!=null && result instanceof DocumentDefImpl){
            setResponse(RESULT_SUCCESS_CODE);
            logger.debug("got bean result: "+result.getClass()+":\n"+result.toString());
        }else{
            throw new CtlException("Server response was empty");
        }
    }
    
    
}
