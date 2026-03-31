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
 * SettingEnt.java
 *
 * Created on December 15, 2003, 3:34 PM
 * $Id: SettingEntImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;

/**
 * @author greg
 */
public class SettingEntImpl extends ResourceEntImpl implements ISettingEnt {
    
    /** Holds value of property settingValue. */
    private String settingValue;
    
    /** Holds value of property settingType. */
    private String settingType;

    /** True if the value is encrypted. */
    private boolean settingValueEncrypted;

    /** Creates a new instance of SettingEnt */
    public SettingEntImpl() {
    }
    
    /** Getter for property settingValue.
     * @return Value of property settingValue.
     *
     */
    public String getSettingValue() {
        return this.settingValue;
    }
    
    /** Setter for property settingValue.
     * @param settingValue New value of property settingValue.
     *
     */
    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }
    
    /** Getter for property settingType.
     * @return Value of property settingType.
     *
     */
    public String getSettingType() {
        return this.settingType;
    }
    
    /** Setter for property settingType.
     * @param settingType New value of property settingType.
     *
     */
    public void setSettingType(String settingType) {
        this.settingType = settingType;
    }

    public boolean isSettingValueEncrypted() {
        return settingValueEncrypted;
    }

    public void setSettingValueEncrypted(boolean settingValueEncrypted) {
        this.settingValueEncrypted = settingValueEncrypted;
    }
}
