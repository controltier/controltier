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
 * INodeEnt.java
 *
 * Created on December 15, 2003, 3:58 PM
 * $Id: INodeEnt.java 9339 2009-07-20 20:54:16Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.List;


/**
 *
 * @author  alexh
 */
public interface INodeEnt extends IAssemblyEnt {
    
   /** Getter for property osFamily.
     * @return Value of property osFamily.
     *
     *
     */
    public String getOsFamily();
    
   /** Getter for property osName.
     * @return Value of property osName.
     *
     *
     */
    public String getOsName();
    
   /** Getter for property osArch.
     * @return Value of property osArch.
     *
     *
     */
    public String getOsArch();
    
    /** Getter for property osVersion.
     * @return Value of property osVersion.
     *
     *
     */
    public String getOsVersion();
    
   /** Getter for property hostname.
     * @return Value of property hostname.
     *
     *
     */
    public String getHostname();
    

    /** Setter for property osFamily.
     * @param osFamily New value of property osFamily.
     *
     *
     */
    public void setOsFamily(String osFamily);
    
    /** Setter for property osName.
     * @param osVersion New value of property osName.
     *
     *
     */
    public void setOsName(String osName);
    
    /** Setter for property osArch.
     * @param osVersion New value of property osArch.
     *
     *
     */
    public void setOsArch(String osArch);
    
    /** Setter for property hostname.
     * @param osVersion New value of property hostname.
     *
     *
     */
    public void setHostname(String hostname);
    

    /**
     * return a list of chosen referrer tags
     */
    public List getSelectedResourceTags();

    /** Getter for property ctlBase.
     * @return Value of property ctlBase.
     *
     */
    String getCtlBase();

    /** Setter for property ctlBase.
     * @param ctlBase New value of property ctlBase.
     *
     */
    void setCtlBase(String ctlBase);

    /** Getter for property ctlHome.
     * @return Value of property ctlHome.
     *
     */
    String getCtlHome();

    /** Setter for property ctlHome.
     * @param ctlHome New value of property ctlHome.
     *
     */
    void setCtlHome(String ctlHome);

    /** Getter for property ctlUsername.
     * @return Value of property ctlUsername.
     *
     */
    String getCtlUsername();

    /** Setter for property ctlUsername.
     * @param ctlUsername New value of property ctlUsername.
     *
     */
    void setCtlUsername(String ctlUsername);

    /** Getter for property ctlPassword.
     * @return Value of property ctlPassword.
     *
     */
    String getCtlPassword();

    /** Setter for property ctlPassword.
     * @param ctlPassword New value of property ctlPassword.
     *
     */
    void setCtlPassword(String ctlPassword);

    /** Setter for property osVersion.
     * @param osVersion New value of property osVersion.
     *
     */
    void setOsVersion(String osVersion);
}
