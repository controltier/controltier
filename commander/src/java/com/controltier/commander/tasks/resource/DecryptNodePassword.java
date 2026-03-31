/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* ObjectDecryptProperty.java
* 
* User: greg
* Created: Jul 17, 2008 3:03:09 PM
* $Id$
*/
package com.controltier.commander.tasks.resource;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Resource;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Logger;
import org.apache.tools.ant.Project;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.HashMap;


/**
 * ObjectDecryptProperty retrieves the decrypted ctl-password property for a specified Node entity.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 * @ant.task name="decrypt-node-password"
 */
public class DecryptNodePassword extends CommanderTaskBase {

    static final Logger logger = Logger.getLogger(DecryptNodePassword.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/ColonyDecryptProperty";

    private String name=null;
    private Resource resource = null;

    public Resource createResource() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Resource();
        return this.resource;
    }


    protected void validateAttributes() throws CtlException {
        if (null == getResultproperty()) {
            throw new CtlException("resultproperty not specified");
        }
        if(null==resource && null==getName()) {
            throw new CtlException("resource or name is required");
        }
        if(null!=resource){
            if(null==resource.getMaprefUri() && null==resource.getName() && null==getName()) {
                throw new CtlException("resource maprefUri or name is required");
            }
        }
        if(null==getComment()){
            setComment("");
        }
        super.validateAttributes();
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        ResourceEntImpl res = new ResourceEntImpl();
        if(null!=resource){
            res.setMaprefUri(resource.getMaprefUri());
            res.setName(resource.getName());
            res.setType(resource.getType());
        }
        if(null==res.getName() && null!=getName()) {
            res.setName(getName());
        }
        if(null==res.getType()) {
            res.setType("Node");
        }
        res.setFrameworkProject(getFrameworkProject());

        HashMap params = new HashMap();
        params.put("selectedPropertyUri", Types.ctl_password.getURI());
        Marshallable result = this.makeCommanderRequest(ITNAV_ACTION_PATH, params, res);
        if (result != null) {
            getProject().log("got bean result: " + result.getClass() + ":\n" + result.toString(), Project.MSG_DEBUG);
            if (result instanceof Wrapper) {
                final Wrapper wrap = (Wrapper) result;
                if (wrap.stringType()) {
                    if (null!=wrap.stringValue()) {
                        getProject().log("ResponseMessage: " + getResponseMessage(), Project.MSG_DEBUG);
                        setResponse(RESULT_SUCCESS_CODE);
                        getProject().setProperty(getOutputProperty(), wrap.stringValue());
                    } else {
                        getProject().log("Property is not set.", Project.MSG_WARN);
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
