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
 * Access.java
 * 
 * User: greg
 * Created: Jun 29, 2005 4:50:10 PM
 * $Id: Access.java 9981 2010-05-14 16:32:03Z gschueler $
 */
package com.networkgps.itnav.report;


import com.controltier.shared.reports.Constants;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.lucene.document.DateField;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.services.correlation.IndexService;
import org.opendepo.services.correlation.ReportsQueryException;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.query.QueryService;
import org.opendepo.utils.Mapper;

import java.io.IOException;
import java.util.*;
import java.util.Map;


/**
 * Access provides logic for the report data generation.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9981 $
 */
public class Access {
    private String project;
    private ExtMap map;
    public Access(String project) throws DepoException {
        map = MetadataFacility.instance().getProject(project);
        this.project = project;

    }

    public Access(ExtMap map) throws DepoException {
        this.map = map;
        this.project = map.getProject().getName();
    }

    /**
     * Maps a Lucene document to a Map of field/string.
     */
    public static final Mapper resultsMapper = new Mapper() {
        /**
         * Map one object to another.
         *
         * @return the new object.
         */
        public Object map(Object a) {
            Document doc = (Document) a;
            HashMap map = new HashMap();
            for (Enumeration e = doc.fields(); e.hasMoreElements();) {
                Field f = (Field) e.nextElement();
                if (Constants.LUC_DATE_FIELD.equals(f.name())) {
                    map.put(f.name(), DateField.stringToDate(f.stringValue()));
                } else {
                    map.put(f.name(), f.stringValue());
                }
            }
            return map;
        }
    };
    /**
     * Gets the number of patterns in the project.
     * @return
     */
    public int getPatternSummaryCount(){
        return map.listInstalledPatterns().size();
    }
    /**
     * Gets the number of instances in the project of the given order, using the QueryService.
     * @param typeName
     * @return
     * @throws DepoException
     * @throws QueryService.InvalidQueryException
     */
    public int getOrderSummaryCount(String typeName) throws DepoException,
                                                   QueryService.InvalidQueryException {
        ExtMap map = MetadataFacility.instance().getProject(project);

        return map.getInstanceCount(Utility.clsRef(typeName));
    }
    /**
     * Gets the collection of PatternSummaryBean instances for the installed patterns.
     * @param start
     * @param range
     * @return
     * @throws DepoException
     * @throws IOException
     */
    public Collection getPatternActivities(Date start, int range)
        throws DepoException, IOException, ReportsQueryException {
        Collection pats = map.listInstalledPatterns();
        ArrayList patterns = new ArrayList();
        for (Iterator i = pats.iterator(); i.hasNext();) {
            Pattern pattern = (Pattern) i.next();
            PatternSummaryBean bean = new PatternSummaryBean();
            Collection result = IndexService.search(project, start, pattern.getObjects(), resultsMapper);
            bean.setPatternActivity(result);
            bean.setPattern(pattern);
            
            patterns.add(bean);
        }
        return patterns;

    }
    public ExtMap getKnowledgeMap(){
        return map;
    }

    /**
     * summarize item create/delete actions, also object update actions
     *
     * @param start
     * @param activity
     *
     * @return
     */
    public static  int[][] summarizeOther(Date start, Collection activity, int timeRange) {
        Date[] times = new Date[timeRange];
        times[0] = new Date(start.getTime());
        for (int i = 1; i < times.length; i++) {
            Date d = new Date(times[i - 1].getTime());
            d.setTime(d.getTime() + /* one day */ 1000 * 60 * 60 * 24);
            times[i] = d;
        }
//        int total[] = new int[getTimeRange()];
        int create[] = new int[timeRange];
        int delete[] = new int[timeRange];
        int modify[] = new int[timeRange];
        for (Iterator i = activity.iterator(); i.hasNext();) {
            Map m = (Map) i.next();

            if (!"commandExec".equals(m.get(Constants.LUC_ITEM_TYPE_FIELD))) {
                Date when = (Date) m.get(Constants.LUC_DATE_FIELD);
                int found;
                for (found = times.length - 1; found >= 0; found--) {
                    Date d = times[found];
                    Calendar cal = Calendar.getInstance(TimeZone.getDefault());
                    cal.setTime(d);
                    cal.set(Calendar.HOUR_OF_DAY, 0);
                    cal.set(Calendar.MINUTE, 0);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    if (when.compareTo(cal.getTime()) >= 0) {
                        break;
                    }
                }
//                total[found]++;
                if (Constants.ActionType.CREATE.toString().equals(m.get(Constants.LUC_ACTION_TYPE_FIELD))) {
                    create[found]++;
                } else if (Constants.ActionType.DELETE.toString().equals(m.get(Constants.LUC_ACTION_TYPE_FIELD))) {
                    delete[found]--;
                }else if(Constants.ActionType.UPDATE.toString().equals(m.get(Constants.LUC_ACTION_TYPE_FIELD))){
                    modify[found]++;
                }

            }

        }
        return new int[][]{create, delete, modify};
    }

    /**
     * summarize command execution actions
     */
    public static  int[][] summarizeCommandExec(Date start, Collection activity, int timeRange) {
        Date[] times = new Date[timeRange];
        times[0] = new Date(start.getTime());
        for (int i = 1; i < times.length; i++) {
            Date d = new Date(times[i - 1].getTime());
            d.setTime(d.getTime() + /* one day */ 1000 * 60 * 60 * 24);
            times[i] = d;
        }
        int succeed[] = new int[timeRange];
        int failed[] = new int[timeRange];
        for (Iterator i = activity.iterator(); i.hasNext();) {
            Map m = (Map) i.next();

            if ("commandExec".equals(m.get(Constants.LUC_ITEM_TYPE_FIELD))) {
                Date when = (Date) m.get(Constants.LUC_DATE_FIELD);
                int found;
                for (found = times.length - 1; found >= 0; found--) {
                    Date d = times[found];

                    Calendar cal = Calendar.getInstance(TimeZone.getDefault());
                    cal.setTime(d);
                    cal.set(Calendar.HOUR_OF_DAY, 0);
                    cal.set(Calendar.MINUTE, 0);
                    cal.set(Calendar.SECOND, 0);
                    cal.set(Calendar.MILLISECOND, 0);
                    if (when.compareTo(cal.getTime()) >= 0) {
                        break;
                    }
                }

                if (Constants.ActionType.FAIL.toString().equals(m.get(Constants.LUC_ACTION_TYPE_FIELD))) {
                    failed[found]--;
                } else if (Constants.ActionType.SUCCEED.toString().equals(m.get(Constants.LUC_ACTION_TYPE_FIELD))) {
                    succeed[found]++;
                }

            }

        }
        return new int[][]{succeed,failed};
    }

    /**
     * Looks through Log result Maps, and adds a "determinedOrder" entry for the order of the entity
     * or class for the log entry, if found.
     * @param results a Collection of java.util.Map instances, created from the log entries.
     * @throws ResourceException
     */
    public void determineLogResultsOrders( final Collection results) throws ResourceException {
        HashMap instOrders = new HashMap();
        try {

            for (Iterator i = results.iterator(); i.hasNext();) {
                Map result = (Map) i.next();
                if (null != result.get(Constants.LUC_MAPREF_FIELD)) {
                    String maprefuri = (String) result.get(Constants.LUC_MAPREF_FIELD);
                    InstanceRef iref = Utility.instanceRef(maprefuri);
                    if(!instOrders.containsKey(iref.getMaprefUri())) {
                        if (map.instanceExists(iref)) {
                            Cls ord = map.getOrder(iref);
                            instOrders.put(iref.getMaprefUri(), ord.getName());
                        }
                    }
                    if(instOrders.containsKey(iref.getMaprefUri())){
                        result.put("determinedOrder", (String) instOrders.get(iref.getMaprefUri()));
                    }
                } else if (null != result.get(Constants.LUC_ENT_TYPE_FIELD)) {
                    String typename = (String) result.get(Constants.LUC_ENT_TYPE_FIELD);
                    String typeuri = map.getTypeURI(typename);
                    if(!instOrders.containsKey(typeuri)) {
                        if (map.clsExists(typeuri)) {
                            Cls cls = map.getCls(typeuri);
                            instOrders.put(typeuri, cls.getOrderName());
                        }
                    }
                    if (instOrders.containsKey(typeuri)) {
                        result.put("determinedOrder", instOrders.get(typeuri));
                    }

                }

            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Gets the log map for the given input resources uris.
     *
     * @param allfound
     * @param count
     *
     * @return
     *
     * @throws IOException
     */
    public HashMap getSummaryLogsMap(Collection allfound, int count)
        throws IOException, ResourceException, ReportsQueryException {
        return getSummaryLogsMap(allfound, count, 0);
    }


    /**
     * Gets the log map for the given input resources uris.
     *
     * @param allfound
     * @param count
     *
     * @return
     *
     * @throws IOException
     */
    public HashMap getSummaryLogsMap(Collection allfound, int count, int page)
        throws IOException, ResourceException, ReportsQueryException {

        Collection logs = getObjectLogs(allfound, count, page);
        return summarizeLogsByEntity(logs);
    }

    /**
     * Returns a map of maprefUri -&gt; [List of Map], with a key for each entity found in the logs.
     * 
     * @param logs
     * @return
     */
    public HashMap summarizeLogsByEntity(Collection logs) {
        HashMap logsMap = new HashMap();
        for (Iterator i = logs.iterator(); i.hasNext();) {
            Map res = (Map) i.next();
            String mapref = (String) res.get("maprefUri");
            ArrayList list;
            if(null==logsMap.get(mapref)){
                list = new ArrayList();
                logsMap.put(mapref, list);
            }else {
                list = (ArrayList) logsMap.get(mapref);
            }
            list.add(res);
        }
        return logsMap;
    }

    /**
     * Gets the log results for the given input resources uri.
     *
     * @param maprefUri
     * @param count
     *
     * @return
     *
     * @throws IOException
     */
    public Collection getObjectLogs(String maprefUri, int count)
        throws IOException, ResourceException, ReportsQueryException {
        ArrayList list = new ArrayList();
        list.add(maprefUri);
        Collection logs = IndexService.search(project,
                                              list,
                                              null,
                                              null,
                                              0,
                                              count,
                                              com.networkgps.itnav.report.Access.resultsMapper);
        determineLogResultsOrders(logs);
        return logs;
    }

    /**
     * Gets the log results for the given input resources uris.
     *
     * @param uris a Collection of maprefUri strings
     * @param count
     *
     * @return
     *
     * @throws IOException
     */
    public Collection getObjectLogs(Collection uris, int count)
        throws IOException, ResourceException, ReportsQueryException {
        return getObjectLogs(uris, count, 0);
    }

    /**
     * Gets the log results for the given input resources uris.
     *
     * @param uris a Collection of maprefUri strings
     * @param count
     *
     * @return
     *
     * @throws IOException
     */
    public Collection getObjectLogs(Collection uris, int count, int page)
        throws IOException, ResourceException, ReportsQueryException {
        Collection logs = IndexService.search(project,
                                              uris,
                                              null,
                                              null,
                                              page,
                                              count,
                                              com.networkgps.itnav.report.Access.resultsMapper);
        determineLogResultsOrders(logs);
        return logs;
    }
    /**
     * Gets the log results for the given input resources uri.
     *
     * @param maprefUri
     * @param count
     *
     * @return
     *
     * @throws IOException
     */
    public Collection getObjectCommandLogs(String maprefUri, int count)
        throws IOException, ResourceException, ReportsQueryException {
        ArrayList list = new ArrayList();
        list.add(maprefUri);
        Collection logs = IndexService.searchCommandExec(project,
                                              list,
                                              null,
                                              null,
                                              0,
                                              count,
                                              Access.resultsMapper);
        determineLogResultsOrders(logs);
        return logs;
    }
}
