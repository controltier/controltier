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
 * NodeEnt.java
 *
 * Created on December 15, 2003, 3:34 PM
 * $Id: NodeEntImpl.java 9339 2009-07-20 20:54:16Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.List;
import java.util.ArrayList;


/**
 * @author greg
 */
public class NodeEntImpl extends AssemblyEntImpl implements INodeEnt {
    
    /** Holds value of property osFamily. */
    private String osFamily;
    
    /** Holds value of property osName. */
    private String osName;
    
    /** Holds value of property osArch. */
    private String osArch;
    
    /** Holds value of property osVersion. */
    private String osVersion;
    
    /** Holds value of property hostname. */
    private String hostname;
    /**
     * Holds value of property ctlBase.
     */
    private String ctlBase;
    /**
     * Holds value of property ctlHome.
     */
    private String ctlHome;
    /**
     * Holds value of property ctlUsername.
     */
    private String ctlUsername;
    /**
     * Holds value of property ctlPassword.
     */
    private String ctlPassword;

    /** holds selected resource tags */
    private List selectedResourceTags;
    
    /** Creates a new instance of NodeEnt */
    public NodeEntImpl() {
        super();
        selectedResourceTags = new ArrayList();
    }
    
    /** Getter for property osFamily.
     * @return Value of property osFamily.
     *
     */
    public String getOsFamily() {
        return this.osFamily;
    }
    
  
    
    /** Getter for property osName.
     * @return Value of property osName.
     *
     */
    public String getOsName() {
        return this.osName;
    }
    
    /** Getter for property osArch.
     * @return Value of property osArch.
     *
     */
    public String getOsArch() {
        return this.osArch;
    }
    
    /** Getter for property osVersion.
     * @return Value of property osVersion.
     *
     */
    public String getOsVersion() {
        return this.osVersion;
    }
    
    /** Getter for property hostname.
     * @return Value of property hostname.
     *
     */
    public String getHostname() {
        return this.hostname;
    }
    

  /** Setter for property osFamily.
     * @param osFamily New value of property osFamily.
     *
     */
    public void setOsFamily(String osFamily) {
        this.osFamily = osFamily;
    }

    /** Setter for property osName.
     * @param osName New value of property osName.
     *
     */
    public void setOsName(String osName) {
        this.osName = osName;
    }
    
    /** Setter for property osArch.
     * @param osArch New value of property osArch.
     *
     */
    public void setOsArch(String osArch) {
        this.osArch = osArch;
    }
    
    /** Setter for property osVersion.
     * @param osVersion New value of property osVersion.
     *
     */
    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }
    
    /** Setter for property hostname.
     * @param hostname New value of property hostname.
     *
     */
    public void setHostname(String hostname) {
        this.hostname = hostname;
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


    /** Getter for property ctlBase.
     * @return Value of property ctlBase.
     *
     */
    public String getCtlBase() {
        return ctlBase;
    }

    /** Setter for property ctlBase.
     * @param ctlBase New value of property ctlBase.
     *
     */
    public void setCtlBase(String ctlBase) {
        this.ctlBase = ctlBase;
    }

    /** Getter for property ctlHome.
     * @return Value of property ctlHome.
     *
     */
    public String getCtlHome() {
        return ctlHome;
    }

    /** Setter for property ctlHome.
     * @param ctlHome New value of property ctlHome.
     *
     */
    public void setCtlHome(String ctlHome) {
        this.ctlHome = ctlHome;
    }

    /** Getter for property ctlUsername.
     * @return Value of property ctlUsername.
     *
     */
    public String getCtlUsername() {
        return ctlUsername;
    }

    /** Setter for property ctlUsername.
     * @param ctlUsername New value of property ctlUsername.
     *
     */
    public void setCtlUsername(String ctlUsername) {
        this.ctlUsername = ctlUsername;
    }

    /** Getter for property ctlPassword.
     * @return Value of property ctlPassword.
     *
     */
    public String getCtlPassword() {
        return ctlPassword;
    }

    /** Setter for property ctlPassword.
     * @param ctlPassword New value of property ctlPassword.
     *
     */
    public void setCtlPassword(String ctlPassword) {
        this.ctlPassword = ctlPassword;
    }
}
