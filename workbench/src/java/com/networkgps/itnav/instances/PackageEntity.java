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

//
// $Id: PackageEntity.java 9967 2010-05-13 03:53:23Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.InstanceRef;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.entity.EntityFacility;
import org.opendepo.services.entity.EntityManager;
import org.opendepo.services.entity.EntityManagerException;

import java.util.*;

import com.networkgps.itnav.colony.wrap.IResourceEnt;
import com.networkgps.itnav.colony.wrap.PackageEntImpl;


/**
 * PackageEntity
 *
 * @author Alex Honor
 * @version $Revision: 9967 $ $Date: 2010-05-13 05:53:23 +0200 (Thu, 13 May 2010) $
 */
public class PackageEntity extends AssemblyEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(PackageEntity.class.getName());

    public  static final String ORDERNAME = "Package";
    private String orderName = ORDERNAME;


    /**
     * Constructor
     *
     * @param maprefUri
     *
     * @since			JDK1.3
     */

    public PackageEntity(String maprefUri) {
        super(maprefUri);
        setResourceOrder(getOrderName());
    }

    private String packageFilename = "";

    public String getPackageFilename() {
        return this.packageFilename;
    }

    public void setPackageFilename(String date) {
        this.packageFilename = date;
    }

    private Collection packageFilenameDefaultsCollection = null;

    public Collection getPackageFilenameDefaultsCollection() {
        return this.packageFilenameDefaultsCollection;
    }

    public void setPackageFilenameDefaultsCollection(Collection c) {
        this.packageFilenameDefaultsCollection = c;
    }

    private boolean packageFilenameEnforceConstrainedValues = false;

    public boolean getPackageFilenameEnforceConstrainedValues() {
        return this.packageFilenameEnforceConstrainedValues;
    }

    private void setPackageFilenameEnforceConstrainedValues(boolean b) {
        this.packageFilenameEnforceConstrainedValues = b;
    }

   private String packageFiletype = "";

    public String getPackageFiletype() {
        return packageFiletype;
    }

    public void setPackageFiletype(final String type) {
        packageFiletype = type;
    }

    private Collection packageFiletypeDefaultsCollection = null;

    public Collection getPackageFiletypeDefaultsCollection() {
        return packageFiletypeDefaultsCollection;
    }

    public void setPackageFiletypeDefaultsCollection(final Collection c) {
        packageFiletypeDefaultsCollection = c;
    }

    private boolean packageFiletypeEnforceConstrainedValues;

    public boolean getPackageFiletypeEnforceConstrainedValues() {
        return packageFiletypeEnforceConstrainedValues;
    }

    private void setPackageFiletypeEnforceConstrainedValues(final boolean b) {
        packageFiletypeEnforceConstrainedValues = b;
    }

    private String packageBase = "";

    public String getPackageBase() {
        return this.packageBase;
    }

    public void setPackageBase(String date) {
        this.packageBase = date;
    }

    private Collection packageBaseDefaultsCollection = null;

    public Collection getPackageBaseDefaultsCollection() {
        return this.packageBaseDefaultsCollection;
    }

    public void setPackageBaseDefaultsCollection(Collection c) {
        this.packageBaseDefaultsCollection = c;
    }

    private boolean packageBaseEnforceConstrainedValues = false;

    public boolean getPackageBaseEnforceConstrainedValues() {
        return this.packageBaseEnforceConstrainedValues;
    }

    private void setPackageBaseEnforceConstrainedValues(boolean b) {
        this.packageBaseEnforceConstrainedValues = b;
    }

    private String packageVersion = "";

    public String getPackageVersion() {
        return this.packageVersion;
    }

    public void setPackageVersion(String date) {
        this.packageVersion = date;
    }

    private Collection packageVersionDefaultsCollection = null;

    public Collection getPackageVersionDefaultsCollection() {
        return this.packageVersionDefaultsCollection;
    }

    public void setPackageVersionDefaultsCollection(Collection c) {
        this.packageVersionDefaultsCollection = c;
    }

    private boolean packageVersionEnforceConstrainedValues = false;

    public boolean getPackageVersionEnforceConstrainedValues() {
        return this.packageVersionEnforceConstrainedValues;
    }

    private void setPackageVersionEnforceConstrainedValues(boolean b) {
        this.packageVersionEnforceConstrainedValues = b;
    }

    private String packageRelease = "";

    public String getPackageRelease() {
        return this.packageRelease;
    }

    public void setPackageRelease(String date) {
        this.packageRelease = date;
    }

    private Collection packageReleaseDefaultsCollection = null;

    public Collection getPackageReleaseDefaultsCollection() {
        return this.packageReleaseDefaultsCollection;
    }

    public void setPackageReleaseDefaultsCollection(Collection c) {
        this.packageReleaseDefaultsCollection = c;
    }

    private boolean packageReleaseEnforceConstrainedValues = false;

    public boolean getPackageReleaseEnforceConstrainedValues() {
        return this.packageReleaseEnforceConstrainedValues;
    }

    private void setPackageReleaseEnforceConstrainedValues(boolean b) {
        this.packageReleaseEnforceConstrainedValues = b;
    }

    private String packageArch = "";

    public String getPackageArch() {
        return this.packageArch;
    }

    public void setPackageArch(String packageArch) {
        this.packageArch = packageArch;
    }

    private Collection packageArchDefaultsCollection = null;

    public Collection getPackageArchDefaultsCollection() {
        return this.packageArchDefaultsCollection;
    }

    public void setPackageArchDefaultsCollection(Collection c) {
        this.packageArchDefaultsCollection = c;
    }

    private boolean packageArchEnforceConstrainedValues = false;

    public boolean getPackageArchEnforceConstrainedValues() {
        return this.packageArchEnforceConstrainedValues;
    }

    private void setPackageArchEnforceConstrainedValues(boolean b) {
        this.packageArchEnforceConstrainedValues = b;
    }

    private String packageBuildtime = "";

    public String getPackageBuildtime() {
        return this.packageBuildtime;
    }

    public void setPackageBuildtime(String packageBuildtime) {
        this.packageBuildtime = packageBuildtime;
    }

    private Collection packageBuildtimeDefaultsCollection = null;

    public Collection getPackageBuildtimeDefaultsCollection() {
        return this.packageBuildtimeDefaultsCollection;
    }

    public void setPackageBuildtimeDefaultsCollection(Collection c) {
        this.packageBuildtimeDefaultsCollection = c;
    }

    private boolean packageBuildtimeEnforceConstrainedValues = false;

    public boolean getPackageBuildtimeEnforceConstrainedValues() {
        return this.packageBuildtimeEnforceConstrainedValues;
    }

    private void setPackageBuildtimeEnforceConstrainedValues(boolean b) {
        this.packageBuildtimeEnforceConstrainedValues = b;
    }

    private String packageVendor = "";

    public String getPackageVendor() {
        return this.packageVendor;
    }

    public void setPackageVendor(String packageVendor) {
        this.packageVendor = packageVendor;
    }

    private Collection packageVendorDefaultsCollection = null;

    public Collection getPackageVendorDefaultsCollection() {
        return this.packageVendorDefaultsCollection;
    }

    public void setPackageVendorDefaultsCollection(Collection c) {
        this.packageVendorDefaultsCollection = c;
    }

    private boolean packageVendorEnforceConstrainedValues = false;

    public boolean getPackageVendorEnforceConstrainedValues() {
        return this.packageVendorEnforceConstrainedValues;
    }

    private void setPackageVendorEnforceConstrainedValues(boolean b) {
        this.packageVendorEnforceConstrainedValues = b;
    }


    private boolean restart = false;

    public boolean getPackageRestart() {
        return this.restart;
    }

    public void setPackageRestart(boolean b) {
        this.restart = b;
    }

    private String packageInstallRoot = "";

     public String getPackageInstallRoot() {
         return packageInstallRoot;
     }

     public void setPackageInstallRoot(final String dirname) {
         packageInstallRoot = dirname;
     }

     private Collection packageInstallRootDefaultsCollection;

     public Collection getPackageInstallRootDefaultsCollection() {
         return packageInstallRootDefaultsCollection;
     }

     public void setPackageInstallRootDefaultsCollection(final Collection c) {
         packageInstallRootDefaultsCollection = c;
     }

     private boolean packageInstallRootEnforceConstrainedValues;

     public boolean getPackageInstallRootEnforceConstrainedValues() {
         return packageInstallRootEnforceConstrainedValues;
     }

     private void setPackageInstallRootEnforceConstrainedValues(final boolean b) {
         packageInstallRootEnforceConstrainedValues = b;
     }

    private String packageRepoURL;
    private Collection packageRepoURLDefaultsCollection;
    private boolean packageRepoURLEnforceConstrainedValues;


    private String packageReleaseTag = "";

    public String getPackageReleaseTag() {
        return packageReleaseTag;
    }

    public void setPackageReleaseTag(final String tag) {
        packageReleaseTag = tag;
    }

    private Collection packageReleaseTagDefaultsCollection;

    public Collection getPackageReleaseTagDefaultsCollection() {
        return packageReleaseTagDefaultsCollection;
    }

    public void setPackageReleaseTagDefaultsCollection(final Collection c) {
        packageReleaseTagDefaultsCollection = c;
    }

    private boolean packageReleaseTagEnforceConstrainedValues;

    public boolean getPackageReleaseTagEnforceConstrainedValues() {
        return packageReleaseTagEnforceConstrainedValues;
    }

    private void setPackageReleaseTagEnforceConstrainedValues(final boolean b) {
        packageReleaseTagEnforceConstrainedValues = b;
    }

    private String packageInstallRank = "";

     public String getPackageInstallRank() {
         return packageInstallRank;
     }

     public void setPackageInstallRank(final String rank) {
         packageInstallRank = rank;
     }

     private Collection packageInstallRankDefaultsCollection;

     public Collection getPackageInstallRankDefaultsCollection() {
         return packageInstallRankDefaultsCollection;
     }

     public void setPackageInstallRankDefaultsCollection(final Collection c) {
         packageInstallRankDefaultsCollection = c;
     }

     private boolean packageInstallRankEnforceConstrainedValues;

     public boolean getPackageInstallRankEnforceConstrainedValues() {
         return packageInstallRankEnforceConstrainedValues;
     }

     private void setPackageInstallRankEnforceConstrainedValues(final boolean b) {
         packageInstallRankEnforceConstrainedValues = b;
     }

    private boolean packageRepoFileExists = false;
    private boolean packageRepoURLValid = false;

    private boolean packageDeleteRepoUrlSet = false;

    public boolean getPackageDeleteRepoUrlSet() {
        return packageDeleteRepoUrlSet;
    }

    public void setPackageDeleteRepoUrlSet(final boolean b) {
        packageDeleteRepoUrlSet = b;
        System.out.println("DEBUG setPackageDeleteRepoUrlSet="+b);
    }

    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateBasicProperties(ExtMap map) throws ResourceException {
        super.populateBasicProperties(map);


        for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

            HashMap hashMap = (HashMap) iter.next();

            String pred = (String) hashMap.get("predicate");
            String literal = (String) hashMap.get("label");
            logger.debug("populateProperties() " + pred + ": " + literal);

            if (pred.equals(Types.package_filename.getURI())) {
                setPackageFilename(literal);
            }
            if (pred.equals(Types.package_filetype.getURI())) {
                setPackageFiletype(literal);
            }
            if (pred.equals(Types.package_base.getURI())) {
                setPackageBase(literal);
            }
            if (pred.equals(Types.package_version.getURI())) {
                setPackageVersion(literal);
            }
            if (pred.equals(Types.package_release.getURI())) {
                setPackageRelease(literal);
            }
            if (pred.equals(Types.package_arch.getURI())) {
                setPackageArch(literal);
            }
            if (pred.equals(Types.package_buildtime.getURI())) {
                setPackageBuildtime(literal);
            }
            if (pred.equals(Types.package_vendor.getURI())) {
                setPackageVendor(literal);
            }
            if (pred.equals(Types.package_restart.getURI())) {
                if (null != literal && literal.equals("true")) {
                    setPackageRestart(true);
                }
            }
           if (pred.equals(Types.package_install_root.getURI())) {
                setPackageInstallRoot(literal);
            }
            if (pred.equals(Types.package_repo_url.getURI())) {
                setPackageRepoURL(literal);
            }
            if (pred.equals(Types.package_release_tag.getURI())) {
                setPackageReleaseTag(literal);
            }
            if (pred.equals(Types.package_install_rank.getURI())) {
                setPackageInstallRank(literal);
            }

        }

    }


    public void store(ExtMap map) throws ResourceException {
        checkMaprefUri();
        String errmsg = "Failed storing object: " + getResourceName() + "["+getResourceType()+"]. Reason: ";
        try {
            EntityManager em = EntityFacility.getInstance(map);
            if (null == getMaprefUri() || !map.instanceExists(this)) {
                InstanceRef ir = em.create(this);
                setMaprefUri(ir.getMaprefUri());
            } else {
                em.store(this);
            }
        } catch (DepoException e) {
            throw new ResourceException(errmsg+e.getMessage(), e);
        } catch (EntityManagerException e) {
            throw new ResourceException(errmsg+e.getMessage(), e);
        }
    }


    public IResourceEnt toResourceEnt() {
        logger.debug("Converting to IPackageEnt object");
        PackageEntImpl ent = new PackageEntImpl();
        super.populateResourceEnt(ent);
        super.populateAssemblyEnt(ent);

        //package details
        ent.setPackageArch(getPackageArch());
        ent.setPackageBase(getPackageBase());
        ent.setPackageBuildtime(getPackageBuildtime());
        ent.setPackageFilename(getPackageFilename());
        ent.setPackageFiletype(getPackageFiletype());
        ent.setPackageInstallRank(getPackageInstallRank());
        ent.setPackageInstallRoot(getPackageInstallRoot());
        ent.setPackageReleaseTag(getPackageReleaseTag());
        ent.setPackageRepoURL(getPackageRepoURL());
        ent.setPackageRestart(getPackageRestart());
        ent.setPackageVendor(getPackageVendor());
        ent.setPackageVersion(getPackageVersion());
        return ent;
    }
    public void initializeFromDefaults(ExtMap map) throws ResourceException {
        super.initializeFromDefaults(map);
        ClassEntity ce = new ClassEntity(map.getTypeURI(getResourceType()));
        ce.setProject(getProject());
        ce.load(map);
        ce.setPropertiesMap(map);
        java.util.Map propMap = ce.getPropertiesMap();
        Set keys = propMap.keySet();
        for (Iterator iter = keys.iterator(); iter.hasNext();) {
            String propMapref = (String) iter.next();
            logger.debug("initializeFromDefaults() processing prop: "
                         + propMapref);
            PropertyEntity pe = (PropertyEntity) propMap.get(propMapref);
            
            // Own props            
            if (propMapref.equals(Types.package_filename.getURI())) {
                setPackageFilename(pe.getDefaultStringValue());
                setPackageFilenameDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-filename: "
                             + pe.getDefaultStringValue());
                setPackageFilenameEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_filetype.getURI())) {
                setPackageFiletype(pe.getDefaultStringValue());
                setPackageFiletypeDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-filetype: "
                             + pe.getDefaultStringValue());
                setPackageFiletypeEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_base.getURI())) {
                setPackageBase(pe.getDefaultStringValue());
                setPackageBaseDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-base: "
                             + pe.getDefaultStringValue());
                setPackageBaseEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_version.getURI())) {
                setPackageVersion(pe.getDefaultStringValue());
                setPackageVersionDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-version: "
                             + pe.getDefaultStringValue());
                setPackageVersionEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_release.getURI())) {
                setPackageRelease(pe.getDefaultStringValue());
                setPackageReleaseDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-release: "
                             + pe.getDefaultStringValue());
                setPackageReleaseEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_arch.getURI())) {
                setPackageArch(pe.getDefaultStringValue());
                setPackageArchDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-arch: "
                             + pe.getDefaultStringValue());
                setPackageArchEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_buildtime.getURI())) {
                setPackageBuildtime(pe.getDefaultStringValue());
                setPackageBuildtimeDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-buildtime: "
                             + pe.getDefaultStringValue());
                setPackageBuildtimeEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_vendor.getURI())) {
                setPackageVendor(pe.getDefaultStringValue());
                setPackageVendorDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package-vendor: "
                             + pe.getDefaultStringValue());
                setPackageVendorEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
           if (propMapref.equals(Types.package_install_root.getURI())) {
                setPackageInstallRoot(pe.getDefaultStringValue());
                setPackageInstallRootDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package_install_root: "
                             + pe.getDefaultStringValue());
                setPackageInstallRootEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_repo_url.getURI())) {
                setPackageRepoURL(pe.getDefaultStringValue());
                setPackageRepoURLDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package_repo_url: "
                             + pe.getDefaultStringValue());
                setPackageRepoURLEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.package_release_tag.getURI())) {
                setPackageReleaseTag(pe.getDefaultStringValue());
                setPackageReleaseTagDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package_release_tag: "
                        + pe.getDefaultStringValue());
                setPackageReleaseTagEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
           if (propMapref.equals(Types.package_install_rank.getURI())) {
                setPackageInstallRank(pe.getDefaultStringValue());
                setPackageInstallRankDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for package_install_rank: "
                        + pe.getDefaultStringValue());
                setPackageInstallRankEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
        }
    }

    public String getPackageRepoURL() {
        return packageRepoURL;
    }

    public void setPackageRepoURL(String packageRepoURL) {
        this.packageRepoURL = packageRepoURL;
    }

    public Collection getPackageRepoURLDefaultsCollection() {
        return packageRepoURLDefaultsCollection;
    }

    public void setPackageRepoURLDefaultsCollection(Collection packageRepoURLDefaultsCollection) {
        this.packageRepoURLDefaultsCollection = packageRepoURLDefaultsCollection;
    }

    public boolean isPackageRepoURLEnforceConstrainedValues() {
        return packageRepoURLEnforceConstrainedValues;
    }

    public void setPackageRepoURLEnforceConstrainedValues(boolean packageRepoURLEnforceConstrainedValues) {
        this.packageRepoURLEnforceConstrainedValues = packageRepoURLEnforceConstrainedValues;
    }

    public String getOrderName() {
        return orderName;
    }

    public boolean isDeployment() {
        return true;
    }

    public boolean isPackageRepoFileExists() {
        return packageRepoFileExists;
    }

    public void setPackageRepoFileExists(boolean packageRepoFileExists) {
        this.packageRepoFileExists = packageRepoFileExists;
    }

    public boolean isPackageRepoURLValid() {
        return packageRepoURLValid;
    }

    public void setPackageRepoURLValid(boolean packageRepoURLValid) {
        this.packageRepoURLValid = packageRepoURLValid;
    }

    public String toString() {
        return "PackageEntity[" +
               "mapref-uri: " + getMaprefUri() +
                ", name: " + getResourceName() +
                ", type: " + getResourceType() +
               ", desc: " + getDescription() +
               "]"

            ;
    }
}

