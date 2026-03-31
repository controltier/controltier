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
 * SearchForm.java
 * 
 * User: greg
 * Created: Sep 8, 2004 2:50:46 PM
 * $Id: SearchForm.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package com.networkgps.itnav.instances.struts;


import java.util.Collection;


/**
 * SearchForm is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class SearchForm extends InstanceForm {

    private String targetUri;
    private Collection removingEntities;
    private Collection replacingEntities;
    private String targetType;
    private String replacementResources;
    private int parentRelationDegrees;
    private String historyComment;

    public String getTargetUri() {
        return targetUri;
    }

    public void setTargetUri(String targetUri) {
        this.targetUri = targetUri;
    }

    public Collection getRemovingEntities() {
        return removingEntities;
    }

    public void setRemovingEntities(Collection removingEntities) {
        this.removingEntities = removingEntities;
    }

    public Collection getReplacingEntities() {
        return replacingEntities;
    }

    public void setReplacingEntities(Collection replacingEntities) {
        this.replacingEntities = replacingEntities;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getReplacementResources() {
        return replacementResources;
    }

    public void setReplacementResources(String replacementResources) {
        this.replacementResources = replacementResources;
    }

    public int getParentRelationDegrees() {
        return parentRelationDegrees;
    }

    public void setParentRelationDegrees(int parentRelationDegrees) {
        this.parentRelationDegrees = parentRelationDegrees;
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }
}
