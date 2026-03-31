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
 * EditExtResource.java
 * 
 * User: greg
 * Created: Oct 25, 2004 10:38:43 AM
 * $Id: EditExtResource.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;




/**
 * input: project, resourceType, moduleBean.extResourcesPath
 * EditExtResource sets the RES_CONTENT_EDIT request bean to either Boolean.TRUE or Boolean.FALSE, depending on whether the resource can be modified.
 * 
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class EditExtResource extends Bean {
    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        getModuleBean().setModuleName(getResourceType());

        com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(getFrameworkProject());
        if (null != getModuleBean().getExtResourcesPath() && a.isHistoryLocked(getModuleBean())
            && a.isModuleCommandHandler(getModuleBean())) {

            addToRequest("RES_CONTENT_EDIT", Boolean.FALSE);
            addToRequest("RES_CONTENT_EDIT_MESSAGE", "Module version history is locked: cannot modify handler");
        } else {
            addToRequest("RES_CONTENT_EDIT", Boolean.TRUE);
        }
        return null;
    }
}
