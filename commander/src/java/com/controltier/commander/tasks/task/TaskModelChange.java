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
 * ExecuteTask.java
 * 
 * User: greg
 * Created: Sep 17, 2004 2:23:23 PM
 * $Id: TaskModelChange.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.task;


import com.controltier.ctl.CtlException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.TaskEntImpl;
import com.networkgps.itnav.colony.wrap.TaskMaprefImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Category;
import org.apache.tools.ant.types.Reference;
import com.controltier.ctl.CtlException;


/**
 * TaskExecute executes a task via the /tasks/cmdr/Execute workbench action. Additional Required attributes: <br> <li>
 * refid - reference id to a previously retrieved task via TaskGet <li> alternately, include the maprefuri and project
 * properties
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 * @ant.task name="task-model-change"
 */
public class TaskModelChange extends CommanderTaskBase {
    static Category logger = Category.getInstance(TaskModelChange.class.getName());
    public static final String ITNAV_ACTION_PATH = "/tasks/cmdr/Execute.do";

    private String maprefuri;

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

    protected boolean shouldExecuteInReverse() {
        return false;
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        logger.debug("Execute task called");
        checkAttributes();
        TaskMaprefImpl tref = new TaskMaprefImpl();
        tref.setMaprefUri(getMaprefuri().trim());
        tref.setProject(getFrameworkProject().trim());
        if (null != getComment()) {
            tref.setHistoryComment(getComment().trim());
        }
        tref.setExecuteInReverse(shouldExecuteInReverse());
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
}
