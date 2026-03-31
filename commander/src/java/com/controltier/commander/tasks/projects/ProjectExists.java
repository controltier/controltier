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
* ProjectExists.java
* 
* User: greg
* Created: Aug 8, 2007 3:44:32 PM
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
 * ProjectExists task tests for existence of a project on the workbench server.
 * Example:<br>
 * &lt;project-exists name="ProjectName" resultproperty="project.exists"/&gt;
 *
 * The property "project.exists" will be set to "true" if the project exists, and unset otherwise.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 * @ant.task name="project-exists"
 */
public class ProjectExists extends CommanderTaskBase {
    private static final String ITNAV_ACTION_PATH = "/projects/ColonyExists.do";
    public static final Logger logger = Logger.getLogger(ProjectExists.class);
    // The method executing the task, implemented in concrete class

    private String name;
    protected void validateAttributes() throws CtlException {
        setComment("");
        setFrameworkProject(getName());
        super.validateAttributes();
        if(null==getResultproperty()) {
            throw new CtlException("resultproperty must be specified");
        }
    }

    public void executeTask() throws CtlException {
        validateAttributes();
        HashMap map = new HashMap();
        map.put("project", getName());

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, map, null);
        if (null == result) {
            fail("Server response was empty", false);
        } else if (result instanceof Wrapper) {
            if (((Wrapper) result).booleanType()) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.booleanValue()) {
                    if (null != getResponseMessage()) {
                        logger.info(getResponseMessage());
                    }
                    getProject().setProperty(getResultproperty(), "true");
                } else {
                    //do nothing.
                }
            }
        } else {
            fail("Server response was unexpected type: " + result, false);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
