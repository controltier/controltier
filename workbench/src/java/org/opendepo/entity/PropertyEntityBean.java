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
 * PropertyEntityBean.java
 *
 * Created on September 15, 2003, 5:21 PM
 * $Id: PropertyEntityBean.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.entity;

import java.util.HashMap;
import java.util.Collection;
import org.opendepo.depo.map.Cls;

/**
 * Mutable interface for PropertyEntity
 * @author  greg
 */
public interface PropertyEntityBean extends PropertyEntity, ResourceEntityBean{
    
    /** Setter for property allowedClassMap.
     * @param allowedClassMap New value of property allowedClassMap.
     *
     */
    public void setAllowedClassMap(HashMap allowedClassMap);
    
    /** Setter for property allowedClasses.
     * @param allowedClasses New value of property allowedClasses.
     *
     */
    public void setAllowedClasses(Collection allowedClasses);
    
    /** Setter for property allowedClassesUris.
     * @param allowedClassesUris New value of property allowedClassesUris.
     *
     */
    public void setAllowedClassesUris(String[] allowedClassesUris);
    
    /** Setter for property allowedValues.
     * @param allowedValues New value of property allowedValues.
     *
     */
    public void setAllowedValues(String[] allowedValues);
    
    /** Setter for property allowedValuesCollection.
     * @param allowedValuesCollection New value of property allowedValuesCollection.
     *
     */
    public void setAllowedValuesCollection(Collection allowedValuesCollection);
    
    /** Setter for property defaultStringValue.
     * @param defaultStringValue New value of property defaultStringValue.
     *
     */
    public void setDefaultStringValue(String defaultStringValue);
    
    /** Setter for property defaultValues.
     * @param defaultValues New value of property defaultValues.
     *
     */
    public void setDefaultValues(String[] defaultValues);
    
    /** Setter for property defaultValuesCollection.
     * @param defaultValuesCollection New value of property defaultValuesCollection.
     *
     */
    public void setDefaultValuesCollection(Collection defaultValuesCollection);
    
    /** Setter for property defaultValuesDisplay.
     * @param defaultValuesDisplay New value of property defaultValuesDisplay.
     *
     */
    public void setDefaultValuesDisplay(String defaultValuesDisplay);
    
    /** Setter for property defaultValuesMap.
     * @param defaultValuesMap New value of property defaultValuesMap.
     *
     */
    public void setDefaultValuesMap(HashMap defaultValuesMap);
    
    /** Setter for property domainCls.
     * @param domainCls New value of property domainCls.
     *
     */
    public void setDomainCls(String domainCls);
    
    /** Setter for property maxCardinality.
     * @param maxCardinality New value of property maxCardinality.
     *
     */
    public void setMaxCardinality(String maxCardinality);
    
    /** Setter for property maximum.
     * @param maximum New value of property maximum.
     *
     */
    public void setMaximum(String maximum);
    
    /** Setter for property minCardinality.
     * @param minCardinality New value of property minCardinality.
     *
     */
    public void setMinCardinality(String minCardinality);
    
    /** Setter for property minimum.
     * @param minimum New value of property minimum.
     *
     */
    public void setMinimum(String minimum);
    
    /** Setter for property newAllowedValue.
     * @param newAllowedValue New value of property newAllowedValue.
     *
     */
    public void setNewAllowedValue(String newAllowedValue);
    
    /** Setter for property possibleAllowedClassesMap.
     * @param possibleAllowedClassesMap New value of property possibleAllowedClassesMap.
     *
     */
    public void setPossibleAllowedClassesMap(HashMap possibleAllowedClassesMap);
    
    /** Setter for property possibleInstanceValuesMap.
     * @param possibleInstanceValuesMap New value of property possibleInstanceValuesMap.
     *
     */
    public void setPossibleInstanceValuesMap(HashMap possibleInstanceValuesMap);
    
    /** Setter for property rangeCls.
     * @param rangeCls New value of property rangeCls.
     *
     */
    public void setRangeCls(String rangeCls);
    
    /** Setter for property rangeDataType.
     * @param rangeDataType New value of property rangeDataType.
     *
     */
    public void setRangeDataType(String rangeDataType);
    
    /** Setter for property selectedAllowedClasses.
     * @param selectedAllowedClasses New value of property selectedAllowedClasses.
     *
     */
    public void setSelectedAllowedClasses(String[] selectedAllowedClasses);
    
}
