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
 * EntContextImpl.java
 * 
 * User: greg
 * Created: Sep 16, 2004 12:06:43 PM
 * $Id: TaskQueryImpl.java 9667 2010-01-10 17:14:29Z ahonor $
 */
package com.networkgps.itnav.colony.wrap;


import java.util.List;


/**
 * TaskQueryImpl implements ITaskQuery
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9667 $
 */
public class TaskQueryImpl implements ITaskQuery {
    private String project;
    private String resourceType;
    private String resourceName;
    private List results;

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public List getResults() {
        return results;
    }

    public void setResults(List results) {
        this.results = results;
    }
}
