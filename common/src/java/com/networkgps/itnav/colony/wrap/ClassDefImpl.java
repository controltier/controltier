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
 * ClassDefImpl.java
 *
 * Created on January 9, 2004, 12:08 PM
 * $Id: ClassDefImpl.java 9667 2010-01-10 17:14:29Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;

/**
 * @author greg
 */
public class ClassDefImpl extends ResourceEntImpl  implements IClassDef {
    
    /** Holds value of property resourceSuperType. */
    private String resourceSuperType;
    
    /** Holds value of property role. */
    private String role;
    
    /** Holds value of property historyLocked. */
    private boolean historyLocked;
    
    /** Creates a new instance of ClassDefImpl */
    public ClassDefImpl() {
    }
    
    /** Getter for property resourceSuperType.
     * @return Value of property resourceSuperType.
     *
     */
    public String getResourceSuperType() {
        return this.resourceSuperType;
    }
    
    /** Setter for property resourceSuperType.
     * @param resourceSuperType New value of property resourceSuperType.
     *
     */
    public void setResourceSuperType(String resourceSuperType) {
        this.resourceSuperType = resourceSuperType;
    }
    
    /** Getter for property role.
     * @return Value of property role.
     *
     */
    public String getRole() {
        return this.role;
    }
    
    /** Setter for property role.
     * @param role New value of property role.
     *
     */
    public void setRole(String role) {
        this.role = role;
    }
    
    /** Getter for property historyLocked.
     * @return Value of property historyLocked.
     *
     */
    public boolean isHistoryLocked() {
        return this.historyLocked;
    }
    
    /** Setter for property historyLocked.
     * @param historyLocked New value of property historyLocked.
     *
     */
    public void setHistoryLocked(boolean historyLocked) {
        this.historyLocked = historyLocked;
    }

    private boolean uniqueInstanceNames;
    public boolean getUniqueInstanceNames() {
        return uniqueInstanceNames;
    }
    public void setUniqueInstanceNames(final boolean b) {
        uniqueInstanceNames = b;
    }

    private String allowedTypes;
    public String getAllowedTypes() {
        return allowedTypes;
    }
    public void setAllowedTypes(final String types) {
        allowedTypes = types;
    }

}
