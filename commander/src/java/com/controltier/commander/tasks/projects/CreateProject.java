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
* CreateProject.java
* 
* User: greg
* Created: Aug 2, 2007 3:38:43 PM
* $Id$
*/
package com.controltier.commander.tasks.projects;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Logger;

import java.util.HashMap;


/**
 * CreateProject creates a new project in the Workbench server.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 * @ant.task name="create-project"
 */
public class CreateProject extends CommanderTaskBase {

    private static final String ITNAV_ACTION_PATH = "/projects/ColonyCreate.do";
    public static final Logger logger = Logger.getLogger(CreateProject.class);

    private String description;
    private String organization;
    private String name;

    protected void validateAttributes() throws CtlException {
        setFrameworkProject("");
        setComment("");
        
        super.validateAttributes();
        if (null == getDescription()) {
            throw new CtlException("description is required");
        }
        if (null == getOrganization()) {
            throw new CtlException("organization is required");
        }
        if (null == getName()) {
            throw new CtlException("name is required");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {

        HashMap map = new HashMap();
        map.put("description", getDescription());
        map.put("name", getName());
        map.put("organization", getOrganization());

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, map, null);
        if (null == result) {
            fail("Server response was empty");
        } else if (result instanceof Wrapper) {
            if(((Wrapper)result).booleanType()){
                Wrapper wrap = (Wrapper) result;
                if(wrap.booleanValue()){
                    if (null != getResponseMessage()) {
                        logger.info(getResponseMessage());
                    }
                    setResponse(RESULT_SUCCESS_CODE);
                }else {
                    fail("Result was false: " + getResponseMessage());
                }
            }
        } else {
            fail("Server response was unexpected type: " + result);
        }

    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
