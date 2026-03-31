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
 * $Id: TypeCreate.java 9681 2010-01-12 20:44:40Z ahonor $
 *
 */
package com.controltier.commander.tasks.resource;

import com.controltier.ctl.CtlException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.TypeEntity;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ClassDefImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Category;
import com.controltier.ctl.CtlException;

/**
 * TypeCreate colony task creates a new type in the map
 *
 * @ant.task name="type-create"
 */
public class TypeCreate extends CommanderTaskBase {

    static Category logger = Category.getInstance(TypeCreate.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/classes/ColonyCreate";

    private TypeEntity typeEntity;

    /**
     * Create a Document sub element
     */
    public TypeEntity createTypeEntity() throws CtlException {
        if (null != this.typeEntity) {
            logger.error("only one class entity allowed");
            throw new CtlException("only one class entity allowed");
        }
        this.typeEntity = new TypeEntity();
        return this.typeEntity;
    }


    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        this.typeEntity.validAttributes();
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        this.validateAttributes();
        
        //create bean to send in request
        ClassDefImpl cdi = new ClassDefImpl();
        cdi.setFrameworkProject(getFrameworkProject());
        cdi.setName(typeEntity.getName());
        cdi.setResourceSuperType(typeEntity.getSuperclass());
        cdi.setDescription(typeEntity.getDescription());
        cdi.setAllowedTypes(typeEntity.getAllowedTypes());
        cdi.setUniqueInstanceNames(typeEntity.getUniqueInstanceNames());
        if (typeEntity.isAbstract()) {
            cdi.setRole("abstract");
        }

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, cdi);
        if (result != null) {
            if (result instanceof Wrapper) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {
                    logger.debug("Type created: " + wrap.booleanValue());
                    if (wrap.booleanValue())
                        setResponse(RESULT_SUCCESS_CODE);
                    else
                        setResponse(RESULT_FAILURE_CODE);
                }
            }
        } else {
            logger.debug("Failed to create type: " + cdi.getName());
            setResponse(RESULT_FAILURE_CODE);
        }
    }


}
