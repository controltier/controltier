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
// $Id: Render.java 9792 2010-02-03 20:32:01Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.utils.DepoPath;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;


/**
 * Instances Render action class
 *
 * @author Alex Honor
 */

public class Render extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Render.class.getName());

    /**
     * De-serialize instance from map and make renderable for View action
     */
    public Object go() throws Exception {

        String maprefUri = getMaprefUri();
        logger.debug("maprefUri: " + maprefUri);
        String project = getFrameworkProject();
        logger.debug("project: " + project);
        String resourceName = getResourceName();
        
        if (null == project || null == maprefUri || maprefUri.equals("")) {
            throw new ParameterException("instance's project and/or maprefUri params incomplete");
        }

        // Get the Instance from the Map
        boolean isListing = false;
        Bean render = Access.getInstance(maprefUri, project, this, isListing);
        logger.debug("retrieved instance from model layer");
        
        if ("Package".equals(render.getResourceOrder())) {
            String defaultDavPath = com.networkgps.itnav.classes.Access.expandDavPathTemplateForType(project,
                                                                                              render.getResourceType());
            defaultDavPath = DepoPath.fixPath(defaultDavPath);
            addToRequest("DEFAULT_FILEPATH_SUGGESTION", defaultDavPath);
        }


        //update the context as necessary
        getContext().updateContext(render.getFrameworkProject(), render.getResourceType()
                                   , maprefUri);


        List resultAggregation = new ArrayList();

        // get version history
        int numLast = 5;
        long time = System.currentTimeMillis();
        List versions = com.networkgps.itnav.version.Access.getObjectVersionHistory(project, maprefUri, numLast);
        logger.debug("get version history: "+(System.currentTimeMillis()-time)+"ms");
        addToRequest("VERSIONS", versions);

        time = System.currentTimeMillis();
        render.setHistoryLocked(com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, maprefUri));
        logger.debug("get history locked: "+(System.currentTimeMillis()-time)+"ms");

//        com.networkgps.itnav.report.Access reportAccess = new com.networkgps.itnav.report.Access(getProject());
//        Collection logs = reportAccess.getObjectCommandLogs(maprefUri, 5);
//        addToRequest("ACTIVITY_LOGS", logs);

        // package for web tier
        ProcessResult result = new ProcessResultBase(render);

        result.setName("instanceForm");
        result.setData(render);
        result.setScope("request");
        result.setSingleForm(true);
        resultAggregation.add(result);


        addColonyResponse(render, null, resultAggregation);
        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
    }

}

