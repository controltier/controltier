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
 * CommandDesc.java
 * 
 * User: greg
 * Created: Jun 24, 2004 2:46:28 PM
 * $Id: CommandDesc.java 9418 2009-08-22 02:32:54Z gschueler $
 */
package org.opendepo.services.mbuilder;


import com.controltier.shared.core.ICommandCore;
import com.controltier.shared.core.ICLIOptionCore;

import java.util.Collection;
import java.util.Date;


/**
 * CommandDesc is a descriptor for a Command.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9418 $
 */
public interface CommandDesc extends ICommandCore {
    /**
     * return the name of the command.
     */
    public String getName();

    /**
     * return the description of the command.
     */
    public String getDescription();

    /**
     * return the execution string of the command.
     */
    public String getExecutionString();

    /**
     * return the argument String of the command.
     */
    public String getArgumentString();

    /**
     * return true if the process should turn into a daemon
     */
    public boolean isExecutionDaemonized();

    public static String COMMAND_TYPE = "Command";
    public static String ANTCOMMAND_TYPE = "AntCommand";
    public static String BSFCOMMAND_TYPE = "BsfCommand";
    public static String WORKFLOWCOMMAND_TYPE = "WorkflowCommand";
    public static String DISPATCHCOMMAND_TYPE = "DispatchCommand";


    /**
     * Special name for cmd.exe handler template.
     */
    public static String BAT_HANDLER_TEMPLATE_NAME = "BatCommand";

    /**
     * Special name for daemon command handler template.
     */
    public static String DAEMON_HANDLER_TEMPLATE_NAME = "DaemonCommand";

    /**
     * return the type name of the command. Defined type names are: {@link #COMMAND_TYPE}, {@link #ANTCOMMAND_TYPE}, {@link #BSFCOMMAND_TYPE}, {@link #WORKFLOWCOMMAND_TYPE}, {@link #DISPATCHCOMMAND_TYPE}.
     * 
     */
    public String getCommandType();

    /**
     * Return a Collection of URIs to workflow commands.
     */
    public Collection getWorkflowCommands();

    public static String ERROR_HANDLER_IGNORE = "IGNORE";
    public static String ERROR_HANDLER_FAIL = "FAIL";
    public static String ERROR_HANDLER_HANDLER = "HANDLER";

    /**
     * return the type of error handler
     */
    public String getErrorHandlerType();

    /**
     * return the error handler prompt message
     */
    public String getErrorHandlerPrompt();

    /**
     * return the error handler notification email
     */
    public String getErrorHandlerNotifyEmail();

    /**
     * return the error handler notification subject
     */
    String getErrorHandlerNotifySubject();

    /**
     * return the error handler notification message file
     */
    String getErrorHandlerNotifyMessagefile();
    /**
     * return the URI of the error handler command
     */
    public String getErrorHandlerCommandURI();

    /**
     * return the error handler prompt message
     */
    public String getErrorHandlerReportMessage();

    /**
     * return true if the command is private for the module.
     */
    public boolean isPrivateAccess();

   /**
     * return true if the command is static for the module.
     */
    public boolean isStaticAccess();    

    /**
     * The date of the last handler generation.
     *
     * @return
     */
    public Date getLastHandlerGenerationDate();

    /**
     * Return true if the command has CLI options enabled.
     * @return
     */
    public boolean isCommandlineOptionsEnabled();

    /**
     * Return the collection of {@link CLIOption} instances.
     * @return
     */
    public Collection<CLIOption> getCommandlineOptions();

    /**
     * Return the number of parallel threads to execute, for a workflow command.
     * @return
     */
    int getThreadCount();

    /**
      * return true if the the error handler is configured to be quiet
      */
     public boolean isErrorHandlerQuiet();

    /**
     * return the sucess handler notification email
     */
    public String getSuccessHandlerNotifyEmail();

    /**
     * return the success handler notification subject
     */
    String getSuccessHandlerNotifySubject();

    /**
     * return the success handler notification message file
     */
    String getSuccessHandlerNotifyMessagefile();
}
