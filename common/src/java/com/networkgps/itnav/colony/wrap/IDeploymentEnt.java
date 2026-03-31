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
 * IDeploymentEnt.java
 *
 * Created on December 15, 2003, 3:57 PM
 * $Id: IDeploymentEnt.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.List;


/**
 *
 * @author  greg
 */
public interface IDeploymentEnt extends IAssemblyEnt {
    
    /** Getter for property basedir.
     * @return Value of property basedir.
     *
     *
     */
    public String getBasedir();
    
    
    /** Setter for property basedir.
     * @param basedir New value of property basedir.
     *
     *
     */
    public void setBasedir(String basedir);

    /** Getter for property installdir.
      * @return Value of property installdir.
      *
      *
      */
     public String getInstallRoot();


     /** Setter for property installdir.
      * @param installdir New value of property installdir.
      *
      *
      */
     public void setInstallRoot(String installdir);

    /**
     * Getter for property runlevel
     * @return
     */
    public String getStartupRank();

    /**
     * Setter for property runlevel
     * @param level
     */
    public void setStartupRank(String level);

    /** Getter for property controllerModuleUri.
     * @return Value of the controller module property.
     *
     *
     */
    public String getControllerModuleUri();

    /** Setter for property controllerModuleUri.
     * @param controllerModuleUri New vlaue of controller module.
     *
     *
     */
    public void setControllerModuleUri(String controllerModuleUri);

    /**
     * Getter for property managesDeployments;
     * @return
     */
    public boolean getManagesDeployments();

    /**
     * Setter for property managesDeployments
     * @param b
     */
    public void setManagesDeployments(boolean b);

    /**
     * return a list of chosen referrer tags
     */
    public List getSelectedResourceTags();
}
