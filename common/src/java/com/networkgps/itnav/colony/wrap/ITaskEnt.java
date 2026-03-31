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
 * ITaskEnt.java
 * 
 * User: greg
 * Created: Sep 16, 2004 12:13:48 PM
 * $Id: ITaskEnt.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import com.networkgps.itnav.colony.Marshallable;


/**
 * ITaskEnt describes a task
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public interface ITaskEnt extends Marshallable, IBaseMapref {
    /**
     * name of the task
     */
    public String getName();

    /**
     * description of the task
     */
    public String getDescription();

    /**
     * status of the task
     */
    public String getStatus();

    /**
     * priority of the task
     */
    public int getPriority();

    /**
     * target URI
     */
    public String getTargetUri();

    /**
     * target type name
     */
    public String getTargetType();

    /**
     * target name
     */
    public String getTargetName();

    /**
     * execution command name
     */
    public String getCommandName();

    /**
     * locked status
     */
    public boolean isLocked();

    /**
     * task log message
     * @return
     */
    String getLogMessage();

    /**
     * Model change description
     */
    String getModelChangeDescription();
}
