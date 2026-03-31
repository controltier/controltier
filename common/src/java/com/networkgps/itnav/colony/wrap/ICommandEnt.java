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
 * ICommandEnt.java
 *
 * Created on December 15, 2003, 3:57 PM
 * $Id: ICommandEnt.java 9391 2009-08-17 21:29:33Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.Collection;
import java.util.Date;


/**
 * @author greg
 */
public interface ICommandEnt extends IResourceEnt {

    /**
     * Setter for property executionString.
     *
     * @param executionString New value of property executionString.
     */
    public void setExecutionString(String executionString);

    /**
     * Setter for property argumentString
     *
     * @param argumentString
     */
    public void setArgumentString(String argumentString);

    /**
     * Setter for executionDaemonized property
     * @param daemonized
     */
    public void setExecutionDaemonized(boolean daemonized);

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
     * return the type name of the command.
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
     * The date of the last handler generation.
     *
     * @return
     */
    public Date getLastHandlerGenerationDate();

    /**
     * Return true if the command has CLI options enabled.
     *
     * @return
     */
    public boolean isCommandlineOptionsEnabled();

    /**
     * Return the collection of {@link CLIOption} instances.
     *
     * @return
     */
    public Collection getCommandlineOptions();

    /**
     * Return the number of parallel threads to execute, for a workflow command.
     *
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
