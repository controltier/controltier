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

package com.networkgps.itnav.instances.struts;


import com.networkgps.itnav.instances.ReferenceBean;
import com.networkgps.itnav.struts.Form;
import org.apache.struts.action.ActionMapping;
import org.opendepo.entity.AssemblyEntity;

import javax.servlet.http.HttpServletRequest;


/**
 * ControlTier Software Inc. User: alexh Date: Sep 15, 2004 Time: 3:26:17 PM
 */
public class ReferenceForm extends Form {
    private String project;
    private String historyComment;

    public String getFrameworkProject() {
        return project;
    }

    public void setFrameworkProject(String project) {
        this.project = project;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }


    private String maprefUri;

    public ReferenceBean getNewReference() {
        return newReference;
    }

    public void setNewReference(ReferenceBean newReference) {
        this.newReference = newReference;
    }

    private ReferenceBean newReference = new ReferenceBean();


    private String referenceMaprefUri;

    public String getReferenceMaprefUri() {
        return referenceMaprefUri;
    }

    public void setReferenceMaprefUri(String referenceMaprefUri) {
        this.referenceMaprefUri = referenceMaprefUri;
    }

    private AssemblyEntity assembly;

    public AssemblyEntity getAssembly() {
        return assembly;
    }

    public void setAssembly(final AssemblyEntity assembly) {
        this.assembly = assembly;
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }

    public void reset(ActionMapping mapping, HttpServletRequest request) {
        super.reset(mapping, request);
        setAssembly(null);
        setHistoryComment(null);
        setReferenceMaprefUri(null);
        setNewReference(new ReferenceBean());
        setMaprefUri(null);
        setFrameworkProject(null);
        if (getContext().isProjectContext()) {
            setFrameworkProject(getContext().getProject());
        }
        if (getContext().isObjectContext()) {
            setMaprefUri(getContext().getResourceMaprefUri());
        }

    }
}

