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
 * Created: Oct 7, 2005 6:05:34 PM
 * $Id: Bean.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.ops;


import com.networkgps.itnav.context.ContextProcessBeanBase;
import org.apache.commons.scaffold.lang.ResourceException;

import java.util.Collection;
import java.util.Map;


/**
 * Basic container bean for the operations interface.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class Bean extends ContextProcessBeanBase {
    /**
     * project name
     */
    private String project;
    /**
     * URI of focused entity
     */
    private String maprefUri;
    /**
     * history change log comment
     */
    private String comment;
    /**
     * map of URIs to c.n.i.instances.Beans
     */
    private Map entityMap;
    /**
     * URIs of nodes in summary list
     */
    private Collection summaryNodes;
    /**
     * map from URI to map for the summary nodes.  The map contains "packages" and "services" entries, pointing to
     * collections of URIs.
     */
    private Map nodeSummaryMap;
    /**
     * URIs of packages in summary list
     */
    private Collection summaryPackages;

    /**
     * map from URI to map for the summary packages.  The map contains "nodes" and "services" entries, pointing to
     * collections of URIs.
     */
    private Map packageSummaryMap;
    /**
     * URIs of services in the summary list
     */
    private Collection summaryServices;

    /**
     * map from URI to map for the summary services.  The map contains "packages" and "nodes" entries, pointing to
     * collections of URIs.
     */
    private Map serviceSummaryMap;
    /**
     * map from URI of summary entity to Collection of report log entry Maps
     */
    private Map summaryLogsMap;
    /**
     * Collection of report log entry Maps for all summary entities, in date order
     */
    private Collection summaryLogs;
    /**
     * map from URI to map for the summary mediators.  The map contains "services" and "nodes" entries, pointing to
     * collections of URIs.
     */
    private Map mediatorSummaryMap;

    /**
     * Bean instances of summary entities when type-distinction doesn't matter.
     */
    private Collection summaryEntities;
    /**
     * map from URI to map for the summary data.  The map contains keys inidicating the type, e.g. "nodes", of the
     *  entries, pointing to collections of URIs.
     */
    private Map entitySummaryMap;
    /**
     * the URIs selected for batch processing
     */
    private String[] selectedMaprefUris;

    /**
     * the target URIs selected to be added as resources or referrers
     */
    private String[] chosenMaprefUris;

    /**
     * URIs of mediators in the summary list
     */
    private Collection summaryMediators;

    /**
     * summary mode indicator.  null is equivalent to 'summary', or basic mode.
     */
    private String summaryMode;

    /**
     * generic data map for basic mode
     */
    private Map summaryData;

    private String queryKey;

    private String queryValue;


    /**
     * Name of a type.
     */
    private String resourceType;

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public Map getEntityMap() {
        return entityMap;
    }

    public void setEntityMap(Map entityMap) {
        this.entityMap = entityMap;
    }

    public Collection getSummaryNodes() {
        return summaryNodes;
    }

    public void setSummaryNodes(Collection summaryNodes) {
        this.summaryNodes = summaryNodes;
    }

    public Map getNodeSummaryMap() {
        return nodeSummaryMap;
    }

    public void setNodeSummaryMap(Map nodeSummaryMap) {
        this.nodeSummaryMap = nodeSummaryMap;
    }


    public void validProject() throws ResourceException {
        if (null == getProject() || "".equals(getProject())) {
            throw new ResourceException("Project is not set");
        }
    }

    public void validResourceType() throws ResourceException {
        if (null == getResourceType() || "".equals(getResourceType())) {
            throw new ResourceException("ResourceType is not set");
        }
    }

    public void validMaprefUri() throws ResourceException {
        if (null == getMaprefUri() || "".equals(getMaprefUri())) {
            throw new ResourceException("maprefUri is not set");
        }
    }



    /**
     * Returns true if the value is null or whitespace.
     *
     * @param value
     *
     * @return
     */
    public static boolean isBlankOrNull(String value) {
        return value == null || "".equals(value.trim());
    }
    
    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public Map getSummaryLogsMap() {
        return summaryLogsMap;
    }

    public void setSummaryLogsMap(Map summaryLogsMap) {
        this.summaryLogsMap = summaryLogsMap;
    }

    public Collection getSummaryPackages() {
        return summaryPackages;
    }

    public void setSummaryPackages(Collection summaryPackages) {
        this.summaryPackages = summaryPackages;
    }

    public Map getPackageSummaryMap() {
        return packageSummaryMap;
    }

    public void setPackageSummaryMap(Map packageSummaryMap) {
        this.packageSummaryMap = packageSummaryMap;
    }

    public Collection getSummaryServices() {
        return summaryServices;
    }

    public void setSummaryServices(Collection summaryServices) {
        this.summaryServices = summaryServices;
    }

    public Map getServiceSummaryMap() {
        return serviceSummaryMap;
    }

    public void setServiceSummaryMap(Map serviceSummaryMap) {
        this.serviceSummaryMap = serviceSummaryMap;
    }

    public void processContext() {
        super.processContext();
        if (getContext() != null) {
            if (getContext().isObjectContext()
                && getMaprefUri() == null) {
                setMaprefUri(getContext().getResourceMaprefUri());
            }
//            if (getContext().isTypeContext()
//                && getResourceType() == null) {
//                setResourceType(getContext().getClassName());
//            }
            if (getContext().isProjectContext()
                && getProject() == null) {
                setProject(getContext().getProject());
            }
        }
    }

    public String[] getSelectedMaprefUris() {
        return selectedMaprefUris;
    }

    public void setSelectedMaprefUris(String[] selectedMaprefUris) {
        this.selectedMaprefUris = selectedMaprefUris;
    }

    public void validSelectedMaprefUris() throws ResourceException {
        if (null == getSelectedMaprefUris() || getSelectedMaprefUris().length == 0) {
            throw new ResourceException("selectedMaprefUris is not set");
        }
        for (int i = 0; i < selectedMaprefUris.length; i++) {
            String uri = selectedMaprefUris[i];
            if (null == uri || "".equals(uri.trim())) {
                throw new ResourceException("selectedMaprefUris contains an invalid value: " + uri);
            }
        }
    }

    public void validChosenMaprefUris() throws ResourceException {
        if (null == getChosenMaprefUris() || getChosenMaprefUris().length == 0) {
            throw new ResourceException("chosenMaprefUris is not set");
        }
        for (int i = 0; i < chosenMaprefUris.length; i++) {
            String uri = chosenMaprefUris[i];
            if (null == uri || "".equals(uri.trim())) {
                throw new ResourceException("chosenMaprefUris contains an invalid value: " + uri);
            }
        }
    }

    public String[] getChosenMaprefUris() {
        return chosenMaprefUris;
    }

    public void setChosenMaprefUris(String[] chosenMaprefUris) {
        this.chosenMaprefUris = chosenMaprefUris;
    }

    public Collection getSummaryEntities() {
        return summaryEntities;
    }

    public void setSummaryEntities(Collection summaryEntities) {
        this.summaryEntities = summaryEntities;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Collection getSummaryMediators() {
        return summaryMediators;
    }

    public void setSummaryMediators(Collection summaryMediators) {
        this.summaryMediators = summaryMediators;
    }

    public Map getMediatorSummaryMap() {
        return mediatorSummaryMap;
    }

    public void setMediatorSummaryMap(Map mediatorSummaryMap) {
        this.mediatorSummaryMap = mediatorSummaryMap;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getSummaryMode() {
        return summaryMode;
    }

    public void setSummaryMode(String summaryMode) {
        this.summaryMode = summaryMode;
    }

    public Map getSummaryData() {
        return summaryData;
    }

    public void setSummaryData(Map summaryData) {
        this.summaryData = summaryData;
    }

    public Map getEntitySummaryMap() {
        return entitySummaryMap;
    }

    public void setEntitySummaryMap(Map entitySummaryMap) {
        this.entitySummaryMap = entitySummaryMap;
    }

    public Collection getSummaryLogs() {
        return summaryLogs;
    }

    public void setSummaryLogs(Collection summaryLogs) {
        this.summaryLogs = summaryLogs;
    }

    public String getQueryValue() {
        return queryValue;
    }

    public void setQueryValue(String queryValue) {
        this.queryValue = queryValue;
    }

    public String getQueryKey() {
        return queryKey;
    }

    public void setQueryKey(String queryKey) {
        this.queryKey = queryKey;
    }
}
