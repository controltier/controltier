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

package com.controltier.commander.tasks.module;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Module;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Jul 15, 2004
 * Time: 3:30:02 PM
 *
 * @ant.task name="module-create"
 */
public class ModuleCreate extends CommanderTaskBase {

    public static final String ITNAV_ACTION_PATH = "/do/modules/Create";
    static final Category logger = Category.getInstance(ModuleCreate.class.getName());

    private Module module;

    public Module createModule() {
        module = new Module();
        return module;
    }

    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == module) {
            throw new CtlException("No module supplied.");
        }

        super.validateAttributes();
        module.validate();
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        this.validateAttributes();

        module.setFrameworkProject(getFrameworkProject());
        module.setAuthor(getAuthor());
        module.setComment(getComment());

        final ResourceEntImpl rei = module.populateEnt();
        final Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, rei);
        if (result != null) {
            if (result instanceof Wrapper) {
                final Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {

                    if (wrap.booleanValue()) {
                        logger.info(getResponseMessage());
                        setResponse(RESULT_SUCCESS_CODE);
                    } else {
                        logger.error("Failed creating object: "
                                + module.getMaprefUri());
                        throw new CtlException("Failed creating object. "
                                + "response: " + getResponseMessage());
                    }
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
            }
        } else {
            logger.debug("Failed creating object: " + module.getName());
            setResponse(RESULT_FAILURE_CODE);
        }
    }
}
