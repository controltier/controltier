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
 * StatisticEntityBeanBase.java
 *
 * Created on September 16, 2003, 3:59 PM
 * $Id: StatisticEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;

/**
 * Mutable bean implementation of StatisticEntity
 * @author greg
 */
abstract class StatisticEntityBase extends ResourceEntityBase implements StatisticEntity {
    public static String RESOURCE_ORDER="Statistic";
    
    /** Creates a new instance of StatisticEntityBeanBase */
    public StatisticEntityBase() {
        super();
        setResourceOrder(RESOURCE_ORDER);
    }
    
    /** Creates a new instance of StatisticEntityBeanBase */
    public StatisticEntityBase(String maprefUri) {
        super(maprefUri);
        setResourceOrder(RESOURCE_ORDER);
    }
    
    /** Creates a new instance of StatisticEntityBeanBase */
    public StatisticEntityBase(String maprefUri, String project) {
        super(maprefUri, project);
        setResourceOrder(RESOURCE_ORDER);
    }

    String metricName;
    public String getMetricName() { return metricName; }
    public void setMetricName(String metricName) { this.metricName=metricName; }
    
    Collection metricNameDefaultsCollection;
    public java.util.Collection getMetricNameDefaultsCollection() { return metricNameDefaultsCollection; }
    public void setMetricNameDefaultsCollection(java.util.Collection metricNameDefaultsCollection) {
        this.metricNameDefaultsCollection=metricNameDefaultsCollection;
    }
    
    String metricType;
    public String getMetricType() {return metricType; }
    public void setMetricType(String metricType) { this.metricType=metricType; }
    
    Collection metricTypeDefaultsCollection;
    public java.util.Collection getMetricTypeDefaultsCollection() { return metricTypeDefaultsCollection; }
    public void setMetricTypeDefaultsCollection(java.util.Collection metricTypeDefaultsCollection) {
        this.metricTypeDefaultsCollection=metricTypeDefaultsCollection;
    }
    
}
