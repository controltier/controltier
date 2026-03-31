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
// $Id: Store.java 9745 2010-01-23 00:11:37Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;

import java.util.List;


/**
 * Instance Store action class
 *
 * @author Alex Honor
 */
public class Store extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Store.class.getName());

    /**
     * Add or update an Instance
     */
    public Object go() throws Exception {
        if(null!=getCancel() ) {
            return dispatchResultOrNull();
        }
        ResourceEntity re = getResourceEntity();
        if (null == re) {
            throw new ResourceException("Failed receiving form input data");
        }
        if ("".equals(getResourceEntity().getMaprefUri())) {
            getResourceEntity().setMaprefUri(null);
        }
        if ("".equals(getMaprefUri())) {
            setMaprefUri(null);
        }

        String maprefUri = getResourceEntity().getMaprefUri();
        logger.debug("execute() resourceEntity.maprefUri: " + maprefUri);
        // if InstanceForm maprefUri prop is set but the ResourceEntity's is not then set from Form data.
        if (null == maprefUri && null != getMaprefUri()) {
            getResourceEntity().setMaprefUri(getMaprefUri());
        }
        validProject();
        String project = getFrameworkProject();
        getResourceEntity().setProject(project);

        String resourceType = getResourceEntity().getResourceType();
        if (null == resourceType || "".equals(resourceType.trim())) {
            throw new ParameterException("Entity type not specified.");
        }

        String resourceOrder = getResourceOrder();
        //if (null == resourceOrder) {
        //    throw new ParameterException("Entity order not specified");
        //}

        String resourceName = getResourceEntity().getResourceName();
        if (null == resourceName || "".equals(resourceName.trim())) {
            throw new ParameterException("Entity name not specified");
        }
        getResourceEntity().setAuthor(getContext().getUserName());

        //getResourceEntity().setResourceOrder(resourceOrder);
        if (maprefUri != null && !"".equals(maprefUri) &&
                com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, maprefUri)) {
            logger.debug("Cannot modify instance: version history is locked");
            throw new ResourceException("Cannot modify instance " + resourceName,
                                        new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                                          "Version History is locked for maprefUri: " + maprefUri));
        } else {
            // Call the appropriate class/order specific validation and storage method
            Access.store(this);
        }
        boolean isListing = false;
        Bean resultBean = Access.getInstance(this.getMaprefUri(), project, this, isListing);

        getContext().updateContext(resultBean.getFrameworkProject(),
                                   resultBean.getResourceType(),
                                   resultBean.getMaprefUri());
        getContext().refreshObject();

        addToRequest("instanceForm", resultBean);

        // get version history
        int numLast = 5;
        List versions = com.networkgps.itnav.version.Access.getObjectVersionHistory(project,
                                                                                    resultBean.getMaprefUri(),
                                                                                    numLast);
        addToRequest("VERSIONS", versions);
        return dispatchResultOrNull();
    }

}

