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

/*
 * NodeCreateInput.java
 * 
 * User: greg
 * Created: Oct 13, 2005 1:08:08 PM
 * $Id: ObjectCreateInput.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.ops;

import java.util.Collection;


/**
 * Prepares the input to a form for a new entity of a type specified by the resourceType property.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class ObjectCreateInput extends Bean{
    public Object go() throws Exception {
        validProject();
        validResourceType();
        String resourceType = getResourceType();
        com.networkgps.itnav.instances.Bean bean = new com.networkgps.itnav.instances.Bean();
        bean.setFrameworkProject(getProject());
        bean.setResourceType(resourceType);


        com.networkgps.itnav.instances.Bean entity =
            com.networkgps.itnav.instances.Access.createResourceEntity(null,
                                                                       resourceType,
                                                                       getProject(),
                                                                       bean,
                                                                       false);
        if (null == entity.getResourceEntity().getResourceName()
            || "".equals(entity.getResourceEntity().getResourceName())) {
            entity.getResourceEntity().setResourceName("a" + resourceType + "Instance");
            if (null != entity.getNodeEntity()) {
                entity.getNodeEntity().setResourceName("aNode");
                entity.getNodeEntity().setHostname("aNode");
            }
        }
        if (!isBlankOrNull(getDispatchForward())) {
            entity.setDispatchForward(getDispatchForward());
        }

        Collection subtypes = com.networkgps.itnav.classes.Access.getSubclasses(resourceType, getProject());
        addToRequest("SUBTYPES_COL", subtypes);
        addToRequest("instanceForm", entity);
        addToRequest("clsForm", entity.getClassEntity());

        return null;
    }
}
