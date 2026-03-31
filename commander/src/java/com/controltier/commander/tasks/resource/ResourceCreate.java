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
 * $Id: ResourceCreate.java 9681 2010-01-12 20:44:40Z ahonor $
 *
 */
package com.controltier.commander.tasks.resource;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.*;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;

/**
 * TransformGet colony task which retrieves the definition and content
 * of a Transform and the generated file.
 *
 * @ant.task name="resource-create"
 */
public class ResourceCreate extends CommanderTaskBase {

    static final Category logger = Category.getInstance(ResourceCreate.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/ColonyCreate";

    private Resource resource = null;

    public Resource createSetting() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Setting();
        return this.resource;
    }

    public Resource createNode() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Node();
        return this.resource;
    }

    public Resource createPackage() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Pkg();
        return this.resource;
    }

    public Resource createAssembly() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Assembly();
        return this.resource;
    }

    public Resource createDeployment() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Deployment();
        return this.resource;
    }


    public Resource createCommand() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only resource object allowed");
        }
        this.resource = new Command();
        return this.resource;
    }


    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == this.resource) {
            throw new CtlException("No resource supplied.");
        }
        super.validateAttributes();
        this.resource.validate();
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
                        logger.error("Failed creating resource: "
                                + this.resource.getMaprefUri());
                        throw new CtlException("Failed creating resource. "
                                + "response: " + getResponseMessage());
                    }
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
            }
        } else {
            logger.debug("Failed creating resource: " + this.resource.getName());
            setResponse(RESULT_FAILURE_CODE);
        }
    }


}
