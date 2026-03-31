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
 * TasksMapStrategy.java
 * 
 * User: greg
 * Created: Aug 13, 2004 4:15:20 PM
 * $Id: TasksMapStrategy.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.tasks;


import com.hp.hpl.jena.rdf.model.Resource;
import org.apache.commons.collections.Predicate;
import org.opendepo.depo.map.MapStrategy;
import org.opendepo.depo.map.Revis;

import java.util.Collection;


/**
 * TasksMapStrategy is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface TasksMapStrategy extends MapStrategy {
    /**
     * Create a new Task.
     *
     * @param desc       descriptor of the task
     * @param eventDescs Collection of EventDesc instances
     *
     * @return the new Task object
     *
     * @throws TaskException
     */
    Task createTask(TaskDesc desc, Collection eventDescs) throws TaskException;

    /**
     * Retrieve a Task object
     *
     * @param ref reference to the Task
     *
     * @return
     *
     * @throws TaskException
     */
    Task getTask(TaskRef ref) throws TaskException;

    Collection listTasks() throws TaskException;

    /**
     * Return true if a Task with the specified URI exists.
     *
     * @param ref
     *
     * @return
     *
     * @throws TaskException
     */
    boolean taskExists(TaskRef ref) throws TaskException;

    /**
     * List tasks based on some search predicate.
     *
     * @param test
     *
     * @return
     *
     * @throws TaskException
     */
    Collection listTasks(Predicate test) throws TaskException;

    /**
     * Create a new Task, with a specific RDF type.
     *
     * @param desc       descriptor of the task
     * @param eventDescs Collection of EventDesc instances
     * @param rdfType    the rdf type of the Task (must be subtype of Task)
     *
     * @return the new Task object
     *
     * @throws TaskException
     */
    Task createTask(TaskDesc desc, Collection eventDescs, Resource rdfType) throws TaskException;

    /**
     * Create a new Task, with a specific RDF type.
     *
     * @param desc       descriptor of the task
     * @param eventDescs Collection of EventDesc instances
     * @param rdfType    the rdf type of the Task (must be subtype of Task)
     *
     * @return the new Task object
     *
     * @throws TaskException
     */
    Task updateTask(TaskRef ref, TaskDesc desc) throws TaskException;

    /**
     * Add events to an existing task
     *
     * @param ref        reference to the task
     * @param eventDescs collection of EventDesc objects
     *
     * @return
     *
     * @throws TaskException
     */
    Task addTaskEvents(TaskRef ref, Collection eventDescs) throws TaskException;

    /**
     * Remove an event from an existing Task
     *
     * @param ref  reference to the task
     * @param desc description of the event to remove.
     *
     * @return
     *
     * @throws TaskException
     */
    Task removeTaskEvent(TaskRef ref, EventDesc desc) throws TaskException;

    /**
     * Update the task based on the TaskDesc
     *
     * @param ref       reference to the task
     * @param desc      descriptor of the task
     * @param remEvt    descriptor of an event to remove
     * @param addEvents collection of EventDescs to add
     *
     * @return
     *
     * @throws TaskException
     */

    Task updateTask(TaskRef ref, TaskDesc desc, Collection remEvts, Collection addEvents) throws TaskException;

    /**
     * Remove multiple events from an existing Task
     *
     * @param ref  reference to the task
     * @param evts a collection of EventDesc objects
     *
     * @return
     *
     * @throws TaskException
     */
    Task removeTaskEvents(TaskRef ref, Collection evts) throws TaskException;

    /**
     * Update the task based on the TaskDesc
     *
     * @param ref reference to the task
     *
     * @return
     *
     * @throws TaskException
     */

    void removeTask(TaskRef ref) throws TaskException;

    /**
     * Get the TaskRevision for a particular revision of a task.
     *
     * @param revis
     *
     * @return TaskRevision object
     */
    TaskRevision getTaskRevision(Revis revis) throws TaskException;
}
