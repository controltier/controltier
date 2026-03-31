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
* GenerateResourcesFile.java
* 
* User: greg
* Created: Dec 3, 2008 10:46:00 AM
* $Id$
*/
package com.controltier.commander.tasks.projects;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Logger;

import java.util.HashMap;

/**
 * GenerateDeploymentsProps task connects to Workbench and causes the resources.properties file to be
 * regenerated.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 * @ant.task name="generate-resources-properties"
 */
public class GenerateResourcesFile extends CommanderTaskBase {
    public static final Logger logger = Logger.getLogger(GenerateResourcesFile.class);
    private static final  String ACTION_PATH = "/projects/GenDepProps.do";

    protected void validateAttributes() throws CtlException {
        setComment("");

        super.validateAttributes();
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {

        HashMap map = new HashMap();
        map.put("project", getFrameworkProject());

        Marshallable result = makeCommanderRequest(ACTION_PATH, map, null);
        if (null == result) {
            fail("Server response was empty");
        } else if (result instanceof Wrapper) {
            if (((Wrapper) result).booleanType()) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.booleanValue()) {
                    if (null != getResponseMessage()) {
                        logger.info(getResponseMessage());
                    }
                    setResponse(RESULT_SUCCESS_CODE);
                } else {
                    fail("Result was false: " + getResponseMessage());
                }
            }
        } else {
            fail("Server response was unexpected type: " + result);
        }

    }
}
