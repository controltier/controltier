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
// $Id: StatisticEntity.java 9744 2010-01-23 00:10:34Z gschueler $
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


/**
 * StatisticEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class StatisticEntity extends ResourceEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(StatisticEntity.class.getName());
    public static final String ORDERNAME = "Statistic";

    /**
     * Constructor
     *
     * @param view
     *
     * @since			JDK1.3
     */

    public StatisticEntity(String maprefUri) {
        super(maprefUri);
        setResourceOrder(getOrderName());
    }

    private String orderName = ORDERNAME;

    public String getOrderName() {return this.orderName;}

    private String metricName = "";

    public String getMetricName() {return this.metricName;}

    public void setMetricName(String name) {this.metricName = name;}

    private Collection metricNameDefaultsCollection = null;

    public Collection getMetricNameDefaultsCollection() {
        return this.metricNameDefaultsCollection;
    }

    public void setMetricNameDefaultsCollection(Collection c) {
        this.metricNameDefaultsCollection = c;
    }

    private String metricType = "";

    public String getMetricType() {return this.metricType;}

    public void setMetricType(String metricType) {this.metricType = metricType;}

    private Collection metricTypeDefaultsCollection = null;

    public Collection getMetricTypeDefaultsCollection() {
        return this.metricTypeDefaultsCollection;
    }

    public void setMetricTypeDefaultsCollection(Collection c) {
        this.metricTypeDefaultsCollection = c;
    }

    public String toString() {
        return "StatisticEntity[" +
                "uri: " + getMaprefUri() +
                ", name: " + getResourceName() +
                ", desc: " + getDescription() +
                ", order: " + getOrderName() +
                ", metricType: " + getMetricType() +
                ", metricName: " + getMetricName()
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
            if (propMapref.equals(Types.metricType.getURI())) {
                setMetricType(pe.getDefaultStringValue());
                setMetricTypeDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for metricType: " + pe.getDefaultStringValue());
            }
            if (propMapref.equals(Types.metricName.getURI())) {
                setMetricName(pe.getDefaultStringValue());
                setMetricNameDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for metricName: " + pe.getDefaultStringValue());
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
                if (pred.equals(Types.metricType.getURI())) {
                    setMetricType(literal);

                }
                if (pred.equals(Types.metricName.getURI())) {
                    setMetricName(literal);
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
                if (pred.equals(Types.metricType.getURI())) {
                    pe = new PropertyEntity(Types.metricType.getURI(), cls, getProject());
                    pe.load(map);
                    setMetricTypeDefaultsCollection(pe.getAllowedValuesCollection());

                }
                if (pred.equals(Types.metricName.getURI())) {
                    pe = new PropertyEntity(Types.metricName.getURI(), cls, getProject());
                    pe.load(map);
                    setMetricNameDefaultsCollection(pe.getAllowedValuesCollection());

                }
            }
        } catch (DepoException e) {
            logger.debug("Error in populateProperties: " + e.getMessage(), e);
            throw new ResourceException(e);
        }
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


}

