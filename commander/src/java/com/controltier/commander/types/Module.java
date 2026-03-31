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
import com.networkgps.itnav.colony.wrap.ModuleEntImpl;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


/**
 * ControlTier Software Inc. User: alexh Date: Jul 15, 2004 Time: 3:29:09 PM
 */
public class Module extends Resource {
    private String basedir;
    private String loggerName;
    private int proximityConstraint = 1;
    private String directionConstraint = "internal";

    public String getBasedir() {
        return basedir;
    }

    public void setBasedir(final String dir) {
        basedir = dir;
    }

    private List commands = new ArrayList();

    public Command createCommand() {
        final Command c = new Command();
        commands.add(c);
        return c;
    }

    public boolean validate() {
        super.validate();
        return true;
    }


    public ResourceEntImpl populateEnt() {
        final ModuleEntImpl mod = new ModuleEntImpl();
        mod.setFrameworkProject(getFrameworkProject());
        mod.setComment(getComment());
        mod.setAuthor(getAuthor());
        mod.setMaprefUri(getMaprefUri());
        mod.setName(getName());
        mod.setDescription(getDescription());
        mod.setBasedir(getBasedir());
        mod.setProximityConstraint(getProximityConstraint());
        mod.setLoggerName(getLoggerName());
        mod.setDirectionConstraint(getDirectionConstraint());
//        final String commandType = getName() + "Command";
//        mod.setCommandType(commandType);
        final List commandEnts = new ArrayList();
        for (Iterator iter = commands.iterator(); iter.hasNext();) {
            final Command c = (Command) iter.next();
            /**
             * Set the commands' project, author and comment data to be the same as for module
             */
            c.setAuthor(getAuthor());
            c.setComment(getComment());
            c.setFrameworkProject(getFrameworkProject());
            c.validate();
            commandEnts.add((CommandEntImpl) c.populateEnt());
        }
        mod.setCommands(commandEnts);
        return mod;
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
