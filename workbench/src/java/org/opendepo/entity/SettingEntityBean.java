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
 * SettingEntityBean.java
 *
 * Created on September 15, 2003, 2:33 PM
 * $Id: SettingEntityBean.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.entity;

import java.util.Collection;

/**
 * Mutable interface to SettingEntity
 * @author greg
 */
public interface SettingEntityBean extends SettingEntity, ResourceEntityBean {
    /** Setter for property orderName.
     * @param orderName New value of property orderName.
     *
     */
    public void setOrderName(String orderName);    
    
    /** Setter for property settingType.
     * @param settingType New value of property settingType.
     *
     */
    public void setSettingType(String settingType);    
    
    /** Setter for property settingTypeDefaultsCollection.
     * @param settingTypeDefaultsCollection New value of property settingTypeDefaultsCollection.
     *
     */
    public void setSettingTypeDefaultsCollection(Collection settingTypeDefaultsCollection);
    
    /** Setter for property settingValue.
     * @param settingValue New value of property settingValue.
     *
     */
    public void setSettingValue(String settingValue);
    
    /** Setter for property settingValueDefaultsCollection.
     * @param settingValueDefaultsCollection New value of property settingValueDefaultsCollection.
     *
     */
    public void setSettingValueDefaultsCollection(Collection settingValueDefaultsCollection);
    
}

