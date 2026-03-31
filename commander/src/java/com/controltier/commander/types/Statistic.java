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

import com.networkgps.itnav.colony.wrap.StatisticEntImpl;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;

public class Statistic extends Resource {


   private String metricName = "";
   public void setMetricName(String name) {this.metricName = name;}
   public String getMetricName() {return this.metricName;}

   private String metricType = "";
   public void setMetricType(String type) {this.metricType = type;}
   public String getMetricType() {return this.metricType;}

   public boolean validate() {
       super.validate();
       if (null == metricName) return false;
       if (null == metricType) return false;
       return true;
   }

   public String usage() {
      return "<setting name=\"aName\"\n" +
   "   type=\"aType\"\n" + 
   "   description=\"a description\"\n" +
   "   maprefUri=\"aMaprefUri\"\n" + 
   "   metricName=\"aMetricName\"\n" +
   "   metricType=\"aMetricType\"/>";
   }

    public ResourceEntImpl populateEnt() {
	StatisticEntImpl sei = new StatisticEntImpl();
        sei.setMaprefUri(this.getMaprefUri());
        sei.setName(this.getName());
	sei.setType(this.getType());
	sei.setDescription(this.getDescription());
	sei.setMetricName(this.getMetricName());
	sei.setMetricType(this.getMetricType());
        sei.setFrameworkProject(this.getFrameworkProject());
	sei.setComment(this.getComment());
	sei.setAuthor(this.getAuthor());
	return sei;
    }
}

