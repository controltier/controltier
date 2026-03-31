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
// $Id: RenderBrief.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;


/**
 * Instances Render action class
 *
 * @author Alex Honor
 */

public class RenderBrief extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(RenderBrief.class.getName());

    /**
     * De-serialize instance from map and make renderable for View action
     */
    public Object go() throws Exception {

        String maprefUri = getMaprefUri();
        String project = getFrameworkProject();
        if (null == project || null == maprefUri || maprefUri.equals("")) {
            throw new ParameterException("instance's project and/or maprefUri params incomplete");
        }

        // Get the Instance from the Map
        Bean render = Access.getInstance(maprefUri, project, this, false /*isListing*/);

        //Note: don't update the context

        List resultAggregation = new ArrayList();

        render.setHistoryLocked(com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, maprefUri));
        addToRequest("instanceForm", render);

        addColonyResponse(render, (String)null);
        return null;
    }

}

