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
 * ExtKnowledgeMap.java
 *
 * Created on January 29, 2004, 4:58 PM
 * $Id: ExtKnowledgeMap.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.vocabulary.RDF;
import com.controltier.model.gen.InstanceRep;
import org.apache.log4j.Logger;
import org.apache.commons.collections.Predicate;
import org.dom4j.Element;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.services.metadata.*;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.document.ProjectDocumentOptions;
import org.opendepo.utils.ProgressListener;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.*;


/**
 * This class represents the data stored in a particular Project on the Workbench.  It is an implementation of {@link
 * ExtMap}.
 *
 * @author greg
 * @see {@link ExtMap}
 * @see {@link ExtKnowledgeMapFactory}
 * @see {@link org.opendepo.services.metadata.Workbench}
 */
public class ExtKnowledgeMap implements ExtMap {
    private static Logger logger = Logger.getLogger(ExtKnowledgeMap.class);
    ModelFinder modelFinder;
    Model superModel;
    Project projectDefinition;
    DeltaContext dContext;
    private ClsMapStrategy clsStrategy;
    ObjMapStrategy objStrategy;
    XformMapStrategy xformStrategy;
    VersMapStrategy versStrategy;

    private java.util.Map changedTypes = Collections.synchronizedMap(new java.util.HashMap());
    private java.util.Map changedObjects = Collections.synchronizedMap(new java.util.HashMap());
    private java.util.Map changedXforms = Collections.synchronizedMap(new java.util.HashMap());
    private java.util.Map changedDocs = Collections.synchronizedMap(new java.util.HashMap());
    private Set freshMadeItems = Collections.synchronizedSet(new HashSet());

    private int recursionMap = 0;
    private int recursionType = 0;
    private int recursionObject = 0;
    private int recursionXform = 0;
    private boolean aborted = false;


    /**
     * Creates a new instance of ExtKnowledgeMap
     */
    ExtKnowledgeMap(Project project,
                    ModelFinder modelFinder,
                    ClsMapStrategy clsStrategy,
                    ObjMapStrategy objStrategy,
                    XformMapStrategy xformStrategy,
                    VersMapStrategy versStrategy,
                    DeltaContext dContext) {
        this.modelFinder = modelFinder;
        this.clsStrategy = clsStrategy;
        clsStrategy.setKnowledgeMap(this);
        this.objStrategy = objStrategy;
        objStrategy.setKnowledgeMap(this);
        this.xformStrategy = xformStrategy;
        xformStrategy.setKnowledgeMap(this);
        this.versStrategy = versStrategy;
        versStrategy.setKnowledgeMap(this);
        this.projectDefinition = project;
        this.dContext = dContext;
        //superModel = createSuperModel();
    }
    
    
    //ExtMap IMPLEMENTATION METHODS/////////////////
    
    public Project getProject() {
        return this.projectDefinition;
    }

    public DeltaContext getDeltaContext() {
        return dContext;
    }

    /**
     * abort a change to the map
     */
    public void endWriteObject(boolean commit) {
        commitObjects(commit);
        commitMap(commit);
    }

    public void beginWriteObject() {
        writelockMap();
        writelockObjects();
    }

    /**
     * abort a change to the map
     */
    public void endWriteType(boolean commit) {
        commitTypes(commit);
        commitMap(commit);
    }

    public void beginWriteType() {
        writelockMap();
        writelockTypes();
    }

    /**
     * abort a change to the map
     */
    public void endWriteMap(boolean commit) {
        commitMap(commit);
    }

    /**
     * Acquire a write lock on the map.
     */
    public void beginWriteMap() {
        writelockMap();
    }

    /**
     * abort a change to the map
     */
    public void endWriteXform(boolean commit) {
        commitTypes(commit);
        commitObjects(commit);
        commitXforms(commit);
        commitMap(commit);
    }

    /**
     * @param instRef
     * @param revModel
     *
     * @return
     */

    public Model purgeDanglingResources(InstanceRef instRef, Model revModel) throws DepoException {
        return getObjMapStrategy().purgeDanglingResources(instRef, revModel);
    }

    public void beginWriteXform() {
        writelockMap();
        writelockXforms();
        writelockObjects();
        writelockTypes();
    }

    /**
     * @return the ModelFinder used by this ExtKnowledgeMap
     */
    public ModelFinder getModelFinder() {
        return modelFinder;
    }

    public void setKnowledgeMap(ExtKnowledgeMap ext) {
        //we are the ExtKnowledgeMap, do nothing
    }

    public ExtKnowledgeMap getKnowledgeMap() {
        return this;
    }

    public Collection propertyValueQuery(final Collection clses,
                                         final Property property,
                                         final String value,
                                         final boolean isRegex,
                                         final boolean ignorecase) throws DepoException {
        return getObjMapStrategy().propertyValueQuery(clses, property, value, isRegex, ignorecase);
    }

    public Collection propertyValueQuery(final ClsRef cls,
                                         final PropertyRef property,
                                         final String value,
                                         final boolean isRegex,
                                         final boolean ignorecase) throws DepoException {
        return getObjMapStrategy().propertyValueQuery(cls, property, value, isRegex, ignorecase);
    }

    public Collection propertyValueQuery(ClsRef cls,
                                         Property property,
                                         String value,
                                         boolean isRegex,
                                         boolean ignorecase) throws DepoException {
        return getObjMapStrategy().propertyValueQuery(cls, property, value, isRegex, ignorecase);
    }

    public Collection getDirectInstances(Collection clses, Collection filters) {
        return getObjMapStrategy().getDirectInstances(clses, filters);
    }


    public void setClsMapStrategy(ClsMapStrategy clsStrategy) {
        this.clsStrategy = clsStrategy;
    }

    public ClsMapStrategy getClsMapStrategy() {
        return clsStrategy;
    }

    public void setObjMapStrategy(ObjMapStrategy objStrategy) {
        this.objStrategy = objStrategy;
    }

    public ObjMapStrategy getObjMapStrategy() {
        return objStrategy;
    }

    public void setXformMapStrategy(XformMapStrategy xformStrategy) {
        this.xformStrategy = xformStrategy;
    }

    public XformMapStrategy getXformMapStrategy() {
        return xformStrategy;
    }

    public void setVersMapStrategy(VersMapStrategy versStrategy) {
        this.versStrategy = versStrategy;
    }

    public VersMapStrategy getVersMapStrategy() {
        return versStrategy;
    }



    Model getWorkbenchModel() {
        return modelFinder.getWorkbenchModel();
    }

    Model getMapModel() {
        return modelFinder.getMapModel();
    }

    Model getTypesModel() {
        return modelFinder.getTypesModel();
    }

    Model getObjectsModel() {
        return modelFinder.getObjectsModel();
    }

    Model getXformsModel() {
        return modelFinder.getXformsModel();
    }

    Model getMapArchiveModel() {
        return modelFinder.getMapArchiveModel();
    }
    Model getTypesArchiveModel() {
        return modelFinder.getTypesArchiveModel();
    }

    Model getObjectsArchiveModel() {
        return modelFinder.getObjectsArchiveModel();
    }

    Model getXformsArchiveModel() {
        return modelFinder.getXformsArchiveModel();
    }

    private HashMap pluginRegistry = new HashMap();

    /**
     * Register a locking client plugin.
     *
     * @param plug client plugin information
     *
     * @return LockingAccess instance providing lock access.
     */
    public LockingAccess registerModelLockPlugin(ModelLockPlugin plug) {
        if (isRegisteredPlugin(plug.getLockingKey())) {
            logger.warn("Cannot register KnowledgeMap plugin :" + plug.getLockingKey() + ": name already registered");
            return null;
        }
        pluginRegistry.put(plug.getLockingKey(), plug);
        return new LockingAccessImpl(this, plug);
    }

    public boolean isRegisteredPlugin(String name) {
        return pluginRegistry.containsKey(name);
    }

    public ModelLockPlugin getRegisteredPlugin(String name) {
        return (ModelLockPlugin) pluginRegistry.get(name);
    }

    //CREATE REVISIONS METHODS//////////
    /**
     * Imports the version history oof an item from another model
     *
     * @param key  plugin identity key
     * @param model the model to be written to
     * @param r    the resource
     * @param input the model containing the version history
     */
    void importItemHistoryGeneric(String key, Model model, Resource r, Model input) {
        ModelLockPlugin params = getRegisteredPlugin(key);
        if (null == key) {
            throw new RuntimeException("No registered plugin of key :" + key + "?");
        }
        Workbench.getRevisionModelStrategy().importVersionHistory(params.getLockingModelURIBase(),
                                                                  Workbench.archiveAllHistory()
                                                                  ? params.getArchiveModel()
                                                                  : params.getLockingModel(),
                                                                  r,
                                                                  input);
    }

    /**
     * create a new revision of a generic item
     *
     * @param key  plugin identity key
     * @param r    the resource
     * @param type the change type
     */
    void createNewGenericRevision(String key, Resource r, DeltaType type) {
        ModelLockPlugin params = getRegisteredPlugin(key);
        if (null == key) {
            throw new RuntimeException("No registered plugin of key :" + key + "?");
        }
        if(Workbench.archiveAllHistory()){
            Model archModel = params.getArchiveModel();
            boolean commit = false;
            Workbench.writelock(archModel);
            try {
                Workbench.getRevisionModelStrategy().createNewGenericRevisionIntoModel(params.getLockingModelURIBase(),
                                                                                       params.getLockingModel(),
                                                                                       archModel,
                                                                                       r,
                                                                                       getDeltaContext(),
                                                                                       type,
                                                                                       params.getRevisionItemStrategy());
                commit = true;
            } finally {
                Workbench.unlockwrite(archModel, commit);
            }
        }else{
            Workbench.getRevisionModelStrategy().createNewGenericRevision(params.getLockingModelURIBase(),
                                                                          params.getLockingModel(),
                                                                          r,
                                                                          getDeltaContext(),
                                                                          type,
                                                                          params.getRevisionItemStrategy());

        }
    }

    /**
     * create a new revision of a object
     *
     * @param r the resource of the object instance
     */
    void createNewObjectRevision(Resource r, DeltaType type) {
        Model model = getObjectsModel();
        String nsUri = Workbench.getObjModelUriBase(getProject().getNSUriString(), getProject().getName());
        if(Workbench.archiveAllHistory()){
            Model archModel = getObjectsArchiveModel();
            boolean commit = false;
            Workbench.writelock(archModel);
            try {
                Workbench.getRevisionModelStrategy().createNewObjectRevisionIntoModel(nsUri,
                                                                                      model,
                                                                                      archModel,
                                                                                      r,
                                                                                      getDeltaContext(),
                                                                                      type);
                commit = true;
            } finally {
                Workbench.unlockwrite(archModel, commit);
            }
        }else{
            Workbench.getRevisionModelStrategy().createNewObjectRevision(nsUri, model, r, getDeltaContext(), type);
        }
    }

    /**
     * create a new revision of a type
     *
     * @param r the resource of the type instance
     */
    void createNewTypeRevision(Resource r, DeltaType type) {
        Model model = getTypesModel();
        String nsUri = Workbench.getTypesModelUriBase(getProject().getNSUriString(), getProject().getName());
        if (Workbench.archiveAllHistory()) {

            Model archModel = getTypesArchiveModel();
            boolean commit = false;
            Workbench.writelock(archModel);
            try {
                Workbench.getRevisionModelStrategy().createNewGenericRevisionIntoModel(nsUri,
                                                                                       model,
                                                                                       archModel,
                                                                                       r,
                                                                                       getDeltaContext(),
                                                                                       type,
                                                                                       Workbench.getRevisionModelStrategy()
                                                                                       .getTypeRevisionItemStrategy());
                commit = true;
            } finally {
                Workbench.unlockwrite(archModel, commit);

            }
        }else{

            Workbench.getRevisionModelStrategy().createNewGenericRevision(nsUri,
                                                                          model,
                                                                          r,
                                                                          getDeltaContext(),
                                                                          type,
                                                                          Workbench.getRevisionModelStrategy()
                                                                          .getTypeRevisionItemStrategy());
        }
    }

    /**
     * create a new revision of a transform
     *
     * @param r the resource of the transform instance
     */
    void createNewXformRevision(Resource r, DeltaType type) {
        Model model = getXformsModel();
        String nsUri = Workbench.getXformsModelUriBase(getProject().getNSUriString(), getProject().getName());
        if (Workbench.archiveAllHistory()) {

            Model archModel = getXformsArchiveModel();
            boolean commit = false;
            Workbench.writelock(archModel);
            try {
                Workbench.getRevisionModelStrategy().createNewGenericRevisionIntoModel(nsUri,
                                                                                       model,
                                                                                       archModel,
                                                                                       r,
                                                                                       getDeltaContext(),
                                                                                       type,
                                                                                       Workbench.getRevisionModelStrategy()
                                                                                       .getBasicRevisionItemStrategy());
                commit = true;
            } finally {
                Workbench.unlockwrite(archModel, commit);
            }
        } else {

            Workbench.getRevisionModelStrategy().createNewGenericRevision(nsUri,
                                                                          model,
                                                                          r,
                                                                          getDeltaContext(),
                                                                          type,
                                                                          Workbench.getRevisionModelStrategy()
                                                                          .getBasicRevisionItemStrategy());
        }
    }

    /**
     * create a new revision of a document
     *
     * @param r the resource of the document instance
     */
    void createNewDocRevision(Resource r, DeltaType type) {
        Model model = getXformsModel();
        String nsUri = Workbench.getXformsModelUriBase(getProject().getNSUriString(), getProject().getName());
        if (Workbench.archiveAllHistory()) {
            Model archModel = getXformsArchiveModel();
            boolean commit = false;
            Workbench.writelock(archModel);
            try {
                Workbench.getRevisionModelStrategy().createNewGenericRevisionIntoModel(nsUri,
                                                                                       model,
                                                                                       archModel,
                                                                                       r,
                                                                                       getDeltaContext(),
                                                                                       type,
                                                                                       Workbench.getRevisionModelStrategy()
                                                                                       .getBasicRevisionItemStrategy());
                commit = true;
            } finally {
                Workbench.unlockwrite(archModel, commit);
            }
        } else {

            Workbench.getRevisionModelStrategy().createNewGenericRevision(nsUri,
                                                                          model,
                                                                          r,
                                                                          getDeltaContext(),
                                                                          type,
                                                                          Workbench.getRevisionModelStrategy()
                                                                          .getBasicRevisionItemStrategy());
        }
    }

    /**
     * create a new revision of a project
     */
    void createNewProjectRevision() {
        Model map = getMapModel();
        Resource proj = map.getResource(getProject().getURI());
        //logger.debug("Creating new project revision for URI: " + getProject().getURI() + ",resource: " + proj);
        Workbench.getRevisionModelStrategy().createNewProjectRevision(
            Workbench.getMapModelUriBase(getProject().getNSUriString(), getProject().getName()),
            map,
            proj,
            getTypesArchiveModel(), changedTypes.keySet(),
            getObjectsArchiveModel(), changedObjects.keySet(),
            getXformsArchiveModel(), changedXforms.keySet(),
            getDeltaContext());
    }

    /**
     * This method checks the version history for a resource, and throws an exception if it is locked. Requires a read
     * lock on the model.
     *
     * @param model the Model containing the resource.
     * @param res   the resource.
     *
     * @throws DepoException if the version history for the resource is locked. Also if the resource is deleted.
     */
    public void assertHistoryUnlocked(Model model, Resource res) throws DepoException {
        assertHistoryLock(model, res, true);
    }

    /**
     * This method checks the version history for a resource, and throws an exception if the lock is not in the state
     * asserted. Requires a read lock on the model.
     *
     * @param model    the Model containing the resource.
     * @param res      the resource.
     * @param unlocked true if the lock is assert to be unlocked, false otherwise
     *
     * @throws DepoException if the version history for the resource is not as asserted. Also if the resource is
     *                       deleted.
     */
    public void assertHistoryLock(Model model, Resource res, boolean unlocked) throws DepoException {
        Workbench.readlock(model);
        try {
            if (model.contains(res, KM.version_history)) {
                Resource versHist = model.getRequiredProperty(res, KM.version_history).getResource();
                Resource head = model.getRequiredProperty(versHist, KM.head_revision).getResource();
                String type = model.getRequiredProperty(head, KM.revision_type).getString();
                DeltaType dt = DeltaType.forString(type);

                if (dt.isLock() && unlocked) {
                    throw new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                            "Resource has a locked version history.");
                }
                if (!dt.isLock() && !unlocked) {
                    throw new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                            "Resource is not locked.");
                }
                if (dt == DeltaType.DELETE) {
//                    throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR,
//                                            "The resource was deleted and cannot be changed.");
                }
            } else {
                if (!unlocked) {
                    throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                            "The resource does not exist.");
                } else {
                    //assume the resource is a newly created one with no version-history yet
                }

            }
        } finally {
            Workbench.unlockread(model);
        }
    }



    /**
     * This method checks to see if a resource exists as an entity in the model. Returns false if no entity is found or
     * if the entity has been deleted.
     *
     * @param model the Model containing the resource.
     * @param res   the resource.
     *
     * @return true if the entity exists, false if it doesn't exist or has been deleted.
     */
    public boolean entityExists(Model model,  Resource res) {
        try {
            return entityExists(model,  res, false);
        } catch (DepoException e) {
            //shouldn't occur
            assert false: e.getMessage();
            return false;
        }
    }


    /**
     * This method checks to see if a resource exists as an entity in the model. Returns false if no entity is found or
     * if the entity has been deleted.
     *
     * @param model     the Model containing the resource.
     * @param res       the resource.
     * @param assertion true if an exception should be thrown if the object doesn't exist
     *
     * @return true if the entity exists, false if it doesn't exist or has been deleted.
     *
     * @throws DepoException if the entity doesn't exist and assert is true
     */
    public boolean entityExists(Model model, Resource res, boolean assertion) throws DepoException {
        if (freshMadeItems.contains(res.getURI())) {
            return true;
        }
        Workbench.readlock(model);
        try {
            if (!model.contains(res, RDF.type)) {
                if (assertion) {
                    throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "The resource does not exist.");
                } else {
                    return false;
                }
            }
            return true;
        } finally {
            Workbench.unlockread(model);
        }
    }

    //ITEM CHANGED METHODS//////////

    /**
     * Call this method when a new resource has been created in the data model and does not yet have a version history,
     * but should be considered to "exist" as determined by a call to {@link #entityExists(com.hp.hpl.jena.rdf.model.Model,
        * com.hp.hpl.jena.rdf.model.Resource)} .
     *
     * @param maprefUri the URI of the resource
     */
    private void madeFreshResource(String maprefUri) {
        freshMadeItems.add(maprefUri);
    }

    /**
     * A Type instance has been modified
     *
     * @param type the type resource
     */
    public void changedType(Resource type) {
        synchronized (changedTypes) {
            if (!changedTypes.containsKey(type.getURI())) {
                changedTypes.put(type.getURI(), DeltaType.MODIFY);
            }
        }
    }

    /**
     * Returns true if the resource given has been modified within the model without yet committing a change.
     *
     * @param type type that was modified
     *
     * @return
     */
    boolean wasModifiedType(Resource type) {
        synchronized (changedTypes) {
            if (changedTypes.containsKey(type.getURI()) && !DeltaType.DELETE.equals(changedTypes.get(type.getURI()))) {
                return true;
            }
        }
        return false;

    }

    /**
     * A Type instance has been locked/unlocked
     *
     * @param type the type resource
     */
    public void lockedType(Resource type, boolean locked) {
        changedTypes.put(type.getURI(), locked ? DeltaType.LOCK : DeltaType.UNLOCK);
    }

    /**
     * A Type instance has been deleted
     *
     * @param type the type resource
     */
    public void deletedType(Resource type) {
        changedTypes.put(type.getURI(), DeltaType.DELETE);
    }

    /**
     * A Type instance has been created
     *
     * @param type the type resource
     */
    public void createdType(Resource type) {
        madeFreshResource(type.getURI());
        changedTypes.put(type.getURI(), DeltaType.CREATE);
    }


    private HashMap getPluginChanges(String key) {
        HashMap changes = (HashMap) pluginRecords.get(key);
        if (null == changes) {
            changes = new HashMap();
            pluginRecords.put(key, changes);
        }
        return changes;
    }

    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    void changedGeneric(String key, Model model, Resource object) {
        HashMap changes = getPluginChanges(key);
        synchronized (changes) {
            if (!changes.containsKey(object.getURI())) {
                changes.put(object.getURI(), DeltaType.MODIFY);
            }
        }
    }
    /**
     * Returns true if the resource given has been modified within the model without yet committing a change.
     * @param key
     * @param model
     * @param object
     * @return
     */
    boolean wasModifiedGeneric(String key, Model model, Resource object){
        HashMap changes = getPluginChanges(key);
        synchronized (changes) {
            if (changes.containsKey(object.getURI()) && !DeltaType.DELETE.equals(changes.get(object.getURI()))) {
                return true;
            }
        }
        return false;
    }

    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    void lockedGeneric(String key, Model model, Resource object, boolean locked) {
        HashMap changes = getPluginChanges(key);
        changes.put(object.getURI(), locked ? DeltaType.LOCK : DeltaType.UNLOCK);
    }

    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    void deletedGeneric(String key, Model model, Resource object) {
        //logger.debug("URI: " + object.getURI());
        HashMap changes = getPluginChanges(key);
        changes.put(object.getURI(), DeltaType.DELETE);
    }

    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    void createdGeneric(String key, Model model, Resource object) {
        madeFreshResource(object.getURI());
        HashMap changes = getPluginChanges(key);
        changes.put(object.getURI(), DeltaType.CREATE);
    }

    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    public void changedObject(Resource object) {
        synchronized (changedObjects) {
            if (!changedObjects.containsKey(object.getURI())) {
                changedObjects.put(object.getURI(), DeltaType.MODIFY);
            }
        }
    }

    /**
     * Returns true if the resource given has been modified within the model without yet committing a change.
     *
     * @param object that was modified
     *
     * @return
     */
    boolean wasModifiedObject(Resource object) {
        synchronized (changedObjects) {
            if (changedObjects.containsKey(object.getURI()) && !DeltaType.DELETE.equals(changedObjects.get(object.getURI()))) {
                return true;
            }
        }
        return false;

    }

    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    public void lockedObject(Resource object, boolean locked) {
        changedObjects.put(object.getURI(), locked ? DeltaType.LOCK : DeltaType.UNLOCK);
    }

    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    public void deletedObject(Resource object) {
        //logger.debug("URI: " + object.getURI());
        changedObjects.put(object.getURI(), DeltaType.DELETE);
    }


    /**
     * An Object instance has been modified/deleted/created
     *
     * @param object the object resource
     */
    public void createdObject(Resource object) {
        madeFreshResource(object.getURI());
        changedObjects.put(object.getURI(), DeltaType.CREATE);
    }

    /**
     * An Xform instance has been modified/deleted/created
     *
     * @param xform the xform resource
     */
    public void changedXform(Resource xform) {
        synchronized (changedXforms) {
            if (!changedXforms.containsKey(xform.getURI())) {
                changedXforms.put(xform.getURI(), DeltaType.MODIFY);
            }
        }
    }

    /**
     * An Xform instance has been modified/deleted/created
     *
     * @param xform the xform resource
     */
    public void lockedXform(Resource xform, boolean locked) {
        changedXforms.put(xform.getURI(), locked ? DeltaType.LOCK : DeltaType.UNLOCK);
    }

    /**
     * An Xform instance has been modified/deleted/created
     *
     * @param xform the xform resource
     */
    public void deletedXform(Resource xform) {
        changedXforms.put(xform.getURI(), DeltaType.DELETE);
    }


    /**
     * An Xform instance has been modified/deleted/created
     *
     * @param xform the xform resource
     */
    public void createdXform(Resource xform) {
        madeFreshResource(xform.getURI());
        changedXforms.put(xform.getURI(), DeltaType.CREATE);
    }

    /**
     * A Document has been modified/deleted/created
     *
     * @param doc the xform resource
     */
    public void createdDoc(Resource doc) {
        //madeFreshResource(doc);
        changedDocs.put(doc, DeltaType.CREATE);
    }

    /**
     * A Document has been modified/deleted/created
     *
     * @param doc the xform resource
     */
    public void changedDoc(Resource doc) {
        //doc resources are anonymous nodes, without URIs, so just use the Resource object as the key
        synchronized (changedDocs) {
            if (!changedDocs.containsKey(doc)) {
                changedDocs.put(doc, DeltaType.MODIFY);
            }
        }
    }

    //Map Model LOCK METHODS//////////
    HashMap pluginRecursion = new HashMap();
    HashMap pluginRecords = new HashMap();

    /**
     * Write lock a model and return it. Must be followed by a call to {@link #commitGenericModel(String, com.hp.hpl.jena.rdf.model.Model, boolean)} to either
     * abort or commit the write.
     *
     * @return the map model
     */
    Model writelockGenericModel(String key, Model model) {
        if (!isRegisteredPlugin(key)) {
            throw new RuntimeException("KnowledgeMapPlugin is not registered:" + key);
        }
        Workbench.writelock(model);
        Integer recurs = (Integer) pluginRecursion.get(key);
        if (null == recurs) {
            recurs = new Integer(0);
        }
        pluginRecursion.put(key, new Integer(1 + recurs.intValue()));
        return model;
    }

    /**
     * Read lock the model and return it. Must be followed by a call to {@link #unlockGenericModel(String, com.hp.hpl.jena.rdf.model.Model)} to close the
     * lock.
     *
     * @return the map model
     */
    Model readlockGenericModel(String key, Model model) {
        Workbench.readlock(model);
        Integer recurs = (Integer) pluginRecursion.get(key);
        if (null == recurs) {
            recurs = new Integer(0);
        }
        pluginRecursion.put(key, new Integer(1 + recurs.intValue()));
        return model;
    }

    /**
     * Unlock a readlock on the Map model, and return this ExtKnowledgeMap
     *
     * @return this ExtKnowledgeMap for cascading method calls
     */
    ExtKnowledgeMap unlockGenericModel(String key, Model model) {
        return commitGenericModel(key, model, true, false);
    }


    /**
     * Unlock a writelock on the map model, and commit or abort a transaction based on the commit parameter. (Only
     * commits or aborts if this is the last write lock made on the model, if there are recursive locks.)
     *
     * @param commit true to commit a transaction, false to abort (applies only to models that support transactions)
     *
     * @return this ExtKnowledgeMap for cascading
     */
    ExtKnowledgeMap commitGenericModel(String key, Model model, boolean commit) {
        return commitGenericModel(key, model, commit, true);
    }

    private ExtKnowledgeMap commitGenericModel(String key, Model model, boolean commit, boolean write) {
        Integer recurs = (Integer) pluginRecursion.get(key);
        if (null == recurs) {
            recurs = new Integer(0);
        }
        int recursion = recurs.intValue() - 1;
        pluginRecursion.put(key, new Integer(recursion));
        HashMap changed = getPluginChanges(key);
        if (!commit) {
            aborted = true;
        }
        //logger.debug("PLUGIN:"+key+": Commit: " + commit + ", write:" + write + ", recursion: " + recursion +
        //             ", changed.size: " + changed.size());
        if (!write) {
            Workbench.unlockread(model);
        } else if (commit && !aborted) {
            if (0 == recursion) {

                if (changed.size() > 0) {
                    //logger.debug("PLUGIN:"+key+": Making new revisions for changes");
                } else {
                    //logger.debug("PLUGIN:"+key+": no changes");
                }
                makeGenericRevisions(key, model, changed);
                Workbench.unlockwrite(model);
                Workbench.touch(this);
            } else {
                Workbench.unlockwrite(model);
            }
        } else {
            Workbench.unwrite(model);
        }
        return this;
    }

    /**
     * Write lock the Map model and return it. Must be followed by a call to {@link #commitMap(boolean)} to either abort
     * or commit the write.
     *
     * @return the map model
     */
    public Model writelockMap() {
        Workbench.writelock(getMapModel());
        recursionMap++;
        return getMapModel();
    }

    /**
     * Read lock the map model and return it. Must be followed by a call to {@link #unlockMap()} to close the lock.
     *
     * @return the map model
     */
    public Model readlockMap() {
        Workbench.readlock(getMapModel());
        recursionMap++;
        return getMapModel();
    }

    /**
     * Unlock a readlock on the Map model, and return this ExtKnowledgeMap
     *
     * @return this ExtKnowledgeMap for cascading method calls
     */
    public ExtKnowledgeMap unlockMap() {
        return commitMap(true, false);
    }

    /**
     * Unlock a writelock on the map model, and commit or abort a transaction based on the commit parameter. (Only
     * commits or aborts if this is the last write lock made on the model, if there are recursive locks.)
     *
     * @param commit true to commit a transaction, false to abort (applies only to models that support transactions)
     *
     * @return this ExtKnowledgeMap for cascading
     */
    public ExtKnowledgeMap commitMap(boolean commit) {
        return commitMap(commit, true);
    }

    /**
     * Unlock the map model, and commit or abort a transaction based on the commit parameter.
     *
     * @param commit true to commit a transaction, false to abort (applies only to models that support transactions)
     *
     * @return this ExtKnowledgeMap for cascading
     */
    private ExtKnowledgeMap commitMap(boolean commit, boolean write) {
        recursionMap--;
        if (!commit) {
            aborted = true;
        }
        if (!write) {
            Workbench.unlockread(getMapModel());
        } else if (commit && !aborted) {
            if (0 == recursionMap
                && (changedTypes.size() > 0 ||
                    changedObjects.size() > 0 ||
                    changedXforms.size() > 0 ||
                    changedDocs.size() > 0) ||
                countChangedGenerics() > 0) {

                // createNewProjectRevision();
                Workbench.unlockwrite(getMapModel());
                Workbench.touch(this);
            } else {
                Workbench.unlockwrite(getMapModel());
            }
        } else {
            Workbench.unwrite(getMapModel());
        }
        if (0 == recursionMap) {
            int v = countRecursionGenerics();
            assert 0 == recursionObject && 0 == recursionType && 0 == recursionXform
                   && 0 == v:
                "o:" + recursionObject + ", t:" + recursionType + ", x:" + recursionXform
                + ", generic: " + v;
            //logger.debug("CLEARING changed items (" +
            //             "o:" + recursionObject + ", t:" + recursionType + ", x:" + recursionXform + ")");
            changedTypes.clear();
            changedObjects.clear();
            changedDocs.clear();
            changedXforms.clear();
            pluginRecords.clear();
            aborted = false;
        }
        return this;
    }

    /**
     * Return the recursion count for all generics
     *
     * @return
     */
    private int countRecursionGenerics() {
        int count = 0;
        for (Iterator i = pluginRecursion.keySet().iterator(); i.hasNext();) {
            String key = (String) i.next();
            Integer in = (Integer) pluginRecursion.get(key);
            if (null != in) {
                count += in.intValue();
            }
        }
        return count;
    }

    /**
     * Return the number of generic objects that have been changed.
     *
     * @return
     */
    private int countChangedGenerics() {
        int count = 0;
        for (Iterator i = pluginRecords.keySet().iterator(); i.hasNext();) {
            String key = (String) i.next();
            HashMap map = (HashMap) pluginRecords.get(key);
            if (null != map) {
                count += map.size();
            }
        }
        return count;
    }

    //Object Model LOCK METHODS//////////
    
    /**
     * Acquire a write lock on the Objects model and return it. Must be followed by a call to {@link
     * #commitObjects(boolean)} to close the write lock.
     *
     * @return the Objects model
     */
    public Model writelockObjects() {
        Workbench.writelock(getObjectsModel());
        recursionObject++;
        return getObjectsModel();
    }

    /**
     * Acquire a read lock on the Objects model and return it. Must be followed by a call to {@link #unlockObjects()}.
     *
     * @return the Objects model
     */
    public Model readlockObjects() {
        Workbench.readlock(getObjectsModel());
        recursionObject++;
        return getObjectsModel();
    }

    /**
     * unlock a read lock on the Objects model, and return this ExtKnowledgeMap.
     *
     * @return this ExtKnowledgeMap for cascading method calls
     */
    public ExtKnowledgeMap unlockObjects() {
        return commitObjects(true, false);
    }

    /**
     * unlock a write lock on the Objects model, and return this ExtKnowledgeMap. Commit or abort a transaction based on
     * the commit parameter.
     *
     * @param commit true to commit a transaction
     *
     * @return this ExtKnowledgeMap for cascading method calls
     */
    public ExtKnowledgeMap commitObjects(boolean commit) {
        return commitObjects(commit, true);
    }

    private ExtKnowledgeMap commitObjects(boolean commit, boolean write) {
        recursionObject--;
        //logger.debug("commit: " + commit + ", write:" + write + ", recursionObject: " + recursionObject +
        //             ", changedObjs.size: " + changedObjects.size());
        if (!commit) {
            aborted = true;
        }
        if (!write) {
            Workbench.unlockread(getObjectsModel());
        } else if (commit && !aborted) {
            if (0 == recursionObject) {

                if (changedObjects.size() > 0) {
                    //logger.debug("OBJECTS: Making new revisions for changes");
                } else {
                    //logger.debug("OBJECTS: no changes");
                }
                makeObjectRevisions();
                Workbench.unlockwrite(getObjectsModel());
                Workbench.touch(this);
            } else {
                Workbench.unlockwrite(getObjectsModel());
            }
        } else {
            Workbench.unwrite(getObjectsModel());
        }
        return this;
    }
    
    //Types Model LOCK METHODS//////////
    
    /**
     * Acquire a write lock on the Types model and return it. Must be followed by a call to {@link
     * #commitTypes(boolean)} to unlock.
     *
     * @return the Types model
     */
    public Model writelockTypes() {
        logger.debug(
            "WRITE LOCK: recursion for Types model (project " + getProject().getName() + "): " + recursionType);
        Workbench.writelock(getTypesModel());
        recursionType++;
        return getTypesModel();
    }

    /**
     * Acquire a read lock on the Types model and return it. Must be followed by a call to {@link #unlockTypes()} to
     * unlock.
     *
     * @return the Types model
     */
    public Model readlockTypes() {
        Workbench.readlock(getTypesModel());
        recursionType++;
        return getTypesModel();
    }

    /**
     * release a read lock on the Types model
     *
     * @return this ExtKnowledgeMap for cascading
     */
    public ExtKnowledgeMap unlockTypes() {
        return commitTypes(true, false);
    }

    /**
     * release a lock on the Types model
     *
     * @param commit true to commit a transaction, false to abort
     *
     * @return this ExtKnowledgeMap for cascading
     */
    public ExtKnowledgeMap commitTypes(boolean commit) {
        return commitTypes(commit, true);
    }

    private ExtKnowledgeMap commitTypes(boolean commit, boolean write) {
        recursionType--;
        if (!commit) {
            aborted = true;
        }
        if (!write) {
            Workbench.unlockread(getTypesModel());
        } else if (commit && !aborted) {
            if (0 == recursionType) {
                makeTypeRevisions();
                Workbench.unlockwrite(getTypesModel());
                Workbench.touch(this);
            } else {
                Workbench.unlockwrite(getTypesModel());
            }
        } else {
            Workbench.unwrite(getTypesModel());
        }
        return this;
    }
    
    //Xforms Model LOCK METHODS//////////
    
    /**
     * Acquire a write lock on the Xforms model and return it. Must be followed by a call to {@link
     * #commitXforms(boolean)} to unlock.
     *
     * @return the Xforms model
     */
    public Model writelockXforms() {
        Workbench.writelock(getXformsModel());
        recursionXform++;
        return getXformsModel();
    }

    /**
     * Acquire a read lock on the Xforms model and return it. Must be followed by a call to {@link #unlockXforms()} to
     * unlock.
     *
     * @return the Xforms model
     */
    public Model readlockXforms() {
        Workbench.readlock(getXformsModel());
        recursionXform++;
        return getXformsModel();
    }

    /**
     * release a read lock on the Xforms model
     *
     * @return this ExtKnowledgeMap for cascading
     */
    public ExtKnowledgeMap unlockXforms() {
        return commitXforms(true, false);
    }

    /**
     * release a write lock on the Xforms model
     *
     * @param commit true to commit a transaction, false to abort
     *
     * @return this ExtKnowledgeMap for cascading
     */
    public ExtKnowledgeMap commitXforms(boolean commit) {
        return commitXforms(commit, true);
    }

    private ExtKnowledgeMap commitXforms(boolean commit, boolean write) {
        recursionXform--;
        if (!commit) {
            aborted = true;
        }
        if (!write) {
            Workbench.unlockread(getXformsModel());
        } else if (commit && !aborted) {
            if (0 == recursionXform) {
                makeXformRevisions();
                Workbench.unlockwrite(getXformsModel());
                Workbench.touch(this);
            } else {
                Workbench.unlockwrite(getXformsModel());
            }
        } else {
            Workbench.unwrite(getXformsModel());
        }
        return this;
    }
    
    
    //Make revisions for changed objects METHODS//////////

    /**
     * create object revisions for all changed objects
     * @param key the plugin key
     * @param model the
     */
    private void makeGenericRevisions(String key, Model model, HashMap changed) {
        synchronized (changed) {

            ModelLockPlugin params = getRegisteredPlugin(key);
            if (null == key) {
                throw new RuntimeException("No registered plugin of key :" + key + "?");
            }
            Model archModel = params.getArchiveModel();
            boolean commit = false;
            if (Workbench.archiveAllHistory()) {
                Workbench.writelock(archModel);
            }
            try{
                for (Iterator i = changed.keySet().iterator(); i.hasNext();) {
                    String res = (String) i.next();
                    DeltaType method = (DeltaType) changed.get(res);
                    //logger.debug("PLUGIN:" + key + ": makeGenericRevisions: " + res + ": " + method);
                    createNewGenericRevision(key, model.getResource(res), method);
                    freshMadeItems.remove(res);
                }
                commit=true;
            }finally{
                if(Workbench.archiveAllHistory()) {
                    Workbench.unlockwrite(archModel, commit);
                }
            }
        }
    }

    /**
     * create object revisions for all changed objects
     */
    private void makeObjectRevisions() {
        synchronized (changedObjects) {
            Model archModel = getObjectsArchiveModel();
            boolean commit = false;
            if (Workbench.archiveAllHistory()) {
                Workbench.writelock(archModel);
            }
            try{
                for (Iterator i = changedObjects.keySet().iterator(); i.hasNext();) {
                    String res = (String) i.next();
                    DeltaType method = (DeltaType) changedObjects.get(res);
                    //logger.debug("OBJECTS: new revis: " + res + ", " + method);
                    createNewObjectRevision(getObjectsModel().getResource(res), method);
                    freshMadeItems.remove(res);
                }
                WorkbenchUtil.removeUnreferencedReifiedStatements(archModel);
                commit=true;
            }finally{
                if(Workbench.archiveAllHistory()){
                    Workbench.unlockwrite(archModel, commit);
                }
            }
        }
    }

    /**
     * create type revisions for all changed types
     */
    private void makeTypeRevisions() {
        synchronized (changedTypes) {
            if (changedTypes.size() > 0) {
                //logger.debug("TYPES: Making new revisions for changes");
            }


            Model archModel = getTypesArchiveModel();
            boolean commit = false;
            if (Workbench.archiveAllHistory()) {
                Workbench.writelock(archModel);
            }
            try{
                for (Iterator i = changedTypes.keySet().iterator(); i.hasNext();) {
                    String res = (String) i.next();
                    DeltaType method = (DeltaType) changedTypes.get(res);
                    //logger.debug("TYPES: new revis: " + res + ", " + method);
                    createNewTypeRevision(getTypesModel().getResource(res), method);
                    freshMadeItems.remove(res);
                }
                WorkbenchUtil.removeUnreferencedReifiedStatements(archModel);
                commit=true;
            }finally{
                if(Workbench.archiveAllHistory()) {
                    Workbench.unlockwrite(archModel, commit);
                }
            }
        }
    }

    /**
     * create xform revisions for all changed docs and xforms
     */
    private void makeXformRevisions() {
        makeDocRevisions();
        synchronized (changedXforms) {
            if (changedXforms.size() > 0) {
                //logger.debug("XFORMS: Making new revisions for changes");
            }

            Model archModel = getXformsArchiveModel();
            boolean commit = false;
            if (Workbench.archiveAllHistory()) {

                Workbench.writelock(archModel);
            }
            try{

            for (Iterator i = changedXforms.keySet().iterator(); i.hasNext();) {
                String res = (String) i.next();
                DeltaType method = (DeltaType) changedXforms.get(res);
                createNewXformRevision(getXformsModel().getResource(res), method);
                freshMadeItems.remove(res);
            }
                WorkbenchUtil.removeUnreferencedReifiedStatements(archModel);
                commit=true;
            }finally{

                if (Workbench.archiveAllHistory()) {
                    Workbench.unlockwrite(archModel, commit);
                }
            }
        }
    }

    /**
     * create revisions for all changed docs
     */
    private void makeDocRevisions() {
        synchronized (changedDocs) {
            if (changedDocs.size() > 0) {
                //logger.debug("DOCS: Making new revisions for changes");
            }
            Model archModel = getXformsArchiveModel();
            boolean commit = false;
            if (Workbench.archiveAllHistory()) {
                Workbench.writelock(archModel);
            }
            try{
                for (Iterator i = changedDocs.keySet().iterator(); i.hasNext();) {
                    Resource res = (Resource) i.next();
                    DeltaType method = (DeltaType) changedDocs.get(res);
                    //logger.debug("DOCS: new revis: " + res + ", " + method);
                    createNewDocRevision(res, method);
                    freshMadeItems.remove(res);
                }
                WorkbenchUtil.removeUnreferencedReifiedStatements(archModel);
                commit=true;
            }finally{
                if (Workbench.archiveAllHistory()) {
                    Workbench.unlockwrite(archModel, commit);
                }
            }
        }
    }


    //URI convenience methods useful for MapStrategies

    /**
     * Generate a URI to be used for a new Object. NOTE: callers MUST hold a write-lock on the Object model prior to
     * calling this method.
     *
     * @return a URI for a new Object
     */
    public String newGenericURI(String key, Model model, String prefix) {

        return Workbench.newObjectUri(getProject(), model, prefix);
    }

    /**
     * Generate a URI to be used for a new Object. NOTE: callers MUST hold a write-lock on the Object model prior to
     * calling this method.
     *
     * @return a URI for a new Object
     */
    public String newObjectURI() {
        Model m = getObjectsModel();
        return Workbench.newObjectUri(getProject(), getObjectsModel(), "obj_");
    }

    /**
     * Generate a URI to be used for a new Xform. NOTE: callers MUST hold a write-lock on the Xform model prior to
     * calling this method.
     *
     * @return a URI for a new Xform
     */
    public String newXformURI() {
        Model m = getXformsModel();
        return Workbench.newXformUri(getProject(), m, "xform_");
    }

    /**
     * Return the URI to be used for the Type with the given name.
     *
     * @param name name of the type
     *
     * @return the URI of the type
     */
    public String getTypeURI(String name) {
        return getClsMapStrategy().getTypeURI(name);
    }
    
    
    public int getSn() {
        int serial;
        //get the revision SN of the head map revision
        Model mapm = readlockMap();
        {
            Resource proj = mapm.getResource(getProject().getURI());
            Resource maphist = mapm.getProperty(proj, KM.version_history).getResource();
            Resource headRev = mapm.getProperty(maphist, KM.head_revision).getResource();
            serial = mapm.getProperty(headRev, KM.revision_serial).getInt();
        }
        unlockMap();
        return serial;
    }

    
    //XformMapStrategy methods
    
    public Doc createDoc(String filename) throws org.opendepo.depo.DepoException {
        return getXformMapStrategy().createDoc(filename);
    }

    /**
     * Return the collection of Transforms for the given type.
     *
     * @param type a reference to a Type
     *
     * @return a Collection of Xform instances
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getXforms(ClsRef type) throws DepoException {
        return getXformMapStrategy().getXforms(type);
    }

    /**
     * Search for Transforms with a similar author name.
     *
     * @param author author name query
     *
     * @return a Collection of Xform instances
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection findXformsByAuthor(String author) throws DepoException {
        return getXformMapStrategy().findXformsByAuthor(author);
    }

    /**
     * Search for Transforms with a matching file name.
     *
     * @param name filename regular expression query
     *
     * @return a Collection of Xform instances
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection findXformsByName(String name) throws DepoException {
        return getXformMapStrategy().findXformsByName(name);
    }

    /**
     * Refresh the stored Transform definition to reflect the latest Template and target Instance revisions.
     *
     * @param xform the Transform reference
     *
     * @return an Xform representing the current Transform definition
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Xform refreshXform(XformRef xform) throws DepoException {
        return getXformMapStrategy().refreshXform(xform);
    }

    /**
     * Update the stored Transform definition
     *
     * @param desc      a reference to the Transform, and a description of any changes.  properties that are not from
     *                  {@link XformRef} may be null, which indicates that they should not be changed.
     * @param newOutput a reference to a new output document, or null to indicate no change
     *
     * @return the updated Transform
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Xform updateXform(XformDesc desc, DocRef newOutput) throws DepoException {
        return getXformMapStrategy().updateXform(desc, newOutput);
    }

    /**
     * Delete the transform.
     *
     * @param xformUri URI of the transform
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public void deleteXform(String xformUri) throws DepoException {
        getXformMapStrategy().deleteXform(xformUri);
    }

    /**
     * Delete all transforms for the given target
     * @param target the target instance
     * @throws DepoException
     */
    public void deleteAllXforms(final InstanceRef target) throws DepoException {
        getXformMapStrategy().deleteAllXforms(target);
    }

    public DocRevision getRevisionDoc(Revis r) throws DepoException {
        return getXformMapStrategy().getRevisionDoc(r);
    }

    public XformRevision getRevisionXform(Revis r) throws DepoException {
        return getXformMapStrategy().getRevisionXform(r);
    }

    public Xform createXform(XformDesc desc) throws org.opendepo.depo.DepoException {
        return getXformMapStrategy().createXform(desc);
    }

    public void deleteDoc(DocRef doc) throws org.opendepo.depo.DepoException {
        getXformMapStrategy().deleteDoc(doc);
    }

    public void deleteXform(XformRef xform) throws org.opendepo.depo.DepoException {
        getXformMapStrategy().deleteXform(xform);
    }

    public boolean docExists(String filename) {
        return getXformMapStrategy().docExists(filename);
    }


    public Doc getDoc(String filename) throws org.opendepo.depo.DepoException {
        return getXformMapStrategy().getDoc(filename);
    }

    /**
     * Return the Doc definition for the template used for a Transform. Create the Doc entity if it doesn't exist, and
     * update the stored contents if the file has changed since the last update.
     *
     * @param filename the filepath for the template file
     *
     * @return the Doc definition
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Doc getTemplateDoc(String filename) throws DepoException {
        return getXformMapStrategy().getTemplateDoc(filename);
    }

    public Xform getXform(DocRef file, InstanceRef target) throws org.opendepo.depo.DepoException {
        return getXformMapStrategy().getXform(file, target);
    }

    public boolean xformExists(DocRef outputfile, InstanceRef target) throws org.opendepo.depo.DepoException {
        return getXformMapStrategy().xformExists(outputfile, target);
    }

    public void copyXforms(InstanceRef fromInst, InstanceRef target) throws DepoException {
        getXformMapStrategy().copyXforms(fromInst, target);
    }

    /**
     * Return true if the Transform specified by URI exists
     *
     * @param xformUri
     *
     * @return
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public boolean xformExists(String xformUri) throws DepoException {
        return getXformMapStrategy().xformExists(xformUri);
    }

    /**
     * Import transform definitions from a Jena model
     *
     * @param input input model
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public void importXforms(Model input) throws DepoException {
        getXformMapStrategy().importXforms(input);
    }

    /**
     * Get a model containing the statements for all instances listed
     *
     * @param uris  URIs of instances
     * @param input the model to add statements to
     *
     * @return the input model
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Model getXformModel(Collection uris, Model input) throws DepoException {
        return getXformMapStrategy().getXformModel(uris, input);
    }

    /**
     * Get the URIs of xforms used by the given instances
     *
     * @param targets Collection of URI Strings of instances
     *
     * @return Collection of URI Strings of xform instances
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getXformUris(Collection targets) throws DepoException {
        return getXformMapStrategy().getXformUris(targets);
    }

    /**
     * Get all Xforms for this Map
     *
     * @return A Collection of Xform instances.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getAllXforms() throws DepoException {
        return getXformMapStrategy().getAllXforms();
    }

    /**
     * Return the Xforms for the target instance
     *
     * @param target target instance
     *
     * @return a collection of Xform instances.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getXforms(InstanceRef target) throws DepoException {
        return getXformMapStrategy().getXforms(target);
    }

    
    ///////////////////// ??????????/////////////
    
    
    
    
    //////
    
    
    
    
    //////////// ClsMapStrategy METHODS //////////////
    
    public void importTypes(Model types, boolean replace) throws DepoException {
        getClsMapStrategy().importTypes(types, replace);
    }

    public void importTypes(Model types, boolean replace, ImportEntityListener listener) throws DepoException {
        getClsMapStrategy().importTypes(types, replace, listener);
    }

    public boolean clsExists(String maprefUri) {
        return getClsMapStrategy().clsExists(maprefUri);
    }

    public Cls copyCls(ClsRef sourceCls, String newClsName, String comment) throws DepoException {
        return getClsMapStrategy().copyCls(sourceCls, newClsName, comment);
    }

    public Cls createCls(ClsDesc theCls, ClsRef parent, String comment) throws DepoException {
        return getClsMapStrategy().createCls(theCls, parent, comment);
    }

    public void deleteCls(ClsRef cls) throws DepoException {
        getClsMapStrategy().deleteCls(cls);
    }

    public Collection getAllowedClses(PropertyRef property, ClsRef cls) throws DepoException {
        return getClsMapStrategy().getAllowedClses(property, cls);
    }

    public Collection getAllowedParents(PropertyRef property) {
        return getClsMapStrategy().getAllowedParents(property);
    }

    public Collection getAllowedValues(PropertyRef property) {
        return getClsMapStrategy().getAllowedValues(property);
    }

    public Collection getAllowedValues(PropertyRef property, ClsRef domain) throws DepoException {
        return getClsMapStrategy().getAllowedValues(property, domain);
    }

    public Cls getCls(String maprefUri) throws DepoException {
        return getClsMapStrategy().getCls(maprefUri);
    }

    public int getClsCount() {
        return getClsMapStrategy().getClsCount();
    }

    public Collection getDefaultValues(PropertyRef property) {
        return getClsMapStrategy().getDefaultValues(property);
    }

    public Collection getDefaultValues(PropertyRef property, ClsRef domain) throws DepoException {
        return getClsMapStrategy().getDefaultValues(property, domain);
    }


    public int getDirectSubclassCount(ClsRef cls) {
        return getClsMapStrategy().getDirectSubclassCount(cls);
    }

    public Collection getDirectSubclasses(ClsRef cls) {
        return getClsMapStrategy().getDirectSubclasses(cls);
    }

    public Cls getDomain(PropertyRef property) throws DepoException {
        return getClsMapStrategy().getDomain(property);
    }


    public Collection getOwnProperties(ClsRef cls) {
        return getClsMapStrategy().getOwnProperties(cls);
    }

    public org.opendepo.depo.map.Property getProp(String maprefUri) throws DepoException {
        return getClsMapStrategy().getProp(maprefUri);
    }

    public Collection getProperties(ClsRef cls) throws DepoException {
        return getClsMapStrategy().getProperties(cls);
    }

    public PropertyRange getRange(PropertyRef property) throws DepoException {
        return getClsMapStrategy().getRange(property);
    }

    public Cls getOrder(ClsRef cls) throws DepoException {
        return getClsMapStrategy().getOrder(cls);
    }

    public int getSubclassCount(ClsRef cls) {
        return getClsMapStrategy().getSubclassCount(cls);
    }

    public Collection getSubclasses(ClsRef cls) {
        return getClsMapStrategy().getSubclasses(cls);
    }

    public Cls getSuperclass(ClsRef cls) {
        return getClsMapStrategy().getSuperclass(cls);
    }

    public Collection getSuperclasses(ClsRef cls) throws DepoException {
        return getClsMapStrategy().getSuperclasses(cls);
    }

    public void setVersionHistoryLocked(ClsRef cls, boolean locked) throws DepoException {
        getClsMapStrategy().setVersionHistoryLocked(cls, locked);
    }

    public boolean isVersionHistoryLocked(ClsRef cls) throws DepoException {
        return getClsMapStrategy().isVersionHistoryLocked(cls);
    }

    public boolean hasSuperclass(ClsRef parent, ClsRef child) {
        return getClsMapStrategy().hasSuperclass(parent, child);
    }

    public boolean isAbstract(ClsRef cls) {
        return getClsMapStrategy().isAbstract(cls);
    }

    public boolean isUniqueInstanceNames(ClsRef cls) {
        return getClsMapStrategy().isUniqueInstanceNames(cls);
    }

    public boolean propExists(String maprefUri) {
        return getClsMapStrategy().propExists(maprefUri);
    }

    public void setAbstract(ClsRef cls, boolean b) throws DepoException {
        getClsMapStrategy().setAbstract(cls, b);
    }

    public void setAllowedClses(PropertyRef property, ClsRef domain, Collection clses)
        throws DepoException {
        getClsMapStrategy().setAllowedClses(property, domain, clses);
    }

    /**
     * Import the types found in the model to the project
     *
     * @param in              the Model containing the input
     * @param replace         if true, replace the entire Types model with the contents of the input model
     * @param listener        a listener for imported entities
     * @param mappingListener a listener to the mapping of imported URIs.
     */
    public void importTypes(Model in,
                            boolean replace,
                            ImportEntityListener listener,
                            ImportTypeMappingListener mappingListener) throws DepoException {
        getClsMapStrategy().importTypes(in, replace, listener, mappingListener);
    }

    public void insertType(Model in, String uri) {
        getClsMapStrategy().insertType(in, uri);
    }

    public void removeAttribute(ClsRef cls, String attribute) throws DepoException {
        getClsMapStrategy().removeAttribute(cls, attribute);
    }

    public void setPropertyAttribute(ClsRef cls, Property prop, String attribute) throws DepoException {
        getClsMapStrategy().setPropertyAttribute(cls, prop, attribute);
    }

    public java.util.Map getPropertyAttributesMap(ClsRef cls) {
        return getClsMapStrategy().getPropertyAttributesMap(cls);
    }

    public void removeAttributeForProperty(ClsRef cls, String propertyURI) throws DepoException {
        getClsMapStrategy().removeAttributeForProperty(cls, propertyURI);
    }

    public void removeAttributeDefault(ClsRef cls, String attribute) throws DepoException {
        getClsMapStrategy().removeAttributeDefault(cls, attribute);
    }

    public java.util.Map getAttributeDefaultsMap(ClsRef cls) {
        return getClsMapStrategy().getAttributeDefaultsMap(cls);
    }

    public void setAttributeDefault(ClsRef cls, String attribute, String value) throws DepoException {
        getClsMapStrategy().setAttributeDefault(cls, attribute, value);
    }

    public boolean isAssemblySubtype(ClsRef ref) throws DepoException {
        return getClsMapStrategy().isAssemblySubtype(ref);
    }

    public void changeClsOrder(ClsRef cls, ClsRef ord) throws DepoException {
        getClsMapStrategy().changeClsOrder(cls, ord);
    }

    public Model exportClsModel(ClsRef cls) throws DepoException {
        return getClsMapStrategy().exportClsModel(cls);
    }

    public void changeSuperCls(ClsRef child, ClsRef newParent) throws DepoException {
        getClsMapStrategy().changeSuperCls(child, newParent);
    }

    public List getSuperclassesList(String uri) throws DepoException {
        return getClsMapStrategy().getSuperclassesList(uri);
    }

    public String findInheritedPropertyOverride(PropertyRef property, ClsRef cls) throws DepoException {
        return getClsMapStrategy().findInheritedPropertyOverride(property, cls);
    }

    public void removePropertyConstraint(PropertyRef property, ClsRef domain) throws DepoException {
        getClsMapStrategy().removePropertyConstraint(property, domain);
    }

    /**
     * Get a model containing the statements for the given type
     *
     * @param cls   the type
     * @param input the model to add statements to
     *
     * @return the model
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Model getTypeModel(ClsMapRef cls, Model input) throws DepoException {
        return getClsMapStrategy().getTypeModel(cls, input);
    }

    /**
     * Get a model containing the statements for all types listed
     *
     * @param uris  URIs of types
     * @param input the model to add statements to
     *
     * @return the input model
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Model getTypeModel(Collection uris, Model input) throws DepoException {
        return getClsMapStrategy().getTypeModel(uris, input);
    }

    /**
     * Get the set of all classes in the hierarchy which includes the given classes
     *
     * @param uris URIs of types
     *
     * @return all URIs of classes in the hierarchy of those types.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getAllSuperclasses(Collection uris) throws DepoException {
        return getClsMapStrategy().getAllSuperclasses(uris);
    }

    public void setAllowedParents(PropertyRef property, Collection parents) {
        getClsMapStrategy().setAllowedParents(property, parents);
    }

    public void setAllowedValues(PropertyRef property, ClsRef domain, String[] values)
        throws DepoException {
        getClsMapStrategy().setAllowedValues(property, domain, values);
    }

    public void setEnforceConstrainedValues(PropertyRef property, ClsRef domain, boolean b) throws DepoException {
        getClsMapStrategy().setEnforceConstrainedValues(property, domain, b);
    }

    public boolean isEnforceConstrainedValues(PropertyRef property, ClsRef domain) throws DepoException {
        return getClsMapStrategy().isEnforceConstrainedValues(property, domain);
    }

    public void setDefaultValues(PropertyRef property, ClsRef domain, Collection instances) throws DepoException {
        getClsMapStrategy().setDefaultValues(property, domain, instances);
    }

    public void setDefaultValues(PropertyRef property, ClsRef domain, String[] values) throws DepoException {
        getClsMapStrategy().setDefaultValues(property, domain, values);
    }

    public void setDomain(PropertyRef property, ClsRef cls) throws DepoException {
        getClsMapStrategy().getDomain(property);
    }

    public void setRange(PropertyRef property, ClsRef cls) {
        getClsMapStrategy().setRange(property, cls);
    }

    public void setUniqueInstanceNames(ClsRef cls, boolean b) throws DepoException {
        getClsMapStrategy().setUniqueInstanceNames(cls, b);
    }


    /**
     * Return a tree structure of {@link java.util.Map} instances for the subclasses of the given class.
     *
     * @param cls a Cls ref
     *
     * @return a {@link java.util.Map} containing as keys the ClsMapRefs of all immediate subclasses of the cls Type,
     *         and as values Maps containing all of the ClsMapRefs as their subtypes and so on.  If a Type has no
     *         subclasses then the value will be an empty Map (not null).
     */
    public java.util.Map getSubClsTree(ClsRef cls) throws DepoException {
        return getClsMapStrategy().getSubClsTree(cls);
    }

    /**
     * Return a tree structure of {@link java.util.Map} instances for the subclasses of the given class.
     *
     * @return a {@link java.util.Map} containing as keys the ClsMapRefs of all immediate subclasses of the cls Type,
     *         and as values Maps containing all of the ClsMapRefs as their subtypes and so on.  If a Type has no
     *         subclasses then the value will be an empty Map (not null).
     */
    public java.util.Map getSubClsTree() throws DepoException {
        return getClsMapStrategy().getSubClsTree();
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
        return getClsMapStrategy().getSubClsList(cls);
    }


    /**
     * Return a flat list of ClsMapRefs for the subclasses of the given class.
     *
     * @return a {@link java.util.Collection} containing the ClsMapRefs of all direct and indirect subclasses of the
     *         given Type.
     */
    public Collection getSubClsList() throws DepoException {
        return getClsMapStrategy().getSubClsList();
    }


    public Collection getAllowedParents(PropertyRef property, ClsRef cls) throws DepoException {
        return getClsMapStrategy().getAllowedParents(property, cls);
    }

    public void setAllowedParents(PropertyRef property, ClsRef domain, Collection parents) throws DepoException {
        getClsMapStrategy().setAllowedParents(property, domain, parents);
    }

    public Collection clsesForAuthor(String regex) {
        return getClsMapStrategy().clsesForAuthor(regex);
    }

    /**
     * Search for all Types matching the given regular expression for their name.
     */
    public Collection clsesForName(String regex) {
        return getClsMapStrategy().clsesForName(regex);
    }

    /*
    * get the singletonAllowedClasses property
    */
    public Collection getSingletonAllowedClses(PropertyRef property, ClsRef cls) throws DepoException {
        return getClsMapStrategy().getSingletonAllowedClses(property, cls);
    }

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
    public void setSingletonAllowedClses(PropertyRef property, ClsRef domain, Collection clses) throws DepoException {
        getClsMapStrategy().setSingletonAllowedClses(property, domain, clses);
    }


    public boolean hasSingletonAllowedCls(PropertyRef property, ClsRef parentCls, ClsRef childClsRef)
        throws DepoException {
        return getClsMapStrategy().hasSingletonAllowedCls(property, parentCls, childClsRef);
    }


    /////////////// ObjMapStrategy METHODS//////////////////
    /**
     * Write the properties for the targets to the Properties object
     *
     * @param targets the target instance refs
     * @param props   the Properties object to write to
     */
    public void renderPropertyView(Collection targets, Properties props) throws DepoException {
        getObjMapStrategy().renderPropertyView(targets, props);
    }

    public boolean isAllowedResource(InstanceRef instance, InstanceRef resource, boolean doAssert) throws DepoException,
                                                                                        DefaultObjMapStrategy.DisallowedResourceException {
        return getObjMapStrategy().isAllowedResource(instance, resource, doAssert);
    }

    public boolean isAllowedReferrer(InstanceRef instance, InstanceRef resource, boolean doASsert) throws DepoException,
                                                                                        DefaultObjMapStrategy.DisallowedResourceException {
        return getObjMapStrategy().isAllowedReferrer(instance, resource, doASsert);
    }

    public Collection propertyValueRegexQuery(Property property, String regex) {
        return getObjMapStrategy().propertyValueRegexQuery(property, regex);
    }

    public Collection listResourceUris(InstanceRef instance) throws DepoException {
        return getObjMapStrategy().listResourceUris(instance);
    }

    public Collection listReferrerUris(InstanceRef instance) throws DepoException {
        return getObjMapStrategy().listReferrerUris(instance);
    }

    public void addResources(InstanceRef instance, Collection resources, boolean merge, boolean replaceSingletons)
        throws DepoException {
        getObjMapStrategy().addResources(instance, resources, merge, replaceSingletons);
    }

    public Collection findDependencies(InstanceRef entity, Predicate match) throws DepoException {
        return getObjMapStrategy().findDependencies(entity, match);
    }

    public Collection propertyValueRegexQuery(Collection clses, Property property, String regex, boolean ignorecase)
        throws DepoException {
        return getObjMapStrategy().propertyValueRegexQuery(clses, property, regex, ignorecase);
    }

    public void createProjectDocumentView(Collection<InstanceRef> resources, ProjectDocumentOptions options,
                                          Element element) throws DepoException {
        getObjMapStrategy().createProjectDocumentView(resources, options, element);
    }

    public void createProjectDocumentView(InstanceRef target, ProjectDocumentOptions options, Element element) throws DepoException {
        getObjMapStrategy().createProjectDocumentView(target, options, element);
    }

    /**
     * Write the DOM for the dataview of all the targets to the element
     *
     * @param targets the target instance refs
     * @param element the DOM element to write to
     */
    public void createDataViewElements(Collection targets, Element element) throws DepoException {
        getObjMapStrategy().createDataViewElements(targets, element);
    }

    /**
     * Look up the entity atttribute values
     * @param instance  the target instance ref
     * @return Map of attribute values. Key of each element will return a {@link java.util.List} of {@link String} values
     * @throws DepoException
     */
    public java.util.Map<String, java.util.List<String>> lookupEntityAttributes(InstanceRef instance) throws DepoException {
        return getObjMapStrategy().lookupEntityAttributes(instance);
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
        getObjMapStrategy().createDataView(target, prox, dir, element);
    }

    public void importObjects(Model mod, boolean replace) {
        getObjMapStrategy().importObjects(mod, replace);
    }

    public String getSettingValue(InstanceRef inst, boolean decrypt) throws DepoException {
        return getObjMapStrategy().getSettingValue(inst, decrypt);
    }

    public void importObjects(Model mod, boolean replace, ImportEntityListener listener) {
        getObjMapStrategy().importObjects(mod, replace, listener);
    }

    public Instance createInstance(String name, ClsRef cls) throws DepoException {
        return getObjMapStrategy().createInstance(name, cls);
    }

    public void deleteInstance(InstanceRef instance) throws DepoException {
        getObjMapStrategy().deleteInstance(instance);
    }

    public String getDocumentation(InstanceRef instance) {
        return getObjMapStrategy().getDocumentation(instance);
    }

    /**
     * Given a property which is a literal, return the value.
     *
     * @param instance
     * @param property
     *
     * @return
     */
    public synchronized String getLiteralPropertyValue(final InstanceRef instance,
                                                       final com.hp.hpl.jena.rdf.model.Property property) {
        return getObjMapStrategy().getLiteralPropertyValue(instance, property);
    }

    public Instance getInstance(InstanceRef mapref) throws DepoException {
        return getObjMapStrategy().getInstance(mapref);
    }

    public InstanceRep getInstanceRep(InstanceRef mapref) throws DepoException {
        return getObjMapStrategy().getInstanceRep(mapref);
    }

    public InstanceRep getInstanceRep(String name, String type) throws DepoException {
        return getObjMapStrategy().getInstanceRep(name, type);
    }

    /**
     * Returns an instance matching its name and class
     *
     * @param name the resourceName
     * @param type the resourceType Cls
     *
     * @return
     *
     * @throws DepoException Throws errorcode MAP_RESOURCE_QUERY_ERROR if no match or multiple matches found.
     */
    public Instance getInstance(final String name, final ClsRef type) throws DepoException {
        return getObjMapStrategy().getInstance(name, type);
    }

    public Collection getInstances(ContextPath cpath) throws DepoException {
        return getObjMapStrategy().getInstances(cpath);
    }

    public Collection getInstances(String targetClass, String instanceName) throws DepoException {
        return getObjMapStrategy().getInstances(targetClass, instanceName);
    }

    public String getLocalName(InstanceRef instance) {
        return getObjMapStrategy().getLocalName(instance);
    }

    public String getName(InstanceRef instance) {
        return getObjMapStrategy().getName(instance);
    }

    public Collection getObjects(InstanceRef instance, PropertyRef property) throws DepoException {
        return getObjMapStrategy().getObjects(instance, property);
    }

    public Cls getOrder(InstanceRef instance) throws DepoException {
        return getObjMapStrategy().getOrder(instance);
    }

    public Collection getProperties(InstanceRef instance) {
        return getObjMapStrategy().getProperties(instance);
    }

    public Collection getReferers(InstanceRef instance) {
        return getObjMapStrategy().getReferers(instance);
    }

    public Collection getReferers(InstanceRef instance, PropertyRef property) throws DepoException {
        return getObjMapStrategy().getReferers(instance, property);
    }

    public Collection getResources(InstanceRef instance) {
        return getObjMapStrategy().getResources(instance);
    }

    public Cls getType(InstanceRef instance) throws DepoException {
        Cls instType = getObjMapStrategy().getType(instance);
        return getClsMapStrategy().getCls(instType.getMaprefUri());
    }

    public boolean hasType(ClsRef type) {
        return getObjMapStrategy().hasType(type);
    }

    public String getName(ClsRef cls) {
        return getClsMapStrategy().getName(cls);
    }

    public ClsRevision getRevisionCls(Revis revis) throws DepoException {
        return getClsMapStrategy().getRevisionCls(revis);
    }

    public boolean instancesExistWithResourceProperty(String propUri, String uri) throws DepoException {
        return getObjMapStrategy().instancesExistWithResourceProperty(propUri, uri);
    }

    public Collection instancesWithResourceProperty(String propUri, String uri) throws DepoException {
        return getObjMapStrategy().instancesWithResourceProperty(propUri, uri);
    }

    public boolean instancesExistWithResourceProperty(Property p, Resource r) throws DepoException {
        return getObjMapStrategy().instancesExistWithResourceProperty(p, r);
    }

    public Collection instancesForQuery(QueryBuilder query, String key) throws DepoException {
        return getObjMapStrategy().instancesForQuery(query, key);
    }

    public Collection queryObjects(QueryBuilder query) throws DepoException {
        return getObjMapStrategy().queryObjects(query);
    }

    public Collection searchForReplacementResources(String typeName, int proximity, String targetUri)
        throws DepoException {
        return getObjMapStrategy().searchForReplacementResources(typeName, proximity, targetUri);
    }

    public Collection searchResourcesToBeReplaced(String typeName, Collection replacementResourceNames, int proximity)
        throws DepoException {
        return getObjMapStrategy().searchResourcesToBeReplaced(typeName, replacementResourceNames, proximity);
    }

    public Collection searchResourcesToBeReplaced(String typeName,
                                                  Collection replacementResourceNames,
                                                  int proximity,
                                                  String targetUri) throws DepoException {

        return getObjMapStrategy().searchResourcesToBeReplaced(typeName,
                                                               replacementResourceNames,
                                                               proximity,
                                                               targetUri);
    }

    public boolean performChanges(Collection changes,
                                  boolean failFast,
                                  boolean abortOnFail,
                                  ProgressListener listener) throws DepoException {
        return getObjMapStrategy().performChanges(changes, failFast, abortOnFail, listener);
    }

    public boolean performChange(ModelChange change, ProgressListener listener) throws DepoException {
        return getObjMapStrategy().performChange(change, listener);
    }

    public Collection instancesWithResourceProperty(com.hp.hpl.jena.rdf.model.Property p, Resource r)
        throws DepoException {
        return getObjMapStrategy().instancesWithResourceProperty(p, r);
    }

    public boolean instanceExists(InstanceRef maprefUri) throws DepoException {
        return getObjMapStrategy().instanceExists(maprefUri);
    }

    public Collection instancesForAuthor(String regex) {
        return getObjMapStrategy().instancesForAuthor(regex);
    }

    /**
     * Get a list of referrer URIs that are suggested referrer matches for the instance
     *
     * @param instance the instance ref
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getSuggestedReferrers(InstanceRef instance) throws DepoException {
        return getObjMapStrategy().getSuggestedReferrers(instance);
    }

    /**
     * Get a list of referrer URIs that are suggested referrer matches for the instance
     *
     * @param instance     the instance ref
     * @param possibleUris a collection of URIs to match against
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getSuggestedReferrers(InstanceRef instance, Collection possibleUris) throws DepoException {
        return getObjMapStrategy().getSuggestedReferrers(instance, possibleUris);
    }

    /**
     * Get a list of resource URIs that are suggested resource matches for the instance
     *
     * @param instance the instance ref
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getSuggestedResources(InstanceRef instance) throws DepoException {
        return getObjMapStrategy().getSuggestedResources(instance);
    }

    /**
     * Return all Instances that match given type name for the regular expression.
     */
    public Collection instancesForType(String regex) {
        return getObjMapStrategy().instancesForType(regex);
    }

    public Collection propertyValueRegexQuery(String regex) {
        return getObjMapStrategy().propertyValueRegexQuery(regex);
    }

    public Collection propertyValueRegexQuery(PropertyRef property, String regex) {
        return getObjMapStrategy().propertyValueRegexQuery(property, regex);
    }

    public Collection propertyValueRegexQuery(ClsRef cls, PropertyRef property, String regex) throws DepoException {
        return getObjMapStrategy().propertyValueRegexQuery(cls, property, regex);
    }

    public void setDocumentation(InstanceRef instance, String doc) throws DepoException {
        getObjMapStrategy().setDocumentation(instance, doc);
    }

    public void setName(InstanceRef instance, String name) throws DepoException {
        getObjMapStrategy().setName(instance, name);
    }

    public void setProperty(InstanceRef instance, PropertyRef property, String literal)
        throws DepoException {
        getObjMapStrategy().setProperty(instance, property, literal);
    }

    public void setProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property property, String literal)
        throws DepoException {
        getObjMapStrategy().setProperty(instance, property, literal);
    }

    public void setProperty(InstanceRef instance, PropertyRef property, MapRef resource)
        throws DepoException {
        getObjMapStrategy().setProperty(instance, property, resource);
    }

    public void setSettingValue(InstanceRef inst, String value) throws DepoException {
        getObjMapStrategy().setSettingValue(inst, value);
    }

    public void setProperty(InstanceRef instance, com.hp.hpl.jena.rdf.model.Property property, MapRef resource)
        throws DepoException {
        getObjMapStrategy().setProperty(instance, property, resource);
    }

    public void setResources(InstanceRef instance, PropertyRef property, Collection resources)
        throws DepoException {
        getObjMapStrategy().setResources(instance, property, resources);
    }

    public void addResources(InstanceRef instance, Collection resources, boolean merge)
        throws DepoException {
        getObjMapStrategy().addResources(instance, resources, merge);
    }

    public void removeResources(InstanceRef instance, Collection resources)
        throws DepoException {
        getObjMapStrategy().removeResources(instance, resources);
    }

    public void setType(InstanceRef instance, ClsRef type) throws DepoException {
        getObjMapStrategy().setType(instance, type);
    }

    public int getDirectInstanceCount(ClsRef cls) {
        return getObjMapStrategy().getDirectInstanceCount(cls);
    }

    public Collection getDirectInstances(ClsRef cls) throws DepoException {
        return getObjMapStrategy().getDirectInstances(cls);
    }

    /**
     * Return a collection of InstanceRefs for all instances of the Types represented by ClsRefs stored in the clses
     * collection.
     */
    public Collection getDirectInstances(Collection clses) {
        return getObjMapStrategy().getDirectInstances(clses);
    }

    public boolean isInstanceNameUsed(String name, ClsRef cls) throws DepoException {
        return getObjMapStrategy().isInstanceNameUsed(name, cls);
    }

    public int getInstanceCount(ClsRef cls) throws DepoException {
        return getObjMapStrategy().getInstanceCount(cls);
    }


    public String getResourceProperty(InstanceRef instance, String propUri) {
        return getObjMapStrategy().getResourceProperty(instance, propUri);
    }

    public Collection getResourcesProperty(InstanceRef instance, String propUri) {
        return getObjMapStrategy().getResourcesProperty(instance, propUri);
    }

    /**
     * Return the Boolean value of a property, or null.
     *
     * @param instance instance ref
     * @param propUri  URI of the property
     *
     * @return Boolean or null if the property does not exist
     */
    public Boolean getBooleanProperty(InstanceRef instance, String propUri) {
        return getObjMapStrategy().getBooleanProperty(instance, propUri);
    }

    public String getStringProperty(InstanceRef instance, String propUri) {
        return getObjMapStrategy().getStringProperty(instance, propUri);
    }

    public Collection getInstances(ClsRef cls) throws DepoException {
        return getInstances(cls, null);
    }

    /**
     * Get all instances of the given class and its subclasses.  apply any filters to as necessary
     * @param cls class
     * @param filters filters
     * @return collection of Instances
     * @throws DepoException
     */
    public Collection getInstances(ClsRef cls, Collection filters) throws DepoException {
        ClsMapStrategy schema = getClsMapStrategy();
        ObjMapStrategy instances = getObjMapStrategy();
        Collection subclasses = schema.getSubClsList(cls);
        logger.debug("getSubClsList returned: " + subclasses.size() + " types");
        subclasses.add(Utility.clsMapRef(cls.getName(), getTypeURI(cls.getName())));
        logger.debug("added " + cls.getName() + ": now has returned: " + subclasses.size() + " types");
        return instances.getDirectInstances(subclasses,filters);
    }

    public Collection getReferers(InstanceRef instance, Collection filters) {
        return getObjMapStrategy().getReferers(instance, filters);
    }

    public Collection getResources(InstanceRef instance, Collection filters) {
        return getObjMapStrategy().getResources(instance, filters);
    }

    public void setEncryptedValue(InstanceRef inst, Property prop, String value) throws DepoException {
        getObjMapStrategy().setEncryptedValue(inst, prop, value);
    }

    public String getStringProperty(InstanceRef instance, String propUri, boolean decrypt) throws DepoException {
        return getObjMapStrategy().getStringProperty(instance, propUri, decrypt);
    }

    public void setDocumentation(ClsRef cls, String doc) throws DepoException {
        getClsMapStrategy().setDocumentation(cls, doc);
    }

    public void setVersionHistoryLocked(InstanceRef instance, boolean locked) throws DepoException {
        getObjMapStrategy().setVersionHistoryLocked(instance, locked);
    }

    public boolean isVersionHistoryLocked(InstanceRef instance) throws DepoException {
        return getObjMapStrategy().isVersionHistoryLocked(instance);
    }

    public InstanceRevision getRevisionInstance(Revis revis) throws DepoException {
        return getObjMapStrategy().getRevisionInstance(revis);
    }

    /**
     * Create a duplicate object with a different name
     *
     * @param instance the object to duplicate
     * @param name     the name of the new object
     */
    public Instance copyInstance(InstanceRef instance, String name) throws DepoException {
        return getObjMapStrategy().copyInstance(instance, name, false);
    }

    /**
     * Create a duplicate object with a different name
     *
     * @param instance the object to duplicate
     * @param name     the name of the new object
     */
    public Instance copyInstance(InstanceRef instance, String name, boolean copyReferers) throws DepoException {
        return getObjMapStrategy().copyInstance(instance, name, copyReferers);
    }


    /**
     * Create a duplicate object with a different name
     *
     * @param instance the object to duplicate
     * @param name     the name of the new object
     */
    public Instance copyInstance(InstanceRef instance, String name, boolean copyReferers, boolean copyResources)
        throws DepoException {
        return getObjMapStrategy().copyInstance(instance, name, copyReferers, copyResources);
    }

    /**
     * Add a single new tag to the instance, creating the tag if it does not exist, for the given property
     *
     * @param instance the instance ref
     * @param prop     the Property to set for the instance (e.g.: resources_tag)
     * @param tagname  tag name
     * @param desc     tag description
     */
    public void addTag(InstanceRef instance, Property prop, String tagname, String desc) {
        getObjMapStrategy().addTag(instance, prop, tagname, desc);
    }

    /**
     * Get a list of all current tags.
     *
     * @return a Map from tagname to description
     */
    public java.util.Map listTags() {
        return getObjMapStrategy().listTags();
    }

    /**
     * Set the property for the instance to all the given strings.
     *
     * @param instance
     * @param prop
     * @param strings
     */
    public void setStringsProperty(InstanceRef instance, Property prop, Collection strings) {
        getObjMapStrategy().setStringsProperty(instance, prop, strings);
    }

    /**
     * Adds a new Reference to Instance
     *
     * @param reference
     * @param instance
     */
    public Reference addReference(final ReferenceDesc reference, final InstanceRef instance) throws DepoException {
        return getObjMapStrategy().addReference(reference, instance);
    }

    /**
     * Updates an existing Reference to Instance
     *
     * @param reference
     */
    public void updateReference(final Reference reference) throws DepoException {
        getObjMapStrategy().updateReference(reference);
    }

    /**
     * Get's the specified reference
     *
     * @param reference
     *
     * @return
     *
     * @throws DepoException
     */
    public Reference getReference(final ReferenceRef reference) throws DepoException {
        return getObjMapStrategy().getReference(reference);
    }

    /**
     * Get a collection of strings referenced by a property
     *
     * @param instance the instannce ref
     * @param propUri  the property URI
     *
     * @return a Collection of strings.
     */
    public Collection getStringsProperty(InstanceRef instance, String propUri) {
        return getObjMapStrategy().getStringsProperty(instance, propUri);
    }

    /**
     * Get a collection of strings referenced by a property
     *
     * @param instance the instannce ref
     * @param prop     the property
     *
     * @return a Collection of strings.
     */
    public Collection getStringsProperty(InstanceRef instance, Property prop) {
        return getObjMapStrategy().getStringsProperty(instance, prop);
    }

    /**
     * Remove a Pattern.
     *
     * @param patternName name of the pattern that is installed.
     *
     * @throws org.opendepo.depo.DepoException
     *
     * @throws org.opendepo.services.metadata.WorkbenchPluginException
     *
     * @throws org.opendepo.services.mbuilder.MbuilderException
     *
     */
    public void removePattern(String patternName) throws DepoException, WorkbenchPluginException, MbuilderException {
        getObjMapStrategy().removePattern(patternName);
    }

    /**
     * List the installed Patterns.
     *
     * @return Collection of {@link Pattern} instances.
     */
    public Pattern getInstalledPattern(String patternName) {
        return getObjMapStrategy().getInstalledPattern(patternName);
    }

    /**
     * Returns a collection of Reference objects given an instance.
     *
     * @param reference The object with the references.
     *
     * @return a Collection of Reference objects
     *
     * @throws DepoException
     */
    public Collection getReferences(final InstanceRef reference) throws DepoException {
        return getObjMapStrategy().getReferences(reference);
    }

    /**
     * Deletes an existing Reference to Instance
     *
     * @param reference
     */
    public void deleteReference(final ReferenceRef reference) throws DepoException {
        getObjMapStrategy().deleteReference(reference);
    }

    /**
     * Return true if a pattern with the given name is installed.
     *
     * @param patternName
     *
     * @return
     */
    public boolean isPatternInstalled(String patternName) {
        return getObjMapStrategy().isPatternInstalled(patternName);
    }

    /**
     * List the installed Patterns.
     *
     * @return Collection of {@link Pattern} instances.
     */
    public Collection listInstalledPatterns() {
        return getObjMapStrategy().listInstalledPatterns();
    }

    /**
     * List the URIs of instances which match the view constraints
     *
     * @param targetUri        target to start with
     * @param prox             proximity to traverse
     * @param direction        "internal" or "external"
     * @param excludedOrderUri URI of an order to exclude. Any instances with this order are skipped.
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getViewInstances(String targetUri, int prox, String direction, String excludedOrderUri)
        throws DepoException {
        return getObjMapStrategy().getViewInstances(targetUri, prox, direction, excludedOrderUri);
    }

    /**
     * Install a pattern defined in a model.
     *
     * @param patt
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public void installPattern(Model patt) throws DepoException {
        getObjMapStrategy().installPattern(patt);
    }

    /**
     * Get the set of URIs for resources which are objects of the given property, for all the uris as subjects
     *
     * @param uris instance URIs
     * @param prop
     *
     * @return
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getResourceProperties(Collection uris, Property prop) throws DepoException {
        return getObjMapStrategy().getResourceProperties(uris, prop);
    }

    /**
     * Get a model containing the statements for all instances listed
     *
     * @param uris  URIs of instances
     * @param input the model to add statements to
     *
     * @return the input model
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Model getInstanceModel(Collection uris, Model input) throws DepoException {
        return getObjMapStrategy().getInstanceModel(uris, input);
    }

    /**
     * Get a model containing the statements for the given resource
     *
     * @param instance the instance
     * @param input    the model to add statements to
     *
     * @return the model
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Model getInstanceModel(InstanceRef instance, Model input) throws DepoException {
        return getObjMapStrategy().getInstanceModel(instance, input);
    }

    /**
     * Remove a single new tag to the instance, for the given property
     *
     * @param instance the instance ref
     * @param prop     the tag Property for the instance (e.g.: resources_tag)
     * @param tagname  tag name
     */
    public void removeTag(InstanceRef instance, Property prop, String tagname) {
        getObjMapStrategy().removeTag(instance, prop, tagname);
    }

    /**
     * Remove a set of tags from the instance, for the given property
     *
     * @param instance the instance ref
     * @param prop     the tag Property for the instance (e.g.: resources_tag)
     * @param tags     tags to remove
     */
    public void removeTags(InstanceRef instance, Property prop, Collection tags) {
        getObjMapStrategy().removeTags(instance, prop, tags);
    }

    /**
     * Add a set of tags to the instance, creating them if it does not exist, for the given property
     *
     * @param instance the instance ref
     * @param prop     the Property to set for the instance (e.g.: resources_tag)
     * @param tags     map from tagname to description
     */
    public void addTags(InstanceRef instance, Property prop, java.util.Map tags) {
        getObjMapStrategy().addTags(instance, prop, tags);
    }

    /**
     * Get the URIs of all classes in the hierarchy for the given instances
     *
     * @param uris URIs of objects
     *
     * @return URIs of classes
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getClassesForInstances(Collection uris) throws DepoException {
        return getObjMapStrategy().getClassesForInstances(uris);
    }

    /**
     * List the URIs of instances which match the view constraints
     *
     * @param targetUri target to start with
     * @param prox      proximity to traverse
     * @param direction "internal" or "external"
     *
     * @return Collection of String
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection getViewInstances(String targetUri, int prox, String direction) throws DepoException {
        return getObjMapStrategy().getViewInstances(targetUri, prox, direction);
    }

    /**
     * Checks to see if Reference exists in Model
     *
     * @param reference
     */
    public boolean referenceExists(final ReferenceRef reference) throws DepoException {
        return getObjMapStrategy().referenceExists(reference);
    }
}
