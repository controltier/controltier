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
 * TaskFilterQueryImpl.java
 * 
 * User: greg
 * Created: Sep 16, 2004 12:46:21 PM
 * $Id: TaskFilterQueryImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


/**
 * TaskFilterQueryImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class TaskFilterQueryImpl extends TaskQueryImpl implements ITaskFilterQuery {
    private String filterStatus;
    private String filterPriority;
    private String filterPrioritygt;
    private String filterPrioritylt;
    private String filterCommand;
    private String filterLocked;
    private String filterName;

    public String getFilterStatus() {
        return filterStatus;
    }

    public void setFilterStatus(String filterStatus) {
        this.filterStatus = filterStatus;
    }

    public String getFilterPriority() {
        return filterPriority;
    }

    public void setFilterPriority(String filterPriority) {
        this.filterPriority = filterPriority;
    }

    public String getFilterPrioritygt() {
        return filterPrioritygt;
    }

    public void setFilterPrioritygt(String filterPrioritygt) {
        this.filterPrioritygt = filterPrioritygt;
    }

    public String getFilterPrioritylt() {
        return filterPrioritylt;
    }

    public void setFilterPrioritylt(String filterPrioritylt) {
        this.filterPrioritylt = filterPrioritylt;
    }

    public String getFilterCommand() {
        return filterCommand;
    }

    public void setFilterCommand(String filterCommand) {
        this.filterCommand = filterCommand;
    }

    public String getFilterLocked() {
        return filterLocked;
    }

    public void setFilterLocked(String filterLocked) {
        this.filterLocked = filterLocked;
    }

    public String getFilterName() {
        return filterName;
    }

    public void setFilterName(String filterName) {
        this.filterName = filterName;
    }
}
