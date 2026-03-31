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
 * MangedEntity.java
 *
 * Created on October 25, 2002, 4:58 PM
 */

//package org.opendepo.services.viewer;
package org.opendepo.services.servlet.depo.viewer;


import org.opendepo.entity.ResourceEntity;
import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.depo.DepoException;

import java.util.*;


/**
 * $Id: ManagedEntity.java 9673 2010-01-10 18:09:08Z ahonor $
 *
 * @author greg
 */
public class ManagedEntity {
    public static String DEPONT_URI = "http://www.opendepo.org/DepOnt";


    private Hashtable settings;
    private ArrayList settingUriList;
    private HashSet resources;
    private HashSet referers;
    private HashSet references;
    private HashSet referrerTags;
    private HashSet resourceTags;
    private String settingType;
    private String settingValue;
    private String controllerModuleName;
    private String controllerModuleUri;
    private int controllerModuleVersion;
    private boolean managesDeployments;
    private Collection referrerUris;


    /**
     * Holds value of property URI.
     */
    private String URI;

    /**
     * Holds value of property name.
     */
    private String name;

    /**
     * Holds value of property className.
     */
    private String className;

    /**
     * Holds value of property pattern.
     */
    private String pattern;

    /**
     * Holds value of property order.
     */
    private String order;

    /**
     * Holds value of property order.
     */
    private ResourceEntity entity;

    /**
     * Creates a new instance of MangedEntity
     */
    public ManagedEntity() {
        settings = new Hashtable();
        resources = new HashSet();
        referers = new HashSet();
        references = new HashSet();
        settingUriList = new ArrayList();
    }

    /**
     * Creates a new instance of ManagedEntity. Initializes the uri, classname and order name
     * form inst data
     * @param inst   Map object instance
     * @throws DepoException thrown if map lookup failure
     */
    public ManagedEntity(final Instance inst) throws DepoException {
        this();
        setURI(inst.getMaprefUri());
        setClassName(inst.getResourceType());
        setOrder(inst.getOrder().getName());
    }

    /**
     * Getter for property entity.
     *
     * @return Value of property entity.
     */
    public ResourceEntity getEntity() {
        return this.entity;
    }

    /**
     * Setter for property entity.
     *
     * @param entity New value of property entity.
     */
    public void setEntity(ResourceEntity entity) {
        this.entity = entity;
    }

    /**
     * Getter for property URI.
     *
     * @return Value of property URI.
     */
    public String getURI() {
        return this.URI;
    }

    /**
     * Setter for property URI.
     *
     * @param URI New value of property URI.
     */
    public void setURI(String URI) {
        this.URI = URI;
    }

    /**
     * Getter for property name.
     *
     * @return Value of property name.
     */
    public String getName() {
        return this.name;
    }

    /**
     * Setter for property name.
     *
     * @param name New value of property name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Getter for property className.
     *
     * @return Value of property className.
     */
    public String getClassName() {
        return this.className;
    }

    /**
     * Setter for property className.
     *
     * @param className New value of property className.
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * Getter for property pattern.
     *
     * @return Value of property pattern.
     */
    public String getPattern() {
        return this.pattern;
    }

    /**
     * Setter for property pattern.
     *
     * @param pattern New value of property pattern.
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Getter for property order.
     *
     * @return Value of property order.
     */
    public String getOrder() {
        return this.order;
    }

    /**
     * Setter for property order.
     *
     * @param order New value of property order.
     */
    public void setOrder(String order) {
        this.order = order;
    }


    /**
     * add a resource to this entity
     *
     * @param res the ManagedEntity
     */
    public void setResource(ManagedEntity res) {
        resources.add(res);
    }

    /**
     * add a reference to this entity
     *
     * @param res hte managed entity object for the reference
     */
    public void setReference(ManagedEntity res) {
        references.add(res);
    }

    /**
     * get an Iterator of all resources
     *
     * @return an Iterator of resource ManagedEntities
     */
    public Iterator getResources() {
        return resources.iterator();
    }

    /**
     * add an entity as a referer of this entity
     *
     * @param referer a ManagedEntity which has this ManagedEntity as a resource
     */
    public void setReferer(ManagedEntity referer) {
        referers.add(referer);
    }

    /**
     * return an Iterator of referers of this entity
     *
     * @return an Iterator of referring ManagedEntities
     */
    public Iterator getReferers() {
        return referers.iterator();
    }


    /**
     * set the values of a setting
     *
     * @param name  the name of the setting
     * @param value the values of the setting
     * @param uri   the URI of the setting
     */
    public void setSetting(String name, String value, String type, String uri) {
        HashMap t = new HashMap();
        t.put("NAME", name);
        t.put("VALUE", value);
        t.put("TYPE", type);
        if (!settingUriList.contains(uri)) {
            settingUriList.add(uri);
        }
        settings.put(uri, t);
    }

    /**
     * get the name of a setting
     *
     * @param uri the setting uri
     *
     * @return the setting name
     */
    public String getSettingName(String uri) {
        HashMap hm = getSetting(uri);
        if (hm == null) {
            return null;
        }
        return (String) hm.get("NAME");
    }


    /**
     * get the value of a setting
     *
     * @param uri the setting uri
     *
     * @return the setting value
     */
    public String getSettingValue(String uri) {
        HashMap hm = getSetting(uri);
        if (hm == null) {
            return null;
        }
        return (String) hm.get("VALUE");
    }

    /**
     * get the value of a setting
     *
     * @param uri the setting uri
     *
     * @return the setting value
     */
    public String getSettingType(String uri) {
        HashMap hm = getSetting(uri);
        if (hm == null) {
            return null;
        }
        return (String) hm.get("TYPE");
    }

    /**
     * get the values of a setting
     *
     * @param uri the setting uri
     *
     * @return the setting values
     */
    public HashMap getSetting(String uri) {
        return (HashMap) settings.get(uri);
    }


    /**
     * get the names of all settings
     *
     * @return Enumeration of the setting names
     */
    public Enumeration getSettingURIs() {
        java.util.Collections.sort(settingUriList);
        return java.util.Collections.enumeration(settingUriList);
    }

    public Iterator getReferences() {
        return references.iterator();
    }

    public String getControllerModuleUri() {
        return controllerModuleUri;
    }

    public void setControllerModuleUri(String controllerModuleUri) {
        this.controllerModuleUri = controllerModuleUri;
    }

    public String getControllerModuleName() {
        return controllerModuleName;
    }

    public void setControllerModuleName(String controllerModuleName) {
        this.controllerModuleName = controllerModuleName;
    }

    public HashSet getReferrerTags() {
        return referrerTags;
    }

    public void setReferrerTags(HashSet referrerTags) {
        this.referrerTags = referrerTags;
    }

    public HashSet getResourceTags() {
        return resourceTags;
    }

    public void setResourceTags(HashSet resourceTags) {
        this.resourceTags = resourceTags;
    }

    public String getSettingType() {
        return settingType;
    }

    public void setSettingType(String settingType) {
        this.settingType = settingType;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    public Collection getReferrerUris() {
        return referrerUris;
    }

    public void setReferrerUris(Collection referrerUris) {
        this.referrerUris = referrerUris;
    }

    public int getControllerModuleVersion() {
        return controllerModuleVersion;
    }

    public void setControllerModuleVersion(int controllerModuleVersion) {
        this.controllerModuleVersion = controllerModuleVersion;
    }

    public boolean isManagesDeployments() {
        return managesDeployments;
    }

    public void setManagesDeployments(boolean managesDeployments) {
        this.managesDeployments = managesDeployments;
    }
}
