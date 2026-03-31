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
 * IResourceEnt.java
 *
 * Created on December 15, 2003, 3:55 PM
 * $Id: IClassDef.java 9667 2010-01-10 17:14:29Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;
import com.networkgps.itnav.colony.Marshallable;

/**
 *
 * @author  greg
 */
public interface IClassDef extends Marshallable, IResourceEnt{
    
    /** Getter for property resourceSuperType.
     * @return Value of property resourceSuperType.
     *
     */
    public String getResourceSuperType();
    
    /** Setter for property resourceSuperType.
     * @param resourceSuperType New value of property resourceSuperType.
     *
     */
    public void setResourceSuperType(String resourceSuperType);
    
    /** Getter for property role.
     * @return Value of property role.
     *
     */
    public String getRole();
    
    /** Setter for property role.
     * @param role New value of property role.
     *
     */
    public void setRole(String role);
    
    /** Getter for property historyLocked.
     * @return Value of property historyLocked.
     *
     */
    public boolean isHistoryLocked();
    
    /** Setter for property historyLocked.
     * @param historyLocked New value of property historyLocked.
     *
     */
    public void setHistoryLocked(boolean historyLocked);


    /**
     * getter for property uniqeInstanceNames flag
     * @return
     */
    public boolean getUniqueInstanceNames();

    /**
     * setter for property uniqueInstanceNames flag
     * @param b
     */
    public void setUniqueInstanceNames(boolean b);

    /**
     * getter for allowedTypes property.
     *
     * @return Returns a comma separated list of class names
     */
    public String getAllowedTypes();

    /**
     * Setter for allowedTypes property.
     * @param types A comma separated list of class names
     */
    public void setAllowedTypes(String types);

}
