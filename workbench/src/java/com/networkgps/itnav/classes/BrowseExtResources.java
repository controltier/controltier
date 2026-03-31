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
 * BrowseExtResources.java
 * 
 * User: greg
 * Created: Oct 21, 2004 1:50:19 PM
 * $Id: BrowseExtResources.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;



import org.opendepo.services.dav.DAVFacility;

import java.util.HashMap;


/**
 * input: project, resourceType, moduleBean.extResourcesPath.
 * BrowseExtResources sets these request beans:
 *  DIR_LIST - a Collection of StoredResource objects listing the contents of the extResourcesPath on the DAV
 * moduleForm - the bean for the module
 * RES_COMMENTS - a Map of filename to comment for resources
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class BrowseExtResources extends Bean {
    public static HashMap resourcesComments = new HashMap();

    static {
        resourcesComments.put("/commands", "Contains command handlers for the module");
        resourcesComments.put("/templates", "Any templates for use by handlers");
        resourcesComments.put("/bin", "Any scripts/binaries for use by handlers");
        resourcesComments.put("/module__rdf", "RDF data for the command module");
        resourcesComments.put("/module__properties", "Properties data for the module");
        resourcesComments.put("/commands__properties", "Properties data for the commands");
        resourcesComments.put("/type__rdf", "RDF data for the type");
        resourcesComments.put("/history__rdf", "RDF data for module changes");
    }

    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        getModuleBean().setModuleName(getResourceType());
        com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(getFrameworkProject());
        if (getModuleBean().getExtResourcesPath() == null) {
            getModuleBean().setExtResourcesPath("");
        }
        addToRequest("DIR_LIST", a.listExternalResources(getModuleBean(), getModuleBean().getExtResourcesPath()));
        getModuleBean().setExtResourcesPath(a.correctResourcePath(getModuleBean(), getModuleBean().getExtResourcesPath()));
        addToRequest("moduleForm", getModuleBean());
        addToRequest("RES_COMMENTS", resourcesComments);
        final String MODULES_URI = a.getModulesDavUriBase(getModuleBean());
        addToRequest("DAV_URI_BASE",MODULES_URI);

        return null;
    }
}
