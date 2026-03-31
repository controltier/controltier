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
// $Id: EntityInstance.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import com.networkgps.itnav.instances.PropertyNameConstants;
import com.controltier.model.gen.ClsRep;
import com.controltier.shared.convert.RDFPropertyNames;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.vocabulary.KM;

import java.util.Collection;
import java.util.TreeSet;


/**
 * EntityInstance
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class EntityInstance implements Instance, InstanceRevision {

    // instance guid
    private String maprefUri;

    private String name = null;

    private String ontology = null;

    private ExtMap knowledgeMap;

    private Revis revision = null;

    private Model revisionModel = null;

    private Cls myType = null;

    /**
     * Create an instance.
     *
     * @param kmap      the knowledge map
     * @param maprefUri the URI of the instance.
     * @param name      the name of the instance
     */
    public EntityInstance(ExtMap kmap, String maprefUri, String name) {
        this.knowledgeMap = kmap;
        this.maprefUri = maprefUri;
        this.name = name;
    }// Constructor

    /**
     * Create an instance for a particular revision of an Instance.
     *
     * @param kmap      the knowledge map
     * @param maprefUri the URI of the instance.
     * @param name      the name of the instance
     * @param revision  the revision of this instance
     */
    public EntityInstance(ExtMap kmap, String maprefUri, String name, Revis revision) {
        this(kmap, maprefUri, name);
        setRevision(revision);
    }

    public ExtMap getKnowledgeMap() {
        return this.knowledgeMap;
    }

    public String getNamespace() {
        String maprefUri = getMaprefUri();
        return maprefUri.substring(0, maprefUri.indexOf("#") + 1);
    }

    /**
     * get a Cls based on rdf:type
     */
    public Cls getType() throws DepoException {
        if (null == myType) {
            myType = getKnowledgeMap().getType(this);
        }
        return myType;
    }
    public ClsRep getTypeRep() throws DepoException {
        return getType();
    }

    public String getResourceName() {
        return name;
    }

    public String getResourceType() throws DepoException {
        return getType().getName();
    }

    public boolean hasType(ClsRef cls) {
        return getKnowledgeMap().hasType(cls);
    }

    public void setType(ClsRef cls) throws DepoException {
        getKnowledgeMap().setType(this, cls);
    }

    public void delete() throws DepoException {
        getKnowledgeMap().deleteInstance(this);
    }

    public String getDocumentation() {
        return getKnowledgeMap().getDocumentation(this);
    }

    public void setDocumentation(String documentation) throws DepoException {
        getKnowledgeMap().setDocumentation(this, documentation);
    }

    /**
     * set the tags
     *
     * @param tags
     */
    public void setResourceTags(Collection tags) {
        getKnowledgeMap().setStringsProperty(this, KM.resource_tag, tags);
    }

    /**
     * Add a new resource tag.
     *
     * @param name
     * @param description
     */
    public void addResourceTag(String name, String description) {
        getKnowledgeMap().addTag(this, KM.resource_tag, name, description);
    }

    /**
     * Add a new referrer tag.
     *
     * @param name
     * @param description
     */
    public void addReferrerTag(String name, String description) {
        getKnowledgeMap().addTag(this, KM.referrer_tag, name, description);
    }

    /**
     * set the tags
     *
     * @param tags
     */
    public void setReferrerTags(Collection tags) {
        getKnowledgeMap().setStringsProperty(this, KM.referrer_tag, tags);
    }

    /**
     * @return a Collection of tags (String)
     */
    public Collection getResourceTags() {
        return new TreeSet(getKnowledgeMap().getStringsProperty(this, KM.resource_tag));
    }

    /**
     * @return a Collection of tags (String)
     */
    public Collection getReferrerTags() {
        return new TreeSet(getKnowledgeMap().getStringsProperty(this, KM.referrer_tag));
    }

    // getter/setter for name attribute
    public synchronized String getName() {
        if(null==name){
            name=getKnowledgeMap().getName(this);
        }
        return name;
    }

    public String getProperty(String key) {
        return getKnowledgeMap().getStringProperty(this, (String) RDFPropertyNames.getPropertyNamesMap().get(key));
    }

    public void setName(String name) throws DepoException {
        this.name = name;
        getKnowledgeMap().setName(this, name);
    }

    public String getLocalName() {
        return getKnowledgeMap().getLocalName(this);
    }

    // getter/setter for maprefuri
    public String getMaprefUri() {
        return this.maprefUri;
    }

    public void setMaprefUri(String uri) {
        this.maprefUri = uri;
    }


    public Cls getOrder() throws DepoException {
        return getKnowledgeMap().getOrder(this);
    }

    public Collection getReferers() {
        return getKnowledgeMap().getReferers(this);
    }

    public Collection getResources() {
        return getKnowledgeMap().getResources(this);
    }

    /*
     * Takes a collection of InstanceRef objects
     */
    public void setResources(Property property, Collection resources) throws DepoException {
        getKnowledgeMap().setResources(this, property, resources);
    }

    public Collection getProperties() {
        return getKnowledgeMap().getProperties(this);
    }

    public String getResourceProperty(String uri) {
        return getKnowledgeMap().getResourceProperty(this, uri);
    }

    public Collection getResourcesProperty(String uri) {
        return getKnowledgeMap().getResourcesProperty(this, uri);
    }

    public void setProperty(PropertyRef prop, String literal) throws DepoException {
        getKnowledgeMap().setProperty(this, prop, literal);
    }

    public void setProperty(com.hp.hpl.jena.rdf.model.Property property, String literal) throws DepoException {
        getKnowledgeMap().setProperty(this, property, literal);
    }

    /**
     * Encrypt a value and set it as the property value
     * @param property RDF property
     * @param literal value
     * @throws DepoException
     */
    public void setEncryptedProperty(com.hp.hpl.jena.rdf.model.Property property, String literal) throws DepoException {
        getKnowledgeMap().setEncryptedValue(this, property, literal);
    }

    public void setProperty(PropertyRef prop, MapRef resource) throws DepoException {
        getKnowledgeMap().setProperty(this, prop, resource);
    }

    public void setProperty(com.hp.hpl.jena.rdf.model.Property property, MapRef resource) throws DepoException {
        getKnowledgeMap().setProperty(this, property, resource);
    }

    /**
     * Set the value for a Setting object, encrypting if necessary.
     * @param value
     * @throws DepoException
     */
    public void setSettingValue(String value) throws DepoException{
        getKnowledgeMap().setSettingValue(this, value);
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        EntityInstance that = (EntityInstance) o;

        if (!maprefUri.equals(that.maprefUri)) {
            return false;
        }
        if (!myType.equals(that.myType)) {
            return false;
        }
        if (!name.equals(that.name)) {
            return false;
        }

        return true;
    }

    public int hashCode() {
        int result;
        result = maprefUri.hashCode();
        result = 31 * result + name.hashCode();
        result = 31 * result + myType.hashCode();
        return result;
    }

    public String toString() {
        StringBuffer buffer = new StringBuffer();
        buffer.append("Instance(");
        buffer.append(getName());
        buffer.append(" of ");
        try {
            buffer.append(getType());
        } catch (DepoException exc) {
            buffer.append("(???error: ").append(exc.getMessage()).append(")");
        }
        buffer.append(")");
        return buffer.toString();
    }

    public Revis getRevision() {
        return revision;
    }

    public void setRevision(Revis revision) {
        this.revision = revision;
    }

    public String getStringProperty(String uri) {
        return getKnowledgeMap().getStringProperty(this, uri);
    }

    /**
     * Set the revision Model used in the {@link InstanceRevision} interface.
     */
    public void setRevisionModel(Model revisionModel) {
        this.revisionModel = revisionModel;
    }

    public Model getRevisionModel() {
        return revisionModel;
    }

    public Collection getReferences()throws DepoException {
        return getKnowledgeMap().getReferences(this);
    }

    public void addResources(Collection resources, boolean b) throws DepoException {
        getKnowledgeMap().addResources(this, resources, b);
    }

    public void removeResources(Collection resources) throws DepoException{
        getKnowledgeMap().removeResources(this, resources);
    }
}
