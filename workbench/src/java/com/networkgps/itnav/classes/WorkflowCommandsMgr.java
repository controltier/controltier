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
 * WorkflowCommandsMgr.java
 * 
 * User: greg
 * Created: Oct 14, 2004 4:54:25 PM
 * $Id: WorkflowCommandsMgr.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.log4j.Logger;

import java.util.ArrayList;



/**
 * WorkflowCommandsMgr manages the workflow command string used in the workflow editor jsp page.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class WorkflowCommandsMgr extends Bean {
    public static Logger logger = Logger.getLogger(WorkflowCommandsMgr.class);
    public static String RM_OP = "remove";
    public static String AD_OP = "add";
    public static String UP_OP = "up";
    public static String DN_OP = "down";
    public static String RV_OP = "revert";

    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        getModuleBean().setModuleName(getResourceType());

        getModuleBean().validCommandUri();
        String list = getModuleBean().getNewCommand().getTempWorkflowCommandsString();
        com.networkgps.mbuilder.Access access = new com.networkgps.mbuilder.Access(getProject());
        access.setModuleUriFromName(getModuleBean());
        com.networkgps.mbuilder.Bean res = access.getModule(getModuleBean());
        res.configureCommand(getModuleBean().getCommandUri());

        ArrayList l = new ArrayList(getModuleBean().getNewCommand().parseTempWorkflowCommandsString());
        String op = getModuleBean().getNewCommand().getTempWorkflowOp();
        int pos = getModuleBean().getNewCommand().getTempWorkflowPos();
        String uri = getModuleBean().getNewCommand().getTempWorkflowCmdUri();
        logger.debug("WorkflowCommandsMgr: op: " + op + ", pos: " + pos + ", uri: " + uri + ", tempstring: " + list);
        if (RM_OP.equals(op) && pos < l.size()) {
            l.remove(pos);
        } else if (AD_OP.equals(op) && uri != null) {
            if (pos >= 0 && pos < l.size()) {
                l.add(pos, uri);
            } else {
                l.add(uri);
            }
        } else if (UP_OP.equals(op) && pos > 0) {
            String myuri = (String) l.get(pos);
            String above = (String) l.get(pos - 1);
            l.set(pos - 1, myuri);
            l.set(pos, above);
        } else if (DN_OP.equals(op) && pos < l.size() - 1) {
            String myuri = (String) l.get(pos);
            String below = (String) l.get(pos + 1);
            l.set(pos + 1, myuri);
            l.set(pos, below);
        } else if (RV_OP.equals(op)) {
            //revert to stored commands.
            l = new ArrayList(res.getNewCommand().getWorkflowCommands());
        }

        res.getNewCommand().setTempWorkflowCommandsString(l);
        addToRequest("moduleForm", res);
        return null;
    }
}
