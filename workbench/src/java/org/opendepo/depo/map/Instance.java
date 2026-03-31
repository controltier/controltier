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
// $Id: Instance.java 8723 2008-10-03 22:09:02Z gschueler $
//
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.Collection;

import com.controltier.model.gen.InstanceRep;


/**
 * An instance of a class. (aka an Object of a Type). The class is refered to as the direct type. An instance can only
 * have one direct type.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8723 $
 */
public interface Instance extends InstanceDesc, InstanceRep {

    /**
     * @return the map associated with the Instance.
     */
    public ExtMap getKnowledgeMap();

    /**
     * @return the URI namespace for the Instance
     */
    public String getNamespace();

    /**
     * @return the Cls for this instance.
     */
    public Cls getType() throws DepoException;

    /**
     * @param cls
     *
     * @return true if this instance has this cls as its type
     *
     * internal the underlying ObjMapStrategy method is apparently unimplemented
     */
    public boolean hasType(ClsRef cls);

    /**
     * Set the type of this instance.
     *
     * @param cls a ClsRef
     *
     * @throws DepoException
     */
    public void setType(ClsRef cls) throws DepoException;

    /**
     * Delete this instance.
     *
     * @throws DepoException
     */
    public void delete() throws DepoException;

    /**
     * Set the documentation (description) of this instance.
     *
     * @param documentation description
     *
     * @throws DepoException
     */
    public void setDocumentation(String documentation) throws DepoException;

    /**
     * @return the name of this instance
     */
    public String getName();

    /**
     * Set the name
     *
     * @param name a name
     *
     * @throws DepoException
     */
    public void setName(String name) throws DepoException;

    /**
     * @return the localname of the maprefUri
     */
    public String getLocalName();

    /**
     * @return a Collection of properties for this instance (Property objects).
     */
    public Collection getProperties();

    /**
     * @return a Collection of URIs for the given property URI
     */
    public Collection getResourcesProperty(String uri);

    /**
     * @return a String URI for the given property URI, or null if it does not exist or is not a resource object
     */
    public String getResourceProperty(String uri);

    /**
     * @return a String value for the given property URI, or null if it does not exist or is not a string literal
     */
    public String getStringProperty(String uri);

    /**
     * @return a collection of resources (Instance objects)
     */
    public Collection getResources();

    /**
     * @return a Collection of referers (Instance objects)
     */
    public Collection getReferers();

    /**
     * Set the value of a property to a String.
     *
     * @param prop    the property
     * @param literal the value
     *
     * @throws DepoException
     */
    public void setProperty(PropertyRef prop, String literal) throws DepoException;

    /**
     * Set the value of a property to a String
     * @param property  a Jena property
     * @param literal   a literal value
     * @throws DepoException
     */
    public void setProperty(com.hp.hpl.jena.rdf.model.Property property, String literal) throws DepoException;

    /**
     * Set the value of a property to a reference to another map instance.
     *
     * @param prop     the property
     * @param resource the MapRef refering to the target
     *
     * @throws DepoException
     */
    public void setProperty(PropertyRef prop, MapRef resource) throws DepoException;

    /**
     * Sets the value of a property to a reference to another map instance
     * @param property   a Jena property
     * @param resource   a map resource
     * @throws DepoException
     */
    public void setProperty(com.hp.hpl.jena.rdf.model.Property property, MapRef resource) throws DepoException;

    /**
     * Set the resources for this Instance.
     *
     * @param prop      the property
     * @param resources a Collection of InstanceRef objects to become resources
     *
     * @throws DepoException
     */
    public void setResources(Property prop, Collection resources) throws DepoException;

    /*
     *
     * @param uri
    public void setMaprefUri(String uri);
    */

    /**
     * @return the Cls for the order of this instance.
     */
    public Cls getOrder() throws DepoException;

    /**
     * Retruns a collection of Reference objects
     * @return
     * @throws DepoException
     */
    public Collection getReferences() throws DepoException;

    /**
     * Add the specified resources to the instance
     * @param resources  a collection of InstanceRefs pointing to the child resources
     * @param b true signifies to merge the resources with the exsting ones.
     */
    void addResources(Collection resources, boolean b) throws DepoException;

    /**
     * Remove the specifried resources from the instance
     * @param resources  a collection of InstanceRefs pointing to the child resources
     */
    void removeResources(Collection resources) throws DepoException;

    /**
     * Set the value for a Setting object, encrypting if necessary.
     * @param value
     * @throws org.opendepo.depo.DepoException
     */
    void setSettingValue(String value) throws DepoException;

    /**
     * @return a Collection of tags (String)
     */
    Collection getResourceTags();

    /**
     * set the tags
     * @param tags
     */
    public void setResourceTags(Collection tags);

    /**
     * @return a Collection of tags (String)
     */
    Collection getReferrerTags();

    /**
     * set the tags
     * @param tags
     */
    public void setReferrerTags(Collection tags);

    /**
     * Add a new resource tag.
     * @param name
     * @param description
     */
    public void addResourceTag(String name, String description);

    /**
     * Add a new referrer tag.
     * @param name
     * @param description
     */
    public void addReferrerTag(String name, String description);

    /**
     * Encrypt a value and set it as the property value
     * @param property RDF property
     * @param literal value
     * @throws org.opendepo.depo.DepoException
     */
    void setEncryptedProperty(com.hp.hpl.jena.rdf.model.Property property, String literal) throws DepoException;
}

