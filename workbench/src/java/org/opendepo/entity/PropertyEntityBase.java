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
 * PropertyEntityBeanBase.java
 *
 * Created on September 15, 2003, 5:29 PM
 * $Id: PropertyEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.HashMap;
import java.util.Collection;
import org.opendepo.depo.map.Cls;

/**
 * @author greg
 */
abstract  class PropertyEntityBase extends ResourceEntityBase implements PropertyEntityBean {
    HashMap allowedClassMap;
    Collection allowedClasses;
    String[] allowedClassesUris;
    String[] allowedValues;
    Collection allowedValuesCollection;
    String defaultStringValue;
    String[] defaultValues;
    Collection defaultValuesCollection;
    String defaultValuesDisplay;
    HashMap defaultValuesMap;
    String domainCls;
    String maxCardinality;
    String maximum;
    String minCardinality;
    String minimum;
    String newAllowedValue;
    HashMap possibleAllowedClassesMap;
    HashMap possibleInstanceValuesMap;
    String rangeCls;
    String rangeDataType;
    String[] selectedAllowedClasses;
    /** Creates a new instance of PropertyEntityBeanBase */
    public PropertyEntityBase() {
        super();
        setResourceType("Property");
    }
    /** Creates a new instance of PropertyEntityBeanBase */
    public PropertyEntityBase(String maprefUri) {
        super(maprefUri);
        setResourceType("Property");
    }
    /** Creates a new instance of PropertyEntityBeanBase */
    public PropertyEntityBase(String maprefUri, String project) {
        super(maprefUri, project);
        setResourceType("Property");
    }
    
    public java.util.HashMap getAllowedClassMap() {
        return allowedClassMap;
    }
    
    public java.util.Collection getAllowedClasses() {
        return allowedClasses;
    }
    
    public String[] getAllowedClassesUris() {
        return allowedClassesUris;
    }
    
    public String[] getAllowedValues() {
        return allowedValues;
    }
    
    public java.util.Collection getAllowedValuesCollection() {
        return allowedValuesCollection;
    }
    
    public String getDefaultStringValue() {
        return defaultStringValue;
    }
    
    public String[] getDefaultValues() {
        return defaultValues;
    }
    
    public java.util.Collection getDefaultValuesCollection() {
        return defaultValuesCollection;
    }
    
    public String getDefaultValuesDisplay() {
        return defaultValuesDisplay;
    }
    
    public java.util.HashMap getDefaultValuesMap() {
        return defaultValuesMap;
    }
    
    public String getDomainCls() {
        return domainCls;
    }
    
    public String getMaxCardinality() {
        return maxCardinality;
    }
    
    public String getMaximum() {
        return maximum;
    }
    
    public String getMinCardinality() {
        return minCardinality;
    }
    
    public String getMinimum() {
        return minimum;
    }
    
    public String getNewAllowedValue() {
        return newAllowedValue;
    }
    
    public java.util.HashMap getPossibleAllowedClassesMap() {
        return possibleAllowedClassesMap;
    }
    
    public java.util.HashMap getPossibleInstanceValuesMap() {
        return possibleInstanceValuesMap;
    }
    
    public String getRangeCls() {
        return rangeCls;
    }
    
    public String getRangeDataType() {
        return rangeDataType;
    }
    
    public String[] getSelectedAllowedClasses() {
        return selectedAllowedClasses;
    }
    
    public void setAllowedClassMap(java.util.HashMap allowedClassMap) {
        this.allowedClassMap=allowedClassMap;
    }
    
    public void setAllowedClasses(java.util.Collection allowedClasses) {
        this.allowedClasses=allowedClasses;
    }
    
    public void setAllowedClassesUris(String[] allowedClassesUris) {
        this.allowedClassesUris=allowedClassesUris;
    }
    
    public void setAllowedValues(String[] allowedValues) {
        this.allowedValues=allowedValues;
    }
    
    public void setAllowedValuesCollection(java.util.Collection allowedValuesCollection) {
        this.allowedValuesCollection=allowedValuesCollection;
    }
    
    public void setDefaultStringValue(String defaultStringValue) {
        this.defaultStringValue=defaultStringValue;
    }
    
    public void setDefaultValues(String[] defaultValues) {
        this.defaultValues=defaultValues;
    }
    
    public void setDefaultValuesCollection(java.util.Collection defaultValuesCollection) {
        this.defaultValuesCollection=defaultValuesCollection;
    }
    
    public void setDefaultValuesDisplay(String defaultValuesDisplay) {
        this.defaultValuesDisplay=defaultValuesDisplay;
    }
    
    public void setDefaultValuesMap(java.util.HashMap defaultValuesMap) {
        this.defaultValuesMap=defaultValuesMap;
    }
    
    public void setDomainCls(String domainCls) {
        this.domainCls=domainCls;
    }
    
    public void setMaxCardinality(String maxCardinality) {
        this.maxCardinality=maxCardinality;
    }
    
    public void setMaximum(String maximum) {
        this.maximum=maximum;
    }
    
    public void setMinCardinality(String minCardinality) {
        this.minCardinality=minCardinality;
    }
    
    public void setMinimum(String minimum) {
        this.minimum=minimum;
    }
    
    public void setNewAllowedValue(String newAllowedValue) {
        this.newAllowedValue=newAllowedValue;
    }
    
    public void setPossibleAllowedClassesMap(java.util.HashMap possibleAllowedClassesMap) {
        this.possibleAllowedClassesMap=possibleAllowedClassesMap;
    }
    
    public void setPossibleInstanceValuesMap(java.util.HashMap possibleInstanceValuesMap) {
        this.possibleInstanceValuesMap=possibleInstanceValuesMap;
    }
    
    public void setRangeCls(String rangeCls) {
        this.rangeCls=rangeCls;
    }
    
    public void setRangeDataType(String rangeDataType) {
        this.rangeDataType=rangeDataType;
    }
    
    public void setSelectedAllowedClasses(String[] selectedAllowedClasses) {
        this.selectedAllowedClasses=selectedAllowedClasses;
    }
    
}
