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
 * ChartColorChanger.java
 * 
 * User: greg
 * Created: Jul 1, 2005 10:06:54 AM
 * $Id: ChartColorChanger.java 8007 2008-03-29 01:06:19Z gschueler $
 */
package com.networkgps.itnav.report;


import de.laures.cewolf.ChartPostProcessor;
import de.laures.cewolf.taglib.util.ColorHelper;
import org.apache.log4j.Logger;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;

import java.awt.*;
import java.text.NumberFormat;
import java.util.Map;


/**
 * ChartColorChanger is a cewolf chart post processor that does two things to the chart
 * based on the input parameters:
 * if the parameter "rangeAxisNumberFormat" is present, then the value is treated as a java.text.NumberFormat
 * and applied to the range axis of the ccategory plot, and the ticket unit is set to 1.0.
 *
 * second, if parameters "0","1","2",.. and so on exist, then the values are treated as either
 * Color instances, or Strings which are converted to color instances, and those colors are
 * set as the series color for the series with the corresponding number.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8007 $
 */
public class ChartColorChanger implements ChartPostProcessor{
    private static Logger log = Logger.getLogger(ChartColorChanger.class);
    public void processChart(Object o, Map map) {
//        log.debug("processChart: " + o.getClass().toString());
        JFreeChart chart = (JFreeChart) o;

        if(map.containsKey("rangeAxisNumberFormat")){
            ((NumberAxis) chart.getCategoryPlot().getRangeAxis()).setNumberFormatOverride(
                (NumberFormat) map.get("rangeAxisNumberFormat"));
        }
        if(map.containsKey("hideRangeAxis")){
            chart.getCategoryPlot().getRangeAxis().setVisible(false);
        }


        int i=0;
        while(map.containsKey(Integer.toString(i))){
            Object v = map.get(Integer.toString(i));
            Color c;
            if(v instanceof Color){
                c = (Color) v;
            }else if(v instanceof String){
                c = ColorHelper.getColor((String) v);
            }else{
                continue;
            }
            chart.getCategoryPlot().getRenderer().setSeriesPaint(i,c);
            i++;
        }
    }
}
