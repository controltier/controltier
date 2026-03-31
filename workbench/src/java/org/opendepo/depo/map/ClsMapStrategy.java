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
 * ClsMapStrategy.java
 *
 * Created on January 30, 2004, 2:10 PM
 * $Id: ClsMapStrategy.java 8702 2008-09-12 00:14:59Z gschueler $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import org.opendepo.depo.DepoException;

import java.util.Collection;
import java.util.List;


/**
 * Strategy for using the Types Model data.
 *
 * @author greg
 * @version $Revision: 8702 $
 */
public interface ClsMapStrategy extends MapStrategy {

    // Class operations
    Cls getOrder(ClsRef cls) throws DepoException;

    /**
     * get the URI of the Type with the given name
     *
     * @param name
     *
     * @return
     */
    String getTypeURI(String name);

    /**
     * return true if the cls exists
     *
     * @param maprefUri URI of the type
     *
     * @return true if it exists and has not been deleted
     */
    boolean clsExists(String maprefUri);

    void setAbstract(ClsRef cls, boolean b) throws DepoException;

    boolean isAbstract(ClsRef cls);

    void setUniqueInstanceNames(ClsRef cls, boolean b) throws DepoException;

    boolean isUniqueInstanceNames(ClsRef cls);

    Cls createCls(ClsDesc create, ClsRef parent, String comment) throws DepoException;

    Cls copyCls(ClsRef sourceCls, String newClsName, String comment) throws DepoException;

    Cls getCls(String maprefUri) throws DepoException;

    void deleteCls(ClsRef cls) throws DepoException;

    int getClsCount();

    int getDirectSubclassCount(ClsRef cls);

    Collection getDirectSubclasses(ClsRef cls);

    Collection getSubclasses(ClsRef cls);

    int getSubclassCount(ClsRef cls);

    Cls getSuperclass(ClsRef cls);

    boolean hasSuperclass(ClsRef child, ClsRef parent);

    Collection getSuperclasses(ClsRef cls) throws DepoException;

    void setVersionHistoryLocked(ClsRef cls, boolean locked) throws DepoException;

    boolean isVersionHistoryLocked(ClsRef cls) throws DepoException;

    /**
     * Return a ClsRevision for the given revision.
     *
     * @param revis the revision to retrieve
     *
     * @return a ClsRevision
     *
     * @throws DepoException
     */
    public ClsRevision getRevisionCls(Revis revis) throws DepoException;

    // Property operations
    /**
     * Returns true if a Property exists in the map
     */
    boolean propExists(String maprefUri);

    /**
     * return the name of the Cls
     */
    String getName(ClsRef cls);

    org.opendepo.depo.map.Property getProp(String maprefUri) throws DepoException;

    Cls getDomain(PropertyRef property) throws DepoException;

    void setDomain(PropertyRef property, ClsRef cls) throws DepoException;

    PropertyRange getRange(PropertyRef property) throws DepoException;

    void setRange(PropertyRef property, ClsRef cls);

    Collection getAllowedClses(PropertyRef property, ClsRef cls) throws DepoException;

    Collection getAllowedParents(PropertyRef property);

    Collection getAllowedValues(PropertyRef property);

    Collection getAllowedValues(PropertyRef property, ClsRef domain) throws DepoException;

    Collection getDefaultValues(PropertyRef property);

    Collection getDefaultValues(PropertyRef property, ClsRef domain) throws DepoException;

    void setDefaultValues(PropertyRef property, ClsRef domain, Collection instances) throws DepoException;

    void setDefaultValues(PropertyRef property, ClsRef domain, String[] values) throws DepoException;

    void setAllowedClses(PropertyRef property, ClsRef domain, Collection clses) throws DepoException;

    void setAllowedParents(PropertyRef property, Collection parents);

    void setAllowedValues(PropertyRef property, ClsRef domain, String[] values) throws DepoException;

    void setEnforceConstrainedValues(PropertyRef property, ClsRef domain, boolean b) throws DepoException;

    boolean isEnforceConstrainedValues(PropertyRef property, ClsRef domain) throws DepoException;

    Collection getProperties(ClsRef cls) throws DepoException;

    Collection getOwnProperties(ClsRef cls);

    public void setDocumentation(ClsRef cls, String doc) throws DepoException;


    /**
     * Import the types found in the model to the project
     *
     * @param in      the Model containing the input
     * @param replace if true, replace existing types with statements from the input data
     */
    public void importTypes(Model in, boolean replace) throws DepoException;


    /**
     * Import the types found in the model to the project
     *
     * @param in       the Model containing the input
     * @param replace  if true, replace existing types with statements from the input data
     * @param listener a listener to be notified when an entity is successfully imported
     */
    public void importTypes(Model in, boolean replace, ImportEntityListener listener) throws DepoException;


    /**
     * Return a tree structure of {@link java.util.Map} instances for the subclasses of the given class.
     *
     * @param cls a Cls ref
     *
     * @return a {@link java.util.Map} containing as keys the ClsMapRefs of all immediate subclasses of the cls Type,
     *         and as values Maps containing all of the ClsMapRefs as their subtypes and so on.  If a Type has no
     *         subclasses then the value will be an empty Map (not null).
     */
    public java.util.Map getSubClsTree(ClsRef cls) throws DepoException;

    /**
     * Return a tree structure of {@link java.util.Map} instances for the subclasses of the base class.
     *
     * @return a {@link java.util.Map} containing as keys the ClsMapRefs of all immediate subclasses of the base Type,
     *         and as values Maps containing all of the ClsMapRefs as their subtypes and so on.  If a Type has no
     *         subclasses then the value will be an empty Map (not null).
     */
    public java.util.Map getSubClsTree() throws DepoException;


    /**
     * Return a flat list of ClsMapRefs for the subclasses of the given class.
     *
     * @param cls a Cls ref
     *
     * @return a {@link java.util.Collection} containing the ClsMapRefs of all direct and indirect subclasses of the
     *         given Type.
     */
    public Collection getSubClsList(ClsRef cls) throws DepoException;

    /**
     * Return a flat list of ClsMapRefs for the subclasses of the base class.
     *
     * @return a {@link java.util.Collection} containing the ClsMapRefs of all direct and indirect subclasses of the
     *         base Type.
     */
    public Collection getSubClsList() throws DepoException;

    ////////////from merge//////////

    public Collection getAllowedParents(PropertyRef property, ClsRef cls) throws DepoException;//added

    public void setAllowedParents(PropertyRef property, ClsRef domain, Collection parents) throws DepoException;//added

    /**
     * Return a collection of Clses which match the given regular expression for the original author.
     */
    public Collection clsesForAuthor(String regex);


    /**
     * Search for all Types matching the given regular expression for their name.
     */
    public Collection clsesForName(String regex);

    /*
    * get the singletonAllowedClasses property
    */
    Collection getSingletonAllowedClses(PropertyRef property, ClsRef cls) throws DepoException;

    /**
     * Set the list of singleton allowed classes for a particular property and domain.
     *
     * @param property the property
     * @param domain   the domain class
     * @param clses    a collection of {@link ClsRef} instances
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    void setSingletonAllowedClses(PropertyRef property, ClsRef domain, Collection clses)
            throws DepoException;


    /**
     * Determins if childClsRef is one of the allowed classes for parentCls
     * @param property
     * @param parentCls
     * @param childClsRef
     * @return
     * @throws DepoException
     */
    boolean hasSingletonAllowedCls(PropertyRef property, ClsRef parentCls, ClsRef childClsRef)
            throws DepoException;

    /**
     * Get the set of all classes in the hierarchy which includes the given classes
     * @param uris URIs of types
     * @return all URIs of classes in the hierarchy of those types.
     * @throws org.opendepo.depo.DepoException
     */
    Collection getAllSuperclasses(Collection uris) throws DepoException;

    /**
     * Get a model containing the statements for the given type
     *
     * @param cls the type
     * @param input    the model to add statements to
     *
     * @return the model
     *
     * @throws org.opendepo.depo.DepoException
     */
    Model getTypeModel(ClsMapRef cls, Model input) throws DepoException;

    /**
     * Get a model containing the statements for all types listed
     *
     * @param uris  URIs of types
     * @param input the model to add statements to
     *
     * @return the input model
     *
     * @throws org.opendepo.depo.DepoException
     */
    Model getTypeModel(Collection uris, Model input) throws DepoException;

    /**
     * Import the types found in the model to the project
     *
     * @param in       the Model containing the input
     * @param replace  if true, replace the entire Types model with the contents of the input model
     * @param listener a listener for imported entities
     * @param mappingListener a listener to the mapping of imported URIs.
     */
    void importTypes(Model in, boolean replace, ImportEntityListener listener, ImportTypeMappingListener mappingListener)
        throws DepoException;

    /**
     * Inserts a Type from the input model without modification, given by the URI.
     *
     * If the Type alread exists, it is replaced completely by the input model statements.
     * @param in
     * @param uri
     */
    void insertType(Model in, String uri);

    /**
     * Removes an attribute from the Type.
     * @param cls
     * @param attribute
     * @throws org.opendepo.depo.DepoException
     */
    void removeAttribute(ClsRef cls, String attribute) throws DepoException;

    /**
     * Sets the attribute label for a property.
     * @param cls
     * @param prop
     * @param attribute
     * @throws org.opendepo.depo.DepoException
     */
    void setPropertyAttribute(ClsRef cls, com.hp.hpl.jena.rdf.model.Property prop, String attribute) throws DepoException;

    /**
     * Returns a Map of property URI to attribute name for the given class.
     * @param cls
     * @return
     */
    java.util.Map getPropertyAttributesMap(ClsRef cls);

    /**
     * Removes an attribute from the Type, for the given property.
     *
     * @param cls
     * @param propertyURI the property URI
     *
     * @throws org.opendepo.depo.DepoException
     */
    void removeAttributeForProperty(ClsRef cls, String propertyURI) throws DepoException;

    /**
     * Removes an attribute default from the Type.
     *
     * @param cls
     * @param attribute the attribute name
     *
     * @throws org.opendepo.depo.DepoException
     */
    void removeAttributeDefault(ClsRef cls, String attribute) throws DepoException;

    /**
     * Returns a Map of attribute name to default value for the given class.
     *
     * @param cls
     *
     * @return
     */
    java.util.Map getAttributeDefaultsMap(ClsRef cls);

    /**
     * Sets the default value  for an imported attribute.
     *
     * @param cls
     * @param prop
     * @param attribute
     *
     * @throws org.opendepo.depo.DepoException
     */
    void setAttributeDefault(ClsRef cls, String attribute, String value)
        throws DepoException;

    /**
     * Returns true if the given Type is a subtype of Assembly.
     * @param ref
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    boolean isAssemblySubtype(ClsRef ref) throws DepoException;

    /**
     * Change the Order of a Type and all subtypes.
     * @param cls the Type to change
     * @param ord the Order to change to
     * @throws org.opendepo.depo.DepoException
     */
    void changeClsOrder(ClsRef cls, ClsRef ord) throws DepoException;

    /**
     * Export the RDF for the given Type
     * @param cls
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    Model exportClsModel(ClsRef cls) throws DepoException;

    /**
     * Change the super type for a type to the given type.
     * @param child the input type
     * @param newParent the new supertype
     * @throws org.opendepo.depo.DepoException if either type does not exist, or if the supertype given is not the same order, or is actually a subtype of the input type
     *
     */
    void changeSuperCls(ClsRef child, ClsRef newParent) throws DepoException;

    /**
     * Returns a list of type names indicating the superclass tree of the specified type, starting from
     * the closest ancestor.
     * @param uri URI of the type
     * @return List of type names, from closest ancestor to farthest.
     * @throws org.opendepo.depo.DepoException
     */
    List getSuperclassesList(String uri) throws DepoException;

    /**
     * Return the URI of the nearest supertype to the specifed cls that overrides the given property.  This would include
     * the cls itself.
     * @param property
     * @param cls
     * @return URI of superclass, or the input class, that specifes a constraint on the given property. Returns null if none is found.
     */
    String findInheritedPropertyOverride(PropertyRef property, ClsRef cls) throws DepoException;

    /**
     * Remove any property constraints for the given property and domain class
     * @param property property ref
     * @param domain ref to domain cls
     * @throws org.opendepo.depo.DepoException if an error occurrs
     */
    void removePropertyConstraint(PropertyRef property, ClsRef domain) throws DepoException;
}
