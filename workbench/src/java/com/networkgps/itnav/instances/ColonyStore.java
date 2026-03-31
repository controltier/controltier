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
// $Id: ColonyStore.java 9710 2010-01-15 19:27:24Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;


/**
 * Instance ColonyStore action class
 *
 * @author Alex Honor
 */
public class ColonyStore extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ColonyStore.class.getName());

    /**
     * Add or update an Instance
     */
    public Object go() throws Exception {

        List resultAggregation = new ArrayList(); // to contain results

        // obtain parameters
        ResourceEntity re = getResourceEntity();
        if (null == re) {
            throw new ResourceException("Failed receiving form input data");
        }
        String maprefUri = getResourceEntity().getMaprefUri();

        // if InstanceForm maprefUri prop is set but the ResourceEntity's is not then set from Form data.
        if (null == maprefUri && null != getMaprefUri()) {
            getResourceEntity().setMaprefUri(getMaprefUri());
        }


        String project = getFrameworkProject();
        if (null == project) {
            throw new ParameterException("Project name not specified");
        }
        getResourceEntity().setProject(project);

        String resourceType = getResourceEntity().getResourceType();
        if (null == resourceType) {
            throw new ParameterException("Entity type not specified.");
        }

        String resourceOrder = getResourceOrder();
        if (null == resourceOrder) {
            throw new ParameterException("Entity order not specified");
        }

        String resourceName = getResourceEntity().getResourceName();
        if (null == resourceName) {
            throw new ParameterException("Entity name not specified");
        }

        getResourceEntity().setResourceOrder(resourceOrder);

        if (maprefUri != null && !"".equals(maprefUri)
            && com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, maprefUri)) {
            logger.warn("Cannot modify instance: version history is locked");
            throw new ResourceException("Version History is locked for maprefUri: "
                                        + maprefUri);
        }


        ProcessResult result = new ProcessResultBase(this);
        result.setName("instanceForm");


        if ((maprefUri != null && !"".equals(maprefUri)) && getIncludeSelectedResources()) {
            logger.debug("Including pre-existing selected resources...");
            try {
                Bean existing = new Bean();
                Access.getInstance(maprefUri, project, existing, false);
                String existingOrder = existing.getResourceEntity().getResourceOrder();
                String[] existingResources=null;
                
                if (existingOrder.equals("Assembly")) {
                    existingResources = existing.getAssemblyEntity().getResources();
                    logger.debug("added selected resources to Assembly ");
                } else if (existingOrder.equals("Node")) {
                    existingResources = existing.getNodeEntity().getResources();
                } else if (existingOrder.equals("Package")) {
                    existingResources = existing.getPackageEntity().getResources();
                } else if (existingOrder.equals("Deployment") || existingOrder.equals("Mediator") || existingOrder.equals("Service")) {
                    existingResources = existing.getDeploymentEntity().getResources();
                } else {
                    logger.warn("Couldn't load selected resources. Unrecognized order: "
                                + existingOrder);
                    existingResources = new String[0];
                }
                logger.debug("found " + existingResources.length + " existing resources to merge into");
                if (resourceOrder.equals("Assembly")) {
                    this.getAssemblyEntity().mergeSelectedResources(existingResources);
                    logger.debug("added selected resources to Assembly ");
                } else if (resourceOrder.equals("Node")) {
                    this.getNodeEntity().mergeSelectedResources(existingResources);
                } else if (resourceOrder.equals("Package")) {
                    this.getPackageEntity().mergeSelectedResources(existingResources);
                } else if (resourceOrder.equals("Deployment")|| resourceOrder.equals("Mediator")|| resourceOrder.equals("Service")) {
                    this.getDeploymentEntity().mergeSelectedResources(existingResources);
                } else {
                    logger.warn("Couldn't load selected resources. Unrecognized order: "
                                + resourceOrder);
                }
            } catch (ResourceException e) {
                logger.error("Failed getting existing child resources: " + e.getMessage());
                //throw new ResourceException("Failed getting existing child resources: "
                //			    +e.getMessage());
            }
        }
        try {
            Access.store(this);
            result.setData(this);
            result.setScope("request");
            resultAggregation.add(result);
            addColonyResponse(Boolean.TRUE, "Object updated successfully",
                              resultAggregation);
        } catch (ResourceException e) {
            logger.error("failed storing object: " + e.getMessage());
            throw new ResourceException("Failed storing object: " + e.getMessage());
        }

        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
    }

}

