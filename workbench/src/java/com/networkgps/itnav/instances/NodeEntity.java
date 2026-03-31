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
// $Id: NodeEntity.java 9744 2010-01-23 00:10:34Z gschueler $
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
import com.networkgps.itnav.colony.wrap.NodeEntImpl;


/**
 * NodeEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class NodeEntity extends AssemblyEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(NodeEntity.class.getName());

    public static final String ORDERNAME = "Node";

    private String orderName = ORDERNAME;


    /**
     * Constructor
     *
     * @param maprefUri
     *
     * @since			JDK1.3
     */

    public NodeEntity(String maprefUri) {
        super(maprefUri);
        setResourceOrder(getOrderName());
    }

    private String osFamily = "";

    public String getOsFamily() {return this.osFamily;}

    public void setOsFamily(String date) {this.osFamily = date;}

    private Collection osFamilyDefaultsCollection = null;

    public Collection getOsFamilyDefaultsCollection() {
        return this.osFamilyDefaultsCollection;
    }

    public void setOsFamilyDefaultsCollection(Collection c) {
        this.osFamilyDefaultsCollection = c;
    }

    private boolean osFamilyEnforceConstrainedValues = false;

    public boolean getOsFamilyEnforceConstrainedValues() {
        return this.osFamilyEnforceConstrainedValues;
    }

    private void setOsFamilyEnforceConstrainedValues(boolean b) {
        this.osFamilyEnforceConstrainedValues = b;
    }

    private String ctlBase = "";
    private String ctlHome = "";
    private String ctlUsername = "";
    private String ctlPassword = "";
    private String ctlPasswordVerify = "";
    private boolean ctlPasswordSet = false;
    private Collection ctlBaseDefaultsCollection = null;
    private Collection ctlHomeDefaultsCollection = null;
    private Collection ctlUsernameDefaultsCollection = null;
    private Collection ctlPasswordDefaultsCollection = null;
    private boolean ctlBaseEnforceConstrainedValues = false;
    private boolean ctlHomeEnforceConstrainedValues = false;
    private boolean ctlUsernameEnforceConstrainedValues = false;
    private boolean ctlPasswordEnforceConstrainedValues = false;

    private String osName = "";

    public String getOsName() {return this.osName;}

    public void setOsName(String date) {this.osName = date;}

    private Collection osNameDefaultsCollection = null;

    public Collection getOsNameDefaultsCollection() {
        return this.osNameDefaultsCollection;
    }

    public void setOsNameDefaultsCollection(Collection c) {
        this.osNameDefaultsCollection = c;
    }

    private boolean osNameEnforceConstrainedValues = false;

    public boolean getOsNameEnforceConstrainedValues() {
        return this.osNameEnforceConstrainedValues;
    }

    private void setOsNameEnforceConstrainedValues(boolean b) {
        this.osNameEnforceConstrainedValues = b;
    }


    private String osArch = "";

    public String getOsArch() {return this.osArch;}

    public void setOsArch(String date) {this.osArch = date;}

    private Collection osArchDefaultsCollection = null;

    public Collection getOsArchDefaultsCollection() {
        return this.osArchDefaultsCollection;
    }

    public void setOsArchDefaultsCollection(Collection c) {
        this.osArchDefaultsCollection = c;
    }

    private boolean osArchEnforceConstrainedValues = false;

    public boolean getOsArchEnforceConstrainedValues() {
        return this.osArchEnforceConstrainedValues;
    }

    private void setOsArchEnforceConstrainedValues(boolean b) {
        this.osArchEnforceConstrainedValues = b;
    }


    private String osVersion = "";

    public String getOsVersion() {return this.osVersion;}

    public void setOsVersion(String date) {this.osVersion = date;}

    private Collection osVersionDefaultsCollection = null;

    public Collection getOsVersionDefaultsCollection() {
        return this.osVersionDefaultsCollection;
    }

    public void setOsVersionDefaultsCollection(Collection c) {
        this.osVersionDefaultsCollection = c;
    }

    private boolean osVersionEnforceConstrainedValues = false;

    public boolean getOsVersionEnforceConstrainedValues() {
        return this.osVersionEnforceConstrainedValues;
    }

    private void setOsVersionEnforceConstrainedValues(boolean b) {
        this.osVersionEnforceConstrainedValues = b;
    }


    private String hostname = "";

    public String getHostname() {return this.hostname;}

    public void setHostname(String hostname) {this.hostname = hostname;}

    private Collection hostnameDefaultsCollection = null;

    public Collection getHostnameDefaultsCollection() {
        return this.hostnameDefaultsCollection;
    }

    public void setHostnameDefaultsCollection(Collection c) {
        this.hostnameDefaultsCollection = c;
    }

    private boolean hostnameEnforceConstrainedValues = false;

    public boolean getHostnameEnforceConstrainedValues() {
        return this.hostnameEnforceConstrainedValues;
    }

    private void setHostnameEnforceConstrainedValues(boolean b) {
        this.hostnameEnforceConstrainedValues = b;
    }


    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateBasicProperties(ExtMap map) throws ResourceException {
        super.populateBasicProperties(map);

        Vector rv = new Vector();

        for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

            HashMap hashMap = (HashMap) iter.next();


            String pred = (String) hashMap.get("predicate");
            String literal = (String) hashMap.get("label");
            logger.debug("populateProperties() " + pred + ": " + literal);

            if (pred.equals(Types.ctl_base.getURI())) {
                setCtlBase(literal);
            }
            if (pred.equals(Types.ctl_home.getURI())) {
                setCtlHome(literal);
            }
            if (pred.equals(Types.ctl_username.getURI())) {
                setCtlUsername(literal);
            }
            if (pred.equals(Types.ctl_password.getURI())) {
                setCtlPassword("********");
            }
            if (pred.equals(Types.os_family.getURI())) {
                setOsFamily(literal);
            }
            if (pred.equals(Types.os_name.getURI())) {
                setOsName(literal);
            }
            if (pred.equals(Types.os_arch.getURI())) {
                setOsArch(literal);
            }
            if (pred.equals(Types.os_version.getURI())) {
                setOsVersion(literal);
            }
            if (pred.equals(Types.hostname.getURI())) {
                setHostname(literal);
            }
        }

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
            if (propMapref.equals(Types.ctl_base.getURI())) {
                setCtlBase(pe.getDefaultStringValue());
                setCtlBaseDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for ctl-base: "
                             + pe.getDefaultStringValue());
                setCtlBaseEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
            if (propMapref.equals(Types.ctl_home.getURI())) {
                setCtlHome(pe.getDefaultStringValue());
                setCtlHomeDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for ctl-home: "
                             + pe.getDefaultStringValue());
                setCtlHomeEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
            if (propMapref.equals(Types.ctl_username.getURI())) {
                setCtlUsername(pe.getDefaultStringValue());
                setCtlUsernameDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for ctl-username: "
                             + pe.getDefaultStringValue());
                setCtlUsernameEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
            if (propMapref.equals(Types.ctl_password.getURI())) {
                setCtlPassword(pe.getDefaultStringValue());
                setCtlPasswordDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for ctl-password: "
                             + pe.getDefaultStringValue());
                setCtlPasswordEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }

            if (propMapref.equals(Types.os_family.getURI())) {
                setOsFamily(pe.getDefaultStringValue());
                setOsFamilyDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for controller: "
                             + pe.getDefaultStringValue());
                setOsFamilyEnforceConstrainedValues(pe.isEnforceConstrainedValues());

            }
            if (propMapref.equals(Types.os_name.getURI())) {
                setOsName(pe.getDefaultStringValue());
                setOsNameDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for os-name: "
                             + pe.getDefaultStringValue());
                setOsNameEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
            if (propMapref.equals(Types.os_arch.getURI())) {
                setOsArch(pe.getDefaultStringValue());
                setOsArchDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for os-arch: "
                             + pe.getDefaultStringValue());
                setOsArchEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
            if (propMapref.equals(Types.os_version.getURI())) {
                setOsVersion(pe.getDefaultStringValue());
                setOsVersionDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for os-version: "
                             + pe.getDefaultStringValue());
                setOsVersionEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }
            if (propMapref.equals(Types.hostname.getURI())) {
                setHostname(pe.getDefaultStringValue());
                setHostnameDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for hostname: "
                             + pe.getDefaultStringValue());
                setHostnameEnforceConstrainedValues(pe.isEnforceConstrainedValues());
            }

        }
    }

    public String toString() {
        return "NodeEntity["
               + "uri:" + getMaprefUri()
               + ", name:" + getResourceName()
               + ", type: " + getResourceType()
               + ", desc: " + getDescription()
               + ", order: " + getOrderName()
               + ", osArch: " + getOsArch()
               + ", osFamily: " + getOsFamily()
               + ", osName: " + getOsName()
               + ", osVersion: " + getOsVersion()
               + "]";
    }

    public void store(ExtMap map) throws ResourceException {
        checkMaprefUri();
        try {
            EntityManager em = EntityFacility.getInstance(map);
            if (null == getMaprefUri() || !map.instanceExists(this)) {
                InstanceRef ir = em.create(this);
                setMaprefUri(ir.getMaprefUri());
            } else {
                em.store(this);
            }


        } catch (DepoException e) {
            throw new ResourceException(e.getMessage(), e);
        } catch (EntityManagerException e) {
            throw new ResourceException(e.getMessage(), e);
        }
    }

    public IResourceEnt toResourceEnt() {
        logger.debug("Converting to INodeEnt object");
        NodeEntImpl ent = new NodeEntImpl();
        super.populateResourceEnt(ent);
        super.populateAssemblyEnt(ent);

        //node details
        ent.setCtlBase(getCtlBase());
        ent.setCtlHome(getCtlHome());
        //XXX:ctlPassword excluded
        ent.setCtlUsername(getCtlUsername());
        ent.setHostname(getHostname());
        ent.setOsArch(getOsArch());
        ent.setOsFamily(getOsFamily());
        ent.setOsName(getOsName());
        ent.setOsVersion(getOsVersion());
        return ent;
    }

    public String getOrderName() {
        return orderName;
    }

    public String getCtlBase() {
        return ctlBase;
    }

    public void setCtlBase(String ctlBase) {
        this.ctlBase = ctlBase;
    }

    public String getCtlHome() {
        return ctlHome;
    }

    public void setCtlHome(String ctlHome) {
        this.ctlHome = ctlHome;
    }

    public String getCtlUsername() {
        return ctlUsername;
    }

    public void setCtlUsername(String ctlUsername) {
        this.ctlUsername = ctlUsername;
    }

    public String getCtlPassword() {
        return ctlPassword;
    }

    public void setCtlPassword(String ctlPassword) {
        this.ctlPassword = ctlPassword;
    }

    public Collection getCtlBaseDefaultsCollection() {
        return ctlBaseDefaultsCollection;
    }

    public void setCtlBaseDefaultsCollection(Collection ctlBaseDefaultsCollection) {
        this.ctlBaseDefaultsCollection = ctlBaseDefaultsCollection;
    }

    public Collection getCtlHomeDefaultsCollection() {
        return ctlHomeDefaultsCollection;
    }

    public void setCtlHomeDefaultsCollection(Collection ctlHomeDefaultsCollection) {
        this.ctlHomeDefaultsCollection = ctlHomeDefaultsCollection;
    }

    public Collection getCtlUsernameDefaultsCollection() {
        return ctlUsernameDefaultsCollection;
    }

    public void setCtlUsernameDefaultsCollection(Collection ctlUsernameDefaultsCollection) {
        this.ctlUsernameDefaultsCollection = ctlUsernameDefaultsCollection;
    }

    public Collection getCtlPasswordDefaultsCollection() {
        return ctlPasswordDefaultsCollection;
    }

    public void setCtlPasswordDefaultsCollection(Collection ctlPasswordDefaultsCollection) {
        this.ctlPasswordDefaultsCollection = ctlPasswordDefaultsCollection;
    }

    public boolean isCtlBaseEnforceConstrainedValues() {
        return ctlBaseEnforceConstrainedValues;
    }

    public void setCtlBaseEnforceConstrainedValues(boolean ctlBaseEnforceConstrainedValues) {
        this.ctlBaseEnforceConstrainedValues = ctlBaseEnforceConstrainedValues;
    }

    public boolean isCtlHomeEnforceConstrainedValues() {
        return ctlHomeEnforceConstrainedValues;
    }

    public void setCtlHomeEnforceConstrainedValues(boolean ctlHomeEnforceConstrainedValues) {
        this.ctlHomeEnforceConstrainedValues = ctlHomeEnforceConstrainedValues;
    }

    public boolean isCtlUsernameEnforceConstrainedValues() {
        return ctlUsernameEnforceConstrainedValues;
    }

    public void setCtlUsernameEnforceConstrainedValues(boolean ctlUsernameEnforceConstrainedValues) {
        this.ctlUsernameEnforceConstrainedValues = ctlUsernameEnforceConstrainedValues;
    }

    public boolean isCtlPasswordEnforceConstrainedValues() {
        return ctlPasswordEnforceConstrainedValues;
    }

    public void setCtlPasswordEnforceConstrainedValues(boolean ctlPasswordEnforceConstrainedValues) {
        this.ctlPasswordEnforceConstrainedValues = ctlPasswordEnforceConstrainedValues;
    }

    public String getCtlPasswordVerify() {
        return ctlPasswordVerify;
    }

    public void setCtlPasswordVerify(String ctlPasswordVerify) {
        this.ctlPasswordVerify = ctlPasswordVerify;
    }

    public boolean isCtlPasswordSet() {
        return ctlPasswordSet;
    }

    public void setCtlPasswordSet(boolean ctlPasswordSet) {
        this.ctlPasswordSet = ctlPasswordSet;
    }
}

