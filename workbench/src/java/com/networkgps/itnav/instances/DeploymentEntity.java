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
// $Id: DeploymentEntity.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.Cls;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.InstanceRef;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.entity.EntityFacility;
import org.opendepo.services.entity.EntityManager;
import org.opendepo.services.entity.EntityManagerException;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;

import com.networkgps.itnav.colony.wrap.IResourceEnt;
import com.networkgps.itnav.colony.wrap.DeploymentEntImpl;


/**
 * DeploymentEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class DeploymentEntity extends AssemblyEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(DeploymentEntity.class.getName());

    public static final String ORDERNAME = "Deployment";
    private String orderName = ORDERNAME;


    /**
     * Constructor
     *
     * @param maprefUri
     *
     * @since			JDK1.3
     */

    public DeploymentEntity(String maprefUri) {
        super(maprefUri);
        setResourceOrder(getOrderName());
    }

    private String basedir = "";

    public String getBasedir() {
        return this.basedir;
    }

    public void setBasedir(String date) {
        this.basedir = date;
    }

    private Collection basedirDefaultsCollection = null;

    public Collection getBasedirDefaultsCollection() {
        return this.basedirDefaultsCollection;
    }

    public void setBasedirDefaultsCollection(Collection c) {
        this.basedirDefaultsCollection = c;
    }

    private boolean basedirEnforceConstrainedValues = false;

    public boolean getBasedirEnforceConstrainedValues() {
        return this.basedirEnforceConstrainedValues;
    }

    private void setBasedirEnforceConstrainedValues(boolean b) {
        this.basedirEnforceConstrainedValues = b;
    }

    private String installRoot = "";

    public String getInstallRoot() {
        return this.installRoot;
    }

    public void setInstallRoot(String dir) {
        this.installRoot = dir;
    }

    private Collection installdirDefaultsCollection = null;

    public Collection getInstallRootDefaultsCollection() {
        return this.installdirDefaultsCollection;
    }

    public void setInstallRootDefaultsCollection(Collection c) {
        this.installdirDefaultsCollection = c;
    }

    private boolean installdirEnforceConstrainedValues = false;

    public boolean getInstallRootEnforceConstrainedValues() {
        return this.installdirEnforceConstrainedValues;
    }

    private void setInstallRootEnforceConstrainedValues(boolean b) {
        this.installdirEnforceConstrainedValues = b;
    }

    public String getStartupRank() {
        return startupRank;
    }

    public void setStartupRank(final String startupRank) {
        this.startupRank = startupRank;
    }

    private String startupRank;

    private boolean managesDeployments;

    public boolean getManagesDeployments() {
        return managesDeployments;
    }

    public void setManagesDeployments(final boolean b) {
        managesDeployments = b;
    }

    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateBasicProperties(ExtMap map) throws ResourceException {
        super.populateBasicProperties(map);
        logger.debug(this.getClass().getName() + ": populateBasicProperties for URI: " + getMaprefUri());

        Vector rv = new Vector();
        try {
            Cls cls = map.getCls(map.getTypeURI(getResourceType()));

            for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

                HashMap hashMap = (HashMap) iter.next();

                String pred = (String) hashMap.get("predicate");
                String literal = (String) hashMap.get("label");
                logger.debug("populateProperties() " + pred + ": " + literal);

                if (pred.equals(Types.deployment_basedir.getURI())) {
                    setBasedir(literal);
                    PropertyEntity pe = new PropertyEntity(Types.deployment_basedir.getURI(),
                                                           cls, getProject());
                    pe.load(map);
                    setBasedirDefaultsCollection(pe.getAllowedValuesCollection());
                    setBasedirEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                }
                if (pred.equals(Types.deployment_install_root.getURI())) {
                    setInstallRoot(literal);
                    PropertyEntity pe = new PropertyEntity(Types.deployment_install_root.getURI(),
                                                           cls, getProject());
                    pe.load(map);
                    setInstallRootDefaultsCollection(pe.getAllowedValuesCollection());
                    setInstallRootEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                }
                if (pred.equals(Types.deployment_startup_rank.getURI())) {
                    setStartupRank(literal);
                    PropertyEntity pe = new PropertyEntity(Types.deployment_startup_rank.getURI(),
                                                           cls, getProject());
                    pe.load(map);
                    setStartupRankDefaultsCollection(pe.getAllowedValuesCollection());
                    setStartupRankEnforceConstrainedValues(pe.isEnforceConstrainedValues());
                }
                if (pred.equals(Types.deployment_runlevel.getURI())) {
                    setRunlevel(literal);
                    PropertyEntity pe = new PropertyEntity(Types.deployment_runlevel.getURI(),
                                                           cls, getProject());
                    pe.load(map);
                    setRunlevelDefaultsCollection(pe.getAllowedValuesCollection());
                    setRunlevelEnforceConstrainedValues(pe.isEnforceConstrainedValues());
                }
               if (pred.equals(Types.manages_deployments.getURI())) {
                   setManagesDeployments(Boolean.parseBoolean(literal));
                }

            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }

    /*
    * Retrieve the properties collection and iterate over each item
    * setting member attributes from the map data. This method should
    * be overridden by subclasses to add their own specific data.
    */
    protected void populateProperties(ExtMap map) throws ResourceException {
        super.populateProperties(map);
        logger.debug(this.getClass().getName() + ": populateProperties for URI: " + getMaprefUri());



    }

    private boolean startupRankEnforceConstrainedValues;

    public void setStartupRankEnforceConstrainedValues(final boolean enforceConstrainedBool) {
        startupRankEnforceConstrainedValues = enforceConstrainedBool;
    }

    public boolean getStartupRankEnforceConstrainedValues() {
        return startupRankEnforceConstrainedValues;
    }

    private Collection startupRankDefaultsCollection;

    public void setStartupRankDefaultsCollection(final Collection allowedValuesCollection) {
        startupRankDefaultsCollection = allowedValuesCollection;
    }

    public Collection getStartupRankDefaultsCollection() {
        return startupRankDefaultsCollection;
    }

    private String runlevel;
    private boolean runlevelEnforceConstrainedValues;
    private Collection runlevelDefaultsCollection;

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
        logger.debug("Converting to INodeEnt object");
        DeploymentEntImpl ent = new DeploymentEntImpl();
        super.populateResourceEnt(ent);
        super.populateAssemblyEnt(ent);
        ent.setBasedir(getBasedir());
        ent.setInstallRoot(getInstallRoot());
        ent.setStartupRank(getStartupRank());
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
            if (propMapref.equals(Types.deployment_basedir.getURI())) {
                setBasedir(pe.getDefaultStringValue());
                setBasedirDefaultsCollection(pe.getAllowedValuesCollection());
                setBasedirEnforceConstrainedValues(pe.isEnforceConstrainedValues());
                
                logger.debug("Set default value for deployment-basedir: "
                             + pe.getDefaultStringValue());
            }
            if (propMapref.equals(Types.deployment_install_root.getURI())) {
                setInstallRoot(pe.getDefaultStringValue());
                setInstallRootDefaultsCollection(pe.getAllowedValuesCollection());
                setInstallRootEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                logger.debug("Set default value for deployment-install-root: "
                             + pe.getDefaultStringValue());
            }
            if (propMapref.equals(Types.deployment_startup_rank.getURI())) {
                setStartupRank(pe.getDefaultStringValue());
                setStartupRankDefaultsCollection(pe.getAllowedValuesCollection());
                setStartupRankEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                logger.debug("Set default value for deployment-startupRank: "
                             + pe.getDefaultStringValue());
            }
            if (propMapref.equals(Types.deployment_runlevel.getURI())) {
                setRunlevel(pe.getDefaultStringValue());
                setRunlevelDefaultsCollection(pe.getAllowedValuesCollection());
                setRunlevelEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                logger.debug("Set default value for deployment-runlevel: "
                             + pe.getDefaultStringValue());
            }
        }
    }

    public String getOrderName() {
        return orderName;
    }

    public String getRunlevel() {
        return runlevel;
    }

    public void setRunlevel(String runlevel) {
        this.runlevel = runlevel;
    }

    public boolean isRunlevelEnforceConstrainedValues() {
        return runlevelEnforceConstrainedValues;
    }

    public void setRunlevelEnforceConstrainedValues(boolean runlevelEnforceConstrainedValues) {
        this.runlevelEnforceConstrainedValues = runlevelEnforceConstrainedValues;
    }

    public Collection getRunlevelDefaultsCollection() {
        return runlevelDefaultsCollection;
    }

    public void setRunlevelDefaultsCollection(Collection runlevelDefaultsCollection) {
        this.runlevelDefaultsCollection = runlevelDefaultsCollection;
    }

    /**
     * Boolean to tell if it is a Deployment based object
     * @return true if it is a Deployment subtype. false otherwise
     */
    public boolean isDeployment() {
        return true;
    }
}

