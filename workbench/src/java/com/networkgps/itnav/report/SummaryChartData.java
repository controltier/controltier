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
 * CommandStatusData.java
 * 
 * User: greg
 * Created: Jun 29, 2005 6:35:46 PM
 * $Id: SummaryChartData.java 7013 2007-03-27 23:24:29Z gschueler $
 */
package com.networkgps.itnav.report;


import de.laures.cewolf.DatasetProduceException;
import de.laures.cewolf.DatasetProducer;
import de.laures.cewolf.tooltips.CategoryToolTipGenerator;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.category.DefaultCategoryDataset;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;


/**
 * CommandStatusData is a Cewolf DatasetProducer.  Given a set of input values, this
 * class produces chart data.
 *
 * input: Date start, int[][] data.
 * the data array contains multiple single arrays of data.  each of these single arrays
 * is the data for one category on the chart.  The single arrays should have one entry
 * for each day from the start day to the current day.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7013 $
 */
public class SummaryChartData implements DatasetProducer,CategoryToolTipGenerator{
    private Date start;
    private int[][] values;

    /**
     * Create the SummaryChartData
     * @param start date to start the summary
     * @param values array of category data arrays which have one data point per day since the start date
     */
    public SummaryChartData(Date start, int[][] values){
        this();
        this.start=start;
        this.values=values;
    }
    /**
     * empty constructor so that a SummaryChartData object can be configured completely from
     * within the JSP page.
     */
    public SummaryChartData(){
        super();
    }
    /**
     * Produces the dataset for teh input data.  if input data is missing, then the map is 
     * used to find the parameters 'startDate' (Date object) and 'values' (int[][]).
     * @param map
     * @return
     * @throws DatasetProduceException
     */
    public Object produceDataset(Map map) throws DatasetProduceException {
        if(start==null){
            if(map.containsKey("startDate")){
                start = (Date) map.get("startDate");
            }else{
                throw new DatasetProduceException("No startDate parameter set");
            }
        }
        if(null==values){
            if(map.containsKey("values")){
                values = (int[][]) map.get("values");
            }else{
                throw new DatasetProduceException("no values parameter set");
            }
        }
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        String[] labels = new String[values[0].length];
        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        cal.setTime(start);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        for(int i=0;i<labels.length;i++){
            labels[i] = (cal.get(Calendar.MONTH) + 1) + "/" + cal.get(Calendar.DAY_OF_MONTH);
            cal.add(Calendar.DAY_OF_MONTH, 1);
            for (int j = 0; j < values.length; j++) {
                Comparable labeltext = (Comparable) map.get("set" + j + "label");
                data.addValue(values[j][i], null!=labeltext?labeltext:"?", labels[i]);
            }
        }
        return data;
    }

    public boolean hasExpired(Map map, Date date) {
        return true;
    }

    public String getProducerId() {
        return SummaryChartData.class.toString();
    }

    public String generateToolTip(CategoryDataset dataset, int i, int i1) {
        return dataset.getColumnKey(i1) + ": " + dataset.getRowKey(i) + " : " + dataset.getValue(i, i1);
    }
}
