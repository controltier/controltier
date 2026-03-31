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
 * TaskQuery.java
 * 
 * User: greg
 * Created: Sep 16, 2004 5:35:02 PM
 * $Id: TaskQuery.java 9668 2010-01-10 17:19:12Z ahonor $
 */
package com.controltier.commander.tasks.task;


import com.controltier.ctl.CtlException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.types.Context;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ITaskQuery;
import com.networkgps.itnav.colony.wrap.TaskQueryImpl;
import org.apache.log4j.Category;
import com.controltier.ctl.types.Context;
import com.controltier.ctl.CtlException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;


/**
 * TaskQuery queries for a Task based on an embedded Context.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9668 $
 * @ant.task name="task-query"
 */
public class TaskQuery extends CommanderTaskBase {
    static Category logger = Category.getInstance(TaskQuery.class.getName());
    public static final String ITNAV_ACTION_PATH = "/find/tasks/List.do";

    public static final String RESULT_LIST_DELIMITER = ",";
    private Context context;
    private String delimiter;


    public Context createContext() throws CtlException {

        if (null != this.getContext()) {
            logger.error("only one object allowed");
            throw new CtlException("only one object allowed");
        }
        this.setContext(new Context());
        return this.getContext();
    }

    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == this.getContext()) {
            throw new CtlException("No context supplied.");
        }
        if (null == getContext().getFrameworkProject() ||
            null == getContext().getResourceType()
            || null == getContext().getResourceName()) {
            throw new CtlException("Context was missing one of: project, resourceType, or resourceName");
        }
        setFrameworkProject(getContext().getFrameworkProject());
        setComment("");
        if (null == getDelimiter()) {
            setDelimiter(RESULT_LIST_DELIMITER);
        }
        super.validateAttributes();
    }

    public static String resultStringFromList(List list, String delimiter) {
        if (null == delimiter) {
            delimiter = RESULT_LIST_DELIMITER;
        }

        StringBuffer sb = new StringBuffer();
        for (Iterator i = list.iterator(); i.hasNext();) {
            String uri = (String) i.next();
            if (sb.length() > 0) {
                sb.append(delimiter);
            }
            sb.append(uri);
        }
        return sb.toString();
    }

    public static List resultListFromString(String string, String delimiter) {
        if (null == delimiter) {
            delimiter = RESULT_LIST_DELIMITER;
        }
        String[] uris = string.split(delimiter);
        ArrayList l = new ArrayList();
        for (int i = 0; i < uris.length; i++) {
            String uri = uris[i];
            l.add(uri);
        }
        return l;
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        TaskQueryImpl ti = new TaskQueryImpl();
        ti.setResourceType(getContext().getResourceType());
        ti.setProject(getContext().getFrameworkProject());
        ti.setResourceName(getContext().getResourceName());

        HashMap params = new HashMap();
        params.put("contextSearch", "true");

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, params, ti);
        if (result != null) {
            if (result instanceof ITaskQuery) {
                ITaskQuery res = (ITaskQuery) result;
                List list = res.getResults();
                if (null != list && list.size() > 0) {
                    logger.debug("ResponseMessage: " + getResponseMessage());
                    getProject().setProperty(getResultproperty(), resultStringFromList(list, getDelimiter()));
                } else {
                    logger.info("No tasks found for the context");
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                                          + result.getClass());
            }
        } else {
            logger.debug("Failed query for tasks: " + this.getContext());
        }
    }

    public String getDelimiter() {
        return delimiter;
    }

    public void setDelimiter(String delimiter) {
        this.delimiter = delimiter;
    }

    public Context getContext() {
        return context;
    }

    public void setContext(Context context) {
        this.context = context;
    }
}
