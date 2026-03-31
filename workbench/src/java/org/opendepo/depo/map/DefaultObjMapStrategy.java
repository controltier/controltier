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
* DefaultObjMapStrategy.java
*
* Created on February 4, 2004, 1:34 PM
* $Id: DefaultObjMapStrategy.java 9980 2010-05-14 01:39:54Z gschueler $
*/

package org.opendepo.depo.map;


import com.controltier.model.gen.InstanceRep;
import com.controltier.shared.reports.Constants;
import com.controltier.shared.reports.ReportAgent;
import com.hp.hpl.jena.datatypes.xsd.XSDDatatype;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.commons.collections.Predicate;
import org.apache.log4j.Logger;
import org.dom4j.Element;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.map.query.*;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.crypto.CryptoFacility;
import org.opendepo.services.document.ProjectDocumentOptions;
import org.opendepo.services.mbuilder.*;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.version.VersionFacility;
import org.opendepo.utils.Mapper;
import org.opendepo.utils.ProgressListener;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.*;
import java.util.Map;


/**
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9980 $
 */
public class DefaultObjMapStrategy implements ObjMapStrategy {
    private static Logger logger = Logger.getLogger(DefaultObjMapStrategy.class);
    private static String DEPONT_RESOURCE_URI = DepoConstants.DEPONT_URI + "Resource";
    private static String DEPONT_RESOURCES_URI = DepoConstants.DEPONT_URI + "resources";
    private static String DEPONT_MAP_URI = DepoConstants.DEPONT_URI + "map";
    private static String DEPONT_MAPSN_PROPERTY = "mapSn";
    /**
     * Facet for class requiring instance names be unique within a class.
     */
    private static String DEPONT_INST_NAME_UNIQUE_PROPERTY = "uniqueInstanceNames";


    ExtKnowledgeMap knowledgeMap;

    /**
     * Creates a new instance of DefaultObjMapStrategy
     */
    public DefaultObjMapStrategy() {
    }

    /**
     * Creates a new instance of DefaultObjMapStrategy
     */
    public DefaultObjMapStrategy(ExtKnowledgeMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    public void setKnowledgeMap(ExtKnowledgeMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    public ExtKnowledgeMap getKnowledgeMap() {
        return knowledgeMap;
    }

    private String clsMaprefUri(String name) {
        return Workbench.getTypeUri(getKnowledgeMap().getProject(), name);
    }

    private String clsMaprefUri(ClsRef ref) {
        return clsMaprefUri(ref.getName());
    }

    private ClsMapRef clsMapRef(ClsRef ref) {
        String uri = clsMaprefUri(ref);
        return new ClsMapRefPrvt(ref.getName(), uri);
    }

    private static class ClsMapRefPrvt implements ClsMapRef {
        String name;
        String maprefUri;

        public ClsMapRefPrvt(String name, String maprefUri) {
            this.name = name;
            this.maprefUri = maprefUri;
        }

        public ClsMapRefPrvt(ClsRef cls, MapRef map) {
            this(cls.getName(), map.getMaprefUri());
        }

        public String getName() {
            return name;
        }

        public String getMaprefUri() {
            return maprefUri;
        }
    }

    private String findUniqueName(String name, int val) {
        if (name.matches(".*\\$ID\\$.*")) {
            return name.replaceFirst("\\$ID\\$", Integer.toString(val));
        }
        return name;
    }

    /**
     * Create a new entity instance with specified name and class.
     *
     * @param aname Local name to give instance
     * @param cls   Type of instance
     *
     * @return Instance object
     *
     * @throws DepoException if model error
     * @impl Write Map, Write Objects, Read Types
     */
    public Instance createInstance(String aname, ClsRef cls) throws DepoException {
        Resource instResource = null;
        Resource clsResource = null;
        Model mMod = getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        boolean commit = false;
        try {
            if(!getKnowledgeMap().clsExists(clsMaprefUri(cls))){
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                        "Cannot create the instance, because the type does not exist: "
                                        + cls.getName());
            }

            // If the isUniqueInstanceName facet is true, then
            // check to see if the specified name has already been used.
            String name = aname;
            if (aname.matches(".*\\$ID\\$.*")) {
                int i = 1;
                name = findUniqueName(aname, i++);
                if (getKnowledgeMap().isUniqueInstanceNames(cls)) {
                    while (isInstanceNameUsed(name, cls)) {
                        name = findUniqueName(aname, i++);
                    }
                }

            } else if (getKnowledgeMap().isUniqueInstanceNames(cls) && isInstanceNameUsed(name, cls)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR, 0,
                                        "An object with the name '" + name + "' already exists for the class "
                                        + cls.getName());
            }

            // Get the Class resource
            clsResource = tMod.getResource(clsMaprefUri(cls));
            instResource =
            oMod.createResource(getKnowledgeMap().newObjectURI(), clsResource).addProperty(RDFS.label, name);

            if (clsResource.hasProperty(Types.order, Types.Setting)) {
                List defaultValues =
                    (List) getKnowledgeMap().getDefaultValues(Utility.propertyRef(Types.settingValueEncrypted), cls);
                if(null != defaultValues && defaultValues.size() == 1 &&
                             "true".equals(defaultValues.get(0))){
                    instResource.addProperty(Types.settingValueEncrypted, true);
                }
            }
            logger.debug("Created new instance: " + name + " maprefUri: " + instResource.toString());
            ReportAgent.logObjectInfo(instResource.getURI(),
                                 getKnowledgeMap().getProject().getName(),
                                 getKnowledgeMap().getDeltaContext().getAuthor(),
                                 name,
                                 cls.getName(),
                                 "Create Object",
                                 Constants.ActionType.CREATE,
                                 getKnowledgeMap().getDeltaContext().getComment());

            getKnowledgeMap().createdObject(instResource); //added an object
            commit = true;
            return (Instance) new EntityInstance(getKnowledgeMap(), instResource.toString(), name);
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)//commit or abort objects changes
                .unlockTypes()//release read lock
                .commitMap(commit); //commit or abort map changes
        }
    }

    /**
     * Return the value of the setting object.  Optionally decrypt it if it is encrypted.
     * @param inst reference to the entity
     * @param decrypt true to decrypt the value if it is encrypted.
     * @return the value of the setting
     * @throws DepoException
     */
    public String getSettingValue(InstanceRef inst, boolean decrypt) throws DepoException{
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().readlockObjects();
        try{

            if (!instanceExists(inst)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "Instance does not exist: " + inst.getMaprefUri());
            }
            Resource instResource = oMod.getResource(inst.getMaprefUri());
            Resource clsResource = tMod.getResource(instResource.getProperty(RDF.type).getResource().getURI());
            if (!clsResource.hasProperty(Types.order, Types.Setting)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR,
                                        "Instance is not a Setting entity as expected: " + inst.getMaprefUri());
            }
            if(!instResource.hasProperty(Types.settingValue)){
                return null;
            }
            if (instResource.hasProperty(Types.settingValueEncrypted, true) && decrypt) {
                //decrypt the value
                String ciphered = instResource.getProperty(Types.settingValue).getString();
                return CryptoFacility.instance().decryptString(ciphered);

            } else {
                return instResource.getProperty(Types.settingValue).getString();
            }

        } catch (CryptoFacility.CryptoException e) {
            logger.error("Unable to decrypt setting value: " + e.getMessage(), e);
            throw new DepoException(DepoErrorCodes.CRYPTO_FACILITY_GENERAL_ERROR,
                                    "Unable to decrypt setting value: " + e.getMessage());
        }finally{
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }
    /**
     * Sets the settingValue property of the specified Setting instance.  The value will be
     * encrypted if the Setting instance has the settingValueEncrypted property.
     *
     * @param inst reference to the instance
     * @param value the value
     * @throws DepoException if the instance does not exist, or the instance is not a Setting-ordered instance
     */
    public void setSettingValue(InstanceRef inst, String value) throws DepoException{

        Resource instResource = null;
        Resource clsResource = null;
        Model mMod = getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        boolean commit = false;
        try{
            if(!instanceExists(inst)){
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,"Instance does not exist: " + inst.getMaprefUri());
            }
             instResource = oMod.getResource(inst.getMaprefUri());
             clsResource = tMod.getResource(instResource.getProperty(RDF.type).getResource().getURI());
            if(!clsResource.hasProperty(Types.order,Types.Setting)){
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR,
                                        "Instance is not a Setting entity as expected: " + inst.getMaprefUri());
            }
            if(instResource.hasProperty(Types.settingValueEncrypted,true)){
                //Encrypt the value before storing it.
                setEncryptedValue(inst, Types.settingValue, value);
            }else{
                if (instResource.hasProperty(Types.settingValue)) {
                    instResource.removeAll(Types.settingValue);
                }
                instResource.addProperty(Types.settingValue, value);
                getKnowledgeMap().changedObject(instResource);
            }
            commit=true;
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)//commit or abort objects changes
                .unlockTypes()//release read lock
                .commitMap(commit); //commit or abort map changes
        }
    }

    /**
     * Sets the property value of the specified instance, the value will be encrypted.
     *
     * @param inst  reference to the instance
     * @param prop the property.
     * @param value the value, or null to remove the property
     *
     * @throws DepoException if the instance does not exist, or the instance is not a Setting-ordered instance
     */
    public void setEncryptedValue(InstanceRef inst, Property prop, String value) throws DepoException {

        Resource instResource = null;
        Model mMod = getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        boolean commit = false;
        try {
            if (!instanceExists(inst)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "Instance does not exist: " + inst.getMaprefUri());
            }
            instResource = oMod.getResource(inst.getMaprefUri());
            if (instResource.hasProperty(prop)) {
                instResource.removeAll(prop);
                getKnowledgeMap().changedObject(instResource);
            }
            if(null!=value){
                //Encrypt the value before storing it.
                String encrypted = CryptoFacility.instance().encryptString(value);
                instResource.addProperty(prop, encrypted);
                getKnowledgeMap().changedObject(instResource);
            }
            commit = true;
        } catch (CryptoFacility.CryptoException e) {
            logger.error("Unable to store encrypted property value: "+prop+", " + e.getMessage(), e);
            throw new DepoException(DepoErrorCodes.CRYPTO_FACILITY_GENERAL_ERROR,
                                    "Unable to store encrypted property value: " + prop + ", " + e.getMessage());
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)//commit or abort objects changes
                .unlockTypes()//release read lock
                .commitMap(commit); //commit or abort map changes
        }
    }

    /**
     * Creatse a new reference object and attaches to assembly references
     *
     * @param assembly
     * @param ref
     *
     * @return
     */
    private Resource createReferenceResource(final Resource assembly, final ReferenceDesc ref) {
        boolean commit = false;
        getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        getKnowledgeMap().readlockTypes(); //read from types
        final Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        final Resource refRes;
        try {
            refRes = oMod.createResource(getKnowledgeMap().newObjectURI(), Types.Reference);
            refRes.addProperty(RDFS.label, ref.getName());
            refRes.addProperty(RDFS.comment, ref.getDescription());
            refRes.addProperty(Types.resource_project, ref.getResourceProject());
            refRes.addProperty(Types.resource_classname, ref.getResourceType());
            refRes.addProperty(Types.resource_name, ref.getResourceName());
            refRes.addProperty(Types.resource_exists, ref.getResourceExists());

            assembly.addProperty(Types.references, refRes);
        } finally {
            commit = true;
            getKnowledgeMap()
                .commitObjects(commit)//commit or abort objects changes
                .unlockTypes()//release read lock
                .commitMap(commit);
        }
        return refRes;
    }

    /**
     * @param assembly
     * @param desc
     *
     * @return
     *
     * @throws DepoException
     */
    public Reference addReference(final ReferenceDesc desc, final InstanceRef assembly)
        throws DepoException {
        final Resource refRes;
        getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        getKnowledgeMap().readlockTypes(); //read from types
        final Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        boolean commit = false;
        try {
            if (!instanceExists(assembly)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR, 0,
                                        "Assembly does not exist: " + assembly.getMaprefUri());
            }

            final Resource res = oMod.getResource(assembly.getMaprefUri());
            refRes = createReferenceResource(res, desc);
            getKnowledgeMap().changedObject(res);
            commit = true;

        } finally {
            getKnowledgeMap()
                .commitObjects(commit)//commit or abort objects changes
                .unlockTypes()//release read lock
                .commitMap(commit); //commit or abort map changes
        }
        return new ReferenceImpl(getKnowledgeMap(), assembly.getMaprefUri(), refRes.getURI(), desc.getName());
    }

    /**
     * Returns Reference given a InstanceRef
     *
     * @param reference
     *
     * @return
     *
     * @throws DepoException
     */
    public Reference getReference(final ReferenceRef reference) throws DepoException {
        final Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (!referenceExists(reference)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, 0,
                                        "The reference does not exist: " + reference.getMaprefUri());
            }
            final Resource inres = oMod.getResource(reference.getReferenceMaprefUri());
            ResIterator ri = oMod.listSubjectsWithProperty(Types.references, inres);
            Resource entRes;
            if (ri.hasNext()) {
                entRes = ri.nextResource();
            } else {
                throw new DepoException(DepoErrorCodes.MAP_CONFIG_STATE_ERROR, "The Reference has no owner");
            }
            final String name = inres.getProperty(RDFS.label).getString();
            return new ReferenceImpl(getKnowledgeMap(), entRes.getURI(), inres.getURI(), name);
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Check if Reference exists in Model
     *
     * @param reference
     *
     * @return
     *
     * @throws DepoException
     */
    public boolean referenceExists(final ReferenceRef reference) throws DepoException {
        boolean exists = false;
        final Model oMod = getKnowledgeMap().readlockObjects();
        try {
            final Resource inres = oMod.getResource(reference.getReferenceMaprefUri());
            if (oMod.contains(inres, RDF.type, Types.Reference)) {
                exists = true;
            }
        } finally {
            getKnowledgeMap().unlockObjects();
        }

        return exists;
    }

    public Collection getReferences(final InstanceRef reference) throws DepoException {
        final Collection c = new ArrayList();
        final Model oMod = getKnowledgeMap().readlockObjects();
        try {
            final Resource inres = oMod.getResource(reference.getMaprefUri());
            final Selector selector = new SimpleSelector(inres, Types.references, (RDFNode) null);
            final StmtIterator iter = oMod.listStatements(selector);
            while (iter.hasNext()) {
                final Statement stmt = (Statement) iter.next();
                final RDFNode object = stmt.getObject();
                if (object.canAs(Resource.class)) {
                    final Resource ref = (Resource) object;
                    logger.debug("getReferences() found reference: " + ref.getURI());
                    c.add(getReference(Utility.referenceRef(reference.getMaprefUri(), ref.getURI())));
                }
            }
        } finally {
            getKnowledgeMap().unlockObjects();
        }
        return c;
    }


    /**
     * @impl Write Map, Write Objects
     */
    public void deleteReference(final ReferenceRef reference) throws DepoException {
        Resource refResource = null;
        getKnowledgeMap().writelockMap();
        getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            refResource = oMod.getResource(reference.getReferenceMaprefUri());
            ResIterator ri = oMod.listSubjectsWithProperty(Types.references, refResource);
            Resource entRes;
            if (ri.hasNext()) {
                entRes = ri.nextResource();
            } else {
                throw new DepoException(DepoErrorCodes.MAP_CONFIG_STATE_ERROR, "The Reference has no owner");
            }
            getKnowledgeMap().assertHistoryUnlocked(oMod, entRes);
            // remove all of its properties safely
            logger.debug("deleteReference called: referenceMaprefUri:" + reference.getReferenceMaprefUri()
                         + ", maprefUri: "
                         + reference.getMaprefUri() + ", deleting reference of entity:" + entRes);
            oMod.remove(ResourceFactory.createStatement(entRes, Types.references, refResource));
            StmtIterator props = oMod.listStatements(Workbench.safeSelector(refResource, null, (RDFNode) null));
            oMod.remove(props);

            getKnowledgeMap().changedObject(entRes);
            commit = true;
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }

    }

    /**
     * Make a copy of an entity instance with specified name.
     *
     * @param instance
     * @param name
     *
     * @return
     *
     * @throws DepoException
     */
    public Instance copyInstance(InstanceRef instance, String name) throws DepoException {
        return copyInstance(instance, name, false);
    }

    /**
     * Make a copy of an entity instance with specified name.
     *
     * @param instance     an <code>Instance</code> value
     * @param name         a <code>String</code> value
     * @param copyReferers a flag signifying whether to copy referer objects
     *
     * @return an <code>Instance</code> value
     *
     * @throws DepoException if an error occurs
     */
    public Instance copyInstance(InstanceRef instance, String name, boolean copyReferers) throws DepoException {
        return copyInstance(instance, name, copyReferers, true);
    }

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
     * @throws DepoException if an error occurs
     */
    public Instance copyInstance(InstanceRef instance, String name, boolean copyReferers, boolean copyResources)
        throws DepoException {
        Resource srcResource = null;
        Instance newInstance = null;
        Model mMod = getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        boolean commit = false;
        try {
            Instance orig = getInstance(instance);
            ClsRef cls = orig.getType();
            newInstance = createInstance(name, cls);
            Resource newResource = oMod.getResource(newInstance.getMaprefUri());
            srcResource = oMod.getResource(instance.getMaprefUri());
            Selector selector = Workbench.safeSelector(srcResource, null, (RDFNode) null);
            StmtIterator iter = oMod.listStatements(selector);
            while (iter.hasNext()) {
                Statement stmt = iter.nextStatement();
                if ((stmt.getPredicate()).equals(RDFS.label)) {
                    //ignore
                } else if (stmt.getPredicate().equals(Types.resources) && !copyResources) {
                    //skip
                } else {
                    oMod.add(oMod.createStatement(newResource, stmt.getPredicate(), stmt.getObject()));
                    logger.debug("Added property statement. " + stmt.getPredicate()
                                 + ", objecct: " + stmt.getObject().toString());
                }
            }
            if (copyReferers) {
                selector = Workbench.safeSelector(null, Types.resources, srcResource);
                iter = oMod.listStatements(selector);
                while (iter.hasNext()) {
                    Statement stmt = iter.nextStatement();
                    Resource parent = stmt.getSubject();
                    org.opendepo.depo.map.Property prop =
                        (org.opendepo.depo.map.Property) getKnowledgeMap().getProp(Types.resources.toString());
                    // make sure subject isn't locked
                    if (!isVersionHistoryLocked(Utility.instanceRef(parent.getURI()))
                        && !isSingletonResourceOccupied(Utility.instanceRef(parent.getURI()), prop, newInstance)) {
                        logger.info("copying referer relation for resource copy");
                        oMod.add(oMod.createStatement(parent, Types.resources, newResource));
                    }
                }
            }
            commit = true;
            return newInstance;
        } catch (RDFException e) {
            logger.error("Error copying instance");
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_COPY_ERROR, 0, e.toString());
        } finally {
            getKnowledgeMap().commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);

        }
    }

    /**
     * Determines if an object has a child resource for a singleton allowed type.
     *
     * @param parent
     * @param property
     * @param child
     *
     * @return
     *
     * @throws DepoException
     */
    private boolean isSingletonResourceOccupied(InstanceRef parent,
                                                org.opendepo.depo.map.Property property,
                                                InstanceRef child) throws DepoException {
        Instance childInst = getInstance(child);
        return isSingletonResourceOccupied(parent, property, childInst.getType());
    }

    private boolean isSingletonResourceOccupied(InstanceRef parent,
                                                ClsRef childInstClsRef) throws DepoException {
        return isSingletonResourceOccupied(parent,
                                           getKnowledgeMap().getProp(Types.resources.getURI()),
                                           childInstClsRef);

    }
    private boolean isSingletonResourceOccupied(InstanceRef parent,
                                                org.opendepo.depo.map.Property property,
                                                ClsRef childInstClsRef) throws DepoException {
        Instance parentInst = getInstance(parent);
        Cls parentInstCls = getKnowledgeMap().getCls(parentInst.getType().getMaprefUri());


        Collection allowed = property.getSingletonAllowedClses(parentInstCls);
        Collection uris = Mapper.beanMap("maprefUri", allowed);

        Collection supUris = Mapper.beanMap("maprefUri", getKnowledgeMap().getSuperclasses(childInstClsRef));
        supUris.add(getKnowledgeMap().getTypeURI(childInstClsRef.getName()));
        String founduri=null;

        for (Iterator i = supUris.iterator(); i.hasNext();) {
            String s = (String) i.next();
            if (uris.contains(s)) {
                founduri=s;
                break;
            }

        }
        if(null==founduri){
            return false;
        }
        Collection refRes = parentInst.getResources();
        boolean singletonFound = false;
        for (Iterator k = refRes.iterator(); k.hasNext();) {
            Instance instance1 = (Instance) k.next();
            ArrayList superUris = new ArrayList();
            Cls type = instance1.getType();
            Collection types = getKnowledgeMap().getSuperclasses(type);
            types.add(type);
            Collection typeuris = Mapper.beanMap("maprefUri", types);
            if (typeuris.contains(founduri)) {
                //this resource of the parent is an instance of the singleton allowed class
                return true;
            }

        }


        return false;
    }

    /**
     * Checks to see if specified instance has a resource of type childClsRef.
     *
     * @param parentInst
     * @param childClsRef
     *
     * @return
     *
     * @throws DepoException
     */
    private boolean hasResource(Instance parentInst, ClsRef childClsRef) throws DepoException {
        Collection c = getResources(parentInst);
        for (Iterator it = c.iterator(); it.hasNext();) {
            Instance childInst = (Instance) it.next();
            Cls childInstCls = childInst.getType();
            if (childInstCls.getName().equals(childClsRef.getName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * @impl Write Map, Write Objects
     */
    public void deleteInstance(InstanceRef instance) throws DepoException {
        Resource instResource = null;
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();

        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        boolean commit = false;
        try {
            instResource = oMod.getResource(instance.getMaprefUri());
            getKnowledgeMap().assertHistoryUnlocked(oMod, instResource);
            RefererLockedQuery rlq = new RefererLockedQuery(getKnowledgeMap(), oMod, histMod, instance);
            Collection lockedRefs = rlq.exec();
            String name = instResource.getProperty(RDFS.label).getString();
            Cls cls = getKnowledgeMap().getCls(instResource.getProperty(RDF.type).getResource().getURI());
            if (lockedRefs.size() > 0) {

                ReportAgent.logObjectInfo(instResource.getURI(),
                                     getKnowledgeMap().getProject().getName(),
                                     getKnowledgeMap().getDeltaContext().getAuthor(),
                                     name,
                                     cls.getName(),
                                     "Delete Object",
                                     Constants.ActionType.FAIL,
                                     getKnowledgeMap().getDeltaContext().getComment());
                throw new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                        "Instance cannot be deleted, because one or more referers that contain" +
                                        " it have locked version histories: " + instance.getMaprefUri());
            }
            // remove all of its properties safely
            StmtIterator props = oMod.listStatements(Workbench.safeSelector(instResource, null, (RDFNode) null));
            oMod.remove(props);

            // now remove any external references other instances might have to it
            // safely
            Selector selector = Workbench.safeSelector(null, null, instResource);
            StmtIterator iter = oMod.listStatements(selector);
            ArrayList toRemove = new ArrayList();
            while (iter.hasNext()) {
                Statement stmt = (Statement) iter.next();
                if (stmt.getPredicate().equals(Types.resources)) {
                    getKnowledgeMap().changedObject(stmt.getSubject());
                    logger.debug("Removing external reference to maprefUri: " + instResource.toString()
                                 + " referer: " + stmt.getSubject().toString());
                }
                logger.debug("Removing external reference to maprefUri: " + instResource.toString()
                             + " referer: " + stmt.getSubject().toString() + " (pred: " + stmt.getPredicate() + ")");

                toRemove.add(stmt);
            }
            for (Iterator i = toRemove.iterator(); i.hasNext();) {
                Statement statement = (Statement) i.next();
                oMod.remove(statement);
            }
            getKnowledgeMap().deletedObject(instResource);
            commit = true;
            ReportAgent.logObjectInfo(instResource.getURI(),
                                 getKnowledgeMap().getProject().getName(),
                                 getKnowledgeMap().getDeltaContext().getAuthor(),
                                 name,
                                 cls.getName(),
                                 "Delete Object",
                                 Constants.ActionType.DELETE,
                                 getKnowledgeMap().getDeltaContext().getComment());
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }

    }


    /**
     * Return comment about object
     *
     * @param instance
     *
     * @return
     */
    public synchronized String getDocumentation(final InstanceRef instance) {
        return getLiteralPropertyValue(instance, RDFS.comment);
    }

    /**
     * Given a property which is a literal, return the value.
     *
     * @param instance
     * @param property
     *
     * @return
     */
    public synchronized String getLiteralPropertyValue(final InstanceRef instance, final Property property) {
        String litValue = "";
        final Model oMod = getKnowledgeMap().readlockObjects();
        try {
            final Resource instResource = oMod.getResource(instance.getMaprefUri());
            final Statement stmt = instResource.getProperty(property);
            if (null != stmt && null != stmt.getObject()) {
                final Literal literal = stmt.getLiteral();
                litValue = literal.toString();
            }
            return litValue;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public Instance getInstance(InstanceRef mapref) throws DepoException {
        // Test if the maprefUri string is a valid URI
        try {
            java.net.URI uri = new java.net.URI(mapref.getMaprefUri());
        } catch (java.net.URISyntaxException e) {
            logger.error(
                "MaprefUri '" + mapref.getMaprefUri() + "' is an invalid URI string. Reason: " + e.getReason());

            throw new DepoException(DepoErrorCodes.INVALID_URI,
                                    0,
                                    "MaprefUri '" + mapref.getMaprefUri() + "' is an invalid URI string. Reason: " +
                                    e.getReason());
        }
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (instanceExists(mapref)) {
                Resource inres = oMod.getResource(mapref.getMaprefUri());
                String name = inres.getRequiredProperty(RDFS.label).getString();

                //Resource clsRes = inres.getProperty(RDF.type).getResource();
                //Cls cls = getKnowledgeMap().getCls(clsRes.getURI());
                return new EntityInstance(getKnowledgeMap(), mapref.getMaprefUri(), name);
            } else {
                logger.debug("Instance does not exist: " + mapref.getMaprefUri());
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "Instance not found: " + mapref.getMaprefUri());
            }
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public InstanceRep getInstanceRep(InstanceRef mapref) throws DepoException {
        return getInstance(mapref);
    }

    public InstanceRep getInstanceRep(String name, String type) throws DepoException {
        return getInstance(name, Utility.clsRef(type));
    }

    /**
     * Get the set of URIs for resources which are objects of the given property, for all the uris as subjects
     * @param uris instance URIs
     * @param prop
     * @return
     * @throws DepoException
     */
    public Collection getResourceProperties(Collection uris, Property prop) throws DepoException{

        getKnowledgeMap().readlockTypes();
        Model omod = getKnowledgeMap().readlockObjects();
        try {
            ArrayList l = new ArrayList();
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                Resource r = omod.getResource(uri);
                if(r.hasProperty(prop)){
                    NodeIterator ni = omod.listObjectsOfProperty(r, prop);
                    while(ni.hasNext()){
                        RDFNode node = ni.nextNode();
                        if (node.canAs(Resource.class)) {
                            l.add(((Resource) node.as(Resource.class)).getURI());
                        }
                    }
                }
            }
            return l;
        } finally {

            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Get the URIs of all classes in the hierarchy for the given instances
     * @param uris URIs of objects
     * @return URIs of classes
     * @throws DepoException
     */
    public Collection getClassesForInstances(Collection uris) throws DepoException{
        getKnowledgeMap().readlockTypes();
        Model omod = getKnowledgeMap().readlockObjects();
        try {
            ArrayList types = new ArrayList();
            for (Iterator iterator = uris.iterator(); iterator.hasNext();) {
                String uri = (String) iterator.next();

                if (instanceExists(Utility.instanceRef(uri))) {
                    Resource res = omod.getResource(uri);
                    Resource typ = res.getProperty(RDF.type).getResource();
                    types.add(typ.getURI());

                }
            }
            return getKnowledgeMap().getAllSuperclasses(types);
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * List the URIs of instances which match the view constraints
     * @param targetUri target to start with
     * @param prox proximity to traverse
     * @param direction "internal" or "external"
     * @return Collection of String
     * @throws DepoException
     */
    public Collection getViewInstances(String targetUri, int prox, String direction) throws DepoException {
        return getViewInstances(targetUri, prox, direction, null);
    }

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
     * @throws DepoException
     */
    public Collection getViewInstances(String targetUri, int prox, String direction, String excludedOrderUri) throws DepoException {
        Collection found = new ArrayList();
        Model tmod = getKnowledgeMap().readlockTypes();
        Model omod = getKnowledgeMap().readlockObjects();
        try{
            HashSet last = new HashSet();
            last.add(targetUri);
            for(int i=0;i<prox+1;i++){
                HashSet next = new HashSet();
                for(Iterator it = last.iterator();it.hasNext();){
                    String uri = (String) it.next();
                    if(found.contains(uri)){
                        continue;
                    }
                    if(instanceExists(Utility.instanceRef(uri))){

                        if (null != excludedOrderUri) {
                            Resource obj = omod.getResource(uri);
                            Resource type = tmod.getResource(obj.getRequiredProperty(RDF.type).getResource().getURI());
                            Resource ord = type.getRequiredProperty(Types.order).getResource();
                            if (excludedOrderUri.equals(ord.getURI())) {
                                continue;
                            }
                        }
                        //add this uri
                        found.add(uri);
                        if("internal".equals(direction)){
                            NodeIterator ni = omod.listObjectsOfProperty(omod.getResource(uri), Types.resources);
                            while (ni.hasNext()) {
                                RDFNode node = ni.nextNode();
                                if (node.canAs(Resource.class)) {
                                    Resource res = (Resource) node.as(Resource.class);
                                    next.add(res.getURI());
                                }
                            }
                        }else if("external".equals(direction)){
                            ResIterator ni = omod.listSubjectsWithProperty(Types.resources, omod.getResource(uri));
                            while (ni.hasNext()) {
                                Resource res = ni.nextResource();
                                next.add(res.getURI());
                            }
                        }
                    }
                }
                last=next;
            }
        }finally{
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
        return found;
    }
    /**
     * Return an empty collection if no matching instances found
     *
     * @impl Read Objects
     */
    public Collection getInstances(ContextPath cpath) throws DepoException {
        Collection instances = new ArrayList();
        String instanceName = cpath.lookupConstraintInstanceName();
        String targetClass = cpath.lookupTargetClassName();
        if (null != instanceName && null != targetClass) {
            // Query map for an instance with this cpath.
            String uriBase = getKnowledgeMap().getProject().getNSUriString();
            ClsRef cls = Utility.clsRef(targetClass);

            getKnowledgeMap().readlockObjects();
            try {
                Collection found = getDirectInstances(cls);
                for (Iterator iter = found.iterator(); iter.hasNext();) {
                    Instance inst = (Instance) iter.next();
                    if (inst.getName().equals(instanceName)) {
                        instances.add(inst);
                    }
                }
            } finally {
                getKnowledgeMap().unlockObjects();
            }
        }

        return instances;
    }

    /**
     * Return a collection of Instance objects if any are found with the specified resourceType and instanceName. Return
     * an empty collection if no matching instances found
     *
     * @impl Read Objects
     */
    public Collection getInstances(String resourceType, String instanceName) throws DepoException {
        Collection instances = new ArrayList();
        if (null != instanceName && null != resourceType) {
            // Query map for an instance with this cpath.
            String uriBase = getKnowledgeMap().getProject().getNSUriString();
            ClsRef cls = Utility.clsRef(resourceType);
            getKnowledgeMap().readlockObjects();
            try {
                Collection found = getDirectInstances(cls);
                for (Iterator iter = found.iterator(); iter.hasNext();) {
                    Instance inst = (Instance) iter.next();
                    if (inst.getName().equals(instanceName)) {
                        instances.add(inst);
                    }
                }
            } finally {
                getKnowledgeMap().unlockObjects();
            }
        }

        return instances;
    }

    public synchronized String getLocalName(InstanceRef instance) {
        String maprefUri = instance.getMaprefUri();
        return maprefUri.substring(maprefUri.indexOf("#") + 1, maprefUri.length());
    }


    /**
     * Lookup the name (ie, label) for the specified instance
     *
     * @impl Read Objects
     */
    public synchronized String getName(InstanceRef instance) {
        String name = "";
        String maprefUri = instance.getMaprefUri();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource instResource = oMod.getResource(maprefUri);
            Statement stmt = instResource.getProperty(RDFS.label);
            if (null != stmt && null != stmt.getObject()) {
                Literal label = stmt.getLiteral();
                name = label.toString();
            } else {
                name = getLocalName(instance);
            }
            return name;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    // generic lookup for properties containing instances as their values
    public synchronized Collection getObjects(InstanceRef instance, PropertyRef property) throws DepoException {
        Collection objects = new ArrayList();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource instResource = oMod.getResource(instance.getMaprefUri());
            com.hp.hpl.jena.rdf.model.Property prop = oMod.getProperty(property.getMaprefUri());
            for (StmtIterator iter = instResource.listProperties(prop); iter.hasNext();) {
                Statement stmt = iter.nextStatement();
                RDFNode object = stmt.getObject();
                if (object != null && object instanceof Resource) {
                    Resource r = (Resource) object;
                    objects.add(getInstance(Utility.instanceRef(r.getURI())));
                    logger.debug("Added object: " + r.toString());
                }
            }
            return objects;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /*
    public void delay(int secs){
        if(false){
            logger.debug("Beginning delay: "+secs+" seconds @"+System.currentTimeMillis());
            try{
                Thread.currentThread().sleep(secs*1000);
            }catch(InterruptedException e){
                logger.debug("caught interrupted exception");
            }
            logger.debug("Finish delay: "+secs+" seconds @"+System.currentTimeMillis());
        }
    }*/
    /**
     * @impl Write Map, Write Objects
     */
    public synchronized void setDocumentation(InstanceRef instance, String doc) throws DepoException {
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {

            Resource instResource = oMod.getResource(instance.getMaprefUri());
            getKnowledgeMap().assertHistoryUnlocked(oMod, instResource);
            if (oMod.contains(instResource, RDFS.comment)) {
                Statement stmt = instResource.getRequiredProperty(RDFS.comment);
                stmt.changeObject(doc);
            } else {
                oMod.add(instResource, RDFS.comment, doc);
            }

            getKnowledgeMap().changedObject(instResource);
            commit = true;
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }

    }

    /**
     * @impl Read Object
     */
    public synchronized Cls getOrder(InstanceRef instance) throws DepoException {
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (!instanceExists(instance)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "Instance doesn't exist: " + instance.getMaprefUri());
            }

            Resource inres = oMod.getResource(instance.getMaprefUri());
            Resource typeres = oMod.getProperty(inres, RDF.type).getResource();
            Cls type = getKnowledgeMap().getCls(typeres.getURI());

            return getKnowledgeMap().getOrder(type);
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    private void createTag(String name, String desc, Model oMod, String URI){

        Resource newtag = oMod.createResource(URI, KM.Tag);
        newtag.addProperty(RDFS.label, name);
        newtag.addProperty(RDFS.comment, null != desc ? desc : "");
    }

    /**
     * Add a set of tags to the instance, creating them if it does not exist, for the given property
     *
     * @param instance the instance ref
     * @param prop     the Property to set for the instance (e.g.: resources_tag)
     * @param tags     map from tagname to description
     */
    public void addTags(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, java.util.Map tags) {

        if (null == tags) {
            throw new IllegalArgumentException("Tags is empty or missing");
        }
        logger.debug("Adding tags to instance: " + instance + ", prop: " + prop + ", tags: " + tags);
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            Resource r = oMod.getResource(instance.getMaprefUri());
            java.util.Map alltags = listTags();
            for (Iterator i = tags.keySet().iterator(); i.hasNext();) {
                String tagname = (String) i.next();
                String desc = (String) tags.get(tagname);
                String tag = tagname.trim();
                if (!r.hasProperty(prop, tag)) {
                    if (!alltags.containsKey(tag)) {
                        createTag(tag, desc, oMod, getKnowledgeMap().newGenericURI("tag", oMod, "tag_"));
                    } else if ("".equals(alltags.get(tag))) {
                        for (ResIterator ri = oMod.listSubjectsWithProperty(RDF.type, KM.Tag); ri.hasNext();) {
                            Resource t = ri.nextResource();
                            if (tag.equals(t.getProperty(RDFS.label).getString())) {
                                ri.close();

                                t.getProperty(RDFS.comment).changeObject(desc);
                                break;
                            }
                        }
                    }
                    r.addProperty(prop, tag);
                    getKnowledgeMap().changedObject(r);

                }
            }

            commit = true;
        } finally {

            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * Add a single new tag to the instance, creating the tag if it does not exist, for the given property
     * @param instance the instance ref
     * @param prop the Property to set for the instance (e.g.: resources_tag)
     * @param tagname tag name
     * @param desc tag description
     */
    public void addTag(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, String tagname, String desc){

        if(null==tagname || "".equals(tagname.trim())){
            throw new IllegalArgumentException("Tag name is empty or missing");
        }
        logger.debug("Adding tag ton instance: " + instance + ", prop: " + prop + ", tag: " + tagname + ", desc: " + desc);   
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            String tag = tagname.trim();
            Resource r = oMod.getResource(instance.getMaprefUri());
            if (!r.hasProperty(prop, tag)) {
                java.util.Map alltags = listTags();
                if (!alltags.containsKey(tag)) {
                    createTag(tag, desc, oMod, getKnowledgeMap().newGenericURI("tag", oMod, "tag_"));
                }else if("".equals(alltags.get(tag))){
                    for(ResIterator ri = oMod.listSubjectsWithProperty(RDF.type,KM.Tag);ri.hasNext();){
                        Resource t = ri.nextResource();
                        if(tag.equals(t.getProperty(RDFS.label).getString())){
                            ri.close();

                            t.getProperty(RDFS.comment).changeObject(desc);
                            break;
                        }
                    }
                }
                r.addProperty(prop, tag);
                getKnowledgeMap().changedObject(r);

            }
            commit = true;
        }finally{

            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * Remove a set of tags from the instance, for the given property
     *
     * @param instance the instance ref
     * @param prop     the tag Property for the instance (e.g.: resources_tag)
     * @param tags     tags to remove
     */
    public void removeTags(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, java.util.Collection tags) {

        if (null == tags) {
            throw new IllegalArgumentException("Tags is empty or missing");
        }
        logger.debug("Adding tags to instance: " + instance + ", prop: " + prop + ", tags: " + tags);
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            Resource r = oMod.getResource(instance.getMaprefUri());
            for (Iterator i = tags.iterator(); i.hasNext();) {
                String tagname = (String) i.next();
                String tag = tagname.trim();
                if (r.hasProperty(prop, tag)) {
                    oMod.remove(ResourceFactory.createStatement(r, prop, ResourceFactory.createPlainLiteral(tag)));
                    getKnowledgeMap().changedObject(r);
                }
            }

            commit = true;
        } finally {

            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * Remove a single new tag to the instance, for the given property
     *
     * @param instance the instance ref
     * @param prop     the tag Property for the instance (e.g.: resources_tag)
     * @param tagname  tag name
     */
    public void removeTag(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, String tagname) {

        if (null == tagname || "".equals(tagname.trim())) {
            throw new IllegalArgumentException("Tag name is empty or missing");
        }
        logger.debug("Removing tag from instance: " + instance + ", prop: " + prop + ", tag: " + tagname );
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            String tag = tagname.trim();
            Resource r = oMod.getResource(instance.getMaprefUri());
            if (r.hasProperty(prop, tag)) {
                oMod.remove(ResourceFactory.createStatement(r, prop, ResourceFactory.createPlainLiteral(tag)));
                getKnowledgeMap().changedObject(r);

            }
            commit = true;
        } finally {

            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * Set the property for the instance to all the given strings.
     * @param instance
     * @param prop
     * @param strings
     */
    public void setStringsProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop, Collection strings){

        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            boolean changed=false;
            Resource r = oMod.getResource(instance.getMaprefUri());
            if(null!=strings){
                Collection old = getStringsProperty(instance, prop);
                if( old.size()!=strings.size()){
                    changed=true;
                }else{
                    for (Iterator i = old.iterator(); i.hasNext();) {
                        String s = (String) i.next();
                        if(!strings.contains(s)){
                            changed=true;
                            break;
                        }
                    }
                }
            }else if(r.hasProperty(prop)){
                changed=true;
            }
            if(changed){
                r.removeAll(prop);
                if(null!=strings){
                    for (Iterator i = strings.iterator(); i.hasNext();) {
                        String s = (String) i.next();
                        r.addProperty(prop, s);
                    }
                }
                getKnowledgeMap().changedObject(r);
            }
            commit=true;


        }finally{
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * Get a collection of strings referenced by a property
     *
     * @param instance the instannce ref
     * @param propUri     the property URI
     *
     * @return a Collection of strings.
     */
    public Collection getStringsProperty(InstanceRef instance, String propUri) {
        return getStringsProperty(instance, ResourceFactory.createProperty(propUri));
    }
    /**
     * Get a collection of strings referenced by a property
     * @param instance the instannce ref
     * @param prop the property
     * @return a Collection of strings.
     */
    public Collection getStringsProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property prop) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource r = oMod.getResource(instance.getMaprefUri());

            ArrayList result = new ArrayList();
            if (r.hasProperty(prop)) {
                NodeIterator ni = oMod.listObjectsOfProperty(r, prop);
                while(ni.hasNext()){
                    RDFNode obj = ni.nextNode();
                    if(obj.canAs(Literal.class)){
                        Literal l = (Literal) obj.as(Literal.class);
                        if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDstring)) {
                            result.add(l.getString());
                        }
                    }
                }
            }
            return result;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }
    public String getStringProperty(InstanceRef instance, String propUri) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource r = oMod.getResource(instance.getMaprefUri());
            com.hp.hpl.jena.rdf.model.Property p = oMod.getProperty(propUri);

            if (r.hasProperty(p)) {
                Statement sm = r.getProperty(p);
                if (sm.getObject().canAs(Literal.class)) {
                    Literal l = (Literal) sm.getObject().as(Literal.class);
                    if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDstring)) {
                        return l.getString();
                    }
                }
            }
            return null;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return a string value and optionally decrypt it.
     * @param instance
     * @param propUri
     * @param decrypt
     * @return
     * @throws DepoException
     */
    public String getStringProperty(InstanceRef instance, String propUri, boolean decrypt) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {

            String value = getStringProperty(instance, propUri);
            if (null != value && decrypt) {
                //decrypt the value
                return CryptoFacility.instance().decryptString(value);
            } else {
                return value;
            }
        }catch(CryptoFacility.CryptoException e) {
            logger.error("Unable to decrypt property value (" + propUri + "): " + e.getMessage(), e);
            throw new DepoException(DepoErrorCodes.CRYPTO_FACILITY_GENERAL_ERROR,
                                    "Unable to decrypt property value (" + propUri + "): " + e.getMessage());
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return the Boolean value of a property, or null.
     * @param instance instance ref
     * @param propUri URI of the property
     * @return Boolean or null if the property does not exist
     */
    public Boolean getBooleanProperty(InstanceRef instance, String propUri) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource r = oMod.getResource(instance.getMaprefUri());
            com.hp.hpl.jena.rdf.model.Property p = oMod.getProperty(propUri);

            if (r.hasProperty(p)) {
                Statement sm = r.getProperty(p);
                if (sm.getObject().canAs(Literal.class)) {
                    Literal l = (Literal) sm.getObject().as(Literal.class);
                    if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDboolean)) {
                        return Boolean.valueOf(l.getBoolean());
                    }
                }
            }
            return null;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return the URIs of resources of the instance for a certain property.
     *
     * @param instance the instance
     * @param propUri  the URI of the property
     *
     * @return the URIs of the object resource for the property
     */
    public Collection getResourcesProperty(InstanceRef instance, String propUri) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource r = oMod.getResource(instance.getMaprefUri());
            com.hp.hpl.jena.rdf.model.Property p = oMod.getProperty(propUri);
            ArrayList list = new ArrayList();
            if (r.hasProperty(p)) {
                NodeIterator ni = oMod.listObjectsOfProperty(r, p);
                while (ni.hasNext()) {
                    RDFNode n = ni.nextNode();
                    if (n.canAs(Resource.class)) {
                        Resource l = (Resource) n.as(Resource.class);
                        list.add(l.getURI());
                    }
                }
            }
            return list;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Returns a list of resource URIs for the input entity.
     * @param instance
     * @return a Collection of URI Strings
     */
    public Collection listResourceUris(InstanceRef instance) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            ArrayList list = new ArrayList();
            Collection result = getResourcesProperty(instance, Types.resources.getURI());
            for (Iterator i = result.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                if(instanceExists(Utility.instanceRef(uri))){
                    list.add(uri);
                }
            }
            return list;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }
    /**
     * find any matching resources that are dependencies of the entity
     *
     * @param entity
     * @param match predicate for evaluating whether a resource matches
     *
     * @return
     */
    public Collection findDependencies(InstanceRef entity, Predicate match) throws DepoException {

        /** Set to avoid loops. */
        HashSet seen = new HashSet();
        HashSet found = new HashSet();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            logger.debug("findDependencies for " + entity.getMaprefUri());
            ArrayList list = new ArrayList();
            list.add(entity.getMaprefUri());
            for (int i = 0; i < list.size(); i++) {
                String uri = (String) list.get(i);
                if (seen.contains(uri)) {
                    continue;
                }
                logger.debug("findDependencies: check: <" + uri + ">");

                if (instanceExists(Utility.instanceRef(uri))) {
                    Resource res = oMod.getResource(uri);
                    StmtIterator iterator = res.listProperties(Types.resources);
                    while (iterator.hasNext()) {
                        Statement o = iterator.nextStatement();
                        if (o.getObject().canAs(Resource.class)) {
                            Resource res2 = (Resource) o.getObject().as(Resource.class);

                            if (!seen.contains(res2.getURI()) && instanceExists(Utility.instanceRef(res2.getURI()))) {
                                if (match.evaluate(res2.getURI())) {
                                    found.add(res2.getURI());
                                    logger.debug("findDependencies: matched: <" + res2.getURI() + ">");
                                }else{
                                    logger.debug("findDependencies: notmatched: <" + res2.getURI() + ">");
                                }
                                list.add(res2.getURI());

                            }else{
                                logger.debug("findDependencies: skip: <" + res2.getURI()+">");
                            }
                        }
                    }
                    iterator.close();
                }else{
                    logger.debug("findDependencies: invalid: <" + uri + ">");
                }
                seen.add(uri);

            }

            return found;
        } finally {
            getKnowledgeMap().unlockObjects();
        }

    }

    /**
     * Returns a list of referrer URIs for the input entity.
     *
     * @param instance
     *
     * @return a Collection of URI Strings
     */
    public Collection listReferrerUris(InstanceRef instance) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            ArrayList list = new ArrayList();
            if(!instanceExists(instance)){
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "Instance does not exist: " + instance.getMaprefUri());
            }
            Resource r = oMod.getResource(instance.getMaprefUri());

            for (ResIterator rei = oMod.listSubjectsWithProperty(Types.resources, r); rei.hasNext();) {
                Resource ref= rei.nextResource();
                if (instanceExists(Utility.instanceRef(ref.getURI()))) {
                    list.add(ref.getURI());
                }
            }
            return list;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return a collection of Iinstances which have a certain property value
     *
     * @param p the property
     * @param r object of the property
     *
     * @return Collection of Instances which match.
     *
     * @throws DepoException
     */
    public Collection instancesWithResourceProperty(com.hp.hpl.jena.rdf.model.Property p, Resource r)
        throws DepoException {
        return instancesWithResourceProperty(p.getURI(), r.getURI());
    }

    /**
     * Return a collection of Iinstances which have a certain property value
     *
     * @param propUri URI of the property
     * @param uri     URI of the object of the property
     *
     * @return Collection of Instances which match.
     *
     * @throws DepoException
     */
    public Collection instancesWithResourceProperty(String propUri, String uri) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            StmtIterator sti = oMod.listStatements(null, oMod.getProperty(propUri), oMod.getResource(uri));
            ArrayList al = new ArrayList();
            while (sti.hasNext()) {
                Statement s = sti.nextStatement();
                Resource obj = s.getSubject();
                if (instanceExists(Utility.instanceRef(obj.getURI()))) {
                    Instance i = getInstance(Utility.instanceRef(obj.getURI()));
                    al.add(i);
                }
            }
            return new InstancesSortFilter(al).getResults();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return true if any Instances exist which have a certain property value
     *
     * @param p the property
     * @param r object of the property
     *
     * @return true if there are instances which match.
     *
     * @throws DepoException
     */
    public boolean instancesExistWithResourceProperty(com.hp.hpl.jena.rdf.model.Property p, Resource r)
        throws DepoException {
        return instancesExistWithResourceProperty(p.getURI(), r.getURI());
    }

    /**
     * Return true if any Instances exist which have a certain property value
     *
     * @param propUri URI of the property
     * @param uri     URI of the object of the property
     *
     * @return true if there are instances which match.
     *
     * @throws DepoException
     */
    public boolean instancesExistWithResourceProperty(String propUri, String uri) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            StmtIterator sti = oMod.listStatements(null, oMod.getProperty(propUri), oMod.getResource(uri));
            ArrayList al = new ArrayList();
            while (sti.hasNext()) {
                Statement s = sti.nextStatement();
                Resource obj = s.getSubject();
                if (instanceExists(Utility.instanceRef(obj.getURI()))) {
                    sti.close();
                    return true;
                }
            }
            return false;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return the URI of a resource of the instance for a certain property.
     *
     * @param instance the instance
     * @param propUri  the URI of the property
     *
     * @return the URI of the object resource for the property
     */
    public String getResourceProperty(InstanceRef instance, String propUri) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource r = oMod.getResource(instance.getMaprefUri());
            com.hp.hpl.jena.rdf.model.Property p = oMod.getProperty(propUri);

            if (r.hasProperty(p)) {
                Statement sm = r.getProperty(p);
                if (sm.getObject().canAs(Resource.class)) {
                    Resource l = (Resource) sm.getObject().as(Resource.class);
                    return l.getURI();
                }
            }
            return null;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public synchronized Collection getProperties(InstanceRef instance) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            EntityPropertiesQuery query = new EntityPropertiesQuery(getKnowledgeMap(), oMod, instance);
            return query.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public synchronized Collection getReferers(InstanceRef instance) {
        return getReferers(instance, (Collection)null);
    }

    /**
     * Return a collection of referrers for the instance, filtered with the given filters
     * @param instance target instance
     * @param filters filters used on referrers of the instance
     * @return Collection of Instance objects 
     */
    public synchronized Collection getReferers(InstanceRef instance, Collection filters) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            AssemblyReferersQuery query = new AssemblyReferersQuery(getKnowledgeMap(), oMod, instance);
            query.addFilters(filters);
            return query.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public synchronized Collection getReferers(InstanceRef instance, PropertyRef property) throws DepoException {
        Collection referers = new ArrayList();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource instResource = oMod.getResource(instance.getMaprefUri());
            com.hp.hpl.jena.rdf.model.Property prop =
                oMod.getProperty(property.getMaprefUri());
            // find all triples where sourceCls is the object
            Selector selector = new SimpleSelector(null, prop, instResource);
            StmtIterator iter = oMod.listStatements(selector);
            while (iter.hasNext()) {
                Statement stmt = (Statement) iter.next();
                Resource subject = stmt.getSubject();
                logger.debug("getReferers() found subject: " + subject.getURI());
                referers.add(getInstance(Utility.instanceRef(subject.getURI())));
            }
            return referers;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public synchronized Collection getResources(InstanceRef instance) {
        return getResources(instance, (Collection) null);
    }

    /**
     * Return a collection of resources for the instance, filtered with the given filters
     * @param instance target instance
     * @param filters filters used on resources of the instance
     * @return Collection of Instance objects
     */
    public synchronized Collection getResources(InstanceRef instance, Collection filters) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            AssemblyResourcesQuery query = new AssemblyResourcesQuery(getKnowledgeMap(), oMod, instance);
            query.addFilters(filters);
            return query.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public Collection getAllowedReferrers(InstanceRef instance) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource res = oMod.getResource(instance.getMaprefUri());
            Resource cres = tMod.getResource(res.getProperty(RDF.type).getResource().getURI());
            Collection allowedCls = getKnowledgeMap().getAllowedClses(Utility.propertyRef(Types.referrers.getURI(),
                                                                                          "referrers"), Utility.clsRef(rdfslabel(cres)));
            ArrayList superUris = new ArrayList();
            Resource typeres = cres;
            while (typeres != null) {
                superUris.add(typeres.getURI());
                if (typeres.hasProperty(RDFS.subClassOf)) {
                    typeres = typeres.getProperty(RDFS.subClassOf).getResource();
                } else {
                    typeres = null;
                }
            }
            ArrayList result = new ArrayList();
            for (Iterator i = allowedCls.iterator(); i.hasNext();) {
                Cls allowed = (Cls) i.next();
                Collection found = getKnowledgeMap().getInstances(allowed);
                for (Iterator j = found.iterator(); j.hasNext();) {
                    Instance inst = (Instance) j.next();
                    Cls instCls = inst.getType();
                    Resource mycres = tMod.getResource(instCls.getMaprefUri());
                    //check allowed resources for the proposed referrer.
                    Collection alwd = getKnowledgeMap().getAllowedClses(Utility.propertyRef(Types.resources.getURI(),
                                                                                            "resources"),
                                                                        Utility.clsRef(rdfslabel(mycres)));
                    String matchType=null;
                    Cls matchCls=null;
                    for (Iterator k = alwd.iterator(); k.hasNext();) {
                        Cls ac = (Cls) k.next();
                        if (superUris.contains(ac.getMaprefUri())) {
                            matchType = ac.getMaprefUri();
                            matchCls=ac;
                            break;
                        }
                    }
                    if(null==matchType){
                        continue;
                    }
                    Resource obres = oMod.getResource(inst.getMaprefUri());
                    //check whether the allowed type is  a singleton, and whether that is filled.
                    if (isSingletonResourceOccupied(inst, matchCls)) {
                        continue;
                    }

                    result.add(inst);
                }

            }
            return result;

        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Get a list of referrer URIs that are suggested referrer matches for the instance
     *
     * @param instance the instance ref
     * @param possibleUris a collection of URIs to match against
     *
     * @return Collection of String
     *
     * @throws DepoException
     */
    public Collection getSuggestedReferrers(InstanceRef instance, Collection possibleUris) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource res = oMod.getResource(instance.getMaprefUri());
            Collection tags = getStringsProperty(instance, KM.referrer_tag);
            ResIterator ni = oMod.listSubjectsWithProperty(Types.resources, res);
            ArrayList referrers = new ArrayList();
            while (ni.hasNext()) {
                Resource r = ni.nextResource();
                referrers.add(r.getURI());
                Collection rtags = getStringsProperty(Utility.instanceRef(r.getURI()), KM.resource_tag);
                for (Iterator i = rtags.iterator(); i.hasNext();) {
                    String tag = (String) i.next();
                    if (tags.contains(tag)) {
                        //this tag is already matched by an existing referrer.
                        tags.remove(tag);
                    }
                }

            }
            ArrayList result = new ArrayList();
            HashMap foundTag = new HashMap();
            HashMap tagcount = new HashMap();
            HashSet foundSet = new HashSet();
            for (Iterator i = possibleUris.iterator(); i.hasNext();) {
                String instUri = (String) i.next();
                if (referrers.contains(instUri)) {
                    //already a resource, skip it
                    continue;
                }
                Resource r = oMod.getResource(instUri);
                Collection rtags = getStringsProperty(Utility.instanceRef(r.getURI()), KM.resource_tag);
                for (Iterator j = rtags.iterator(); j.hasNext();) {
                    String tag = (String) j.next();

                    if (tags.contains(tag)) {
                        foundSet.add(instUri);
                        break;
//                        Integer c = new Integer(1);
//                        if (tagcount.containsKey(tag)) {
//                            c = (Integer) tagcount.get(tag);
//                            c = new Integer(c.intValue() + 1);
//                        }
//                        tagcount.put(tag, c);
//                        foundTag.put(tag, instUri);
                    }
                }

            }
//            for (Iterator i = tagcount.keySet().iterator(); i.hasNext();) {
//                String tag = (String) i.next();
//                Integer count = (Integer) tagcount.get(tag);
//                if (count.intValue() >= 1) {
//                    result.add(foundTag.get(tag));
//                }
//            }
            return foundSet;

        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Get a list of referrer URIs that are suggested referrer matches for the instance
     *
     * @param instance the instance ref
     *
     * @return Collection of String
     *
     * @throws DepoException
     */
    public Collection getSuggestedReferrers(InstanceRef instance) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource res = oMod.getResource(instance.getMaprefUri());
            Collection tags = getStringsProperty(instance, KM.referrer_tag);
            ResIterator ni = oMod.listSubjectsWithProperty(Types.resources, res);
            ArrayList referrers = new ArrayList();
            while (ni.hasNext()) {
                Resource r = ni.nextResource();
                referrers.add(r.getURI());
                Collection rtags = getStringsProperty(Utility.instanceRef(r.getURI()), KM.resource_tag);
                for (Iterator i = rtags.iterator(); i.hasNext();) {
                    String tag = (String) i.next();
                    if (tags.contains(tag)) {
                        //this tag is already matched by an existing referrer.
                        tags.remove(tag);
                    }
                }

            }

            //find allowable referrers, and pick from those the suggestions.
            Collection possible = getAllowedReferrers(instance);
            HashSet foundSet = new HashSet(); //will contain the suggestions
            for (Iterator i = possible.iterator(); i.hasNext();) {

                Instance inst = (Instance) i.next();
                if (referrers.contains(inst.getMaprefUri())) {
                    //already a referrer, skip it
                    continue;
                }
                Resource r = oMod.getResource(inst.getMaprefUri());

                //see if there is a tag match
                Collection rtags = getStringsProperty(Utility.instanceRef(r.getURI()), KM.resource_tag);
                boolean tagmatch=false;
                for (Iterator j = rtags.iterator(); j.hasNext();) {
                    String tag = (String) j.next();

                    if (tags.contains(tag)) {
                        tagmatch=true;
                        break;
                    }
                }
                if(!tagmatch){
                    continue;
                }

                //see if the resource connection would fulfill a singleton constraint. if so, chuck it
                Resource tres = tMod.getResource(r.getRequiredProperty(RDF.type).getResource().getURI());
                Collection singletons= getKnowledgeMap().getSingletonAllowedClses(Utility.propertyRef(Types.resources),
                                                           Utility.clsRef(rdfslabel(tres)));
                final Collection singuris = Mapper.beanMap("maprefUri", singletons);
                if(singuris.size()>0){
                    if(!mapFilterSuperTypes(
                        res, // <- the resource we are suggesting referrers for
                        tMod,
                        new Predicate() {
                        public boolean evaluate(Object o) {
                            //return false if the possible referrer has a singleton constraint one of the supertypes
                            return !singuris.contains(o);
                        }
                    })){

                        //some supertype of the  resource
                        // was found in the singleton contraint types of the possible referrer, meaning
                        //that the  resource would be a singleton
                        //so we don't suggest the match.
                        continue;
                    }
                }

                if(tagmatch){
                    foundSet.add(inst.getMaprefUri());
                }

            }
            return foundSet;

        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Return a descriptive string about an Entity resource.
     * @param maprefUri
     * @return
     */
    private String describeEntity(String maprefUri) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource res = oMod.getResource(maprefUri);
            String label = res.hasProperty(RDFS.label) ? res.getProperty(RDFS.label).getString() : "*UNNAMED*";
            Resource typeres = res.hasProperty(RDF.type) ? res.getProperty(RDF.type).getResource() : null;

            String type = null != typeres ?
                          (typeres.hasProperty(RDFS.label) ? typeres.getProperty(RDFS.label).getString() : typeres.getLocalName())
                          : "*NO TYPE*";

            return label + " (" + type + ") <" + res.getURI() + ">";
        }finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public static class DisallowedResourceException extends Exception{
        private String parentURI;
        private String childURI;
        public DisallowedResourceException(String reason, String parentURI, String childURI) {
            super(reason);
            setParentURI(parentURI);
            setChildURI(childURI);
        }

        public String getParentURI() {
            return parentURI;
        }

        public void setParentURI(String parentURI) {
            this.parentURI = parentURI;
        }

        public String getChildURI() {
            return childURI;
        }

        public void setChildURI(String childURI) {
            this.childURI = childURI;
        }
    }


    /**
     * Evaluates the singletonConstraints for resources for the given source entity.
     * For each of the resources, if it matches a singleton constraint on the parent entity, then an entry will be
     * put into the cache of typeUri=&gt; [HashSet](maprefUri).
     *
     * @param instance the parent entity reference
     * @param resources collection of InstanceRefs
     * @param cache Map cache of results found.
     *
     * @return
     *
     * @throws DepoException
     * @throws DisallowedResourceException if doAssert is true and the resources is not allowed.
     */
    void evalSingletonConstraints(InstanceRef instance, Collection resources, java.util.Map cache)
        throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (!instanceExists(instance)) {
                throw new DepoException("The instance does not exit: " + instance.getMaprefUri());
            }
            Resource res = oMod.getResource(instance.getMaprefUri());
            Resource cres = tMod.getResource(res.getProperty(RDF.type).getResource().getURI());
            String instanceTypeName = cres.getLocalName();
            ClsRef clsref = Utility.clsRef(cres.getLocalName());
            Collection allowedCls = getKnowledgeMap().getAllowedClses(Utility.propertyRef(Types.resources.getURI(),
                                                                                          "resources"),
                                                                      Utility.clsRef(rdfslabel(cres)));
            String resTypeName = null;
            Collection singles
                = getKnowledgeMap().getSingletonAllowedClses(Utility.propertyRef(Types.resources.getURI(),
                                                                                 "resources"), clsref);

            HashSet singletonClses = new HashSet(Mapper.beanMap("maprefUri", singles));
            for (Iterator j = resources.iterator();j.hasNext();) {
                InstanceRef resource = (InstanceRef) j.next();
                if (!instanceExists(resource)) {
                    throw new DepoException("The instance does not exit: " + resource.getMaprefUri());
                }
                HashSet superUris = new HashSet();
                Resource testres = oMod.getResource(resource.getMaprefUri());
                Resource typeres = tMod.getResource(testres.getProperty(RDF.type).getResource().getURI());
                resTypeName = typeres.getLocalName();
                while (typeres != null) {
                    superUris.add(typeres.getURI());
                    if (typeres.hasProperty(RDFS.subClassOf)) {
                        typeres = typeres.getProperty(RDFS.subClassOf).getResource();
                    } else {
                        typeres = null;
                    }
                }
                Collection existingResources = null;
                ArrayList result = new ArrayList();
                for (Iterator i = allowedCls.iterator(); i.hasNext();) {
                    Cls allowed = (Cls) i.next();
                    if (superUris.contains(allowed.getMaprefUri())) {
                        String founduri = allowed.getMaprefUri();
                        //see the cardinality constraint on resources of this type is already filled.
                        if (singletonClses.contains(founduri)) {
                            //see if instance already has a resource of this type
                            HashSet set=null;
                            if(null==cache.get(founduri)){
                                set = new HashSet();
                                cache.put(founduri, set);
                            }else{
                                set = (HashSet) cache.get(founduri);
                            }
                            set.add(resource.getMaprefUri());
                        }
                        //the resource is an instance of an allowed class, which hasn't filled its
                        //cardinality constraint, so return true
                    }


                }
            }
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Returns true if the given resource is allowed to be a resource of the instance.
     * @param instance
     * @param resource
     * @param doAssert if true, throw exception when the resource is not allowed
     * @return
     * @throws DepoException
     * @throws DisallowedResourceException if doAssert is true and the resources is not allowed.
     */
    public boolean isAllowedResource(InstanceRef instance, InstanceRef resource, boolean doAssert) throws DepoException, DisallowedResourceException{
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (!instanceExists(instance)) {
                throw new DepoException("The instance does not exit: " + instance.getMaprefUri());
            }
            if (!instanceExists(resource)) {
                throw new DepoException("The instance does not exit: " + resource.getMaprefUri());
            }
            Resource res = oMod.getResource(instance.getMaprefUri());
            Resource cres = tMod.getResource(res.getProperty(RDF.type).getResource().getURI());
            String instanceTypeName = cres.getLocalName();
            ClsRef clsref = Utility.clsRef(cres.getLocalName());
            Collection allowedCls = getKnowledgeMap().getAllowedClses(Utility.propertyRef(Types.resources.getURI(),
                                                                                          "resources"), Utility.clsRef(rdfslabel(cres)));
            Collection singles
                = getKnowledgeMap().getSingletonAllowedClses(Utility.propertyRef(Types.resources.getURI(),
                "resources"), clsref);
            HashSet singletonClses = new HashSet(Mapper.beanMap("maprefUri", singles));
            HashSet superUris = new HashSet();
            Resource testres = oMod.getResource(resource.getMaprefUri());
            Resource typeres = tMod.getResource(testres.getProperty(RDF.type).getResource().getURI());
            String resTypeName = typeres.getLocalName();
            while (typeres != null) {
                superUris.add(typeres.getURI());
                if (typeres.hasProperty(RDFS.subClassOf)) {
                    typeres = typeres.getProperty(RDFS.subClassOf).getResource();
                } else {
                    typeres = null;
                }
            }
            Collection existingResources=null;
            boolean wasAllowed = false;
            for (Iterator i = allowedCls.iterator(); i.hasNext();) {
                Cls allowed = (Cls) i.next();
                if(superUris.contains(allowed.getMaprefUri())){
                    String founduri = allowed.getMaprefUri();
                    //see the cardinality constraint on resources of this type is already filled.
                    if (singletonClses.contains(founduri)) {
                        //see if instance already has a resource of this type
                        if (null == existingResources) {
                            existingResources = getKnowledgeMap().getResources(instance);
                        }
                        for (Iterator k = existingResources.iterator(); k.hasNext();) {
                            Instance instance1 = (Instance) k.next();
                            if(instance1.getMaprefUri().equals(resource.getMaprefUri())) {
                                //the test resource is already filling the singleton resource slot for the given type
                                //so it is allowed to be idempotently added again.
                                return true;
                            }
                            Cls type = instance1.getType();
                            Collection types = getKnowledgeMap().getSuperclasses(type);
                            types.add(type);
                            Collection typeuris = Mapper.beanMap("maprefUri", types);
                            if (typeuris.contains(founduri)) {
                                //this resource of the parent is an instance of the singleton allowed class
                                if(doAssert) {
                                    throw new DisallowedResourceException(
                                        "The parent already has an instance of the singleton-allowed type "
                                        + allowed.getName() + " : " + describeEntity(instance1.getMaprefUri()),
                                        instance.getMaprefUri(),
                                        resource.getMaprefUri());
                                }
                                
                                return false;
                            }

                        }
                    }
                    //the resource is an instance of an allowed class, which hasn't filled its
                    //cardinality constraint, so possibly allow it.
                    wasAllowed=true;
                }


            }
            //the resource was not found to be an instance of an allowed type, so return false.
            if (doAssert && !wasAllowed) {
                throw new DisallowedResourceException(
                    "The resource type (" + resTypeName + ") is not among the allowed-types of the referrer type ("
                    + instanceTypeName + ").",
                    instance.getMaprefUri(),
                    resource.getMaprefUri());
            }
            return wasAllowed;
        }finally{
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }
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
     * @throws DisallowedResourceException if doAssert is true, and the referrer is not allowed
     */
    public boolean isAllowedReferrer(InstanceRef instance, InstanceRef resource, boolean doAssert) throws DepoException,
                                                                                        DisallowedResourceException {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (!instanceExists(instance)) {
                throw new DepoException("The instance does not exit: " + instance.getMaprefUri());
            }
            if (!instanceExists(resource)) {
                throw new DepoException("The instance does not exit: " + resource.getMaprefUri());
            }
            Resource res = oMod.getResource(resource.getMaprefUri());
            Resource cres = tMod.getResource(res.getProperty(RDF.type).getResource().getURI());
            String instanceTypeName = cres.getLocalName();
            ClsRef clsref = Utility.clsRef(cres.getLocalName());
            Collection allowedRefs = getKnowledgeMap().getAllowedClses(Utility.propertyRef(Types.referrers.getURI(),
                                                                                          "referrers"),
                                                                      Utility.clsRef(rdfslabel(cres)));
            HashSet superUris = new HashSet();
            Resource testres = oMod.getResource(instance.getMaprefUri());
            Resource typeres = tMod.getResource(testres.getProperty(RDF.type).getResource().getURI());
            String resTypeName = typeres.getLocalName();
            while (typeres != null) {
                superUris.add(typeres.getURI());
                if (typeres.hasProperty(RDFS.subClassOf)) {
                    typeres = typeres.getProperty(RDFS.subClassOf).getResource();
                } else {
                    typeres = null;
                }
            }
            ArrayList result = new ArrayList();
            for (Iterator i = allowedRefs.iterator(); i.hasNext();) {
                Cls allowed = (Cls) i.next();
                if (superUris.contains(allowed.getMaprefUri())) {
                    String founduri = allowed.getMaprefUri();
                    //the resource is an instance of an allowed referre class, so return true
                    return true;
                }


            }
            //the resource was not found to be an instance of an allowed referrer, so return false.
            if(doAssert) {
                throw new DisallowedResourceException(
                    "The referrer type (" + resTypeName
                    + ") is not among the allowed-referrer-types of the resource type (" + instanceTypeName + ").",
                    instance.getMaprefUri(),
                    resource.getMaprefUri());

            }
            return false;
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }
    public  Collection getAllowedResources(InstanceRef instance) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource res = oMod.getResource(instance.getMaprefUri());
            Resource cres = tMod.getResource(res.getProperty(RDF.type).getResource().getURI());
            Collection allowedCls = getKnowledgeMap().getAllowedClses(Utility.propertyRef(Types.resources.getURI(),"resources"),Utility.clsRef(rdfslabel(cres)));
            ArrayList superUris = new ArrayList();
            Resource typeres = cres;
            while(typeres!=null){
                superUris.add(typeres.getURI());
                if(typeres.hasProperty(RDFS.subClassOf)){
                    typeres = typeres.getProperty(RDFS.subClassOf).getResource();
                }else{
                    typeres=null;
                }
            }
            ArrayList result = new ArrayList();
            for(Iterator i = allowedCls.iterator();i.hasNext();){
                Cls allowed = (Cls) i.next();
                Collection found = getKnowledgeMap().getInstances(allowed);
                for(Iterator j = found.iterator();j.hasNext();){
                    Instance inst = (Instance)j.next();
                    Cls instCls = inst.getType();
                    Resource mycres = tMod.getResource(instCls.getMaprefUri());
                    //check allowed referrers.
                    Collection alwd = getKnowledgeMap().getAllowedClses(Utility.propertyRef(Types.referrers.getURI(),"referrers"),
                            Utility.clsRef(rdfslabel(mycres)));
                    for(Iterator k = alwd.iterator();k.hasNext();){
                        Cls ac = (Cls)k.next();
                        if(superUris.contains(ac.getMaprefUri())){
                            result.add(inst);
                            break;
                        }
                    }
                }
                
            }
            return result;
            
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Cycle through the type and super types of the given resource, and
     * apply the predicate.  Finishes after all types are evaluated, or
     * the predicate returns false.
     * @param r
     * @param tMod
     * @param pred applies this predicate to the type URI String
     * @return false if some super type caused the predicate to fail, true if all supertypes passed
     */
    private boolean mapFilterSuperTypes(Resource r, Model tMod, Predicate pred){
        //check if this resource matches one of the singleton constraints
        Resource clsRes = tMod.getResource(r.getRequiredProperty(RDF.type).getResource().getURI());
        while (clsRes != null) {

            if (!pred.evaluate(clsRes.getURI()) ){
                return false;
            } else if (clsRes.hasProperty(RDFS.subClassOf)) {
                clsRes = clsRes.getProperty(RDFS.subClassOf).getResource();
                if (Types.Resource.equals(clsRes) || RDFS.Resource.equals(clsRes)) {
                    clsRes = null;
                }
            } else {
                clsRes = null;
            }
        }
        return true;
    }

    /**
     * Get a list of resource URIs that are suggested resource matches for the instance
     * @param instance the instance ref
     * @return Collection of String
     * @throws DepoException
     */
    public  Collection getSuggestedResources(InstanceRef instance) throws DepoException {
        Model tMod = getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource res = oMod.getResource(instance.getMaprefUri());
            Resource typeres = tMod.getResource(res.getRequiredProperty(RDF.type).getResource().getURI());
            Collection tags = getStringsProperty(instance, KM.resource_tag);
            NodeIterator ni = oMod.listObjectsOfProperty(res, Types.resources);
            Collection sngTypes = getKnowledgeMap().getSingletonAllowedClses(Utility.propertyRef(Types.resources),
                                                                              Utility.clsRef(rdfslabel(typeres)));
            final Collection sngUris = Mapper.beanMap("maprefUri", sngTypes);
            final HashMap singles = new HashMap();//contains singletonTypeURI->instanceURI for instances that are singletons

            ArrayList resources = new ArrayList();
            while(ni.hasNext()){
                RDFNode node = ni.nextNode();
                if(node.canAs(Resource.class)){
                    final Resource r = (Resource)node.as(Resource.class);
                    resources.add(r.getURI());
                    Collection rtags = getStringsProperty(Utility.instanceRef(r.getURI()),KM.referrer_tag) ;
                    for(Iterator i = rtags.iterator();i.hasNext();){
                        String tag = (String)i.next();
                        if(tags.contains(tag)){
                            //this tag is already matched by an existing instance.
                            tags.remove(tag);
                        }
                    }
                    //check if this resource matches one of the singleton constraints
                    //applies the predicate to each superclass URI and stops when it returns false
                    mapFilterSuperTypes(r, tMod, new Predicate() {
                        public boolean evaluate(Object o) {
                            String uri = (String) o;
                            if (sngUris.contains(uri)) {
                                singles.put(uri, r.getURI());
                                return false;
                            }else{
                                return true;
                            }
                        }
                    });

                }
            }

            //find allowable resources, and pick from those the suggestions.
            Collection possible = getAllowedResources(instance);
            ArrayList result = new ArrayList();
            HashMap foundTag = new HashMap();
            HashMap tagcount = new HashMap();
            HashSet foundSet = new HashSet();
            final HashMap singleMap = new HashMap();
            for(Iterator i = possible.iterator();i.hasNext();){
                Instance inst = (Instance)i.next();
                if(resources.contains(inst.getMaprefUri())){
                    //already a resource, skip it
                    continue;
                }
                final Resource r = oMod.getResource(inst.getMaprefUri());

                //check whether tags match up.
                Collection rtags = getStringsProperty(Utility.instanceRef(r.getURI()), KM.referrer_tag);
                boolean matchtag = false;
                for (Iterator j = rtags.iterator(); j.hasNext();) {
                    String tag = (String) j.next();
                    if (tags.contains(tag)) {
                        matchtag = true;
                        break;
                    }
                }
                if(!matchtag){
                    continue;
                }
                //check whether resource would be a singleton, and whether that singelton is already taken.
                //check if this resource matches one of the singleton constraints
                //applies the predicate to each superclass URI and stops when it returns false
                if(!mapFilterSuperTypes(r, tMod, new Predicate() {
                    public boolean evaluate(Object o) {
                        String uri = (String) o;
                        if (sngUris.contains(uri)) {
                            //would be singleton
                            if(singles.containsKey(uri)){
                                //singleton already taken. no match.
                            } else{
                                //singleton not taken, add to list of possible matches.
                                ArrayList al = (ArrayList) singleMap.get(uri);
                                if(null==al){
                                    al=new ArrayList();
                                    singleMap.put(uri, al);
                                }
                                al.add(r.getURI());
                            }
                            return false;
                        } else {
                            return true;
                        }
                    }
                })){
                    //resource would be singleton, handle after loop.
                    continue;
                }



                if(matchtag){
                    foundSet.add(inst.getMaprefUri());
                }

            }
            for (Iterator i = singleMap.keySet().iterator(); i.hasNext();) {
                String turi = (String) i.next();
                ArrayList matches = (ArrayList) singleMap.get(turi);
                if(matches.size()==1){
                    foundSet.add(matches.get(0));
                }else if(matches.size() > 1){
                    //TODO: heuristic for deciding which of multiple possible singleton matches to pick.
                }
            }
            return foundSet;

        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }


    public synchronized Cls getType(InstanceRef instance) throws DepoException {
        Cls cls = null;
        String maprefUri = instance.getMaprefUri();
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource instResource = oMod.getResource(maprefUri);
            Statement stmt = instResource.getProperty(RDF.type);
            if (null != stmt && null != stmt.getResource()) {
                Resource typeMaprefUri = stmt.getResource();
                return getKnowledgeMap().getCls(typeMaprefUri.getURI());
                //cls = new EntityCls(getKnowledgeMap(), typeMaprefUri.toString(), typeMaprefUri.toString());
            } else {
                logger.error("getType() failed. maprefUri: '" + maprefUri);
            }
            //logger.debug("found type: " + typeMaprefUri.toString() );
        
            return cls;
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized boolean hasType(ClsRef type) {
        //UNIMPLEMENTED: ObjMapStrategy.hasType(Cls)
        throw new UnsupportedOperationException();
    }

    public boolean instanceExists(InstanceRef mapref) throws DepoException {
        boolean exists = false;
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource instResource = ResourceFactory.createResource(mapref.getMaprefUri());
            return getKnowledgeMap().entityExists(oMod, instResource);
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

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
    public Instance getInstance(final String name, final ClsRef type) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            final ResourceNameResourceTypeQuery query =
                new ResourceNameResourceTypeQuery(getKnowledgeMap(), oMod, clsMapRef(type), name);
            final Collection found = query.exec();
            if (found.size() == 1) {
                final Iterator iter = found.iterator();
                // found our match
                return (Instance) iter.next();

            } else if (found.size() > 1) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_QUERY_ERROR, 0, "Multiple matches found.");
            } else {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_QUERY_ERROR, 0, "No match.");
            }
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    String rdfslabel(String uri) {
        return rdfslabel(getKnowledgeMap().getObjectsModel().getResource(uri));
    }

    String rdfslabel(Resource r) {
        String nm = r.getURI();
        Statement sm = r.getProperty(RDFS.label);
        if (sm != null) {
            nm = sm.getString();
        }
        return nm;
    }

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
    public boolean performChanges(Collection changes,
                                  boolean failFast,
                                  boolean abortOnFail,
                                  ProgressListener listener) throws DepoException {

        Model mMod = getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        boolean commit = false;
        boolean succeed = true;
        try {
            for (Iterator i = changes.iterator(); i.hasNext();) {
                ModelChange change = (ModelChange) i.next();
                logger.debug("performing model change:" + change);
                boolean changed = performChange(change, listener);
                logger.debug("model changed: " + changed);
                if (!changed) {
                    succeed = false;
                }
                if (failFast && !changed) {
                    break;
                }
            }
            commit = !(abortOnFail && !succeed);
        } finally {
            getKnowledgeMap().commitObjects(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return succeed;
    }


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
    public boolean performChange(ModelChange change, ProgressListener listener) throws DepoException {

        Model mMod = getKnowledgeMap().writelockMap(); //need to write to the Map if we write anything else.
        Model oMod = getKnowledgeMap().writelockObjects(); //write to objects
        boolean commit = false;
        boolean changed = false;
        try {
            Resource sub = oMod.getResource(change.getStatementSubjectURI());
            Property p = oMod.getProperty(change.getStatementPredicateURI());
            RDFNode obj = null;
            if (null != change.getStatementObjectURI()) {
                obj = oMod.getResource(change.getStatementObjectURI());
            } else if (null != change.getStatementObject()) {
                obj = oMod.createLiteral(change.getStatementObject());
            } else {
                if (null != listener) {
                    listener.reportProgress(
                        new ModelChangeProgressMessage(change,
                                                       false,
                                                       ModelChangeProgressMessage.ChangeWasInvalid,
                                                       "No <,,Object> was specified in the ModelChange"));
                }
                throw new IllegalArgumentException("No object specified in model change parameter");
            }
            if (ModelChange.MODEL_CHANGE_OPERATION_ADD.equals(change.getOperation())) {

                if (instanceExists(Utility.instanceRef(sub.getURI()))) {
                    getKnowledgeMap().assertHistoryUnlocked(oMod, sub);
                    oMod.add(sub, p, obj);
                    logger.debug("added statement for object: " + sub.getURI());
                    if (null != listener) {
                        listener.reportProgress(new ModelChangeProgressMessage(change, true));
                    }
                    getKnowledgeMap().changedObject(sub);

                    changed = true;
                } else {
                    logger.debug("!instanceExists(" + sub.getURI() + ")");
                    if (null != listener) {
                        listener.reportProgress(
                            new ModelChangeProgressMessage(change,
                                                           false,
                                                           ModelChangeProgressMessage.ChangeTargetInstanceDoesNotExist));
                    }
                    throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                            "Instance does not exist:" + sub.getURI());

                }
            } else if (ModelChange.MODEL_CHANGE_OPERATION_REMOVE.equals(change.getOperation())) {
                if (sub.hasProperty(p, obj)) {
                    if (instanceExists(Utility.instanceRef(sub.getURI()))) {
                        getKnowledgeMap().assertHistoryUnlocked(oMod, sub);
                        oMod.remove(oMod.createStatement(sub, p, obj));
                        logger.debug("removed statement for object: " + sub.getURI());

                        if (null != listener) {
                            listener.reportProgress(new ModelChangeProgressMessage(change, true));
                        }
                        getKnowledgeMap().changedObject(sub);

                        changed = true;
                    } else {
                        logger.debug("!instanceExists(" + sub.getURI() + ")");
                        if (null != listener) {
                            listener.reportProgress(
                                new ModelChangeProgressMessage(change,
                                                               false,
                                                               ModelChangeProgressMessage.ChangeTargetInstanceDoesNotExist));
                        }
                        throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                                "Instance does not exist:" + sub.getURI());
                    }
                } else {
                    if (null != listener) {
                        listener.reportProgress(
                            new ModelChangeProgressMessage(change,
                                                           false,
                                                           ModelChangeProgressMessage.ExpectedStatementNotPresent));
                    }
                    logger.warn("Model change not completed: " + change + ": no such statement");
                }

            } else if (ModelChange.MODEL_CHANGE_OPERATION_ALTER.equals(change.getOperation())) {
                RDFNode aobj = null;
                if (null != change.getAlterObjectURI()) {
                    aobj = oMod.getResource(change.getAlterObjectURI());
                } else if (null != change.getAlterObject()) {
                    aobj = oMod.createLiteral(change.getAlterObject());
                } else {
                    if (null != listener) {
                        listener.reportProgress(
                            new ModelChangeProgressMessage(change,
                                                           false,
                                                           ModelChangeProgressMessage.ChangeWasInvalid,
                                                           "No <,,>=<,,Object> was specified in the ModelChange"));
                    }
                    throw new IllegalArgumentException(
                        "No alteration object specified in model change alter operation");
                }
                if (sub.hasProperty(p, obj)) {

                    if (instanceExists(Utility.instanceRef(sub.getURI()))) {
                        getKnowledgeMap().assertHistoryUnlocked(oMod, sub);
                        oMod.remove(oMod.createStatement(sub, p, obj));
                        oMod.add(sub, p, aobj);
                        if (null != listener) {
                            listener.reportProgress(new ModelChangeProgressMessage(change,
                                                                                   true));
                        }

                        logger.debug("altered statement for object: " + sub.getURI());
                        getKnowledgeMap().changedObject(sub);
                        changed = true;
                    } else {
                        logger.debug("!instanceExists(" + sub.getURI() + ")");
                        if (null != listener) {
                            listener.reportProgress(
                                new ModelChangeProgressMessage(change,
                                                               false,
                                                               ModelChangeProgressMessage.ChangeTargetInstanceDoesNotExist));
                        }

                        throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                                "Instance does not exist:" + sub.getURI());
                    }

                } else {
                    if (null != listener) {
                        listener.reportProgress(
                            new ModelChangeProgressMessage(change,
                                                           false,
                                                           ModelChangeProgressMessage.ExpectedStatementNotPresent));
                    }
                    logger.warn("Model change not completed: " + change + ": no such statement");
                }
            }
            commit = true;
        } finally {
            getKnowledgeMap().commitObjects(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return changed;
    }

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
    public Collection searchForReplacementResources(String typeName,
                                                    int proximity,
                                                    String targetUri) throws DepoException {
        ExtMap map = getKnowledgeMap();
        String typeUri = null;
        if (null != typeName) {
            typeUri = map.getTypeURI(typeName);
            if (!map.clsExists(typeUri)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_QUERY_ERROR, "Type does not exist: " + typeName);
            }
        }
        HashMap entCache = new HashMap();
        QueryBuilder qb = Queries.instancesAndResourcesOfSameType(typeUri, proximity, targetUri);
        Collection finds = map.queryObjects(qb);
        ArrayList beans = new ArrayList();
        for (Iterator i = finds.iterator(); i.hasNext();) {
            String[] resarr = (String[]) i.next();
            if (resarr == null || resarr.length < 4) {
                logger.debug("Skipping lame result: " + resarr);
                continue;
            }
            final String atargetUri = resarr[0];
            final String resUri = resarr[1];
            final String repUri = resarr[2];
            final String resTypeUri = resarr[3];
            final String intermedf = null;
            if (null == entCache.get(repUri)) {
                Instance in = map.getInstance(Utility.instanceRef(repUri));
                entCache.put(repUri, in);
            }
            final Instance ent = (Instance) entCache.get(repUri);
            beans.add(new TargetMatchResult() {
                public String getReplacedResourceTypeURI() {
                    return resTypeUri;
                }

                public String getReplacedResourceURI() {
                    return resUri;
                }

                public String getIntermedURI() {
                    return intermedf;
                }

                public String getTargetURI() {
                    return atargetUri;
                }

                public Instance getReplacementEntity() {
                    return ent;
                }
            });

        }
        return beans;
    }

    /**
     * Find objects which match the constraints.
     *
     * @param typeName                 name of type
     * @param replacementResourceNames names of replacement resources
     * @param proximity                proximity of replacement resources
     *
     * @return a Collection of {@link TargetMatchResult} objects.
     *
     * @throws DepoException
     */
    public Collection searchResourcesToBeReplaced(String typeName, Collection replacementResourceNames, int proximity)
        throws DepoException {
        return searchResourcesToBeReplaced(typeName, replacementResourceNames, proximity, null);
    }

    public Collection searchResourcesToBeReplaced(String typeName,
                                                  Collection replacementResourceNames,
                                                  int proximity,
                                                  String targetUri) throws DepoException {
        ExtMap map = getKnowledgeMap();
        String typeUri = null;
        if (null != typeName) {
            typeUri = map.getTypeURI(typeName);
            if (!map.clsExists(typeUri)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_QUERY_ERROR, "Type does not exist: " + typeName);
            }
        }
        Collection reps = map.instancesForQuery(Queries.instancesByNameQuery(replacementResourceNames), "uri");
        if (null == reps || reps.size() == 0) {
            return new ArrayList();
        }
        ArrayList repTypeUris = new ArrayList();
        HashMap repTypes = new HashMap();
        for (Iterator i = reps.iterator(); i.hasNext();) {
            Instance inst = (Instance) i.next();
            String tname = inst.getResourceType();
            repTypeUris.add(map.getTypeURI(tname));
            repTypes.put(map.getTypeURI(tname), inst);
        }
        QueryBuilder qb = Queries.instancesByTypesAndResources(typeUri, repTypeUris, proximity, targetUri);
        Collection finds = map.queryObjects(qb);
        ArrayList beans = new ArrayList();
        for (Iterator i = finds.iterator(); i.hasNext();) {
            String[] resarr = (String[]) i.next();
            if (resarr == null || resarr.length < 2) {
                logger.debug("Skipping lame result: " + resarr);
                continue;
            }
            final String atargetUri = resarr[0];
            final String resUri = resarr[resarr.length - 2];
            final String resTypeUri = resarr[resarr.length - 1];
            String intermed = null;
            if (proximity == 2 && resarr.length == 4) {
                intermed = resarr[1];
            }
            final String intermedf = intermed;
            final Instance ent = (Instance) repTypes.get(resTypeUri);
            beans.add(new TargetMatchResult() {
                public String getReplacedResourceTypeURI() {
                    return resTypeUri;
                }

                public String getReplacedResourceURI() {
                    return resUri;
                }

                public String getIntermedURI() {
                    return intermedf;
                }

                public String getTargetURI() {
                    return atargetUri;
                }

                public Instance getReplacementEntity() {
                    return ent;
                }
            });

        }
        return beans;
    }

    /**
     * Find instances which match a RDQL query.  The QueryBuilder object should set the key variable name, otherwise it
     * will default to "uri".  This variable should be used to catch the instances being queried for.
     *
     * @param query RDQL query object
     *
     * @return
     *
     * @throws DepoException
     */
    public Collection instancesForQuery(QueryBuilder query, String key) throws DepoException {
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (null == key) {
                key = "uri";
            }
            query.setInterpreter(new EntityResultInterpreter(this, key));
            java.util.Collection result = queryObjects(query);
            return new InstancesSortFilter(result).getResults();
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }

    }

    /**
     * Find instances which match a RDQL query.  The QueryBuilder object should set a ResultInterpreter object to
     * interpret the results.
     *
     * @param query RDQL query object
     *
     * @return
     *
     * @throws DepoException
     */
    public Collection queryObjects(QueryBuilder query) throws DepoException {
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (null == query.getInterpreter()) {
                throw new NullPointerException("not interpreter set for the query");
            }
            GenericQuery q = new GenericQuery(getKnowledgeMap(), oMod, query);
            return q.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }

    }

    public Collection instancesForAuthor(String regex) {
        Model oMod = getKnowledgeMap().readlockObjects();

        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            EntityAuthorRegexQuery query = new EntityAuthorRegexQuery(getKnowledgeMap(), histMod, regex);
            java.util.Collection result = query.exec();
            ArrayList ret = new ArrayList();
            for (Iterator i = result.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                Resource instres = oMod.getResource(uri);
                String label = instres.getRequiredProperty(RDFS.label).getString();
                ret.add(new EntityInstance(getKnowledgeMap(), uri, label));
            }
            return new InstancesSortFilter(ret).getResults();
        } finally {

            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return all Instances that match given type name for the regular expression.
     */
    public Collection instancesForType(String regex) {
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Collection matches = getKnowledgeMap().clsesForName(regex);
            return getDirectInstances(matches);
        } finally {
            getKnowledgeMap()
                .unlockObjects()
                .unlockTypes();
        }
    }

    public Collection propertyValueRegexQuery(String regex) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            RegexPropertyValueQuery query = new RegexPropertyValueQuery(getKnowledgeMap(), oMod, regex);
            return query.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public synchronized Collection propertyValueRegexQuery(PropertyRef property, String regex) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            RegexPropertyValueQuery query = new RegexPropertyValueQuery(getKnowledgeMap(), oMod, property, regex);
            return query.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Query for objects matching the given RDF Property with the given regular expression.
     * @param property RDF property to query for
     * @param regex regular expression to match
     * @return a Collection of Instance objects.
     */
    public synchronized Collection propertyValueRegexQuery(Property property, String regex) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            RegexPropertyValueQuery query = new RegexPropertyValueQuery(getKnowledgeMap(), oMod, property, regex);
            return query.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Query for objects matching the given RDF property with the given Regex, and being instances of one of the set of
     * types listed
     *
     * @param clses      a collection of {@link org.opendepo.depo.map.ClsMapRef} objects
     * @param property   RDF property
     * @param regex      regex to match
     * @param ignorecase if true, ignore case on regex match
     *
     * @return Collection of {@link org.opendepo.depo.map.Instance} objects
     *
     * @throws DepoException if an error occurs
     */
    public synchronized Collection propertyValueRegexQuery(final Collection clses,
                                                           final Property property,
                                                           final String regex,
                                                           final boolean ignorecase) throws DepoException {
        return propertyValueQuery(clses, property, regex, true, ignorecase);
    }


    /**
     * Query for objects matching the given RDF property with the given value, and being instances of one of the set of
     * types listed
     *
     * @param clses      a collection of {@link org.opendepo.depo.map.ClsMapRef} objects
     * @param property   RDF property
     * @param value      exact value to match if isRegex is false, otherwise a regular expression to match
     * @param isRegex    if true, use parameter value as a regular expression
     * @param ignorecase if true, ignore case when regular expression match
     *
     * @return Collection of {@link org.opendepo.depo.map.Instance} objects
     *
     * @throws DepoException if an error occurs
     */
    public synchronized Collection propertyValueQuery(final Collection clses,
                                                      final Property property,
                                                      final String value,
                                                      final boolean isRegex,
                                                      final boolean ignorecase) throws DepoException {
        final Model oMod = getKnowledgeMap().readlockObjects();
        try {
            final ClassPropertyValueQuery query;
            if (isRegex) {
                query = new RegexClassPropertyValueQuery(getKnowledgeMap(),
                                                         oMod,
                                                         clses,
                                                         property,
                                                         value, ignorecase);
            } else {
                query = new ClassPropertyValueQuery(getKnowledgeMap(),
                                                    oMod,
                                                    clses,
                                                    property,
                                                    value);

            }
            return existingInstances(query.exec());
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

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
    public synchronized Collection propertyValueRegexQuery(final ClsRef cls,
                                                           final PropertyRef property,
                                                           final String regex) throws DepoException {
        return propertyValueQuery(cls, property, regex, true, true);
    }

    /**
     * Query for objects matching the given RDF property with the given value, and being instances of the type listed
     *
     * @param cls the cls ref
     * @param property the property
     * @param value the value of the property
     * @param isRegex if true, treat value as a regex
     * @param ignorecase if true, treat a regex as case-insensitive
     * @return Collection of {@link org.opendepo.depo.map.Instance}s
     * @throws DepoException if an error occurs
     */
    public synchronized Collection propertyValueQuery(final ClsRef cls,
                                                      final PropertyRef property,
                                                      final String value,
                                                      final boolean isRegex,
                                                      final boolean ignorecase) throws DepoException {
        final Model oMod = getKnowledgeMap().readlockObjects();
        try {
            final ClassPropertyValueQuery query;
            if (isRegex) {
                query = new RegexClassPropertyValueQuery(getKnowledgeMap(),
                                                         oMod,
                                                         clsMapRef(cls),
                                                         property,
                                                         value, ignorecase);
            } else {
                query = new ClassPropertyValueQuery(getKnowledgeMap(),
                                                    oMod,
                                                    clsMapRef(cls),
                                                    property,
                                                    value);

            }
            return existingInstances(query.exec());
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Query for objects of a certain Type matching the RDF Property with a regular expression.
     *
     * @param cls        cls
     * @param property   RDF property to query for
     * @param regex      regular expression to match
     * @param ignorecase if true, ignore the type case when matching
     *
     * @return a Collection of Instance objects.
     * @throws DepoException if an error occurs
     */
    public synchronized Collection propertyValueRegexQuery(final ClsRef cls,
                                                           final Property property,
                                                           final String regex,
                                                           final boolean ignorecase) throws DepoException {
        return propertyValueQuery(cls, property, regex, true, ignorecase);
    }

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
    public synchronized Collection propertyValueQuery(final ClsRef cls,
                                                      final Property property,
                                                      final String value,
                                                      final boolean isRegex,
                                                      final boolean ignorecase) throws DepoException {
        final Model oMod = getKnowledgeMap().readlockObjects();
        try {
            final ClassPropertyValueQuery query;
            if (isRegex) {
                query = new RegexClassPropertyValueQuery(getKnowledgeMap(),
                                                         oMod,
                                                         clsMapRef(cls),
                                                         property,
                                                         value,
                                                         ignorecase);
            } else {
                query = new ClassPropertyValueQuery(getKnowledgeMap(), oMod, clsMapRef(cls), property, value);

            }
            return existingInstances(query.exec());
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * @impl Write Map, Write Objects
     */
    public synchronized void setName(InstanceRef instance, String name) throws DepoException {

        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            Resource instResource = oMod.getResource(instance.getMaprefUri());
            getKnowledgeMap().assertHistoryUnlocked(oMod, instResource);
            if (oMod.contains(instResource, RDFS.label)) {
                Statement stmt = instResource.getRequiredProperty(RDFS.label);
                stmt.changeObject(name);
            } else {
                oMod.add(instResource, RDFS.label, name);
            }
            getKnowledgeMap().changedObject(instResource);
            commit = true;
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }

    }

    /**
     * @impl Write Map, Write Objects
     */
    public synchronized void setProperty(final InstanceRef instance,
                                         final PropertyRef propertyRef,
                                         final String literal)
            throws DepoException {
        final Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        final com.hp.hpl.jena.rdf.model.Property prop = tMod.getProperty(propertyRef.getMaprefUri());
        try {
            setProperty(instance, prop, literal);
        } finally {
            getKnowledgeMap()
                    .unlockTypes();
        }
    }

    public synchronized void setProperty(final InstanceRef instance,
                                         final com.hp.hpl.jena.rdf.model.Property property,
                                         final String literal)
        throws DepoException {
        getKnowledgeMap().writelockMap();
        getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            Resource instResource = oMod.getResource(instance.getMaprefUri());
            getKnowledgeMap().assertHistoryUnlocked(oMod, instResource);
            // Check to see if we are adding or updating this property
            if (instResource.hasProperty(property)) {
                // we're updating an existin instance
                if(!instResource.hasProperty(property,literal)){
                    Statement stmt = instResource.getRequiredProperty(property);

                    stmt.changeObject(literal);
                    getKnowledgeMap().changedObject(instResource);
                }
            } else {
                // we're adding it - probably for a new instance
                instResource.addProperty(property, literal);
                getKnowledgeMap().changedObject(instResource);
            }

            commit = true;
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * @impl Write Map, Write Objects
     */
    public synchronized void setProperty(InstanceRef instance, PropertyRef propertyRef, MapRef resource)
            throws DepoException {
        final Model tMod = getKnowledgeMap().readlockTypes();
        final com.hp.hpl.jena.rdf.model.Property prop = tMod.getProperty(propertyRef.getMaprefUri());
        try {
            setProperty(instance, prop, resource);
        } finally {
            getKnowledgeMap().unlockTypes();
        }
    }

    public synchronized void setProperty(final InstanceRef instance,
                                         final com.hp.hpl.jena.rdf.model.Property property,
                                         final MapRef resource)
    throws DepoException {
        getKnowledgeMap().writelockMap();
        getKnowledgeMap().readlockTypes(); //read from types
        final Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            final Resource instResource = oMod.getResource(instance.getMaprefUri());
            getKnowledgeMap().assertHistoryUnlocked(oMod, instResource);
            if (resource.getMaprefUri() != null && !"".equals(resource.getMaprefUri().trim())) {
                final Resource resResource = oMod.getResource(resource.getMaprefUri());
                if (instResource.hasProperty(property)) {
                    final Statement stmt = instResource.getRequiredProperty(property);
                    stmt.changeObject(resResource);
                } else {
                    instResource.addProperty(property, resResource);
                }
            } else {
                if (instResource.hasProperty(property)) {
                    oMod.remove(instResource.getRequiredProperty(property));
                }
            }

            getKnowledgeMap().changedObject(instResource);
            commit = true;
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }

    }

    /**
     * @impl Write Map, Write Objects
     */
    public synchronized void setResources(InstanceRef instance, PropertyRef property, Collection resources)
        throws DepoException {

        Resource instResource = null;
        com.hp.hpl.jena.rdf.model.Property prop = null;
        //logger.debug("Property namespace: " + property.getNamespace() + " name: " + property.getName() );
        
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            // Clean out the old ones
            try {
                instResource = oMod.getResource(instance.getMaprefUri());
                getKnowledgeMap().assertHistoryUnlocked(oMod, instResource);
                prop = oMod.getProperty(property.getMaprefUri());
                StmtIterator iter = instResource.listProperties(prop);
                while (iter.hasNext()) {
                    Statement stmt = iter.nextStatement();
                    iter.remove();
                }
            } catch (RDFException e) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_DELETE_ERROR, 0, e.toString());
            }
            // Add in the new ones
            for (Iterator iter = resources.iterator(); iter.hasNext();) {
                InstanceRef ri = (InstanceRef) iter.next();
                if (null == ri.getMaprefUri() || "".equals(ri.getMaprefUri().trim())) {
                    continue;
                }
                if (!isAllowedResource(instance, ri, true)) {

                    throw new DepoException(DepoErrorCodes.RESOURCE_CONSTRAINT_ERROR,
                                            "addResources failed: object <" + ri.getMaprefUri()
                                            + "> is not allowed as a resource of object <" + instance.getMaprefUri()
                                                                                           + ">: Type ");
                }
                if (!isAllowedReferrer(instance, ri, true)) {
                    throw new DepoException(DepoErrorCodes.RESOURCE_CONSTRAINT_ERROR,
                                            "addResources failed: parent type is disallowed as referrer");
                }
                try {
                    Resource resResource = oMod.getResource(ri.getMaprefUri());
                    instResource.addProperty(prop, resResource);
                    //logger.debug("Set property value for instance: " + resResource.getURI());
                } catch (RDFException e) {
                    logger.error("failure setting property value: " + e.getMessage());
                    throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, e.toString());
                }
            }
            getKnowledgeMap().changedObject(instResource);
            commit = true;
        } catch (DisallowedResourceException e) {
            throw new DepoException(DepoErrorCodes.RESOURCE_CONSTRAINT_ERROR,
                                    describeEntity(e.getParentURI()) + " cannot add resource "
                                    + describeEntity(e.getChildURI()) + " because: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }


    public synchronized void addResources(InstanceRef instance, Collection resources, boolean merge)
        throws DepoException {
        addResources(instance, resources, merge, false);

    }

    /**
     * Add the specified resources to the instance
     * @param instance    the assembly object to which the child resources should be added
     * @param resources  a collection of InstanceRefs pointing to the child resources
     * @param merge    true means to merge resources with existing
     * @param replaceSingletons if merge is true and replaceSingletons is true, evaluate the singleton constraints filled by
     * existing resources, and replace the resources in those slots with any from the input resources that also fill those constraints. 
     * @throws DepoException
     */
    public synchronized void addResources(InstanceRef instance, Collection resources, boolean merge, boolean replaceSingletons)
        throws DepoException {
        logger.debug("addResources() merge flag set: " + merge + ", replaceSingletons: " + replaceSingletons);

        final ArrayList mergedResources = new ArrayList();
        if (merge) {
            // process existing resources and add them to the merged set
            Collection resources1 = getResources(instance);
            for (Iterator iter = resources1.iterator(); iter.hasNext();) {
                final InstanceRef ir = (InstanceRef) iter.next();
                mergedResources.add(ir.getMaprefUri());
            }
            if (replaceSingletons) {
                HashMap cache = new HashMap();
                evalSingletonConstraints(instance, resources1, cache);
                HashMap cache2 = new HashMap();
                evalSingletonConstraints(instance, resources, cache2);
                for (Iterator i = cache.keySet().iterator(); i.hasNext();) {
                    String typeUri = (String) i.next();
                    HashSet set = (HashSet) cache.get(typeUri);
                    if (cache2.containsKey(typeUri)) {
                        mergedResources.removeAll(set);
                    }

                }
            }
        }
        // iterate over resources list passed in and add them to merged list if needed
        for (Iterator iter = resources.iterator(); iter.hasNext();) {
            final InstanceRef ir = (InstanceRef) iter.next();
            if (!mergedResources.contains(ir.getMaprefUri())) {
                logger.debug("adding InstanceRef: " + ir.getMaprefUri());
                if (!instanceExists(ir)) {
                    throw new DepoException("Cannot add resource: The instance does not exit: " + ir.getMaprefUri());
                }

                mergedResources.add(ir.getMaprefUri());
            }
        }
        setResources(instance,
                     Utility.propertyRef(Types.resources.getURI(), Types.resources.getLocalName()),
                     Utility.instanceRefMapper.apply(mergedResources));

    }

   /**
     * Remove the specified child resources from the instance
     * @param instance the assembly object from which the child resources should be removed
     * @param resources  a collection of InstanceRefs pointing to the child resources
     * @throws DepoException
     */
    public void removeResources(final InstanceRef instance, final Collection resources) throws DepoException {
       getKnowledgeMap().writelockMap();
       getKnowledgeMap().readlockTypes(); //read from types
       final Model oMod = getKnowledgeMap().writelockObjects();
       boolean commit = false;
       try {
           final Resource instResource = oMod.getResource(instance.getMaprefUri());
           ArrayList toRemove = new ArrayList();
           for (Iterator iter = resources.iterator(); iter.hasNext();) {
               final InstanceRef ir = (InstanceRef) iter.next();
               final Resource childResource = oMod.getResource(ir.getMaprefUri());
               if (oMod.contains(instResource, Types.resources, childResource)) {
                   oMod.removeAll(instResource, Types.resources, childResource);
               }
           }
           getKnowledgeMap().changedObject(instResource);
           commit = true;
       } finally {
           getKnowledgeMap()
                   .commitObjects(commit)
                   .unlockTypes()
                   .commitMap(commit);
       }
   }
    /**
     * Updates an existing Reference to Instance
     *
     * @param reference
     */
    public void updateReference(final Reference reference) throws DepoException {
        getKnowledgeMap().writelockMap();
        getKnowledgeMap().readlockTypes(); //read from types
        final Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {

            final Resource instResource = oMod.getResource(reference.getReferenceMaprefUri());
            ResIterator ri = oMod.listSubjectsWithProperty(Types.references, instResource);
            Resource entRes;
            if (ri.hasNext()) {
                entRes = ri.nextResource();
            } else {
                throw new DepoException(DepoErrorCodes.MAP_CONFIG_STATE_ERROR, "The Reference has no owner");
            }
            getKnowledgeMap().assertHistoryUnlocked(oMod, entRes);
            if (oMod.contains(instResource, RDFS.label)) {
                final Statement stmt = instResource.getRequiredProperty(RDFS.label);
                stmt.changeObject(reference.getName());
            } else {
                oMod.add(instResource, RDFS.label, reference.getName());
            }
            if (oMod.contains(instResource, RDFS.comment)) {
                final Statement stmt = instResource.getRequiredProperty(RDFS.comment);
                stmt.changeObject(reference.getDescription());
            } else {
                oMod.add(instResource, RDFS.comment, reference.getDescription());
            }
            if (oMod.contains(instResource, Types.resource_project)) {
                final Statement stmt = instResource.getRequiredProperty(Types.resource_project);
                stmt.changeObject(reference.getResourceProject());
            } else {
                oMod.add(instResource, Types.resource_project, reference.getResourceProject());
            }
            if (oMod.contains(instResource, Types.resource_classname)) {
                final Statement stmt = instResource.getRequiredProperty(Types.resource_classname);
                stmt.changeObject(reference.getResourceType());
            } else {
                oMod.add(instResource, Types.resource_classname, reference.getResourceType());
            }
            if (oMod.contains(instResource, Types.resource_name)) {
                final Statement stmt = instResource.getRequiredProperty(Types.resource_name);
                stmt.changeObject(reference.getResourceName());
            } else {
                oMod.add(instResource, Types.resource_name, reference.getResourceName());
            }
            if (oMod.contains(instResource, Types.resource_exists)) {
                final Statement stmt = instResource.getRequiredProperty(Types.resource_exists);
                stmt.changeObject(reference.getResourceExists());
            } else {
                oMod.add(instResource, Types.resource_exists, reference.getResourceExists());
            }
            getKnowledgeMap().changedObject(entRes);
            commit = true;
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * @impl Write: Map, Objects
     */
    public synchronized void setType(InstanceRef instance, ClsRef type) throws DepoException {
        String maprefuri = clsMaprefUri(type);
        Model mMod = getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        boolean commit = false;
        try {
            try {
                Resource instResource = oMod.getResource(instance.getMaprefUri());
                getKnowledgeMap().assertHistoryUnlocked(oMod, instResource);
                Resource clsResource = oMod.getResource(maprefuri);
                if (oMod.contains(instResource, RDF.type)) {
                    Statement stmt = instResource.getRequiredProperty(RDF.type);
                    stmt.changeObject(clsResource);
                    logger.debug("Instance type now set to " + clsResource + " in existing statement");
                } else {
                    oMod.add(instResource, RDF.type, clsResource);
                    logger.debug("Instance initial type now set to " + clsResource + " in new statement");
                }
                logger.info("Set instance '" + instance.getMaprefUri() + "' to type: " + maprefuri);
                getKnowledgeMap().changedObject(instResource);
                commit = true;
            } catch (RDFException e) {
                logger.error("Failed setting type: " + e.toString());
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR, 0, "failed updating type");
            }
        } finally {
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }

    }

    /**
     * Escapes characters that would be interpreted by a regex processor. Strings should be escaped using this method if
     * they are to be interpreted <i>literally</i> by a regex processor, and not interpreted as regular expressions.
     */
    public static String escapeRegexCharacters(String input) {
        final String bs = "\\\\"; // java \\\\ becomes string \\,  regex will interpret string \\ as \
        //note that the characters we are targetting for replacement have to
        //be backslash-quoted as well, since they are interpreted specially since we use regexes
        //to do the replacement. sheesh...
        input = input.replaceAll(bs, bs + bs);
        input = input.replaceAll("\\^", bs + "\\^");
        input = input.replaceAll("\\$", bs + "\\$");
        input = input.replaceAll("\\[", bs + "\\[");
        input = input.replaceAll("\\]", bs + "\\]");
        input = input.replaceAll("\\.", bs + "\\.");
        input = input.replaceAll("\\?", bs + "\\?");
        input = input.replaceAll("\\*", bs + "\\*");
        input = input.replaceAll("\\+", bs + "\\+");
        input = input.replaceAll("\\{", bs + "\\{");
        input = input.replaceAll("\\}", bs + "\\}");
        input = input.replaceAll("\\(", bs + "\\(");
        input = input.replaceAll("\\)", bs + "\\)");
        return input;
    }

    public boolean isInstanceNameUsed(String name, ClsRef cls) throws DepoException {
        boolean isUsed = false;
        String regex = "^" + escapeRegexCharacters(name) + "$";
        Model objMap = getKnowledgeMap().readlockObjects();
        try {
            Collection instances = propertyValueRegexQuery(cls, RDFS.label, regex, false);
            if (instances.size() > 0) {
                isUsed = true;
            }
            logger.debug("is instance name " + name + " used for class " + cls.getName() + "? isUsed:" + isUsed);
            return isUsed;
        } finally {
            getKnowledgeMap().
                unlockObjects();
        }
    }


    /**
     * @impl Read Objects
     */
    public int getDirectInstanceCount(ClsRef cls) {
        Collection instances = null;
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            DirectInstancesQuery query = new DirectInstancesQuery(getKnowledgeMap(), oMod, clsMapRef(cls));
            instances = query.exec();
            return instances.size();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }
    /**
     * filters the input collection of EntityInstances to only include objects that
     * represent entities that actually exist in the map.
     * @param input
     * @return
     * @throws DepoException
     */
    private Collection existingInstances(Collection input) throws DepoException {
        ArrayList l = new ArrayList();
        for (Iterator i = input.iterator(); i.hasNext();) {
            EntityInstance instance = (EntityInstance) i.next();
            if(instanceExists(instance)){
                l.add(instance);
            }
        }
        return l;
    }

    /**
     * @impl Read Objects
     */
    public Collection getDirectInstances(ClsRef cls) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            DirectInstancesQuery query = new DirectInstancesQuery(getKnowledgeMap(), oMod, clsMapRef(cls));

            return existingInstances(query.exec());
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public int getInstanceCount(ClsRef cls) throws DepoException {
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Collection instances = null;
            InstancesQuery query = new InstancesQuery(getKnowledgeMap(), oMod, clsMapRef(cls));
            instances = query.exec();
            return instances.size();
        } finally {
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }

    public Collection getInstances(ClsRef cls) throws DepoException {
        //This method is implemented in ExtKnowledgeMap, and so this implementation never gets called !!!
        throw new RuntimeException("No implementation");
//        getKnowledgeMap().readlockTypes();
//        Model oMod = getKnowledgeMap().readlockObjects();
//        try {
//            InstancesQuery query = new InstancesQuery(getKnowledgeMap(), oMod, clsMapRef(cls));
//            return query.exec();
//        } finally {
//            getKnowledgeMap().unlockObjects();
//            getKnowledgeMap().unlockTypes();
//        }
    }

    /**
     * Return a collection of Instances for all instances of the Types represented by ClsRefs stored in the clses
     * collection.
     */
    public Collection getDirectInstances(Collection clses) {
        return getDirectInstances(clses, null);
    }

    /**
     * Return a collection of Instances for all instances of the Types represented by ClsRefs stored in the clses
     * collection.
     * @param clses the classes
     * @param filters a collection of additional QueryFilter instances to apply
     */
    public Collection getDirectInstances(Collection clses, Collection filters) {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            if (clses.size() == 0) {
                return new ArrayList();
            }
            logger.debug("get direct instances of " + clses.size() + " classes");
            DirectInstancesListQuery query = new DirectInstancesListQuery(getKnowledgeMap(), oMod, clses);
            query.addFilters(filters);
            return query.exec();
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }

    public Collection getInstances(ClsRef cls, Collection filters) throws DepoException {
        throw new RuntimeException("No implementation");
    }

    /**
     * Get a model containing the statements for the given resource
     * @param instance the instance
     * @param input the model to add statements to
     * @return the model
     * @throws DepoException
     */
    public Model getInstanceModel(InstanceRef instance, Model input) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource res = oMod.getResource(instance.getMaprefUri());
            input.add(
                new ArrayList(
                    Workbench.getRevisionModelStrategy().getObjectRevisionItemStrategy().getStatements(res, null)));
            java.util.Map tags = null;
            HashSet addedTags=new HashSet();
            for(StmtIterator stm = res.listProperties(KM.resource_tag);stm.hasNext();){
                Statement s = stm.nextStatement();
                String tag = s.getString();
                if(null==tags){
                    tags = listTags();
                }
                if (!addedTags.contains(tag) && null != tags.get(tag)) {
                    createTag(tag, (String) tags.get(tag), input, null);
                    addedTags.add(tag);
                }

            }
            for (StmtIterator stm = res.listProperties(KM.referrer_tag); stm.hasNext();) {
                Statement s = stm.nextStatement();
                String tag = s.getString();
                if (null == tags) {
                    tags = listTags();
                }
                if (!addedTags.contains(tag) && null != tags.get(tag)) {
                    createTag(tag, (String) tags.get(tag), input, null);
                    addedTags.add(tag);
                }
            }
            return input;
        } finally {
            getKnowledgeMap()
                .unlockObjects();
        }
    }

    /**
     * Get a model containing the statements for all instances listed
     * @param uris URIs of instances
     * @param input the model to add statements to
     * @return the input model
     * @throws DepoException
     */
    public Model getInstanceModel(Collection uris, Model input) throws DepoException {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                getInstanceModel(Utility.instanceRef(uri), input);
            }
            return input;
        } finally {
            getKnowledgeMap().unlockObjects();
        }

    }

    /**
     * Get a list of all current tags.
     *
     * @return a Map from tagname to description
     */
    public java.util.Map listTags() {
        Model oMod = getKnowledgeMap().readlockObjects();
        try {

            return listTags(oMod);
        } finally {
            getKnowledgeMap()
                .unlockObjects();
        }
    }
    /**
     * Get a list of all current tags.
     * @return a Map from tagname to description
     */
    public java.util.Map listTags(Model oMod){
        HashMap tags = new HashMap();
        for(ResIterator i = oMod.listSubjectsWithProperty(RDF.type,KM.Tag);i.hasNext();){
            Resource tg = i.nextResource();
            if(tg.hasProperty(RDFS.label)){
                tags.put(rdfslabel(tg), tg.hasProperty(RDFS.comment)
                                        ? tg.getProperty(RDFS.comment).getString() : "");
            }
        }
        for (NodeIterator i = oMod.listObjectsOfProperty(KM.resource_tag); i.hasNext();) {
            RDFNode tg = i.nextNode();
            if (tg.canAs(Literal.class)) {
                Literal tgl = (Literal) tg.as(Literal.class);
                String tgs = tgl.getString();

                if (!tags.containsKey(tgs)) {
                    tags.put(tgs, "");
                }
            }
        }
        for (NodeIterator i = oMod.listObjectsOfProperty(KM.referrer_tag); i.hasNext();) {
            RDFNode tg = i.nextNode();
            if (tg.canAs(Literal.class)) {
                Literal tgl = (Literal) tg.as(Literal.class);
                String tgs = tgl.getString();

                if (!tags.containsKey(tgs)) {
                    tags.put(tgs, "");
                }
            }
        }
        return tags;
    }

    public void setVersionHistoryLocked(InstanceRef instance, boolean locked) throws DepoException {
        getKnowledgeMap().writelockMap();
        Model tMod = getKnowledgeMap().readlockTypes(); //read from types
        Model oMod = getKnowledgeMap().writelockObjects();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        boolean commit = false;
        try {
            Resource res = oMod.getResource(instance.getMaprefUri());
            getKnowledgeMap().assertHistoryLock(histMod, res, locked);
            getKnowledgeMap().lockedObject(res, locked);
            commit = true;
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap()
                .commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    public boolean isVersionHistoryLocked(InstanceRef instance) throws DepoException {
        Revis head = VersionFacility.instance().getObjectRevision(getKnowledgeMap().getProject().getName(),
                                                                  instance.getMaprefUri());
        return null != head && head.getType().isLock();
    }

    public InstanceRevision getRevisionInstance(final Revis revis) throws DepoException {

        if (revis == null) {
            logger.error("Revis object was null");
            //throw new DepoException(DepoErrorCodes.INVALID_VERSION_ID, 0, "Revis object was null");
            return null;
        }

        Model oMod = getKnowledgeMap().readlockObjects();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            Model tMod = ModelFactory.createDefaultModel();
            tMod.setNsPrefixes(histMod.getNsPrefixMap());
            Resource origin = histMod.getResource(revis.getMaprefUri());
            Resource revisRes = histMod.getResource(revis.getURI());
            final Model newMod = Workbench.getRevisionModelStrategy().loadResourceFromRevision(origin,
                                                                                               revisRes,
                                                                                               histMod,
                                                                                               tMod);
            Resource oldVers = newMod.getResource(revis.getMaprefUri());
            Resource oldCls = null;
            if(oldVers.hasProperty( RDF.type)){
                oldCls= newMod.getProperty(oldVers, RDF.type).getResource();
            }
            String rname="";

            if (oldVers.hasProperty(RDFS.label)) {
                rname = newMod.getProperty(oldVers, RDFS.label).getString();
            }
            final String name = rname;
            String comment = "";
            if (oldVers.hasProperty(RDFS.comment)) {
                comment = oldVers.getProperty(RDFS.comment).getString();
            }
            final String clsName = oldCls == null ? "" : oldCls.getLocalName();
            final String mapref = revis.getMaprefUri();
            final String doc = comment;

            return new InstanceRevision() {
                public String getResourceName() {
                    return name;
                }

                public String getResourceType() {
                    return clsName;
                }

                public String getDocumentation() {
                    return doc;
                }

                public Revis getRevision() {
                    return revis;
                }

                public String getMaprefUri() {
                    return revis.getMaprefUri();
                }

                public Model getRevisionModel() {
                    return newMod;
                }
            };
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Return true if a pattern with the given name is installed.
     * @param patternName
     * @return
     */
    public boolean isPatternInstalled(String patternName){
    
        Model obj = getKnowledgeMap().readlockObjects();
        try{
            for(ResIterator rei = obj.listSubjectsWithProperty(RDF.type, KM.Pattern);rei.hasNext();){
                Resource res = rei.nextResource();
                if(res.hasProperty(RDFS.label,patternName)){
                    return true;
                }
            }
            return false;
        }finally{
            getKnowledgeMap().unlockObjects();
        }
    }

    /**
     * Remove a Pattern.
     * @param patternName name of the pattern that is installed.
     * @throws DepoException
     * @throws WorkbenchPluginException
     * @throws MbuilderException
     */
    public void removePattern(String patternName) throws DepoException, WorkbenchPluginException, MbuilderException {
        getKnowledgeMap().writelockMap();
        Model type = getKnowledgeMap().writelockTypes();
        Model obj = getKnowledgeMap().writelockObjects();
        Model xfm = getKnowledgeMap().writelockXforms();
        boolean commit=false;
        try {
            Resource patRes=null;

            ArrayList otherPats = new ArrayList();
            for (ResIterator rei = obj.listSubjectsWithProperty(RDF.type, KM.Pattern); rei.hasNext();) {
                Resource res = rei.nextResource();
                final String name = rdfslabel(res);
                if(patternName.equals(name)){
                    patRes=res;
                }else{
                    otherPats.add(res);
                }
            }
            if(null==patRes){
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,"No such pattern is installed: "+patternName);
            }

            for(NodeIterator nei = obj.listObjectsOfProperty(patRes, KM.pattern_xforms);nei.hasNext();){
                RDFNode nd = nei.nextNode();
                if(nd.canAs(Resource.class)){
                    Resource xres = (Resource)nd.as(Resource.class);
                    boolean used = false;
                    for (Iterator i = otherPats.iterator(); i.hasNext();) {
                        Resource pat = (Resource) i.next();
                        if (pat.hasProperty(KM.pattern_xforms, xres) ) {
                            used = true;
                            break;
                        }
                    }
                    if (!used) {
                        getKnowledgeMap().deleteXform(xres.getURI());
                    }
                }
            }
            for(NodeIterator nei = obj.listObjectsOfProperty(patRes, KM.pattern_resources);nei.hasNext();){
                RDFNode nd = nei.nextNode();
                if(nd.canAs(Resource.class)){
                    Resource res = (Resource)nd.as(Resource.class);
                    boolean used=false;
                    for (Iterator i = otherPats.iterator(); i.hasNext();) {
                        Resource pat = (Resource) i.next();
                        if(pat.hasProperty(KM.pattern_resources, res) || pat.hasProperty(KM.pattern_target,res)){
                            used=true;
                            break;
                        }
                    }
                    if(!used){
                        deleteInstance(Utility.instanceRef(res.getURI()));
                    }
                }
            }
            ArrayList typeUris = new ArrayList();
            for(NodeIterator nei = obj.listObjectsOfProperty(patRes, KM.pattern_types);nei.hasNext();){
                RDFNode nd = nei.nextNode();
                if(nd.canAs(Resource.class)){
                    Resource res = (Resource)nd.as(Resource.class);
                    typeUris.add(res.getURI());
                }
            }
            HashSet checked = new HashSet();
            for(Iterator i = typeUris.iterator();i.hasNext();){
                String turi = (String)i.next();
                if(checked.contains(turi)){
                    continue;
                }
                if(Workbench.isBuiltinType(turi)){
                    checked.add(turi);
                    continue;
                }
                Resource tres = type.getResource(turi);
                ClsRef tref = Utility.clsRef(rdfslabel(tres));

                Collection subclses = getKnowledgeMap().getSubClsList(tref);
                boolean seenother=false;
                boolean childchecked=false;
                for (Iterator i2 = subclses.iterator(); i2.hasNext();) {
                    ClsMapRef sub = (ClsMapRef) i2.next();

                    if(!typeUris.contains(sub.getMaprefUri())){
                        seenother=true;
                        break;
                    }
                    if(checked.contains(sub.getMaprefUri())){
                        childchecked=true;
                        break;
                    }
                }
                if(seenother){
                    logger.warn("(removePattern) not removing type " + turi + ", has user-added subclasses");
                    checked.add(turi);
                    continue;
                }
                if(childchecked){
                    continue;
                }
                //check for instances

                boolean seeninst = false;
                StmtIterator sti = obj.listStatements(null, RDF.type, obj.getResource(turi));
                 if (sti.hasNext()) {
                     logger.warn("(removePattern) not removing type " + turi + ", has instances");
                     checked.add(turi);
                     continue;

                 }

                for (Iterator i2 = subclses.iterator(); i2.hasNext();) {
                    ClsMapRef sub = (ClsMapRef) i2.next();
                     sti = obj.listStatements(null, RDF.type, obj.getResource(sub.getMaprefUri()));
                    if(sti.hasNext()){
                        seeninst=true;
                        checked.add(sub.getMaprefUri());
                        break;
                    }
                }
                if (seeninst) {
                    logger.warn("(removePattern) not removing type " + turi + ", some subtype has instances");
                    checked.add(turi);
                    continue;

                }
                //now remove the type.
                getKnowledgeMap().deleteCls(tref);


            }
            if(Workbench.getPlugin("Modules")!=null){
                MbuilderPlugin plugin = MbuilderPlugin.get();
                if(null!=plugin){
                    ModuleMapStrategy mods = MbuilderFacility.instance(getKnowledgeMap());
                    ArrayList modUris = new ArrayList();
                    for (NodeIterator nei = obj.listObjectsOfProperty(patRes, KM.pattern_modules); nei.hasNext();) {
                        RDFNode nd = nei.nextNode();
                        if (nd.canAs(Resource.class)) {
                            Resource res = (Resource) nd.as(Resource.class);
                            modUris.add(res.getURI());
                        }
                    }
                    HashSet checkedMods = new HashSet();
                    HashSet toremove=new HashSet();
                    for(Iterator i = modUris.iterator();i.hasNext();){
                        String modUri = (String)i.next();
                        if(checkedMods.contains(modUri)){
                            continue;
                        }
                        if(!mods.moduleExists(modUri)){
                            checkedMods.add(modUri);
                            continue;
                        }
                        ModuleRef mref = org.opendepo.services.mbuilder.utils.Utility.moduleRef(modUri);

                        java.util.Map subs = mods.listAllSubModuleDescs(mref);
                        boolean notpat=false;
                        boolean ischecked=false;
                        for(Iterator ki = subs.keySet().iterator();ki.hasNext();){
                            String muri = (String)ki.next();
                            if(modUri.equals(muri)){
                                continue;
                            }
                            if(!modUris.contains(muri)){
                                notpat=true;
                                break;
                            }
                            if(checkedMods.contains(muri)){
                                ischecked=true;
                                break;
                            }
                        }
                        if(notpat){
                            logger.warn("(removePattern) not removing module " + modUri + ", has user-added submodules");
                            checkedMods.add(modUri);
                            continue;
                        }
                        if(ischecked){ //already found a submodule to be unremovable.
                            checkedMods.add(modUri);
                            continue;
                        }
                        //now we know that any submodules are also part of the Pattern

                        //check for instances using these modules.
                        boolean moduseinst=false;
                        for(Iterator ki = subs.keySet().iterator();ki.hasNext();){
                            String muri = (String)ki.next();
                            if(instancesExistWithResourceProperty(Types.controller_module, obj.getResource(muri))){
                                moduseinst=true;
                                checkedMods.add(muri);
                                break;
                            }
                        }
                        if(moduseinst){
                            logger.warn("(removePattern) not removing module " + modUri + ", it or a submodule was in use by a Deployment");
                            checkedMods.add(modUri);
                            continue;
                        }


                        //remove the module.
                        toremove.add(modUri);
                    }

                    //NB: we need to remove the modules in the right order: submodules before their supermodules.
                    TreeSet ts = new TreeSet(new Comparator(){
                        public int compare(Object o1, Object o2){
                            //sort by the inheritance.  If o1 is a submodule of o2, then o1 < o2.
                            //if they are not directly related, then compare the string URI for distinction
                            Module m1 = (Module)o1;
                            Module m2 = (Module)o2;
                            if(m1.getSuperModules().contains(m2.getMaprefUri())){
                                return -1;
                            }else if(m2.getSuperModules().contains(m1.getMaprefUri())){
                                return 1;
                            }else{
                                return m1.getMaprefUri().compareTo(m2.getMaprefUri());
                            }
                        }
                    });
                    for(Iterator mi = toremove.iterator();mi.hasNext();){
                        String modUri = (String)mi.next();
                        if (!mods.moduleExists(modUri)) {
                            continue;
                        }
                        Module m = mods.getModule(modUri);
                        ts.add(m);
                    }
                    for(Iterator mi = ts.iterator();mi.hasNext();){
                        Module mod= (Module)mi.next();
                        mods.removeModule(mod);
                    }
                }
            }
            patRes.removeProperties();

            commit=true;
            ReportAgent.logPatternInfo(
                                 getKnowledgeMap().getProject().getName(),
                                 getKnowledgeMap().getDeltaContext().getAuthor(),
                                 patternName,
                                 "Delete Pattern",
                                 Constants.ActionType.DELETE,
                                 getKnowledgeMap().getDeltaContext().getComment());
        } finally {
            getKnowledgeMap().commitXforms(commit);
            getKnowledgeMap().commitObjects(commit);
            getKnowledgeMap().commitTypes(commit);
            getKnowledgeMap().commitMap(commit);
        }

    }
    /**
     * List the installed Patterns.
     * @return Collection of {@link Pattern} instances.
     */
    public Collection listInstalledPatterns(){
        return listInstalledPatterns(null);
    }

    /**
     * List the installed Patterns.
     *
     * @return Collection of {@link Pattern} instances.
     */
    public Pattern getInstalledPattern(final String patternName) {
        Collection c= listInstalledPatterns(new Predicate(){
            public boolean evaluate(Object o) {
                return patternName.equals(o);
            }
        });
        if(c.size()==1){
            return (Pattern) c.iterator().next();
        }else{
            return null;
        }
    }
    /**
     * List the installed Patterns.
     *
     * @return Collection of {@link Pattern} instances.
     */
    public Collection listInstalledPatterns(Predicate nameTest) {

        Model obj = getKnowledgeMap().readlockObjects();
        try {
            ArrayList result = new ArrayList();
            for (ResIterator rei = obj.listSubjectsWithProperty(RDF.type, KM.Pattern); rei.hasNext();) {
                Resource res = rei.nextResource();
                final String name = rdfslabel(res);
                if(null!=nameTest && !nameTest.evaluate(name)){
                    continue;
                }
                final String desc = res.hasProperty(RDFS.comment) ? res.getProperty(RDFS.comment).getString() : null;
                final ArrayList ins = new ArrayList();
                for(StmtIterator sti = res.listProperties(KM.pattern_resources);sti.hasNext();){
                    Statement stm = sti.nextStatement();
                    if(stm.getObject().canAs(Resource.class)){

                        ins.add(stm.getResource().getURI());
                    }
                }
                final ArrayList pub = new ArrayList();
                for (StmtIterator sti = res.listProperties(KM.pattern_resources_public); sti.hasNext();) {
                    Statement stm = sti.nextStatement();
                    if (stm.getObject().canAs(Resource.class)) {

                        pub.add(stm.getResource().getURI());
                    }
                }
                final ArrayList types = new ArrayList();
                for (StmtIterator sti = res.listProperties(KM.pattern_types); sti.hasNext();) {
                    Statement stm = sti.nextStatement();
                    if (stm.getObject().canAs(Resource.class)) {
                        types.add(stm.getResource().getURI());
                    }
                }
                final ArrayList xfms = new ArrayList();
                for (StmtIterator sti = res.listProperties(KM.pattern_xforms); sti.hasNext();) {
                    Statement stm = sti.nextStatement();
                    if (stm.getObject().canAs(Resource.class)) {
                        xfms.add(stm.getResource().getURI());
                    }
                }
                final ArrayList mods = new ArrayList();
                for (StmtIterator sti = res.listProperties(KM.pattern_modules); sti.hasNext();) {
                    Statement stm = sti.nextStatement();
                    if (stm.getObject().canAs(Resource.class)) {
                        mods.add(stm.getResource().getURI());
                    }
                }
                final int prox = res.getProperty(KM.pattern_proximity).getInt();
                final String dir = res.getProperty(KM.pattern_direction).getString();
                final String target = res.getProperty(KM.pattern_target).getResource().getURI();
                final String bizgrp = res.hasProperty(KM.pattern_business_group) ?
                                      res.getProperty(KM.pattern_business_group).getString() : null;
                final String techgrp = res.hasProperty(KM.pattern_technical_group) ?
                                      res.getProperty(KM.pattern_technical_group).getString() : null;
                final String maintainer = res.hasProperty(KM.pattern_maintainer_name) ?
                                      res.getProperty(KM.pattern_maintainer_name).getString() : null;
                final String maintaineraddr = res.hasProperty(KM.pattern_maintainer_address) ?
                                      res.getProperty(KM.pattern_maintainer_address).getString() : null;

                result.add(new Pattern(){
                    /**
                     * pattern business group
                     */
                    public String getBusinessGroup() {
                        return bizgrp;
                    }

                    /**
                     * pattern technical group
                     */
                    public String getTechnicalGroup() {
                        return techgrp;
                    }

                    /**
                     * pattern maintainer name
                     */
                    public String getMaintainer() {
                        return maintainer;
                    }

                    /**
                     * pattern maintainer address
                     */
                    public String getMaintainerAddress() {
                        return maintaineraddr;
                    }

                    /**
                     * direction constraint
                     */
                    public String getDirection() {
                        return dir;
                    }

                    /**
                     * proximity value
                     */
                    public int getProximity() {
                        return prox;
                    }

                    /**
                     * collection of included module uris
                     */
                    public Collection getModules() {
                        return mods;
                    }

                    /**
                     * collection of included xform uris
                     */
                    public Collection getXforms() {
                        return xfms;
                    }

                    /**
                     * collection of include type uris
                     */
                    public Collection getTypes() {
                        return types;
                    }

                    /**
                     * collection of included instances uris
                     */
                    public Collection getObjects() {
                        return ins;
                    }

                    /**
                     * collection of public object uris
                     */
                    public Collection getPublicObjects() {
                        return pub;
                    }

                    /**
                     * pattern target instance
                     */
                    public String getTargetUri() {
                        return target;
                    }

                    /**
                     * pattern description
                     */
                    public String getDescription() {
                        return desc;
                    }

                    /**
                     * pattern name
                     */
                    public String getName() {
                        return name;
                    }
                });

            }
            return result;
        } finally {
            getKnowledgeMap().unlockObjects();
        }
    }
    /**
     * Install a pattern defined in a model.
     * @param patt
     * @throws DepoException
     */
    public void installPattern(Model patt) throws DepoException{
        getKnowledgeMap().writelockMap();
        getKnowledgeMap().readlockTypes();
        Model obj = getKnowledgeMap().writelockObjects();
        getKnowledgeMap().readlockXforms();
        boolean commit=false;
        try{
           ResIterator rei = patt.listSubjectsWithProperty(RDF.type, KM.Pattern); 
            if(!rei.hasNext()){
                throw new DepoException(DepoErrorCodes.MAP_RDF_LOAD_ERROR,"Appropriate Pattern resource was not found during import");
            }
            Resource patres = rei.nextResource();
            String patname = patres.getProperty(RDFS.label).getString();

            //check that no other pattern with the same name exists.
//            if(isPatternInstalled(patres.getProperty(RDFS.label).getString())){
//                throw new DepoException(DepoErrorCodes.MAP_RDF_LOAD_ERROR,
//                                        "Pattern with name \"" + patres.getProperty(RDFS.label).getString()
//                                        + "\" is already installed.");
//            }
            Resource oldpat=null;
            ResIterator rei2 = obj.listSubjectsWithProperty(RDF.type,KM.Pattern);
            while(rei2.hasNext()){
                Resource test = rei2.nextResource();
                if (test.hasProperty(RDFS.label,patname)){
                    oldpat=test;
                    break;
                }
            }
            if(!patres.hasProperty(KM.pattern_target)){
                throw new DepoException(DepoErrorCodes.MAP_RDF_LOAD_ERROR,
                                        "Pattern has no target resource");
            }
            if (!instanceExists(Utility.instanceRef(patres.getProperty(KM.pattern_target).getResource().getURI()))) {

                throw new DepoException(DepoErrorCodes.MAP_RDF_LOAD_ERROR,
                                        "Instance does not exist: " + patres.getProperty(KM.pattern_target)
                                                                      .getResource()
                                                                      .getURI());
            }

            for(NodeIterator ni = patt.listObjectsOfProperty(patres,KM.pattern_resources);ni.hasNext();){
                RDFNode node = ni.nextNode();
                if(node.canAs(Resource.class)){
                    Resource nres = (Resource)node.as(Resource.class);
                    logger.debug("Checking pattern resource: " + nres);
                    if(!instanceExists(Utility.instanceRef(nres.getURI()))){
                        throw new DepoException(DepoErrorCodes.MAP_RDF_LOAD_ERROR,
                                                "Instance does not exist: " + nres.getURI());
                    }
                }
            }
            for(NodeIterator ni = patt.listObjectsOfProperty(patres,KM.pattern_types);ni.hasNext();){
                RDFNode node = ni.nextNode();
                if(node.canAs(Resource.class)){
                    Resource nres = (Resource)node.as(Resource.class);
                    logger.debug("Checking pattern type: " + nres);
                    if(!getKnowledgeMap().clsExists(nres.getURI())){
                        throw new DepoException(DepoErrorCodes.MAP_RDF_LOAD_ERROR,
                                                "Type does not exist: " + nres.getURI());
                    }
                }
            }
            for(NodeIterator ni = patt.listObjectsOfProperty(patres,KM.pattern_xforms);ni.hasNext();){
                RDFNode node = ni.nextNode();
                if(node.canAs(Resource.class)){
                    Resource nres = (Resource)node.as(Resource.class);
                    logger.debug("Checking pattern xform: " + nres);
                    if(!getKnowledgeMap().xformExists(nres.getURI())){
                        throw new DepoException(DepoErrorCodes.MAP_RDF_LOAD_ERROR,
                                                "Transform does not exist: " + nres.getURI());
                    }
                }
            }
            logger.debug("Installing pattern: " + rdfslabel(patres));
            if(oldpat!=null){
                oldpat.removeAll(KM.pattern_target);
                oldpat.removeAll(KM.pattern_direction);
                oldpat.removeAll(KM.pattern_proximity);
                oldpat.removeAll(RDFS.comment);
                StmtIterator sti = patres.listProperties();
                while (sti.hasNext()) {
                    Statement stm = sti.nextStatement();
                    obj.add(oldpat, stm.getPredicate(), stm.getObject());
                }
            }else{
                obj.add(patres.listProperties());
            }
            commit=true;
            ReportAgent.logPatternInfo(getKnowledgeMap().getProject().getName(),
                                        getKnowledgeMap().getDeltaContext().getAuthor(),
                                        patname,
                                        "Install Pattern",
                                        Constants.ActionType.CREATE,
                                        getKnowledgeMap().getDeltaContext().getComment());
        }finally{
            getKnowledgeMap().unlockXforms();
            getKnowledgeMap().commitObjects(commit);
            getKnowledgeMap().unlockTypes();
            getKnowledgeMap().commitMap(commit);
        }
    }
    /**
     * Import the objects found in the model to the project
     *
     * @param in      the Model containing the input
     * @param replace if true, replace the entire object map with the input data
     */
    public void importObjects(Model in, boolean replace) {
        importObjects(in, replace, null);
    }

    /**
     * Import the objects found in the model to the project
     *
     * @param in       the Model containing the input
     * @param replace  if true, replace the entire object map with the input data
     * @param listener a listener for imported entities
     */
    public void importObjects(Model in, boolean replace, ImportEntityListener listener) {
        /**
         * Implementation:
         * Find resources that have an rdf:type statement that is not
         * rdfs:Class, rdf:Property, or Protege:OverridingProperty. these are instances
         * of some sort.
         * If they exist in the object map, then tell the knowledge map that they 
         * are being modified. Otherwise tell the knowledge map that they are
         * newly created objects.
         * Add all statements about these resources to the object map.
         */
        getKnowledgeMap().writelockMap();
        getKnowledgeMap().readlockTypes();
        Model objs = getKnowledgeMap().writelockObjects();
        Model histModel = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : objs;
        Workbench.readlock(histModel);
        boolean commit = false;
        try {
            if (replace) {
                Workbench.initializeObjectModel(objs);
            }
            HashMap typeMap = new HashMap();
            HashSet renew = new HashSet();
            HashSet refresh = new HashSet();
            java.util.Map alltags = listTags();
            java.util.Map intags = listTags(in);
            for (StmtIterator stmts = in.listStatements(Workbench.safeSelector(null, RDF.type, (RDFNode) null));
                 stmts.hasNext();) {
                Statement stm = stmts.nextStatement();
                Resource res = stm.getSubject();
                if(res.isAnon()){
                    continue;
                }
                Resource tar = stm.getResource();
                logger.debug("check statement: " + stm);
                //we don't want Classes, Properties or OverridingProperties, or References
                if (!tar.equals(RDFS.Class)
                    && !tar.equals(RDF.Property)
                    && !tar.equals(Protege.OverridingProperty)
                    && !tar.equals(Types.Reference)
                    && !tar.equals(KM.Tag)
                    && !tar.equals(KM.Pattern)) {
                    String typeName = tar.getLocalName();
                    String typeUri = getKnowledgeMap().getTypeURI(typeName);
                    if (!typeUri.equals(tar.getURI())) {
                        typeMap.put(tar, objs.getResource(typeUri));
                    }
                    if (!replace && histModel.contains(res, KM.version_history)) {
                        logger.debug("Importing object statements that already exist: " + res.getURI() +
                                     ", replacing? " +
                                     replace);
                        refresh.add(res);
                    } else {
                        logger.debug("Importing new object: " + res.getURI());
                        renew.add(res);
                    }
                }
            }
            //add all statements about these instances to the objects model
                ArrayList reportMessages = new ArrayList();
            for (Iterator i = renew.iterator(); i.hasNext();) {
                Resource subj = (Resource) i.next();
                Resource res = objs.getResource(subj.getURI());
                getKnowledgeMap().createdObject(res);
                StmtIterator stmts = in.listStatements(Workbench.safeSelector(subj, null, (RDFNode) null));
                ArrayList refs = new ArrayList();
                while (stmts.hasNext()) {
                    Statement n = stmts.nextStatement();
                    if (n.getPredicate().equals(RDF.type)
                        && typeMap.containsKey(n.getResource())) {
                        objs.add(res, RDF.type, (Resource) typeMap.get(n.getResource()));
                    }else if(n.getPredicate().equals(Types.references)){
                        refs.add(n.getObject());
                    } else {
                        objs.add(n);
                    }
                    if(n.getPredicate().equals(KM.referrer_tag) || n.getPredicate().equals(KM.resource_tag)){
                        String tag = n.getString();
                        if (!alltags.containsKey(tag)){
                            createTag(tag,
                                      intags.get(tag) == null ? "" : (String) intags.get(tag),
                                      objs,
                                      getKnowledgeMap().newGenericURI("tag_", objs, "tag_"));
                            alltags.put(tag, intags.get(tag) == null ? "" : (String) intags.get(tag));
                        }
                    }
                }
                for (Iterator j = refs.iterator(); j.hasNext();) {
                    RDFNode node = (RDFNode) j.next();
                    if(node.canAs(Resource.class)){
                        Resource oldref = (Resource) node;
                        String newUri = getKnowledgeMap().newObjectURI();
                        Resource newref = objs.createResource(newUri);
                        for(StmtIterator smm = oldref.listProperties();smm.hasNext();){
                            Statement sm = smm.nextStatement();
                            if(sm.getPredicate().equals(Types.resource_project)){
                                if("$PROJECT$".equals(sm.getString())){
                                    objs.add(newref,sm.getPredicate(),getKnowledgeMap().getProject().getName());
                                    continue;
                                }
                            }
                            objs.add(newref, sm.getPredicate(), sm.getObject());
                        }
                        objs.add(res, Types.references, newref);
                    }

                }
                //logger.debug("making report memento for resource: " + res.getURI() + ", suburi: " + subj.getURI());
                reportMessages.add(ReportAgent.objectInfoMemento(res.getURI(),
                                                                getKnowledgeMap().getProject().getName(),
                                                                getKnowledgeMap().getDeltaContext().getAuthor(),
                                                                res.hasProperty(RDFS.label)
                                                                ? res.getProperty(RDFS.label).getString() : "",
                                                                res.hasProperty(RDF.type)
                                                                ? res.getProperty(RDF.type).getResource().getLocalName()
                                                                : "",
                                                                "Import Object",
                                                                Constants.ActionType.CREATE,
                                                                getKnowledgeMap().getDeltaContext().getComment()));
                if (null != listener) {
                    String label = null;
                    if (subj.hasProperty(RDFS.label)) {
                        label = subj.getProperty(RDFS.label).getString();
                    }
                    listener.importedEntity(null == label ? "(No label)" : label);
                }
            }
            //add all statements about these instances to the objects model
            for (Iterator i = refresh.iterator(); i.hasNext();) {
                Resource subj = (Resource) i.next();
                Resource res = objs.getResource(subj.getURI());
                getKnowledgeMap().changedObject(res);
                Statement vh=null;
                if(!Workbench.archiveAllHistory()){
                    vh= res.getProperty(KM.version_history);
                }
                res.removeProperties();

                if(!Workbench.archiveAllHistory()){
                    objs.add(vh);
                }


                StmtIterator stmts = in.listStatements(Workbench.safeSelector(subj, null, (RDFNode) null));
                ArrayList refs = new ArrayList();
                while (stmts.hasNext()) {
                    Statement n = stmts.nextStatement();
                    if (n.getPredicate().equals(RDF.type)
                        && typeMap.containsKey(n.getResource())) {
                        objs.add(res, RDF.type, (Resource) typeMap.get(n.getResource()));
                    } else if (n.getPredicate().equals(Types.references)) {
                        refs.add(n.getObject());
                    } else {
                        objs.add(n);
                    }
                    if (n.getPredicate().equals(KM.referrer_tag) || n.getPredicate().equals(KM.resource_tag)) {
                        String tag = n.getString();
                        if (!alltags.containsKey(tag)) {
                            createTag(tag,
                                      intags.get(tag) == null ? "" : (String) intags.get(tag),
                                      objs,
                                      getKnowledgeMap().newGenericURI("tag_", objs, "tag_"));
                            alltags.put(tag, intags.get(tag) == null ? "" : (String) intags.get(tag));
                        }
                    }
                }

                for (Iterator j = refs.iterator(); j.hasNext();) {
                    RDFNode node = (RDFNode) j.next();
                    if (node.canAs(Resource.class)) {
                        Resource oldref = (Resource) node;
                        String newUri = getKnowledgeMap().newObjectURI();
                        Resource newref = objs.createResource(newUri);
                        for (StmtIterator smm = oldref.listProperties(); smm.hasNext();) {
                            Statement sm = smm.nextStatement();
                            if (sm.getPredicate().equals(Types.resource_project)) {
                                if ("$PROJECT$".equals(sm.getString())) {
                                    objs.add(newref, sm.getPredicate(), getKnowledgeMap().getProject().getName());
                                    continue;
                                }
                            }
                            objs.add(newref, sm.getPredicate(), sm.getObject());
                        }
                        objs.add(subj, Types.references, newref);
                    }

                }

                if (null != listener) {
                    String label = null;
                    if (objs.contains(res, RDFS.label)) {
                        label = objs.getProperty(res, RDFS.label).getString();
                    }
                    listener.importedEntity(null == label ? "(No label)" : label);
                }
            }

            commit = true;
            ReportAgent.logObjectInfoReports(reportMessages);
        } finally {
            Workbench.unlockread(histModel);
            getKnowledgeMap().commitObjects(commit)
                .unlockTypes()
                .commitMap(commit);
        }
    }

    /**
     * Given an instance ref and a model (presumably a revisionModel) method determines if objects related through the
     * Types.resources relation exist in current model and if not purges them from the revModel. Returns a copy of the
     * revModel minus any resources that do not exist in current model.
     *
     * @param instRef
     * @param revModel
     */
    public Model purgeDanglingResources(InstanceRef instRef, Model revModel) throws DepoException {
        // create a model to return
        Model purged = ModelFactory.createDefaultModel();
        // add statements from revision model to copy
        purged.add(revModel);

        Model oMod = getKnowledgeMap().readlockObjects();
        try {
            Resource inres = revModel.getResource(instRef.getMaprefUri());
            // only looking for resource objects
            Selector selector = Workbench.safeSelector(inres, Types.resources, (RDFNode) null);
            StmtIterator iter = revModel.listStatements(selector);
            while (iter.hasNext()) {
                Statement stmt = iter.nextStatement();
                RDFNode r = stmt.getObject();
                if (!r.canAs(Literal.class)) {
                    Resource oRes = (Resource) r.as(Resource.class);
                    // check if resource object is a subject in this model
                    // if not, then purge it from the copy
                    if (!instanceExists(Utility.instanceRef(oRes.getURI()))) {
                        purged.remove(stmt);
                    }
                }
            }
        } finally {
            getKnowledgeMap().unlockObjects();
        }
        return purged;
    }


    /**
     * Write the DOM for the dataview of the target to the element.
     *
     * @param target  the target instance ref
     * @param prox    the proximity constraint
     * @param dir     the direction constraint. INTERNAL=0, EXTERNAL=1, BIDIRECTIONAL=2
     * @param element the DOM element to write to
     */
    public void createDataView(InstanceRef target, int prox, int dir, Element element) throws DepoException {

        Model tMod=getKnowledgeMap().readlockTypes();
        Model typeHistMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : tMod;
        Workbench.readlock(typeHistMod);
        Model oMod = getKnowledgeMap().readlockObjects();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            DOMViewHelper builder = new DOMViewHelper(getKnowledgeMap(), oMod, histMod, typeHistMod, target, prox, dir, element);
            builder.writeEntityElements(element);
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockObjects();
            Workbench.unlockread(typeHistMod);
            getKnowledgeMap().unlockTypes();
        }
    }


    /**
     * Write the DOM for the project document of the target to the element.
     *
     * @param target  the target instance ref
     * @param options the project document generation options
     * @param element the root DOM element to write to
     */
    public void createProjectDocumentView(InstanceRef target, ProjectDocumentOptions options, Element element) throws DepoException {
        createProjectDocumentView(Arrays.asList(target), options, element);
    }
    /**
     * Write the DOM for the project document of the target to the element.
     *
     * @param resources  the target instance refs
     * @param options the project document generation options
     * @param element the root DOM element to write to
     */
    public void createProjectDocumentView(final Collection<InstanceRef> resources, final ProjectDocumentOptions options, final Element element) throws DepoException {

        int dir;
        if (DepoConstants.INTERNAL.equals(options.getDirectionConstraint())) {
            dir = ProjectDocumentViewHelper.INTERNAL;
        } else if (DepoConstants.EXTERNAL.equals(options.getDirectionConstraint())) {
            dir = ProjectDocumentViewHelper.EXTERNAL;
        } else if (DepoConstants.BIDIRECTIONAL.equals(options.getDirectionConstraint())) {
            dir = ProjectDocumentViewHelper.BIDIRECTIONAL;
        } else {
            throw new DepoException(DepoErrorCodes.INVALID_RESOURCE_PATH,
                    "Invalid direction constraint: '" + options.getDirectionConstraint() + "'. valid options: ["
                    + DepoConstants.INTERNAL + "," + DepoConstants.EXTERNAL + "," + DepoConstants.BIDIRECTIONAL + "]");
        }
        Model tMod=getKnowledgeMap().readlockTypes();
        Model typeHistMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : tMod;
        Workbench.readlock(typeHistMod);
        Model oMod = getKnowledgeMap().readlockObjects();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            ProjectDocumentViewHelper builder = new ProjectDocumentViewHelper(getKnowledgeMap(), oMod, tMod, histMod,
                    typeHistMod, resources, options.getProximityConstraint(), dir,
                    options.isIncludeDeploymentNodeReferrers(), element);
            builder.writeEntityElements(element);
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockObjects();
            Workbench.unlockread(typeHistMod);
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Write the DOM for the dataview of all the targets to the element
     *
     * @param targets  the target instance refs
     * @param element the DOM element to write to
     */
    public void createDataViewElements(Collection targets, Element element) throws DepoException {

        Model tMod = getKnowledgeMap().readlockTypes();
        Model typeHistMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getTypesArchiveModel() : tMod;
        Workbench.readlock(typeHistMod);
        Model oMod = getKnowledgeMap().readlockObjects();
        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            DOMViewHelper builder = new DOMViewHelper(getKnowledgeMap(), oMod, histMod,typeHistMod, element);
            builder.writeSetElements(element, targets);
        } finally {
            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockObjects();
            Workbench.unlockread(typeHistMod);
            getKnowledgeMap().unlockTypes();
        }
    }

    /**
     * Looks up the attribute values for the target intance ref
     * @param instance instance ref
     * @return Map of attribute values. Key of each element will return a {@link java.util.List} of {@link String} values

     * @throws DepoException
     */
    public Map<String, java.util.List<String>> lookupEntityAttributes(InstanceRef instance) throws DepoException {
        Map<String, java.util.List<String>> results = new HashMap<String, java.util.List<String>>();
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();

        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            //determine proximity for target instance
            Instance in = getInstance(instance);
            Cls cls = in.getType();
            int proximity=1;
            int direction = DOMViewHelper.INTERNAL;
            if (Workbench.getPlugin("Modules") != null) {
                MbuilderPlugin plugin = MbuilderPlugin.get();
                if (null != plugin) {
                    ModuleMapStrategy mods = MbuilderFacility.instance(getKnowledgeMap());
                    if (mods.moduleExistsWithName(cls.getName())) {
                        String moduri = mods.getModuleUri(cls.getName());
                        Module m = mods.getModule(moduri);
                        proximity=m.getProximityConstraint();
                        direction = "bidirectional".equalsIgnoreCase(m.getDirectionConstraint()) ? DOMViewHelper.BIDIRECTIONAL :
                                    "external".equalsIgnoreCase(m.getDirectionConstraint()) ? DOMViewHelper.EXTERNAL :
                                    DOMViewHelper.INTERNAL;
                    }

                }
            }
            DOMViewHelper builder = new DOMViewHelper(getKnowledgeMap(), oMod, histMod, null, instance, proximity,
                                                      direction, null);
            results = builder.lookupEntityAttributes(instance);
        } catch (WorkbenchPluginException e) {
            throw new DepoException("unable to lookup module", e);
        } catch (MbuilderException e) {
            throw new DepoException("error finding module", e);
        } finally {

            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
        return results;
    }


    /**
     * Write the properties for the targets to the Properties object
     *
     * @param targets the target instance refs
     * @param props the Properties object to write to
     */
    public void renderPropertyView(Collection targets, Properties props) throws DepoException {
        getKnowledgeMap().readlockTypes();
        Model oMod = getKnowledgeMap().readlockObjects();

        Model histMod = Workbench.archiveAllHistory() ? getKnowledgeMap().getObjectsArchiveModel() : oMod;
        Workbench.readlock(histMod);
        try {
            PropertyViewHelper builder = new PropertyViewHelper(getKnowledgeMap(), oMod, histMod, props);
            builder.addProperties(targets);
        } finally {

            Workbench.unlockread(histMod);
            getKnowledgeMap().unlockObjects();
            getKnowledgeMap().unlockTypes();
        }
    }
}

