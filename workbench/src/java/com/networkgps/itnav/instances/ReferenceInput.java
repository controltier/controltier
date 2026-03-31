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
import org.apache.log4j.Logger;


/**
 * ControlTier Software Inc. User: alexh Date: Sep 14, 2004 Time: 9:07:43 PM
 */
public class ReferenceInput extends ReferenceBean {
    // the log4j logging object
    static Logger logger = Logger.getLogger(ReferenceInput.class.getName());

    /**
     * Find an entity instance and retrieve it so its resources can be edited
     */
    public Object go() throws Exception {

        String project = getFrameworkProject();
        if (null == project || "".equals(project)) {
            if (getContext().getProject() == null) {
                throw new ParameterException("project attribute not specified.");
            } else {
                logger.warn("Setting project from context");
                setFrameworkProject(getContext().getProject());
            }
        }

        String referringObjectMaprefUri = getMaprefUri(); // uri to the referrer
        if (null == referringObjectMaprefUri) {
            throw new ParameterException("maprefUri attribute not specified.");
        }


        final ReferenceBean refBean; // bean to return
        final String maprefUri = getReferenceMaprefUri();   // the Reference's ID
        if (null == maprefUri || "".equals(maprefUri)) {
            // it's a new one
            refBean = this;
        } else {
            // it's an existing one
            refBean = Access.getReference(this, project);
        }
        // set the newReference member to populate the fields in the form
        refBean.setNewReference(refBean);

        /**
         * Get the referring instance
         */
        final Bean entityBean = Access.getInstance(referringObjectMaprefUri, project, new Bean(), false);
        final ResourceEntity re = entityBean.getResourceEntity();
        if (re.isAssembly()) {
            final AssemblyEntity assembly = (AssemblyEntity) re;
            /**
             * Set the assembly member so we can list the other Reference objects in the UI
             */
            refBean.setAssembly(assembly);
        } else {
            throw new ParameterException(re.getResourceName() + " object is not a subtype of Assembly");
        }

        addToRequest("referenceForm", refBean);
        addToRequest("instanceForm", entityBean);
        return null;
    }
}
