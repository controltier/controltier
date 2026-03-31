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

package com.networkgps.itnav.colony.wrap;


import java.util.ArrayList;
import java.util.List;


/**
 * ControlTier Software Inc. User: alexh Date: Jul 15, 2004 Time: 4:16:14 PM
 */
public class ModuleEntImpl extends ResourceEntImpl implements IModuleEnt {

    private String loggerName;
    private int proximityConstraint;
    private String directionConstraint;

    public ModuleEntImpl() {
        commands = new ArrayList();
    }

    private List commands;

    public List getCommands() {
        return commands;
    }

    public void setCommands(final List commandList) {
        commands = commandList;
    }

    private String basedir;

    public String getBasedir() {
        return basedir;
    }

    public void setBasedir(final String dir) {
        basedir = dir;
    }

    private boolean useCommandsAsDefaults = true;

    public boolean useCommandsAsDefaults() {
        return useCommandsAsDefaults;
    }

    public void setUseCommandsAsDefaults(final boolean b) {
        useCommandsAsDefaults = b;
    }

    public String getLoggerName() {
        return loggerName;
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }

    public int getProximityConstraint() {
        return proximityConstraint;
    }

    public void setProximityConstraint(int proximityConstraint) {
        this.proximityConstraint = proximityConstraint;
    }

    public String getDirectionConstraint() {
        return directionConstraint;
    }

    public void setDirectionConstraint(String directionConstraint) {
        this.directionConstraint = directionConstraint;
    }
}
