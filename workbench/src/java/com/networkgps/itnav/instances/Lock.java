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
// $Id: Lock.java 9710 2010-01-15 19:27:24Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;

import java.util.ArrayList;
import java.util.List;


/**
 * Instance Lock action class.  Locks or Unlocks an instance based on the doLockAction property of the InstanceForm
 * bean.
 *
 * @author Greg Schueler
 */
public class Lock extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Lock.class.getName());

    public Object go() throws Exception {

        // obtain parameters
        ResourceEntity re = getResourceEntity();
        if (null == re) {
            throw new ResourceException("Failed receiving form input data");
        }
        String maprefUri = getMaprefUri();
        String project = getFrameworkProject();
        if (null == maprefUri) {
            throw new ParameterException("MaprefUri not specified");
        }
        if (null == project) {
            throw new ParameterException("Project name not specified");
        }
        // if InstanceForm maprefUri prop is set but the ResourceEntity's is not then set from Form data.
        getResourceEntity().setMaprefUri(getMaprefUri());
        getResourceEntity().setAuthor(getContext().getUserName());
        getResourceEntity().setProject(project);

        System.out.println(
                "resourceType:" + getResourceType() + " re.getResourceType:" + getResourceEntity().getResourceType());
        String resourceType = getResourceType() == null ? getResourceEntity().getResourceType() : getResourceType();
        if (null == resourceType) {
            throw new ParameterException("Entity type not specified.");
        }

        System.out.println(
                "resourceOrder:" + getResourceOrder() + " re.getResourceOrder:" + getResourceEntity().getResourceOrder());
        String resourceOrder = getResourceOrder() == null ? getResourceEntity().getResourceOrder() : getResourceOrder();
        if (null == resourceOrder) {
            throw new ParameterException("Entity order not specified");
        }

        getResourceEntity().setResourceOrder(resourceOrder);

        boolean waslocked = com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, maprefUri);

        String action = getDoLockAction() ? "lock" : "unlock";

        if ((getDoLockAction() && waslocked) || (!getDoLockAction() && !waslocked)) {
            logger.debug("Cannot " + action + " instance: version history already " + action + "ed");
            throw new ResourceException("Cannot " + action + " instance " + maprefUri,
                                        new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                                          "Version History is " + action + "ed for maprefUri: " +
                                                          maprefUri));
        } else {
            // set/unset the lock
            Access.setInstanceLocked(this, getDoLockAction());

            getContext().refreshObject();
        }
        boolean isListing = false;
        Bean resultBean = Access.getInstance(this.getMaprefUri(), project, this, isListing);
        resultBean.setHistoryLocked(getDoLockAction());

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
        List versions = com.networkgps.itnav.version.Access.getObjectVersionHistory(project, maprefUri, numLast);
        ProcessResult vresult = new ProcessResultBase(versions);
        vresult.setName("VERSIONS");
        vresult.setScope("request");
        resultAggregation.add(vresult);


        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
    }

}

