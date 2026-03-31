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
 * OpsForm.java
 * 
 * User: greg
 * Created: Oct 7, 2005 6:37:36 PM
 * $Id: OpsForm.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.ops.struts;


import com.networkgps.itnav.struts.Form;
import org.apache.struts.action.ActionMapping;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;


/**
 * OpsForm provides the input to the process beans.  It retrieves the selected project and maprefUri
 * inside the reset() method.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class OpsForm extends Form {

    private String maprefUri;
    private String[] selectedMaprefUris;
    private String[] chosenMaprefUris;
    private String comment;

    private String resourceType;
    private String ukey;
    private String targetType;
    private String intermediateType;
    private boolean childDependencies = true;
    private boolean intermediateChildren = true;
    private boolean directOnly = false;
    /**
     * summary mode indicator.  null is equivalent to 'summary', or basic mode.
     */
    private String summaryMode;

    /**
     * generic data map for basic mode
     */
    private Map summaryData;
    private String queryKey;
    private String queryValue;

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }



    public void reset(ActionMapping mapping, HttpServletRequest request) {
        super.reset(mapping, request);

        if (getContext().isProjectContext()) {
            setFrameworkProject(getContext().getProject());
        }
        if (getContext().isObjectContext()) {
            setMaprefUri(getContext().getResourceMaprefUri());
        }
        setUkey(null);
        setQueryKey(null);
        setQueryValue(null);
        setTargetType(null);
        setIntermediateType(null);
        setChildDependencies(true);
        setIntermediateChildren(true);
        setDirectOnly(false);

    }

    public String[] getSelectedMaprefUris() {
        return selectedMaprefUris;
    }

    public void setSelectedMaprefUris(String[] selectedMaprefUris) {
        this.selectedMaprefUris = selectedMaprefUris;
    }

    public String[] getChosenMaprefUris() {
        return chosenMaprefUris;
    }

    public void setChosenMaprefUris(String[] chosenMaprefUris) {
        this.chosenMaprefUris = chosenMaprefUris;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getUkey() {
        return ukey;
    }

    public void setUkey(String ukey) {
        this.ukey = ukey;
    }

    public Map getSummaryData() {
        return summaryData;
    }

    public void setSummaryData(Map summaryData) {
        this.summaryData = summaryData;
    }

    public String getSummaryMode() {
        return summaryMode;
    }

    public void setSummaryMode(String summaryMode) {
        this.summaryMode = summaryMode;
    }

    public String getQueryKey() {
        return queryKey;
    }

    public void setQueryKey(String queryKey) {
        this.queryKey = queryKey;
    }

    public String getQueryValue() {
        return queryValue;
    }

    public void setQueryValue(String queryValue) {
        this.queryValue = queryValue;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getIntermediateType() {
        return intermediateType;
    }

    public void setIntermediateType(String intermediateType) {
        this.intermediateType = intermediateType;
    }

    public boolean isChildDependencies() {
        return childDependencies;
    }

    public void setChildDependencies(boolean childDependencies) {
        this.childDependencies = childDependencies;
    }

    public boolean isIntermediateChildren() {
        return intermediateChildren;
    }

    public void setIntermediateChildren(boolean intermediateChildren) {
        this.intermediateChildren = intermediateChildren;
    }

    public boolean isDirectOnly() {
        return directOnly;
    }

    public void setDirectOnly(boolean directOnly) {
        this.directOnly = directOnly;
    }
}
