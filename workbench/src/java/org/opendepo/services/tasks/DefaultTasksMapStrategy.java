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
 * DefaultTasksMapStrategy.java
 * 
 * User: greg
 * Created: Aug 13, 2004 4:15:28 PM
 * $Id: DefaultTasksMapStrategy.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.tasks;


import com.hp.hpl.jena.datatypes.RDFDatatype;
import com.hp.hpl.jena.datatypes.xsd.XSDDatatype;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.commons.collections.Predicate;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ExtKnowledgeMap;
import org.opendepo.depo.map.LockingAccess;
import org.opendepo.depo.map.ModelLockPlugin;
import org.opendepo.depo.map.Revis;
import org.opendepo.services.metadata.RevisionItemStrategy;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.tasks.utils.Factory;
import org.opendepo.services.tasks.vocabulary.Tasks;
import org.opendepo.utils.ModelHelper;

import java.util.*;


/**
 * DefaultTasksMapStrategy is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
class DefaultTasksMapStrategy implements TasksMapStrategy {
    public static Logger logger = Logger.getLogger(DefaultTasksMapStrategy.class);
    private ExtKnowledgeMap knowledgeMap;
    private TasksPlugin plugin;
    private Model tasksModel;
    private Model archiveModel;
    private LockingAccess lockAccess;

    public DefaultTasksMapStrategy(TasksPlugin plugin, Model tasksModel, Model archiveModel) {
        this.plugin = plugin;
        this.tasksModel = tasksModel;
        this.archiveModel = archiveModel;
    }

    public void setKnowledgeMap(ExtKnowledgeMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
        postSetKnowledgeMap();
    }

    private void postSetKnowledgeMap() {
        final String key = plugin.getPluginName();
        final Model model = getPluginModel();
        final Model archive = getArchiveModel();
        final RevisionItemStrategy revStrat = plugin.getTasksRevisionItemStrategyInstance();
        final String uribase = plugin.getModelUriBase(getKnowledgeMap().getProject());
        lockAccess = getKnowledgeMap().registerModelLockPlugin(new ModelLockPlugin() {
            public String getLockingKey() {
                return key;
            }

            public String getLockingModelURIBase() {
                return uribase;
            }

            public Model getLockingModel() {
                return model;
            }

            public RevisionItemStrategy getRevisionItemStrategy() {
                return revStrat;
            }

            public Object getOwner() {
                return DefaultTasksMapStrategy.this;
            }

            public Model getArchiveModel() {
                return archive;
            }
        });
    }

    private Model getPluginModel() {
        return tasksModel;
    }

    public ExtKnowledgeMap getKnowledgeMap() {
        return knowledgeMap;
    }

    private String newTaskUri() {
        return getPlugin().newTaskUri(getKnowledgeMap().getProject(), tasksModel);
    }

    private String newEventUri() {
        return getPlugin().newEventUri(getKnowledgeMap().getProject(), tasksModel);
    }

    //////////// strategy methods ////////////////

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
    public Task createTask(TaskDesc desc, Collection eventDescs) throws TaskException {
        return createTask(desc, eventDescs, null);
    }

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
    public Task createTask(TaskDesc desc, Collection eventDescs, Resource rdfType) throws TaskException {
        TaskRef newRef = null;
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        ModelHelper help = new ModelHelper(mod);
        boolean commit = false;
        try {
            String maprefUri = newTaskUri();
            newRef = Factory.taskRef(maprefUri);
            if (null == rdfType) {
                rdfType = Tasks.Task;
            }
            Resource r = mod.createResource(maprefUri, rdfType);
            r.addProperty(RDFS.label, desc.getName());
            r.addProperty(RDFS.comment, desc.getDescription());

            help.addProperty(r, Tasks.task_creation_date, new Date());
            String status = desc.getStatus();
            if (null == status) {
                status = "new";
            }
            r.addProperty(Tasks.task_status, status);
            r.addProperty(Tasks.task_lock, desc.isLocked());
            r.addProperty(Tasks.task_priority, desc.getPriority());
            r.addProperty(Tasks.task_log_message, null != desc.getLogMessage()? desc.getLogMessage() : "");
            if (null != desc.getTargetUri()) {
                Resource targetRes = mod.getResource(desc.getTargetUri());
                r.addProperty(Tasks.task_target, targetRes);
            }
            Seq seq = mod.createSeq();
            r.addProperty(Tasks.task_events, seq);
            for (Iterator i = eventDescs.iterator(); i.hasNext();) {
                EventDesc evt = (EventDesc) i.next();
                Resource evtRes = createEventFromDesc(evt, mod);
                seq.add(evtRes);
            }
            getLockAccess().createdItem(r);

            commit = true;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return getTask(newRef);
    }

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
    public Task addTaskEvents(TaskRef ref, Collection eventDescs) throws TaskException {
        int_addTaskEvents(ref, eventDescs);
        return getTask(ref);
    }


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
    private void int_addTaskEvents(TaskRef ref, Collection eventDescs) throws TaskException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        ModelHelper help = new ModelHelper(mod);
        boolean commit = false;
        try {
            String maprefUri = ref.getMaprefUri();
            Resource r = mod.getResource(maprefUri);
            if (!taskExists(ref)) {
                throw new TaskException("Task not found with URI: " + maprefUri);
            }
            Seq seq = r.getProperty(Tasks.task_events).getSeq();
            for (Iterator i = eventDescs.iterator(); i.hasNext();) {
                EventDesc evt = (EventDesc) i.next();
                Resource evtRes = createEventFromDesc(evt, mod);
                seq.add(evtRes);
                getLockAccess().changedItem(r);
            }
            commit = true;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Update the task based on the TaskDesc
     *
     * @param ref  reference to the task
     * @param desc descriptor of the task
     *
     * @return
     *
     * @throws TaskException
     */

    public Task updateTask(TaskRef ref, TaskDesc desc) throws TaskException {
        return updateTask(ref, desc, null, null);
    }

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

    public Task updateTask(TaskRef ref, TaskDesc desc, Collection remEvts, Collection addEvents) throws TaskException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        ModelHelper help = new ModelHelper(mod);
        boolean commit = false;
        try {
            String maprefUri = ref.getMaprefUri();
            if (!taskExists(ref)) {
                throw new TaskException("No task found with URI: " + ref.getMaprefUri());
            }
            Resource r = mod.getResource(maprefUri);
            if (null != desc) {
                if (null != desc.getName() && !help.getName(r).equals(desc.getName())) {
                    r.getProperty(RDFS.label).changeObject(desc.getName());
                    getLockAccess().changedItem(r);

                }
                if (null != desc.getDescription() && !help.getComment(r).equals(desc.getDescription())) {
                    r.getProperty(RDFS.comment).changeObject(desc.getDescription());
                    getLockAccess().changedItem(r);
                }
                if (null != desc.getStatus() && !desc.getStatus().equals(help.getString(r, Tasks.task_status))) {
                    r.getProperty(Tasks.task_status).changeObject(desc.getStatus());
                    help.changeProperty(r, Tasks.task_status_change_date, new Date());
                    getLockAccess().changedItem(r);

                }
                if (null != desc.getLogMessage() && !desc.getLogMessage().equals(help.getString(r, Tasks.task_log_message))) {
                    logger.error("writing logmessage: " + desc.getLogMessage());
                    if (r.hasProperty(Tasks.task_log_message)) {
                        r.getProperty(Tasks.task_log_message).changeObject(desc.getLogMessage());
                        logger.error("updating existing task_log_message statement");
                    } else {
                        r.addProperty(Tasks.task_log_message, desc.getLogMessage());
                        logger.error("adding new task_log_message statement");
                    }
                    getLockAccess().changedItem(r);

                }
                if (!r.hasProperty(Tasks.task_lock) || desc.isLocked() != r.getProperty(Tasks.task_lock).getBoolean()) {
                    r.addProperty(Tasks.task_lock, desc.isLocked());
                    getLockAccess().changedItem(r);

                }
                if (desc.getPriority() >= 0 && desc.getPriority() != r.getProperty(Tasks.task_priority).getInt()) {
                    r.getProperty(Tasks.task_priority).changeObject(desc.getPriority());
                    getLockAccess().changedItem(r);
                }
                if (null != desc.getTargetUri()) {
                    Resource targetRes = mod.getResource(desc.getTargetUri());
                    if (!r.hasProperty(Tasks.task_target, targetRes)) {
                        r.getProperty(Tasks.task_target).changeObject(targetRes);
                        getLockAccess().changedItem(r);
                    }
                }
            }
            if (null != remEvts) {
                int_removeTaskEvents(ref, remEvts);
            }
            if (null != addEvents) {
                int_addTaskEvents(ref, addEvents);
            }
            commit = true;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return getTask(ref);
    }

    /**
     * Update the task based on the TaskDesc
     *
     * @param ref reference to the task
     *
     * @return
     *
     * @throws TaskException
     */

    public void removeTask(TaskRef ref) throws TaskException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        ModelHelper help = new ModelHelper(mod);
        boolean commit = false;
        try {
            String maprefUri = ref.getMaprefUri();
            if (!taskExists(ref)) {
                throw new TaskException("No task found with URI: " + ref.getMaprefUri());
            }
            Resource r = mod.getResource(maprefUri);
            if (r.hasProperty(Tasks.task_events)) {
                Seq evts = r.getProperty(Tasks.task_events).getSeq();
                ArrayList toremove = new ArrayList();
                for (NodeIterator i = evts.iterator(); i.hasNext();) {
                    RDFNode evtNod = i.nextNode();
                    if (evtNod.canAs(Resource.class)) {
                        Resource evtRes = (Resource) evtNod.as(Resource.class);
                        toremove.add(evtRes);
                    }
                }
                for (Iterator i = toremove.iterator(); i.hasNext();) {
                    Resource res = (Resource) i.next();
                    int l = evts.indexOf(res);
                    if (l != 0) {
                        evts.remove(l);
                    }
                    removeEventStatements(res);

                }

            }
            mod.remove(mod.listStatements(Workbench.safeSelector(r, null, (RDFNode) null)));
            getLockAccess().deletedItem(r);

            commit = true;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }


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
    public Task removeTaskEvent(TaskRef ref, EventDesc desc) throws TaskException {
        int_removeTaskEvent(ref, desc);
        return getTask(ref);
    }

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
    public Task removeTaskEvents(TaskRef ref, Collection evts) throws TaskException {
        int_removeTaskEvents(ref, evts);
        return getTask(ref);
    }

    /**
     * Remove events from a task
     *
     * @param ref
     * @param evts
     *
     * @throws TaskException
     */
    private void int_removeTaskEvents(TaskRef ref, Collection evts) throws TaskException {
        for (Iterator j = evts.iterator(); j.hasNext();) {
            EventDesc desc = (EventDesc) j.next();
            int_removeTaskEvent(ref, desc);
        }
    }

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
    private void int_removeTaskEvent(TaskRef ref, EventDesc desc) throws TaskException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        ModelHelper help = new ModelHelper(mod);
        boolean commit = false;
        try {
            String maprefUri = ref.getMaprefUri();
            if (!taskExists(ref)) {
                throw new TaskException("No task found with URI: " + ref.getMaprefUri());
            }

            Resource r = mod.getResource(maprefUri);
            if (r.hasProperty(Tasks.task_events)) {
                Seq evts = r.getProperty(Tasks.task_events).getSeq();
                ArrayList toremove = new ArrayList();
                for (NodeIterator i = evts.iterator(); i.hasNext();) {
                    RDFNode evtNod = i.nextNode();
                    if (evtNod.canAs(Resource.class)) {
                        Resource evtRes = (Resource) evtNod.as(Resource.class);
                        if (equalsEvents(evtRes, desc, mod)) {
                            toremove.add(evtRes);
                            break;
                        }

                    }
                }
                for (Iterator i = toremove.iterator(); i.hasNext();) {
                    Resource res = (Resource) i.next();
                    int l = evts.indexOf(res);
                    if (l != 0) {
                        evts.remove(l);
                    }
                    removeEventStatements(res);
                    getLockAccess().changedItem(r);

                }

            }

            commit = true;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    private void removeEventStatements(Resource evtRes) {
        if (evtRes.hasProperty(RDF.type, Tasks.ModelChangeEvent)) {
            Statement reif = evtRes.getProperty(Tasks.change_statement);
            reif.getResource().removeProperties();
            evtRes.removeProperties();
        } else {
            evtRes.removeProperties();
        }
    }

    private boolean equalsEvents(Resource evtRes, EventDesc evt, Model mod) throws TaskException {
        if (evt instanceof ModelChangeEventDesc) {
            ModelChangeEventDesc desc = (ModelChangeEventDesc) evt;

            if (!evtRes.hasProperty(Tasks.change_operation, modelChangeOperationForString(desc.getOperation()))) {
                return false;
            }
            String subjUri = desc.getStatementSubjectURI();
            Resource subj = mod.getResource(subjUri);
            String predUri = desc.getStatementPredicateURI();
            Property pred = mod.getProperty(predUri);
            Statement orig = null;
            if (null != desc.getStatementObjectURI()) {
                Resource obj = mod.getResource(desc.getStatementObjectURI());

                orig = ResourceFactory.createStatement(subj, pred, obj);
            } else if (null != desc.getStatementObject()) {
                orig = ResourceFactory.createStatement(subj, pred, mod.createLiteral(desc.getStatementObject()));
            } else {
                throw new TaskException("Statement to change has no Object");
            }

            ReifiedStatement origReif = (ReifiedStatement) evtRes.getProperty(Tasks.change_statement).getResource().as(
                ReifiedStatement.class);
            Statement origStm = origReif.getStatement();
            if (!origStm.equals(orig)) {
                return false;
            }

            if (!evtRes.hasProperty(Tasks.change_operation, modelChangeOperationForString(desc.getOperation()))) {
                return false;
            }
            if (Tasks.ModelAlterOp.equals(modelChangeOperationForString(desc.getOperation()))) {
                RDFNode obj = null;
                if (null != desc.getAlterObjectURI()) {
                    obj = mod.getResource(desc.getAlterObjectURI());
                } else if (null != desc.getAlterObject()) {
                    obj = mod.createLiteral(desc.getAlterObject());
                } else {
                    throw new TaskException("Alteration value is not present");
                }
                if (!evtRes.hasProperty(Tasks.change_alter_object, obj)) {
                    return false;
                }
            }
            return true;
        } else if (evt instanceof CommanderExecuteEventDesc) {
            CommanderExecuteEventDesc desc = (CommanderExecuteEventDesc) evt;

            if (!evtRes.hasProperty(Tasks.command_name, desc.getCommandName())) {
                return false;
            }
            Resource target = mod.getResource(desc.getTargetEntityURI());
            return evtRes.hasProperty(Tasks.command_target, target);
        } else {
            return false; //XXX
        }
    }

    private Resource createEventFromDesc(EventDesc evt, Model mod) throws TaskException {
        if (evt instanceof ModelChangeEventDesc) {
            ModelChangeEventDesc desc = (ModelChangeEventDesc) evt;
            Resource evtRes = mod.createResource(newEventUri(), Tasks.ModelChangeEvent);
            evtRes.addProperty(Tasks.change_operation, modelChangeOperationForString(desc.getOperation()));
            String subjUri = desc.getStatementSubjectURI();
            Resource subj = mod.getResource(subjUri);
            String predUri = desc.getStatementPredicateURI();
            Property pred = mod.getProperty(predUri);
            Statement orig = null;
            if (null != desc.getStatementObjectURI()) {
                Resource obj = mod.getResource(desc.getStatementObjectURI());
                orig = ResourceFactory.createStatement(subj, pred, obj);
            } else if (null != desc.getStatementObject()) {
                orig = ResourceFactory.createStatement(subj, pred, mod.createLiteral(desc.getStatementObject()));
            } else {
                throw new TaskException("Statement to change has no Object");
            }
            ReifiedStatement reif = mod.createReifiedStatement(orig);
            evtRes.addProperty(Tasks.change_statement, reif);
            if (Tasks.ModelAlterOp.equals(modelChangeOperationForString(desc.getOperation()))) {
                RDFNode obj = null;
                if (null != desc.getAlterObjectURI()) {
                    obj = mod.getResource(desc.getAlterObjectURI());
                } else if (null != desc.getAlterObject()) {
                    obj = mod.createLiteral(desc.getAlterObject());
                } else {
                    throw new TaskException("Alteration value is not present");
                }
                evtRes.addProperty(Tasks.change_alter_object, obj);
            }
            return evtRes;
        } else if (evt instanceof CommanderExecuteEventDesc) {
            CommanderExecuteEventDesc desc = (CommanderExecuteEventDesc) evt;

            Resource evtRes = mod.createResource(newEventUri(), Tasks.CommanderExecuteEvent);
            evtRes.addProperty(Tasks.command_name, desc.getCommandName());
            Resource target = mod.getResource(desc.getTargetEntityURI());
            evtRes.addProperty(Tasks.command_target, target);
            return evtRes;
        } else {
            return mod.createResource(newEventUri(), Tasks.Event);
        }
    }

    private Resource modelChangeOperationForString(String operation) {
        if (Constants.EVENT_MODEL_CHANGE_OPERATION_ADD.equals(operation)) {
            return Tasks.ModelAddOp;
        } else if (Constants.EVENT_MODEL_CHANGE_OPERATION_ALTER.equals(operation)) {
            return Tasks.ModelAlterOp;
        } else if (Constants.EVENT_MODEL_CHANGE_OPERATION_REMOVE.equals(operation)) {
            return Tasks.ModelRemoveOp;
        } else {
            return null;
        }
    }

    private TasksPlugin getPlugin() {
        return plugin;
    }

    private Task getTask(String maprefUri) throws TaskException {
        return getTask(Factory.taskRef(maprefUri));
    }

    private Task getTask(Resource res) throws TaskException {
        return getTask(res.getURI());
    }

    /**
     * Retrieve a Task object
     *
     * @param ref reference to the Task
     *
     * @return
     *
     * @throws TaskException
     */
    public Task getTask(TaskRef ref) throws TaskException {
        Model mod = getLockAccess().readlockModel();
        try {
            if (!taskExists(ref)) {
                throw new TaskException("Task does not exist with URI: " + ref.getMaprefUri());
            }
            return buildTask(mod, ref.getMaprefUri());
        } finally {
            getLockAccess().unlockModel();
        }
    }

    /**
     * Return the list of all tasks, sorted by creation date.
     *
     * @return
     *
     * @throws TaskException
     */
    public Collection listTasks() throws TaskException {
        return listTasks(taskCreationComparator, new Predicate() {
            public boolean evaluate(Object input) {
                return true;
            }
        });
    }

    /**
     * List tasks based on some search predicate.
     *
     * @param test
     *
     * @return
     *
     * @throws TaskException
     */
    public Collection listTasks(Predicate test) throws TaskException {
        return listTasks(taskCreationComparator, test);
    }

    private Collection listTasks(Comparator comp, Predicate test) throws TaskException {
        Model mod = getLockAccess().readlockModel();
        ModelHelper help = new ModelHelper(mod);
        try {
            StmtIterator stm = mod.listStatements(null, RDF.type, Tasks.Task);
            TreeSet l = new TreeSet(comp);
            while (stm.hasNext()) {
                Statement s = stm.nextStatement();
                Resource r = s.getSubject();
                if (getKnowledgeMap().entityExists(mod, r) && test.evaluate(r)) {
                    l.add(getTask(r));
                }

            }
            stm = mod.listStatements(null, RDF.type, Tasks.C1Task);

            while (stm.hasNext()) {
                Statement s = stm.nextStatement();
                Resource r = s.getSubject();
                if (getKnowledgeMap().entityExists(mod, r) && test.evaluate(r)) {
                    l.add(getTask(r));
                }

            }
            return l;
        } finally {
            getLockAccess().unlockModel();
        }

    }

    private static Comparator revTaskCreationComparator = new Comparator() {
        public int compare(Object o, Object o1) {
            return ((TaskDesc) o1).getCreationDate().compareTo(((TaskDesc) o).getCreationDate());
        }
    };
    private static Comparator taskCreationComparator = new Comparator() {
        public int compare(Object o, Object o1) {
            return ((TaskDesc) o).getCreationDate().compareTo(((TaskDesc) o1).getCreationDate());
        }
    };


    private EventImpl buildEvent(Resource r, ModelHelper help) throws TaskException {
        EventImpl evt = null;
        if (r.hasProperty(RDF.type, Tasks.Event)) {
            evt = new EventImpl();
        } else if (r.hasProperty(RDF.type, Tasks.ModelChangeEvent)) {
            ModelChangeEventImpl mevt = new ModelChangeEventImpl();
            if (!help.hasResource(r, Tasks.change_operation)) {
                throw new TaskException("ModelChangeEvent had no operation specified for Event entity: " + r.getURI());
            }
            Resource operation = r.getProperty(Tasks.change_operation).getResource();
            if (operation.equals(Tasks.ModelAddOp)) {
                mevt.setOperation(Constants.EVENT_MODEL_CHANGE_OPERATION_ADD);
            } else if (operation.equals(Tasks.ModelRemoveOp)) {
                mevt.setOperation(Constants.EVENT_MODEL_CHANGE_OPERATION_REMOVE);
            } else if (operation.equals(Tasks.ModelAlterOp)) {
                mevt.setOperation(Constants.EVENT_MODEL_CHANGE_OPERATION_ALTER);
            } else {
                throw new TaskException("Model Change operation is invalid: " + operation);
            }

            Statement s1 = r.getProperty(Tasks.change_statement);
            Resource reRes = s1.getResource();
            if (reRes.canAs(ReifiedStatement.class)) {
                ReifiedStatement s2 = (ReifiedStatement) reRes.as(ReifiedStatement.class);
                Statement s3 = s2.getStatement();
                Resource subj = s3.getSubject();
                mevt.setStatementSubjectURI(subj.getURI());
                Property p = s3.getPredicate();
                mevt.setStatementPredicateURI(p.getURI());

                RDFNode node = s3.getObject();
                if (node.canAs(Resource.class)) {
                    Resource tres = (Resource) node.as(Resource.class);
                    mevt.setStatementObjectURI(tres.getURI());
                } else if (node.canAs(Literal.class)) {
                    Literal l = (Literal) node.as(Literal.class);
                    if (null != l.getDatatype()) {
                        RDFDatatype type = l.getDatatype();
                        if (type.equals(XSDDatatype.XSDstring)) {
                            mevt.setStatementObjectString(l.getString());
                        } else if (type.equals(XSDDatatype.XSDint)) {
                            mevt.setStatementObjectInt(l.getInt());
                        } else {
                            mevt.setStatementObject(l.getValue());
                        }
                    } else {
                        mevt.setStatementObjectString(l.getString());
                    }
                }
            }
            if (Tasks.ModelAlterOp.equals(operation)) {
                RDFNode node = r.getProperty(Tasks.change_alter_object).getObject();

                if (node.canAs(Resource.class)) {
                    Resource tres = (Resource) node.as(Resource.class);
                    mevt.setAlterObjectURI(tres.getURI());
                } else if (node.canAs(Literal.class)) {
                    Literal l = (Literal) node.as(Literal.class);
                    if (null != l.getDatatype()) {
                        RDFDatatype type = l.getDatatype();
                        if (type.equals(XSDDatatype.XSDstring)) {
                            mevt.setAlterObjectString(l.getString());
                        } else if (type.equals(XSDDatatype.XSDint)) {
                            mevt.setAlterObjectInt(l.getInt());
                        } else {
                            mevt.setAlterObject(l.getValue());
                        }
                    } else {
                        mevt.setAlterObjectString(l.getString());
                    }
                }
            }

            evt = mevt;
        } else if (r.hasProperty(RDF.type, Tasks.CommanderExecuteEvent)) {
            CommanderExecuteEventImpl cevt = new CommanderExecuteEventImpl();
            Resource res = r.getProperty(Tasks.command_target).getResource();
            cevt.setTargetEntityURI(res.getURI());

            String commandName = help.getString(r, Tasks.command_name);
            cevt.setCommandName(commandName);
            evt = cevt;
        }
        if (null != evt) {
            evt.setMaprefUri(r.getURI());
        }
        return evt;
    }

    /**
     * Return true if a Task with the specified URI exists.
     *
     * @param ref
     *
     * @return
     *
     * @throws TaskException
     */
    public boolean taskExists(TaskRef ref) throws TaskException {

        Model mod = getLockAccess().readlockModel();
        try {
            Resource r = mod.getResource(ref.getMaprefUri());
            return getKnowledgeMap().entityExists(mod, r)
                   && (r.hasProperty(RDF.type, Tasks.Task) || r.hasProperty(RDF.type, Tasks.C1Task));
        } finally {
            getLockAccess().unlockModel();
        }
    }

    private boolean taskExists(String maprefUri) throws TaskException {
        return taskExists(Factory.taskRef(maprefUri));
    }

    private boolean taskExists(Resource res) throws TaskException {
        return taskExists(res.getURI());
    }


    private LockingAccess getLockAccess() {
        return lockAccess;
    }

    /**
     * Construct a TaskImpl from a task in the given model.
     *
     * @param newMod        model
     * @param taskMaprefUri URI of the task
     *
     * @return
     *
     * @throws TaskException
     */
    private TaskImpl buildTask(Model newMod, String taskMaprefUri) throws TaskException {
        Resource r = newMod.getResource(taskMaprefUri);
        ModelHelper help = new ModelHelper(newMod);
        String name = help.getName(r);
        String description = help.getComment(r);
        Date creation = help.getDate(r, Tasks.task_creation_date);
        Date lastStatus = help.getDate(r, Tasks.task_status_change_date);
        String status = help.getStringOrBlank(r, Tasks.task_status);
        String logMessage = help.getStringOrBlank(r, Tasks.task_log_message);
        int priority = help.getInt(r, Tasks.task_priority);
        boolean locked = help.getBoolean(r, Tasks.task_lock);
        String targetURI = help.getResourceURI(r, Tasks.task_target);
        String maprefUri = r.getURI();
        TaskImpl t = new TaskImpl(name,
                                  description,
                                  creation,
                                  status,
                                  priority,
                                  locked,
                                  maprefUri,
                                  lastStatus,
                                  targetURI, logMessage);

        ArrayList evtList = new ArrayList();
        EventImpl prev = null;
        if (r.hasProperty(Tasks.task_events)) {
            Seq evts = r.getProperty(Tasks.task_events).getSeq();
            for (NodeIterator i = evts.iterator(); i.hasNext();) {
                RDFNode evtNod = i.nextNode();
                if (evtNod.canAs(Resource.class)) {
                    Resource evtRes = (Resource) evtNod.as(Resource.class);
                    EventImpl evt = buildEvent(evtRes, help);
                    evt.setParentTask(t);
                    evtList.add(evt);
                    evt.setPreviousEvent(prev);
                    if (prev != null) {
                        prev.setNextEvent(evt);
                    }
                    prev = evt;
                }
            }
        }
        t.setEvents(evtList);
        t.setEventDescs(evtList);
        return t;
    }

    /**
     * Get the TaskRevision for a particular revision of a task.
     *
     * @param revis
     *
     * @return TaskRevision object
     */
    public TaskRevision getTaskRevision(Revis revis) throws TaskException {

        TaskImpl t = null;
        Model mod = getLockAccess().readlockModel();
        Model histModel = Workbench.archiveAllHistory() ? getArchiveModel() : mod;
        Workbench.readlock(histModel);
        try {
            Model tMod = ModelFactory.createDefaultModel();
            tMod.setNsPrefixes(histModel.getNsPrefixMap());
            Resource origin = histModel.getResource(revis.getMaprefUri());
            Resource revisRes = histModel.getResource(revis.getURI());
            final Model newMod = Workbench.getRevisionModelStrategy().loadResourceFromRevision(origin,
                                                                                               revisRes,
                                                                                               histModel,
                                                                                               tMod);
            t = buildTask(newMod, revis.getMaprefUri());


            t.setRevision(revis);
            t.setRevisionModel(newMod);
        } finally {
            Workbench.unlockread(histModel);
            getLockAccess().unlockModel();
        }
        return t;
    }

    public Model getArchiveModel() {
        return archiveModel;
    }
}
