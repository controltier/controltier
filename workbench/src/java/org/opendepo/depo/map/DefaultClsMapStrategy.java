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
 * DefaultClsMapStrategy.java
 *
 * Created on January 30, 2004, 2:14 PM
 * $Id: DefaultClsMapStrategy.java 9980 2010-05-14 01:39:54Z gschueler $
 */

package org.opendepo.depo.map;


import com.controltier.shared.reports.Constants;
import com.controltier.shared.reports.ReportAgent;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.hp.hpl.jena.vocabulary.XSD;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.query.*;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.metadata.DeltaType;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.version.VersionFacility;
import org.opendepo.utils.Iterators;
import org.opendepo.utils.Mapper;
import org.opendepo.utils.ModelHelper;

import java.util.*;


/**
 * @author greg
 * @version $Revision: 9980 $
 */
public class DefaultClsMapStrategy implements ClsMapStrategy {
    static Logger logger = Logger.getLogger(DefaultClsMapStrategy.class);


    ExtKnowledgeMap knowledgeMap;

    /**
     * Creates a new instance of DefaultClsMapStrategy
     */
    public DefaultClsMapStrategy(ExtKnowledgeMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    /**
     * Creates a new instance of DefaultClsMapStrategy
     */
    public DefaultClsMapStrategy() {
    }

    private String clsMaprefUri(String name) {
        return Workbench.getTypeUri(getKnowledgeMap().getProject(), name);
    }

    private String clsMaprefUri(ClsRef ref) {
        return clsMaprefUri(ref.getName());
    }

    private ClsMapRef clsMapRef(ClsRef ref) {
        String uri = clsMaprefUri(ref);
        return Utility.clsMapRef(ref.getName(), uri);
    }

    public void setKnowledgeMap(ExtKnowledgeMap extKnowledgeMap) {
        this.knowledgeMap = extKnowledgeMap;
    }

    public ExtKnowledgeMap getKnowledgeMap() {
        return knowledgeMap;
    }


    public boolean clsExists(String maprefUri) {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model history = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : tMod;
        Workbench.readlock(history);
        try {
            boolean exists = false;
            try {
                Resource clsResource = tMod.getResource(maprefUri);

                exists = tMod.contains(clsResource, RDF.type, RDFS.Class);
            } catch (RDFException e) {
                logger.error("Map error while while checking for existence of class with maprefUri: "
                             + maprefUri + ". Error: " + e.getMessage());
            }
            logger.debug("Type exists? (" + maprefUri + "): " + exists);
            return exists;
        } finally {
            Workbench.unlockread(history);
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * //TODO: reevaluate this code, i believe there are problems here..version-history!
     *
     * @impl Write Types
     */
    public Cls copyCls(ClsRef sourceCls, String newClsName, String comment) throws DepoException {
        String newClsMaprefUri = Workbench.getTypeUri(getKnowledgeMap().getProject(), newClsName);

        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            if (clsExists(newClsMaprefUri)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR, "The new class name is already taken");
            }

            // lookup parent class of sourceCls
            Cls srcCls = getKnowledgeMap().getCls(clsMaprefUri(sourceCls));
            Cls parentCls = getKnowledgeMap().getSuperclass(sourceCls);

            // create a new class with the supertype of the source class, and
            // a copy of the source class's properties
            Cls newCls = createClsCopyProps(Utility.clsDesc(newClsName,
                                                            parentCls.getName(),
                                                            parentCls.getOrderName(),
                                                            srcCls.isAbstract(),
                                                            srcCls.isUniqueInstanceNames(),
                                                            comment),
                                            parentCls,
                                            comment,
                                            srcCls);


            Resource newClsResource = tMod.getResource(newCls.getMaprefUri());


            getKnowledgeMap().changedType(newClsResource);
            commit = true;
            return newCls;
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }
    
    /*
     * Class management methods
     */

    /**
     * Duplicate all the OverriddingProperty properties with the domain of the source Cls to new OverriddingProperty
     * instances with the domain of the second class.
     *
     * @param newClsName        Name of the new Cls (name is used in construction of the URI for the new property)
     * @param sourceClsResource Copy OverridingProperties with the domain of this cls resource
     * @param dest              the Cls to be the domain of the new properties
     * @param tMod              the model
     *
     * @throws DepoException
     */
    private void copyOverridingProperties(String newClsName, Resource sourceClsResource, Resource dest, Model tMod)
        throws DepoException {
        logger.debug("copyOverridingProperties for new cls: " + newClsName + ", from source: " + sourceClsResource);

        // find all triples where sourceCls is the object
        Selector selector = new SimpleSelector(null, Protege.domain, sourceClsResource);
        StmtIterator iter = tMod.listStatements(selector);
        HashMap hm = new HashMap();
        while (iter.hasNext()) {
            Statement stmt = iter.nextStatement();
            Resource subject = stmt.getSubject();
            // Check to see if it is an overridden property. If yes, ...
            if (subject.hasProperty(RDF.type, Protege.OverridingProperty) &&
                subject.hasProperty(Protege.overriddenProperty)) {
                Statement overridenStmt = subject.getRequiredProperty(Protege.overriddenProperty);
                Resource overriddenPropRes = overridenStmt.getResource();
                String overriddenPropResLocalName = overriddenPropRes.getLocalName();
                // format the property name: className-label + "_" + propName-label
                String overriddenPropUri = Protege.getURI() + newClsName + "_" + overriddenPropResLocalName;
                logger.debug("copyCls() generating overriddenPropUri: " + overriddenPropUri);
                Resource newClsOverriddenPropResource = tMod.createResource(overriddenPropUri);
                //getKnowledgeMap().createdType(newClsOverriddenPropResource);
                hm.put(subject, newClsOverriddenPropResource);
            }
        }

        for (Iterator ik = hm.keySet().iterator(); ik.hasNext();) {

            Resource subject = (Resource) ik.next();
            Resource newClsOverriddenPropResource = (Resource) hm.get(subject);
            tMod.add(newClsOverriddenPropResource, Protege.domain, dest);
            tMod.add(dest, Types.propertyOverride, newClsOverriddenPropResource);
            logger.debug("Added over riding statemnt. (" + newClsOverriddenPropResource + ","
                         + Protege.domain + ", " + dest.getURI() + " )");
            // get the Protege.overriddenProperty
            StmtIterator stiter = subject.listProperties();
            while (stiter.hasNext()) {
                Statement pstmt = stiter.nextStatement();
                if (pstmt.getPredicate().equals(Protege.domain) && pstmt.getResource().equals(sourceClsResource)) {
                    //elide
                } else {
                    tMod.add(newClsOverriddenPropResource, pstmt.getPredicate(), pstmt.getObject());
                }
                logger.debug("Added over riding statemnt. (" + newClsOverriddenPropResource + ","
                             + pstmt.getPredicate() + ", " + pstmt.getObject() + " )");
            }

        }
        logger.debug("returning from copyOverridingProperties");
    }

    private void verifyNewClsName(String name) throws DepoException {
        if (null == name) {
            throw new NullPointerException("Class name cannot be null");
        }

        if (!name.matches(DepoConstants.TYPE_REGEXP_MATCH)) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_COPY_ERROR,
                                    "Name for Type is invalid: " + name);
        }
    }

    /**
     * @impl Write Types
     */
    public Cls createCls(ClsDesc thecls, ClsRef parent, String comment) throws DepoException {
        return createClsCopyProps(thecls, parent, comment, parent);
    }

    /**
     * Create a new Cls with a parent class, and copy the properties of a third class.
     *
     * @param thecls         new class desc
     * @param parent         the parent class
     * @param comment        the comment
     * @param propsSourceCls the class from which the properties are copied
     *
     * @return
     *
     * @throws DepoException
     */
    Cls createClsCopyProps(ClsDesc thecls, ClsRef parent, String comment, ClsRef propsSourceCls) throws DepoException {
        String name = thecls.getName();
        verifyNewClsName(name);
        String maprefUri = getKnowledgeMap().getTypeURI(name);
        Resource clsResource = null;
        Cls newCls = null;
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            if (clsExists(maprefUri)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR, "The Type already exists");
            }
            try {
                Resource parentResource = tMod.getResource(clsMaprefUri(parent));
                clsResource = tMod.createResource(maprefUri, RDFS.Class)
                    .addProperty(RDFS.label, name)
                    .addProperty(RDFS.subClassOf, parentResource);
                clsResource.addProperty(Protege.role, thecls.isAbstract() ? "abstract" : "concrete");
                clsResource.addProperty(Types.uniqueInstanceNames, thecls.isUniqueInstanceNames());
                clsResource.addProperty(RDFS.comment, comment);
                clsResource.addProperty(Types.order, parentResource.getProperty(Types.order).getResource());

                Resource propsSourceRes = tMod.getResource(clsMaprefUri(propsSourceCls));

                newCls = buildEntityCls(clsResource.toString(), name);

                logger.debug("Created new class: " + name);
            } catch (RDFException e) {
                logger.error("Error creating class: " + e.getMessage(), e);
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR, 0, e.getMessage());
            }
            // return instance of Cls
            getKnowledgeMap().createdType(clsResource);
            commit = true;
            ReportAgent.logTypeInfo(getKnowledgeMap().getProject().getName(),
                                   getKnowledgeMap().getDeltaContext().getAuthor(),
                                   name,
                                   "Create Type",
                                   Constants.ActionType.CREATE,
                                   getKnowledgeMap().getDeltaContext().getComment());
            return newCls;
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }


    /**
     * @impl Write Types
     */
    public void deleteCls(ClsRef cls) throws DepoException {
        Resource clsResource = null;
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : tMod;
        Workbench.readlock(histMod);
        boolean commit = false;
        try {
            try {
                clsResource = tMod.getResource(clsMaprefUri(cls));
                getKnowledgeMap().assertHistoryUnlocked(histMod, clsResource);

                StmtIterator oprops = tMod.listStatements(clsResource, Types.propertyOverride, (RDFNode) null);
                ArrayList l = new ArrayList();
                while (oprops.hasNext()) {
                    l.add(oprops.nextStatement().getResource());
                }
                tMod.remove(oprops);
                
                // remove all of its properties safely
                StmtIterator props = tMod.listStatements(Workbench.safeSelector(clsResource, null, (RDFNode) null));

                tMod.remove(props);
                
                // remove the overridden properties associated with this class
                // safely
                for (Iterator i = l.iterator(); i.hasNext();) {

                    Resource resourcesProp = (Resource) i.next();
                    if (resourcesProp.hasProperty(RDF.type, Protege.OverridingProperty)) {
                        props = tMod.listStatements(Workbench.safeSelector(resourcesProp, null, (RDFNode) null));
    
                        tMod.remove(props);
                    }

                }


                /*
                 * TODO: Check for subclasses
                 */
                getKnowledgeMap().deletedType(clsResource);
                commit = true;
                ReportAgent.logTypeInfo(getKnowledgeMap().getProject().getName(),
                                       getKnowledgeMap().getDeltaContext().getAuthor(),
                                       cls.getName(),
                                       "Delete Type",
                                       Constants.ActionType.DELETE,
                                       getKnowledgeMap().getDeltaContext().getComment());
            } catch (RDFException e) {
                logger.error("Error removing class");
                logger.debug(e.toString());
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_DELETE_ERROR, 0, e.toString());
            }
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }

    /**
     * Removes an attribute from the Type, for the given property.
     *
     * @param cls
     * @param propertyURI the property URI
     *
     * @throws DepoException
     */
    public void removeAttributeForProperty(ClsRef cls, String propertyURI) throws DepoException {
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsres = tMod.getResource(clsMaprefUri(cls));
            HashMap curAttrs = new HashMap();
            for (NodeIterator ni = tMod.listObjectsOfProperty(clsres, KM.attribute); ni.hasNext();) {
                RDFNode node = ni.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource attr = (Resource) node.as(Resource.class);
                    com.hp.hpl.jena.rdf.model.Resource aprop = attr.getRequiredProperty(KM.attribute_property)
                        .getResource();
                    curAttrs.put(aprop.getURI(), attr);
                    if(propertyURI.equals(aprop.getURI())){
                        ni.close();
                        break;
                    }
                }
            }
            if (curAttrs.containsKey(propertyURI)) {
                Resource attr = (Resource) curAttrs.get(propertyURI);
                tMod.removeAll(clsres, KM.attribute, attr);
                attr.removeProperties();
                getKnowledgeMap().changedType(clsres);

            } else {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "No named attribute exists for the Type and Property.");
            }
            commit = true;
        } finally {

            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }
    }

    /**
     * Removes an attribute from the Type.
     * @param cls
     * @param attribute the attribute name
     * @throws DepoException
     */
    public void removeAttribute(ClsRef cls, String attribute) throws DepoException{
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsres = tMod.getResource(clsMaprefUri(cls));
            HashMap curAttrs = new HashMap();
            HashMap labels = new HashMap();
            for (NodeIterator ni = tMod.listObjectsOfProperty(clsres, KM.attribute); ni.hasNext();) {
                RDFNode node = ni.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource attr = (Resource) node.as(Resource.class);
                    com.hp.hpl.jena.rdf.model.Resource aprop = attr.getRequiredProperty(KM.attribute_property)
                        .getResource();
                    curAttrs.put(aprop.getURI(), attr);
                    labels.put(attr.getRequiredProperty(RDFS.label).getString(), aprop.getURI());
                }
            }
            if(labels.containsKey(attribute)){
                Resource attr = (Resource) curAttrs.get(labels.get(attribute));
                tMod.removeAll(clsres, KM.attribute, attr);
                attr.removeProperties();
                getKnowledgeMap().changedType(clsres);

            }else{
                logger.warn("removeAttribute: No attribute named '" + attribute + "' exists for the Type.");
            }
            commit=true;
        }finally{

            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }
    }

    /**
     * Removes an attribute default from the Type.
     *
     * @param cls
     * @param attribute the attribute name
     *
     * @throws DepoException
     */
    public void removeAttributeDefault(ClsRef cls, String attribute) throws DepoException {
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsres = tMod.getResource(clsMaprefUri(cls));
            HashMap curAttrs = new HashMap();
            HashMap labels = new HashMap();
            for (NodeIterator ni = tMod.listObjectsOfProperty(clsres, KM.attribute_default); ni.hasNext();) {
                RDFNode node = ni.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource attr = (Resource) node.as(Resource.class);
                    curAttrs.put(attr.getRequiredProperty(RDFS.label).getString(), attr);
                }
            }
            if (curAttrs.containsKey(attribute)) {
                Resource attr = (Resource) curAttrs.get(attribute);
                tMod.removeAll(clsres, KM.attribute_default, attr);
                attr.removeProperties();
                getKnowledgeMap().changedType(clsres);

            } else {
                logger.warn("removeAttributeDefault: No default for the  attribute '" + attribute + "' exists for the Type");
            }
            commit = true;
        } finally {

            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }
    }

    /**
     * Returns a Map of property URI to attribute name for the given class.
     * @param cls
     * @return
     */
    public java.util.Map getPropertyAttributesMap(ClsRef cls){
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource clsres = tMod.getResource(clsMaprefUri(cls));
            return  getAttributeMap(clsres);

        }finally{
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Returns a Map of attribute name to default value for the given class.
     *
     * @param cls
     *
     * @return
     */
    public java.util.Map getAttributeDefaultsMap(ClsRef cls) {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource clsres = tMod.getResource(clsMaprefUri(cls));
            return getAttributeDefaultMap(clsres);

        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }
    /**
     * NOTE: does no locking. Reads the attributes for the Type resource and returns a Map, inheriting attributes from
     * super types.
     *
     * @param clsres the Type resource
     * @return Map from property URI to attribute name.
     */
    private java.util.Map getAttributeMap(Resource clsres) {
        return getAttributeMap(clsres, getInheritedAttributeMap(clsres));
    }

    /**
     * NOTE: does no locking. Reads the attributes for the Type resource and returns a Map, using a
     * supplied map of inherited attributes.
     *
     * @param clsres the Type resource
     * @param inheritedAttributes map of inherited attributes for the type
     * @return Map from property URI to attribute name.
     */
    private java.util.Map getAttributeMap(Resource clsres, java.util.Map inheritedAttributes) {
        Model tMod = clsres.getModel();
        HashMap curAttrs = new HashMap(inheritedAttributes);
        for (NodeIterator ni = tMod.listObjectsOfProperty(clsres, KM.attribute); ni.hasNext();) {
            RDFNode node = ni.nextNode();
            if (node.canAs(Resource.class)) {
                Resource attr = (Resource) node.as(Resource.class);
                if (attr.hasProperty(RDF.type, KM.Attribute)) {
                    com.hp.hpl.jena.rdf.model.Resource aprop = attr.getRequiredProperty(KM.attribute_property)
                        .getResource();
                    curAttrs.put(aprop.getURI(), attr.getRequiredProperty(RDFS.label).getString());
                }
            }
        }
        return curAttrs;
    }

    /**
     * NOTE: does no locking. Reads the attributes for the Type resource and returns a Map, inheriting attributes from
     * super types.
     *
     * @param clsres the Type resource
     *
     * @return Map from property URI to attribute name.
     */
    private java.util.Map getInheritedAttributeMap(Resource clsres) {
        Model tMod = clsres.getModel();
        HashMap curAttrs = new HashMap();
        List superclses = getSuperclassesResourceList(clsres);
        //remove first element which is the target type
        if(superclses.size()>0){
            superclses.remove(0);
        }
        Collections.reverse(superclses);
        //iterate for superclasses, starting at the last (farthest) to the first (closest)
        for (Iterator i = superclses.iterator(); i.hasNext();) {
            Resource sup = (Resource) i.next();
            for (NodeIterator ni = tMod.listObjectsOfProperty(sup, KM.attribute); ni.hasNext();) {
                RDFNode node = ni.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource attr = (Resource) node.as(Resource.class);
                    if (attr.hasProperty(RDF.type, KM.Attribute)) {
                        com.hp.hpl.jena.rdf.model.Resource aprop = attr.getRequiredProperty(KM.attribute_property)
                            .getResource();
                        curAttrs.put(aprop.getURI(), attr.getRequiredProperty(RDFS.label).getString());
                    }
                }
            }
        }

        return curAttrs;

    }

    /**
     * NOTE: does no locking. Reads the attributes for the Type resource and returns a Map.
     *
     * @param clsres the Type resource
     *
     * @return Map from property URI to attribute name.
     */
    private java.util.Map getAttributeDefaultMap(Resource clsres) {
        return getAttributeDefaultMap(clsres, getInheritedAttributeDefaultMap(clsres));
    }


    /**
     * NOTE: does no locking. Reads the attributes for the Type resource and returns a Map.
     *
     * @param clsres the Type resource
     *
     * @return Map from property URI to attribute name.
     */
    private java.util.Map getAttributeDefaultMap(Resource clsres, java.util.Map inheritedAttributeDefaults) {
        Model tMod = clsres.getModel();
        HashMap curAttrs = new HashMap(inheritedAttributeDefaults);
        HashMap labels = new HashMap();

        for (NodeIterator ni = tMod.listObjectsOfProperty(clsres, KM.attribute_default); ni.hasNext();) {
            RDFNode node = ni.nextNode();
            if (node.canAs(Resource.class)) {
                Resource attr = (Resource) node.as(Resource.class);
                if (attr.hasProperty(RDF.type, KM.AttributeDefault)) {

                    curAttrs.put(attr.getRequiredProperty(RDFS.label).getString(),
                                 attr.getRequiredProperty(KM.attribute_default_value).getString());
                }
            }

        }
        return curAttrs;
    }
    /**
     * NOTE: does no locking. Reads the attributes for the Type resource and returns a Map.
     *
     * @param clsres the Type resource
     *
     * @return Map from property URI to attribute name.
     */
    private java.util.Map getInheritedAttributeDefaultMap(Resource clsres) {
        Model tMod = clsres.getModel();
        HashMap curAttrs = new HashMap();
        HashMap labels = new HashMap();

        List superclses = getSuperclassesResourceList(clsres);

        if (superclses.size() > 0) {
            superclses.remove(0);
        }
        Collections.reverse(superclses);

        //iterate for superclasses, starting at the last (farthest) to the first (closest)
        for (Iterator i = superclses.iterator(); i.hasNext();) {
            Resource sup = (Resource) i.next();
            for (NodeIterator ni = tMod.listObjectsOfProperty(sup, KM.attribute_default); ni.hasNext();) {
                RDFNode node = ni.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource attr = (Resource) node.as(Resource.class);
                    if (attr.hasProperty(RDF.type, KM.AttributeDefault)) {

                        curAttrs.put(attr.getRequiredProperty(RDFS.label).getString(),
                                     attr.getRequiredProperty(KM.attribute_default_value).getString());
                    }
                }

            }
        }
        return curAttrs;
    }

    /**
     * Copy all attributes directly from one class to another.  Does no validation.
     * @param sourceClsRes
     * @param clsRes
     * @param tMod
     */
    private void copyPropertyAttributes(Resource sourceClsRes, Resource clsRes, Model tMod){
        java.util.Map attrs = getAttributeMap(sourceClsRes);
        for (Iterator i = attrs.keySet().iterator(); i.hasNext();) {
            String uri = (String) i.next();
            com.hp.hpl.jena.rdf.model.Property p = tMod.getProperty(uri);

            addPropertyAttribute(tMod, p, (String) attrs.get(uri), clsRes);
        }
    }

    /**
     * Copy all attributes directly from one class to another.  Does no validation.
     *
     * @param sourceClsRes
     * @param clsRes
     * @param tMod
     */
    private void copyAttributeDefaults(Resource sourceClsRes, Resource clsRes, Model tMod) {
        java.util.Map attrs = getAttributeDefaultMap(sourceClsRes);
        for (Iterator i = attrs.keySet().iterator(); i.hasNext();) {
            String attr = (String) i.next();


            addAttributeDefault(tMod, attr, (String) attrs.get(attr), clsRes);
        }
    }
    /**
     * Sets the attribute label for a property.
     * @param cls
     * @param prop
     * @param attribute
     * @throws DepoException
     */
    public void setPropertyAttribute(ClsRef cls, com.hp.hpl.jena.rdf.model.Property prop, String attribute) throws DepoException{
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsres = tMod.getResource(clsMaprefUri(cls));
            HashMap curAttrs =new HashMap();
            HashMap labels = new HashMap();
            for(NodeIterator ni = tMod.listObjectsOfProperty(clsres,KM.attribute);ni.hasNext();){
                RDFNode node = ni.nextNode();
                if(node.canAs(Resource.class)){
                    Resource attr = (Resource) node.as(Resource.class);
                    if(attr.hasProperty(RDF.type,KM.Attribute)){
                        com.hp.hpl.jena.rdf.model.Resource aprop = attr.getRequiredProperty(KM.attribute_property).getResource();
                        curAttrs.put(aprop.getURI(), attr);
                        labels.put(attr.getRequiredProperty(RDFS.label).getString(), aprop.getURI());
                    }
                }
            }
            //if the label is already used for a different property
            if(null!=labels.get(attribute) && !prop.getURI().equals(labels.get(attribute))){
                throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR,
                                        "The attribute name '" + attribute + "' is already used.");
            }
            if(curAttrs.containsKey(prop.getURI())){
                Resource r = (Resource) curAttrs.get(prop.getURI());
                if(!attribute.equals(r.getRequiredProperty(RDFS.label).getString())){
                    r.getRequiredProperty(RDFS.label).changeObject(attribute);
                    getKnowledgeMap().changedType(clsres);
                }
            }else{
                addPropertyAttribute(tMod, prop, attribute, clsres);

                getKnowledgeMap().changedType(clsres);

            }
            commit=true;
        }finally{
            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }

    }

    /**
     * Sets the default value  for an imported attribute.
     *
     * @param cls reference to class
     * @param attribute name of the attribute
     * @param value the default value
     *
     * @throws DepoException
     */
    public void setAttributeDefault(ClsRef cls, String attribute, String value)
        throws DepoException {
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsres = tMod.getResource(clsMaprefUri(cls));
            HashMap curDefaults = new HashMap();
            for (NodeIterator ni = tMod.listObjectsOfProperty(clsres, KM.attribute_default); ni.hasNext();) {
                RDFNode node = ni.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource attr = (Resource) node.as(Resource.class);
                    curDefaults.put(attr.getRequiredProperty(RDFS.label).getString(), attr);
                }
            }
            if (curDefaults.containsKey(attribute)) {
                Resource r = (Resource) curDefaults.get(attribute);
                if (!value.equals(r.getRequiredProperty(KM.attribute_default_value).getString())) {
                    r.getRequiredProperty(KM.attribute_default_value).changeObject(value);
                    getKnowledgeMap().changedType(clsres);
                }
            } else {
                addAttributeDefault(tMod, attribute, value, clsres);

                getKnowledgeMap().changedType(clsres);

            }
            commit = true;
        } finally {
            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }

    }


    /**
     * Note: does no locking. Add an Attribute to a type resource.
     * @param tMod
     * @param prop
     * @param attribute
     * @param clsres
     */
    private void addPropertyAttribute(Model tMod, com.hp.hpl.jena.rdf.model.Property prop, String attribute, Resource clsres) {
        Resource r = tMod.createResource(KM.Attribute);

        r.addProperty(KM.attribute_property, prop);
        r.addProperty(RDFS.label, attribute);
        clsres.addProperty(KM.attribute, r);
    }

    /**
     * Note: does no locking.  Add an AttributeDefault to a type resource.
     * @param tMod
     * @param attribute
     * @param value
     * @param clsres
     */
    private void addAttributeDefault(Model tMod, String attribute, String value, Resource clsres) {
        Resource r = tMod.createResource(KM.AttributeDefault);

        r.addProperty(KM.attribute_default_value, value);
        r.addProperty(RDFS.label, attribute);
        clsres.addProperty(KM.attribute_default, r);
    }

    /**
     * Returns true if the given Type is a subtype of Assembly.
     * (Or is Assembly).
     * @param ref
     * @return
     * @throws DepoException
     */
    public boolean isAssemblySubtype(ClsRef ref) throws DepoException{
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            String clsUri = getTypeURI(ref.getName());
            if (!clsExists(clsUri)){
                logger.warn("isAssemblySubtype test returning false for non existent mapref-uri: " + clsUri);
                return false;
            }
            Resource curRes = tMod.getResource(clsUri);
            HashSet seenSups = new HashSet();
            seenSups.add(Types.Resource.getURI());
            seenSups.add(RDFS.Resource.getURI());
            while(curRes.hasProperty(RDFS.subClassOf)){
                if(Types.Assembly.equals(curRes)){
                    return true;
                }
                if (seenSups.contains(curRes.getURI())) {
                    break;
                }
                seenSups.add(curRes.getURI());
                RDFNode sup = curRes.getRequiredProperty(RDFS.subClassOf).getObject();
                if(sup.canAs(Resource.class)){
                    curRes = (Resource) sup;
                }else{
                    break;
                }

            }
            return false;
        }finally{
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Return the URI of the nearest supertype to the specifed cls that overrides the given property.  This would include
     * the cls itself.
     * @param property
     * @param cls
     * @return URI of superclass, or the input class, that specifes a constraint on the given property. Returns null if none is found.
     */
    public String findInheritedPropertyOverride(PropertyRef property, ClsRef cls) throws DepoException{
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Collection clses = null;

            //iterate up through supertype chain, starting at self
            List supers = getSuperclassesList(getTypeURI(cls.getName()));
            for (Iterator i = supers.iterator(); i.hasNext();) {
                String tname = (String) i.next();
                String turi = getTypeURI(tname);
                Resource r = tMod.getResource(turi);
                if(r.hasProperty(Types.propertyOverride)) {
                    for(NodeIterator ni=tMod.listObjectsOfProperty(r, Types.propertyOverride);ni.hasNext();) {
                        RDFNode nd = ni.nextNode();
                        if(nd.canAs(Resource.class)) {
                            Resource nres = (Resource) nd.as(Resource.class);
                            if (nres.hasProperty(Protege.overriddenProperty,
                                                 ResourceFactory.createProperty(property.getMaprefUri()))) {
                                return turi;
                            }

                        }
                    }
                }
            }
            return null;

        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    /*
    * get the singletonAllowedClasses property
    */
    public synchronized Collection getSingletonAllowedClses(PropertyRef property, ClsRef cls) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        boolean commit = false;
        try {
            Collection clses = null;

            ClsMapRef usedMapref = null;
            String inheritedUri = findInheritedPropertyOverride(property, cls);
            if (null == inheritedUri) {
                inheritedUri = getTypeURI(cls.getName());
                usedMapref = clsMapRef(cls);
            } else {
                Resource r = tMod.getResource(inheritedUri);
                usedMapref = Utility.clsMapRef(r.getLocalName(), inheritedUri);
            }

            SingletonAllowedClsesQuery query = new SingletonAllowedClsesQuery(getKnowledgeMap(),
                                                                              tMod,
                                                                              property,
                                                                              usedMapref);
            Collection allowedClses = query.exec();
            if (null == allowedClses || allowedClses.size() < 1) {
                // get range for specified domain
                clses = new ArrayList();
            } else {
                clses = allowedClses;
            }

            // return allowed classes
            return clses;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    /*
     * get protege's allowedClasses property
     */
    public synchronized Collection getAllowedClses(PropertyRef property, ClsRef cls) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        boolean commit = false;
        try {
            Collection clses = null;
            ClsMapRef usedMapref=null;
            String inheritedUri = findInheritedPropertyOverride(property, cls);
            if(null==inheritedUri) {
                inheritedUri = getTypeURI(cls.getName());
                usedMapref = clsMapRef(cls);
            }else{
                Resource r = tMod.getResource(inheritedUri);
                usedMapref = Utility.clsMapRef(r.getLocalName(), inheritedUri);
            }

            logger.debug(
                "allowedClses for (" + property.getName() + ", " + cls.getName() + "): " + usedMapref.getName());
            AllowedClsesQuery query = new AllowedClsesQuery(getKnowledgeMap(),
                                                            tMod,
                                                            property,
                                                            usedMapref);
            long time = System.currentTimeMillis();
            Collection allowedClses = query.exec();
            long len = System.currentTimeMillis() - time;
            logger.debug("QUERY: " + len + "ms");
            if (null == allowedClses || allowedClses.size() < 1) {
                // get range for specified domain
                clses = new ArrayList();
                PropertyRange range = getRange(property);

                if (range.isClsRange()) {
                    clses.add(range.getRangeCls());
                    logger.debug("set range from range property");
                }

            } else {
                clses = allowedClses;
            }

            // return allowed classes
            return clses;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized Collection getAllowedParents(PropertyRef property) {
        //UNIMPLEMENTED: ClsMapStrategy.getAllowedParents(Property) ?
        throw new java.lang.UnsupportedOperationException();
    }


    public Collection getAllowedParents(PropertyRef property, ClsRef cls) throws DepoException {
        Collection clses = new ArrayList();
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            logger.debug("getAllowedParents, property: " + property.getName() + " domain: " + cls.getName());

            ClsMapRef usedMapref = null;
            String inheritedUri = findInheritedPropertyOverride(property, cls);
            if (null == inheritedUri) {
                inheritedUri = getTypeURI(cls.getName());
                usedMapref = clsMapRef(cls);
            } else {
                Resource r = tMod.getResource(inheritedUri);
                usedMapref = Utility.clsMapRef(r.getLocalName(), inheritedUri);
            }

            AllowedParentsQuery query = new AllowedParentsQuery(getKnowledgeMap(), tMod, property, usedMapref);
            long time = System.currentTimeMillis();
            Collection allowedParents = query.exec();
            long len = System.currentTimeMillis() - time;
            logger.debug("QUERY: " + len + "ms");
            if (null == allowedParents || allowedParents.size() < 1) {
                // set it to the root class
                logger.debug("No allowed parents found. Setting to root class: ");
                clses.add(getCls(Types.Resource.getURI()));
            } else {
                clses = allowedParents;
            }

            return clses;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    // Returns a collection of strings representing the allowed property values
    public synchronized Collection getAllowedValues(PropertyRef property) {
        Collection values = new ArrayList();
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource propertyResource = tMod.getResource(property.getMaprefUri());
            long time = System.currentTimeMillis();
            StmtIterator iter = propertyResource.listProperties(Protege.allowedValues);
            while (iter.hasNext()) {
                Statement stmt = iter.nextStatement();
                Literal l = stmt.getLiteral();
                values.add(l.getValue().toString());
            }
            long len = System.currentTimeMillis() - time;
            logger.debug("QUERY: " + len + "ms");
            return values;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized Collection getAllowedValues(PropertyRef property, ClsRef domain) throws DepoException {

        Collection values = new ArrayList();


        Resource propResource = null;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {

            ClsMapRef usedMapref = null;
            String inheritedUri = findInheritedPropertyOverride(property, domain);
            if (null == inheritedUri) {
                inheritedUri = getTypeURI(domain.getName());
                usedMapref = clsMapRef(domain);
            } else {
                Resource r = tMod.getResource(inheritedUri);
                usedMapref = Utility.clsMapRef(r.getLocalName(), inheritedUri);
            }


            String overridenPropUri = Protege.getURI() + usedMapref.getName() + "_" + property.getName();

            propResource = tMod.getResource(overridenPropUri);
            long time = System.currentTimeMillis();
            StmtIterator iter = propResource.listProperties(Protege.allowedValues);
            while (iter.hasNext()) {
                Statement stmt = iter.nextStatement();
                Literal l = stmt.getLiteral();
                values.add(l.getValue().toString());
            }
            long len = System.currentTimeMillis() - time;
            logger.debug("QUERY: " + len + "ms");

            return values;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Construct the EntityCls instance for a type given a uri and a name
     */
    private EntityCls buildEntityCls(String uri, String name) {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            EntityCls cls = new EntityCls(getKnowledgeMap(), name, uri);
            Resource clsResource = tMod.getResource(uri);
            String desc = null;
            if (clsResource.hasProperty(RDFS.comment)) {
                desc = clsResource.getProperty(RDFS.comment).getString();
            }
            String orderName;
            Statement orderStmt = clsResource.getProperty(Types.order);
            if(null==orderStmt){
                orderName = "Resource";
            }else{
                Resource orderRes = orderStmt.getResource();
                orderName = orderRes.hasProperty(RDFS.label) ?
                            orderRes.getProperty(RDFS.label).getString() :
                            "Resource";

            }
             if (clsResource.hasProperty(RDFS.subClassOf)) {
                Resource supCls = clsResource.getProperty(RDFS.subClassOf).getResource();
                if (supCls.hasProperty(RDFS.label)) {
                    String superCls = supCls.getProperty(RDFS.label).getString();
                    cls.setSuperclassName(superCls);
                }
            }

            cls.setInheritedAttributeMap(getInheritedAttributeMap(clsResource));
            cls.setAttributeMap(getAttributeMap(clsResource,cls.getInheritedAttributeMap()));
            cls.setInheritedAttributeDefaultsMap(getInheritedAttributeDefaultMap(clsResource));
            cls.setAttributeDefaultsMap(getAttributeDefaultMap(clsResource, cls.getInheritedAttributeDefaultsMap()));

            cls.setComment(desc);
            cls.setOrderName(orderName);
            return cls;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public Cls getCls(String maprefUri) throws DepoException {
        if (!clsExists(maprefUri)) {
            logger.error("Class was retrieved but it does not exist in map. MaprefUri: " + maprefUri);
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class not found: " + maprefUri);
        }
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            try {
                Resource clsResource = tMod.getResource(maprefUri);
                String label = clsResource.getRequiredProperty(RDFS.label).getString();
                return buildEntityCls(maprefUri, label);
            } catch (RDFException e) {
                logger.error("Map error while while checking for existence of class with maprefUri: "
                             + maprefUri + ". Error: " + e.getMessage(), e);
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class not found: " + maprefUri);
            }
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public int getClsCount() {
        int numCls = 0;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            try {
                Selector selector = new SimpleSelector(null, RDF.type, RDFS.Class);
                Model m = tMod.query(selector);
                Long cnt = new Long(m.size());
                numCls = cnt.intValue();
            } catch (RDFException e) {
                logger.warn("Failed counting classes: " + e.toString());
            }
            return numCls;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }


    public Collection clsesForAuthor(String regex) {
        Model tMod = getKnowledgeMap().readlockTypes();

        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : tMod;
        Workbench.readlock(histMod);
        try {
            EntityAuthorRegexQuery q = new EntityAuthorRegexQuery(getKnowledgeMap(), histMod, regex);
            java.util.Collection res = q.exec();
            ArrayList ret = new ArrayList();
            for (Iterator i = res.iterator(); i.hasNext();) {
                String uri = (String) i.next();

                if (clsExists(uri)) {
                    Resource typeres = tMod.getResource(uri);
                    String name = typeres.getRequiredProperty(RDFS.label).getString();
                    ret.add(buildEntityCls(uri, name));
                }
            }
            return InstancesSortFilter.sort(ret, ClsRefComparator.instance());
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Search for all Types matching the given regular expression for their name.
     */
    public Collection clsesForName(String regex) {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            EntityPropertyRegexQuery q = new EntityPropertyRegexQuery(getKnowledgeMap(),
                                                                      tMod,
                                                                      RDFS.label.getURI(),
                                                                      regex);
            java.util.Map res = q.execMap();
            ArrayList ret = new ArrayList();
            for (Iterator i = res.keySet().iterator(); i.hasNext();) {
                String uri = (String) i.next();
                String name = (String) res.get(uri);
                if(clsExists(uri)){
                    ret.add(buildEntityCls(uri, name));
                }
            }
            return InstancesSortFilter.sort(ret, ClsRefComparator.instance());
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Returns a collection of strings representing the default property values
     */
    public synchronized Collection getDefaultValues(PropertyRef property) {
        Collection values = new ArrayList();

        Model tMod = getKnowledgeMap().readlockTypes();
        try {

            Resource propertyResource = tMod.getResource(property.getMaprefUri());
            StmtIterator iter = propertyResource.listProperties(Protege.defaultValues);
            while (iter.hasNext()) {
                Statement stmt = iter.nextStatement();
                RDFNode r = stmt.getObject();
                if (null != r && r instanceof Literal) {
                    Literal l = stmt.getLiteral();
                    values.add(l.getValue().toString());
                } else if (null != r && r instanceof Resource) {
                    Resource res = stmt.getResource();
                    values.add(res.toString());
                }
            }
            return values;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized Collection getDefaultValues(PropertyRef property, ClsRef domain) throws DepoException {
        Collection values = new ArrayList();
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            values.addAll(getDefaultValues(property));
            // An overriding property is formulated with this class Uri and the property name

            ClsMapRef usedMapref = null;
            String inheritedUri = findInheritedPropertyOverride(property, domain);
            if (null == inheritedUri) {
                inheritedUri = getTypeURI(domain.getName());
                usedMapref = clsMapRef(domain);
            } else {
                Resource r = tMod.getResource(inheritedUri);
                usedMapref = Utility.clsMapRef(r.getLocalName(), inheritedUri);
            }
            if (!propertyOverrideExists(property, usedMapref)) {
                return values;
            }

            String overridenPropUri = Protege.getURI() + usedMapref.getName() + "_" + property.getName();
            //org.opendepo.depo.map.Property overriddenProp = getProp(overridenPropUri);
            PropertyRef pref = Utility.propertyRef(overridenPropUri, domain.getName() + "_" + property.getName());
            values.addAll(getDefaultValues(pref));
            if(Types.resources.getURI().equals(property.getMaprefUri())){
                ArrayList list = new ArrayList();
                Model oMod = getKnowledgeMap().readlockObjects();
                try{
                    //make sure default values exist in map
                    for (Iterator i = values.iterator(); i.hasNext();) {
                        String val = (String) i.next();
                        if (getKnowledgeMap().instanceExists(Utility.instanceRef(val))) {
                            list.add(val);
                        }
    
                    }
                } finally {
                    getKnowledgeMap().unlockObjects();
                }
                values=list;
            }

            return values;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized boolean propertyOverrideExists(PropertyRef property, ClsRef domain) {

        boolean exists = false;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            String overridenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
            Resource clsResource = tMod.getResource(overridenPropUri);
            exists = tMod.contains(clsResource, RDF.type, Protege.OverridingProperty);
            return exists;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized int getDirectSubclassCount(ClsRef cls) {
        return getDirectSubclasses(cls).size();
    }

    public synchronized Collection getDirectSubclasses(ClsRef cls) {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            DirectSubclassesQuery query = new DirectSubclassesQuery(getKnowledgeMap(), tMod, clsMapRef(cls));
            return query.exec();
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized Cls getDomain(PropertyRef property) throws DepoException {
        Cls cls = null;
        String maprefUri = property.getMaprefUri();
        if (maprefUri.equals(RDFS.label.getURI())
            || maprefUri.equals(RDFS.comment.getURI()))//don't try
        {
            return null;
        }

        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource instResource = tMod.getResource(maprefUri);
            Statement stmt = instResource.getProperty(RDFS.domain);
            if (null != stmt && null != stmt.getResource()) {
                Resource rangeResource = stmt.getResource();
                cls = getCls(rangeResource.getURI());
            } else {
                logger.warn("No domain found for property: " + maprefUri);
                cls = getCls(Types.Resource.getURI()); //default
            }
            return cls;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }


    public synchronized Cls getOrder(ClsRef cls) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            if (!clsExists(getTypeURI(cls.getName()))) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class doesn't exist: " + cls.getName());
            }

            Resource clsRes = tMod.getResource(getTypeURI(cls.getName()));
            Resource order = clsRes.getProperty(Types.order).getResource();
            return getCls(order.getURI());
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public String getTypeURI(String name) {
        return clsMaprefUri(name);
    }

    public Collection getOwnProperties(ClsRef cls) {
        Collection properties = new ArrayList();
        String maprefUri = clsMaprefUri(cls);
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            try {
                // create a resource for the class argument
                Resource cr = tMod.getResource(maprefUri);
                //logger.debug("looking up own properties for mapref: "+maprefUri);
                // lookup all resources that point to this class via the domain property
                ResIterator ri = tMod.listSubjectsWithProperty(RDFS.domain, cr);
                // for all found resources list thier attributes and construct an EntityProperty object
                while (ri.hasNext()) {
                    // get next found property
                    Resource r = ri.nextResource();
                    // check to be sure it is indeed a property object
                    if (r.hasProperty(RDF.type, RDF.Property)) {
                        // add it to the list
                        properties.add(new EntityProperty(getKnowledgeMap(), r.toString(), r.toString()));
                        //logger.debug("added property: "+r.toString()+" to list");
                    }
                }
                ri.close();
            } catch (RDFException e) {
                logger.debug("Properties lookup failed for maprefUri '" + maprefUri + "' : " + e.toString());
            }
            return properties;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }


    public synchronized org.opendepo.depo.map.Property getProp(String maprefUri) throws DepoException {
        if (!propExists(maprefUri)) {
            logger.error("Property was retrieved, but does not exist in map: " + maprefUri);
        }
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource prop = tMod.getResource(maprefUri);
            if (!prop.hasProperty(RDF.type, RDF.Property)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "property not found: " + maprefUri);
            }
            String name = prop.getProperty(RDFS.label).getString();

            return (org.opendepo.depo.map.Property) new EntityProperty(getKnowledgeMap(), maprefUri, name);
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized Collection getProperties(ClsRef cls) throws DepoException {
        Collection properties = new ArrayList();
        getKnowledgeMap().readlockTypes();
        try {
            Collection parents = getSuperclasses(cls);
            parents.add(clsMapRef(cls));
            properties = getAllProperties(parents);
            return properties;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Retrieve a list of all Property instances for a collection of ClsMapRefs.
     *
     * @param col a Collection of ClsMapRef instances
     *
     * @return a Collection of Property instances
     *
     * @wishfor generics
     */
    Collection getAllProperties(Collection col) throws DepoException {
        Collection properties = new ArrayList();
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            PropertyListQuery plq = new PropertyListQuery(getKnowledgeMap(), tMod, col);
            return plq.exec();
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized PropertyRange getRange(PropertyRef property) throws DepoException {
        Cls cls = null;
        String maprefUri = property.getMaprefUri();
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource instResource = tMod.getResource(maprefUri);
            Statement stmt = instResource.getProperty(RDFS.range);
            if (null != stmt && null != stmt.getResource()) {
                Resource rangeResource = stmt.getResource();
                if(rangeResource.equals(XSD.xboolean)){
                    return Utility.literalPropertyRange(XSD.xboolean);
                }else if (rangeResource.equals(RDFS.Literal)) {
                    return Utility.literalPropertyRange();
                } else if (rangeResource.equals(RDFS.Class)) {
                    return Utility.classPropertyRange();
                } else if (clsExists(rangeResource.getURI())) {
                    cls = getCls(rangeResource.getURI());
                    return Utility.clsPropertyRange(cls);
                } else {
                    final String msg = "Range not valid for property: " + maprefUri
                        + ", range resource: " + rangeResource.toString();
                    logger.error(msg);
                    throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, msg);
                }
            } else {
                logger.error("No range found for property: " + maprefUri);
                throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR,
                                        "No range found for property: " + maprefUri);

            }
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized int getSubclassCount(ClsRef cls) {
        return getSubclasses(cls).size();
    }


    public synchronized Collection getSubclasses(ClsRef cls) {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            SubclassesQuery query = new SubclassesQuery(getKnowledgeMap(), tMod, clsMapRef(cls));
            Collection result = query.exec();
            ArrayList res=new ArrayList();
            for (Iterator i = result.iterator(); i.hasNext();) {
                Cls cls1 = (Cls) i.next();
                if(clsExists(cls1.getMaprefUri())){
                    res.add(cls1);
                }

            }
            return res;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }


    /**
     * Get a model containing the statements for the given type
     *
     * @param cls the type
     * @param input    the model to add statements to
     *
     * @return the model
     *
     * @throws DepoException
     */
    public Model getTypeModel(ClsMapRef cls, Model input) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource res = tMod.getResource(cls.getMaprefUri());
            input.add(new ArrayList(Workbench.getRevisionModelStrategy().getTypeRevisionItemStrategy().getStatements(res, null)));
            return input;
        } finally {
            getKnowledgeMap()
                .unlockTypes();
        }
    }

    /**
     * Get a model containing the statements for all types listed
     *
     * @param uris  URIs of types
     * @param input the model to add statements to
     *
     * @return the input model
     *
     * @throws DepoException
     */
    public Model getTypeModel(Collection uris, Model input) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                getTypeModel(Utility.clsMapRef(uri,uri), input);
            }
            return input;
        } finally {
            getKnowledgeMap().unlockTypes();
        }

    }
    /**
     * Get the set of all classes in the hierarchy which includes the given classes
     * @param uris URIs of types
     * @return all URIs of classes in the hierarchy of those types.
     * @throws DepoException
     */
    public Collection getAllSuperclasses(Collection uris) throws DepoException{
        HashSet found = new HashSet();
        Model tMod = getKnowledgeMap().readlockTypes();
        try{
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                if (found.contains(uri)) {
                    continue;
                }
                List l = getSuperclassesList( uri);
                for (Iterator j = l.iterator(); j.hasNext();) {
                    String cls = (String) j.next();
                    String clsuri = getTypeURI(cls);
                    if(!found.contains(clsuri)) {
                        found.add(clsuri);
                    }
                }
            }
            return found;
        }finally{
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Returns a list of type names indicating the superclass tree of the specified type, starting from
     * the closest ancestor.
     * @param uri URI of the type
     * @return List of type names, from closest ancestor to farthest.
     * @throws DepoException
     */
    public List getSuperclassesList(String uri) throws DepoException {
        ArrayList list = new ArrayList();

        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource cls = tMod.getResource(uri);
            while (null != cls && !Types.Resource.equals(cls) && !RDFS.Resource.equals(cls)) {
                if (!clsExists(cls.getURI()) || !cls.hasProperty(RDFS.subClassOf)) {
                    break;
                }
                String label = cls.getRequiredProperty(RDFS.label).getString();
                list.add(label);
                RDFNode node = cls.getProperty(RDFS.subClassOf).getObject();
                if (node.canAs(Resource.class)) {
                    final Resource supres = (Resource) node.as(Resource.class);
                    if(supres.getURI().equals(cls.getURI())){
                        //self reference
                        break;
                    }
                    cls = supres;
                } else {

                    break;
                }
            }
            return list;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }
    /**
     * Returns a list of type names indicating the superclass tree of the specified type, starting from
     * the closest ancestor.
     * @param cls Type resource
     * @return List of Cls resources, from closest ancestor to farthest.
     * @throws DepoException
     */
    public List getSuperclassesResourceList(Resource cls)  {
        ArrayList list = new ArrayList();

        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            while (null != cls && !Types.Resource.equals(cls) && !RDFS.Resource.equals(cls)) {
                if (!clsExists(cls.getURI()) || !cls.hasProperty(RDFS.subClassOf)) {
                    break;
                }
                list.add(cls);
                RDFNode node = cls.getProperty(RDFS.subClassOf).getObject();
                if (node.canAs(Resource.class)) {
                    final Resource supcls = (Resource) node.as(Resource.class);
                    if (supcls.getURI().equals(cls.getURI())) {
                        //self reference
                        break;
                    }
                    cls = supcls;
                } else {

                    break;
                }
            }
            return list;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized Cls getSuperclass(ClsRef cls) {
        Cls superCls = null;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            SuperclassQuery query = new SuperclassQuery(getKnowledgeMap(), tMod, clsMapRef(cls));
            Collection superclass = query.exec();
            Iterator iter = superclass.iterator();
            try {
                superCls = (Cls) iter.next();
            } catch (java.util.NoSuchElementException e) {
                // if none then there isn't a parent class so you must be the root
                superCls = buildEntityCls(clsMaprefUri(cls), cls.getName());
            }
            logger.debug("Found superclass: " + superCls.getName());
            return superCls;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized Collection getSuperclasses(ClsRef cls) throws DepoException {
        Collection superclasses = null;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            SuperclassesQuery query = new SuperclassesQuery(getKnowledgeMap(), tMod, clsMapRef(cls));
            superclasses = query.exec();
            return superclasses;
        } catch (DepoException e) {
            logger.debug("Error in getSuperClasses: " + e.getMessage(), e);
            throw e;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public void setVersionHistoryLocked(ClsRef cls, boolean locked) throws DepoException {
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : tMod;
        Workbench.readlock(histMod);
        boolean commit=false;
        try {
            Resource res = tMod.getResource(clsMaprefUri(cls));
            getKnowledgeMap().assertHistoryLock(histMod, res, locked);
            getKnowledgeMap().lockedType(res, locked);
            commit=true;
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }

    public boolean isVersionHistoryLocked(ClsRef cls) throws DepoException {
        Revis head = VersionFacility.instance().getTypeRevision(getKnowledgeMap().getProject().getName(),
                                                                clsMaprefUri(cls));
        return null != head && head.getType() == DeltaType.LOCK;
    }

    public ClsRevision getRevisionCls(final Revis revis) throws DepoException {

        Model oMod = getKnowledgeMap().readlockTypes();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            Model newMod = ModelFactory.createDefaultModel();
            ModelHelper help = new ModelHelper(newMod);
            Resource origin = histMod.getResource(revis.getMaprefUri());
            Resource revisRes = histMod.getResource(revis.getURI());
            newMod = Workbench.getRevisionModelStrategy().loadResourceFromRevision(origin, revisRes, histMod, newMod);
            newMod.setNsPrefixes(histMod.getNsPrefixMap());
            Resource oldVers = newMod.getResource(revis.getMaprefUri());
            Resource supCls = help.getResource(oldVers, RDFS.subClassOf);
            String ord = null;
            if (oldVers.hasProperty(Types.order)) {
                ord = newMod.getProperty(oldVers, Types.order).getResource().getLocalName();
            }
            final String orderName = ord == null ? "" : ord;
            final String name = help.getStringOrBlank(oldVers, RDFS.label);
            final String doc = help.getStringOrBlank(oldVers, RDFS.comment);
            Statement role = newMod.getProperty(oldVers, Protege.role);
            final boolean abstr = (null != role && role.getString().equals("abstract"));
            Statement instuniq = newMod.getProperty(oldVers, Types.uniqueInstanceNames);
            final boolean uniq = (null != instuniq && instuniq.getBoolean());
            final String supClsName = null == supCls ? "" : supCls.getLocalName();
            final String mapref = revis.getMaprefUri();
            final Model finModel = newMod;
            return  new ClsRevision() {
                public boolean isUniqueInstanceNames() {
                    return uniq;
                }

                public Model getRevisionModel() {
                    return finModel;
                }

                /**
                 * @return the order name
                 */
                public String getOrderName() {
                    return orderName;
                }

                public String getComment() {
                    return doc;
                }

                public boolean isAbstract() {
                    return abstr;
                }

                public String getSuperclass() {
                    return supClsName;
                }

                public String getName() {
                    return name;
                }

                public Revis getRevision() {
                    return revis;
                }

                public String getMaprefUri() {
                    return mapref;
                }

                public String getSuperclassName() {
                    return supClsName;
                }

            };
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized boolean hasSuperclass(ClsRef child, ClsRef parent) {
        boolean classOf = false;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            try {
                ClassOfQuery query = new ClassOfQuery(getKnowledgeMap(), tMod, clsMapRef(child), clsMapRef(parent));
                classOf = query.exec();
            } catch (DepoException e) {
                logger.warn(e.getMessage());
            }
            return classOf;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized boolean isAbstract(ClsRef cls) {
        boolean isAbstract = false;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource clsResource = tMod.getResource(clsMaprefUri(cls));
            if (clsResource.hasProperty(Protege.role)) {
                Statement stmt = clsResource.getRequiredProperty(Protege.role);
                Literal lit = stmt.getLiteral();
                if ((lit.toString()).equals("abstract")) {
                    isAbstract = true;
                }
                logger.debug(clsMaprefUri(cls) + " has role: " + lit.toString());
            }
            return isAbstract;

        } finally {
            getKnowledgeMap().unlockTypes();
        }

    }

    /**
     * Describe <code>isUniqueInstanceNames</code> method here.
     *
     * @param cls a <code>Cls</code> value
     *
     * @return a <code>boolean</code> value
     */
    public synchronized boolean isUniqueInstanceNames(ClsRef cls) {
        boolean isUniqueInstanceNames = false;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource clsResource = tMod.getResource(clsMaprefUri(cls));
            if (clsResource.hasProperty(Types.uniqueInstanceNames)) {
                Statement stmt = clsResource.getRequiredProperty(Types.uniqueInstanceNames);
                isUniqueInstanceNames = stmt.getBoolean();
                logger.debug(clsMaprefUri(cls) + " isUniqueInstanceNames: " + isUniqueInstanceNames);
            }
            return isUniqueInstanceNames;

        } finally {
            getKnowledgeMap().unlockTypes();
        }

    }

    public boolean propExists(String maprefUri) {
        boolean exists = false;
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            Resource clsResource = tMod.getResource(maprefUri);
            exists = tMod.contains(clsResource, RDF.type, RDF.Property);
            return exists;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public String getName(ClsRef cls) {
        return cls.getName();
    }


    public synchronized void setAbstract(ClsRef cls, boolean b) throws DepoException {
        String roleValue = null;
        if (b) {
            roleValue = "abstract";
        } else {
            roleValue = "concrete";
        }
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsResource = tMod.getResource(clsMaprefUri(cls));
            getKnowledgeMap().assertHistoryUnlocked(tMod, clsResource);
            if (clsResource.hasProperty(Protege.role)) {
                Statement stmt = clsResource.getRequiredProperty(Protege.role);
                stmt.changeObject(roleValue);
            } else {
                clsResource.addProperty(Protege.role, roleValue);
            }
            getKnowledgeMap().changedType(clsResource);
            commit = true;
        } catch (RDFException e) {
            logger.error("Error setting type '" + clsMaprefUri(cls) + "' to role 'abstract': " + e.getMessage());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }

    /**
     * This method takes a collection of ClsRefs and removes any Types which are subtypes of some other type in the
     * list.
     *
     * @param clses
     *
     * @return
     */
    Collection resolveIntersectingSubclasses(Collection clses) throws DepoException {
        HashSet toRemove = new HashSet();
        for (Iterator i = clses.iterator(); i.hasNext();) {
            ClsRef c = (ClsRef) i.next();
            if (toRemove.contains(c.getName())) {
                continue;
            }
            Collection supers = getSuperclasses(c);
            Collection names = Mapper.map(new Mapper() {
                public Object map(Object o) {
                    return ((ClsRef) o).getName();
                }
            }, supers);
            for (Iterator x = clses.iterator(); i.hasNext();) {
                ClsRef c2 = (ClsRef) i.next();
                if (names.contains(c2.getName())) {
                    toRemove.add(c.getName());
                    break;
                }
            }
        }
        final HashSet tor = toRemove;
        return Mapper.map(new Mapper() {
            public Object map(Object o) {
                ClsRef c = (ClsRef) o;
                if (tor.contains(c.getName())) {
                    return null;
                }
                return c;
            }
        }, clses);

    }

    /**
     * Set the list of singleton allowed classes for a particular property and domain.
     *
     * @param property the property
     * @param domain   the domain class
     * @param clses    a collection of {@link ClsRef} instances
     *
     * @throws DepoException
     */
    public synchronized void setSingletonAllowedClses(PropertyRef property, ClsRef domain, Collection clses)
        throws DepoException {

        // An overriding property is formulated with this class Uri and the property name
        String overridenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
        Resource baseProperty = null;
        Resource propResource = null;
        Resource domainClsResource = null;

        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            baseProperty = tMod.getResource(property.getMaprefUri());
            propResource = tMod.getResource(overridenPropUri);
            domainClsResource = tMod.getResource(clsMaprefUri(domain));
            getKnowledgeMap().assertHistoryUnlocked(tMod, domainClsResource);
            StmtIterator sti = propResource.listProperties(KM.singletonAllowedClasses);
            tMod.remove(sti);

            // set the type
            propResource.addProperty(RDF.type, Protege.OverridingProperty);
            propResource.addProperty(Protege.overriddenProperty, baseProperty);
            propResource.addProperty(Protege.domain, domainClsResource);
            propResource.addProperty(RDFS.range, Types.Resource);

            // Add in the allowedClasses
            Collection nclses = resolveIntersectingSubclasses(clses);
            for (Iterator iter = nclses.iterator(); iter.hasNext();) {
                ClsRef ci = (ClsRef) iter.next();
                try {
                    Resource clsResource = tMod.getResource(clsMaprefUri(ci));
                    if (propResource.hasProperty(Protege.allowedClasses, clsResource)) {
                        propResource.addProperty(KM.singletonAllowedClasses, clsResource);
                    }
                    logger.debug("Set property value for cls: " + clsResource.getURI());
                } catch (RDFException e) {
                    logger.error("failure setting property value: " + e.getMessage());
                    throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
                }
            }
            if (!domainClsResource.hasProperty(Types.propertyOverride, propResource)) {
                domainClsResource.addProperty(Types.propertyOverride, propResource);
            }
            clearEmptyConstraint(domainClsResource, propResource);
            getKnowledgeMap().changedType(domainClsResource);
            commit = true;
        } catch (RDFException e) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }

    }


    /**
     * Given the childClsRef, determine if it is an allowed class for parentCls
     * @param property
     * @param parentCls
     * @param childClsRef
     * @return
     * @throws DepoException
     */
    public boolean hasSingletonAllowedCls(PropertyRef property, ClsRef parentCls, ClsRef childClsRef) throws DepoException {
        Property p = getProp(property.getMaprefUri());
        Collection c = p.getSingletonAllowedClses(parentCls);
        Collection uris = Mapper.beanMap("maprefUri", c);

        Collection supUris = Mapper.beanMap("maprefUri", getSuperclasses(childClsRef));
        supUris.add(getTypeURI(childClsRef.getName()));
        String founduri = null;

        for (Iterator i = supUris.iterator(); i.hasNext();) {
            String s = (String) i.next();
            if (uris.contains(s)) {
                return true;
            }

        }
//        for (Iterator it = c.iterator(); it.hasNext();) {
//           Cls cls = (Cls) it.next();
//            if (cls.getName().equals(childClsRef.getName())) {
//                return true;
//            }
//        }
        return false;
    }

    public synchronized void setAllowedClses(PropertyRef property, ClsRef domain, Collection clses)
        throws DepoException {

        // An overriding property is formulated with this class Uri and the property name
        String overridenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
        Resource baseProperty = null;
        Resource propResource = null;
        Resource domainClsResource = null;

        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            baseProperty = tMod.getResource(property.getMaprefUri());
            propResource = tMod.getResource(overridenPropUri);
            domainClsResource = tMod.getResource(clsMaprefUri(domain));
            getKnowledgeMap().assertHistoryUnlocked(tMod, domainClsResource);
            StmtIterator sti = propResource.listProperties(Protege.allowedClasses);
            tMod.remove(sti);

            // set the type
            propResource.addProperty(RDF.type, Protege.OverridingProperty);
            propResource.addProperty(Protege.overriddenProperty, baseProperty);
            propResource.addProperty(Protege.domain, domainClsResource);
            propResource.addProperty(RDFS.range, Types.Resource);

            // Add in the allowedClasses

            for (Iterator iter = clses.iterator(); iter.hasNext();) {
                ClsRef ci = (ClsRef) iter.next();
                try {
                    Resource clsResource = tMod.getResource(clsMaprefUri(ci));
                    propResource.addProperty(Protege.allowedClasses, clsResource);
                    logger.debug("Set property value for cls: " + clsResource.getURI());
                } catch (RDFException e) {
                    logger.error("failure setting property value: " + e.getMessage());
                    throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
                }
            }
            if (!domainClsResource.hasProperty(Types.propertyOverride, propResource)) {
                domainClsResource.addProperty(Types.propertyOverride, propResource);
            }
            clearEmptyConstraint(domainClsResource, propResource);
            getKnowledgeMap().changedType(domainClsResource);
            commit = true;
        } catch (RDFException e) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }

    }

    /**
     * Remove any property constraints for the given property and domain class
     * @param property property ref
     * @param domain ref to domain cls
     * @throws DepoException if an error occurrs
     */
    public void removePropertyConstraint(final PropertyRef property, final ClsRef domain) throws DepoException{

        // An overriding property is formulated with this class Uri and the property name
        final String overriddenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
        final Resource propResource;
        final Resource domainClsResource;

        getKnowledgeMap().writelockMap();
        final Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {

            propResource = tMod.getResource(overriddenPropUri);
            domainClsResource= tMod.getResource(getTypeURI(domain.getName()));
            getKnowledgeMap().assertHistoryUnlocked(tMod, domainClsResource);
            if (domainClsResource.hasProperty(Types.propertyOverride, propResource)
                && propResource.hasProperty(RDF.type, Protege.OverridingProperty)) {
                
                propResource.removeProperties();
                domainClsResource.getModel().removeAll(domainClsResource, Types.propertyOverride, propResource);
                commit = true;
            }
        } catch (RDFException e) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }

    /**
     * check if the propertyOverride resource has constraints, and if not remove it
     * @param clsResource resource of the class
     * @param propResource resource of the OverridingProperty 
     */
    private void clearEmptyConstraint(final Resource clsResource, final Resource propResource) {
        if (propResource.hasProperty(Protege.allowedClasses)
            || propResource.hasProperty(KM.singletonAllowedClasses)
            || propResource.hasProperty(Protege.allowedParents)
            || propResource.hasProperty(Protege.defaultValues)
            || propResource.hasProperty(Protege.allowedValues)) {
            return;
        } else {
            //remove the OverridingProperty and its resources
            propResource.removeProperties();
            clsResource.getModel().removeAll(clsResource, Types.propertyOverride, propResource);
        }
    }

    public void setAllowedParents(PropertyRef property, java.util.Collection parents) {
        //UNIMPLEMENTED ClsMapStrategy.setAllowedParents(Property, Collection) ?
        throw new java.lang.UnsupportedOperationException();
    }
    // set at global property level
    // public synchronized void setAllowedValues(Property property, String[] values)
    
    public synchronized void setAllowedValues(PropertyRef property, ClsRef domain, String[] values)
        throws DepoException {

        // An overriding property is formulated with this class Uri and the property name
        String overridenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
        Resource baseProperty = null;
        Resource propResource = null;
        Resource domainClsResource = null;
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            baseProperty = tMod.getResource(property.getMaprefUri());
            propResource = tMod.getResource(overridenPropUri);
            domainClsResource = tMod.getResource(clsMaprefUri(domain));
            getKnowledgeMap().assertHistoryUnlocked(tMod, domainClsResource);
            StmtIterator sti = propResource.listProperties(Protege.allowedValues);
            tMod.remove(sti);
            // set the type
            propResource.addProperty(RDF.type, Protege.OverridingProperty);
            propResource.addProperty(Protege.overriddenProperty, baseProperty);
            propResource.addProperty(Protege.domain, domainClsResource);
            Resource baseCls = tMod.getResource(property.getMaprefUri());
            propResource.addProperty(RDFS.range, baseCls);

            // Add in the allowed values
            for (int i = 0; i < values.length; i++) {
                String stringValue = values[i];
                try {
                    propResource.addProperty(Protege.allowedValues, stringValue);
                    logger.debug("added to property allowedValues: " + stringValue);
                } catch (RDFException e) {
                    logger.error("failure setting property allowedValues: " + e.getMessage());
                    throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
                }
            }
            if (!domainClsResource.hasProperty(Types.propertyOverride, propResource)) {
                domainClsResource.addProperty(Types.propertyOverride, propResource);
            }

            clearEmptyConstraint(domainClsResource, propResource);
            getKnowledgeMap().changedType(domainClsResource);
            commit = true;
        } catch (RDFException e) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }

    public void setEnforceConstrainedValues(PropertyRef property, ClsRef domain, boolean b) throws DepoException {
        logger.debug("setting flag for setEnforceConstrainedValues to " + b);
        // An overriding property is formulated with this class Uri and the property name
        String overridenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
        Resource baseProperty = null;
        Resource propResource = null;
        Resource domainClsResource = null;

        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            //baseProperty = tMod.getResource(property.getMaprefUri());
            propResource = tMod.getResource(overridenPropUri);
            domainClsResource = tMod.getResource(clsMaprefUri(domain));
            getKnowledgeMap().assertHistoryUnlocked(tMod, domainClsResource);

            if (propResource.hasProperty(Types.enforceConstrainedValues)) {
                Statement stmt = propResource.getRequiredProperty(Types.enforceConstrainedValues);
                stmt.changeObject(b);
            } else {
                propResource.addProperty(Types.enforceConstrainedValues, b);
            }
            getKnowledgeMap().changedType(domainClsResource);
            commit = true;
        } catch (RDFException e) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }

    }

    
    public boolean isEnforceConstrainedValues(PropertyRef property, ClsRef domain) throws DepoException {
        logger.debug("checking flag for enforceConstrainedValues");
        boolean enforce = false;
        Resource propResource = null;

        Model tMod = getKnowledgeMap().readlockTypes();
        try {

            ClsMapRef usedMapref = null;
            String inheritedUri = findInheritedPropertyOverride(property, domain);
            if (null == inheritedUri) {
                inheritedUri = getTypeURI(domain.getName());
                usedMapref = clsMapRef(domain);
            } else {
                Resource r = tMod.getResource(inheritedUri);
                usedMapref = Utility.clsMapRef(r.getLocalName(), inheritedUri);
            }
            String overridenPropUri = Protege.getURI() + usedMapref.getName() + "_" + property.getName();
            propResource = tMod.getResource(overridenPropUri);

            if (propResource.hasProperty(Types.enforceConstrainedValues)) {
                Statement stmt = propResource.getRequiredProperty(Types.enforceConstrainedValues);
                enforce = stmt.getBoolean();
                logger.debug(clsMaprefUri(domain) + " enforceConstrainedValues: " + enforce);
            } else {
                logger.debug(overridenPropUri + " did not have a enforceConstrainedValues prop?");
            }

        } finally {
            getKnowledgeMap().unlockTypes();

        }
        return enforce;
    }

    /*
     * Set inside overridden property
     */
    public synchronized void setDefaultValues(PropertyRef property, ClsRef domain, String[] values)
        throws DepoException {
        // An overriding property is formulated with this class Uri and the property name
        String overridenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
        Resource baseProperty = null;
        Resource propResource = null;
        Resource domainClsResource = null;
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            baseProperty = tMod.getResource(property.getMaprefUri());
            propResource = tMod.getResource(overridenPropUri);
            domainClsResource = tMod.getResource(clsMaprefUri(domain));
            getKnowledgeMap().assertHistoryUnlocked(tMod, domainClsResource);
            StmtIterator iter = propResource.listProperties(Protege.defaultValues);
            tMod.remove(iter);
            // set the type
            propResource.addProperty(RDF.type, Protege.OverridingProperty);
            propResource.addProperty(Protege.overriddenProperty, baseProperty);
            propResource.addProperty(Protege.domain, domainClsResource);
            Resource baseCls = tMod.getResource(property.getMaprefUri());
            propResource.addProperty(RDFS.range, baseCls);

            // Add in the allowed values
            for (int i = 0; i < values.length; i++) {
                String stringValue = values[i];
                try {
                    propResource.addProperty(Protege.defaultValues, stringValue);
                    logger.debug("added to property defaultValues: " + stringValue);
                } catch (RDFException e) {
                    logger.error("failure setting property defaultValues: " + e.getMessage());
                    throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
                }
            }
            if (!domainClsResource.hasProperty(Types.propertyOverride, propResource)) {
                domainClsResource.addProperty(Types.propertyOverride, propResource);
            }

            clearEmptyConstraint(domainClsResource, propResource);
            getKnowledgeMap().changedType(domainClsResource);
            commit = true;
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }

    public void setDefaultValues(PropertyRef property, ClsRef domain, java.util.Collection instances)
        throws org.opendepo.depo.DepoException {
        //UNIMPLEMENTED  DefaultClsMapStrategy.setDefaultValues(Property, Cls, Collection) ?
        throw new java.lang.UnsupportedOperationException();
    }

    public void setDomain(PropertyRef property, ClsRef cls) {
        //UNIMPLEMENTED  DefaultClsMapStrategy.setDomain(Property, Cls) ?
        throw new java.lang.UnsupportedOperationException();
    }

    public void setRange(PropertyRef property, ClsRef cls) {
        //UNIMPLEMENTED  DefaultClsMapStrategy.setRange(Property, Cls) ?
        throw new java.lang.UnsupportedOperationException();
    }

    /**
     * Describe <code>setUniqueInstanceNames</code> method here.
     *
     * @param cls      a <code>ClsRef</code> value
     * @param isUnique a <code>boolean</code> value
     */
    public synchronized void setUniqueInstanceNames(ClsRef cls, boolean isUnique) throws DepoException {

        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsResource = tMod.getResource(clsMaprefUri(cls));
            getKnowledgeMap().assertHistoryUnlocked(tMod, clsResource);
            if (clsResource.hasProperty(Types.uniqueInstanceNames)) {
                Statement stmt = clsResource.getRequiredProperty(Types.uniqueInstanceNames);
                if (stmt.getBoolean() != isUnique) {
                    stmt.changeObject(isUnique);
                    getKnowledgeMap().changedType(clsResource);
                }
            } else {
                clsResource.addProperty(Types.uniqueInstanceNames, isUnique);
                getKnowledgeMap().changedType(clsResource);
            }
            commit = true;
        } catch (RDFException e) {
            logger.error("Error setting type '" + cls.getName() + "' to role 'abstract': " + e.getMessage());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }


    public void setDocumentation(ClsRef cls, String doc) throws DepoException {
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource clsResource = tMod.getResource(clsMaprefUri(cls));
            getKnowledgeMap().assertHistoryUnlocked(tMod, clsResource);
            if (clsResource.hasProperty(RDFS.comment)) {
                Statement stmt = clsResource.getRequiredProperty(RDFS.comment);
                stmt.changeObject(doc);
            } else {
                clsResource.addProperty(RDFS.comment, doc);
            }
            getKnowledgeMap().changedType(clsResource);
            commit = true;
        } catch (RDFException e) {
            logger.error(
                "Error setting type '" + clsMaprefUri(cls) + "' to documentation '" + doc + "': " + e.getMessage());
        } finally {
            getKnowledgeMap()
                .commitTypes(commit)
                .commitMap(commit);
        }
    }


    /**
     * Import the types found in the model to the project
     *
     * @param in      the Model containing the input
     * @param replace if true, replace the entire Types model with the contents of the input model
     */
    public void importTypes(final Model in, boolean replace) throws DepoException {
        importTypes(in, replace, null);
    }

    /**
     * Import the types found in the model to the project
     *
     * @param in       the Model containing the input
     * @param replace  if true, replace the entire Types model with the contents of the input model
     * @param listener a listener for imported entities
     */
    public void importTypes(Model in, boolean replace, ImportEntityListener listener) throws DepoException {
        importTypes_mapped(in, replace, listener);
    }

    /**
     * Import the types found in the model to the project
     *
     * @param in       the Model containing the input
     * @param replace  if true, replace the entire Types model with the contents of the input model
     * @param listener a listener for imported entities
     * @param mappingListener a listener to the mapping of imported URIs.
     */
    public void importTypes(Model in, boolean replace, ImportEntityListener listener, ImportTypeMappingListener mappingListener)
        throws DepoException {
        importTypes_mapped(in, replace, listener, mappingListener);
    }


    /**
     * Import the types found in the model to the project
     *
     * @param in              the Model containing the input
     * @param replace         if true, replace the entire Types model with the contents of the input model
     * @param listener        a listener for imported entities
     *
     */
    private void importTypes_mapped(final Model in, boolean replace, ImportEntityListener listener)
        throws DepoException {
        importTypes_mapped(in, replace, listener, null);
    }

    /**
     * Inserts a Type from the input model without modification, given by the URI.
     *
     * If the Type alread exists, it is replaced completely by the input model statements.
     * @param in
     * @param uri
     */
    public void insertType(final Model in, final String uri){
        getKnowledgeMap().writelockMap();
        final Model mod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            Resource cls = mod.getResource(uri);
            boolean clsExists = clsExists(uri);
            if(clsExists){

                ArrayList props=new ArrayList();
                for (NodeIterator i = mod.listObjectsOfProperty(cls, Types.propertyOverride); i.hasNext();) {
                    RDFNode node =  i.nextNode();
                    if(node.canAs(Resource.class)){
                        Resource oprop = (Resource) node.as(Resource.class);
                        props.addAll(Iterators.toCollection(oprop.listProperties()));
                    }
                }
                mod.remove(mod.listStatements(Workbench.safeSelector(cls, null, null)));
                mod.remove(props);
            }


            mod.add(in.listStatements(cls, null, (RDFNode) null));
            for (NodeIterator i = in.listObjectsOfProperty(cls, Types.propertyOverride); i.hasNext();) {
                RDFNode node = i.nextNode();
                if (node.canAs(Resource.class)) {
                    Resource oprop = (Resource) node.as(Resource.class);
                    mod.add(oprop.listProperties());
                }
            }
            if(clsExists){
                getKnowledgeMap().changedType(cls);
            }else{
                getKnowledgeMap().createdType(cls);
            }
            commit=true;

        } finally {
            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }
    }


    private void importTypes_mapped(final Model in,
                                    boolean replace,
                                    ImportEntityListener listener,
                                    ImportTypeMappingListener mappingListener) throws DepoException {

        /**
         * Implementation:
         * XXX: this implementation maps incoming type URIs to the project's URI scheme.
         *
         * Find RDFS Classes, and add all statements about them to the Types model.
         * If the classes already exist in the type model, then tell the knowledge map that
         * the type has been modified.  If they don't exist, then tell the knowledge map
         * that a new type has been created.
         *
         * If a dsys:propertyOverride statement about a Class refers to an OverridingProperty instance
         * in the input model, then also
         * add all statements from the input model about that OverridingProperty.
         */
        final ArrayList report = new ArrayList();
        final HashMap supertypes=new HashMap();
        getKnowledgeMap().writelockMap();
        final Model mod = getKnowledgeMap().writelockTypes();
        final Model histModel = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : mod;
        Workbench.readlock(histModel);
        boolean commit = false;
        try {
            HashMap anew = new HashMap(); //remember URIs of new types
            HashMap afresh = new HashMap(); //remember URIs of existing types
            HashSet props = new HashSet(); //remember URIs of OverridingProperties
            HashMap supers=new HashMap(); //remember URIs of super types
            if (replace) {
                Workbench.initializeTypeModel(mod, histModel);
            }
            //first search all of the types.  determine if they are new or already exist
            Selector s = Workbench.safeSelector(null, RDF.type, RDFS.Class);

            for (StmtIterator stmts = in.listStatements(s); stmts.hasNext();) {
                Statement stm = stmts.nextStatement();
                Resource res = stm.getSubject();
                String localName = res.getLocalName();
                String mapped = getKnowledgeMap().getTypeURI(localName);

                Resource r2 = mod.getResource(mapped);
                if (histModel.contains(r2, KM.version_history)) {
                    logger.debug("Importing statements for Type that already exists: " + r2.getURI() + ", orig URI: " +
                                 res.getURI());
                    afresh.put(res, r2);
                } else {
                    logger.debug("Importing new type: " + r2.getURI() + ", orig URI: " + res.getURI());
                    anew.put(res, r2);
                }
                if(res.hasProperty(RDFS.subClassOf)&&res.getProperty(RDFS.subClassOf).getObject().canAs(Resource.class)){
                    Resource subres = res.getProperty(RDFS.subClassOf).getResource();
                    logger.debug(res.getLocalName() + " subClassOf " + subres.getLocalName());
                    if(subres.getLocalName().equals(res.getLocalName())){
                        throw new DepoException(DepoErrorCodes.INVALID_RESOURCE,
                                "Could not import the types, the type "
                                + res.getLocalName()
                                + " has a supertype with the same name");
                    }
                    mapped = getKnowledgeMap().getTypeURI(subres.getLocalName());
                    supers.put(subres, mod.getResource(mapped));
                }
            }
            class mapTypes {
                HashMap m;

                public mapTypes(HashMap hm) {
                    this.m = hm;
                }

                public Resource map(Resource r) {
                    if (m.containsKey(r)) {
                        return (Resource) m.get(r);
                    } else {
                        return r;
                    }
                }

                public Statement map(Statement s) {
                    Resource subj = map(s.getSubject());
                    RDFNode obj = s.getObject().canAs(Resource.class) ?
                                  map(s.getResource()) :
                                  s.getObject();
                    return ResourceFactory.createStatement(subj, s.getPredicate(), obj);
                }
            }
            HashMap typeMap = new HashMap(anew);
            typeMap.putAll(afresh);
            typeMap.putAll(supers);
            mapTypes mapping = new mapTypes(typeMap);

            //add the new types, and tell the knowledge map to commit them as new
            for (Iterator i = anew.keySet().iterator(); i.hasNext();) {
                Resource orig = (Resource) i.next();
                Resource subj = (Resource) anew.get(orig);

                Collection instmts = Workbench.getRevisionModelStrategy()
                    .getTypeRevisionItemStrategy()
                    .getStatements(orig, null);
                for (Iterator stm = instmts.iterator();stm.hasNext();){

                    //add all the statements
                    Statement s1 = (Statement) stm.next();
                    RDFNode oobj = s1.getObject();
                    Statement mappedstmt = mapping.map(s1);
                    if ((s1.getPredicate().equals(KM.singletonAllowedClasses) || s1.getPredicate()
                        .equals(Protege.allowedClasses) || s1.getPredicate()
                        .equals(Protege.allowedParents)) && s1.getSubject()
                        .hasProperty(RDF.type, Protege.OverridingProperty)) {
                        Resource obj = s1.getResource();

                        Resource newres = mapping.map(obj);
                        if (obj.getURI().equals(newres.getURI()) && !clsExists(obj.getURI())) {
                            String label = obj.getLocalName();
                            String newuri = getTypeURI(label);
                                mappedstmt = ResourceFactory.createStatement(mappedstmt.getSubject(),
                                                                             mappedstmt.getPredicate(),
                                                                             ResourceFactory.createResource(newuri));
                        }
                    }
                    if (null != mappedstmt) {
                        mod.add(mappedstmt);
                    }

                    if(s1.getPredicate().equals(RDFS.subClassOf) && s1.getSubject().equals(orig)){
                        Resource resource = mappedstmt.getResource();
                        if(null==supertypes.get(resource)){
                            supertypes.put(resource, new HashSet());
                        }
                        if (resource.getLocalName().equals(subj.getLocalName())) {
                            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE,
                                    "Could not import the types, the type "
                                    + subj.getLocalName()
                                    + " has a supertype with the same name");

                        }
                        HashSet al = (HashSet) supertypes.get(resource);
                        al.add(subj);
                    }
                }
                //new
                getKnowledgeMap().createdType(subj);

                if (null != listener) {
                    String label = null;
                    if (subj.hasProperty(RDFS.label)) {
                        label = subj.getProperty(RDFS.label).getString();
                    }
                    listener.importedEntity(null == label ? "(No label)" : label);
                }
            }



            //add the statements for the existing types and tell the knowledge map to commit as changed
            for (Iterator i = afresh.keySet().iterator(); i.hasNext();) {
                Resource orig = (Resource) i.next();
                Resource subj = (Resource) afresh.get(orig);
                Statement vh = null;
                if(!Workbench.archiveAllHistory()){
                    vh=subj.getProperty(KM.version_history);
                }
                Collection rmstmts = Workbench.getRevisionModelStrategy()
                    .getTypeRevisionItemStrategy()
                    .getStatements(subj, null);
                mod.remove(new ArrayList(rmstmts));
                if(!Workbench.archiveAllHistory()){
                    mod.add(vh);
                }
                Collection instmts = Workbench.getRevisionModelStrategy()
                    .getTypeRevisionItemStrategy()
                    .getStatements(orig, null);
                for (Iterator stm = instmts.iterator(); stm.hasNext();) {

                    //add all the statements
                    Statement s1 = (Statement) stm.next();
                    RDFNode oobj = s1.getObject();
                    Statement mappedstmt = mapping.map(s1);
                    if ((s1.getPredicate().equals(KM.singletonAllowedClasses) || s1.getPredicate()
                        .equals(Protege.allowedClasses) || s1.getPredicate()
                        .equals(Protege.allowedParents)) && s1.getSubject()
                        .hasProperty(RDF.type, Protege.OverridingProperty)) {
                        Resource obj = s1.getResource();

                        Resource newres = mapping.map(obj);
                        if(obj.getURI().equals(newres.getURI()) && !clsExists(obj.getURI())) {
                            String label = obj.getLocalName();
                            String newuri = getTypeURI(label);
                                mappedstmt = ResourceFactory.createStatement(mappedstmt.getSubject(),
                                                                             mappedstmt.getPredicate(),
                                                                             ResourceFactory.createResource(newuri));
                        }
                    }
                    if(null!=mappedstmt){
                        mod.add(mappedstmt);
                    }
                    if (s1.getPredicate().equals(RDFS.subClassOf) && s1.getSubject().equals(orig)) {
                        Resource resource = mappedstmt.getResource();
                        if (null == supertypes.get(resource)) {
                            supertypes.put(resource, new HashSet());
                        }
                        if(resource.getLocalName().equals(subj.getLocalName())){
                            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE,
                                    "Could not import the types, the type "
                                    + subj.getLocalName()
                                    + " has a supertype with the same name");

                        }
                        HashSet al = (HashSet) supertypes.get(resource);
                        al.add(subj);
                    }
                }
                //existing
                getKnowledgeMap().changedType(subj);
                if (null != listener) {
                    String label = null;
                    if (subj.hasProperty(RDFS.label)) {
                        label = subj.getProperty(RDFS.label).getString();
                    }
                    listener.importedEntity(null == label ? "(No label)" : label);
                }
            }


            for (Iterator i = supertypes.keySet().iterator(); i.hasNext();) {
                Resource supres = (Resource) i.next();
                HashSet subs = (HashSet) supertypes.get(supres);
                if(!clsExists(supres.getURI())){
                    throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Could not import the types, the supertype "
                                                                             + supres.getURI()
                                                                             + " does not exist for these subtypes: " +
                                                                             subs);
                }
            }
            final HashSet tofix = new HashSet();
            tofix.addAll(anew.values());
            tofix.addAll(afresh.values());
            final HashSet fixed = new HashSet();
            Mapper orderfixer = new Mapper(){
                public Object map(Object o) {
                    Resource res2 = (Resource) o;
                    Resource res = mod.getResource(res2.getURI());
                    if (fixed.contains(res.getURI())) {

                        return null;
                    }
                    Resource order = null;

                    //if the type is its own order
                    if(Workbench.isOrderType(res.getURI())){
                        order=res;
                    }

                    //otherwise, look up the super-type's order.
                    if(null==order){
                        if(!res.hasProperty(RDFS.subClassOf)) {
                            logger.error("Type doesn't have superclass: " + res.getURI());
                        }
                        Resource superres = res.getRequiredProperty(RDFS.subClassOf).getResource();
                        map(superres);
                        if (!superres.hasProperty(Types.order)) {
                            logger.error("Type doesn't have order: " + superres.getURI());
                        }
                        order= superres.getRequiredProperty(Types.order).getResource();
                    }

                    if (!res.hasProperty(Types.order, order)) {
                        Resource origorder=null;
                        if (res.hasProperty(Types.order)) {
                            origorder = res.getProperty(Types.order).getResource();
                            res.getProperty(Types.order).changeObject(order);
                        } else {
                            res.addProperty(Types.order, order);
                        }

                        if (!tofix.contains(res2)) {
                            //this was a type that was not one of the imported types, but its order had to be fixed
                            //therefore, we have to mark this type as being modified.
                            logger.warn("Order statement was corrected for type: " + res.getURI() + ", to order: "
                                        + order.getURI() + ", original order: " + (null == origorder ? "(none)"
                                                                                   : origorder.getURI()));
                            getKnowledgeMap().changedType(res);
                        }
                    }
                    fixed.add(res.getURI());
                    return null;
                }
            };
            orderfixer.apply(tofix);

            commit = true;
            if(null!=mappingListener){
                HashMap newMap = new HashMap();
                for (Iterator i = typeMap.keySet().iterator(); i.hasNext();) {
                    Resource orig = (Resource) i.next();
                    Resource dest = (Resource) typeMap.get(orig);
                    newMap.put(orig.getURI(), dest.getURI());
                }
                mappingListener.importedTypeMap(newMap);

            }
        } finally {
            Workbench.unlockread(histModel);
            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }
    }


    /**
     * Export the RDF for the given Type
     * @param cls
     * @return
     * @throws DepoException
     */
    public Model exportClsModel(ClsRef cls) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            String typeUri = getTypeURI(cls.getName());
            if (!clsExists(typeUri)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class doesn't exist: " + cls.getName());
            }
            Model result = ModelFactory.createDefaultModel();
            Resource typeres = tMod.getResource(typeUri);
            Collection stmts =
                Workbench.getRevisionModelStrategy().getTypeRevisionItemStrategy().getStatements(typeres, null);
            result.add(new ArrayList(stmts));

            result.setNsPrefix("rdf", RDF.getURI());
            result.setNsPrefix("rdfs", RDFS.getURI());
            result.setNsPrefix("depo", Types.getURI());
            result.setNsPrefix("dsys", KM.getURI());
            result.setNsPrefix("type",
                               getKnowledgeMap().getProject().getNSUriString() + "/" + Workbench.URI_PATH_TYPES + "#");

            return result;
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }


    /**
     * Return a tree structure of {@link java.util.Map} instances for the subclasses of the given class.
     *
     * @param cls a Cls ref
     *
     * @return a {@link java.util.Map} containing as keys the ClsMapRefs of all immediate subclasses of the cls Type,
     *         and as values Maps containing all of the ClsMapRefs of their subtypes and so on.  If a Type has no
     *         subclasses then the value will be an empty Map (not null).
     */
    public java.util.Map getSubClsTree(ClsRef cls) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            ClsMapRef clsMapRef = clsMapRef(cls);
            SubclassesTreeQuery stq = new SubclassesTreeQuery(getKnowledgeMap(), tMod, clsMapRef);
            return stq.execMap();
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Return a tree structure of {@link java.util.Map} instances for the subclasses of the given class.
     */
    public java.util.Map getSubClsTree() throws DepoException {
        return getSubClsTree(Utility.clsRef("Resource"));
    }

    /**
     * Return a flat list of ClsMapRefs for the subclasses of the given class.
     *
     * @param cls a Cls ref
     *
     * @return a {@link java.util.Collection} containing the ClsMapRefs of all direct and indirect subclasses of the
     *         given Type.
     */
    public Collection getSubClsList(ClsRef cls) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        try {
            ClsMapRef clsMapRef = clsMapRef(cls);
            SubclassesTreeQuery stq = new SubclassesTreeQuery(getKnowledgeMap(), tMod, clsMapRef);
            return stq.execFlat();
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Return a flat list of ClsMapRefs for the subclasses of Resource.
     *
     * @return a {@link java.util.Collection} containing the ClsMapRefs of all direct and indirect subclasses of Resource
     */
    public Collection getSubClsList() throws DepoException {
        return getSubClsList(Utility.clsRef("Resource"));
    }

    /**
     * Change the super type for a type to the given type.
     * @param child the input type
     * @param newParent the new supertype
     * @throws DepoException if either type does not exist, or if the supertype given is not the same order, or is actually a subtype of the input type
     * 
     */
    public void changeSuperCls(ClsRef child, ClsRef newParent) throws DepoException{
        getKnowledgeMap().writelockMap();
        final Model mod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {

            String childUri = getTypeURI(child.getName());
            String parentUri = getTypeURI(newParent.getName());
            if (!clsExists(childUri)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class doesn't exist: " + child.getName());
            } else if (!clsExists(parentUri)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class doesn't exist: " + newParent.getName());
            }
            Resource childRes = mod.getResource(childUri);
            Resource parentRes = mod.getResource(parentUri);
            Resource parentOrderRes = parentRes.getRequiredProperty(Types.order).getResource();
            if (!childRes.hasProperty(Types.order, parentOrderRes)) {
                throw new DepoException(DepoErrorCodes.NOT_SUPPORTED,
                                        "Cannot change supertype to a type with a different Order");
            }
            Collection subs = getSubClsList(child);
            HashSet suburis = new HashSet(Mapper.beanMap("maprefUri", subs));
            if(suburis.contains(parentUri)){
                throw new DepoException(DepoErrorCodes.NOT_SUPPORTED,
                                        "Cannot change supertype to a type that is a subtype of the input type.");
            }
            childRes.getProperty(RDFS.subClassOf).changeObject(parentRes);
            getKnowledgeMap().changedType(childRes);

            commit = true;
        } finally {
            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }

    }
    /**
     * Change the Order of a Type and all subtypes.
     * @param cls the Type to change
     * @param ord the Order to change to
     * @throws DepoException
     */
    public void changeClsOrder(ClsRef cls, ClsRef ord) throws DepoException{
        getKnowledgeMap().writelockMap();
        final Model mod = getKnowledgeMap().writelockTypes();
        boolean commit = false;
        try {
            String clsUri = getTypeURI(cls.getName());
            String ordUri = getTypeURI(ord.getName());
            if (!clsExists(clsUri) ){
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class doesn't exist: " + cls.getName());
            }else if(!clsExists(ordUri)){
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Class doesn't exist: " + ord.getName());
            }
            Resource ordres = mod.getResource(ordUri);
            if(!ordres.hasProperty(Types.order,ordres)){
                throw new DepoException(DepoErrorCodes.NOT_SUPPORTED,
                                        "The input order type is not itself an order: "
                                        + ord.getName());
            }
            Resource res = mod.getResource(clsUri);
            res.getRequiredProperty(Types.order).changeObject(ordres);
            getKnowledgeMap().changedType(res);

            Collection subs=getSubClsList(cls);
            for (Iterator i = subs.iterator(); i.hasNext();) {
                ClsMapRef sub = (ClsMapRef) i.next();
                Resource clsres = mod.getResource(sub.getMaprefUri());
                clsres.getRequiredProperty(Types.order).changeObject(ordres);
                getKnowledgeMap().changedType(clsres);
            }
            commit=true;

        } finally {
            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }
    }

    public synchronized void setAllowedParents(PropertyRef property, ClsRef domain, Collection parents)
        throws DepoException {

        boolean commit = false;
        // An overriding property is formulated with this class Uri and the property name
        String overridenPropUri = Protege.getURI() + domain.getName() + "_" + property.getName();
        Resource baseProperty = null;
        Resource propResource = null;
        Resource domainClsResource = null;
        com.hp.hpl.jena.rdf.model.Property prop = null;
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().writelockTypes();
        try {
            baseProperty = tMod.getResource(property.getMaprefUri());
            propResource = tMod.getResource(overridenPropUri);
            domainClsResource = tMod.getResource(getKnowledgeMap().getTypeURI(domain.getName()));
            getKnowledgeMap().assertHistoryUnlocked(tMod, domainClsResource);
            StmtIterator iter = propResource.listProperties(Protege.allowedParents);
            tMod.remove(iter);
            // set the type
            propResource.addProperty(RDF.type, Protege.OverridingProperty);
            propResource.addProperty(Protege.overriddenProperty, baseProperty);
            propResource.addProperty(Protege.domain, domainClsResource);
            propResource.addProperty(RDFS.range, RDFS.Class);
            // Add in the allowedParents
            
            for (Iterator it = parents.iterator(); it.hasNext();) {
                ClsMapRef ci = (ClsMapRef) it.next();
                try {
                    Resource clsResource = tMod.getResource(ci.getMaprefUri());
                    propResource.addProperty(Protege.allowedParents, clsResource);
                    logger.debug("Set property " + propResource.getURI() + " value cls: " + clsResource.getURI());
                } catch (RDFException e) {
                    logger.error("failure setting property value: " + e.getMessage());
                    throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
                }
            }
            if (!domainClsResource.hasProperty(Types.propertyOverride, propResource)) {
                domainClsResource.addProperty(Types.propertyOverride, propResource);
            }

            clearEmptyConstraint(domainClsResource, propResource);
            getKnowledgeMap().changedType(domainClsResource);
            commit = true;
        } catch (RDFException e) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
        } finally {
            getKnowledgeMap().commitTypes(commit)
                .commitMap(commit);
        }

    }
}
