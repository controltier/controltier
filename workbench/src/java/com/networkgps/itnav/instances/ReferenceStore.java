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
 * ControlTier Software Inc. User: alexh Date: Sep 14, 2004 Time: 9:08:03 PM
 */
public class ReferenceStore extends ReferenceBean {
    // the log4j logging object
    static Logger logger = Logger.getLogger(ReferenceStore.class.getName());

    /**
     * Store the reference to an Assembly
     */
    public Object go() throws Exception {
        // form data is in the newReference member
        final ReferenceBean rb = getNewReference();
        if (null == rb) {
            throw new ParameterException("newReference bean not set from form");
        }

        final String project = rb.getFrameworkProject();
        if (null == project || "".equals(project)) {
            throw new ParameterException("project attribute not specified.");
        }
        final String resourceMaprefUri = rb.getMaprefUri();
        if (null == resourceMaprefUri || "".equals(resourceMaprefUri)) {
            throw new ParameterException("maprefUri attribute not set.");
        }

        logger.error("ReferenceStore.go(): newReference: " + rb);

        /**
         * Get the referring instance
         */
        final Bean entityBean = Access.getInstance(resourceMaprefUri, project, new Bean(), false);
        final AssemblyEntity assembly;
        final ResourceEntity re = entityBean.getResourceEntity();
        if (re.isAssembly()) {
            assembly = (AssemblyEntity) re;
        } else {
            throw new ParameterException(getContext().getResourceName() + " object is not a subtype of Assembly");
        }
        // Watch out for reflixive references
        if (assembly.getResourceName().equals(rb.getResourceName())
            && assembly.getResourceType().equals(rb.getResourceType())
            && assembly.getProject().equals(rb.getFrameworkProject())) {
            throw new ParameterException("Circular references are not permitted.");
        }

        if (null == rb.getReferenceMaprefUri() || "".equals(rb.getReferenceMaprefUri())) {
            // it's a new one so add it
            logger.debug("addReference: " + rb);
            Access.addReference(rb, assembly, getContext().getUserName(), "Added reference to  "
                                                                          + assembly.getResourceName()
                                                                          + ": " + rb.getName());
            logger.error("ReferenceStore.go(): new ReferenceBean added. mapref-uri: " + rb.getMaprefUri());
            // store the addition to the referring assembly
            //assembly.setAuthor(rb.getAuthor());
            //assembly.setComment();
            //Access.store(assembly);
        } else {
            // it's an existing one so update it
            logger.error("ReferenceStore.go(): updating an existing ReferenceBean");
            Access.updateReference(rb, getContext().getUserName(), "Updated reference: " + rb.getName());
        }


        /**
         * Return the finished bean.
         */
        final ProcessResult result = new ProcessResultBase(entityBean);
        result.setData(entityBean);
        result.setName("instanceForm");
        result.setScope("request");

        return result;
    }
}
