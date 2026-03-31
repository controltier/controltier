/*
 * PropertyNameConstants.java
 * 
 * User: greg
 * Created: Apr 12, 2006 2:37:57 PM
 * $Id: PropertyNameConstants.java 8453 2008-07-18 23:06:10Z gschueler $
 */
package com.networkgps.itnav.instances;


import org.opendepo.depo.map.vocabulary.Types;

import java.util.HashMap;
import java.util.Map;


/**
 * PropertyNameConstants maps the common java property names used in the forms and *Entity classes to the
 * RDF property URIs used in the data model.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8453 $
 */
public final class PropertyNameConstants {
    private final static HashMap propertyNames = new HashMap();
    static{
        //Deployment
        propertyNames.put("basedir", Types.deployment_basedir.getURI());
        propertyNames.put("installRoot", Types.deployment_install_root.getURI());        
        propertyNames.put("startupRank", Types.deployment_startup_rank.getURI());
        propertyNames.put("managesDeployments", Types.manages_deployments.getURI());

        //Node
        propertyNames.put("ctlBase", Types.ctl_base.getURI());
        propertyNames.put("ctlHome", Types.ctl_home.getURI());
        propertyNames.put("ctlUsername", Types.ctl_username.getURI());
        propertyNames.put("ctlPassword", Types.ctl_password.getURI());
        propertyNames.put("osFamily", Types.os_family.getURI());
        propertyNames.put("osName", Types.os_name.getURI());
        propertyNames.put("osArch", Types.os_arch.getURI());
        propertyNames.put("osVersion", Types.os_version.getURI());
        propertyNames.put("hostname", Types.hostname.getURI());

        //Package
        propertyNames.put("packageFilename", Types.package_filename.getURI());
        propertyNames.put("packageFiletype", Types.package_filetype.getURI());
        propertyNames.put("packageBase", Types.package_base.getURI());
        propertyNames.put("packageVersion", Types.package_version.getURI());
        propertyNames.put("packageRelease", Types.package_release.getURI());
        propertyNames.put("packageArch", Types.package_arch.getURI());
        propertyNames.put("packageBuildtime", Types.package_buildtime.getURI());
        propertyNames.put("packageVendor", Types.package_vendor.getURI());
        propertyNames.put("packageRestart", Types.package_restart.getURI());
        propertyNames.put("packageInstallRoot", Types.package_install_root.getURI());
        propertyNames.put("packageRepoURL", Types.package_repo_url.getURI());
        propertyNames.put("packageReleaseTag", Types.package_release_tag.getURI());
        propertyNames.put("packageInstallRank", Types.package_install_rank.getURI());

        //Setting
        propertyNames.put("settingValue", Types.settingValue.getURI());
        propertyNames.put("settingType", Types.settingType.getURI());
    }
    /**
     * Return a map of java property names to RDF property URIs.
     * @return
     */
    public static Map getPropertyNamesMap(){
        return new HashMap(propertyNames);
    }

}
