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
 * UpdateCmd.java
 * 
 * User: greg
 * Created: Jul 9, 2004 4:00:37 PM
 * $Id: UpdateCmd.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.log4j.Logger;
import org.apache.commons.scaffold.lang.ResourceException;
import org.opendepo.services.mbuilder.CommandDesc;

import java.util.Collection;


/**
 * UpdateCmd modifies a command.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class UpdateCmd extends Bean {
    public static Logger logger = Logger.getLogger(UpdateCmd.class);

    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        getModuleBean().setModuleName(getResourceType());
        getModuleBean().validCommandUri();
        getModuleBean().validNewCommandName();
        if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(getModuleBean().getNewCommand().getCommandType())) {
            Collection l = getModuleBean().getNewCommand().parseTempWorkflowCommandsString();
            getModuleBean().getNewCommand().setWorkflowCommands(l);
            logger.debug("command: " + getModuleBean().getNewCommand().isErrorHandlerCommandBoolean()
                         + ", notify: " + getModuleBean().getNewCommand().isErrorHandlerNotifyBoolean()
                         + ", prompt: " + getModuleBean().getNewCommand().isErrorHandlerPromptBoolean()
                         + ", report: " + getModuleBean().getNewCommand().isErrorHandlerReportBoolean());
            if (!getModuleBean().getNewCommand().isErrorHandlerCommandBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerCommandURI(null);
            }
            if (!getModuleBean().getNewCommand().isErrorHandlerNotifyBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerNotifyEmail(null);
            }
            if (!getModuleBean().getNewCommand().isErrorHandlerPromptBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerPrompt(null);
            }
            if (!getModuleBean().getNewCommand().isErrorHandlerReportBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerReportMessage(null);
            }
        }else if (CommandDesc.DISPATCHCOMMAND_TYPE.equals(getModuleBean().getNewCommand().getCommandType())) {
            logger.debug("command: " + getModuleBean().getNewCommand().isErrorHandlerCommandBoolean()
                         + ", notify: " + getModuleBean().getNewCommand().isErrorHandlerNotifyBoolean()
                         + ", prompt: " + getModuleBean().getNewCommand().isErrorHandlerPromptBoolean()
                         + ", report: " + getModuleBean().getNewCommand().isErrorHandlerReportBoolean());
            if (!getModuleBean().getNewCommand().isErrorHandlerCommandBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerCommandURI(null);
            }
            if (!getModuleBean().getNewCommand().isErrorHandlerNotifyBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerNotifyEmail(null);
            }
            if (!getModuleBean().getNewCommand().isErrorHandlerPromptBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerPrompt(null);
            }
            if (!getModuleBean().getNewCommand().isErrorHandlerReportBoolean()) {
                getModuleBean().getNewCommand().setErrorHandlerReportMessage(null);
            }
            if(null==getModuleBean().getNewCommand().getDispatchCommand() || "".equals(getModuleBean().getNewCommand().getDispatchCommand().trim())) {
                throw new ResourceException("Dispatch Command cannot be blank.");
            }
        }
        if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(getModuleBean().getNewCommand().getCommandType())
            || CommandDesc.DISPATCHCOMMAND_TYPE.equals(getModuleBean().getNewCommand().getCommandType())) {
            if (!getModuleBean().getNewCommand().isSuccessHandlerNotifyBoolean()) {
                getModuleBean().getNewCommand().setSuccessHandlerNotifyEmail(null);
                getModuleBean().getNewCommand().setSuccessHandlerNotifyMessagefile(null);
                getModuleBean().getNewCommand().setSuccessHandlerNotifySubject(null);
            }
        }
        com.networkgps.mbuilder.Bean b = new com.networkgps.mbuilder.Access(getProject(),
                                                                            getContext().getUserName(),
                                                                            null
                                                                            == getModuleBean().getHistoryComment() ?
                                                                            "Updated command"
                                                                            : getModuleBean().getHistoryComment())
            .updateModuleCommand(getModuleBean());


        addToRequest("SELECT_TAB", "commands");
        return null;

    }
}
