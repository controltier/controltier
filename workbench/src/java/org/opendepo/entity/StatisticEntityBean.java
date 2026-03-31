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
 * StatisticEntity.java
 *
 * Created on September 16, 2003, 3:56 PM
 * $Id: StatisticEntityBean.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.entity;

import java.util.Collection;

/**
 * StatisticEntity interface
 * @author  greg
 */
public interface StatisticEntityBean extends StatisticEntity, ResourceEntityBean {
    
    /** Setter for property metricName.
     * @param metricName New value of property metricName.
     *
     */
    public void setMetricName(String metricName);
    
    /** Setter for property metricNameDefaultsCollection.
     * @param metricNameDefaultsCollection New value of property metricNameDefaultsCollection.
     *
     */
    public void setMetricNameDefaultsCollection(Collection metricNameDefaultsCollection);
    
    /** Setter for property metricType.
     * @param metricType New value of property metricType.
     *
     */
    public void setMetricType(String metricType);
    
    /** Setter for property metricTypeDefaultsCollection.
     * @param metricTypeDefaultsCollection New value of property metricTypeDefaultsCollection.
     *
     */
    public void setMetricTypeDefaultsCollection(Collection metricTypeDefaultsCollection);
    
}
