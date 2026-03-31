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
// $Id: CommandEntity.java 9744 2010-01-23 00:10:34Z gschueler $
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
import org.opendepo.utils.XmlEncoder;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;


/**
 * CommandEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class CommandEntity extends ResourceEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(CommandEntity.class.getName());
    public static final String ORDERNAME = "Command";

    /**
     * Constructor
     *
     * @param view
     *
     * @since			JDK1.3
     */

    public CommandEntity(String maprefUri) {
        super(maprefUri);
        setResourceOrder(getOrderName());
    }

    private String orderName = ORDERNAME;

    public String getOrderName() {return this.orderName;}


    private String controller = "";

    public String getController() {return this.controller;}

    public void setController(String controller) {this.controller = controller;}

    private Collection controllerDefaultsCollection = null;

    public Collection getControllerDefaultsCollection() {
        return this.controllerDefaultsCollection;
    }

    public void setControllerDefaultsCollection(Collection c) {
        this.controllerDefaultsCollection = c;
    }

    private String executionString = "";

    public String getExecutionString() {
        return XmlEncoder.decode(this.executionString);
    }

    public void setExecutionString(String executionString) {
        this.executionString = XmlEncoder.encode(executionString);
    }

    private Collection executionStringDefaultsCollection = null;

    public Collection getExecutionStringDefaultsCollection() {
        return this.executionStringDefaultsCollection;
    }

    public void setExecutionStringDefaultsCollection(Collection c) {
        this.executionStringDefaultsCollection = c;
    }

    private String argumentString = "";

    public String getArgumentString() {
        return XmlEncoder.decode(this.argumentString);
    }

    public void setArgumentString(String argumentString) {
        this.argumentString = XmlEncoder.encode(argumentString);
    }

    private Collection argumentStringDefaultsCollection = null;

    public Collection getArgumentStringDefaultsCollection() {
        return this.argumentStringDefaultsCollection;
    }

    public void setArgumentStringDefaultsCollection(Collection c) {
        this.argumentStringDefaultsCollection = c;
    }

    private boolean executionStringEnforceConstrainedValues = false;
     public boolean getExecutionStringEnforceConstrainedValues() {return this.executionStringEnforceConstrainedValues;}
    private void setExecutionStringEnforceConstrainedValues(boolean b) {
         this.executionStringEnforceConstrainedValues = b;
     }


     private boolean argumentStringEnforceConstrainedValues = false;
     public boolean getArgumentStringEnforceConstrainedValues() {return this.argumentStringEnforceConstrainedValues;}
     private void setArgumentStringEnforceConstrainedValues(boolean b) {
         this.argumentStringEnforceConstrainedValues = b;
     }

    public String toString() {
        return "CommandEntity[" +
                "uri: " + getMaprefUri() +
                ", name: " + getResourceName() +
                ", desc: " + getDescription() +
                ", order: " + getOrderName() +
                ", controller: " + getController() +
                ", executionString: " + getExecutionString() +
                ", argumentString: " + getArgumentString()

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
            logger.debug("initializeFromDefaults() processing prop: "
                         + propMapref);
            PropertyEntity pe = (PropertyEntity) propMap.get(propMapref);

            // Own props            
            if (propMapref.equals(Types.controller.getURI())) {
                //setController(pe.getDefaultStringValue());
                setControllerDefaultsCollection(pe.getAllowedParents());
                logger.debug("Set default value for controller: "
                             + pe.getDefaultStringValue());
            }
            if (propMapref.equals(Types.executionString.getURI())) {
                setExecutionString(pe.getDefaultStringValue());
                setExecutionStringDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for executionString: " + pe.getDefaultStringValue());
            }
            if (propMapref.equals(Types.argumentString.getURI())) {
                setArgumentString(pe.getDefaultStringValue());
                setArgumentStringDefaultsCollection(pe.getAllowedValuesCollection());
                logger.debug("Set default value for argumentString: " + pe.getDefaultStringValue());
            }
        }
    }


    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateBasicProperties(ExtMap map) throws ResourceException {
        super.populateProperties(map);
        try {
            Cls cls = map.getCls(map.getTypeURI(getResourceType()));
            PropertyEntity pe = null;

            for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

                HashMap hashMap = (HashMap) iter.next();

                String pred = (String) hashMap.get("predicate");
                String literal = (String) hashMap.get("label");
                if (pred.equals(Types.controller.getURI())) {
                    setController(literal);
                    pe = new PropertyEntity(Types.controller.getURI(),
                                            cls, getProject());
                    pe.load(map);
                    setControllerDefaultsCollection(pe.getAllowedValuesCollection());
                }
                if (pred.equals(Types.executionString.getURI())) {
                    setExecutionString(literal);
                    pe = new PropertyEntity(Types.executionString.getURI(),
                                            cls, getProject());
                    pe.load(map);
                    setExecutionStringDefaultsCollection(pe.getAllowedValuesCollection());
                    setExecutionStringEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                }
                if (pred.equals(Types.argumentString.getURI())) {
                    setArgumentString(literal);
                    pe = new PropertyEntity(Types.argumentString.getURI(),
                                            cls, getProject());
                    pe.load(map);
                    setArgumentStringDefaultsCollection(pe.getAllowedValuesCollection());
                    setArgumentStringEnforceConstrainedValues(pe.isEnforceConstrainedValues());

                }
            }
        } catch (DepoException exc) {
            throw new ResourceException(exc);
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

