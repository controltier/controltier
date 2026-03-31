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
 * PackageEnt.java
 *
 * Created on December 15, 2003, 3:34 PM
 * $Id: PackageEntImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.List;
import java.util.ArrayList;


/**
 * @author greg
 */
public class PackageEntImpl extends AssemblyEntImpl implements IPackageEnt {
    
    /** Holds value of property packageFilename. */
    private String packageFilename;

    /** Holds value of property packageFiletype */
    private String packageFiletype;

    /** Holds value of property packageBase. */
    private String packageBase;
    
    /** Holds value of property packageVersion. */
    private String packageVersion;
    
    /** Holds value of property packageRelease. */
    private String packageRelease;
    
    /** Holds value of property packageArch. */
    private String packageArch;
    
   /** Holds value of property packageBuildtime. */
    private String packageBuildtime;

   /** Holds value of property packageVendor. */
    private String packageVendor;

    /**
     *  Holds value of property packageRestart
     */
    private boolean packageRestart;
    /**
     * Holds value of property packageRepoURL
     */
    private String packageRepoURL;

    /**
     * holds selected resource tags
     */
    private List selectedResourceTags;

    /** Creates a new instance of PackageEnt */
    public PackageEntImpl() {
        super();
        selectedResourceTags = new ArrayList();
    }
    
    /** Getter for property packageFilename.
     * @return Value of property packageFilename.
     *
     */
    public String getPackageFilename() {
        return this.packageFilename;
    }

    /**
     * Getter for property packageFiletype.
     * @return
     */
    public String getPackageFiletype() {
        return packageFiletype;
    }
    
    /** Getter for property packageBase.
     * @return Value of property packageBase.
     *
     */
    public String getPackageBase() {
        return this.packageBase;
    }
    
    /** Getter for property packageVersion.
     * @return Value of property packageVersion.
     *
     */
    public String getPackageVersion() {
        return this.packageVersion;
    }
    
    /** Getter for property packageRelease.
     * @return Value of property packageRelease.
     *
     */
    public String getPackageRelease() {
        return this.packageRelease;
    }
    
    /** Getter for property packageArch.
     * @return Value of property packageArch.
     *
     */
    public String getPackageArch() {
        return this.packageArch;
    }
    
    /** Getter for property packageBuildtime.
     * @return Value of property packageBuildtime.
     *
     */
    public String getPackageBuildtime() {
        return this.packageBuildtime;
    }
    
    /** Getter for property packageVendor.
     * @return Value of property packageVendor.
     *
     */
    public String getPackageVendor() {
        return this.packageVendor;
    }
    

  /** Setter for property packageFilename.
     * @param packageFilename New value of property packageFilename.
     *
     */
    public void setPackageFilename(String packageFilename) {
        this.packageFilename = packageFilename;
    }

    /**
     * Setter for property packageFiletype.
     * @param type New value of property packageFiletype
     */
    public void setPackageFiletype(String type) {
        packageFiletype = type;
    }

    /** Setter for property packageBase.
     * @param packageBase New value of property packageBase.
     *
     */
    public void setPackageBase(String packageBase) {
        this.packageBase = packageBase;
    }
    
    /** Setter for property packageVersion.
     * @param packageVersion New value of property packageVersion.
     *
     */
    public void setPackageVersion(String packageVersion) {
        this.packageVersion = packageVersion;
    }
    
    /** Setter for property packageRelease.
     * @param packageRelease New value of property packageRelease.
     *
     */
    public void setPackageRelease(String packageRelease) {
        this.packageRelease = packageRelease;
    }
    
    /** Setter for property packageArch.
     * @param packageArch New value of property packageArch.
     *
     */
    public void setPackageArch(String packageArch) {
        this.packageArch = packageArch;
    }

   /** Setter for property packageBuildtime.
     * @param packageBuildtime New value of property packageBuildtime.
     *
     */
    public void setPackageBuildtime(String packageBuildtime) {
        this.packageBuildtime = packageBuildtime;
    }

   /** Setter for property packageVendor.
     * @param packageVendor New value of property packageVendor.
     *
     */
    public void setPackageVendor(String packageVendor) {
        this.packageVendor = packageVendor;
    }

    /**
     *  Getter for property packageRestart
     * @return
     */
    public boolean getPackageRestart() {
        return this.packageRestart;
    }

    /**
     * Setter for property packageRestart
     * @param b
     */
    public void setPackageRestart(boolean b) {
        this.packageRestart = b;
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

    private String packageInstallRoot;
    public String getPackageInstallRoot() {
        return packageInstallRoot;
    }
    public void setPackageInstallRoot(final String dirname) {
        packageInstallRoot = dirname;
    }

    public String getPackageRepoURL() {
        return packageRepoURL;
    }

    public void setPackageRepoURL(String packageRepoURL) {
        this.packageRepoURL = packageRepoURL;
    }

    private String packageReleaseTag;
    /**
     * Getter for property packagereleasetag
     *
     * @return tag
     */
    public String getPackageReleaseTag() {
        return packageReleaseTag;
    }

    /**
     * Setter for property packagereleasetag
     *
     * @param tag new value
     */
    public void setPackageReleaseTag(String tag) {
        packageReleaseTag = tag;
    }

    private String packageInstallRank;
    /**
     * Getter for property installrank
     *
     * @return tag
     */
    public String getPackageInstallRank() {
        return packageInstallRank;
    }

    /**
     * Setter for property installrank
     *
     * @param rank new value
     */
    public void setPackageInstallRank(String rank) {
        packageInstallRank = rank;
    }
}
