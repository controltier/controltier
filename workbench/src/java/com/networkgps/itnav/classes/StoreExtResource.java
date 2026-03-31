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
 * StoreExtResource.java
 * 
 * User: greg
 * Created: Oct 25, 2004 10:22:43 AM
 * $Id: StoreExtResource.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;
import org.opendepo.utils.DepoPath;


/**
 * input: project, resourceType, moduleBean.extResourcesPath, moduleBean.extResourceContent
 * StoreExtResource stores file contents on the DAV share.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class StoreExtResource extends Bean {
    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        getModuleBean().setModuleName(getResourceType());

        if (null == getModuleBean().getExtResourcesPath() || "".equals(getModuleBean().getExtResourcesPath().trim())) {
            throw new ResourceException("extResourcesPath was missing or empty");
        }
        if (null == getModuleBean().getExtResourceContent()) {
            throw new ResourceException("extResourceContent was missing or empty");
        }
        com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(getProject(), getContext().getUserName(), "Modified file: " + getModuleBean().getExtResourcesPath());
        boolean handler = a.isModuleCommandHandler(getModuleBean());
        if (!(a.isHistoryLocked(getModuleBean()) && handler)) {
            String absPath = a.moduleRelativePathToAbsolute(getModuleBean(), getModuleBean().getExtResourcesPath());
            com.networkgps.itnav.generate.Access.storeFile(DepoPath.getDirName(absPath),
                                                           DepoPath.getBaseName(absPath),
                                                           getModuleBean().getExtResourceContent(),
                                                           getProject(),
                                                           handler);
            a.checkStoredCommandHandler(getModuleBean(), getModuleBean().getExtResourcesPath());

            addToRequest("RES_CONTENT", getModuleBean().getExtResourceContent());
            addToRequest("moduleForm", getModuleBean());
            addToRequest("RES_CONTENT_EDIT", Boolean.TRUE);
            addColonyResponse(Boolean.TRUE, "Resource stored");
        } else {
            addToRequest("RES_CONTENT", getModuleBean().getExtResourceContent());
            addToRequest("moduleForm", getModuleBean());
            addToRequest("RES_CONTENT_EDIT", Boolean.TRUE);
            addToRequest("RES_CONTENT_EDIT_MESSAGE", "Resource not stored: Module is Locked and handlers cannot be modified");
            addColonyResponse(Boolean.FALSE, "Resource not stored: Module is Locked and handlers cannot be modified");
        }
        final String MODULES_URI = a.getModulesDavUriBase(getModuleBean());
        addToRequest("DAV_URI_BASE", MODULES_URI);
        return null;
    }
}
