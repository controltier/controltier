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
 * $Id: TransformGet.java 9657 2010-01-09 23:08:48Z ahonor $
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

import org.apache.log4j.Category;
import com.controltier.ctl.CtlException;

/**
 * TransformGet colony task which retrieves the definition and content
 * of a Transform and the generated file.
 * @ant.task name="transform-get"
 */
public class TransformGet extends CommanderTaskBase {
    
    static Category logger = Category.getInstance(TransformGet.class.getName());
    
    public static final String ITNAV_ACTION_PATH="/do/autodoc/View";
    
    private Document document;
    private EntityReference entityReference;
    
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
     * Create an EntityReference sub element
     */
    public EntityReference createEntityReference() throws CtlException {
        if(null != this.entityReference){
            logger.error("only one entity reference allowed");
            throw new CtlException("only one entity reference allowed");
        }
        this.entityReference = new EntityReference();
        return this.entityReference;
    }
    
    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        this.document.validFile();
        this.document.validType();
        this.entityReference.validAttributes();
    }
    
    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        
        logger.debug("execute(), entering");
        
        this.validateAttributes();
        
        //create bean to send in request
        
        DocumentDefImpl ddi = new DocumentDefImpl();
        ddi.setFrameworkProject(getFrameworkProject());
        ddi.setMaprefUri(entityReference.getMaprefUri());
        ddi.setName(document.getFile());
        ddi.setOutputDir(document.getDir());
        
        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, ddi);
        if(result!=null){
            setResponse(RESULT_SUCCESS_CODE);
            logger.debug("got bean result: "+result.getClass()+":\n"+result.toString());
        }else{
            throw new CtlException("Server response was empty");
        }
    }
    
    
}
