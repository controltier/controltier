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
 * CnetTaskImpl.java
 * 
 * User: greg
 * Created: Aug 18, 2004 1:18:31 PM
 * $Id: C1TaskImpl.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.tasks.client1;


import com.hp.hpl.jena.rdf.model.Model;
import org.opendepo.depo.map.Revis;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.tasks.*;

import java.util.*;


/**
 * CnetTaskImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
class C1TaskImpl implements C1Task, C1TaskRevision {
    private String targetURI;
    private String commandName;
    private String name;
    private String description;
    private String status;
    private String logMessage;
    private int priority;
    private boolean locked;
    private Date creationDate;
    private Date lastStatusChangeDate;
    private Collection eventDescs;
    private Collection events;
    private String maprefUri;
    private Collection parentURIs;
    private Map removingEntitiesMap;
    private Map replacingEntitiesMap;
    private Model revisionModel;
    private Revis revision;

    public C1TaskImpl() {
        events = new ArrayList();
        eventDescs = new ArrayList();
        parentURIs = new ArrayList();
        removingEntitiesMap = new HashMap();
        replacingEntitiesMap = new HashMap();
    }

    /**
     * Creates a C1TaskImpl from a TaskRevision.
     *
     * @param taskRev
     *
     * @throws C1TaskException
     */
    public C1TaskImpl(TaskRevision taskRev) throws C1TaskException {
        this((Task) taskRev);
        setRevisionModel(taskRev.getRevisionModel());
        setRevision(taskRev.getRevision());
    }

    /**
     * Creates a C1TaskImpl based on an underlying Task definition.
     *
     * @param task
     */
    public C1TaskImpl(Task task) throws C1TaskException {
        this();
        setName(task.getName());
        setDescription(task.getDescription());
        setStatus(task.getStatus());
        setLogMessage(task.getLogMessage());
        setPriority(task.getPriority());
        setLocked(task.isLocked());
        setCreationDate(task.getCreationDate());
        setLastStatusChangeDate(task.getLastStatusChangeDate());
        setEventDescs(task.getEventDescs());
        setEvents(task.getEvents());
        setMaprefUri(task.getMaprefUri());
        setTargetURI(task.getTargetUri());


        for (Iterator i = task.getEventDescs().iterator(); i.hasNext();) {
            EventDesc desc = (EventDesc) i.next();
            if (desc instanceof ModelChangeEventDesc) {
                ModelChangeEventDesc mcdesc = (ModelChangeEventDesc) desc;

                if (!Types.resources.getURI().equals(mcdesc.getStatementPredicateURI())) {
                    continue;
                }
                if (Constants.EVENT_MODEL_CHANGE_OPERATION_ADD.equals(mcdesc.getOperation()) &&
                    null != mcdesc.getStatementObjectURI()) {
                    if (!getParentUris().contains(mcdesc.getStatementSubjectURI())) {
                        getParentUris().add(mcdesc.getStatementSubjectURI());
                    }
                    if (null == getReplacingEntitiesMap().get(mcdesc.getStatementSubjectURI())) {
                        getReplacingEntitiesMap().put(mcdesc.getStatementSubjectURI(), new ArrayList());
                    }
                    ArrayList rep = (ArrayList) getReplacingEntitiesMap().get(mcdesc.getStatementSubjectURI());
                    if (!rep.contains(mcdesc.getStatementObjectURI())) {
                        rep.add(mcdesc.getStatementObjectURI());
                    }
                } else if (Constants.EVENT_MODEL_CHANGE_OPERATION_REMOVE.equals(mcdesc.getOperation()) &&
                           null != mcdesc.getStatementObjectURI()) {
                    if (!getParentUris().contains(mcdesc.getStatementSubjectURI())) {
                        getParentUris().add(mcdesc.getStatementSubjectURI());
                    }
                    if (null == getRemovingEntitiesMap().get(mcdesc.getStatementSubjectURI())) {
                        getRemovingEntitiesMap().put(mcdesc.getStatementSubjectURI(), new ArrayList());
                    }
                    ArrayList rep = (ArrayList) getRemovingEntitiesMap().get(mcdesc.getStatementSubjectURI());
                    if (!rep.contains(mcdesc.getStatementObjectURI())) {
                        rep.add(mcdesc.getStatementObjectURI());
                    }

                }
            } else if (desc instanceof CommanderExecuteEventDesc) {
                CommanderExecuteEventDesc cedesc = (CommanderExecuteEventDesc) desc;
                if (!targetURI.equals(cedesc.getTargetEntityURI())) {
                    continue;
                }
                setCommandName(cedesc.getCommandName());

            }
        }

    }

    public String getTargetUri() {
        return targetURI;
    }

    public void setTargetURI(String targetURI) {
        this.targetURI = targetURI;
    }


    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLogMessage() {
        return logMessage;
    }

    public void setLogMessage(final String msg) {
        logMessage = msg;
    }
    
    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public Date getLastStatusChangeDate() {
        return lastStatusChangeDate;
    }

    public void setLastStatusChangeDate(Date lastStatusChangeDate) {
        this.lastStatusChangeDate = lastStatusChangeDate;
    }

    public Collection getEventDescs() {
        return eventDescs;
    }

    public void setEventDescs(Collection eventDescs) {
        this.eventDescs = eventDescs;
    }

    public Collection getEvents() {
        return events;
    }

    public void setEvents(Collection events) {
        this.events = events;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public Collection getParentUris() {
        return parentURIs;
    }

    public void setParentURIs(Collection parentURIs) {
        this.parentURIs = parentURIs;
    }

    public Map getRemovingEntitiesMap() {
        return removingEntitiesMap;
    }

    public void setRemovingEntitiesMap(Map removingEntitiesMap) {
        this.removingEntitiesMap = removingEntitiesMap;
    }

    public Map getReplacingEntitiesMap() {
        return replacingEntitiesMap;
    }

    public void setReplacingEntitiesMap(Map replacingEntitiesMap) {
        this.replacingEntitiesMap = replacingEntitiesMap;
    }

    public Model getRevisionModel() {
        return revisionModel;
    }

    public void setRevisionModel(Model revisionModel) {
        this.revisionModel = revisionModel;
    }

    public Revis getRevision() {
        return revision;
    }

    public void setRevision(Revis revision) {
        this.revision = revision;
    }
}
