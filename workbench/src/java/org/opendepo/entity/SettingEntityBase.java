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
 * SettingEntityBeanBase.java
 *
 * Created on September 15, 2003, 5:47 PM
 * $Id: SettingEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;

/**
 * Mutable bean implementation of SettingEntity
 * @author greg
 */
abstract class SettingEntityBase extends ResourceEntityBase implements SettingEntity {
    
    String orderName;
    String settingType;
    Collection settingTypeDefaultsCollection;
    String settingValue;
    Collection settingValueDefaultsCollection;
    
    /** Creates a new instance of SettingEntityBeanBase */
    public SettingEntityBase() {
        super();
        setResourceOrder("Setting");
    }
    /** Creates a new instance of SettingEntityBeanBase */
    public SettingEntityBase(String maprefUri) {
        super(maprefUri);
        setResourceOrder("Setting");
    }
    /** Creates a new instance of SettingEntityBeanBase */
    public SettingEntityBase(String maprefUri, String project) {
        super(maprefUri, project);
        setResourceOrder("Setting");
    }
    
    public String getOrderName() {
        return orderName;
    }
    
    public String getSettingType() {
        return settingType;
    }
    
    public java.util.Collection getSettingTypeDefaultsCollection() {
        return settingTypeDefaultsCollection;
    }
    
    public String getSettingValue() {
        return settingValue;
    }
    
    public java.util.Collection getSettingValueDefaultsCollection() {
        return settingValueDefaultsCollection;
    }
    
    public void setOrderName(String orderName) {
        this.orderName=orderName;
    }
    
    public void setSettingType(String settingType) {
        this.settingType=settingType;
    }
    
    public void setSettingTypeDefaultsCollection(java.util.Collection settingTypeDefaultsCollection) {
        this.settingTypeDefaultsCollection=settingTypeDefaultsCollection;
    }
    
    public void setSettingValue(String settingValue) {
        this.settingValue=settingValue;
    }
    
    public void setSettingValueDefaultsCollection(java.util.Collection settingValueDefaultsCollection) {
        this.settingValueDefaultsCollection=settingValueDefaultsCollection;
    }
    
}
