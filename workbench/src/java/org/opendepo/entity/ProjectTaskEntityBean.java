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
 * ProjectTaskEntityBean.java
 *
 * Created on September 15, 2003, 5:09 PM
 * $Id: ProjectTaskEntityBean.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.entity;

import java.util.HashMap;
import java.util.Collection;

/**
 *
 * @author  greg
 */
public interface ProjectTaskEntityBean extends ProjectTaskEntity, AssemblyEntityBean {
    
    public void setActualFinishdate(String finishdate);
    
    public void setActualStartdate(String startdate);
    
    public void setAssignee(String assignee);
    
    public void setAssignor(String assignor);
    
    public void setChildTaskMap(HashMap childTaskMap);
    
    public void setChildTasks(String[] childTasks);
    
    public void setParentTaskMap(HashMap parentTaskMap);
    
    public void setParentTasks(String[] parentTasks);
    
    public void setPlannedFinishdate(String plannedFinishdate);
    
    public void setPlannedStartdate(String plannedStartdate);
    
    public void setPriority(String priority);
    
    public void setPriorityOptions(Collection priorityOptions);
    
    public void setSelectedChildTasks(String[] selectedChildTasks);
    
    public void setStatus(String status);
    
    public void setStatusOptions(Collection statusOptions);
    
    public void setSubject(String subject);
    
}
