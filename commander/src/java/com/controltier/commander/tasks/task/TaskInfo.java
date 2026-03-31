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
 * TaskInfo.java
 * 
 * User: greg
 * Created: Sep 17, 2004 1:59:17 PM
 * $Id: TaskInfo.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.tasks.task;


import com.controltier.ctl.CtlException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.wrap.ITaskEnt;
import org.apache.log4j.Category;
import org.apache.tools.ant.types.Reference;
import com.controltier.ctl.CtlException;


/**
 * TaskInfo retrieves the value of a specific property of a task entity previously retrieved with the TaskGet task.  The
 * value of the field requested is placed into resultproperty.  The field requested is named by the "field" attribute.
 * <br> Possible Field requests: <ul> <li>maprefuri <li>name <li>targetname <li>targettype <li>targeturi <li>command
 * <li>description <li>priority <li>status <li>locked </ul>
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 * @ant.task name="task-info"
 */
public class TaskInfo extends CommanderTaskBase {
    public static Category logger = Category.getInstance(TaskInfo.class);
    private Reference refid;
    private String field;

    protected void validateAttributes() throws CtlException {
        if (null == getRefid() || null == getRefid().getReferencedObject(getProject())) {
            throw new CtlException("refid not specified");
        }
        if (null == getField()) {
            throw new CtlException("field not specified");
        }
        if (null == getResultproperty()) {
            throw new CtlException("resultproperty not specified");
        }

    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        Object o = getRefid().getReferencedObject(getProject());
        if (null == o) {
            throw new CtlException("refid doesn't point to an object");
        }
        if (o instanceof ITaskEnt) {
            ITaskEnt task = (ITaskEnt) o;
            if ("name".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getName());
            } else if ("maprefuri".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getMaprefUri());
            } else if ("targetname".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getTargetName());
            } else if ("targettype".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getTargetType());
            } else if ("targeturi".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getTargetUri());
            } else if ("command".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getCommandName());
            } else if ("status".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getStatus());
            } else if ("logMessage".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getLogMessage());
            } else if ("priority".equalsIgnoreCase(getField())) {
                setResultNotNull(String.valueOf(task.getPriority()));
            } else if ("description".equalsIgnoreCase(getField())) {
                setResultNotNull(task.getDescription());
            } else if ("locked".equalsIgnoreCase(getField())) {
                setResultNotNull(String.valueOf(task.isLocked()));
            } else if ("modelChangeDescription".equalsIgnoreCase(getField())) {
                setResultNotNull(String.valueOf(task.getModelChangeDescription()));
            } else {
                logger.warn("unknown task field requested: " + getField());
            }

        } else {
            throw new CtlException("referenced object is wrong class: " + o);

        }
    }

    public void setResultNotNull(final String value) {
        if (null == value) {
        } else {
            setResult(value);
        }
    }

    public void setResult(String value) {
        getProject().setProperty(getResultproperty(), value);
    }

    public Reference getRefid() {
        return refid;
    }

    public void setRefid(Reference refid) {
        this.refid = refid;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }
}
