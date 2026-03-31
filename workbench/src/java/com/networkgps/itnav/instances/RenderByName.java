/*
 * Copyright 2010 ControlTier Software, Inc.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

//
// $Id: RenderByName.java 9792 2010-02-03 20:32:01Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.apache.struts.util.RequestUtils;
import org.opendepo.utils.DepoPath;

import java.util.ArrayList;
import java.util.List;
import java.util.Collection;


/**
 * Instances Render action class
 *
 * @author Alex Honor
 */

public class RenderByName extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(RenderByName.class.getName());

    /**
     * overrides processContext to intentionally perform no-op
     */
    public void processContext() {
        //DO NOT process context. always use request parameters as input
    }
    /**
     * De-serialize instance from map and make renderable for View action
     */
    public Object go() throws Exception {

        String maprefUri = getMaprefUri();
        String resourceName = getResourceName();
        final String resourceType = getResourceType();
        if ( null!= resourceName && null!= resourceType) {
            maprefUri = Access.getMaprefUri(resourceName, resourceType, getFrameworkProject());
        }else {
            throw new ResourceException("resourceName and resourceType parameters are required");
        }

        //redirect to Render using maprefUri
        ProcessResult result = new ProcessResultBase();

        result.setName("instanceForm");
        result.setScope("request");
        result.setSingleForm(true);
        result.setDispatch("/instances/View.do?maprefUri=" + RequestUtils.encodeURL(maprefUri));
        result.setDispatchPath(true);

        return result;
    }

}