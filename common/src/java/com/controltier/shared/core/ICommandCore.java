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
* ICommandCore.java
* 
* User: greg
* Created: Sep 17, 2008 2:19:38 PM
* $Id$
*/
package com.controltier.shared.core;

import java.util.Map;
import java.util.Collection;


/**
 * ICommandCore core interface for a defined command definition.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface ICommandCore {
    String getName();

    String getMaprefUri();

    int getThreadCount();

    /**
     * Return a collection of wfCommand URIs
     * @return
     */
    public Collection<String> getWorkflowCommands();

    String getErrorHandlerType();

    String getErrorHandlerNotifyEmail();

    String getErrorHandlerNotifySubject();

    String getErrorHandlerNotifyMessagefile();

    String getErrorHandlerPrompt();

    String getErrorHandlerCommandURI();

    String getErrorHandlerReportMessage();

    boolean isErrorHandlerQuiet();

    String getSuccessHandlerNotifyEmail();

    String getSuccessHandlerNotifySubject();

    String getSuccessHandlerNotifyMessagefile();

    boolean isCommandlineOptionsEnabled();

    /**
     * Return the collection of CLI option definitions
     * @return options
     */
    Collection<? extends ICLIOptionCore> getCommandlineOptions();

    boolean isStaticAccess();

    String getCommandType();

    String getDescription();


    /** return the execution string of the command. */
    public String getExecutionString();

    /** return the argument String of the command. */
    public String getArgumentString();

    /** return true if the process should turn into a daemon */
    public boolean isExecutionDaemonized();

    /** return true if the command is private for the module. */
    public boolean isPrivateAccess();
}
