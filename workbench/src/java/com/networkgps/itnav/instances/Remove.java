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
// $Id: Remove.java 9710 2010-01-15 19:27:24Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import java.util.Collection;


/**
 * Remove instance
 *
 * @author Alex Honor
 */
public class Remove extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Remove.class.getName());

    /**
     * Remove instance by its maprefUri
     */
    public Object go() throws Exception {

        String project = getFrameworkProject();
        String maprefUri = getMaprefUri();
        if (null == project) {
            throw new ParameterException("Project name not specified.");
        }
        if (null == maprefUri) {
            throw new ParameterException("Entity instance MaprefUri not specified.");
        }
        getResourceEntity().setMaprefUri(maprefUri);
        getResourceEntity().setProject(project);
        getResourceEntity().setAuthor(getContext().getUserName());
        // Throw exception if this object is locked
        if (com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project,
                                                                             maprefUri)) {
            logger.debug("Cannot remove instance: version history locked: project: "
                         + project + ", uri:" + maprefUri);
            throw new ResourceException("Cannot remove instance "
                                        + maprefUri,
                                        new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                                          "Version History is locked for maprefUri: " + maprefUri));

        }

        Collection sc = com.networkgps.itnav.autodoc.Access.find(project,  maprefUri);
        if (null != sc && sc.size() > 0) {
            logger.debug("Cannot remove instance: object has related Transforms.");
            throw new ResourceException("Cannot remove object: " + maprefUri+", there are "+sc.size()+" Transforms defined for this object");
        }

        Access.remove(this);
        getContext().refreshObject();//object context will be cleared

        logger.debug("removed instance: " + maprefUri);

        ProcessResult result = new ProcessResultBase(this);
        result.setName("instanceForm");
        result.setData(this);
        result.setScope("request");
        result.setSingleForm(false);

        return (Object) result;
    }
}

