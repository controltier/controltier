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
// $Id: CopyInput.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;


/**
 * Retrieve Instance Form CopyInput from User
 *
 * @author Alex Honor
 */
public class CopyInput extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(CopyInput.class.getName());

    /**
     * Find an entity instance
     */
    public Object go() throws Exception {

        // obtain parameters
        String projectName = getFrameworkProject();
        String maprefUri = getMaprefUri();
        if (null == projectName) {
            throw new ParameterException("project not specified");
        }
        if (null == maprefUri) {
            throw new ParameterException("maprefUri not specified");
        }


        ArrayList aggregate = new ArrayList();


        // re-consititute the existing instance
        boolean isListing = false;
        Bean entity = Access.getInstance(maprefUri, projectName, this, isListing);
        logger.debug("CopyInput sequenceStep=" + getSequenceStep());
        //if the user has not set the options yet
        if (getSequenceStep() == 0) {

            Collection sc = com.networkgps.itnav.autodoc.Access.find(projectName, maprefUri);
            if (sc != null && sc.size() > 0 || entity.getResourceEntity().getReferersMap().size() > 0
                || entity.getResourceEntity().isAssembly()
                   && entity.getAssemblyEntity().getResourceMap().size() > 0) {


                // update context
                getContext().updateContext(projectName,
                                           entity.getResourceType(),
                                           entity.getMaprefUri());
                // get version history
                int numLast = 5;
                java.util.List versions = com.networkgps.itnav.version.Access.getObjectVersionHistory(getFrameworkProject(),
                                                                                                      maprefUri,
                                                                                                      numLast);
                addToRequest("VERSIONS", versions);

                entity.setHistoryLocked(com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(getFrameworkProject(),
                                                                                                         maprefUri));
                addToRequest("instanceForm", entity);
                addToRequest("TRANSFORMS", sc);

                //If instance being copied has no referers or resources, just copy it with no options page shown
                ProcessResult optionForward = new ProcessResultBase("options");
                optionForward.setScope("request");
                logger.debug("forwarding to options");
                return optionForward;

            }
        }
        logger.debug("creating object copy");

        String resourceName = entity.getResourceEntity().getResourceName();
        String resourceType = entity.getResourceEntity().getResourceType();

        // format a name based on the type name and the number of existing objects
        String entityCopyName = resourceName + "-$ID$";

        logger.debug("making instance copy. copy referers? " + isCopyInstanceReferers() +
                     ", copy resources? " + isCopyInstanceResources() +
                     ", copy transforms? " + isCopyInstanceTransforms());
        // Create a new copy
        Bean entityCopy = Access.copyInstance(maprefUri,
                                              entityCopyName, projectName,
                                              getContext().getUserName(),
                                              isCopyInstanceReferers(),
                                              isCopyInstanceResources(),
                                              isCopyInstanceTransforms());

        if (null == entityCopy.getResourceEntity().getDescription()
            || "".equals(entityCopy.getResourceEntity().getDescription())) {
            entityCopy.getResourceEntity().setDescription("NONE");
        }

        // update context
        getContext().updateContext(projectName,
                                   entityCopy.getResourceType(),
                                   entityCopy.getMaprefUri());

        // Package it for the web tier
        addToRequest("instanceForm", entityCopy);

        return null;

    } //execute

} // CopyInput

