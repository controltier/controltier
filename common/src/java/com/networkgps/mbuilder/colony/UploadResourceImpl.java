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
 * UploadResourceImpl.java
 * 
 * User: greg
 * Created: Feb 7, 2005 3:50:02 PM
 * $Id: UploadResourceImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.mbuilder.colony;


import java.util.*;


/**
 * UploadResourceImpl is an implementation of IUploadResource
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class UploadResourceImpl implements IUploadResource{
    private String project;
    private String maprefUri;
    private String extResourcesPath;
    private byte[] extResourceContent;
    private boolean doRestage;

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getExtResourcesPath() {
        return extResourcesPath;
    }

    public void setExtResourcesPath(String extResourcesPath) {
        this.extResourcesPath = extResourcesPath;
    }

    public byte[] getExtResourceContent() {
        return extResourceContent;
    }

    public void setExtResourceContent(byte[] extResourceContent) {
        this.extResourceContent = extResourceContent;
    }

    /**
     * true if a Restage should occur after the resource is modified.
     * @return
     */
    public boolean isDoRestage() {
        return doRestage;
    }

    public void setDoRestage(boolean doRestage) {
        this.doRestage = doRestage;
    }

    public String toString() {
        return "UploadResourceImpl{" +
               "project='" + project + "'" +
               ", maprefUri='" + maprefUri + "'" +
               ", extResourcesPath='" + extResourcesPath + "'" +
               ", extResourceContent={"
               + (null == extResourceContent ? "null" : (extResourceContent.length + " bytes"))
               + "}, doRestage="
               + doRestage
               + "}";

    }
}
