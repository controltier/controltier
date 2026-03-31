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

import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Nov 8, 2004
 * Time: 12:40:21 PM
 */
public class AssemblyAddResource extends Bean {
    // the log4j logging object
    static Logger logger = Logger.getLogger(AssemblyAddResource.class.getName());

    private boolean replaceSingletons;
    /**
     * Add or update an Instance
     */
    public Object go() throws Exception {

        final java.util.List resultAggregation = new ArrayList(); // to contain results

        // obtain parameters
        final ResourceEntity re = getResourceEntity();
        if (null == re) {
            throw new ResourceException("Failed receiving form input data");
        }


        if (null == re.getMaprefUri() || "".equals(re.getMaprefUri().trim())) {
            logger.debug("looking up entity by name/class: " + re.getResourceName() + "/" + re.getResourceType());
            re.setMaprefUri(Access.getMaprefUri(re.getResourceName(), re.getResourceType(),
                                                re.getProject()));
        }
        if (null == re.getProject()) {
            throw new ParameterException("project attribute not set in ResourceEntity");
        }
        
        if (re instanceof AssemblyEntity) {
            final AssemblyEntity ae = (AssemblyEntity) re;
            Access.addResources(ae, replaceSingletons);
        } else {
            throw new ParameterException("object not a subtype of Assembly");
        }
        // regenerate the resources.properties is the entity is a Node
        Access.checkAndGenerateDeploymentProperties(re.getProject(), new String[]{re.getMaprefUri()});

        final ProcessResult result = new ProcessResultBase(this);
        result.setName("instanceForm");
        resultAggregation.add(result);
        addColonyResponse(Boolean.TRUE, "object updated successfully",
                resultAggregation);

        final ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return results;
    }

    public boolean isReplaceSingletons() {
        return replaceSingletons;
    }

    public void setReplaceSingletons(boolean replaceSingletons) {
        this.replaceSingletons = replaceSingletons;
    }
}
