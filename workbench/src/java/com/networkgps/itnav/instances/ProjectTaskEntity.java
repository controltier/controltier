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

//
// $Id: ProjectTaskEntity.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.Map;

import java.util.*;


/**
 * ProjectTaskEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class ProjectTaskEntity extends AssemblyEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ProjectTaskEntity.class.getName());

    /**
     * Constructor
     *
     * @param view
     *
     * @since			JDK1.3
     */

    public ProjectTaskEntity(String maprefUri) {
        super(maprefUri);
        // default
        setResourceType("ProjectTask");
    }

    private String actualStartdate = null;

    public String getActualStartdate() {return this.actualStartdate;}

    public void setActualStartdate(String date) {this.actualStartdate = date;}

    private String actualFinishdate = null;

    public String getActualFinishdate() {return this.actualFinishdate;}

    public void setActualFinishdate(String date) {this.actualFinishdate = date;}

    private String plannedStartdate = null;

    public String getPlannedStartdate() {return this.plannedStartdate;}

    public void setPlannedStartdate(String date) {this.plannedStartdate = date;}

    private String plannedFinishdate = null;

    public String getPlannedFinishdate() {return this.plannedFinishdate;}

    public void setPlannedFinishdate(String date) {this.plannedFinishdate = date;}

    private String status = "NEW";

    public String getStatus() {return this.status;}

    public void setStatus(String status) {this.status = status;}

    private String priority = null;

    public String getPriority() {return this.priority;}

    public void setPriority(String prio) {this.priority = prio;}

    private String assignor = null;

    public String getAssignor() {return this.assignor;}

    public void setAssignor(String assignor) {this.assignor = assignor;}

    private String assignee = null;

    public String getAssignee() {return this.assignee;}

    public void setAssignee(String assignee) {this.assignee = assignee;}

    private String subject = null;

    public String getSubject() {return this.subject;}

    public void setSubject(String subject) {this.subject = subject;}

    private Collection statusOptions = new ArrayList();

    public Collection getStatusOptions() {return this.statusOptions;}

    public void setStatusOptions(Collection statusOptions) {this.statusOptions = statusOptions;}

    private Collection priorityOptions = new ArrayList();

    public Collection getPriorityOptions() {return this.priorityOptions;}

    public void setPriorityOptions(Collection priorityOptions) {this.priorityOptions = priorityOptions;}

    private String[] childTasks = {};

    public String[] getChildTasks() {return this.childTasks;}

    public void setChildTasks(String[] childTasks) { this.childTasks = childTasks;}

    private String[] selectedChildTasks = {};

    public String[] getSelectedChildTasks() {return this.selectedChildTasks;}

    public void setSelectedChildTasks(String[] selectedChildTasks) {this.selectedChildTasks = selectedChildTasks;}

    private HashMap childTaskMap = new HashMap();

    public HashMap getChildTaskMap() {return this.childTaskMap;}

    public void setChildTaskMap(HashMap hm) {this.childTaskMap = hm;}

    private String[] parentTasks = {};

    public String[] getParentTasks() {return this.parentTasks;}

    public void setParentTasks(String[] parentTasksUris) {this.parentTasks = parentTasksUris;}

    private HashMap parentTaskMap = new HashMap();

    public HashMap getParentTaskMap() {return this.parentTaskMap;}

    public void setParentTaskMap(HashMap hm) {this.parentTaskMap = hm;}

    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateProperties(ExtMap map) throws ResourceException {
        super.populateProperties(map);

        Vector rv = new Vector();

        for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

            HashMap hashMap = (HashMap) iter.next();

            String pred = (String) hashMap.get("predicate");
            String literal = (String) hashMap.get("label");
            logger.debug("populateProperties() " + pred + ": " + literal);

//            REFACTOR is this class needed?
//            if ( pred.equals(  ONTOLOGY + "actual-startdate" ) ) {
//                setActualStartdate( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "actual-finishdate" ) ) {
//                setActualFinishdate( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "planned-startdate" ) ) {
//                setPlannedStartdate( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "planned-finishdate" ) ) {
//                setPlannedFinishdate( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "task-status" ) ) {
//                setStatus( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "task-priority" ) ) {
//                setPriority( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "assignor" ) ) {
//                setAssignor( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "assignee" ) ) {
//                setAssignee( literal );
//            }
//            if ( pred.equals( ONTOLOGY + "subject" ) ) {
//                setSubject( literal );
//            }
//            // child tasks
//            if ( pred.equals( ONTOLOGY + "tasks" ) ) {
//                String resMaprefUri = (String)hashMap.get( "maprefUri" );
//                rv.add( resMaprefUri );
//            }
//
        }
        // Child components
        HashMap sr = getSelectedTaskCollection(rv, map);
        setChildTasks((String[]) sr.get("maprefUris"));
        setSelectedChildTasks((String[]) sr.get("maprefUris"));
        setChildTaskMap((HashMap) sr.get("beans"));

        // Parent components
        HashMap parents = getParentTaskCollection(map);
        setParentTasks((String[]) parents.get("maprefUris"));
        setParentTaskMap((HashMap) parents.get("beans"));

        // Populate child tasks into ResourceEntities
        populateChildTasks(map);
        // Setup allowedValues for valid slots for priorities and status
        populateOptionLists(map);
    }


    protected void populateChildTasks(ExtMap map) throws ResourceException {
        HashMap pteMap = new HashMap();
        Set keys = getChildTaskMap().keySet();
        for (Iterator iter = keys.iterator(); iter.hasNext();) {
            String uri = (String) iter.next();
            if (uri.equals(getMaprefUri())) {
                logger.debug("populateChildTasks() found a reference to self. skipping");
                continue;
            }
            ResourceEntity re = (ResourceEntity) getChildTaskMap().get(uri);
            ProjectTaskEntity pte = new ProjectTaskEntity(re.getMaprefUri());
            pte.setProject(getProject());
            pte.load(map);
            logger.debug("Populated child task named: " + pte.getResourceName());
            pteMap.put(uri, pte);
        }
        setChildTaskMap(pteMap);
    }

    /*
     * Lookup allowedValues for enumerated option lists
     */
    public void populateOptionLists(Map map) throws ResourceException {
        // statusOptions
//        List allowedStatusValues = (List) map.getAllowedValues( map.getProp( ONTOLOGY + "task-status" ) );
//        setStatusOptions( allowedStatusValues );
//
//        // priorityOptions
//        List allowedPriorityValues = (List) map.getAllowedValues( map.getProp( ONTOLOGY + "task-priority" ) );
//        Collections.sort( allowedPriorityValues );
//        setPriorityOptions( allowedPriorityValues );
        throw new UnsupportedOperationException(); //REFACTOR
    }

    public void store(ExtMap map) throws ResourceException {
        super.store(map);
        try {
            Instance inst = map.getInstance(Utility.instanceRef(getMaprefUri()));
            //REFACTOR: ProjetTaskEntity
//
//            Cls orderCls = map.getCls(ONTOLOGY + "ProjectTask");
//            inst.setProperty(map.getProp(ONTOLOGY + "order"), orderCls);
//
//            Cls taskCls = null;
//            String subject = getSubject();
//            if (subject.equals("Map")) {
//                taskCls = map.getCls(ONTOLOGY + "MapTask");
//            } else if (subject.equals("DataDoc")) {
//                taskCls = map.getCls(ONTOLOGY + "ViewTask");
//            } else if (subject.equals("AutoDoc")) {
//                taskCls = map.getCls(ONTOLOGY + "DocumentTask");
//            } else {
//                logger.debug("task subject: '" + subject + "'. Setting to ProjectTask");
//                taskCls = map.getCls(ONTOLOGY + "ProjectTask");
//            }
//            setResourceType(taskCls.getName());
//            inst.setType(taskCls);
//
//            inst.setProperty(map.getProp(ONTOLOGY + "actual-startdate"), getActualStartdate());
//            inst.setProperty(map.getProp(ONTOLOGY + "actual-finishdate"), getActualFinishdate());
//            inst.setProperty(map.getProp(ONTOLOGY + "planned-startdate"), getPlannedStartdate());
//            inst.setProperty(map.getProp(ONTOLOGY + "planned-finishdate"), getPlannedFinishdate());
//            inst.setProperty(map.getProp(ONTOLOGY + "task-status"), getStatus());
//            inst.setProperty(map.getProp(ONTOLOGY + "task-priority"), getPriority());
//            inst.setProperty(map.getProp(ONTOLOGY + "assignor"), getAssignor());
//            inst.setProperty(map.getProp(ONTOLOGY + "assignee"), getAssignee());
//            inst.setProperty(map.getProp(ONTOLOGY + "subject"), getSubject());
//
//            String[] tasks = getSelectedChildTasks();
//            Collection tasksToSave = new ArrayList();
//            if (null != tasks && tasks.length > 0) {
//                for (int i = 0; i < tasks.length; i++) {
//                    String resMaprefUri = (String) tasks[i];
//                    Instance resInst = map.getInstance(Utility.instanceRef(resMaprefUri));
//                    tasksToSave.add(resInst);
//                    logger.debug("added child task: " + resInst.getName());
//                }
//            }
//            inst.setResources(map.getProp(ONTOLOGY + "tasks"), tasksToSave);

        } catch (DepoException e) {
            throw new ResourceException("Failed storing ProjectTask: " + e.getMessage());
        }
    }


    /*
     * Instances of the Assembly class or its subclasses have bound resources. These
     * bound resourecs are passed in as selectedUris. The web tier needs a string
     * array with their maprefUris and a hashmap to contain the objects converted to beans
     */
    protected HashMap getSelectedTaskCollection(Collection selectedUris, Map map) throws ResourceException {
        HashMap resourceMap = new HashMap();

        try {
            for (Iterator iter = selectedUris.iterator(); iter.hasNext();) {
                String maprefUri = (String) iter.next();
                // Firstly let's be sure this instance isn't a dangling reference!
                Instance ri = null;
                try {
                    ri = map.getInstance(Utility.instanceRef(maprefUri));
                } catch (DepoException e) {
                    logger.error("Found a broken mapref reference. Skipping maprefUri: " + maprefUri);
                    continue;
                }
                Cls type = ri.getType();
                if (null == type) {
                    logger.error("Found a dangling reference. Skipping maprefUri: " + maprefUri);
                    continue;
                }
                // Secondly don't allow references to self
                if (maprefUri.equals(getMaprefUri())) {
                    continue;
                }
                // process selected entities
                Cls rc = map.getCls(type.getMaprefUri());
                ResourceEntity rb = new ResourceEntity(maprefUri);
                rb.setProject(getProject());
                rb.setResourceName(ri.getName());
                rb.setResourceType(type.getName());
                rb.setDescription(ri.getDocumentation());
                resourceMap.put(maprefUri, rb);
            }
            Set keys = resourceMap.keySet();
            String[] maprefUris = (String[]) keys.toArray(new String[keys.size()]);
            HashMap hm = new HashMap();
            hm.put("maprefUris", maprefUris);
            hm.put("beans", resourceMap);
            return hm;
        } catch (DepoException e) {
            throw new ResourceException(e);
        }

    }

    /*
     * Parent Task entities...
     */
    public HashMap getParentTaskCollection(Map map) throws ResourceException {
//        HashMap resourceMap = new HashMap();
//        Instance instance = null;
//        try {
//            instance = map.getInstance( Utility.instanceRef(getMaprefUri()) );
//        } catch (DepoException e) {
//            throw new ResourceException(e);
//        }
//        Property property = map.getProp( ONTOLOGY + "tasks" );
//        Collection parents = map.getReferers(instance, property);
//        for (Iterator iter = parents.iterator(); iter.hasNext(); ) {
//            Instance parent = (Instance) iter.next();
//            Cls rc = map.getCls( parent.getType().getMaprefUri() );
//            ResourceEntity rb = new ResourceEntity(parent.getMaprefUri() );
//            rb.setMaprefUri( parent.getMaprefUri() );
//            rb.setResourceName( parent.getName() );
//            rb.setResourceType( rc.getName() );
//            rb.setDescription( parent.getDocumentation() );
//            rb.setProject( getFrameworkProject() );
//            resourceMap.put( parent.getMaprefUri(), rb );
//        }
//        Set keys = resourceMap.keySet();
//        String[] maprefUris = (String[]) keys.toArray(new String[0]);
//        HashMap hm = new HashMap();
//        hm.put( "maprefUris", maprefUris );
//        hm.put( "beans", resourceMap );
//        return hm;
        throw new UnsupportedOperationException();
    }

    /*
     * Filter the resources using property facets and return. Used by the
     * ResourceInput action class.
     */
    public HashMap getConstrainedChildTaskCollection(Map kMap) throws ResourceException {
//        HashMap map = new HashMap();
//        Instance instance = null;
//        try {
//            instance = kMap.getInstance( Utility.instanceRef(getMaprefUri()) );
//        } catch (DepoException e) {
//            throw new ResourceException(e);
//        }
//        Cls cls = kMap.getCls( instance.getType().getMaprefUri() );
//        Property property = kMap.getProp( kMap.getOntology() + "tasks" );
//        Collection found = property.getAllowedClses( cls );
//        HashMap resourceMap = new HashMap();
//        // for each allowed class found, get it's subclasses and direct instances
//        for ( Iterator iter = found.iterator(); iter.hasNext(); ) {
//            Cls allowedCls = (Cls) iter.next();
//            logger.debug("looking for instances of allowedClass: "+ allowedCls.getName());
//            Collection alwedClsSubclasses = kMap.getSubclasses(allowedCls);
//            alwedClsSubclasses.add( allowedCls );
//            for ( Iterator siter = alwedClsSubclasses.iterator(); siter.hasNext(); ) {
//                Cls allwedClsSubclass = (Cls) siter.next();
//                Collection allowedInstances = kMap.getDirectInstances(allwedClsSubclass);
//                for ( Iterator diter = allowedInstances.iterator(); diter.hasNext(); ) {
//                    Instance inst = (Instance) diter.next();
//                    if ( inst.getMaprefUri().equals( getMaprefUri() ) ) {
//                        // skip self to avoid recursive self referencing bindings
//                        continue;
//                    }
//                    ResourceEntity rb = new ResourceEntity( inst.getMaprefUri() );
//                    rb.setProject( getFrameworkProject() );
//                    rb.setResourceName( inst.getName() );
//                    rb.setResourceType( inst.getType().getName() );
//                    rb.setDescription( inst.getDocumentation() );
//                    resourceMap.put( inst.getMaprefUri(), rb );
//                    logger.debug("added allowed task instance: " + rb.getResourceName());
//                }
//            }
//        }
//        Set keys = resourceMap.keySet();
//        String[] maprefUris = (String[]) keys.toArray(new String[0]);
//        HashMap hm = new HashMap();
//        hm.put( "maprefUris", maprefUris);
//        hm.put( "beans", resourceMap);
//
//        return hm;
        throw new UnsupportedOperationException();
    }

    /*
     * Overrides default by filtering out instances of ProjectTask and its subclasses.
     */
    public HashMap getConstrainedResourceCollection(Map kMap) throws ResourceException {
//
//        HashMap hm = super.getConstrainedResourceCollection(kMap);
//        HashMap beans = (HashMap) hm.get( "beans" );
//        String[] maprefUris = (String[]) hm.get( "maprefUris" );
//        HashMap constrainedResourceMap = new HashMap();
//        Cls projTaskCls = kMap.getCls( ONTOLOGY + "ProjectTask" );
//        for (int i = 0; i < maprefUris.length ; i++ ) {
//            Instance inst = null;
//            try {
//                inst = kMap.getInstance( Utility.instanceRef(maprefUris[i]) );
//            } catch (DepoException e) {
//                throw new ResourceException(e);
//            }
//            Cls instCls = inst.getType();
//
//            if ( kMap.hasSuperclass( instCls, projTaskCls ) ) {
//                continue;
//            } else {
//                // add it to the map
//                constrainedResourceMap.put( maprefUris[i], beans.get( maprefUris[i] ) );
//            }
//        }
//
//        // Create a new map for the filtered set.
//        HashMap contrained = new HashMap();
//        Set keys = constrainedResourceMap.keySet();
//        String[] constrainedMaprefUris = (String[]) keys.toArray(new String[0]);
//        contrained.put( "maprefUris", constrainedMaprefUris );
//        contrained.put( "beans", constrainedResourceMap );
//        return contrained;
        throw new UnsupportedOperationException();
    }
}

