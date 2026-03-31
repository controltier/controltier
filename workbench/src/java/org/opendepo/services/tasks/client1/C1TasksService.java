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
 * CnetTasksService.java
 * 
 * User: greg
 * Created: Aug 18, 2004 12:39:50 PM
 * $Id: C1TasksService.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package org.opendepo.services.tasks.client1;


import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Revis;
import org.opendepo.services.tasks.TaskException;
import org.opendepo.services.tasks.TaskRef;
import org.opendepo.services.tasks.TasksMapStrategy;
import org.opendepo.utils.ProgressListener;

import java.util.Collection;
import java.util.Map;


/**
 * CnetTasksService is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public interface C1TasksService {
    public ExtMap getKnowledgeMap();

    /**
     * Create a C1Task from a description.
     *
     * @param desc
     *
     * @return
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     */
    C1Task createTask(C1TaskDesc desc) throws TaskException;

    /**
     * Get a C1Task using a reference.
     *
     * @param ref
     *
     * @return
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     */
    C1Task getTask(TaskRef ref) throws TaskException;

    /**
     * List all C1Tasks.
     *
     * @return
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     */
    Collection listTasks() throws TaskException, DepoException;

    /**
     * Find objects which match the constraints.
     *
     * @param typeName                 name of type
     * @param replacementResourceNames names of replacement resources
     * @param proximity                proximity of replacement resources
     *
     * @return a Collection of {@link TargetMatchResult} objects.
     *
     * @throws C1TaskException
     * @throws org.opendepo.depo.DepoException
     *
     */
    Collection searchMatchingObjects(String typeName, Collection replacementResourceNames, int proximity)
        throws C1TaskException, DepoException;

    /**
     * Find objects which match the constraints.
     *
     * @param typeName                 name of type
     * @param replacementResourceNames names of replacement resources
     * @param proximity                proximity of replacement resources
     *
     * @return a Collection of {@link TargetMatchResult} objects.
     *
     * @throws C1TaskException
     * @throws org.opendepo.depo.DepoException
     *
     */
    Collection searchMatchingObjects(String typeName,
                                     Collection replacementResourceNames,
                                     int proximity,
                                     String targetUri) throws C1TaskException, DepoException;

    /**
     * Update C1Task from a description.
     *
     * @param ref  reference to the task
     * @param desc desc of the task
     *
     * @return
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     */
    C1Task updateTask(TaskRef ref, C1TaskDesc desc) throws TaskException;

    /**
     * List all C1Tasks matching all search criteria.  The properties parameter is a map containing any of the following
     * keys: <ul> <li>name : name of the task <li>status: status of the task <li>priority: exact priority of the task
     * <li>prioritylt: priority is less than this value <li>prioritygt: priority is greater than this value <li>locked:
     * lock is true or false <li>command: name of the command
     *
     * @param resourceType     name of the class of the target entity (or null)
     * @param resourceMaprefUri URI of the target entity (or null)
     * @param properties      set of search criteria (or null)
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     */
    Collection listTasks(String resourceType, String resourceMaprefUri, Map properties) throws
                                                                                     TaskException,
                                                                                            DepoException;

    /**
     * Execute the events stored in a Task.  Currently only ModelChangeEvents are executed.
     *
     * @param ref reference to the Task
     *
     * @return boolean success value
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    boolean executeTask(TaskRef ref, ProgressListener listener) throws TaskException, DepoException;

    /**
     * Update C1Task status only, from a description.
     *
     * @param ref        reference to the task
     * @param status     new status of the task
     * @param logMessage
     *
     * @return
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     */
    C1Task updateTaskStatus(TaskRef ref, String status, String logMessage) throws TaskException;

    /**
     * Remove a task.
     *
     * @param ref reference to the task
     *
     * @return
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     */
    void removeTask(TaskRef ref) throws TaskException;

    TasksMapStrategy getTasksMapStrategy();

    /**
     * Get the TaskRevision for a particular revision of a task.
     *
     * @param revis
     *
     * @return TaskRevision object
     */
    C1TaskRevision getTaskRevision(Revis revis) throws TaskException;

    /**
     * Execute the events stored in a Task.  Currently only ModelChangeEvents are executed.
     *
     * @param ref     reference to the Task
     * @param reverse true if the model changes should be performed in reverse.
     *
     * @return boolean success value
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    boolean executeTask(TaskRef ref, ProgressListener listener, boolean reverse) throws TaskException,
                                                                                        DepoException;

    /**
     * List all C1Tasks that may conflict with the given task.  Returns a Map containing the C1Tasks in Collections,
     * keyed by the type of conflict.
     *
     * @param taskRef reference to the task
     *
     * @return a Map containing these keys: "target","modelChanges".  each value is a Collection of C1Tasks.
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     */
    Map findConflicts(TaskRef taskRef)
        throws
        TaskException, DepoException;

    /**
     * List all C1Tasks that may conflict with the given parameters.
     *
     * @param targetUri  target URI
     * @param parentUris URIs of parents that are targets in model changes.
     *
     * @return
     *
     * @throws C1TaskException
     * @throws org.opendepo.services.tasks.TaskException
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Map findConflicts(String targetUri, Collection parentUris)
        throws
        TaskException, DepoException;
}
