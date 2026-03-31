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
 * ProjectEntityBeanBase.java
 *
 * Created on September 15, 2003, 5:16 PM
 * $Id: ProjectTaskEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.HashMap;
import java.util.Collection;

/**
 * Mutable bean implementation of ProjectTaskEntity
 * @author greg
 */
abstract class ProjectTaskEntityBase extends AssemblyEntityBase implements ProjectTaskEntity {
    
    private String actualFinishdate;
    
    private String actualStartdate;
    
    private String assignee;
    
    private String assignor;
    
    private HashMap childTaskMap;
    
    private String[] childTasks;
    
    private HashMap parentTaskMap;
    
    private String[] parentTasks;
    
    private String plannedFinishdate;
    
    private String plannedStartdate;
    
    private String priority;
    
    private Collection priorityOptions;
    
    private String[] selectedChildTasks;
    
    private String status;
    
    private Collection statusOptions;
    
    private String subject;
    
    /** Creates a new instance of ProjectEntityBeanBase */
    public ProjectTaskEntityBase() {
        super();
        setResourceOrder( "ProjectTask" );
    }
    
    /** Creates a new instance of ProjectEntityBeanBase */
    public ProjectTaskEntityBase(String maprefUri) {
        super(maprefUri);
        setResourceOrder( "ProjectTask" );
    }
    
    /** Creates a new instance of ProjectEntityBeanBase */
    public ProjectTaskEntityBase(String maprefUri, String project) {
        super(maprefUri, project);
        setResourceOrder( "ProjectTask" );
    }
    
    public String getActualFinishdate() {
        return actualFinishdate;
    }
    
    public String getActualStartdate() {
        return actualStartdate;
    }
    
    public String getAssignee() {
        return assignee;
    }
    
    public String getAssignor() {
        return assignor;
    }
    
    public HashMap getChildTaskMap() {
        return childTaskMap;
    }
    
    public String[] getChildTasks() {
        return childTasks;
    }
    
    public HashMap getParentTaskMap() {
        return parentTaskMap;
    }
    
    public String[] getParentTasks() {
        return parentTasks;
    }
    
    public String getPlannedFinishdate() {
        return plannedFinishdate;
    }
    
    public String getPlannedStartdate() {
        return plannedStartdate;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public Collection getPriorityOptions() {
        return priorityOptions;
    }
    
    public String[] getSelectedChildTasks() {
        return selectedChildTasks;
    }
    
    public String getStatus() {
        return status;
    }
    
    public Collection getStatusOptions() {
        return statusOptions;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setActualFinishdate(String actualFinishdate) {
        this.actualFinishdate=actualFinishdate;
    }
    
    public void setActualStartdate(String actualStartdate) {
        this.actualStartdate=actualStartdate;
    }
    
    public void setAssignee(String assignee) {
        this.assignee=assignee;
    }
    
    public void setAssignor(String assignor) {
        this.assignor=assignor;
    }
    
    public void setChildTaskMap(HashMap childTaskMap) {
        this.childTaskMap=childTaskMap;
    }
    
    public void setChildTasks(String[] childTasks) {
        this.childTasks=childTasks;
    }
    
    public void setParentTaskMap(HashMap parentTaskMap) {
        this.parentTaskMap=parentTaskMap;
    }
    
    public void setParentTasks(String[] parentTasks) {
        this.parentTasks=parentTasks;
    }
    
    public void setPlannedFinishdate(String plannedFinishdate) {
        this.plannedFinishdate=plannedFinishdate;
    }
    
    public void setPlannedStartdate(String plannedStartdate) {
        this.plannedStartdate=plannedStartdate;
    }
    
    public void setPriority(String priority) {
        this.priority=priority;
    }
    
    public void setPriorityOptions(Collection priorityOptions) {
        this.priorityOptions=priorityOptions;
    }
    
    public void setSelectedChildTasks(String[] selectedChildTasks) {
        this.selectedChildTasks=selectedChildTasks;
    }
    
    public void setStatus(String status) {
        this.status=status;
    }
    
    public void setStatusOptions(Collection statusOptions) {
        this.statusOptions=statusOptions;
    }
    
    public void setSubject(String subject) {
        this.subject=subject;
    }
    
}
