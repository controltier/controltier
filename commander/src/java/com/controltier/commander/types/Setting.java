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

package com.controltier.commander.types;

import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.SettingEntImpl;

public class Setting extends Resource {


    private String settingValue = "";

    public void setSettingValue(String value) {
        this.settingValue = value;
    }

    public String getSettingValue() {
        return this.settingValue;
    }

    private String settingType = "";

    public void setSettingType(String type) {
        this.settingType = type;
    }

    public String getSettingType() {
        return this.settingType;
    }

    public boolean validate() {
        super.validate();
        if (null == settingValue) return false;
        if (null == settingType) return false;
        return true;
    }

    public String usage() {
        return "<setting name=\"aName\"\n" +
                "   type=\"aType\"\n" +
                "   description=\"a description\"\n" +
                "   maprefUri=\"aMaprefUri\"\n" +
                "   settingValue=\"aSettingValue\"\n" +
                "   settingType=\"aSettingType\"/>";
    }

    public ResourceEntImpl populateEnt() {
        SettingEntImpl sei = new SettingEntImpl();
        sei.setMaprefUri(this.getMaprefUri());
        sei.setName(this.getName());
        sei.setType(this.getType());
        sei.setDescription(this.getDescription());
        sei.setSettingValue(this.getSettingValue());
        sei.setSettingType(this.getSettingType());
        sei.setFrameworkProject(this.getFrameworkProject());
        sei.setComment(this.getComment());
        sei.setAuthor(this.getAuthor());
        return (ResourceEntImpl) sei;
    }

    public String toString() {
        return "Setting{" +
                "settingValue='" + settingValue + "'" +
                ", settingType='" + settingType + "'" +
                "}";
    }
}

