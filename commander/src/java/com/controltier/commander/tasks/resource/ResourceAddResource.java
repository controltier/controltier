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

package com.controltier.commander.tasks.resource;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Assembly;
import com.controltier.commander.types.Deployment;
import com.controltier.commander.types.Node;
import com.controltier.commander.types.Pkg;
import com.controltier.commander.types.Resource;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;

import java.util.HashMap;


/**
 * Add a child resource relationship
 *
 * @version $Revision: 9681 $
 * @ant.task name="resource-add-resource"
 */
public class ResourceAddResource extends CommanderTaskBase {
    static Category logger = Category.getInstance(ResourceAddResource.class.getName());
    public static final String ITNAV_ACTION_PATH = "/do/instances/cmdr/AssemblyAddResource";

    private Resource resource;
    private boolean replaceSingletons=true;

    public Resource createNode() throws CtlException {
        if (null != resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        resource = new Node();
        return resource;
    }

    public Resource createPackage() throws CtlException {
        if (null != resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        resource = new Pkg();
        return resource;
    }

    public Resource createAssembly() throws CtlException {
        if (null != resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        resource = new Assembly();
        return resource;
    }

    public Resource createDeployment() throws CtlException {
        if (null != resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        resource = new Deployment();
        return resource;
    }


    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == resource) {
            throw new CtlException("No resource supplied.");
        }
        super.validateAttributes();
        resource.validate();
        resource.validateMaprefUri();
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        validateAttributes();

        resource.setFrameworkProject(getFrameworkProject());
        resource.setAuthor(getAuthor());
        resource.setComment(getComment());

        HashMap map = new HashMap();
        map.put("replaceSingletons", Boolean.toString(isReplaceSingletons()));
        final ResourceEntImpl rei = resource.populateEnt();
        final Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, map, rei);
        if (result != null) {
            if (result instanceof Wrapper) {
                final Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {

                    if (wrap.booleanValue()) {
                        logger.info(getResponseMessage());
                        setResponse(RESULT_SUCCESS_CODE);
                    } else {
                        logger.error("Failed updating resource: "
                                + resource.getMaprefUri());
                        throw new CtlException("Failed updating resource. "
                                + "response: " + getResponseMessage());
                    }
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
            }
        } else {
            logger.debug("Failed updating resource: " + resource.getName());
            setResponse(RESULT_FAILURE_CODE);
        }
    }

    public boolean isReplaceSingletons() {
        return replaceSingletons;
    }

    public void setReplaceSingletons(boolean replaceSingletons) {
        this.replaceSingletons = replaceSingletons;
    }
}
