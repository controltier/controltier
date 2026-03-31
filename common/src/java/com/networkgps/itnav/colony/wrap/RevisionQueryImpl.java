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
 * RevisionQueryImpl.java
 * 
 * User: greg
 * Created: Nov 11, 2004 4:00:51 PM
 * $Id: RevisionQueryImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import com.networkgps.itnav.colony.Marshallable;

import java.util.*;


/**
 * RevisionQueryImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class RevisionQueryImpl implements IRevisionQuery, Marshallable{
    private List maprefUriList;
    private List comparisonNumberList;
    private List typeNames;
    private List typeComparisonNumberList;
    private String project;

    public List getMaprefUriList() {
        return maprefUriList;
    }

    public void setMaprefUriList(List maprefUriList) {
        this.maprefUriList = maprefUriList;
    }

    public List getComparisonNumberList() {
        return comparisonNumberList;
    }

    public void setComparisonNumberList(List comparisonNumberList) {
        this.comparisonNumberList = comparisonNumberList;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public List getTypeNames() {
        return typeNames;
    }

    public void setTypeNames(List typeNames) {
        this.typeNames = typeNames;
    }

    public List getTypeComparisonNumberList() {
        return typeComparisonNumberList;
    }

    public void setTypeComparisonNumberList(List typeComparisonNumberList) {
        this.typeComparisonNumberList = typeComparisonNumberList;
    }
}
