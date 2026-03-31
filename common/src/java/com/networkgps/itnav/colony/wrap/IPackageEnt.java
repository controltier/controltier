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
 * IPackageEnt.java
 *
 * Created on December 15, 2003, 3:58 PM
 * $Id: IPackageEnt.java 9339 2009-07-20 20:54:16Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.List;


/**
 *
 * @author  alexh
 */
public interface IPackageEnt extends IAssemblyEnt {
    
   /** Getter for property packageFilename.
     * @return Value of property packageFilename.
     *
     *
     */
    public String getPackageFilename();
    
   /** Getter for property packageBase.
     * @return Value of property packageBase.
     *
     *
     */
    public String getPackageBase();
    
   /** Getter for property packageVersion.
     * @return Value of property packageVersion.
     *
     *
     */
    public String getPackageVersion();
    
    /** Getter for property packageRelease.
     * @return Value of property packageRelease.
     *
     *
     */
    public String getPackageRelease();
    
   /** Getter for property packageArch.
     * @return Value of property packageArch.
     *
     *
     */
    public String getPackageArch();
    
  /** Getter for property packageBuildtime.
     * @return Value of property packageBuildtime.
     *
     *
     */
    public String getPackageBuildtime();
    
  /** Getter for property packageVendor.
     * @return Value of property packageVendor.
     *
     *
     */
    public String getPackageVendor();
    

    /** Setter for property packageFilename.
     * @param packageFilename New value of property packageFilename.
     *
     *
     */
    public void setPackageFilename(String packageFilename);
    
    /** Setter for property packageBase.
     * @param packageBase New value of property packageBase.
     *
     *
     */
    public void setPackageBase(String packageBase);
    
    /** Setter for property packageVersion.
     * @param packageVersion New value of property packageVersion.
     *
     *
     */
    public void setPackageVersion(String packageVersion);
    
    /** Setter for property packageArch.
     * @param packageArch New value of property packageArch.
     *
     *
     */
    public void setPackageArch(String packageArch);
    
    /** Setter for property packageBuildtime.
     * @param packageBuildtime New value of property packageBuildtime.
     *
     *
     */
    public void setPackageBuildtime(String packageBuildtime);
    
    /** Setter for property packageVendor.
     * @param packageVendor New value of property packageVendor.
     *
     *
     */
    public void setPackageVendor(String packageVendor);

    /**
     *  Getter for property pacakgeRestart
     * @return
     */
    public boolean getPackageRestart();

    /**
     * Setter for property packageRestart
     * @param b
     */
    public void setPackageRestart(boolean b);

    /**
     *  Getter for property packageFiletype
     * @return
     */
    public String getPackageFiletype();

    /**
     * Setter for property packageRestart
     * @param type
     */
    public void setPackageFiletype(String type);


    /**
     * return a list of chosen referrer tags
     */
    public List getSelectedResourceTags();

      /** Getter for property packageRootdir.
     * @return Value of property packageRootdir.
     *
     *
     */
    public String getPackageInstallRoot();

     /** Setter for property packageRootdir.
     * @param dirname Directory name of install root
     *
     *
     */
    public void setPackageInstallRoot(String dirname);

    public String getPackageRepoURL();
    public void setPackageRepoURL(String packageRepoURL);

    /**
     * Getter for property packagereleasetag
     * @return tag
     */
    public String getPackageReleaseTag();
    /**
     * Setter for property packagereleasetag
     * @param tag  new value
     */
    public void setPackageReleaseTag(String tag);

   /**
     * Getter for property installrank
     * @return tag
     */
    public String getPackageInstallRank();    
   /**
     * Setter for property installrank
     * @param rank  new value
     */
    public void setPackageInstallRank(String rank);
}
