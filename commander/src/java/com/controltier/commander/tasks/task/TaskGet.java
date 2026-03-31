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
 * TaskGet.java
 * 
 * User: greg
 * Created: Sep 17, 2004 12:15:05 PM
 * $Id: TaskGet.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.task;


import com.controltier.ctl.CtlException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ITaskEnt;
import com.networkgps.itnav.colony.wrap.TaskMaprefImpl;
import org.apache.log4j.Category;


/**
 * TaskGet retrieves a task definition.  Required attributes: maprefuri - the URI of the task, id - id string to store
 * the task definition in.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 * @ant.task name="task-get"
 */
public class TaskGet extends CommanderTaskBase {
    static Category logger = Category.getInstance(TaskQuery.class.getName());
    public static final String ITNAV_ACTION_PATH = "/tasks/Render.do";

    private String maprefuri;
    private String id;

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();

        TaskMaprefImpl tmi = new TaskMaprefImpl();
        tmi.setMaprefUri(getMaprefuri());
        tmi.setProject(getFrameworkProject());
        Marshallable bean = this.makeCommanderRequest(ITNAV_ACTION_PATH, null, tmi);
        if (null != bean && bean instanceof ITaskEnt) {
            ITaskEnt task = (ITaskEnt) bean;
            getProject().addReference(getId(), task);
        } else {
            logger.warn("Request failed or response was invalid:" + getResponseMessage());
        }
    }

    public String getMaprefuri() {
        return maprefuri;
    }

    public void validateAttributes() throws CtlException {
        if (null == getId()) {
            throw new CtlException("No id was specified");
        }
        if (null == getFrameworkProject()) {
            throw new CtlException("No project was specified");
        }
        if (null == getMaprefuri()) {
            throw new CtlException("No maprefuri was specified");
        }
        setComment("read-only: getting task: " + getMaprefuri());
        super.validateAttributes();
    }

    public void setMaprefuri(String maprefuri) {
        this.maprefuri = maprefuri;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
