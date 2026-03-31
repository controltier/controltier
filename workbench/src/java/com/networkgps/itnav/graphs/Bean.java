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
 * Created on Sep 11, 2003
 * by greg
 * $Id: Bean.java 9798 2010-02-04 06:54:28Z gschueler $
 */
package com.networkgps.itnav.graphs;


import com.networkgps.itnav.context.ContextProcessBeanBase;
import org.apache.struts.action.*;
import org.opendepo.entity.ResourceEntity;
import org.opendepo.services.servlet.depo.viewer.CMAPGraphData;
import org.opendepo.services.servlet.depo.viewer.GraphData;
import org.opendepo.services.servlet.depo.viewer.GraphImageParameters;
import org.opendepo.services.servlet.depo.viewer.GraphQueryParameters;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Collection;
import java.util.Iterator;
import java.net.URLEncoder;
import java.io.UnsupportedEncodingException;


/**
 * GraphForm bean for graphing section.
 *
 * @author greg
 */
public class Bean extends ContextProcessBeanBase implements GraphQueryParameters, GraphImageParameters {
    private String maprefUri;

    private String project;
    private String resourceName;
    private GraphData graphData;
    private boolean internalView = true;
    private boolean imageRequest = false;
    int proximity = 1;
    ResourceEntity resourceEntity;
    private boolean fullGraph = false;
    private String moduleUri;
    private Collection excludeOptions;
    private String[] includeOptions;
    private boolean control;

    /**
     * create new GraphForm bean
     */
    public Bean() {
        super();
    }


    public String getLinkForKey(String key, String type) {
        try {
            StringBuffer sb = new StringBuffer("/itnav/do/graphs/View");
            sb.append("?maprefUri=").append(URLEncoder.encode(key, "UTF-8"));
            sb.append("&resourceType=").append(URLEncoder.encode(type, "UTF-8"));
            sb.append("&project=").append(URLEncoder.encode(getFrameworkProject(), "UTF-8"));
            sb.append("&internalView=").append(Boolean.valueOf(
                key.equals(getMaprefUri()) ? !isInternalView() : isInternalView()));
            if (getProximity() > 1) {
                sb.append("&proximity=").append(getProximity());
            }
            if (getScope() != null) {
                sb.append("&scope=").append(URLEncoder.encode(getScope(), "UTF-8"));
            }
            sb.append("&control=false");
            for (int i = 0; i < getIncludeOptions().length; i++) {
                sb.append("&includeOptions=").append(getIncludeOptions()[i]);
            }
            return sb.toString();
        } catch (java.io.UnsupportedEncodingException exc) {
            org.apache.log4j.Logger.getLogger(getClass()).error("Encoding not supported", exc);
            throw new RuntimeException("Error encoding URL: " + exc);
        }
    }

    /**
     * Get the link for the module page.
     * @param key URI key for the module
     * @return URL for hte module view page
     */
    public String getLinkForModulePage(String key) {
        try {
            StringBuffer sb = new StringBuffer("/itnav/mbuilder/modules/View.do");
            sb.append("?maprefUri=").append(URLEncoder.encode(key, "UTF-8"));
            sb.append("&project=").append(URLEncoder.encode(getFrameworkProject(), "UTF-8"));

            return sb.toString();
        } catch (java.io.UnsupportedEncodingException exc) {
            org.apache.log4j.Logger.getLogger(getClass()).error("Encoding not supported", exc);
            throw new RuntimeException("Error encoding URL: " + exc);
        }
    }

    public String getLinkForModule(String key) {
        try {
            StringBuffer sb = new StringBuffer("/itnav/do/graphs/View");
            sb.append("?moduleUri=").append(URLEncoder.encode(key, "UTF-8"));
            sb.append("&project=").append(URLEncoder.encode(getFrameworkProject(), "UTF-8"));
            sb.append("&internalView=")
                .append(Boolean.valueOf(key.equals(getModuleUri()) ? !isInternalView() : isInternalView()));
            if (getProximity() > 1) {
                sb.append("&proximity=").append(getProximity());
            }
            if (getScope() != null) {
                sb.append("&scope=").append(URLEncoder.encode(getScope(), "UTF-8"));
            }
            sb.append("&control=false");
            for (int i = 0; i < getIncludeOptions().length; i++) {
                sb.append("&includeOptions=").append(getIncludeOptions()[i]);
            }
            return sb.toString();
        } catch (java.io.UnsupportedEncodingException exc) {
            org.apache.log4j.Logger.getLogger(getClass()).error("Encoding not supported", exc);
            throw new RuntimeException("Error encoding URL: " + exc);
        }
    }

    /**
     * Combine the params for use as a URL query string.  Does not encode the & character.
     *
     * @return
     */ 
    public String getParamsComposed() {
        StringBuffer sb = new StringBuffer();
        sb.append("?");
        for (Iterator i = getParams().keySet().iterator(); i.hasNext();) {
            String k = (String) i.next();
            Object o = getParams().get(k);

            try {
                if (null == o) {
                    sb.append(URLEncoder.encode(k, "UTF-8")).append("=");
                } else if (o instanceof String[]) {
                    String[] oa = (String[]) o;
                    for (int j = 0; j < oa.length; j++) {
                        if (j > 0) {
                            sb.append("&");
                        }
                        sb.append(URLEncoder.encode(k, "UTF-8")).append("=").append(URLEncoder.encode(oa[j], "UTF-8"));

                    }
                } else {
                    sb.append(URLEncoder.encode(k, "UTF-8")).append("=").append(URLEncoder.encode(o.toString(),
                                                                                                  "UTF-8"));

                }
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            if (i.hasNext()) {
                sb.append("&");
            }
        }
        return sb.toString();
    }

    public HashMap getParams() {
        HashMap hm = new HashMap();
        if (getMaprefUri() != null) {
            hm.put("maprefUri", getMaprefUri());
        }
        hm.put("project", getFrameworkProject());
        hm.put("internalView", Boolean.valueOf(isInternalView()));
        hm.put("proximity", new Integer(proximity));
        if (getScope() != null) {
            hm.put("scope", getScope());
        }
        if (getResourceType() != null) {
            hm.put("resourceType", getResourceType());
        }
        if (isFullGraph()) {
            hm.put("fullGraph", Boolean.valueOf(isFullGraph()));
        }
        if (null != getModuleUri()) {
            hm.put("moduleUri", getModuleUri());
        }
        hm.put("includeOptions", getIncludeOptions());
        hm.put("control", Boolean.valueOf(isControl()));
        return hm;
    }

    public HashMap getInstanceParams() {
        HashMap hm = new HashMap();
        if (getMaprefUri() != null) {
            hm.put("maprefUri", getMaprefUri());
        }
        hm.put("project", getFrameworkProject());
        if (getResourceType() != null) {
            hm.put("resourceType", getResourceType());
        }
        return hm;
    }


    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setFrameworkProject(String projectName) {
        this.project = projectName;
    }

    public String getFrameworkProject() {
        return project;
    }

    public void setGraphData(GraphData graphData) {
        this.graphData = graphData;
    }

    public GraphData getGraphData() {
        return graphData;
    }

    CMAPGraphData cmapGraphData;

    public void setCMAPGraphData(CMAPGraphData cmapGraphData) {
        this.cmapGraphData = cmapGraphData;
    }

    public CMAPGraphData getCMAPGraphData() {
        return cmapGraphData;
    }

    String scope;

    public void setScope(String scope) { this.scope = scope; }

    public String getScope() {
        return scope;
    }


    public void setInternalView(boolean internalView) {
        this.internalView = internalView;
    }

    public boolean isInternalView() {
        return internalView;
    }

    public void setImageRequest(boolean imageRequest) {
        this.imageRequest = imageRequest;
    }

    public boolean isImageRequest() {
        return imageRequest;
    }

    public void setResourceName(final String name) {
        this.resourceName = name;
    }

    protected String getResourceName() {
        return this.resourceName;
    }

    public boolean isObjectContext() {
        return null != resourceName && null != resourceType && null != project;        
    }


    public ActionErrors validate(ActionMapping mapping,
                                 HttpServletRequest request) {

        ActionErrors errors = new ActionErrors();

        String project = getFrameworkProject();


        // replacement parameters (up to 4) are allowed in resources file such as resources/itnav.properties
        if ((null == project) || ("".equals(project))) {
            errors.add(ActionErrors.GLOBAL_ERROR,
                new ActionError("errors.required", "FrameworkProject"));
        }


        return (errors);

    }

    public void processContext() {
        if (getContext().isProjectContext() && getFrameworkProject() == null) {
            setFrameworkProject(getContext().getProject());
        }
        if (getContext().isTypeContext() && getResourceType() == null) {
            setResourceType(getContext().getClassName());
        }
        if (getContext().isObjectContext() && getMaprefUri() == null) {
            setMaprefUri(getContext().getResourceMaprefUri());
        }
    }

    String format;

    /**
     * Holds value of property resourceType.
     */
    private String resourceType;

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * Getter for property resourceType.
     *
     * @return Value of property resourceType.
     */
    public String getResourceType() {
        return this.resourceType;
    }

    /**
     * Setter for property resourceType.
     *
     * @param resourceType New value of property resourceType.
     */
    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public int getProximity() {
        return proximity;
    }

    public void setProximity(int proximity) {
        this.proximity = proximity;
    }

    public void setResourceEntity(ResourceEntity resourceEntity) {
        this.resourceEntity = resourceEntity;
    }

    public ResourceEntity getResourceEntity() {
        return resourceEntity;
    }

    public boolean isFullGraph() {
        return fullGraph;
    }

    public void setFullGraph(boolean fullGraph) {
        this.fullGraph = fullGraph;
    }

    public String getModuleUri() {
        return moduleUri;
    }

    public void setModuleUri(String moduleUri) {
        this.moduleUri = moduleUri;
    }

    public Collection getExcludeOptions() {
        return excludeOptions;
    }

    public void setExcludeOptions(Collection excludeOptions) {
        this.excludeOptions = excludeOptions;
    }

    public String[] getIncludeOptions() {
        return includeOptions;
    }

    public void setIncludeOptions(String[] includeOptions) {
        this.includeOptions = includeOptions;
    }

    public boolean isControl() {
        return control;
    }

    public void setControl(boolean control) {
        this.control = control;
    }
}
