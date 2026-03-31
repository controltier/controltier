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
 * TaskImpl.java
 * 
 * User: greg
 * Created: Aug 17, 2004 11:12:06 AM
 * $Id: TaskImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.tasks;


import com.hp.hpl.jena.rdf.model.Model;
import org.opendepo.depo.map.Revis;

import java.util.Collection;
import java.util.Date;


/**
 * TaskImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class TaskImpl implements Task, TaskRevision {
    private String status;
    private int priority;
    private boolean locked;
    private String maprefUri;
    private Date creationDate;
    private Date lastStatusChangeDate;
    private Collection events;
    private Collection eventDescs;
    private String name;
    private String description;
    private String targetURI;
    private Model revisionModel;
    private Revis revision;
    private String logMessage;

    public TaskImpl() {

    }

    public TaskImpl(String name,
                    String description,
                    Date creationDate,
                    String status,
                    int priority,
                    boolean locked,
                    String maprefUri,
                    Date lastStatusChangeDate,
                    String targetURI, String logMessage) {
        this.name = name;
        this.description = description;
        this.creationDate = creationDate;
        this.status = status;
        this.priority = priority;
        this.locked = locked;
        this.maprefUri = maprefUri;
        this.lastStatusChangeDate = lastStatusChangeDate;
        this.targetURI = targetURI;
        this.logMessage = logMessage;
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

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public Collection getEvents() {
        return events;
    }

    public void setEvents(Collection events) {
        this.events = events;
    }

    public Collection getEventDescs() {
        return eventDescs;
    }

    public void setEventDescs(Collection eventDescs) {
        this.eventDescs = eventDescs;
    }

    public Date getLastStatusChangeDate() {
        return lastStatusChangeDate;
    }

    public void setLastStatusChangeDate(Date lastStatusChangeDate) {
        this.lastStatusChangeDate = lastStatusChangeDate;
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

    public String getTargetUri() {
        return targetURI;
    }

    public void setTargetURI(String targetURI) {
        this.targetURI = targetURI;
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
