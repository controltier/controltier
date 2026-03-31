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
 * StatisticEnt.java
 *
 * Created on December 15, 2003, 3:34 PM
 * $Id: StatisticEntImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;

/**
 * @author greg
 */
public class StatisticEntImpl extends ResourceEntImpl implements IStatisticEnt {
    
    /** Holds value of property metricName. */
    private String metricName;
    
    /** Holds value of property metricType. */
    private String metricType;
    
    /** Creates a new instance of StatisticEnt */
    public StatisticEntImpl() {
    }
    
    /** Getter for property metricName.
     * @return Value of property metricName.
     *
     */
    public String getMetricName() {
        return this.metricName;
    }
    
    /** Setter for property metricName.
     * @param metricName New value of property metricName.
     *
     */
    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }
    
    /** Getter for property metricType.
     * @return Value of property metricType.
     *
     */
    public String getMetricType() {
        return this.metricType;
    }
    
    /** Setter for property metricType.
     * @param metricType New value of property metricType.
     *
     */
    public void setMetricType(String metricType) {
        this.metricType = metricType;
    }
    
}
