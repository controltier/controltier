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

package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;


/**
 * ControlTier Software Inc. User: alexh Date: Sep 20, 2004 Time: 8:33:50 AM
 */
public class ReferenceRemove extends ReferenceBean {
    // the log4j logging object
    static Logger logger = Logger.getLogger(ReferenceRemove.class.getName());

    /**
     * Remove the specified Reference object
     */
    public Object go() throws Exception {
        final String project = getFrameworkProject();
        if (null == project || "".equals(project)) {
            throw new ParameterException("project attribute not specified.");
        }
        final String assemblyMaprefUri = getMaprefUri();
        if (null == assemblyMaprefUri || "".equals(assemblyMaprefUri)) {
            throw new ParameterException("maprefUri attribute not set.");
        }


        final String maprefUri = getReferenceMaprefUri();
        if (null == maprefUri || "".equals(maprefUri)) {
            throw new ParameterException("referenceMaprefUri attribute not set.");
        }
        logger.debug(
            "ReferenceRemove.go(maprefUri=" + getMaprefUri() + ", referenceMaprefUri=" + getReferenceMaprefUri());
        /**
         * Lookup the Reference object
         */
        final ReferenceBean rb = Access.getReference(this, project);

        logger.debug("ReferenceRemove.go, retrieved: " + rb);
        /**
         * Remove it.
         */
        Access.removeReference(rb, getContext().getUserName(), getHistoryComment());
        logger.debug("Removed reference: " + rb);
        /**
         * Lookup the referring instance
         */
        final Bean entityBean = Access.getInstance(assemblyMaprefUri, project, new Bean(), false);

        logger.debug(
            "Returning entityBean as processresult: " + entityBean.getResourceName() + ", maprefUri: "
            + entityBean.getMaprefUri());
        final ProcessResult result = new ProcessResultBase(entityBean);
        result.setData(entityBean);
        result.setName("instanceForm");
        result.setScope("request");

        return result;
    }
}
