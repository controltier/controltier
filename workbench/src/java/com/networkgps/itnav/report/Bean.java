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
 * Bean.java
 * 
 * User: greg
 * Created: Jun 29, 2005 1:01:06 PM
 * $Id: Bean.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.report;


import com.networkgps.itnav.context.ContextProcessBeanBase;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.beanutils.BeanUtils;
import org.opendepo.services.correlation.QueryParameters;
import org.opendepo.utils.Mapper;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.InvocationTargetException;


/**
 * Bean is the bean for the report form
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class Bean extends ContextProcessBeanBase implements QueryParameters {
    /** how many days the report covers */
    private int timeRange;
    private int page;
    private int count;
    private int totalPages;
    private String project;
    /** collection of report data for the time period */
    private Collection projectActivity;
    /** collection of all report data */
    private Collection projectActivityAll;
    private Date rangeDateStart;
    private Date rangeDateEnd;
    /** map containing summary stats for various things */
    private Map summaryMap;
    /** CEWOLF chart object for commands */
    private Object commandStatusChartData;
    /** CEWOLF chart objecct for activity */
    private Object activityChartData;
    /** collection of PatternSummaryBeans about the patterns in the project */
    private Collection patternSummaryBeans;


    // The query parameters
    private String action;
    private String actionType;
    private String author;
    private String commandName;
    private String controller;
    private String date;
    private String resourceName;
    private String resourceType;
    private String itemType;
    private String maprefUri;
    private String message;
    private String nodename;
    private String patternName;
    private String reportId;
    private String dateStart;
    private String dateEnd;
    private String text;
    private String sortBy;
    private String sortOrder;
    
    public Map getParamsMap(){
        HashMap map = new HashMap();
        if (getTimeRange() > 0) {
            map.put("timeRange", "" + getTimeRange());
        }
        ArrayList keylist= new ArrayList();
        keylist.add("count");
        keylist.add("page");
        keylist.addAll(Arrays.asList(QueryParameters.keys));


        final Bean thisbean = this;
        
        map.putAll(
            new Mapper() {
                public Object map(Object a) {
                    try {
                        return BeanUtils.getSimpleProperty(thisbean, (String) a);
                    } catch (IllegalAccessException e) {
                        e.printStackTrace();
                    } catch (InvocationTargetException e) {
                        e.printStackTrace();
                    } catch (NoSuchMethodException e) {
                        e.printStackTrace();
                    }
                    return null;
                }
            }.makeMap(keylist));



        return map;
    }
    public void validProject() throws ResourceException {
        if(null==getProject()){
            throw new ResourceException("Project is null");
        }
    }
    public int getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(int timeRange) {
        this.timeRange = timeRange;
    }

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }
    public void setFrameworkProject(String project){
        setProject(project);
    }
    public String getFrameworkProject(){
        return getProject();
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public Collection getProjectActivity() {
        return projectActivity;
    }

    public void setProjectActivity(Collection projectActivity) {
        this.projectActivity = projectActivity;
    }

    public Date getRangeDateStart() {
        return rangeDateStart;
    }

    public void setRangeDateStart(Date rangeDateStart) {
        this.rangeDateStart = rangeDateStart;
    }

    public Date getRangeDateEnd() {
        return rangeDateEnd;
    }

    public void setRangeDateEnd(Date rangeDateEnd) {
        this.rangeDateEnd = rangeDateEnd;
    }

    public Map getSummaryMap() {
        return summaryMap;
    }

    public void setSummaryMap(Map summaryMap) {
        this.summaryMap = summaryMap;
    }

    public Object getCommandStatusChartData() {
        return commandStatusChartData;
    }

    public void setCommandStatusChartData(Object commandStatusChartData) {
        this.commandStatusChartData = commandStatusChartData;
    }

    public Object getActivityChartData() {
        return activityChartData;
    }

    public void setActivityChartData(Object activityChartData) {
        this.activityChartData = activityChartData;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public Collection getProjectActivityAll() {
        return projectActivityAll;
    }

    public void setProjectActivityAll(Collection projectActivityAll) {
        this.projectActivityAll = projectActivityAll;
    }

    public Collection getPatternSummaryBeans() {
        return patternSummaryBeans;
    }

    public void setPatternSummaryBeans(Collection patternSummaryBeans) {
        this.patternSummaryBeans = patternSummaryBeans;
    }

    public void processContext() {
        super.processContext();
        if(getContext().isProjectContext()){
            if(null==getProject()){
                setProject(getContext().getProject());
            }
        }
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    public String getController() {
        return controller;
    }

    public void setController(String controller) {
        this.controller = controller;
    }

    public String getDate() {
        return date;
    }

    public String getDateEnd() {
        return dateEnd;
    }
    public void setDateEnd(String dateEnd){
        this.dateEnd = dateEnd;
    }

    public String getDateStart() {
        return dateStart;
    }

    public void setDateStart(String dateStart) {
        this.dateStart = dateStart;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getNodename() {
        return nodename;
    }

    public void setNodename(String nodename) {
        this.nodename = nodename;
    }

    public String getPatternName() {
        return patternName;
    }

    public void setPatternName(String patternName) {
        this.patternName = patternName;
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }
}
