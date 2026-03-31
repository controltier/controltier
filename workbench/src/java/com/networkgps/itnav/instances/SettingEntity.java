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
// $Id: SettingEntity.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import com.networkgps.itnav.colony.wrap.IResourceEnt;
import com.networkgps.itnav.colony.wrap.SettingEntImpl;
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

import java.util.*;

/**
 * SettingEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class SettingEntity extends ResourceEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(SettingEntity.class.getName());
    public static final String ORDERNAME = "Setting";


    private boolean settingValueEncrypted;

    /**
     * Constructor
     *
     * @param view
     *
     * @since			JDK1.3
     */

    public SettingEntity(String maprefUri) {
        super(maprefUri);
        setResourceOrder(getOrderName());
    }

    public SettingEntity(String maprefUri, String project) {
        super(maprefUri, project);
        setResourceOrder(getOrderName());
    }

    private String orderName = ORDERNAME;

    public String getOrderName() {return this.orderName;}

    private String settingValue = "";

    public String getSettingValue() {return this.settingValue;}

    public void setSettingValue(String value) {this.settingValue = value;}

    private Collection settingvalueDefaultsCollection = new ArrayList();
    public Collection getSettingValueDefaultsCollection()  {
        return this.settingvalueDefaultsCollection;
    }

    public void setSettingValueDefaultsCollection(Collection c) {
        this.settingvalueDefaultsCollection = c;
    }

    private String settingType = "";

    public String getSettingType() {return this.settingType;}

    public void setSettingType(String type) {
        logger.debug("setSettingType(" + type + ")");
        this.settingType = type;
    }

    private Collection settingtypeDefaultsCollection = new ArrayList();
    public Collection getSettingTypeDefaultsCollection()  {
        return this.settingtypeDefaultsCollection;
    }

    public void setSettingTypeDefaultsCollection(Collection c) {
        this.settingtypeDefaultsCollection = c;
    }

    private boolean settingTypeEnforceConstrainedValues = false;
     public boolean getSettingTypeEnforceConstrainedValues() {return this.settingTypeEnforceConstrainedValues;}
    private void setSettingTypeEnforceConstrainedValues(boolean b) {
         this.settingTypeEnforceConstrainedValues = b;
     }


     private boolean settingValueEnforceConstrainedValues = false;
     public boolean getSettingValueEnforceConstrainedValues() {return this.settingValueEnforceConstrainedValues;}
     private void setSettingValueEnforceConstrainedValues(boolean b) {
         this.settingValueEnforceConstrainedValues = b;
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
            String msg = "Failed storing object: " + getResourceName() + "["+getResourceType()+"]. Reason: ";
            throw new ResourceException(msg + e.getMessage(), e);
        }
    }

    public String toString() {
        return "SettingEntity[" +
                "uri: " + getMaprefUri() +
                ", name: " + getResourceName() +
                ", desc: " + getDescription() +
                ", order: " + getOrderName() +
                ", settingType: " + getSettingType() +
                ", settingValue: " + getSettingValue()
                + "]"

                ;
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
            logger.debug("initializeFromDefaults() processing prop: " + propMapref);
            PropertyEntity pe = (PropertyEntity) propMap.get(propMapref);
            
            // Own props
            if (propMapref.equals(Types.settingType.getURI())) {
                setSettingType(pe.getDefaultStringValue());
                setSettingTypeDefaultsCollection(pe.getAllowedValuesCollection());
                setSettingTypeEnforceConstrainedValues(pe.isEnforceConstrainedValues());
                logger.debug("Set default value for settingType: " + pe.getDefaultStringValue());
            }
            if (propMapref.equals(Types.settingValue.getURI())) {
                setSettingValue(pe.getDefaultStringValue());
                setSettingValueDefaultsCollection(pe.getAllowedValuesCollection());
                setSettingValueEnforceConstrainedValues(pe.isEnforceConstrainedValues());
                logger.debug("Set default value for settingValue: " + pe.getDefaultStringValue());
            }
        }
    }

    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateBasicProperties(ExtMap map) throws ResourceException {
        super.populateBasicProperties(map);
        try {
            Cls cls = map.getCls(map.getTypeURI(getResourceType()));
            PropertyEntity pe = null;

            for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

                HashMap hashMap = (HashMap) iter.next();

                String pred = (String) hashMap.get("predicate");
                String literal = (String) hashMap.get("label");
                if(pred.equals(Types.settingValueEncrypted.getURI())){
                    setSettingValueEncrypted(Boolean.parseBoolean(literal));
                }
                if (pred.equals(Types.settingType.getURI())) {
                    setSettingType(literal);
                }
                if (pred.equals(Types.settingValue.getURI())) {
                    setSettingValue(literal);
                }
            }
        } catch (DepoException e) {
            logger.debug("Error in populateProperties: " + e.getMessage(), e);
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
        try {
            Cls cls = map.getCls(map.getTypeURI(getResourceType()));
            PropertyEntity pe = null;

            for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

                HashMap hashMap = (HashMap) iter.next();

                String pred = (String) hashMap.get("predicate");
                String literal = (String) hashMap.get("label");
                if (pred.equals(Types.settingValueEncrypted.getURI())) {
                }
                if (pred.equals(Types.settingType.getURI())) {
                    pe = new PropertyEntity(Types.settingType.getURI(), cls, getProject());
                    pe.load(map);
                    setSettingTypeDefaultsCollection(pe.getAllowedValuesCollection());
                    setSettingTypeEnforceConstrainedValues(pe.isEnforceConstrainedValues());
                }
                if (pred.equals(Types.settingValue.getURI())) {
                    pe = new PropertyEntity(Types.settingValue.getURI(), cls, getProject());
                    pe.load(map);
                    setSettingValueDefaultsCollection(pe.getAllowedValuesCollection());
                    logger.debug("populateProperties() settingValue isEnforceCosntrainedValues: "
                                 + pe.isEnforceConstrainedValues());
                    setSettingValueEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                }
            }
        } catch (DepoException e) {
            logger.debug("Error in populateProperties: " + e.getMessage(), e);
            throw new ResourceException(e);
        }
    }

    public IResourceEnt toResourceEnt()  {
        logger.debug("Converting to ResourceEnt object");
        SettingEntImpl ent = new SettingEntImpl();
        super.populateResourceEnt(ent);
        ent.setSettingValue(getSettingValue());
        ent.setSettingType(getSettingType());
        ent.setSettingValueEncrypted(isSettingValueEncrypted());
        return (IResourceEnt) ent;
    }

    public boolean isSettingValueEncrypted() {
        return settingValueEncrypted;
    }

    public void setSettingValueEncrypted(boolean settingValueEncrypted) {
        this.settingValueEncrypted = settingValueEncrypted;
    }
}

