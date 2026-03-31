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
 * UpdateModule.java
 * 
 * User: greg
 * Created: Aug 16, 2004 10:22:16 AM
 * $Id: UpdateModule.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;





/**
 * UpdateModule is a process bean to update a module definition.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class UpdateModule extends Bean {
    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();

        String project = getProject();
        String uri = getMaprefUri();
        getModuleBean().setModuleName(getResourceType());

        com.networkgps.mbuilder.Access access = new com.networkgps.mbuilder.Access(getProject(),
                                                                                   getContext().getUserName(),
                                                                                   getModuleBean().getHistoryComment());


        //set selectedSuperModulesUris to null so that the supermodules are not modified.
        getModuleBean().setSelectedSuperModulesUris(null);

        com.networkgps.mbuilder.Bean res = access.updateModule(getModuleBean());
        getContext().updateContext(getProject(), getResourceType());

        Bean clsbean = Access.getCls(this);

        addToRequest("moduleForm", clsbean.getModuleBean());
        addToRequest("clsForm", clsbean);
        return null;
    }

}
