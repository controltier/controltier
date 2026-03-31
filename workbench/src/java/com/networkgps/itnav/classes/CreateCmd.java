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
 * CreateCmd.java
 * 
 * User: greg
 * Created: Jun 22, 2004 3:41:28 PM
 * $Id: CreateCmd.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.services.mbuilder.CommandDesc;

import java.util.Collection;

import com.networkgps.mbuilder.BaseCommandBean;


/**
 * input: project, resourceType, moduleBean.newCommand
 * Creates a new command for the input module, based on the newCommand input.
 * If a workflow command is created, it forwards to the "workflow" forward.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9673 $
 */
public class CreateCmd extends Bean {

    private static Logger logger = Logger.getLogger(CreateCmd.class);
    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        getModuleBean().setModuleName(getResourceType());
        getModuleBean().validNewCommandName();
        Bean input = new Bean();
        input.setFrameworkProject(getProject());
        input.setResourceType(getResourceType());

        com.networkgps.mbuilder.Access access = new com.networkgps.mbuilder.Access(getProject(),
                                                                                   getContext().getUserName(),
                                                                                   "Created a new command");

        if(null!=getModuleBean().getNewCommand().getTempCLIOptionsMap()){
            Collection options = getModuleBean().getNewCommand().parseTempCLIOptionsMap();
            getModuleBean().getNewCommand().setCommandlineOptions(options);
        }
        if(null!=getModuleBean().getNewCommand().getTempWorkflowCommandsString()) {
            Collection cmds= getModuleBean().getNewCommand().parseTempWorkflowCommandsString();
            getModuleBean().getNewCommand().setWorkflowCommands(cmds);
        }


        com.networkgps.mbuilder.Bean res = access.createModuleCommand(getModuleBean());
        Bean clsBean = Access.getCls(this);
        clsBean.setModuleBean(res);
        addToRequest("clsForm", clsBean);

        addToRequest("moduleForm", res);
        addToRequest("SHOW_CMD_CREATE", Boolean.TRUE);
        if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(getModuleBean().getNewCommand().getCommandType())) {
            String cmdName = getModuleBean().getNewCommand().getName();
            ProcessResult resbean = new ProcessResultBase("workflow");
            resbean.setDispatch("workflow");
            return resbean;
        }else if (CommandDesc.DISPATCHCOMMAND_TYPE.equals(getModuleBean().getNewCommand().getCommandType())) {
            //set defaults for new dispatch command

            final BaseCommandBean commandBean = getModuleBean().getNewCommand();

            commandBean.setDispatchStrategy("nodedispatch");
            commandBean.setThreadCount(1);
            commandBean.setResourceName(".*");
            commandBean.setResourceType("[^\\.]*");
            commandBean.setResourceOrder(".*");
            commandBean.setSortOrder("ascending");
            commandBean.setSortKey("name");

            ProcessResult resbean = new ProcessResultBase("dispatchcmd");
            resbean.setDispatch("dispatchcmd");
            return resbean;
        }
        addToRequest("SELECT_TAB", "commands");
        return null;
    }
}


