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
 * $Id: DeploymentController.java 9681 2010-01-12 20:44:40Z ahonor $
 *
 */
package com.controltier.commander.tasks.resource;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Deployment;
import com.controltier.commander.types.Resource;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;

/**
 * TransformGet colony task which retrieves the definition and content
 * of a Transform and the generated file.
 *
 * @ant.task name="deployment-controller"
 */
public class DeploymentController extends CommanderTaskBase {

    static Category logger = Category.getInstance(DeploymentController.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/ColonyDeploymentController";

    private Resource resource = null;

    public Resource createDeployment() throws CtlException {
        if (null != this.resource) {
            logger.error("only one object allowed");
            throw new CtlException("only one object allowed");
        }
        this.resource = new Deployment();
        return this.resource;
    }


    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == this.resource) {
            throw new CtlException("No object supplied.");
        }
        super.validateAttributes();
        this.resource.validate();
        this.resource.validateMaprefUri();
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        this.validateAttributes();

        this.resource.setFrameworkProject(getFrameworkProject());
        this.resource.setAuthor(getAuthor());
        this.resource.setComment(getComment());

        ResourceEntImpl rei = this.resource.populateEnt();
        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, rei);
        if (result != null) {
            if (result instanceof Wrapper) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {

                    if (wrap.booleanValue()) {
                        logger.info(getResponseMessage());
                        setResponse(RESULT_SUCCESS_CODE);
                    } else {
                        logger.error("Failed updating object: "
                                + this.resource.getMaprefUri());
                        throw new CtlException("Failed updating object. "
                                + "response: " + getResponseMessage());
                    }
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
            }
        } else {
            logger.debug("Failed updating object: " + this.resource.getName());
            setResponse(RESULT_FAILURE_CODE);
        }
    }


}
