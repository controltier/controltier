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
// $Id: ColonyRemove.java 9710 2010-01-15 19:27:24Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


/**
 * ColonyRemove object
 *
 * @author Alex Honor
 */
public class ColonyRemove extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ColonyRemove.class.getName());

    /**
     * ColonyRemove instance by its maprefUri
     */
    public Object go() throws Exception {

        List resultAggregation = new ArrayList(); // to contain results

        // obtain parameters
        String project = getFrameworkProject();
        String maprefUri = getMaprefUri();
        if (null == project) {
            throw new ParameterException("Project name not specified.");
        }
        if (null == maprefUri) {
            throw new ParameterException("Entity object MaprefUri not specified.");
        }
        getResourceEntity().setMaprefUri(maprefUri);
        getResourceEntity().setProject(project);

        // Throw exception if this object is locked
        if (com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project,
                                                                             maprefUri)) {
            logger.warn("Cannot remove object: version history locked: project: "
                        + project + ", mapref-uri:" + maprefUri);
            throw new ResourceException("Version History is locked for mapref-uri: "
                                        + maprefUri);
        }

        // Throw an exception if this object has view docs
        Collection sc = com.networkgps.itnav.autodoc.Access.find(project, maprefUri);

        if (null != sc && sc.size() > 0) {
            logger.warn("Cannot remove object. Object has # matching transforms: "
                        + sc.size());
            throw new ResourceException("Cannot remove object. Object has "
                                        + "# matching transform: " + sc.size());
        } else {
            try {
                if (Access.existsInstance(maprefUri, project)) {
                    Access.remove(this);
                    addColonyResponse(Boolean.TRUE,
                                  "Object removed successfully.", resultAggregation);
                } else {
                    addColonyResponse(Boolean.TRUE,
                                  "Object did not exist so removal unnecessary.", resultAggregation);
                }                                
            } catch (ResourceException e) {
                throw new ResourceException("Failed removing object: " + e.getMessage());
            }
            logger.info("removed object: " + maprefUri);
        }

        ProcessResult result = new ProcessResultBase(this);
        result.setName("instanceForm");
        result.setData(this);
        result.setScope("request");
        result.setSingleForm(false);
        resultAggregation.add(result);

        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
    }
}

