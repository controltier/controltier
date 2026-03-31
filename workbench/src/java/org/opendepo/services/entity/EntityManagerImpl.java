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
 * EntityManagerImpl.java
 * 
 * User: greg
 * Created: Feb 27, 2004 11:50:19 AM
 * $Id: EntityManagerImpl.java 9839 2010-03-26 23:12:51Z ahonor $
 */
package org.opendepo.services.entity;


import com.hp.hpl.jena.vocabulary.RDFS;
import com.hp.hpl.jena.rdf.model.ResourceFactory;
import com.networkgps.itnav.instances.*;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.mbuilder.MbuilderPlugin;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.mbuilder.MbuilderException;

import java.util.*;
import java.util.List;
import java.net.URI;
import java.net.URISyntaxException;


/**
 * EntityManagerImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9839 $
 */
class EntityManagerImpl implements EntityManager {
    static Logger logger = Logger.getLogger(EntityManagerImpl.class);
    ExtMap knowledgeMap;

    public void store(final PropertyEntity prop) throws EntityManagerException {
        getKnowledgeMap().beginWriteType();
        boolean commit = false;
        try {
            logger.debug("store(): maprefUri: " + prop.getMaprefUri());
            final Property property = getKnowledgeMap().getProp(prop.getMaprefUri());

            final Cls domain = getKnowledgeMap().getCls(getKnowledgeMap().getTypeURI(prop.getDomainCls()));

            //set the allowed classes
            final String[] selected = prop.getSelectedAllowedClasses();
            final Collection classesToSave = new ArrayList();
            final Set seenNames = new HashSet();
            if (null != selected && selected.length > 0) {
                for (int i = 0; i < selected.length; i++) {
                    final String resMaprefUri = (String) selected[i];
                    final ClsRef cls = getKnowledgeMap().getCls(resMaprefUri);
                    classesToSave.add(cls);
                    logger.debug("added allowed cls: " + cls.getName());
                    seenNames.add(cls.getName());
                }
            }
            if(null!=prop.getSelectedAllowedClassesNames() && prop.getSelectedAllowedClassesNames().size() > 0){
                for (Iterator i = prop.getSelectedAllowedClassesNames().iterator(); i.hasNext();) {
                    String name = (String) i.next();
                    classesToSave.add(Utility.clsRef(name));
                    seenNames.add(name);
                }
            }
            property.setAllowedClses(domain, classesToSave);
            logger.debug("saved " + classesToSave.size() + " allowed classes");

            //set the singleton allowed classes.  filter out any that are not in the
            // allowed classes
            final java.util.Map m = prop.getIsaSingletonAllowedClassesMap();
            logger.debug("list singleton allowed: " + m);
            final Collection singletonClasses = new ArrayList();
            if (null != m && m.size() > 0) {
                for (Iterator i = m.keySet().iterator(); i.hasNext();) {
                    final String key = (String) i.next();
                    logger.debug("allowed key: " + key);
                    if (seenNames.contains(key)) {
                        singletonClasses.add(Utility.clsRef(key));
                    }
                }

            }

            logger.debug("setting singletonAllowed: " + singletonClasses);
            property.setSingletonAllowedClses(domain, singletonClasses);

            //allowedParents
            final String[] pSelected = prop.getSelectedAllowedParents();
            final Collection parentsToSave = new ArrayList();
            if (null != pSelected && pSelected.length > 0) {
                for (int i = 0; i < pSelected.length; i++) {
                    final String pMaprefUri = pSelected[i];
                    final Cls cls = getKnowledgeMap().getCls(pMaprefUri);
                    parentsToSave.add(cls);
                    logger.debug("added allowed parent: " + cls.getName());
                }
            }
            if (null != prop.getSelectedAllowedParentsNames() && prop.getSelectedAllowedParentsNames().size() > 0) {
                for (Iterator i = prop.getSelectedAllowedParentsNames().iterator(); i.hasNext();) {
                    String clsName = (String) i.next();
                    final Cls cls = getKnowledgeMap().getCls(getKnowledgeMap().getTypeURI(clsName));

                    parentsToSave.add(cls);
                }
            }
            property.setAllowedParents(domain, parentsToSave);
            logger.debug("saved " + parentsToSave.size() + " allowed parents");

            //allowedValues
            final List av = new Vector();
            String[] allowedValues = prop.getAllowedValues();
            av.addAll(Arrays.asList(allowedValues));
            final String newAllowedValue = prop.getNewAllowedValue();
            if (null != newAllowedValue && !newAllowedValue.equals("")) {
                // add it to the allowedValues array
                av.add(newAllowedValue);
            }
            allowedValues = (String[]) av.toArray(new String[av.size()]);
            property.setAllowedValues(domain, allowedValues);

            property.setEnforceConstrainedValues(domain, prop.isEnforceConstrainedValues());

            final PropertyRange range = property.getRange();

            String[] defaultValues = prop.getDefaultValues();
            if (range.isLiteralRange()) {
                //if all allowedValues were removed, also remove the default values
                final List defVals = new ArrayList();
                for (int i = 0; i < defaultValues.length; i++) {
                    if (av.contains(defaultValues[i])) {
                        defVals.add(defaultValues[i]);
                    }
                }
                defaultValues = (String[]) defVals.toArray(new String[defVals.size()]);
            } else if (range.isClsRange()) {
                final HashMap hm = prop.getSingletonDefaultValueMap();
                final Set set = new HashSet();
                set.addAll(Arrays.asList(defaultValues));
                for (Iterator i = hm.values().iterator(); i.hasNext();) {
                    final String uri = (String) i.next();

                    if (!"".equals(uri) && !set.contains(uri)) {
                        set.add(uri);
                    }
                }
                defaultValues = (String[]) set.toArray(new String[set.size()]);
            }
            property.setDefaultValues(domain, defaultValues);

            commit = true;
        } catch (DepoException e) {
            throw new EntityManagerException("Failed storing Property: " + e.getMessage(),e);
        } finally {
            getKnowledgeMap().endWriteType(commit);
        }

    }

    /**
     * Store the changes to a class
     *
     * @param res a class entity
     *
     * @throws EntityManagerException
     */
    public void store(final ClassEntity res) throws EntityManagerException {
        final String resourceTypeName = res.getResourceType();
        getKnowledgeMap().beginWriteType();
        boolean commit = false;
        try {
            final String clsUri = getKnowledgeMap().getTypeURI(resourceTypeName);
            final boolean exists = getKnowledgeMap().clsExists(clsUri);
            if (!exists) {
                throw new EntityManagerException(
                    "Cannot store class changes because the class doesn't exist: " + resourceTypeName);
            }
            final Cls theCls = getKnowledgeMap().getCls(clsUri);

            //change comment if necessary
            final String desc = theCls.getComment();
            if (!desc.equals(res.getDescription().trim())) {
                getKnowledgeMap().setDocumentation(theCls, res.getDescription().trim());
            }

            //change abstract if necessary
            if (!(theCls.isAbstract() == res.getIsAbstract())) {
                getKnowledgeMap().setAbstract(theCls, res.getIsAbstract());
            }

            //change instance name if necessary
            if (!(theCls.isUniqueInstanceNames() == res.getIsUniqueInstanceNames())) {
                getKnowledgeMap().setUniqueInstanceNames(theCls, res.getIsUniqueInstanceNames());
            }


            commit = true;
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Failed creating type, '" + resourceTypeName + "': " + e.getMessage(),
                                             e);
        } finally {
            getKnowledgeMap().endWriteType(commit);
        }
    }

    public ClsRef create(final ClassEntity res) throws EntityManagerException {
        logger.debug("create(ClassEntity: " + res.getResourceType() + ")");
        final String resourceTypeName = res.getResourceType();
        getKnowledgeMap().beginWriteType();
        boolean commit = false;
        try {
            final String clsUri = getKnowledgeMap().getTypeURI(resourceTypeName);
            final boolean exists = getKnowledgeMap().clsExists(clsUri);
            if (exists) {
                throw new EntityManagerException("Cannot create class because it already exists: " + resourceTypeName);
            }
            final String parentUri = getKnowledgeMap().getTypeURI(res.getResourceSupertype());
            final Cls parentCls = getKnowledgeMap().getCls(parentUri);

            final ClsDesc clsd = new ClsDescImpl(resourceTypeName,
                                           parentCls.getOrderName(),
                                           parentCls.getName(),
                                           res.getComment(),
                                           res.getIsUniqueInstanceNames(),
                                           res.getIsAbstract());

            Cls created = getKnowledgeMap().createCls(clsd, parentCls, res.getDescription());

            //add the allowedValues and defaultValue restrictions to properties
            if(res.getInputDefaults().size()>0){
                for (Iterator keys = res.getInputDefaults().keySet().iterator(); keys.hasNext();) {
                    String key = (String) keys.next();
                    String value = (String) res.getInputDefaults().get(key);
                    logger.debug("input default key: " + key + ", value: " + value);
                    if(null==value || "".equals(value)){
                        continue;
                    }
                    PropertyRef ref;
                    String uri = (String) PropertyNameConstants.getPropertyNamesMap().get(key);
                    logger.debug("input default uri: "+uri);
                    if(null==uri){
                        logger.warn("create(ClassEntity): unrecognized defaults value property name key: " + key);
                        continue;
                    }
                    com.hp.hpl.jena.rdf.model.Property prop = ResourceFactory.createProperty(uri);

                    ref = Utility.propertyRef(prop);
                    getKnowledgeMap().setAllowedValues(ref, created, new String[]{value});
                    getKnowledgeMap().setDefaultValues(ref, created, new String[]{value});
                    if(res.getInputEnforcedDefaults().get(key)!=null){
                        getKnowledgeMap().setEnforceConstrainedValues(ref, created, true);
                    }
                    logger.debug("create(ClassEntity): set default value for property: " + ref.getMaprefUri());

                }
            }else{
                logger.warn("no input defaults");
            }

            commit = true;
            return Utility.clsRef(resourceTypeName);
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Failed creating type, '" + resourceTypeName + "': " + e.getMessage(),
                                             e);
        } finally {
            getKnowledgeMap().endWriteType(commit);
        }
    }

    /**
     * create an instance
     *
     * @param knowledgeMap an ExtMap
     */
    EntityManagerImpl(final ExtMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    ExtMap getKnowledgeMap() {
        return knowledgeMap;
    }


    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public void store(final ResourceEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final Instance insta = getKnowledgeMap().getInstance(res);
            final ClsRef cls = Utility.clsRef(insta.getResourceType());

            if(null!=res.getResourceName()){
                final String name = res.getResourceName().trim();
                if (!"".equals(name) && !name.equals(insta.getName())) {
                    if (getKnowledgeMap().isUniqueInstanceNames(cls)
                        && getKnowledgeMap().isInstanceNameUsed(name, cls)) {
                        //TODO: handle renaming of objects when the type has isUniqueInstanceNames==true
                        throw new EntityManagerException(
                            "An instance of Type " + cls.getName() + " with the name '" + name + "' already exists.");
                    } else {
                        insta.setProperty(Utility.propertyRef(RDFS.label.getURI(), "label"), name);
                    }
                }
            }
            if(null!=res.getDescription()){
                final String doc = res.getDescription().trim();
                if (!doc.equals(insta.getDocumentation())) {
                    insta.setProperty(Utility.propertyRef(RDFS.comment.getURI(), "comment"), doc);
                }
            }
            if (null!=res.getReferrerTags()) {
                insta.setReferrerTags(Arrays.asList(res.getReferrerTags()));
            }else{
                insta.setReferrerTags(null);
            }
            if (null != res.getNewReferrerTagName() && !"".equals(res.getNewReferrerTagName().trim())) {
                logger.debug(
                    "storing resourceEntity new referrer tag: " + res.getNewReferrerTagName() + ", desc: "
                    + res.getNewReferrerTagDescription());
                insta.addReferrerTag(res.getNewReferrerTagName(), res.getNewReferrerTagDescription());
            }

            commit = true;

        } catch (DepoException e) {
            throw new EntityManagerException("Failed creating ResourceEntity: "
                                             + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    public InstanceRef create(final ResourceEntity res) throws EntityManagerException {
        logger.debug("create(ResourceEntity: " + res + ")");
        final String resourceType = res.getResourceType();
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final ClsRef cls = Utility.clsRef(resourceType);
            final Instance insta = getKnowledgeMap().createInstance(res.getResourceName(), cls);
            final String desc = (null == res.getDescription()) ? null : res.getDescription().trim();
            insta.setProperty(RDFS.comment, notNull(desc));

            insta.setReferrerTags(null == res.getReferrerTags() ? null : Arrays.asList(res.getReferrerTags()));
            if (null != res.getNewReferrerTagName() && !"".equals(res.getNewReferrerTagName().trim())) {
                insta.addReferrerTag(res.getNewReferrerTagName(), res.getNewReferrerTagDescription());
            }
            commit = true;
            return insta;
        } catch (DepoException e) {
            throw new EntityManagerException("Failed creating ResourceEntity: "
                                             + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    public void delete(final ResourceEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            getKnowledgeMap().deleteInstance(res);
            commit = true;
        } catch (DepoException exc) {
            logger.debug("Error: delete: " + exc.getMessage(), exc);
            throw new EntityManagerException("Error: delete: " + exc.getMessage(), exc);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Deletes an AssemblyEntity object. Also removes any Reference objects it may have.
     *
     * @param res
     *
     * @throws EntityManagerException
     */
    public void delete(final AssemblyEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            getKnowledgeMap().deleteInstance(res);
            /**
             * Remove any Reference objects
             */
            final Collection refs = res.getReferences();
            for (Iterator iter = refs.iterator(); iter.hasNext();) {
                final Reference ref = (Reference) iter.next();
                getKnowledgeMap().deleteReference(ref);
            }
            commit = true;
        } catch (DepoException exc) {
            logger.debug("Error: delete: " + exc.getMessage(), exc);
            throw new EntityManagerException("Error: delete: " + exc.getMessage(), exc);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Create a new class based on the class entity
     *
     * @param res a class entity
     *
     * @throws EntityManagerException
     */
    public void delete(final ClassEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            getKnowledgeMap().deleteCls(Utility.clsRef(res.getResourceType()));
            commit = true;
        } catch (DepoException exc) {
            logger.debug("Error: delete: " + exc.getMessage(), exc);
            throw new EntityManagerException("Error: delete: " + exc.getMessage(), exc);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public void store(final AssemblyEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            store((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(res);

            final String[] resources = res.getSelectedResources();
            final Collection resourcesToSave = new ArrayList();
            final Set uris = new HashSet();
            if (null != resources && resources.length > 0) {
                for (int i = 0; i < resources.length; i++) {
                    final String resMaprefUri = resources[i];
                    if (null == resMaprefUri || "".equals(resMaprefUri.trim())) {
                        continue;
                    }
                    final InstanceRef resInst = Utility.instanceRef(resMaprefUri);
                    resourcesToSave.add(resInst);
                    uris.add(resMaprefUri);
                    logger.debug("added Assembly resource: " + resInst.getMaprefUri());
                }
            }
            logger.debug("store selected singleton instances: " + res.getSelectedSingletonInstanceMap().size());
            for (Iterator i = res.getSelectedSingletonInstanceMap().values().iterator(); i.hasNext();) {
                final String uri = (String) i.next();
                if (null == uri || "".equals(uri.trim())) {
                    continue;
                }
                if (!uris.contains(uri)) {
                    final InstanceRef resInst = Utility.instanceRef(uri);
                    resourcesToSave.add(resInst);
                }
            }
            logger.debug("isIncludeExistingResources: " + res.isIncludeExistingResources());
            if(res.isIncludeExistingResources()) {
                Collection existing = inst.getResources();
                resourcesToSave.addAll(existing);
            }
            inst.setResources(getKnowledgeMap().getProp(Types.resources.getURI()), resourcesToSave);

            //resource tags

            if(null!=res.getResourceTags()){
                inst.setResourceTags(Arrays.asList(res.getResourceTags()));
            }else{
                inst.setResourceTags(null);
            }
            if (null != res.getNewResourceTagName() && !"".equals(res.getNewResourceTagName().trim())) {
                inst.addResourceTag(res.getNewResourceTagName(), res.getNewResourceTagDescription());
            }
            commit = true;
        } catch (DepoException e) {
            logger.debug("Failed storing Assembly: " + e.getMessage(), e);
            throw new EntityManagerException("Failed storing Assembly: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public InstanceRef create(final AssemblyEntity res) throws EntityManagerException {
        logger.debug("create(AssemblyEntity: " + res + ")");
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final InstanceRef ir = create((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(ir);

            final String[] resources = res.getSelectedResources();
            final Collection resourcesToSave = new ArrayList();
            if (null != resources && resources.length > 0) {
                for (int i = 0; i < resources.length; i++) {
                    final String resMaprefUri = resources[i];
                    final InstanceRef resInst = Utility.instanceRef(resMaprefUri);
                    resourcesToSave.add(resInst);
                    //logger.debug("added Assembly resource: " + resInst.getMaprefUri());
                }
            }

            inst.setResources(getKnowledgeMap().getProp(Types.resources.getURI()), resourcesToSave);

            inst.setResourceTags(null == res.getResourceTags() ? null : Arrays.asList(res.getResourceTags()));
            if (null != res.getNewResourceTagName() && !"".equals(res.getNewResourceTagName().trim())) {
                inst.addResourceTag(res.getNewResourceTagName(), res.getNewResourceTagDescription());
            }
            commit = true;
            return ir;
        } catch (DepoException e) {
            logger.debug("Failed storing Assembly: " + e.getMessage(), e);
            throw new EntityManagerException("Failed storing Assembly: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    public void store(final PackageEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            store((AssemblyEntity) res);
            final ExtMap map = getKnowledgeMap();
            final Instance inst = map.getInstance(res);

            inst.setProperty(Types.package_filename, notNull(res.getPackageFilename()));
            inst.setProperty(Types.package_filetype, notNull(res.getPackageFiletype()));
            inst.setProperty(Types.package_base, notNull(res.getPackageBase()));
            inst.setProperty(Types.package_version, notNull(res.getPackageVersion()));
            inst.setProperty(Types.package_release, notNull(res.getPackageRelease()));
            inst.setProperty(Types.package_arch, notNull(res.getPackageArch()));
            inst.setProperty(Types.package_buildtime, notNull(res.getPackageBuildtime()));
            inst.setProperty(Types.package_vendor, notNull(res.getPackageVendor()));
            inst.setProperty(Types.package_restart, Boolean.toString(res.getPackageRestart()));
            inst.setProperty(Types.package_install_root, notNull(res.getPackageInstallRoot()));
            inst.setProperty(Types.package_repo_url, notNull(res.getPackageRepoURL()));
            inst.setProperty(Types.package_release_tag, notNull(res.getPackageReleaseTag()));
            inst.setProperty(Types.package_install_rank, notNull(res.getPackageInstallRank()));

            logger.debug("Stored package object.");
            commit = true;
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    private static String notNull(String input){
        return null==input?"":input;
    }

    public InstanceRef create(final PackageEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final InstanceRef ir = create((AssemblyEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(ir);

            inst.setProperty(Types.package_filename, notNull(res.getPackageFilename()));
            inst.setProperty(Types.package_filetype, notNull(res.getPackageFiletype()));
            inst.setProperty(Types.package_base, notNull(res.getPackageBase()));
            inst.setProperty(Types.package_version, notNull(res.getPackageVersion()));
            inst.setProperty(Types.package_release, notNull(res.getPackageRelease()));
            inst.setProperty(Types.package_arch, notNull(res.getPackageArch()));
            inst.setProperty(Types.package_buildtime, notNull(res.getPackageBuildtime()));
            inst.setProperty(Types.package_vendor, notNull(res.getPackageVendor()));
            inst.setProperty(Types.package_restart, Boolean.toString(res.getPackageRestart()));
            inst.setProperty(Types.package_install_root, notNull(res.getPackageInstallRoot()));
            inst.setProperty(Types.package_repo_url, notNull(res.getPackageRepoURL()));
            inst.setProperty(Types.package_release_tag, notNull(res.getPackageReleaseTag()));
            inst.setProperty(Types.package_install_rank, notNull(res.getPackageInstallRank()));

            logger.debug("Created package object.");
            commit = true;
            return ir;
        } catch (DepoException e) {
            logger.debug("Error: create: " + e.getMessage(), e);
            throw new EntityManagerException("Error: create: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    public void store(final DeploymentEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            store((AssemblyEntity) res);
            final ExtMap map = getKnowledgeMap();
            final Instance inst = map.getInstance(res);

            inst.setProperty(Types.deployment_basedir, notNull(res.getBasedir()));
            inst.setProperty(Types.deployment_install_root, notNull(res.getInstallRoot()));
            inst.setProperty(Types.deployment_startup_rank, notNull(res.getStartupRank()));
            inst.setProperty(Types.manages_deployments, Boolean.toString(res.getManagesDeployments()));

            /* --BEGIN Modules-- */
            if (Workbench.getPlugin("Modules") != null) {
                if (res.isUpdateControllerModule()) {
                    try {
                        URI uri = new URI(res.getControllerModuleUri());
                    } catch (URISyntaxException e) {
                        throw new EntityManagerException(
                            "Can't set controller URI property, invalid URI: " + res.getControllerModuleUri());
                    }
                    try {
                        ModuleMapStrategy mbuilder = MbuilderPlugin.get().getModuleMapStrategy(getKnowledgeMap());
                        if(!mbuilder.moduleExists(res.getControllerModuleUri())){
                            throw new EntityManagerException("Can't set controller URI property, No Module found with URI: "
                                                             + res.getControllerModuleUri());
                        }
                    } catch (WorkbenchPluginException e) {
                        throw new EntityManagerException(e.getMessage(), e);
                    } catch (MbuilderException e) {
                        throw new EntityManagerException(e.getMessage(), e);
                    }
                    inst.setProperty(Types.controller_module,
                                     Utility.mapRef(res.getControllerModuleUri()));
                }
            }
            /* --END Modules-- */
            logger.debug("Stored deployment object.");
            commit = true;
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }


    public InstanceRef create(final DeploymentEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final InstanceRef ir = create((AssemblyEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(ir);

            inst.setProperty(Types.deployment_basedir, notNull(res.getBasedir()));
            inst.setProperty(Types.deployment_install_root, notNull(res.getInstallRoot()));
            inst.setProperty(Types.deployment_startup_rank, notNull(res.getStartupRank()));
            inst.setProperty(Types.manages_deployments, Boolean.toString(res.getManagesDeployments()));
            if(null!=res.getControllerModuleUri() && !"".equals(res.getControllerModuleUri())){
                try {
                    URI uri = new URI(res.getControllerModuleUri());
                } catch (URISyntaxException e) {
                    throw new EntityManagerException("Can't set controller URI property, invalid URI: "
                                                     + res.getControllerModuleUri());
                }
                try {
                    ModuleMapStrategy mbuilder = MbuilderPlugin.get().getModuleMapStrategy(getKnowledgeMap());
                    if (!mbuilder.moduleExists(res.getControllerModuleUri())) {
                        throw new EntityManagerException("Can't set controller URI property, No Module found with URI: "
                                                         + res.getControllerModuleUri());
                    }
                } catch (WorkbenchPluginException e) {
                    throw new EntityManagerException(e.getMessage(), e);
                } catch (MbuilderException e) {
                    throw new EntityManagerException(e.getMessage(), e);
                }
                inst.setProperty(Types.controller_module, Utility.mapRef(res.getControllerModuleUri()));
            }

            logger.debug("Created deployment object.");
            commit = true;
            return ir;
        } catch (DepoException e) {
            logger.debug("Error: create: " + e.getMessage(), e);
            throw new EntityManagerException("Error: create: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public void store(final NodeEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            store((AssemblyEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(res);

            inst.setProperty(Types.ctl_base, notNull(res.getCtlBase()));
            inst.setProperty(Types.ctl_home, notNull(res.getCtlHome()));
            inst.setProperty(Types.ctl_username, notNull(res.getCtlUsername()));
            if(res.isCtlPasswordSet()){
                if(null!=res.getCtlPassword()){
                    if(!res.getCtlPassword().equals(res.getCtlPasswordVerify())) {
                        throw new EntityManagerException("Passwords do not match");
                    }
                    if(!"".equals(res.getCtlPassword())){
                        inst.setEncryptedProperty(Types.ctl_password, notNull(res.getCtlPassword()));
                    }else{
                        inst.setEncryptedProperty(Types.ctl_password, null);
                    }
                }
            }
            inst.setProperty(Types.os_family, notNull(res.getOsFamily()));
            inst.setProperty(Types.os_name, notNull(res.getOsName()));
            inst.setProperty(Types.os_arch, notNull(res.getOsArch()));
            inst.setProperty(Types.os_version, notNull(res.getOsVersion()));
            inst.setProperty(Types.hostname, notNull(res.getHostname()));
            commit = true;

        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public InstanceRef create(final NodeEntity res) throws EntityManagerException {
        logger.debug("create(NodeEntity: " + res + ")");
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final InstanceRef ir = create((AssemblyEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(ir);

            inst.setProperty(Types.ctl_base, notNull(res.getCtlBase()));
            inst.setProperty(Types.ctl_home, notNull(res.getCtlHome()));
            inst.setProperty(Types.ctl_username, notNull(res.getCtlUsername()));
            if (res.isCtlPasswordSet()) {
                if (null != res.getCtlPassword()) {
                    if (!res.getCtlPassword().equals(res.getCtlPasswordVerify())) {
                        throw new EntityManagerException("Passwords do not match");
                    }
                    if (!"".equals(res.getCtlPassword())) {
                        inst.setEncryptedProperty(Types.ctl_password, notNull(res.getCtlPassword()));
                    }
                }
            }
            inst.setProperty(Types.os_family, notNull(res.getOsFamily()));
            inst.setProperty(Types.os_name, notNull(res.getOsName()));
            inst.setProperty(Types.os_arch, notNull(res.getOsArch()));
            inst.setProperty(Types.os_version, notNull(res.getOsVersion()));
            inst.setProperty(Types.hostname, notNull(res.getHostname()));
            commit = true;
            return ir;
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public void store(final CommandEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            store((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(res);

            inst.setProperty(Types.controller, notNull(res.getController()));
            inst.setProperty(Types.executionString, notNull(res.getExecutionString()));
            inst.setProperty(Types.argumentString, notNull(res.getArgumentString()));
            commit = true;
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public InstanceRef create(final CommandEntity res) throws EntityManagerException {
        logger.debug("create(CommandEntity: " + res + ")");
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final InstanceRef ir = create((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(ir);
            inst.setProperty(Types.controller, notNull(res.getController()));
            inst.setProperty(Types.executionString, notNull(res.getExecutionString()));
            inst.setProperty(Types.argumentString, notNull(res.getArgumentString()));
            commit = true;
            return ir;
        } catch (DepoException e) {
            logger.debug("Error: create: " + e.getMessage(), e);
            throw new EntityManagerException("Error: create: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public void store(final StatisticEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            store((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(res);
            inst.setProperty(Types.metricType, notNull(res.getMetricType()));
            inst.setProperty(Types.metricName, notNull(res.getMetricName()));
            commit = true;
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public InstanceRef create(final StatisticEntity res) throws EntityManagerException {
        logger.debug("create(StatisticEntity: " + res + ")");
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final InstanceRef ir = create((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(ir);
            inst.setProperty(Types.metricType, notNull(res.getMetricType()));
            inst.setProperty(Types.metricName, notNull(res.getMetricName()));
            commit = true;
            return ir;
        } catch (DepoException e) {
            logger.debug("Error: store: " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    /**
     * Store the changes to a resource
     *
     * @param res a resource entity
     *
     * @throws EntityManagerException
     *
     */
    public void store(final SettingEntity res) throws EntityManagerException {
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            store((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(res);
            if(null!=res.getSettingType()){
                inst.setProperty(Types.settingType, res.getSettingType());
            }
            if(null!=res.getSettingValue()){
                inst.setSettingValue(res.getSettingValue());
            }
            commit = true;
        } catch (DepoException e) {
            logger.debug("Error: store: '" + res.getMaprefUri() + "': " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }

    public InstanceRef create(final SettingEntity res) throws EntityManagerException {
        logger.debug("create(SettingEntity: " + res + ")");
        getKnowledgeMap().beginWriteObject();
        boolean commit = false;
        try {
            final InstanceRef ir = create((ResourceEntity) res);
            final Instance inst = getKnowledgeMap().getInstance(ir);
            inst.setProperty(Types.settingType, notNull(res.getSettingType()));
            inst.setSettingValue(res.getSettingValue());
            commit = true;
            return ir;
        } catch (DepoException e) {
            logger.debug("Error: store: '" + res.getMaprefUri() + "': " + e.getMessage(), e);
            throw new EntityManagerException("Error: store: " + e.getMessage(), e);
        } finally {
            getKnowledgeMap().endWriteObject(commit);
        }
    }
}
