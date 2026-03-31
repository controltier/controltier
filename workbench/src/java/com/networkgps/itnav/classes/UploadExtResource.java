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
 * UploadExtResource.java
 * 
 * User: greg
 * Created: Oct 25, 2004 12:19:07 PM
 * $Id: UploadExtResource.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;


/**
 * input: project, resourceType, moduleBean.extResourcesPath, moduleBean.extResourceUploadFile
 * UploadExtResource stores file contents to the DAV share based on the uploaded file.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class UploadExtResource extends Bean {
    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        getModuleBean().setModuleName(getResourceType());

        getModuleBean().validExtResourcesPath();
        if (null == getModuleBean().getExtResourceUploadFile()) {
            throw new ResourceException("No file was uploaded");
        }
        com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(getProject());
        a.uploadResourceFile(getModuleBean(),
                             getModuleBean().getExtResourcesPath(),
                             getModuleBean().getExtResourceUploadFile());
        addToRequest("UPLOAD_SUCCESS", Boolean.TRUE);
        final String MODULES_URI = a.getModulesDavUriBase(getModuleBean());
        addToRequest("DAV_URI_BASE", MODULES_URI);
        return null;
    }
}
