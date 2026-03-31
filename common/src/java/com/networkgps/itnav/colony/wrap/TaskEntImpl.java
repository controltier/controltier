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
 * TaskEntImpl.java
 * 
 * User: greg
 * Created: Sep 16, 2004 12:17:30 PM
 * $Id: TaskEntImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


/**
 * TaskEntImpl is an implementation of ITaskEnt
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class TaskEntImpl extends TaskMaprefImpl implements ITaskEnt {
    private String name;
    private String description;
    private String status;
    private String logMessage;
    private int priority;
    private String commandName;
    private String targetUri;
    private String targetType;
    private String targetName;
    private boolean locked;
    private String modelChangeDescription;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    public String getTargetUri() {
        return targetUri;
    }

    public void setTargetUri(String targetUri) {
        this.targetUri = targetUri;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getLogMessage() {
        return logMessage;
    }

    public String getModelChangeDescription() {
        return modelChangeDescription;
    }

    public void setModelChangeDescription(final String desc) {
        modelChangeDescription = desc;
    }

    public void setLogMessage(final String msg) {
        logMessage = msg;
    }
    
    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public String getTargetName() {
        return targetName;
    }

    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }
}
