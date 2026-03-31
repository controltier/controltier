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

//
// $Id: Render.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.graphs;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.services.servlet.depo.viewer.*;
import org.opendepo.services.property.PropertyFacility;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Arrays;

import com.networkgps.itnav.instances.Access;


/**
 * processBean to render graph.
 *
 * @author Alex Honor
 */

public class Render extends Bean {

    // the log4j logging object
    public static Logger logger = Logger.getLogger(Render.class.getName());

    /**
     * De-serialize instance from map and make renderable for View action
     */
    public Object go() throws Exception {


        String project = getFrameworkProject();
        String resourceType = getResourceType();
        String resourceName = getResourceName();
        String scope = getScope();
        String format = getFormat();
        if (format == null) {
            logger.info("format was not defined in input params. " +
                    "Looking up config setting: app.graph.render.format...");
            // look up the app default
            final String confValue = PropertyFacility.instance().get("app.graph.render.format");
            if (null != confValue) {
                format = confValue;
            } else {
                format = "png";
                logger.info("app.graph.render.format proeprty did not exist.");
            }
            logger.info("set rendered graph image format to " + format);
            setFormat(format);
        }
        String maprefUri = getMaprefUri();
        if (null == maprefUri && isObjectContext()) {
            if (Access.existsInstance(resourceName,
                    resourceType, project)) {
                maprefUri = Access.getMaprefUri(resourceName,
                    resourceType, project);
                logger.info("maprefuri was not defined in the form data. Looking it up based on input params." +
                        " Set maprefUri: " + maprefUri);
            } else {
                logger.warn("Render action was in an object context but the object did not exist");
            }
        } else {
            logger.warn("maprefuri was not set and not in object context");
        }
        logger.debug("project: " + project);
        logger.debug("maprefUri: " + maprefUri);
        logger.debug("scope: " + scope);
        logger.debug("format: " + format);
        if(!isImageRequest())
            getContext().updateContext(project, getResourceType(), getMaprefUri());
        if ("none".equals(maprefUri)) {
            maprefUri = null;
            setMaprefUri(null);
        }
        if (getModuleUri() != null && "".equals(getModuleUri().trim())) {
            setModuleUri(null);
        }
        if ("any".equals(scope) || "none".equals(scope) || "all".equals(scope)) {
            scope = null;
            setScope(null);
        }
        if (null == project) {
            throw new ParameterException("project params incomplete");
        }
        if (null == maprefUri && null == scope && !isFullGraph() && null == getModuleUri()) {
            throw new ParameterException("scope and maprefUri params incomplete");
        }
        if (isFullGraph()) {
            setMaprefUri(null);
        }
        if (GraphFacility.supportedImageFormatsMap().get(format) == null) {
            throw new ParameterException("format is invalid or not supported:" + format);
        }
        if (scope != null) {
            HashSet hs = new HashSet(GraphFacility.resourceOrders());
            if (!hs.contains(scope)) {
                //logger.debug("scope setting isn't valid, resetting to null: "+scope);
                throw new ParameterException("Scope " + scope + " is invalid");
                //scope=null;
                //setScope(null);
            }
        }
        if (!isImageRequest()) {
            //don't use cached data for a new request
            setGraphData(null);
        }

        //default values for includeOptions are set in GraphForm.reset
        HashSet opts = new HashSet(Arrays.asList(getIncludeOptions()));
        logger.debug("got includeOptions: " + opts);
        HashSet xopts = new HashSet();
        for(int i=0;i<GraphConstants.OPTIONS.length;i++){
            if(!opts.contains(GraphConstants.OPTIONS[i])){
                xopts.add(GraphConstants.OPTIONS[i]);
            }
        }
        setExcludeOptions(xopts);
        
        String imageMime = (String) GraphFacility.supportedImageFormatsMap().get(format);

        ProcessResult result = new ProcessResultBase(this);

        result.setName("graphForm");
        result.setData(this);
        result.setScope("request");
        result.setSingleForm(true);

        List resultAggregation = new ArrayList();
        resultAggregation.add(result);

        long start = System.currentTimeMillis();
        try {
            logger.debug("graph data is cached: " + (getGraphData() != null));
            GraphData gd = GraphFacility.graphGeneratorInstance().generate(this, getGraphData());
            setGraphData(gd);  
            //logger.debug("generated data:"+gd.getData());
            long generated = System.currentTimeMillis();
            logger.debug("generated 'dot' time: " + (generated - start) + "ms");
            addResult("GEN_TIME", new Long(generated - start), resultAggregation);
            if (isImageRequest()) {
                ImageGraphData id = GraphFacility.graphGeneratorInstance().renderImage(this, this, gd);
                long rendered = System.currentTimeMillis();
                addResult("RENDER_IMAGE_TIME", new Long(rendered - generated), resultAggregation);
                logger.debug("Rendered Image time: " + (rendered - generated) + "ms");
                byte[] imgData = id.getImageData();
                logger.debug("Image generated: " + imgData.length + " bytes");
                ProcessResult res = new ProcessResultBase(imgData);
                res.setName("ImageData");
                res.setScope("request");
                res.setData(imgData);
                resultAggregation.add(res);

                logger.debug("Image format mime type: " + imageMime);
                //add format data for render jsp
                ProcessResult res2 = new ProcessResultBase(imageMime);
                res2.setName("ImageMime");
                res2.setScope("request");
                res2.setData(imageMime);
                resultAggregation.add(res2);

            } else {
                CMAPGraphData id = GraphFacility.graphGeneratorInstance().renderCMAP(this, gd);
                long rendered = System.currentTimeMillis();
                addResult("RENDER_CMAP_TIME", new Long(rendered - generated), resultAggregation);
                logger.debug("Rendered CMAP time: " + (rendered - generated) + "ms");
                setCMAPGraphData(id);
                ProcessResult res = new ProcessResultBase(id.getCMAP());
                res.setName("CMAPData");
                res.setScope("request");
                res.setData(id.getCMAP());
                resultAggregation.add(res);

                ProcessResult cachedData = new ProcessResultBase(gd);
                cachedData.setName("CachedGraphData");
                cachedData.setScope("session");
                cachedData.setData(gd);
                resultAggregation.add(cachedData);
                //logger.debug("CMAP generated:"+id.getCMAP()) ; 
            }
            //logger.debug("dot: "+gd.getData());

        } catch (GeneratorException exc) {
            logger.debug("Caught exception during generation: " + exc);
            //add error result
            ProcessResult err = new ProcessResultBase("failure");
            err.setDispatch("failure");
            err.setDispatchPath(false);
            resultAggregation.add(err);

            ProcessResult msg = new ProcessResultBase("Unable to generate map:" + exc.getMessage());
            msg.addMessage("Unable to generate map: " + exc.getMessage());
            resultAggregation.add(msg);

            ProcessResult msg2 = new ProcessResultBase("Unable to generate map:" + exc.getMessage());
            msg.setName("RENDER_ERRORS");
            msg.setScope("request");
            msg.setData("Unable to generate map:" + exc.getMessage());
            resultAggregation.add(msg2);
        }
        long finish = System.currentTimeMillis();

        addResult("RENDER_TIME", new Long(finish - start), resultAggregation);

        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
    }

    public void addResult(String name, Object resultObj, List aggregate) {
        ProcessResult result = new ProcessResultBase(resultObj);
        result.setName(name);
        result.setScope("request");
        aggregate.add(result);
    }
} 

