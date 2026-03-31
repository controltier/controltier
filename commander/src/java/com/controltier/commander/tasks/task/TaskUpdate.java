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
 * TaskUpdate.java
 * 
 * User: greg
 * Created: Sep 28, 2004 9:56:04 AM
 * $Id: TaskUpdate.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.task;


import com.controltier.ctl.CtlException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.TaskEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Category;
import org.apache.tools.ant.types.EnumeratedAttribute;
import org.apache.tools.ant.types.Reference;
import com.controltier.ctl.CtlException;


/**
 * TaskUpdate sets the status of a Task.  Status must be one of: (Pending, Reviewed, Ready, Running, Succeeded, Failed,
 * Closed).
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 * @ant.task name="task-update"
 */
public class TaskUpdate extends CommanderTaskBase {
    static Category logger = Category.getInstance(TaskUpdate.class.getName());
    public static final String ITNAV_ACTION_PATH = "/tasks/cmdr/Update.do";

    private String maprefuri;
    private String status;
    private String logMessage;

    private Reference refid;
    private TaskEntImpl task;

    protected void checkAttributes() throws CtlException {
        if (null != getRefid()) {
            Object ob = getRefid().getReferencedObject(getProject());
            if (null == ob) {
                throw new CtlException("referenced object not found: " + getRefid());
            }
            if (!(ob instanceof TaskEntImpl)) {
                throw new CtlException("referenced object not the expected type: " + getRefid() + ", "
                                          + ob.getClass().getName()
                                          + ": "
                                          + ob);
            }
            this.task = (TaskEntImpl) ob;
            setMaprefuri(task.getMaprefUri());
            setFrameworkProject(task.getProject());
        }
    }

    protected void validateAttributes() throws CtlException {
        if (null == getMaprefuri() || null == getFrameworkProject()) {
            throw new CtlException("maprefuri and project are required if id is not set");
        }
        super.validateAttributes();
    }

    /**
     * Enumerated attribute for the status attribute
     */
    public static class StatusLevel extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{"Pending", "Reviewed", "Ready", "Running", "Succeeded", "Failed", "Closed"};
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        logger.debug("Update task called");
        checkAttributes();
        TaskEntImpl tref = new TaskEntImpl();
        tref.setMaprefUri(getMaprefuri().trim());
        tref.setProject(getFrameworkProject().trim());
        if (null != getComment()) {
            tref.setHistoryComment(getComment().trim());
        }
        tref.setStatus(getStatus());
        tref.setLogMessage(getLogMessage());
        Marshallable result = this.makeCommanderRequest(ITNAV_ACTION_PATH, null, tref);

        if (null == result) {
            throw new CtlException("Response was empty: " + getResponseMessage());
        } else if (!(result instanceof Wrapper)) {
            logger.debug("Result Message: " + getResponseMessage());
            throw new CtlException("Response was not the expected type: " + result);
        } else {
            Wrapper wresult = (Wrapper) result;
            if (null != wresult.getValue() && wresult.getValue() instanceof Boolean) {
                setResponse(((Boolean) wresult.getValue()).booleanValue() ?
                            RESULT_SUCCESS_CODE
                            : RESULT_FAILURE_CODE);
                logger.debug("Result Message: " + getResponseMessage());
            } else {
                throw new CtlException("Wrapped Response was not the expected type: " + wresult.getValue());
            }
        }

    }

    public Reference getRefid() {
        return refid;
    }

    public void setRefid(Reference refid) {
        this.refid = refid;
    }

    public String getMaprefuri() {
        return maprefuri;
    }

    public void setMaprefuri(String maprefuri) {
        this.maprefuri = maprefuri;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(StatusLevel status) {
        this.status = status.getValue();
    }


    public String getLogMessage() {
        return logMessage;
    }

    public void setLogMessage(final String msg) {
        logMessage = msg;
    }


}
