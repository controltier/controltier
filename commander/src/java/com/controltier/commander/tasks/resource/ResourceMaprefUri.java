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
import com.controltier.commander.types.Resource;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.tools.ant.Project;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Jul 14, 2004
 * Time: 2:13:58 PM
 *
 * @ant.task name="resource-maprefuri"
 */
public class ResourceMaprefUri extends CommanderTaskBase {

    public static final String ITNAV_ACTION_PATH = "/do/instances/MaprefUri";

    private Resource resource = null;

    public Resource createResource() throws CtlException {
        if (null != resource) {
            throw new CtlException("only one resource allowed");
        }
        resource = new Resource();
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
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        validateAttributes();

        resource.setFrameworkProject(getFrameworkProject());
        resource.setAuthor(getAuthor());
        resource.setComment(getComment());

        final ResourceEntImpl rei = resource.populateEnt();
        final Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, rei);
        if (result != null) {
            getProject().log("got bean result: " + result.getClass() + ":\n" + result.toString(), Project.MSG_DEBUG);
            if (result instanceof ResourceEntImpl) {
                final ResourceEntImpl res = (ResourceEntImpl) result;
                if (res.getMaprefUri() != null) {
                    getProject().log(resource.getName() + " maprefuri: " + res.getMaprefUri(), Project.MSG_VERBOSE);
                    getProject().setProperty(getOutputProperty(), res.getMaprefUri());
                    setResponse(RESULT_SUCCESS_CODE);
                } else {
                    setResponse(RESULT_FAILURE_CODE);
                    getProject().log("No mapref-uri was received. "
                            + getResponseMessage(), Project.MSG_WARN);
                }
            } else if (result instanceof Wrapper) {
                final Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {
                    if (wrap.booleanValue()) {
                        getProject().log("ResponseMessage: " + getResponseMessage(), Project.MSG_DEBUG);
                        setResponse(RESULT_SUCCESS_CODE);
                    } else {
                        getProject().log("resource does not exist.", Project.MSG_WARN);
                        setResponse(RESULT_FAILURE_CODE);
                    }
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
            }
        } else {
            throw new CtlException("Server response was empty");
        }
    }

}
