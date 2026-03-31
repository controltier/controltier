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
// $Id: EntityCls.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;
import com.hp.hpl.jena.rdf.model.Model;

import java.util.Collection;
import java.util.ArrayList;


/**
 * EntityCls
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class EntityCls implements Cls, ClsRevision {
    private String maprefUri = null;
    private String order = null;
    private Map knowledgeMap;
    private String name;
    private Revis revision;
    private String superclassName;
    private String comment;
    private Cls superclass;
    private Cls orderclass;
    private java.util.Map attributeMap;
    private java.util.Map attributeDefaultsMap;
    private java.util.Map inheritedAttributeMap;
    private java.util.Map inheritedAttributeDefaultsMap;
    private java.util.List superclassList;

    /**
     * Create a Cls instance
     *
     * @param knowledgeMap the Map
     * @param name         the name of this Cls
     */
    public EntityCls(Map knowledgeMap, String name, String maprefUri) {
        this.knowledgeMap = knowledgeMap;
        this.setMaprefUri(maprefUri);
        this.setName(name);
    }


    /**
     * Create a Cls instance representing a certain revision of the Cls.
     *
     * @param knowledgeMap the Map
     * @param name         the name of this Cls
     * @param revision     the Revis instance
     */
    public EntityCls(Map knowledgeMap, String name, String maprefUri, Revis revision) {
        this(knowledgeMap, name, maprefUri);
        this.setRevision(revision);
    }


    public String getOrderName() {
        return this.order;
    }

    public void setOrderName(String order) {
        this.order = order;
    }


    public Instance createDirectInstance(String name) throws DepoException {
        return getKnowledgeMap().createInstance(name, this);
    }

    public int getDirectInstanceCount() {
        return getKnowledgeMap().getDirectInstanceCount(this);
    }

    public Collection getDirectInstances() throws DepoException {
        return getKnowledgeMap().getDirectInstances(this);
    }

    public int getDirectSubclassCount() {
        return getKnowledgeMap().getDirectSubclassCount(this);
    }

    public Collection getDirectSubclasses() {
        return getKnowledgeMap().getDirectSubclasses(this);
    }

    public int getInstanceCount() throws DepoException {
        return getKnowledgeMap().getInstanceCount(this);
    }

    public Collection getInstances() throws DepoException{
        return getKnowledgeMap().getInstances(this);
    }

    public Collection getSubclasses() {
        return getKnowledgeMap().getSubclasses(this);
    }

    public Cls getSuperclass() {
        if (null == superclass) {
            superclass = getKnowledgeMap().getSuperclass(this);
        }
        return superclass;
    }

    public boolean hasSuperclass(ClsRef cls) {
        return getKnowledgeMap().hasSuperclass(this, cls);
    }

    public boolean isAbstract() {
        return getKnowledgeMap().isAbstract(this);
    }

    public void setAbstract(boolean v) throws DepoException {
        getKnowledgeMap().setAbstract(this, v);
    }

    public boolean isUniqueInstanceNames() {
        return getKnowledgeMap().isUniqueInstanceNames(this);
    }

    public void setUniqueInstanceNames(boolean b) throws DepoException {
        getKnowledgeMap().setUniqueInstanceNames(this, b);
    }


    public Cls getOrder() throws DepoException {
        if(orderclass==null)
            orderclass = getKnowledgeMap().getOrder((ClsRef) this);
        return orderclass;
    }

    public Collection getProperties() throws DepoException {
        return getKnowledgeMap().getProperties(this);
    }

    public Collection propertyValueRegexQuery(Property property, String regexp) throws DepoException {
        return getKnowledgeMap().propertyValueRegexQuery(this, property, regexp);
    }

    public String getSuperclassName() {
        if (null == superclassName) {
            superclassName = getSuperclass().getName();
        }
        return superclassName;
    }

    public void setSuperclassName(String superclassName) {
        this.superclassName = superclassName;
    }

    public Revis getRevision() {
        return revision;
    }

    public void setRevision(Revis revision) {
        this.revision = revision;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Map getKnowledgeMap() {
        return knowledgeMap;
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String toString() {
        return "EntityCls:[name=" + getName() + ", maprefUri=" + getMaprefUri() + ", comment: " + getComment()
                + ", superclassName=" + getSuperclassName() + ", orderName=" + getOrderName() + ", revision=" +
                getRevision()
                + "]";
    }

    private Model revisionModel;
    public Model getRevisionModel() {
        return revisionModel;
    }
    
    /**
     * Setter for property revisionModel.
     * @param revisionModel New value of property revisionModel.
     */
    public void setRevisionModel(Model revisionModel) {
        this.revisionModel=revisionModel;
    }

    public java.util.Map getAttributeMap() {
        return attributeMap;
    }

    public void setAttributeMap(java.util.Map attributeMap) {
        this.attributeMap = attributeMap;
    }

    public java.util.Map getAttributeDefaultsMap() {
        return attributeDefaultsMap;
    }

    public void setAttributeDefaultsMap(java.util.Map attributeDefaultsMap) {
        this.attributeDefaultsMap = attributeDefaultsMap;
    }

    /**
     * Returns a list of the super class names making up the super class ancestry for this Cls, in order from
     * closest ancestor to farthest.
     * @return List of superclass names.
     * @throws DepoException
     */
    public java.util.List getSuperclassList() throws DepoException{
        if(null==superclassList) {
            superclassList = getKnowledgeMap().getSuperclassesList(getMaprefUri());
        }
        return superclassList;
    }

    public void setSuperclassList(java.util.List superclassList) {
        this.superclassList = superclassList;
    }

    public java.util.Map getInheritedAttributeMap() {
        return inheritedAttributeMap;
    }

    public void setInheritedAttributeMap(java.util.Map inheritedAttributeMap) {
        this.inheritedAttributeMap = inheritedAttributeMap;
    }

    public java.util.Map getInheritedAttributeDefaultsMap() {
        return inheritedAttributeDefaultsMap;
    }

    public void setInheritedAttributeDefaultsMap(java.util.Map inheritedAttributeDefaultsMap) {
        this.inheritedAttributeDefaultsMap = inheritedAttributeDefaultsMap;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        EntityCls resourceType = (EntityCls) o;

        if (!maprefUri.equals(resourceType.maprefUri)) {
            return false;
        }
        if (!name.equals(resourceType.name)) {
            return false;
        }
        if (!order.equals(resourceType.order)) {
            return false;
        }
        if (!superclassName.equals(resourceType.superclassName)) {
            return false;
        }

        return true;
    }

    public int hashCode() {
        int result;
        result = maprefUri.hashCode();
        result = 31 * result + order.hashCode();
        result = 31 * result + name.hashCode();
        result = 31 * result + superclassName.hashCode();
        return result;
    }
}
    