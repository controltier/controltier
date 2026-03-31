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

package com.networkgps.itnav.instances;


import com.networkgps.itnav.context.ContextProcessBeanBase;
import org.opendepo.depo.map.Reference;

import java.util.HashMap;


/**
 * ControlTier Software Inc. User: alexh Date: Sep 15, 2004 Time: 3:28:16 PM
 */
public class ReferenceBean extends ContextProcessBeanBase implements Reference {
    private String historyComment;
    private String maprefUri;

    public String getFrameworkProject() {
        return project;
    }

    public void setFrameworkProject(final String project) {
        this.project = project;
    }

    private String project;
    private String name;
    private String description;
    private String resourceProject;
    private String resourceType;

    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public String getResourceProject() {
        return resourceProject;
    }

    public void setResourceProject(final String resourceProject) {
        this.resourceProject = resourceProject;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(final String resourceType) {
        this.resourceType = resourceType;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(final String resourceName) {
        this.resourceName = resourceName;
    }

    private String resourceName;

    public String getReferenceMaprefUri() {
        return referenceMaprefUri;
    }

    public void setReferenceMaprefUri(final String referenceMaprefUri) {
        this.referenceMaprefUri = referenceMaprefUri;
    }

    private String referenceMaprefUri;


    public AssemblyEntity getAssembly() {
        return assembly;
    }

    public void setAssembly(final AssemblyEntity assembly) {
        this.assembly = assembly;
    }

    private AssemblyEntity assembly;


    public ReferenceBean getNewReference() {
        return newReference;
    }

    public void setNewReference(final ReferenceBean newReference) {
        this.newReference = newReference;
    }

    private ReferenceBean newReference;

    public String getAuthor() {
        return author;
    }

    public void setAuthor(final String author) {
        this.author = author;
    }

    private String author;

    public String getResourceMaprefUri() {
        return resourceMaprefUri;
    }

    public void setResourceMaprefUri(final String resourceMaprefUri) {
        this.resourceMaprefUri = resourceMaprefUri;
    }

    private String resourceMaprefUri;

    private String resourceExists = "false";

    public void setResourceExists(final String b) {
        resourceExists = b;
    }

    public String getResourceExists() {
        return resourceExists;
    }


    public String toString() {
        return "ReferenceBean{" +
               "name=" + name +
               ", maprefUri=" + getMaprefUri() +
               ", resourceProject=" + resourceProject +
               ", resourceType=" + resourceType +
               ", resourceName=" + resourceName +
               ", referenceMaprefUri=" + referenceMaprefUri +
               "}";

    }


    /**
     * Populates the fields of ReferenceBean from data from Reference map object.
     *
     * @param ref
     */
    public void fill(final Reference ref) {
        setName(ref.getName());
        setDescription(ref.getDescription());
        setMaprefUri(ref.getMaprefUri());
        setResourceProject(ref.getResourceProject());
        setResourceType(ref.getResourceType());
        setResourceName(ref.getResourceName());
        setResourceExists(ref.getResourceExists());
        setReferenceMaprefUri(ref.getReferenceMaprefUri());
    }

    public HashMap getParamsByMapref() {
        final HashMap params = new HashMap();
        params.put("maprefUri", getMaprefUri());
        params.put("referenceMaprefUri", getReferenceMaprefUri());
        params.put("project", getFrameworkProject());
        return params;
    }

    public HashMap getResourceParamsByMapref() {
        final HashMap params = new HashMap();
        params.put("maprefUri", getResourceMaprefUri());
        params.put("referenceMaprefUri", getReferenceMaprefUri());
        params.put("resourceEntity.maprefUri", getResourceMaprefUri());
        params.put("resourceEntity.project", getResourceProject());
        params.put("project", getResourceProject());
        params.put("project", getResourceProject()); // synonym with project
        return params;
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }
}
