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
// $Id: StoreReferrers.java 9710 2010-01-15 19:27:24Z ahonor $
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
 * Store the new set of referrers for a resource
 *
 * @author Alex Honor
 */
public class StoreReferrers extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(StoreReferrers.class.getName());

    /**
     * Add or update an Instance
     */
    public Object go() throws Exception {

        ResourceEntity re = getResourceEntity();
        if (null == re) {
            throw new ResourceException("Failed receiving form input data");
        }
        String maprefUri = getResourceEntity().getMaprefUri();
        logger.debug("execute() resourceEntity.maprefUri: " + maprefUri);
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
        //if (null == resourceOrder) {
        //    throw new ParameterException("Entity order not specified");
        //}

        String resourceName = getResourceEntity().getResourceName();
        if (null == resourceName) {
            throw new ParameterException("Entity name not specified");
        }
        getResourceEntity().setAuthor(getContext().getUserName());

        //getResourceEntity().setResourceOrder(resourceOrder);
        Access.storeReferrers(re);

        Access.checkAndGenerateDeploymentProperties(getProject(),re.getSelectedReferrers());
        boolean isListing = false;
        Bean resultBean = Access.getInstance(this.getMaprefUri(), project, this, isListing);

        getContext().updateContext(resultBean.getFrameworkProject(),
                                   resultBean.getResourceType(),
                                   resultBean.getMaprefUri());
        getContext().refreshObject();

        List resultAggregation = new ArrayList();

        // package it for the web tier
        ProcessResult result = new ProcessResultBase(resultBean);
        result.setName("instanceForm");
        result.setData(resultBean);
        result.setScope("request");
        result.setSingleForm(true);
        resultAggregation.add(result);

        // get version history
        int numLast = 5;
        List versions = com.networkgps.itnav.version.Access.getObjectVersionHistory(project,
                                                                                    resultBean.getMaprefUri(),
                                                                                    numLast);
        ProcessResult vresult = new ProcessResultBase(versions);
        vresult.setName("VERSIONS");
        vresult.setScope("request");
        resultAggregation.add(vresult);

        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
    }

}

