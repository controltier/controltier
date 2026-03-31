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
 * DefaultCnetTasksService.java
 * 
 * User: greg
 * Created: Aug 18, 2004 1:09:14 PM
 * $Id: DefaultC1TasksService.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package org.opendepo.services.tasks.client1;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import org.apache.commons.collections.Predicate;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.tasks.*;
import org.opendepo.services.tasks.client1.utils.C1Factory;
import org.opendepo.services.tasks.client1.utils.Queries;
import org.opendepo.services.tasks.utils.Factory;
import org.opendepo.services.tasks.utils.ResourcePropertyPredicate;
import org.opendepo.services.tasks.utils.ResourceTypePredicate;
import org.opendepo.services.tasks.utils.TaskPropertiesPredicate;
import org.opendepo.services.tasks.vocabulary.Tasks;
import org.opendepo.utils.Mapper;
import org.opendepo.utils.ProgressListener;
import org.opendepo.utils.ProgressMessage;
import org.opendepo.utils.SimpleProgressMessage;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.*;
import java.util.Map;


/**
 * DefaultCnetTasksService is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
class DefaultC1TasksService implements C1TasksService {
    public static Logger logger = Logger.getLogger(DefaultC1TasksService.class);
    private TasksMapStrategy tasksMap;

    DefaultC1TasksService(TasksMapStrategy tasksMap) {
        this.tasksMap = tasksMap;
    }

    public ExtMap getKnowledgeMap() {
        return tasksMap.getKnowledgeMap();
    }

    public TasksMapStrategy getTasksMapStrategy() {
        return tasksMap;
    }

    /**
     * Create a C1Task from a description.
     *
     * @param desc
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     */
    public C1Task createTask(C1TaskDesc desc) throws TaskException {
        ArrayList addevents = new ArrayList();
        ArrayList events = new ArrayList();
        String targetUri = desc.getTargetUri();
        if (null != desc.getParentUris()) {
            for (Iterator j = desc.getParentUris().iterator(); j.hasNext();) {
                String parUri = (String) j.next();
                if (null != desc.getRemovingEntitiesMap().get(parUri)) {
                    Object remobj = desc.getRemovingEntitiesMap().get(parUri);
                    Iterator i = null;
                    if (remobj instanceof Collection) {
                        i = ((Collection) remobj).iterator();
                    } else if (remobj instanceof String[]) {
                        i = Arrays.asList((String[]) remobj).iterator();
                    } else {
                        throw new ClassCastException();
                    }
                    while (i.hasNext()) {
                        String origUri = (String) i.next();
                        events.add(C1Factory.removeResourceEvent(parUri, origUri));
                    }
                }
                if (null != desc.getReplacingEntitiesMap().get(parUri)) {
                    Object remobj = desc.getReplacingEntitiesMap().get(parUri);
                    Iterator i = null;
                    if (remobj instanceof Collection) {
                        i = ((Collection) remobj).iterator();
                    } else if (remobj instanceof String[]) {
                        i = Arrays.asList((String[]) remobj).iterator();
                    } else {
                        throw new ClassCastException();
                    }
                    while (i.hasNext()) {
                        String origUri = (String) i.next();
                        addevents.add(C1Factory.addResourceEvent(parUri, origUri));
                    }
                }
            }
        }
        events.addAll(addevents);
        if (desc.getCommandName() != null) {
            events.add(C1Factory.commanderExecuteEvent(targetUri, desc.getCommandName()));
        }

        Task t = tasksMap.createTask(desc, events, Tasks.C1Task);
        return new C1TaskImpl(t);
    }

    /**
     * Update C1Task from a description.
     *
     * @param ref  reference to the task
     * @param desc desc of the task
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     */
    public C1Task updateTask(TaskRef ref, C1TaskDesc desc) throws TaskException {
        ArrayList rem = new ArrayList();
        ArrayList add = new ArrayList();
        Task torig = tasksMap.getTask(ref);
        boolean seenExec = false;
        for (Iterator i = torig.getEventDescs().iterator(); i.hasNext();) {
            EventDesc evt = (EventDesc) i.next();
            if (evt instanceof CommanderExecuteEventDesc) {
                CommanderExecuteEventDesc cmd = (CommanderExecuteEventDesc) evt;
                seenExec = true;
                if (!cmd.getCommandName().equals(desc.getCommandName())) {
                    rem.add(evt);
                    if (desc.getCommandName() != null) {
                        add.add(Factory.commanderExecuteEventDesc(desc.getTargetUri(), desc.getCommandName()));
                    }
                }
            }
        }
        if (!seenExec && desc.getCommandName() != null) {
            add.add(Factory.commanderExecuteEventDesc(desc.getTargetUri(), desc.getCommandName()));
        }
        Task t = tasksMap.updateTask(ref, desc, rem, add);
        return new C1TaskImpl(t);
    }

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
     * @throws TaskException
     */
    public C1Task updateTaskStatus(TaskRef ref, String status, String logMessage) throws
                                                                                  TaskException {

        Task t = tasksMap.updateTask(ref, Factory.statusChangeTaskDesc(status, logMessage));
        return new C1TaskImpl(t);
    }

    /**
     * Remove a task.
     *
     * @param ref reference to the task
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     */
    public void removeTask(TaskRef ref) throws TaskException {

        tasksMap.removeTask(ref);

    }

    /**
     * Get a C1Task using a reference.
     *
     * @param ref
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     */
    public C1Task getTask(TaskRef ref) throws TaskException {
        return new C1TaskImpl(tasksMap.getTask(ref));
    }

    /**
     * Get the TaskRevision for a particular revision of a task.
     *
     * @param revis
     *
     * @return TaskRevision object
     */
    public C1TaskRevision getTaskRevision(Revis revis) throws TaskException {
        TaskRevision tr = tasksMap.getTaskRevision(revis);
        return new C1TaskImpl(tr);
    }


    private Collection getChangeList(Task task) throws DepoException, C1TaskException {
        return getChangeList(task, false);
    }

    private Collection getChangeList(Task task, boolean reverse) throws DepoException, C1TaskException {
        ArrayList changes = new ArrayList();
        for (Iterator i = task.getEventDescs().iterator(); i.hasNext();) {
            EventDesc desc = (EventDesc) i.next();
            if (desc instanceof ModelChangeEventDesc) {
                ModelChangeEventDesc mcdesc = (ModelChangeEventDesc) desc;

                if (!Types.resources.getURI().equals(mcdesc.getStatementPredicateURI())) {
                    continue;
                }
                ModelChange mc = Factory.fromEventDesc(mcdesc, reverse);
                if (null != mc) {
                    if (!tasksMap.getKnowledgeMap().instanceExists(Utility.instanceRef(mc.getStatementSubjectURI()))) {
                        throw new C1TaskException("A model change cannot be performed.  Operation:"
                                                  + mc.getOperation()
                                                  + ". Parent Instance does not exist: "
                                                  + mc.getStatementSubjectURI());
                    } else if (!tasksMap.getKnowledgeMap().instanceExists(
                        Utility.instanceRef(mc.getStatementObjectURI()))) {
                        throw new C1TaskException("A model change cannot be performed.  Operation:"
                                                  + mc.getOperation()
                                                  + ". Resource Instance does not exist: "
                                                  + mc.getStatementObjectURI());
                    }
                    changes.add(mc);
                } else {
                    logger.debug("ModelChangeDescriptor was invalid, not performing change: " + mcdesc);
                }
            } else if (desc instanceof CommanderExecuteEventDesc) {
                CommanderExecuteEventDesc cedesc = (CommanderExecuteEventDesc) desc;
                if (!task.getTargetUri().equals(cedesc.getTargetEntityURI())) {
                    continue;
                }
                logger.debug("Found CommanderExecuteEvent, command: " + cedesc.getCommandName());

            }
        }
        return changes;
    }

    /**
     * Execute the events stored in a Task.  Currently only ModelChangeEvents are executed.
     *
     * @param ref reference to the Task
     *
     * @return boolean success value
     *
     * @throws C1TaskException
     * @throws TaskException
     * @throws DepoException
     */
    public boolean executeTask(TaskRef ref, final ProgressListener listener) throws TaskException,
                                                                                    DepoException {
        return executeTask(ref, listener, false);
    }

    /**
     * Execute the events stored in a Task.  Currently only ModelChangeEvents are executed.
     *
     * @param ref     reference to the Task
     * @param reverse true if the model changes should be performed in reverse.
     *
     * @return boolean success value
     *
     * @throws C1TaskException
     * @throws TaskException
     * @throws DepoException
     */
    public boolean executeTask(TaskRef ref, final ProgressListener listener, boolean reverse) throws TaskException,
                                                                                                     DepoException {
        Task etask = tasksMap.getTask(ref);
        Collection changes = getChangeList(etask, reverse);
        boolean success = false;

        //this listener interprets messages in the context of the type of changes we are trying to make
        //then only reports failures to the higher-level listener

        ProgressListener mylist = new ProgressListener() {
            public void reportProgress(ProgressMessage progressMessage) {
                if (progressMessage instanceof ModelChangeProgressMessage) {
                    ModelChangeProgressMessage msg = (ModelChangeProgressMessage) progressMessage;
                    if (!msg.isSuccess()
                        && ModelChange.MODEL_CHANGE_OPERATION_REMOVE.equals(msg.getModelChange().getOperation())) {
                        if (msg.getReason() == ModelChangeProgressMessage.ExpectedStatementNotPresent) {
                            listener.reportProgress(new SimpleProgressMessage("The Instance could not be removed as a resource because it is not a resource of the parent. "
                                                                              + msg.getModelChange()
                                                                                .getStatementSubjectURI()
                                                                              + " -> "
                                                                              + msg.getModelChange()
                                                                                .getStatementObjectURI()));
                        } else {
                            listener.reportProgress(new SimpleProgressMessage(msg.getReason().getMessage() +
                                                                              (msg.getMessage()
                                                                              == null
                                                                              ? ""
                                                                              : ": "
                                                                                + msg.getMessage())));

                        }
                    } else if (!msg.isSuccess()) {
                        listener.reportProgress(new SimpleProgressMessage(msg.getReason().getMessage() +
                                                                          (msg.getMessage()
                                                                          == null
                                                                          ? ""
                                                                          : ": "
                                                                            + msg.getMessage())));
                    }

                }
            }
        };

        //tasksMap.updateTask(ref, Factory.statusChangeTaskDesc("Running"));
        //try {
        if (changes.size() > 0) {
            success = tasksMap.getKnowledgeMap().performChanges(changes, true, true, mylist);
        } else {
            logger.info("Task completed with no model changes to be made: " + ref.getMaprefUri());
            success = true;
        }
        //} finally {

        //tasksMap.updateTask(ref, Factory.statusChangeTaskDesc(success ? "Succeeded" : "Failed"));
        //}
        return success;

    }

    /**
     * List all C1Tasks.
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     */
    public Collection listTasks() throws TaskException, DepoException {
        return listTasks(null, null, null);
    }

    /**
     * substitute for apache collections implementation
     */
    public static class AndPredicate implements Predicate {
        Predicate a;
        Predicate b;

        public AndPredicate(Predicate a, Predicate b) {
            this.a = a;
            this.b = b;
        }

        public boolean evaluate(Object o) {
            return a.evaluate(o) && b.evaluate(o);
        }
    }

    /**
     * substitute for apache collections implementation
     */
    public static class OrPredicate implements Predicate {
        Predicate a;
        Predicate b;

        /**
         * two predicates to logically OR together.  null predicate always evaluates to false
         */
        public OrPredicate(Predicate a, Predicate b) {
            this.a = a;
            this.b = b;
        }

        public boolean evaluate(Object o) {
            boolean av = (a != null && a.evaluate(o));
            return av || (b != null && b.evaluate(o));
        }

    }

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
    public Collection listTasks(final String resourceType, String resourceMaprefUri, Map properties)
        throws
        TaskException, DepoException {
        Predicate searchPred = new ResourceTypePredicate(Tasks.C1Task);
        final ExtMap map = tasksMap.getKnowledgeMap();
        if (null != resourceMaprefUri) {
            logger.debug("listTasks for URI: " + resourceMaprefUri);
            searchPred
            = new AndPredicate(searchPred, new ResourcePropertyPredicate(Tasks.task_target, resourceMaprefUri));
        } else if (null != resourceType) {
            logger.debug("listTasks for resourceType: " + resourceType);
            Cls param = map.getCls(map.getTypeURI(resourceType));
            Mapper toClsUri = new Mapper() {
                public Object map(Object a) {
                    return ((ClsMapRef) a).getMaprefUri();
                }
            };
            ArrayList l = new ArrayList();
            l.add(param);
            l.addAll(map.getSubClsList(param));
            final HashSet supers = new HashSet(Mapper.map(toClsUri, l));

            searchPred = new AndPredicate(searchPred,
                                          new Predicate() {
                                              public boolean evaluate(Object o) {
                                                  Resource tres = (Resource) o;
                                                  Resource target = tres.getProperty(Tasks.task_target).getResource();
                                                  try {
                                                      Instance targetInst = map.getInstance(
                                                          Utility.instanceRef(target.getURI()));
                                                      String typeUri = targetInst.getType().getMaprefUri();
                                                      boolean ret = supers.contains(
                                                          targetInst.getType().getMaprefUri());
                                                      logger.debug("check resourceType: " + typeUri + " ? " + ret);
                                                      return ret;
                                                  } catch (DepoException e) {
                                                      logger.warn(e);
                                                      return false;
                                                  }

                                              }
                                          });
        }
        if (null != properties && null != properties.get(TaskPropertiesPredicate.TARGET_RESOURCE_NAME_KEY)) {
            final String testName = (String) properties.get(TaskPropertiesPredicate.TARGET_RESOURCE_NAME_KEY);
            searchPred = new AndPredicate(searchPred,
                                          new Predicate() {
                                              public boolean evaluate(Object o) {
                                                  Resource tres = (Resource) o;
                                                  Resource target = tres.getProperty(Tasks.task_target).getResource();
                                                  try {
                                                      Instance targetInst = map.getInstance(
                                                          Utility.instanceRef(target.getURI()));
                                                      boolean ret = testName.equalsIgnoreCase(
                                                          targetInst.getResourceName());
                                                      logger.debug("check resourceName: " + testName + " ? " + ret);
                                                      return ret;
                                                  } catch (DepoException e) {
                                                      logger.warn(e);
                                                      return false;
                                                  }

                                              }
                                          });
        }
        if (null != properties) {
            logger.debug("listTasks for properties: " + properties);
            searchPred = new AndPredicate(searchPred, new TaskPropertiesPredicate(properties));
        }
        Collection ts = tasksMap.listTasks(searchPred);
        ArrayList c1ts = new ArrayList();
        for (Iterator i = ts.iterator(); i.hasNext();) {
            Task t = (Task) i.next();
            c1ts.add(new C1TaskImpl(t));
        }
        return c1ts;
    }

    public static class ModelChangeConflictsPredicate implements Predicate {
        private HashSet checkUris;

        /**
         * initialize with a list of URIs to check for
         */
        public ModelChangeConflictsPredicate(Collection uris) {
            checkUris = new HashSet(uris);
        }

        public boolean evaluate(Object o) {
            Resource tres = (Resource) o;
            if (tres.hasProperty(Tasks.task_events)) {
                Seq seq = tres.getProperty(Tasks.task_events).getSeq();

                for (NodeIterator i = seq.iterator(); i.hasNext();) {
                    RDFNode evtNod = i.nextNode();
                    if (evtNod.canAs(Resource.class)) {
                        Resource evtRes = (Resource) evtNod.as(Resource.class);
                        if (evtRes.hasProperty(RDF.type, Tasks.ModelChangeEvent) &&
                            evtRes.hasProperty(Tasks.change_statement)) {
                            Resource reRes = evtRes.getProperty(Tasks.change_statement).getResource();
                            ReifiedStatement s2 = (ReifiedStatement) reRes.as(ReifiedStatement.class);
                            Resource subj = s2.getStatement().getSubject();
                            if (checkUris.contains(subj.getURI())) {
                                return true;
                            }
                        }
                    }
                }
            }
            return false;
        }

    }

    /**
     * List all C1Tasks that may conflict with the given task.  Returns a Map containing the C1Tasks in Collections,
     * keyed by the type of conflict.
     *
     * @param taskRef reference to the task
     *
     * @return a Map containing these keys: "target","modelChange".  each value is a Collection of C1Tasks.
     *
     * @throws C1TaskException
     * @throws TaskException
     */
    public Map findConflicts(TaskRef taskRef)
        throws
        TaskException, DepoException {
        C1Task t = getTask(taskRef);

        return findConflicts(t.getTargetUri(), t.getParentUris(), t.getMaprefUri());
    }

    /**
     * List all C1Tasks that may conflict with the given parameters.
     *
     * @param targetUri  target URI
     * @param parentUris URIs of parents that are targets in model changes.
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     * @throws DepoException
     */
    public Map findConflicts(String targetUri, Collection parentUris)
        throws
        TaskException, DepoException {
        return findConflicts(targetUri, parentUris, null);
    }

    /**
     * List all C1Tasks that may conflict with the given parameters.
     *
     * @param targetUri  target URI
     * @param parentUris URIs of parents that are targets in model changes.
     * @param notTaskUri URI of task to never match as a conflict
     *
     * @return
     *
     * @throws C1TaskException
     * @throws TaskException
     * @throws DepoException
     */
    public Map findConflicts(String targetUri, Collection parentUris, final String notTaskUri)
        throws
        TaskException, DepoException {
        if (null == targetUri && (null == parentUris ||  parentUris.size() == 0)) {
            throw new IllegalArgumentException("Both targetUri and parentUris cannot be null");
        }
        Predicate searchPred = new ResourceTypePredicate(Tasks.C1Task);
        if (null != notTaskUri) {
            searchPred = new AndPredicate(searchPred, new Predicate() {
                public boolean evaluate(Object o) {
                    return !notTaskUri.equals(((Resource) o).getURI());
                }
            });
        }
        Predicate targetClause = null;
        if (null != targetUri) {
            targetClause = new ResourcePropertyPredicate(Tasks.task_target, targetUri);
        }
        Predicate changeClause = null;
        if (null != parentUris && parentUris.size() > 0) {
            changeClause = new ModelChangeConflictsPredicate(parentUris);
        }
        Predicate orClause = new OrPredicate(targetClause, changeClause);
        searchPred = new AndPredicate(searchPred, orClause);
        Collection ts = tasksMap.listTasks(searchPred);
        HashMap clts = new HashMap();
        ArrayList targetConflicts = new ArrayList();
        ArrayList modelChanges = new ArrayList();
        for (Iterator i = ts.iterator(); i.hasNext();) {
            Task t = (Task) i.next();
            C1TaskImpl nt = new C1TaskImpl(t);
            if (null != targetUri && targetUri.equals(nt.getTargetUri())) {
                targetConflicts.add(nt);
            } else if (null != parentUris && parentUris.size() > 0) {
                modelChanges.add(nt);
            }
        }
        clts.put("target", targetConflicts);
        clts.put("modelChange", modelChanges);
        return clts;
    }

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
     * @throws DepoException
     */
    public Collection searchMatchingObjects(String typeName, Collection replacementResourceNames, int proximity)
        throws C1TaskException, DepoException {
        return searchMatchingObjects(typeName, replacementResourceNames, proximity, null);
    }

    public Collection searchMatchingObjects(String typeName,
                                            Collection replacementResourceNames,
                                            int proximity,
                                            String targetUri) throws C1TaskException, DepoException {
        ExtMap map = tasksMap.getKnowledgeMap();
        String typeUri = map.getTypeURI(typeName);
        if (!map.clsExists(typeUri)) {
            throw new C1TaskException("Type does not exist: " + typeName);
        }
        Collection reps = map.instancesForQuery(Queries.instancesByNameQuery(replacementResourceNames), "uri");
        if (null == reps || reps.size() == 0) {
            return new ArrayList();
        }
        ArrayList repTypeUris = new ArrayList();
        HashMap repTypes = new HashMap();
        for (Iterator i = reps.iterator(); i.hasNext();) {
            Instance inst = (Instance) i.next();
            String tname = inst.getResourceType();
            repTypeUris.add(map.getTypeURI(tname));
            repTypes.put(map.getTypeURI(tname), inst);
        }
        QueryBuilder qb = Queries.instancesByTypesAndResources(typeUri, repTypeUris, proximity, targetUri);
        Collection finds = map.queryObjects(qb);
        ArrayList beans = new ArrayList();
        for (Iterator i = finds.iterator(); i.hasNext();) {
            String[] resarr = (String[]) i.next();
            if (resarr == null || resarr.length < 2) {
                logger.debug("Skipping lame result: " + resarr);
                continue;
            }
            final String atargetUri = resarr[0];
            final String resUri = resarr[resarr.length - 2];
            final String resTypeUri = resarr[resarr.length - 1];
            String intermed = null;
            if (proximity == 2 && resarr.length == 4) {
                intermed = resarr[1];
            }
            final String intermedf = intermed;
            final Instance ent = (Instance) repTypes.get(resTypeUri);
            beans.add(new TargetMatchResult() {
                public String getReplacedResourceTypeURI() {
                    return resTypeUri;
                }

                public String getReplacedResourceURI() {
                    return resUri;
                }

                public String getIntermedURI() {
                    return intermedf;
                }

                public String getTargetURI() {
                    return atargetUri;
                }

                public Instance getReplacementEntity() {
                    return ent;
                }
            });

        }
        return beans;
    }
}
