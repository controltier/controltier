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
 * DeploymentEnt.java
 *
 * Created on December 15, 2003, 3:33 PM
 * $Id: DeploymentEntImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.List;
import java.util.ArrayList;


/**
 * @author greg
 */
public class DeploymentEntImpl extends AssemblyEntImpl implements IDeploymentEnt {
    /**
     * holds selected resource tags
     */
    private List selectedResourceTags;

    /** Creates a new instance of DeploymentEnt */
    public DeploymentEntImpl() {
        super();
        selectedResourceTags = new ArrayList();
    }
    
    /** Holds value of property basedir. */
    private String basedir;

    /** Getter for property basedir.
     * @return Value of property basedir.
     *
     */
    public String getBasedir() {
        return this.basedir;
    }
    
    /** Setter for property basedir.
     * @param basedir New value of property basedir.
     *
     */
    public void setBasedir(String basedir) {
        this.basedir = basedir;
    }

    /** Holds value of property install root **/
    private String installRoot;
    /**
     * Getter for property installroot
     * @return
     */
    public String getInstallRoot() {
        return installRoot;
    }
    /**
     * Setter for property installroot
     * @param dir
     */
    public void setInstallRoot(final String dir) {
        installRoot = dir;
    }

    /** Holds value of property runlevel */
    private String runlevel;

    public String getStartupRank() {
        return this.runlevel;
    }
    
    public void setStartupRank(final String level) {
        this.runlevel = level;
    }

    /** Holds value of property controllerModuleUri */
    private String controllerModuleUri;

    /** Getter for property controllerModuleUri.
     * @return Value of property controllerModuleUri.
     *
     */
    public String getControllerModuleUri() {
       return this.controllerModuleUri;
    }

    /** Setter for property controllerModuleUri.
     * @param controllerModuleUri New value of property controllerModuleUri.
     *
     */
    public void setControllerModuleUri(String controllerModuleUri) {
       this.controllerModuleUri = controllerModuleUri;
    }

    private boolean managesDeployments;

    public boolean getManagesDeployments() {
        return managesDeployments;
    }
    public void setManagesDeployments(final boolean b) {
        managesDeployments = b;
    }

    public List getSelectedResourceTags() {
        return selectedResourceTags;
    }

    public void setSelectedResourceTags(List selectedResourceTags) {
        if (selectedResourceTags == null)
            this.selectedResourceTags = new ArrayList();
        else
            this.selectedResourceTags = selectedResourceTags;
    }
}
