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

package com.controltier.commander.types;


import com.networkgps.itnav.colony.wrap.CommandEntImpl;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.controltier.ctl.common.ICommand;

/**
 * Wrapper class around {@link com.controltier.ctl.types.Command} that includes interfaces to support
 * marshalling methods for Workbench comms.
 */
public class Command extends Resource implements ICommand {
    private final com.controltier.ctl.types.Command command;

    /**
     * default constructor
     */
    public Command() {
        command = new com.controltier.ctl.types.Command();
    }

    /**
     * Constructor with command name
     *
     * @param name
     */
    public Command(final String name) {
        command = new com.controltier.ctl.types.Command(name);
    }

    public Command(final String name, final String module) {
        command = new com.controltier.ctl.types.Command(name, module);
    }


    private String executionString;

    public void setExecutionString(final String executionString) {
        this.executionString = executionString;
    }

    public String getExecutionString() {
        return executionString;
    }

    private String argumentString;

    public String getArgumentString() {
        return argumentString;
    }

    public void setArgumentString(final String argumentString) {
        this.argumentString = argumentString;
    }


    public void setModule(final String modulename) {
        command.setModule(modulename);
    }

    public String getModule() {
        return command.getModule();
    }

    boolean isExecutionDaemonized;

    public boolean isExecutionDaemonized() {
        return isExecutionDaemonized;
    }

    public void setExecutionDaemonized(final boolean executionDaemonized) {
        isExecutionDaemonized = executionDaemonized;
    }

    /**
     * Determines if this instance can resolve a hanlder. Checks if command name and module name are not null
     *
     * @return true if command can resolve a handler
     */
    public boolean isHandlerContext() {
        return command.isCommandContext() && command.isModuleContext();
    }

    public boolean isModuleContext() {
        return command.isModuleContext();
    }

    public boolean isEmptyContext() {
        return command.isEmptyContext();
    }

    public boolean validate() {
        return command.validate();
    }

    public String usage() {
        final String linesep = System.getProperty("line.separator");
        return "<command name=\"aName\"" + linesep +
                "   description=\"aDescription\"" + linesep +
                "   maprefUri=\"aMaprefUri\"" + linesep +
                "   executionString=\"aExecutionString\"" + linesep +
                "   argumentString=\"aArgumentString\"" + linesep +
                "   executionDaemonized=\"true/false\"/>";
    }

    public String toString() {
        return command.toString();
    }

    /**
     * Returns marshaller class {@link CommandEntImpl}
     *
     * @return
     */
    public ResourceEntImpl populateEnt() {
        final CommandEntImpl rei = new CommandEntImpl();
        rei.setMaprefUri(getMaprefUri());
        rei.setName(getName());
        rei.setDescription(getDescription());
        rei.setExecutionString(getExecutionString());
        rei.setExecutionDaemonized(isExecutionDaemonized());
        rei.setArgumentString(getArgumentString());
        rei.setFrameworkProject(getFrameworkProject());
        rei.setComment(getComment());
        rei.setAuthor(getAuthor());
        return rei;
    }


    public String getCommand() {
        return getName();
    }

    public boolean isCommandContext() {
        return command.isCommandContext();
    }

    public ICommand asICommand() {
        return this;
    }

    public boolean isDepotContext() {
        return command.isDepotContext();
    }

}

