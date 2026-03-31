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
 * CommandEnt.java
 *
 * Created on December 15, 2003, 3:33 PM
 * $Id: CommandEntImpl.java 9656 2010-01-09 23:05:58Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;


/**
 * @author greg
 */
public class CommandEntImpl extends ResourceEntImpl implements ICommandEnt {

    /**
     * Holds value of property executionString.
     */
    private String executionString;

    /**
     * Holds value of property argumentString.
     */
    private String argumentString;
    private boolean executionDaemonized;
    private String commandType;
    private String errorHandlerType;
    private String errorHandlerPrompt;
    private String errorHandlerNotifyEmail;
    private String errorHandlerNotifySubject;
    private String errorHandlerNotifyMessagefile;
    private String errorHandlerCommandURI;
    private String errorHandlerReportMessage;
    private boolean errorHandlerQuiet;
    private Collection workflowCommands = new ArrayList();
    private boolean privateAccess;
    private Date lastHandlerGenerationDate;
    private boolean commandlineOptionsEnabled;
    private Collection commandlineOptions;
    private int threadCount;
    private String successHandlerNotifyEmail;
    private String successHandlerNotifySubject;
    private String successHandlerNotifyMessagefile;

    /**
     * Creates a new instance of CommandEnt
     */
    public CommandEntImpl() {
    }

    /**
     * Getter for property executionString.
     *
     * @return Value of property executionString.
     */
    public String getExecutionString() {
        return this.executionString;
    }


    /**
     * Getter for property argumentString
     *
     * @return
     */
    public String getArgumentString() {
        return argumentString;
    }

    /**
     * Setter for property executionString.
     *
     * @param executionString New value of property executionString.
     */
    public void setExecutionString(String executionString) {
        this.executionString = executionString;
    }

    /**
     * Setter for property argumentString
     *
     * @param argumentString
     */
    public void setArgumentString(final String argumentString) {
        this.argumentString = argumentString;
    }


    public String toString() {
        return "CommandEntImpl{" +
                "name='" + getName() + "'" +
                ", type='" + getType() + "'" +
                ", project='" + getFrameworkProject() + "'" +
                ", comment='" + getComment() + "'" +
                ", author='" + getAuthor() + "'" +
                ", maprefuri='" + getMaprefUri() + "'" +
                ", description='" + getDescription() + "'" +
                ", executionString='" + executionString + "'" +
                ", argumentString='" + argumentString + "'" +
                "}";
    }


    public String getCommandType() {
        return commandType;
    }

    public void setCommandType(String commandType) {
        this.commandType = commandType;
    }

    public String getErrorHandlerType() {
        return errorHandlerType;
    }

    public void setErrorHandlerType(String errorHandlerType) {
        this.errorHandlerType = errorHandlerType;
    }

    public String getErrorHandlerPrompt() {
        return errorHandlerPrompt;
    }

    public void setErrorHandlerPrompt(String errorHandlerPrompt) {
        this.errorHandlerPrompt = errorHandlerPrompt;
    }

    public String getErrorHandlerNotifyEmail() {
        return errorHandlerNotifyEmail;
    }

    public String getErrorHandlerNotifySubject() {
        return errorHandlerNotifySubject;
    }

    public void setErrorHandlerNotifySubject(final String subject) {
        errorHandlerNotifySubject = subject;
    }

    public String getErrorHandlerNotifyMessagefile() {
        return errorHandlerNotifyMessagefile;
    }

    public void setErrorHandlerNotifyMessagefile(final String messagefile) {
        errorHandlerNotifyMessagefile = messagefile;
    }

    public void setErrorHandlerNotifyEmail(String errorHandlerNotifyEmail) {
        this.errorHandlerNotifyEmail = errorHandlerNotifyEmail;
    }

    public String getErrorHandlerCommandURI() {
        return errorHandlerCommandURI;
    }

    public void setErrorHandlerCommandURI(String errorHandlerCommandURI) {
        this.errorHandlerCommandURI = errorHandlerCommandURI;
    }

    public Collection getWorkflowCommands() {
        return workflowCommands;
    }

    public void setWorkflowCommands(Collection workflowCommands) {
        this.workflowCommands = workflowCommands;
    }

    public boolean isPrivateAccess() {
        return privateAccess;
    }

    public void setPrivateAccess(boolean privateAccess) {
        this.privateAccess = privateAccess;
    }

    public Date getLastHandlerGenerationDate() {
        return lastHandlerGenerationDate;
    }

    public void setLastHandlerGenerationDate(Date lastHandlerGenerationDate) {
        this.lastHandlerGenerationDate = lastHandlerGenerationDate;
    }

    public boolean isExecutionDaemonized() {
        return executionDaemonized;
    }

    public void setExecutionDaemonized(boolean executionDaemonized) {
        this.executionDaemonized = executionDaemonized;
    }

    public boolean isCommandlineOptionsEnabled() {
        return commandlineOptionsEnabled;
    }

    public void setCommandlineOptionsEnabled(boolean commandlineOptionsEnabled) {
        this.commandlineOptionsEnabled = commandlineOptionsEnabled;
    }

    public Collection getCommandlineOptions() {
        return commandlineOptions;
    }

    public void setCommandlineOptions(Collection commandlineOptions) {
        this.commandlineOptions = commandlineOptions;
    }

    public int getThreadCount() {
        return threadCount;
    }

    public void setThreadCount(int threadCount) {
        this.threadCount = threadCount;
    }

    public String getErrorHandlerReportMessage() {
        return errorHandlerReportMessage;
    }

    public void setErrorHandlerReportMessage(String errorHandlerReportMessage) {
        this.errorHandlerReportMessage = errorHandlerReportMessage;
    }

    public boolean isErrorHandlerQuiet() {
        return errorHandlerQuiet;
    }

    public void setErrorHandlerQuiet(final boolean b) {
        errorHandlerQuiet = b;
    }

    public String getSuccessHandlerNotifyEmail() {
        return successHandlerNotifyEmail;
    }

    public void setSuccessHandlerNotifyEmail(final String email) {
        successHandlerNotifyEmail = email;
    }

    public String getSuccessHandlerNotifySubject() {
        return successHandlerNotifySubject;
    }

    public void setSuccessHandlerNotifySubject(final String subject) {
        successHandlerNotifySubject = subject;
    }

    public String getSuccessHandlerNotifyMessagefile() {
        return successHandlerNotifyMessagefile;
    }

    public void setSuccessHandlerNotifyMessagefile(final String messagefile) {
        successHandlerNotifyMessagefile = messagefile;
    }

}
