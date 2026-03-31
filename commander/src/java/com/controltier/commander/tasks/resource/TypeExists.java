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
 * $Id: TypeExists.java 9681 2010-01-12 20:44:40Z ahonor $
 *
 */
package com.controltier.commander.tasks.resource;
import com.controltier.commander.tasks.*;
import com.controltier.ctl.CtlException;
import com.controltier.commander.types.*;
import com.controltier.commander.utils.*;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.wrap.*;
import com.networkgps.itnav.colony.Marshallable;
import java.util.Vector;

import org.apache.log4j.Category;

/**
 * TransformGet colony task which retrieves the definition and content
 * of a Transform and the generated file.
 *
 * @ant.task name="type-exists"
 */
public class TypeExists extends CommanderTaskBase {
    
    static Category logger = Category.getInstance(TypeExists.class.getName());
    
    public static final String ITNAV_ACTION_PATH="/do/classes/Exists";

    private TypeReference typeRef;
    
    /**
     * Create a Document sub element
     */
    public TypeReference createTypeReference() throws CtlException {
        if (null != this.typeRef) {
            logger.error("only one class reference allowed");
            throw new CtlException("only one class reference allowed");
        }
        this.typeRef = new TypeReference();
        return this.typeRef;
    }
    
    
    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        this.typeRef.validAttributes();
    }
    
    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        this.validateAttributes();
        
        //create bean to send in request
        ClassDefImpl cdi = new ClassDefImpl();
        cdi.setFrameworkProject(getFrameworkProject());
        cdi.setMaprefUri(typeRef.getName());
        cdi.setName(typeRef.getName());
        
        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, cdi);
        if(result!=null){
            if(result instanceof Wrapper){
                Wrapper wrap = (Wrapper) result;
                if(wrap.booleanType()){
                    logger.debug("Class exists: "+wrap.booleanValue());        
                    if(wrap.booleanValue())
                        setResponse(RESULT_SUCCESS_CODE);
                    else
                        setResponse(RESULT_FAILURE_CODE);
                }
            }
        }else{
            logger.debug("Class does not exist: "+cdi.getName());
            setResponse(RESULT_FAILURE_CODE);
        }
    }
    
    
}
