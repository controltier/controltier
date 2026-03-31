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

package com.controltier.commander.types;

import com.networkgps.itnav.colony.wrap.DeploymentEntImpl;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Deployment extends Assembly {

    private String basedir = "";

    public void setBasedir(String type) {
        this.basedir = type;
    }

    public String getBasedir() {
        return this.basedir;
    }

    private String installRoot = "";

    public void setInstallRoot(String dir) {
        this.installRoot = dir;
    }

    public String getInstallRoot() {
        return this.installRoot;
    }

    private String controllerModuleUri = "";

    public void setControllerModuleUri(String controllerModuleUri) {
        this.controllerModuleUri = controllerModuleUri;
    }

    public String getControllerModuleUri() {
        return this.controllerModuleUri;
    }

    private String startupRank = "";

    public String getStartuprank() {
        return startupRank;
    }

    public void setRunlevel(final String runlevel) {
        setStartuprank(runlevel);
    }

    public void setStartuprank(final String rank) {
        startupRank = rank;
    }

    public boolean validate() {
        super.validate();
        return null != basedir;
    }

    public String usage() {
        return "<deployment name=\"aName\"\n" +
                "   type=\"aType\"\n" +
                "   description=\"a description\"\n" +
                "   runlevel=\"runlevel\"\n" +
                "   maprefUri=\"aMaprefUri\"\n" +
                "   installRoot=\"installRoot\"\n" +
                "   startuprank=\"rank\"\n" +
                "   basedir=\"aBasedir\"/>";
    }

    public String toString() {
        return "Deployment{"
                + "name=" + getName()
                + ", type=" + getType()
                + ", description=" + getDescription()
                + ", maprefUri=" + getMaprefUri()
                + ", installRoot=" + getInstallRoot()
                + ", startuprank=" + getStartuprank()
                + ", basedir=" + getBasedir()
                + "}";
    }

    public ResourceEntImpl populateEnt() {
        DeploymentEntImpl dei = new DeploymentEntImpl();
        dei.setMaprefUri(this.getMaprefUri());
        dei.setName(this.getName());
        dei.setType(this.getType());
        dei.setDescription(this.getDescription());
        dei.setBasedir(this.getBasedir());
        dei.setInstallRoot(this.getInstallRoot());
        dei.setFrameworkProject(this.getFrameworkProject());
        dei.setComment(this.getComment());
        dei.setAuthor(this.getAuthor());
        dei.setStartupRank(this.getStartuprank());
        dei.setIncludeExistingResources(this.getIncludeExistingResources());
        dei.setControllerModuleUri(this.getControllerModuleUri());

        List refUris = new ArrayList();
        for (Iterator iter = entityRefs.iterator(); iter.hasNext();) {
            EntityReference er = (EntityReference) iter.next();
            er.validAttributes();
            refUris.add(er.getMaprefUri());
            //logger.info("added entityreference with mapref-uri:" + er.getMaprefUri());
        }
        dei.setSelectedResources(refUris);
        return dei;
    }
}

