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
 * CommandImpl.java
 * 
 * User: greg
 * Created: Jun 28, 2004 12:31:08 PM
 * $Id: CommandImpl.java 9418 2009-08-22 02:32:54Z gschueler $
 */
package org.opendepo.services.mbuilder;


import com.controltier.shared.core.ICLIOptionCore;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.Arrays;


/**
 * CommandImpl is a basic implementation of Command.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9418 $
 */
class CommandImpl implements Command {
    private String name;
    private String description;
    private String executionString;
    private boolean executionDaemonized;
    private String argumentString;
    private String maprefUri;
    private Module parentModule;
    private String ownerModuleURI;
    private String overriddenModuleURI;
    private String commandType;
    private String errorHandlerType;
    private String errorHandlerPrompt;
    private String errorHandlerNotifyEmail;
    private String errorHandlerNotifySubject;
    private String errorHandlerNotifyMessagefile;
    private String errorHandlerCommandURI;
    private String errorHandlerReportMessage;
    private boolean errorHandlerIsQuiet;
    private Collection workflowCommands = new ArrayList();
    private boolean privateAccess;
    private boolean staticAccess;
    private Date lastHandlerGenerationDate;
    private boolean commandlineOptionsEnabled;
    private Collection<CLIOption> commandlineOptions;
    private int threadCount;
    private String successHandlerNotifyEmail;
    private String successHandlerNotifySubject;
    private String successHandlerNotifyMessagefile;
    private String dispatchCommand;
    private boolean requireMatch;
    private String sortOrder;
    private String sortKey;
    private String dispatchStrategy;
    private String dispatchOptions;
    private String dispatchTargetType;
    private String resourceName;
    private String resourceType;
    private String resourceOrder;
    private String requireMatchAttribute;
    private String threadCountAttribute;
    private String sortOrderAttribute;
    private String sortKeyAttribute;
    private String dispatchStrategyAttribute;
    private String dispatchOptionsAttribute;
    private String resourceNameAttribute;
    private String resourceTypeAttribute;
    private String resourceOrderAttribute;

    /**
     * Constructor given a CommmandMapRef and parent module.
     *
     * @param cmd
     * @param parentModule
     */
    public CommandImpl(CommandMapRef cmd, Module parentModule) {
        this(cmd, cmd.getMaprefUri(), parentModule, cmd.getOwnerModuleURI(), cmd.getOverriddenModuleURI());
    }

    /**
     * Constructor based off of a CommandDesc
     *
     * @param desc
     * @param uri
     * @param parentModule
     * @param ownerModuleUri
     * @param overriddenModuleUri
     */
    public CommandImpl(CommandDesc desc, String uri, Module parentModule,
                       String ownerModuleUri,
                       String overriddenModuleUri) {
        this(desc.getName(),
                desc.getDescription(),
                desc.getExecutionString(),
                desc.getArgumentString(),
                desc.isExecutionDaemonized(),
                desc.getThreadCount(),
                uri,
                parentModule,
                ownerModuleUri,
                overriddenModuleUri);
        setCommandType(desc.getCommandType());
        setWorkflowCommands(desc.getWorkflowCommands());
        setErrorHandlerCommandURI(desc.getErrorHandlerCommandURI());
        setErrorHandlerNotifyEmail(desc.getErrorHandlerNotifyEmail());
        setErrorHandlerNotifySubject(desc.getErrorHandlerNotifySubject());
        setErrorHandlerNotifyMessagefile(desc.getErrorHandlerNotifyMessagefile());
        setErrorHandlerPrompt(desc.getErrorHandlerPrompt());
        setErrorHandlerType(desc.getErrorHandlerType());
        setErrorHandlerReportMessage(desc.getErrorHandlerReportMessage());
        setErrorHandlerQuiet(desc.isErrorHandlerQuiet());
        setPrivateAccess(desc.isPrivateAccess());
        setStaticAccess(desc.isStaticAccess());
        setLastHandlerGenerationDate(desc.getLastHandlerGenerationDate());
        setCommandlineOptionsEnabled(desc.isCommandlineOptionsEnabled());
        setCommandlineOptions(desc.getCommandlineOptions());
        setSuccessHandlerNotifyEmail(desc.getSuccessHandlerNotifyEmail());
        setSuccessHandlerNotifySubject(desc.getSuccessHandlerNotifySubject());
        setSuccessHandlerNotifyMessagefile(desc.getSuccessHandlerNotifyMessagefile());
        if(desc instanceof DispatchCommandDesc) {
            DispatchCommandDesc cdesc = (DispatchCommandDesc) desc;
            setDispatchCommand(cdesc.getDispatchCommand());
            setRequireMatch(cdesc.isRequireMatch());
            setDispatchOptions(cdesc.getDispatchOptions());
            setDispatchStrategy(cdesc.getDispatchStrategy());
            setDispatchTargetType(cdesc.getDispatchTargetType());
            setSortOrder(cdesc.getSortOrder());
            setSortKey(cdesc.getSortKey());
            setResourceName(cdesc.getResourceName());
            setResourceType(cdesc.getResourceType());
            setResourceOrder(cdesc.getResourceOrder());
            this.setDispatchOptionsAttribute(cdesc.getDispatchOptionsAttribute());
            this.setDispatchStrategyAttribute(cdesc.getDispatchStrategyAttribute());
            this.setRequireMatchAttribute(cdesc.getRequireMatchAttribute());
            this.setResourceNameAttribute(cdesc.getResourceNameAttribute());
            this.setResourceTypeAttribute(cdesc.getResourceTypeAttribute());
            this.setResourceOrderAttribute(cdesc.getResourceOrderAttribute());
            this.setSortKeyAttribute(cdesc.getSortKeyAttribute());
            this.setSortOrderAttribute(cdesc.getSortOrderAttribute());
            this.setThreadCountAttribute(cdesc.getThreadCountAttribute());
        }
    }

    /**
     * Constructor for plain command type.
     *
     * @param name
     * @param description
     * @param executionString
     * @param argumentString
     * @param uri
     * @param parentModule
     * @param ownerModuleUri
     * @param overriddenModuleUri
     */
    public CommandImpl(String name,
                       String description,
                       String executionString,
                       String argumentString,
                       boolean daemon,
                       int threadCount,
                       String uri,
                       Module parentModule,
                       String ownerModuleUri,
                       String overriddenModuleUri) {
        setName(name);
        setDescription(description);
        setExecutionString(executionString);
        setArgumentString(argumentString);
        setExecutionDaemonized(daemon);
        setThreadCount(threadCount);
        setMaprefUri(uri);
        setParentModule(parentModule);
        setOwnerModuleURI(ownerModuleUri);
        setOverriddenModuleURI(overriddenModuleUri);
        setCommandType("Command");

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExecutionString() {
        return executionString;
    }

    public void setExecutionString(String executionString) {
        this.executionString = executionString;
    }

    public String getArgumentString() {
        return argumentString;
    }

    public void setArgumentString(String argumentString) {
        this.argumentString = argumentString;
    }

    public Module getParentModule() {
        return parentModule;
    }

    public void setParentModule(Module parentModule) {
        this.parentModule = parentModule;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOwnerModuleURI() {
        return ownerModuleURI;
    }

    public void setOwnerModuleURI(String ownerModuleURI) {
        this.ownerModuleURI = ownerModuleURI;
    }

    public String getOverriddenModuleURI() {
        return overriddenModuleURI;
    }

    public void setOverriddenModuleURI(String overriddenModuleURI) {
        this.overriddenModuleURI = overriddenModuleURI;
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

    public boolean isStaticAccess() {
        return staticAccess;
    }

    public void setStaticAccess(boolean staticAccess) {
        this.staticAccess = staticAccess;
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

    public Collection<CLIOption> getCommandlineOptions() {
        return commandlineOptions;
    }

    public void setCommandlineOptions(Collection<CLIOption> commandlineOptions) {
        this.commandlineOptions = commandlineOptions;
    }

    public int getThreadCount() {
        return threadCount;
    }

    /**
     * return true if the the error handler is configured to be quiet
     */
    public boolean isErrorHandlerQuiet() {
        return errorHandlerIsQuiet;
    }

    private void setErrorHandlerQuiet(final boolean b) {
        this.errorHandlerIsQuiet = b;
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

    public String getDispatchCommand() {
        return dispatchCommand;
    }

    public void setDispatchCommand(String dispatchCommand) {
        this.dispatchCommand = dispatchCommand;
    }

    public boolean isRequireMatch() {
        return requireMatch;
    }

    public void setRequireMatch(boolean requireMatch) {
        this.requireMatch = requireMatch;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getSortKey() {
        return sortKey;
    }

    public void setSortKey(String sortKey) {
        this.sortKey = sortKey;
    }

    public String getDispatchStrategy() {
        return dispatchStrategy;
    }

    public void setDispatchStrategy(String dispatchStrategy) {
        this.dispatchStrategy = dispatchStrategy;
    }

    public String getDispatchOptions() {
        return dispatchOptions;
    }

    public void setDispatchOptions(String dispatchOptions) {
        this.dispatchOptions = dispatchOptions;
    }

    public String getDispatchTargetType() {
        return dispatchTargetType;
    }

    public void setDispatchTargetType(String dispatchTargetType) {
        this.dispatchTargetType = dispatchTargetType;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getResourceOrder() {
        return resourceOrder;
    }

    public void setResourceOrder(String resourceOrder) {
        this.resourceOrder = resourceOrder;
    }

    public String getRequireMatchAttribute() {
        return requireMatchAttribute;
    }

    public void setRequireMatchAttribute(String requireMatchAttribute) {
        this.requireMatchAttribute = requireMatchAttribute;
    }

    public String getThreadCountAttribute() {
        return threadCountAttribute;
    }

    public void setThreadCountAttribute(String threadCountAttribute) {
        this.threadCountAttribute = threadCountAttribute;
    }

    public String getSortOrderAttribute() {
        return sortOrderAttribute;
    }

    public void setSortOrderAttribute(String sortOrderAttribute) {
        this.sortOrderAttribute = sortOrderAttribute;
    }

    public String getSortKeyAttribute() {
        return sortKeyAttribute;
    }

    public void setSortKeyAttribute(String sortKeyAttribute) {
        this.sortKeyAttribute = sortKeyAttribute;
    }

    public String getDispatchStrategyAttribute() {
        return dispatchStrategyAttribute;
    }

    public void setDispatchStrategyAttribute(String dispatchStrategyAttribute) {
        this.dispatchStrategyAttribute = dispatchStrategyAttribute;
    }

    public String getDispatchOptionsAttribute() {
        return dispatchOptionsAttribute;
    }

    public void setDispatchOptionsAttribute(String dispatchOptionsAttribute) {
        this.dispatchOptionsAttribute = dispatchOptionsAttribute;
    }

    public String getResourceNameAttribute() {
        return resourceNameAttribute;
    }

    public void setResourceNameAttribute(String resourceNameAttribute) {
        this.resourceNameAttribute = resourceNameAttribute;
    }

    public String getResourceTypeAttribute() {
        return resourceTypeAttribute;
    }

    public void setResourceTypeAttribute(String resourceTypeAttribute) {
        this.resourceTypeAttribute = resourceTypeAttribute;
    }

    public String getResourceOrderAttribute() {
        return resourceOrderAttribute;
    }

    public void setResourceOrderAttribute(String resourceOrderAttribute) {
        this.resourceOrderAttribute = resourceOrderAttribute;
    }
}
