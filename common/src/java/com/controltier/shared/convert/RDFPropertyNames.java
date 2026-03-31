/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* RDFPropertyNames.java
* 
* User: greg
* Created: Oct 15, 2008 10:39:08 AM
* $Id$
*/
package com.controltier.shared.convert;

import org.opendepo.depo.map.vocabulary.Types;

import java.util.*;

import com.hp.hpl.jena.rdf.model.Property;

/**
 * RDFPropertyNames provides a mapping from rdf property name to URI
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class RDFPropertyNames {
    private final static HashMap propertyNames = new HashMap();
    private final static Property[] properties=new Property[]{
            //Deployment
            Types.deployment_basedir,
            Types.deployment_install_root,
            Types.deployment_startup_rank,
            Types.manages_deployments,

            //Node
            Types.ctl_base,
            Types.ctl_home,
            Types.ctl_username,
            Types.ctl_password,
            Types.os_family,
            Types.os_name,
            Types.os_arch,
            Types.os_version,
            Types.hostname,

            //Package
            Types.package_filename,
            Types.package_filetype,
            Types.package_base,
            Types.package_version,
            Types.package_release,
            Types.package_arch,
            Types.package_buildtime,
            Types.package_vendor,
            Types.package_restart,
            Types.package_install_root,
            Types.package_repo_url,
            Types.package_release_tag,
            Types.package_install_rank,

            //Setting
            Types.settingValue,
            Types.settingType,
    };
    static {
        for (int i = 0; i < properties.length ; i++) {
            Property property = properties[i];
            propertyNames.put(property.getLocalName(), property.getURI());
        }
    }

    /**
     * Return a map of java property names to RDF property URIs.
     *
     * @return
     */
    public static Map getPropertyNamesMap() {
        return new HashMap(propertyNames);
    }

}
