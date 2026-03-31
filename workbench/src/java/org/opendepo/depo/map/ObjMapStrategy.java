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
 * ObjMapStrategy.java
 *
 * Created on January 30, 2004, 2:07 PM
 * $Id: ObjMapStrategy.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdf.model.Property;
import com.controltier.model.gen.InstanceFinder;
import com.controltier.model.gen.AttributesFinder;
import org.dom4j.Element;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.context.ContextPath;
import org.opendepo.utils.ProgressListener;
import org.opendepo.utils.rdql.QueryBuilder;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.document.ProjectDocumentOptions;
import org.apache.commons.collections.Predicate;

import java.util.Collection;
import java.util.Properties;


/**
 * Strategy for using the Object Model data.
 *
 * @author greg
 * @version $Revision: 9673 $
 */
public interface ObjMapStrategy extends MapStrategy, InstanceFinder, AttributesFinder {

    // Instance operations
    Cls getOrder(InstanceRef instance) throws DepoException;

    Instance createInstance(String name, ClsRef cls) throws DepoException;

    public boolean isInstanceNameUsed(String name, ClsRef cls) throws DepoException;

    void deleteInstance(InstanceRef instance) throws DepoException;

    boolean instanceExists(InstanceRef mapref) throws DepoException;

    /**
     * return the Instance for this mapref
     *
     * @param mapref the ref for the instance
     *
     * @return the Instance
     *
     * @throws DepoException
     */
    Instance getInstance(InstanceRef mapref) throws DepoException;

    /**
     * Returns an Instance to an object given a name and class
     *
     * @param name instance name
     * @param type type ref
     *
     * @return Single matching instance
     *
     * @throws DepoException if multiple matches or no match
     */
    Instance getInstance(final String name, final ClsRef type) throws DepoException;

    Collection getInstances(ContextPath cpath) throws DepoException;

    /**
     * Return a collection of {@link Instance} objects which match the given resourceType and instanceName
     */
    Collection getInstances(String resourceType, String instanceName) throws DepoException;

    Cls getType(InstanceRef instance) throws DepoException;

    void setType(InstanceRef instance, ClsRef type) throws DepoException;

    boolean hasType(ClsRef cls);

    String getDocumentation(InstanceRef instance);

    /**
     * Given a property which is a literal, return the value.
     *
     * @param instance
     * @param property
     *
     * @return
     */
    String getLiteralPropertyValue(final InstanceRef instance, final com.hp.hpl.jena.rdf.model.Property property);

    void setDocumentation(InstanceRef instance, String doc) throws DepoException;

    String getName(InstanceRef instance);

    void setName(InstanceRef instance, String name) throws DepoException;

    String getLocalName(InstanceRef instance);

    Collection getResources(InstanceRef instance);

    /**
     * Set a number of Instance resources as the values of the given property
     *
     * @param instance  the instance that is the subject
     * @param property  the property
     * @param resources a Collection of InstanceRef objects
     *
     * @throws DepoException
     */
    void setResources(InstanceRef instance, PropertyRef property, Collection resources) throws DepoException;

    Collection getReferers(InstanceRef instance);

    Collection getReferers(InstanceRef instance, PropertyRef property) throws DepoException;

    Collection getObjects(InstanceRef instance, PropertyRef property) throws DepoException;

    Collection getProperties(InstanceRef instance);

    void setProperty(InstanceRef instance, PropertyRef property, String literal) throws DepoException;

    void setProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property property, String literal) throws DepoException;

    void setProperty(InstanceRef instance, PropertyRef property, MapRef resource) throws DepoException;

    void setProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property property, MapRef resource) throws DepoException;
    Collection propertyValueRegexQuery(PropertyRef property, String regex);

    /**
     * Query for objects matching the given RDF property with the given regex case-insensitively, and being instances of
     * the type listed.
     *
     * @param cls      the cls ref
     * @param property the property
     * @param regex    the value of the property
     *
     * @return Collection of {@link org.opendepo.depo.map.Instance}s
     *
     * @throws DepoException if an error occurs
     */
    Collection propertyValueRegexQuery(ClsRef cls, PropertyRef property, String regex) throws DepoException;

    int getDirectInstanceCount(ClsRef cls);

    Collection getDirectInstances(ClsRef cls) throws DepoException;


    /**
     * Return a collection of InstanceRefs for all instances of the Types represented by ClsRefs stored in the clses
     * collection.
     */
    public Collection getDirectInstances(Collection clses);

    /**
     * Get all instances of the given type
     * @param cls
     * @return
     * @throws DepoException
     */
    Collection getInstances(ClsRef cls) throws DepoException;


    /**
     * Return a String value for the given property, or null if the property is not a string value or does not exist.
     */
    public String getStringProperty(InstanceRef instance, String propUri);

    int getInstanceCount(ClsRef cls) throws DepoException;

    void setVersionHistoryLocked(InstanceRef instance, boolean locked) throws DepoException;

    boolean isVersionHistoryLocked(InstanceRef instance) throws DepoException;

    public InstanceRevision getRevisionInstance(Revis revis) throws DepoException;

    /**
     * Import the objects found in the model to the project
     *
     * @param in      the Model containing the input
     * @param replace if true, replace existing objects with statements from the input data
     */
    public void importObjects(Model in, boolean replace);

    /**
     * Import the objects found in the model to the project
     *
     * @param in       the Model containing the input
     * @param replace  if true, replace existing objects with statements from the input data
     * @param listener a listener to be notified when an entity is successfully imported
     */
    public void importObjects(Model in, boolean replace, ImportEntityListener listener);

    /////////////from merge/////////////


    /**
     * Create a duplicate object with a different name
     *
     * @param instance the object to duplicate
     * @param name     the name of the new object
     */
    public Instance copyInstance(InstanceRef instance, String name) throws DepoException;

    /**
     * Create a duplicate object with a different name along with child resource relations. Optionally will copy parent
     * resource relations.
     *
     * @param instance
     * @param name
     * @param copyReferers
     *
     * @return
     *
     * @throws DepoException
     */
    public Instance copyInstance(InstanceRef instance, String name, boolean copyReferers) throws DepoException;


    public Collection propertyValueRegexQuery(String regex);//added

    /**
     * Return a collection of Instances which match the given regular expression for the name of the original author.
     */
    public Collection instancesForAuthor(String regex);


    /**
     * Return all Instances that match given type name for the regular expression.
     */
    public Collection instancesForType(String regex);

    /**
     * Write the DOM for the dataview of the target to the element.
     *
     * @param target  the target instance ref
     * @param prox    the proximity constraint
     * @param dir     the direction constraint. INTERNAL=0, EXTERNAL=1, BIDIRECTIONAL=2
     * @param element the DOM element to write to
     */
    public void createDataView(InstanceRef target, int prox, int dir, Element element) throws DepoException;

    /**
     * Given an instance reference and another model, return a model that strips out any dangling resource objects.
     *
     * @param instRef
     * @param revModel
     *
     * @return
     */
    Model purgeDanglingResources(InstanceRef instRef, Model revModel) throws DepoException;


    /**
     * Return the URIs of resources of the instance for a certain property.
     *
     * @param instance the instance
     * @param propUri  the URI of the property
     *
     * @return the URIs of the object resource for the property
     */
    Collection getResourcesProperty(InstanceRef instance, String propUri);

    /**
     * Return the URI of a resource of the instance for a certain property.
     *
     * @param instance the instance
     * @param propUri  the URI of the property
     *
     * @return the URI of the object resource for the property
     */
    String getResourceProperty(InstanceRef instance, String propUri);

    /**
     * Return a collection of Iinstances which have a certain property value
     *
     * @param propUri URI of the property
     * @param uri     URI of the object of the property
     *
     * @return Collection of Instances which match.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Collection instancesWithResourceProperty(String propUri, String uri) throws DepoException;

    /**
     * Return true if any Instances exist which have a certain property value
     *
     * @param propUri URI of the property
     * @param uri     URI of the object of the property
     *
     * @return true if there are instances which match.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    boolean instancesExistWithResourceProperty(String propUri, String uri) throws DepoException;

    /**
     * Return a collection of Iinstances which have a certain property value
     *
     * @param p the property
     * @param r object of the property
     *
     * @return Collection of Instances which match.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Collection instancesWithResourceProperty(com.hp.hpl.jena.rdf.model.Property p, Resource r)
        throws DepoException;

    /**
     * Return true if any Instances exist which have a certain property value
     *
     * @param p the property
     * @param r object of the property
     *
     * @return true if there are instances which match.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    boolean instancesExistWithResourceProperty(com.hp.hpl.jena.rdf.model.Property p, Resource r) throws DepoException;

    /**
     * Find instances which match a RDQL query.  The QueryBuilder object should set the key variable name, otherwise it
     * will default to "uri".  This variable should be used to catch the instances being queried for.
     *
     * @param query RDQL query object
     *
     * @return
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Collection instancesForQuery(QueryBuilder query, String key) throws DepoException;

    /**
     * Find instances which match a RDQL query.  The QueryBuilder object should set a ResultInterpreter object to
     * interpret the results.
     *
     * @param query RDQL query object
     *
     * @return
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    Collection queryObjects(QueryBuilder query) throws DepoException;

    /**
     * Perform a model change as specified in the encapsulated object. A boolean is returned which tells whether the
     * change was performed as specified. I.E. it is considered failure even if no change was made.
     *
     * @param change   encapsulation of a model change.
     * @param listener an optional ProgressListener.  All ProgressMessages reported to it will be instances of {@link
     *                 ModelChangeProgressMessage}
     *
     * @return true if the change completed successfully
     */
    boolean performChange(ModelChange change, ProgressListener listener) throws DepoException;

    /**
     * Perform all model changes in the collection. A boolean is returned which tells whether all of the changes were
     * performed as specified. I.E. it is considered failure even if no change was made.
     *
     * @param changes     Collection of ModelChange objects.
     * @param failFast    if true, the changes will be aborted at the first unsucessful change.
     * @param abortOnFail if true, changes will be aborted if failure ocurrs
     * @param listener    an optional ProgressListener.  All ProgressMessages reported to it will be instances of {@link
     *                    ModelChangeProgressMessage}
     *
     * @return true if the change completed successfully
     */
    boolean performChanges(Collection changes, boolean failFast, boolean abortOnFail, ProgressListener listener)
        throws DepoException;

    /**
     * Find objects which match the constraints.
     *
     * @param typeName                 name of type
     * @param replacementResourceNames names of replacement resources
     * @param proximity                proximity of replacement resources
     *
     * @return a Collection of {@link TargetMatchResult} objects.
     *
     * @throws org.opendepo.services.tasks.client1.C1TaskException
     *
     * @throws DepoException
     */
    Collection searchResourcesToBeReplaced(String typeName, Collection replacementResourceNames, int proximity)
        throws DepoException;

    Collection searchResourcesToBeReplaced(String typeName,
                                           Collection replacementResourceNames,
                                           int proximity,
                                           String targetUri) throws DepoException;

    /**
     * Search for resources of the given type and possible replacements for their resources.
     *
     * @param typeName  name of the type to search for (optional if targetUri is specified)
     * @param proximity only 1 for now
     * @param targetUri URI of the target resource if known
     *
     * @return a Collection of TargetMatchResults.
     *
     * @throws DepoException
     */
    Collection searchForReplacementResources(String typeName,
                                             int proximity,
                                             String targetUri) throws DepoException;

    /**
     * Adds a new Reference to Instance (should be an Assembly object).
     *
     * @param reference
     * @param instance
     */
    Reference addReference(ReferenceDesc reference, InstanceRef instance) throws DepoException;

    /**
     * Updates an existing Reference
     *
     * @param reference
     */
    void updateReference(Reference reference) throws DepoException;

    /**
     * Returns the specified Reference object
     *
     * @param reference <code>InstanceRef</code> value
     *
     * @return
     *
     * @throws DepoException
     */
    Reference getReference(final ReferenceRef reference) throws DepoException;

    /**
     * Returns the collection of <code>Reference</code> objects for the specified instance
     *
     * @param reference <code>InstanceRef</code> value
     *
     * @return
     *
     * @throws DepoException
     */
    Collection getReferences(final InstanceRef reference) throws DepoException;

    /**
     * Removes the specified Reference object  from the map
     *
     * @param reference <code>Reference</code> value
     *
     * @throws DepoException
     */
    void deleteReference(final ReferenceRef reference) throws DepoException;

    /**
     * Checks to see if Reference exists in Model
     *
     * @param reference <code>Reference</code> value
     *
     * @throws DepoException
     */
    boolean referenceExists(final ReferenceRef reference) throws DepoException;

    /**
     * Make a copy of an entity instance with specified name.
     *
     * @param instance      an <code>Instance</code> value
     * @param name          a <code>String</code> value
     * @param copyReferers  a flag signifying whether to copy referer objects
     * @param copyResources a flag signifying whether to copy the resources
     *
     * @return an <code>Instance</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    Instance copyInstance(InstanceRef instance, String name, boolean copyReferers, boolean copyResources)
        throws DepoException;


    /**
     * Add the specified resources to the instance
     * @param instance    the assembly object to which the child resources should be added
     * @param resources  a collection of InstanceRefs pointing to the child resources
     * @param merge    true means to merge resources with existing
     * @throws DepoException
     */
    void addResources(InstanceRef instance, Collection resources, boolean merge) throws DepoException;

    /**
     * Remove the specified child resources from the instance
     * @param instance the assembly object from which the child resources should be removed
     * @param resources  a collection of InstanceRefs pointing to the child resources
     * @throws DepoException
     */
    void removeResources(InstanceRef instance, Collection resources) throws DepoException;

    /**
     * Sets the settingValue property of the specified Setting instance.  The value will be
     * encrypted if the Setting instance has the settingValueEncrypted property.
     *
     * @param inst reference to the instance
     * @param value the value
     * @throws org.opendepo.depo.DepoException if the instance does not exist, or the instance is not a Setting-ordered instance
     */
    void setSettingValue(InstanceRef inst, String value) throws DepoException;

    /**
     * Return the value of the setting object.  Optionally decrypt it if it is encrypted.
     * @param inst reference to the entity
     * @param decrypt true to decrypt the value if it is encrypted.
     * @return the value of the setting
     * @throws org.opendepo.depo.DepoException
     */
    String getSettingValue(InstanceRef inst, boolean decrypt) throws DepoException;

    /**
     * List the URIs of instances which match the view constraints
     * @param targetUri target to start with
     * @param prox proximity to traverse
     * @param direction "internal" or "external"
     * @return Collection of String
     * @throws org.opendepo.depo.DepoException
     */
    Collection getViewInstances(String targetUri, int prox, String direction) throws DepoException;

    /**
     * Get the URIs of all classes in the hierarchy for the given instances
     * @param uris URIs of objects
     * @return URIs of classes
     * @throws org.opendepo.depo.DepoException
     */
    Collection getClassesForInstances(Collection uris) throws DepoException;

    /**
     * Get a model containing the statements for the given resource
     * @param instance the instance
     * @param input the model to add statements to
     * @return the model
     * @throws org.opendepo.depo.DepoException
     */
    Model getInstanceModel(InstanceRef instance, Model input) throws DepoException;

    /**
     * Get a model containing the statements for all instances listed
     * @param uris URIs of instances
     * @param input the model to add statements to
     * @return the input model
     * @throws org.opendepo.depo.DepoException
     */
    Model getInstanceModel(Collection uris, Model input) throws DepoException;

    /**
     * Get the set of URIs for resources which are objects of the given property, for all the uris as subjects
     * @param uris instance URIs
     * @param prop
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    Collection getResourceProperties(Collection uris, com.hp.hpl.jena.rdf.model.Property prop) throws DepoException;

    /**
     * Return true if a pattern with the given name is installed.
     * @param patternName
     * @return
     */
    boolean isPatternInstalled(String patternName);

    /**
     * List the installed Patterns.
     * @return Collection of {@link Pattern} instances.
     */
    Collection listInstalledPatterns();

    /**
     * Install a pattern defined in a model.
     * @param patt
     * @throws org.opendepo.depo.DepoException
     */
    void installPattern(Model patt) throws DepoException;

    /**
     * List the URIs of instances which match the view constraints
     *
     * @param targetUri target to start with
     * @param prox      proximity to traverse
     * @param direction "internal" or "external"
     * @param excludedOrderUri URI of an order to exclude. Any instances with this order are skipped.
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     */
    Collection getViewInstances(String targetUri, int prox, String direction, String excludedOrderUri) throws DepoException;

    /**
     * List the installed Patterns.
     *
     * @return Collection of {@link Pattern} instances.
     */
    Pattern getInstalledPattern(String patternName);

    /**
     * Remove a Pattern.
     * @param patternName name of the pattern that is installed.
     * @throws org.opendepo.depo.DepoException
     * @throws org.opendepo.services.metadata.WorkbenchPluginException
     * @throws org.opendepo.services.mbuilder.MbuilderException
     */
    void removePattern(String patternName) throws DepoException, WorkbenchPluginException, MbuilderException;

    /**
     * Get a collection of strings referenced by a property
     *
     * @param instance the instannce ref
     * @param propUri     the property URI
     *
     * @return a Collection of strings.
     */
    Collection getStringsProperty(InstanceRef instance, String propUri);

    /**
     * Get a collection of strings referenced by a property
     * @param instance the instannce ref
     * @param prop the property
     * @return a Collection of strings.
     */
    Collection getStringsProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop);

    /**
     * Add a single new tag to the instance, creating the tag if it does not exist, for the given property
     * @param instance the instance ref
     * @param prop the Property to set for the instance (e.g.: resources_tag)
     * @param tagname tag name
     * @param desc tag description
     */
    void addTag(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, String tagname, String desc);

    /**
     * Set the property for the instance to all the given strings.
     * @param instance
     * @param prop
     * @param strings
     */
    void setStringsProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, Collection strings);

    /**
     * Get a list of all current tags.
     * @return a Map from tagname to description
     */
    java.util.Map listTags();

    /**
     * Get a list of resource URIs that are suggested resource matches for the instance
     * @param instance the instance ref
     * @return Collection of String
     * @throws org.opendepo.depo.DepoException
     */
    Collection getSuggestedResources(InstanceRef instance) throws DepoException;

    /**
     * Get a list of referrer URIs that are suggested referrer matches for the instance
     *
     * @param instance the instance ref
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     */
    Collection getSuggestedReferrers(InstanceRef instance) throws DepoException;

    /**
     * Get a list of referrer URIs that are suggested referrer matches for the instance
     *
     * @param instance the instance ref
     * @param possibleUris a collection of URIs to match against
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     */
    Collection getSuggestedReferrers(InstanceRef instance, Collection possibleUris) throws DepoException;

    /**
     * Return the Boolean value of a property, or null.
     * @param instance instance ref
     * @param propUri URI of the property
     * @return Boolean or null if the property does not exist
     */
    Boolean getBooleanProperty(InstanceRef instance, String propUri);

    /**
     * Add a set of tags to the instance, creating them if it does not exist, for the given property
     *
     * @param instance the instance ref
     * @param prop     the Property to set for the instance (e.g.: resources_tag)
     * @param tags     map from tagname to description
     */
    void addTags(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, java.util.Map tags);

    /**
     * Remove a single new tag to the instance, for the given property
     *
     * @param instance the instance ref
     * @param prop     the tag Property for the instance (e.g.: resources_tag)
     * @param tagname  tag name
     */
    void removeTag(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, String tagname);

    /**
     * Remove a set of tags from the instance, for the given property
     *
     * @param instance the instance ref
     * @param prop     the tag Property for the instance (e.g.: resources_tag)
     * @param tags     tags to remove
     */
    void removeTags(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, Collection tags);

    /**
     * Write the DOM for the dataview of all the targets to the element
     *
     * @param targets  the target instance refs
     * @param element the DOM element to write to
     */
    void createDataViewElements(Collection targets, Element element) throws DepoException;


    /**
     * Looks up the attributes for the instance
     * @param instance   Target instance ref
     * @return Map containing attributes with a {@link java.util.List} of {@link String} values
     * @throws DepoException
     */
    java.util.Map<String,java.util.List<String>> lookupEntityAttributes(final InstanceRef instance) throws DepoException;

    /**
     * Write the properties for the targets to the Properties object
     *
     * @param targets the target instance refs
     * @param props the Properties object to write to
     */
    void renderPropertyView(Collection targets, Properties props) throws DepoException;


    /**
     * Returns true if the given resource is allowed to be a resource of the instance.
     * @param instance
     * @param resource
     * @param doAssert if true, throw exception when the resource is not allowed
     * @return
     * @throws DepoException
     * @throws DefaultObjMapStrategy.DisallowedResourceException if doAssert is true and the resources is not allowed.
     */
    boolean isAllowedResource(InstanceRef instance, InstanceRef resource, boolean doAssert) throws DepoException,
                                                                                          DefaultObjMapStrategy.DisallowedResourceException;


    /**
     * Returns true if the given instance is allowed to be a referrer of the resource.
     *
     * @param instance
     * @param resource
     * @param doAssert if true, throw an exception when the referrer is not allowed
     *
     * @return
     *
     * @throws DepoException
     * @throws DefaultObjMapStrategy.DisallowedResourceException if doAssert is true, and the referrer is not allowed
     */
    boolean isAllowedReferrer(InstanceRef instance, InstanceRef resource, boolean doAssert) throws DepoException,
                                                                                 DefaultObjMapStrategy.DisallowedResourceException;

    /**
     * Query for objects matching the given RDF Property with the given regular expression.
     * @param property RDF property to query for
     * @param regex regular expression to match
     * @return a Collection of Instance objects.
     */
    Collection propertyValueRegexQuery(Property property, String regex);

    /**
     * Returns a list of resource URIs for the input entity.
     * @param instance
     * @return a Collection of URI Strings
     */
    Collection listResourceUris(InstanceRef instance) throws DepoException;

    /**
     * Returns a list of referrer URIs for the input entity.
     *
     * @param instance
     *
     * @return a Collection of URI Strings
     */
    Collection listReferrerUris(InstanceRef instance) throws DepoException;

    /**
     * Add the specified resources to the instance
     * @param instance    the assembly object to which the child resources should be added
     * @param resources  a collection of InstanceRefs pointing to the child resources
     * @param merge    true means to merge resources with existing
     * @param replaceSingletons if merge is true and replaceSingletons is true, evaluate the singleton constraints filled by
     * existing resources, and replace the resources in those slots with any from the input resources that also fill those constraints.
     * @throws org.opendepo.depo.DepoException
     */
    void addResources(InstanceRef instance, Collection resources, boolean merge, boolean replaceSingletons)
        throws DepoException;

    /**
     * find any matching resources that are dependencies of the entity
     *
     * @param entity
     * @param match predicate for evaluating whether a resource matches
     *
     * @return
     */
    Collection findDependencies(InstanceRef entity, Predicate match) throws DepoException;

    /**
     * Query for objects matching the given RDF property with the given Regex, and being instances of one of the
     * set of types listed
     * @param clses a collection of {@link ClsMapRef} objects
     * @param property RDF property
     * @param regex regex to match
     * @param ignorecase if true, ignore case on regex match
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    Collection propertyValueRegexQuery(Collection clses, Property property,
                                                           String regex, boolean ignorecase) throws DepoException;

    /**
     * Query for objects matching the given RDF property with the given value, and being instances of one of the set of
     * types listed
     *
     * @param clses      a collection of {@link ClsMapRef} objects
     * @param property   RDF property
     * @param value      exact value to match if isRegex is false, otherwise a regular expression to match
     * @param isRegex    if true, use parameter value as a regular expression
     * @param ignorecase if true, ignore case when regular expression match
     *
     * @return Collection of {@link Instance} objects
     *
     * @throws org.opendepo.depo.DepoException if an error occurs
     */
    Collection propertyValueQuery(Collection clses,
                                                      Property property,
                                                      String value,
                                                      boolean isRegex,
                                                      boolean ignorecase) throws DepoException;

    /**
     * Query for objects matching the given RDF property with the given value, and being instances of the type listed
     *
     * @param cls the cls ref
     * @param property the property
     * @param value the value of the property
     * @param isRegex if true, treat value as a regex
     * @param ignorecase if true, treat a regex as case-insensitive
     * @return Collection of {@link Instance}s
     * @throws org.opendepo.depo.DepoException if an error occurs
     */
    Collection propertyValueQuery(ClsRef cls,
                                                      PropertyRef property,
                                                      String value,
                                                      boolean isRegex,
                                                      boolean ignorecase) throws DepoException;

    /**
     * Query for objects of a certain Type matching the RDF Property with an exact value or regular
     * expression.
     *
     * @param cls        cls
     * @param property   RDF property to query for
     * @param value      to match
     * @param isRegex    if true, treat value as a regular expression
     * @param ignorecase if true, ignore the type case when matching the regular expression
     *
     * @return a Collection of Instance objects.
     * @throws DepoException if an error occurs
     */
    Collection propertyValueQuery(ClsRef cls,
                                                      Property property,
                                                      String value,
                                                      boolean isRegex,
                                                      boolean ignorecase) throws DepoException;

    /**
     * Return a collection of Instances for all instances of the Types represented by ClsRefs stored in the clses
     * collection.
     * @param clses the classes
     * @param filters a collection of additional QueryFilter instances to apply
     */
    Collection getDirectInstances(Collection clses, Collection filters);

    /**
     * Get all instances of the given class and its subclasses.  apply any filters to as necessary
     * @param cls class
     * @param filters filters
     * @return collection of Instances
     * @throws org.opendepo.depo.DepoException
     */
    Collection getInstances(ClsRef cls, Collection filters) throws DepoException;

    /**
     * Return a collection of referrers for the instance, filtered with the given filters
     * @param instance target instance
     * @param filters filters used on referrers of the instance
     * @return Collection of Instance objects
     */
    Collection getReferers(InstanceRef instance, Collection filters);

    /**
     * Return a collection of resources for the instance, filtered with the given filters
     * @param instance target instance
     * @param filters filters used on resources of the instance
     * @return Collection of Instance objects
     */
    Collection getResources(InstanceRef instance, Collection filters);

    /**
     * Sets the property value of the specified instance, the value will be encrypted.
     *
     * @param inst  reference to the instance
     * @param prop the property.
     * @param value the value
     *
     * @throws org.opendepo.depo.DepoException if the instance does not exist, or the instance is not a Setting-ordered instance
     */
    void setEncryptedValue(InstanceRef inst, Property prop, String value) throws DepoException;

    /**
     * Return a string value and optionally decrypt it.
     * @param instance
     * @param propUri
     * @param decrypt
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    String getStringProperty(InstanceRef instance, String propUri, boolean decrypt) throws DepoException;

    /**
     * Write the DOM for the project document of the target to the element.
     *
     * @param target  the target instance ref
     * @param options the options
     * @param element the root DOM element to write to
     */
    void createProjectDocumentView(InstanceRef target, ProjectDocumentOptions options, Element element) throws DepoException;

    /**
     * Write the DOM for the project document of the target to the element.
     *
     * @param resources  the target instance refs
     * @param options the project document generation options
     * @param element the root DOM element to write to
     */
    void createProjectDocumentView(Collection<InstanceRef> resources, ProjectDocumentOptions options, Element element) throws DepoException;
}
