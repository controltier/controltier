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
 * TaskPropertiesPredicate.java
 * 
 * User: greg
 * Created: Sep 14, 2004 12:58:50 PM
 * $Id: TaskPropertiesPredicate.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package org.opendepo.services.tasks.utils;


import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.commons.collections.Predicate;
import org.opendepo.services.tasks.vocabulary.Tasks;

import java.util.Map;


/**
 * TaskPropertiesPredicate tests a task resource for properties matching the values found in the map.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class TaskPropertiesPredicate implements Predicate {
    public final static String STATUS_KEY = "status";
    public final static String PRIORITY_KEY = "priority";
    public final static String PRIORITY_GT_KEY = "prioritygt";
    public final static String PRIORITY_LT_KEY = "prioritylt";
    public final static String NAME_KEY = "name";
    public final static String LOCKED_KEY = "locked";
    public final static String COMMAND_KEY = "commandName";
    public final static String TARGET_RESOURCE_NAME_KEY = "resourceName";
    private Map properties;
    private String status;
    private String priority;
    private int priorityInt;
    private boolean priorityValid;
    private String prioritygt;
    private int prioritygtInt;
    private boolean prioritygtValid;
    private String prioritylt;
    private int priorityltInt;
    private boolean priorityltValid;
    private String name;
    private String locked;
    private String command;

    public TaskPropertiesPredicate(Map properties) {
        this.properties = properties;
        setup();
    }

    private void setup() {
        if (properties.containsKey(STATUS_KEY)) {
            status = (String) properties.get(STATUS_KEY);
        }
        if (properties.containsKey(PRIORITY_KEY)) {
            priority = (String) properties.get(PRIORITY_KEY);
            try {
                priorityInt = Integer.parseInt(priority);
                priorityValid = true;
            } catch (NumberFormatException e) {
                priorityValid = false;
            }
        }
        if (properties.containsKey(PRIORITY_GT_KEY)) {

            prioritygt = (String) properties.get(PRIORITY_GT_KEY);
            try {
                prioritygtInt = Integer.parseInt(prioritygt);
                prioritygtValid = true;
            } catch (NumberFormatException e) {
                prioritygtValid = false;
            }

        }
        if (properties.containsKey(PRIORITY_LT_KEY)) {

            prioritylt = (String) properties.get(PRIORITY_LT_KEY);
            try {
                priorityltInt = Integer.parseInt(prioritylt);
                priorityltValid = true;
            } catch (NumberFormatException e) {
                priorityltValid = false;
            }


        }
        if (properties.containsKey(NAME_KEY)) {
            name = (String) properties.get(NAME_KEY);

        }
        if (properties.containsKey(LOCKED_KEY)) {
            locked = (String) properties.get(LOCKED_KEY);

        }
        if (properties.containsKey(COMMAND_KEY)) {
            command = (String) properties.get(COMMAND_KEY);
        }

    }

    public boolean evaluate(Object o) {
        Resource taskRes = (Resource) o;
        if (null != status) {
            if (!taskRes.hasProperty(Tasks.task_status) ||
                !status.equalsIgnoreCase(taskRes.getProperty(Tasks.task_status).getString())) {
                return false;
            }
        }
        if (null != priority) {
            if (priorityValid) {
                if (!taskRes.hasProperty(Tasks.task_priority) ||
                    priorityInt != taskRes.getProperty(Tasks.task_priority).getInt()) {
                    return false;
                }
            } else {
                return false;
            }
        }
        if (null != prioritygt) {
            if (prioritygtValid) {
                if (!taskRes.hasProperty(Tasks.task_priority) ||
                    prioritygtInt >= taskRes.getProperty(Tasks.task_priority).getInt()) {
                    return false;
                }
            } else {
                return false;
            }
        }
        if (null != prioritylt) {
            if (priorityltValid) {
                if (!taskRes.hasProperty(Tasks.task_priority) ||
                    priorityltInt <= taskRes.getProperty(Tasks.task_priority).getInt()) {
                    return false;
                }
            } else {
                return false;
            }
        }
        if (null != name) {
            if (!taskRes.hasProperty(RDFS.label)
                || !name.equalsIgnoreCase(taskRes.getProperty(RDFS.label).getString())) {
                return false;
            }
        }
        if (null != locked) {
            if (!taskRes.hasProperty(Tasks.task_lock)
                || Boolean.parseBoolean(locked) != taskRes.getProperty(Tasks.task_lock).getBoolean()) {
                return false;
            }
        }
        if (null != command) {
            if (!taskRes.hasProperty(Tasks.command_name)
                || !command.equalsIgnoreCase(taskRes.getProperty(Tasks.command_name).getString())) {
                return false;
            }
        }

        return true;
    }
}
