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
 * ExportPatRequestImpl.java
 * 
 * User: greg
 * Created: Aug 10, 2005 12:20:47 PM
 * $Id: ExportPatRequestImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import java.util.*;


/**
 * ExportPatRequestImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class ExportPatRequestImpl implements IExportPatRequest {
    private boolean automaticPublicObjects;
    private String targetUri;
    private int proximity;
    private String direction;
    private String patternName;
    private boolean includeModules;
    private boolean includeTransforms;
    private boolean includeTasks;
    private String project;
    private String patternDesc;
    private String patternBizGroup;
    private String patternTechGroup;
    private String patternMaintainer;
    private String patternMaintainerAddress;
    private String[] publicObjectUris;

    public boolean isAutomaticPublicObjects() {
        return automaticPublicObjects;
    }


    public String getTargetUri() {
        return targetUri;
    }

    public void setTargetUri(String targetUri) {
        this.targetUri = targetUri;
    }

    public int getProximity() {
        return proximity;
    }

    public void setProximity(int proximity) {
        this.proximity = proximity;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getPatternName() {
        return patternName;
    }

    public void setPatternName(String patternName) {
        this.patternName = patternName;
    }

    public boolean isIncludeModules() {
        return includeModules;
    }

    public void setIncludeModules(boolean includeModules) {
        this.includeModules = includeModules;
    }

    public boolean isIncludeTransforms() {
        return includeTransforms;
    }

    public void setIncludeTransforms(boolean includeTransforms) {
        this.includeTransforms = includeTransforms;
    }

    public boolean isIncludeTasks() {
        return includeTasks;
    }

    public void setIncludeTasks(boolean includeTasks) {
        this.includeTasks = includeTasks;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public String getPatternDesc() {
        return patternDesc;
    }

    public void setPatternDesc(String patternDesc) {
        this.patternDesc = patternDesc;
    }

    public String getPatternBizGroup() {
        return patternBizGroup;
    }

    public void setPatternBizGroup(String patternBizGroup) {
        this.patternBizGroup = patternBizGroup;
    }

    public String getPatternTechGroup() {
        return patternTechGroup;
    }

    public void setPatternTechGroup(String patternTechGroup) {
        this.patternTechGroup = patternTechGroup;
    }

    public String getPatternMaintainer() {
        return patternMaintainer;
    }

    public void setPatternMaintainer(String patternMaintainer) {
        this.patternMaintainer = patternMaintainer;
    }

    public String getPatternMaintainerAddress() {
        return patternMaintainerAddress;
    }

    public void setPatternMaintainerAddress(String patternMaintainerAddress) {
        this.patternMaintainerAddress = patternMaintainerAddress;
    }

    public String[] getPublicObjectUris() {
        return publicObjectUris;
    }

    public void setPublicObjectUris(String[] publicObjectUris) {
        this.publicObjectUris = publicObjectUris;
    }

    public void setAutomaticPublicObjects(boolean automaticPublicObjects) {
        this.automaticPublicObjects = automaticPublicObjects;
    }

    public String toString() {
        return "ExportPatRequestImpl{" +
               "automaticPublicObjects=" + automaticPublicObjects +
               ", targetUri='" + targetUri + "'" +
               ", proximity=" + proximity +
               ", direction='" + direction + "'" +
               ", patternName='" + patternName + "'" +
               ", includeModules=" + includeModules +
               ", includeTransforms=" + includeTransforms +
               ", includeTasks=" + includeTasks +
               ", project='" + project + "'" +
               ", patternDesc='" + patternDesc + "'" +
               ", patternBizGroup='" + patternBizGroup + "'" +
               ", patternTechGroup='" + patternTechGroup + "'" +
               ", patternMaintainer='" + patternMaintainer + "'" +
               ", patternMaintainerAddress='" + patternMaintainerAddress + "'" +
               ", publicObjectUris=" + (publicObjectUris == null ? null : Arrays.asList(publicObjectUris)) +
               "}";
    }
}
