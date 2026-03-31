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
// $Id: Access.java 10089 2010-06-10 15:15:43Z ahonor $
//
package com.networkgps.itnav.instances;


import com.controltier.model.deployments.MappingSource;
import com.controltier.model.deployments.ResourcesFile;
import com.controltier.model.gen.IModel;
import com.controltier.model.gen.ModelGenerator;
import com.controltier.model.gen.ModelGeneratorException;
import com.controltier.model.gen.ModelGeneratorImpl;
import com.controltier.shared.reports.Constants;
import com.controltier.shared.reports.ReportAgent;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.networkgps.itnav.colony.util.BatchRequest;
import com.networkgps.itnav.colony.util.BatchRequestSet;
import com.networkgps.itnav.colony.wrap.EntityResultSet;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections.Predicate;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.Map;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.depo.storedresource.DAVResource;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.services.cmdr.CtlIntegration;
import org.opendepo.services.cmdr.CtlIntegrationException;
import org.opendepo.services.cmdr.IntegrationService;
import org.opendepo.services.cmdr.ResourceChangeSet;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.services.document.ProjectDocumentGenerator;
import org.opendepo.services.document.ProjectDocumentOptions;
import org.opendepo.services.mbuilder.*;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.project.ProjectFacility;
import org.opendepo.services.query.*;
import org.opendepo.utils.AppendingComparator;
import org.opendepo.utils.DepoPath;
import org.opendepo.utils.Mapper;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;
import java.util.List;


/**
 * Data access methods for ITNav <code>instances</code> package.
 */
public final class Access {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Access.class.getName());
    public static final String BATCH_CREATE_OBJECT = "createObject";
    public static final String BATCH_DELETE_OBJECT = "deleteObject";
    public static final String BATCH_UPDATE_OBJECT = "updateObject";
    public static final String BATCH_REMOVE_RESOURCES = "removeResources";
    public static final String BATCH_ADD_RESOURCES = "addResources";
    public static final String BATCH_SET_RESOURCES = "setResources";


    /* -------------------------------------------------------------------
     * READ OPERATIONS
     * -------------------------------------------------------------------
     */

    /*
     * List all Instances in specified project
     */
    public static Collection list(String project) throws ResourceException {
        Collection instances = Collections.synchronizedList(new ArrayList());
        Collection found;

        try {

            long time = System.currentTimeMillis();
            ExtMap map = MetadataFacility.instance().getProject(project);
            logger.debug("get extmap: " + (System.currentTimeMillis() - time) + "ms");

            time = System.currentTimeMillis();
            Collection subclasses = map.getSubClsList();
            logger.debug("found " + subclasses.size() + " subclasses: " + (System.currentTimeMillis() - time) + "ms");
            time = System.currentTimeMillis();
            found = map.getDirectInstances(subclasses);
            logger.debug("found " + found.size() + " total instances: " + (System.currentTimeMillis() - time) + "ms");
            // the copying of arraylists is somehow avoiding a threading access bug
            Collection instances2 = Collections.synchronizedList(new ArrayList());
            instances2.addAll(found);

            // package the entities up as beans
            for (Iterator iter = instances2.iterator(); iter.hasNext();) {
                Instance inst = (Instance) iter.next();
                boolean isListing = true;
                time = System.currentTimeMillis();
                Bean bean = Access.getInstance(map, inst, project, new Bean(), isListing);
                logger.debug("Access.getInstance: " + (System.currentTimeMillis() - time) + "ms");

                instances.add(bean);
            }
        } catch (DepoException e) {
            logger.error("Failed listing instances: " + e.getMessage());
            throw new ResourceException(e);
        }

        return sortedBeanList(instances);
    }


    /**
     * Count all Instances in specified project for the specified type
     */
    public static int countByType(String project, String resourceType) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            return map.getDirectInstanceCount(Utility.clsRef(resourceType));

        } catch (DepoException e) {
            logger.error("Failed listing instances: " + e.getMessage());
            throw new ResourceException(e);
        }
    }

    /**
     * Count all Instances in specified project for the specified type and all subtypes
     */
    public static int indirectCountByType(String project, String resourceType) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            return map.getInstanceCount(Utility.clsRef(resourceType));

        } catch (DepoException e) {
            logger.error("Failed listing instances: " + e.getMessage());
            throw new ResourceException(e);
        }
    }
    /**
     * Count all Instances in specified project for the specified types
     *
     * @return a Map of Type name to Integer
     */
    public static java.util.Map countByType(String project, Collection types) throws ResourceException {
        HashMap counts = new HashMap();
        try {
            long time = System.currentTimeMillis();
            ExtMap map = MetadataFacility.instance().getProject(project);
            Collection found = map.getDirectInstances(null != types ? types : new ArrayList());
            logger.debug("found " + found.size() + " total instances: " + (System.currentTimeMillis() - time) + "ms");

            // package the entities up as beans
            for (Iterator iter = found.iterator(); iter.hasNext();) {
                Instance inst = (Instance) iter.next();
                boolean isListing = true;
                time = System.currentTimeMillis();
                String typename = inst.getResourceType();
                int mycount = 0;
                if (counts.containsKey(typename)) {
                    Integer c = (Integer) counts.get(typename);
                    mycount = c.intValue();
                }
                counts.put(typename, new Integer(mycount + 1));
            }
            return counts;
        } catch (DepoException e) {
            logger.error("Failed listing instances: " + e.getMessage());
            throw new ResourceException(e);
        }
    }

    /**
     * Add tags to the entity referenced in the input bean, based on the selectedResourceTags and
     * selectedReferrerTags properties.
     * @param input
     * @throws DepoException
     */
    public static void addEntityTags(Bean input) throws DepoException, ResourceException {
        String uri = input.getMaprefUri();
        if(null==uri ) {
            uri = getMaprefUri(input.getResourceName(), input.getResourceType(), input.getFrameworkProject());
        }
        ResourceEntity res = input.getResourceEntity();
        ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), res.getAuthor(), res.getComment());
        String[] reftags = input.getSelectedReferrerTags();
        boolean isNode=false;
        final InstanceRef insRef = Utility.instanceRef(uri);
        final Instance ins = map.getInstance(insRef);
        if (null != reftags && reftags.length > 0) {
            logger.debug("adding reftags to object (" + uri + "): " + Arrays.asList(reftags));
            Object[] descs = new Object[reftags.length];
            Arrays.fill(descs, "");
            map.addTags(insRef, KM.referrer_tag, Mapper.zip(reftags, descs));
            if("Node".equals(ins.getOrder().getName())){
                isNode=true;
            }

        }else{
            logger.debug("reftags was empty (" + uri + "): " + Arrays.asList(reftags));
        }
        String[] restags = input.getSelectedResourceTags();
        if (null != restags && restags.length > 0) {
            logger.debug("adding restags to object ("+uri+"): " + Arrays.asList(restags));
            Object[] descs = new Object[restags.length];
            Arrays.fill(descs, "");
            map.addTags(insRef, KM.resource_tag, Mapper.zip(restags, descs));
            if ("Node".equals(ins.getOrder().getName())) {
                isNode = true;
            }


        } else {
            logger.debug("restags was empty (" + uri + "): " + Arrays.asList(restags));
        }
        if((null==restags || 0==restags.length) && (null==reftags || 0==reftags.length)) {
            throw new ResourceException("No tags were selected to add to the entity");
        }

        if (isNode ) {
            logger.debug("Node object was deleted, regenerating resources.properties");
            try {
                fireNodeUpdated(input.getProject());
            } catch (ResourceException e) {
                logger.error("Could not generate ResourcesFile.properties file after removing Node object: "
                             + e.getMessage(),
                        e);
            }
        }
    }

    /**
     * Add tags to the entity referenced in the input bean, based on the selectedResourceTags and selectedReferrerTags
     * properties.
     *
     * @param input
     *
     * @throws DepoException
     */
    public static void removeEntityTags(Bean input) throws DepoException, ResourceException {
        String uri = input.getMaprefUri();
        if (null == uri) {
            uri = getMaprefUri(input.getResourceName(), input.getResourceType(), input.getFrameworkProject());
        }
        ResourceEntity res = input.getResourceEntity();
        ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), res.getAuthor(), res.getComment());
        String[] reftags = input.getSelectedReferrerTags();
        boolean isNode=false;
        final InstanceRef insRef = Utility.instanceRef(uri);
        Instance ins = map.getInstance(insRef);
        if (null != reftags && reftags.length > 0) {
            map.removeTags(insRef, KM.referrer_tag, Arrays.asList(reftags));

            if ("Node".equals(ins.getOrder().getName())) {
                isNode = true;
            }

        }
        String[] restags = input.getSelectedResourceTags();
        if (null != restags && restags.length > 0) {
            map.removeTags(insRef, KM.resource_tag, Arrays.asList(restags));
            if ("Node".equals(ins.getOrder().getName())) {
                isNode = true;
            }
        }

        if (isNode) {
            logger.debug("Node object was deleted, regenerating resources.properties");
            try {
                fireNodeUpdated(input.getProject());
            } catch (ResourceException e) {
                logger.error("Could not generate ResourcesFile.properties file after removing Node object: "
                             + e.getMessage(),
                        e);
            }
        }
    }
    /**
     * Set the controller module for a deployment.
     *
     * @param input   input bean with deploymentEntity property
     * @param author  change author
     * @param comment change comment
     *
     * @return Bean for the updated instance.
     *
     * @throws ResourceException
     */
    public static Bean setDeploymentController(Bean input, String author, String comment)
        throws ResourceException {

        if (input.getDeploymentEntity() == null) {
            throw new ResourceException("setDeploymentController can only be used with a Deployment instance");
        }

        if (input.getDeploymentEntity().isUpdateControllerModule()) {
            if ("".equals(input.getDeploymentEntity().getControllerModuleUri())) {
                input.getDeploymentEntity().setControllerModuleUri(null);
            }
            try {
                ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, comment);
                map.setProperty(Utility.instanceRef(input.getMaprefUri()),
                                Types.controller_module,
                                Utility.mapRef(input.getDeploymentEntity().getControllerModuleUri()));


            } catch (DepoException e) {
                throw new ResourceException("Failed to set the controller module: " + e, e);
            }
        }
        return getInstance(input.getMaprefUri(), input.getFrameworkProject(), input, false);
    }

    /**
     * Return current number of instances of type resourceType
     *
     * @param resourceType a <code>String</code> value
     * @param project       a <code>String</code> value
     *
     * @return an <code>int</code> value
     *
     * @throws ResourceException if an error occurs
     */
    public static int getDirectInstanceCount(String resourceType, String project)
        throws ResourceException {

        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            String maprefUri = map.getTypeURI(resourceType);
            Cls cls = map.getCls(maprefUri);
            if (null == cls) {
                throw new ResourceException("Type '" + resourceType + "' does not exist in map.");
            }
            return map.getDirectInstanceCount(cls);
        } catch (DepoException e) {
            throw new ResourceException("Failed counting objects: " + e.getMessage());
        }
    }

    /*
    * Lookup specified classname against the class "orders" to determine membership
    */
    public static java.util.Map getResourceEntityMap(Collection uris,
                                                  String project)

        throws ResourceException {


        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            long time = System.currentTimeMillis();
            HashMap entMap = new HashMap();
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String maprefUri = (String) i.next();
                Instance in = map.getInstance(Utility.instanceRef(maprefUri));

                Cls cls = in.getType();
                String orderName = cls.getOrderName();
                ResourceEntity res = ResourceEntity.instanceForOrder(maprefUri, orderName);
                res.setMaprefUri(maprefUri);
                res.setProject(project);


                res.load(map);
//                res.getConstrainedReferrersCollection(map);

//                ents.add(res);
                entMap.put(maprefUri, res);
            }
            time = System.currentTimeMillis() - time;
            logger.debug("populate resource entities finished: " + time + "ms");
            time = System.currentTimeMillis();
            ResourceEntity.getAllConstrainedReferrersCollection(entMap.values(), map);
            time = System.currentTimeMillis() - time;
            logger.debug("getResourceEntityMap finished: " + time + "ms");
            return entMap;
        } catch (DepoException e) {
            throw new ResourceException("Failed while looking up order name: " + e.getMessage());
        }
    }

    /*
    * Lookup specified classname against the class "orders" to determine membership
    */
    public static java.util.Map getAssemblyEntityMap(Collection uris,
                                                     String project)

        throws ResourceException {


        try {
            ExtMap map = MetadataFacility.instance().getProject(project);

            HashMap entMap = new HashMap();
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String maprefUri = (String) i.next();
                Instance in = map.getInstance(Utility.instanceRef(maprefUri));

                Cls cls = in.getType();
                String orderName = cls.getOrderName();
                ResourceEntity res = ResourceEntity.instanceForOrder(maprefUri, orderName);
                if(!(res instanceof AssemblyEntity)){
                    continue;
                }

                res.setProject(project);


                res.load(map);
                if (res instanceof AssemblyEntity) {
                    ((AssemblyEntity) res).getConstrainedResourceCollection(map);
                }
                entMap.put(maprefUri, res);
            }
            return entMap;
        } catch (DepoException e) {
            throw new ResourceException("Failed while looking up order name: " + e.getMessage());
        }
    }

    /*
     * Lookup specified classname against the class "orders" to determine membership
     */
    public static Bean createResourceEntity(String maprefUri, String className,
                                                  String project, Bean input, boolean isListing)

        throws ResourceException {

        input.getResourceEntity().setResourceType(className);
        input.getResourceEntity().setProject(project);

        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            Cls cls = map.getCls(map.getTypeURI(className));
            input.setAllTagsMap(map.listTags());
            return createResourceEntity(map, maprefUri, cls, project, input, isListing);
        } catch (DepoException e) {
            throw new ResourceException("Failed while looking up order name: " + e.getMessage());
        }
    }

    public static Bean createResourceEntity(String maprefUri,
                                                  Cls cls,
                                                  String project,
                                                  Bean input,
                                                  boolean isListing)
        throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            return createResourceEntity(map, maprefUri, cls, project, input, isListing);
        } catch (DepoException e) {
            throw new ResourceException("Failed while looking up order name: " + e.getMessage());
        }
    }

    public static Bean createResourceEntity(ExtMap map,
                                                  String maprefUri,
                                                  Cls cls,
                                                  String project,
                                                  Bean input,
                                                  boolean isListing)
        throws ResourceException {
        long time = System.currentTimeMillis();
        String orderName = cls.getOrderName();
        input.setResourceOrder(orderName);
        ResourceEntity res = ResourceEntity.instanceForOrder(maprefUri, orderName);
        res.setResourceType(cls.getName());
        res.setProject(project);
        res.setAttributesMap(map.getPropertyAttributesMap(cls));
        input.setResourceEntity(res);

        ClassEntity ce = new ClassEntity(cls.getMaprefUri());
        ce.setResourceType(cls.getName());
        ce.setResourceOrder(orderName);
        ce.setResourceSupertype(cls.getSuperclassName());
        input.setClassEntity(ce);
        ce.setProject(project);
        if (!isListing) {
            ce.load(map);
            res.initializeFromDefaults(map);
        }else{
            ce.loadMinimal(map);
        }

        //logger.debug("rest: "+(System.currentTimeMillis()-time)+"ms");
        return input;
    }

    /**
     * Get the decrypted value of a setting object.
     *
     * @param maprefUri URI of the object
     * @param project     name of the project
     *
     * @return decrypted value.
     *
     * @throws ResourceException
     */
    public static String getSettingValueDecrypted(String maprefUri, String project)
        throws ResourceException {

        final InstanceRef inst = Utility.instanceRef(maprefUri);
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            if (!map.instanceExists(inst)) {
                throw new ResourceException("The instance '" + maprefUri + "' does not exist in map" +
                                            " for project: " + project);
            }
            Instance instance = map.getInstance(inst);
            if (!Types.Setting.getURI().equals(instance.getOrder().getMaprefUri())) {
                throw new ResourceException("Entity is not a Setting instance: " + maprefUri);
            }

            return map.getSettingValue(inst, true);
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage(), e);
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
    }

    /**
     * Get the decrypted value of a setting object.
     *
     * @param maprefUri URI of the object
     * @param project     name of the project
     *
     * @return decrypted value.
     *
     * @throws ResourceException
     */
    public static String getPropertyDecrypted(String maprefUri, com.hp.hpl.jena.rdf.model.Property prop, String project)
        throws ResourceException {

        final InstanceRef inst = Utility.instanceRef(maprefUri);
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            if (!map.instanceExists(inst)) {
                throw new ResourceException("The instance '" + maprefUri + "' does not exist in map" +
                                            " for project: " + project);
            }
            
            return map.getStringProperty(inst, prop.getURI(), true);
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage(), e);
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
    }
    /*
     * "de-serialize" an object from the map with all of its properties and resources
     */
    public static Bean getInstance(String maprefUri, String project, Bean input, boolean isListing)
        throws ResourceException {

        logger.debug("getInstance() retrieving maprefUri: " + maprefUri);

        try {
            URI uri = new URI(maprefUri);
        } catch (URISyntaxException e) {
            throw new ResourceException("Failed looking up instance, '" + maprefUri
                                        + "'. Invalid map URI: " + e.getReason());
        }

        final InstanceRef inst = Utility.instanceRef(maprefUri);
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            if (!map.instanceExists(inst)) {
                throw new ResourceException("The instance '" + maprefUri + "' does not exist in map" +
                                            " for project: " + project);
            }
            Instance instance = map.getInstance(inst);
            return getInstance(map, instance, project, input, isListing);
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage(), e);
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
    }

    /**
     * Returns a path relative to the DAV base URL, if the Type has a default/allowedValue for the packageRepoURL property
     * that matches the DAV URL
     * @param project
     * @param resourceType
     * @return DAV path, or null
     * @throws ResourceException
     */
    public static String getDefaultDAVPathForPackageType(String project, String resourceType) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            String typeuri = map.getTypeURI(resourceType);
            Collection defs = map.getDefaultValues(Utility.propertyRef(Types.package_repo_url),
                                                   Utility.clsRef(resourceType));
            logger.debug("defs: " + defs);
            if (1 == defs.size()) {
                String davUrl = (String) defs.iterator().next();
                logger.debug("davUrl: " + davUrl);
                if (davUrl.startsWith(DepoConstants.DAV_URI)){
                    return DepoPath.getDirName(davUrl.substring(DepoConstants.DAV_URI.length()));
                }
            }

            Collection all = map.getAllowedValues(Utility.propertyRef(Types.package_repo_url),
                                                   Utility.clsRef(resourceType));

            if (1 == all.size()) {
                String davUrl = (String) all.iterator().next();
                logger.debug("davUrl: " + davUrl);
                if (davUrl.startsWith(DepoConstants.DAV_URI)) {
                    return DepoPath.getDirName(davUrl.substring(DepoConstants.DAV_URI.length()));
                }
            }
            return null;
        } catch (DepoException e) {
            throw new ResourceException("Could not determine default dav path value: " + e.getMessage(), e);
        }
    }

    public static Bean getInstance(ExtMap map, Instance instance, String project, Bean input, boolean isListing)
        throws ResourceException {
        String maprefUri = instance.getMaprefUri();
        try {
            input.setFrameworkProject(project);
            input.setMaprefUri(maprefUri);
            input.setResourceName(instance.getName());
            input.setDescription(instance.getDocumentation());
            long time = System.currentTimeMillis();
            Cls entCls = instance.getType();
            //logger.debug("instance.getType: "+(System.currentTimeMillis()-time)+"ms");
            if (null == entCls) {
                throw new ResourceException("The instance '" + maprefUri + "' has no associated type.");
            }
            input.setResourceType(entCls.getName());
            input.setResourceOrder(entCls.getOrderName());
            time = System.currentTimeMillis();
            Access.createResourceEntity(map, maprefUri, entCls, project, input, isListing);
            logger.debug("createResourceEntity: " + (System.currentTimeMillis() - time) + "ms");
            if (isListing) {
                StringBuffer sb = new StringBuffer(input.getDescription());
                if (sb.length() > 50) {
                    input.getResourceEntity().setDescription(sb.substring(0, 50) + "...");
                } else {
                    input.getResourceEntity().setDescription(sb.toString());
                }
                input.getResourceEntity().setResourceName(input.getResourceName());
                input.getResourceEntity().setResourceOrder(input.getResourceOrder());
                if(input.getResourceEntity().isAssembly()){
                    AssemblyEntity ae = input.getAssemblyEntity();
                    Collection collection = map.listResourceUris(instance);
                    ae.setResources((String[]) collection.toArray(new String[collection.size()]));
                }
                input.getResourceEntity().setReferers((String[]) map.listReferrerUris(instance).toArray(new String[0]));
            } else {
                time = System.currentTimeMillis();
                input.getResourceEntity().load(map);
                logger.debug("resourceEntity.load(map): " + (System.currentTimeMillis() - time) + "ms");
                if("Package".equals(entCls.getOrderName())){
                    PackageEntity pent = input.getPackageEntity();
                    if(null!=pent.getPackageRepoURL()){
                        if (pent.getPackageRepoURL().startsWith(DAVMgr.encode(DepoConstants.DAV_URI))) {
                            //package repo URL should be encoded already
                            try {
                                URL url = new URL(pent.getPackageRepoURL());
                                pent.setPackageRepoURLValid(true);
                            } catch (MalformedURLException e) {
                                pent.setPackageRepoURLValid(false);
                            }
                            if(pent.isPackageRepoURLValid()){
                                try {
                                    pent.setPackageRepoFileExists(DAVFacility.instance().hasStoredResource(
                                            pent.getPackageRepoURL()));
                                } catch (Exception e) {
                                    logger.warn("Exception testing if package URL exists: " + e.getMessage(), e);
                                }
                            }

                        }
                    }
                }
            }
            input.setAllTagsMap(map.listTags());
        } catch (DepoException e) {
            logger.error("Failed retrieving instance: " + e.getMessage(), e);
            throw new ResourceException("Failed retrieving instance: " + e.getMessage());
        }
        return input;
    }

    /**
     * Iterates through the beans' ResourceEntities, and fills the referrers entities.
     * @param project
     * @param beans
     * @throws ResourceException
     */
    public static void prepReferrersForEntities(String project, Collection beans) throws ResourceException{
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            for (Iterator i = beans.iterator(); i.hasNext();) {
                Bean bean = (Bean) i.next();
                bean.getResourceEntity().populateReferersCollection(map);
            }
         } catch (DepoException e) {
            throw new ResourceException("Failed filling referrers: " + e.getMessage(),e);
        }

    }

    /*
     * List all projects in repo
     */
    public static String[] getFrameworkProjects() throws ResourceException {
        String[] projects;
        try {
            projects = ProjectFacility.instance().listProjects();
        } catch (DepoException e) {
            logger.error("Failed listing projects: " + e.getMessage());
            throw new ResourceException("Failed listing projects: " + e.getMessage());
        }
        return projects;
    }


    /*
     * Lookup direct instances of specified class and return them as Beans
     */
    public static Collection getDirectInstances(String classname, String project) throws ResourceException {
        return getDirectInstances(classname, project, true);
    }

    /*
    * Lookup direct instances of specified class and return them as Beans
    */
    public static Collection getDirectInstances(String classname, String project, boolean isListing) throws ResourceException {
        return getDirectInstances(classname, project, isListing, false);
    }


    /*
    * Lookup direct instances of specified class and return them as Beans
    */
    public static Collection getDirectInstances(String classname, String project, boolean isListing, boolean loadBasic) throws ResourceException {
        Collection instances = new ArrayList();
        ExtMap map = null;

        try {
            map = MetadataFacility.instance().getProject(project);
            ClsRef cls = Utility.clsRef(classname);
            Collection found = map.getDirectInstances(cls);
            for (Iterator iter = found.iterator(); iter.hasNext();) {
                Instance entinst = (Instance) iter.next();
                Bean bean = Access.getInstance(entinst.getMaprefUri(), project, new Bean(), isListing);
                if (loadBasic) {
                    bean.getResourceEntity().loadBasic(map);
                }
                instances.add(bean);
            }
        } catch (DepoException e) {
            logger.error("error occurred querying for " + classname + " class instances: " + e.getMessage());
            throw new ResourceException(
                "error occurred querying for " + classname + " class instances: " + e.getMessage());
        }
        return sortedBeanList(instances);
    }

    public static Collection getInstances(String classname, String project)
        throws ResourceException {
        return getInstances(classname, project, true);
    }

    public static Collection getInstances(String classname, String project, boolean isListing)
        throws ResourceException {
        return getInstances(classname, project, isListing, false);
    }
    public static Collection getInstances(String classname, String project, boolean isListing, boolean loadBasic)
        throws ResourceException {
        Collection instances = new ArrayList();
        ExtMap map;

        try {
            map = MetadataFacility.instance().getProject(project);
            ClsRef cls = Utility.clsRef(classname);
            Collection found = map.getInstances(cls);
            for (Iterator iter = found.iterator(); iter.hasNext();) {
                Instance entinst = (Instance) iter.next();
                Bean bean = Access.getInstance(map, entinst, project, new Bean(), isListing);
                if (loadBasic) {
                    bean.getResourceEntity().loadBasic(map);
                }
                instances.add(bean);
            }
        } catch (DepoException e) {
            logger.error("error occurred querying for " + classname + " class instances: " + e.getMessage());
            throw new ResourceException(
                "error occurred querying for " + classname + " class instances: " + e.getMessage());
        }
        return sortedBeanList(instances);
    }

    /**
     * Get a single instance given a classname and resourcename.
     */
    public static Bean getInstance(String classname, String resourceName, String project)
        throws ResourceException {
        Collection instances = new ArrayList();
        Map map;

        try {

            map = MetadataFacility.instance().getProject(project);
            Collection found = map.getInstances(classname, resourceName);
            if (found == null || found.size() < 1) {
                throw new ResourceException("Found no instances of specified. "
                                            + "type: '" + classname
                                            + "', object-name: '" + resourceName + "'");
            } else if (found.size() > 1) {
                throw new ResourceException("Found more than one instance for "
                                            + "type: '" + classname
                                            + "', object-name: '" + resourceName + "'");
            } else {
                Instance entinst = (Instance) found.iterator().next();
                boolean isListing = true;
                return Access.getInstance(entinst.getMaprefUri(), project, new Bean(), isListing);
            }
        } catch (DepoException e) {

            logger.error("error occurred querying for " + classname + " class instances: " + e.getMessage(), e);
            throw new ResourceException(
                "error occurred querying for " + classname + " class instances: " + e.getMessage());
        }
    }


    private static void generateNodesProperties(final String project) throws ResourceException {
        long time = System.currentTimeMillis();
        try {

            Properties props = new Properties();
            long q2start = System.currentTimeMillis();
            HashMap entcache = new HashMap();
            ExtMap map = MetadataFacility.instance().getProject(project);
            ClsRef cls = Utility.clsRef("Node");
            long nstart = System.currentTimeMillis();
            Collection nodes = map.getInstances(cls);
            logger.debug("generateNodesProperties: query time: " + (System.currentTimeMillis() - q2start) + "ms");

            long it2start = System.currentTimeMillis();
            HashMap rdfProps = new HashMap();
            rdfProps.put("os-family", Types.os_family);
            rdfProps.put("os-name", Types.os_name);
            rdfProps.put("os-arch", Types.os_arch);
            rdfProps.put("os-version", Types.os_version);
            rdfProps.put("hostname", Types.hostname);
            rdfProps.put("description", RDFS.comment);
            rdfProps.put("ctl-base", Types.ctl_base);
            rdfProps.put("ctl-home", Types.ctl_home);
            rdfProps.put("ctl-username", Types.ctl_username);
            HashMap resTagMap = new HashMap();
            HashMap refTagMap = new HashMap();
            HashMap allTagMap = new HashMap();
            HashSet nodeNames = new HashSet();
            StringBuffer nlist = new StringBuffer();
            for (Iterator i = nodes.iterator(); i.hasNext();) {
                Instance nodeinst = (Instance) i.next();
                String nodename = nodeinst.getResourceName();
                String nodecls = nodeinst.getResourceType();
                if(nodeNames.contains(nodename)) {
                    logger.error("There are multiple Node objects with the name " + nodename);
                }
                nodeNames.add(nodename);
                nlist.append(nodename);
                if(i.hasNext()) {
                    nlist.append(",");
                }

                for (Iterator j = rdfProps.keySet().iterator(); j.hasNext();) {
                    String name = (String) j.next();
                    com.hp.hpl.jena.rdf.model.Property prop = (com.hp.hpl.jena.rdf.model.Property) rdfProps.get(name);
                    String val = nodeinst.getStringProperty(prop.getURI());
                    if(null==val) {
                        val = "";
                    }
                    props.setProperty("node." + nodename + "." + name, val);
                }
                props.setProperty("node." + nodename + ".ctl-password-set",
                                  null != nodeinst.getStringProperty(Types.ctl_password.getURI()) ? "true" : "false");
                props.setProperty("node."+ nodename+".mapref-uri", nodeinst.getMaprefUri());
                props.setProperty("node."+ nodename+".name", nodename);
                props.setProperty("node."+ nodename+".type", nodecls);

                StringBuffer allbuf = new StringBuffer();
                StringBuffer sb = new StringBuffer();
                for (Iterator j = nodeinst.getResourceTags().iterator(); j.hasNext();) {
                    String restag = (String) j.next();
                    sb.append(restag);
                    allbuf.append(restag);
                    if(j.hasNext()) {
                        sb.append(",");
                        allbuf.append(",");
                    }
                    if (null == resTagMap.get(restag)) {
                        resTagMap.put(restag, new ArrayList());
                    }
                    java.util.List l = (java.util.List) resTagMap.get(restag);
                    l.add(nodename);
                    if (null == allTagMap.get(restag)) {
                        allTagMap.put(restag, new ArrayList());
                    }
                    java.util.List all = (java.util.List) allTagMap.get(restag);
                    all.add(nodename);
                }
                props.setProperty("node." + nodename + ".resource-tags", sb.toString());
                sb = new StringBuffer();
                Collection referrerTags1 = nodeinst.getReferrerTags();
                if(referrerTags1.size()>0) {
                    allbuf.append(",");
                }
                for (Iterator j = referrerTags1.iterator(); j.hasNext();) {
                    String restag = (String) j.next();
                    sb.append(restag);
                    allbuf.append(restag);
                    if (j.hasNext()) {
                        sb.append(",");
                        allbuf.append(",");
                    }
                    if(null==refTagMap.get(restag)) {
                        refTagMap.put(restag, new ArrayList());
                    }
                    java.util.List l = (java.util.List) refTagMap.get(restag);
                    l.add(nodename);
                    if (null == allTagMap.get(restag)) {
                        allTagMap.put(restag, new ArrayList());
                    }
                    java.util.List all = (java.util.List) allTagMap.get(restag);
                    all.add(nodename);
                }
                props.setProperty("node." + nodename + ".referrer-tags", sb.toString());
                props.setProperty("node." + nodename + ".tags", allbuf.toString());

                //include attributes for nodes
                final java.util.Map<String, List<String>> attrMap = map.lookupEntityAttributes(nodeinst);
                for (final String attr : attrMap.keySet()) {
                    final List<String> values = attrMap.get(attr);
                    //currently using only the first value.
                    if(null!=values && values.size()>0){
                        props.setProperty("node." + nodename + ".attribute." + attr, values.get(0));
                    }

                }
            }
            for (Iterator i = resTagMap.keySet().iterator(); i.hasNext();) {
                String s = (String) i.next();
                java.util.List l = (List) resTagMap.get(s);
                StringBuffer sb = new StringBuffer();
                for (Iterator j = l.iterator(); j.hasNext();) {
                    String nodename = (String) j.next();
                    sb.append(nodename);
                    if(j.hasNext()) {
                        sb.append(",");
                    }
                }
                props.setProperty("nodes.resource-tags." + s, sb.toString());
            }
            for (Iterator i = refTagMap.keySet().iterator(); i.hasNext();) {
                String s = (String) i.next();
                java.util.List l = (List) refTagMap.get(s);
                StringBuffer sb = new StringBuffer();
                for (Iterator j = l.iterator(); j.hasNext();) {
                    String nodename = (String) j.next();
                    sb.append(nodename);
                    if (j.hasNext()) {
                        sb.append(",");
                    }
                }
                props.setProperty("nodes.referrer-tags." + s, sb.toString());
            }
            for (Iterator i = allTagMap.keySet().iterator(); i.hasNext();) {
                String s = (String) i.next();
                java.util.List l = (List) allTagMap.get(s);
                StringBuffer sb = new StringBuffer();
                for (Iterator j = l.iterator(); j.hasNext();) {
                    String nodename = (String) j.next();
                    sb.append(nodename);
                    if (j.hasNext()) {
                        sb.append(",");
                    }
                }
                props.setProperty("nodes.tags." + s, sb.toString());
            }
            long it2end = System.currentTimeMillis();
            props.setProperty("nodes.size", Integer.toString(nodeNames.size()));
            props.setProperty("nodes.list", nlist.toString());

            
            logger.debug("generateNodesProperties: loop 2: " + (it2end - it2start) + "ms");

            File tempfile = File.createTempFile("nodes", ".props");

            DAVMgr dav = DAVFacility.instance();
            String URI = DAVFacility.uriForPath(project, "/etc");

            synchronized (Access.class) {
                //synchronize around the class so that simultaneous threads do not conflict
                if (dav.hasStoredResource("nodes.properties", URI)) {
                    //load existing Nodes.properties and drop any resource.* properties
                    Properties origprops = new Properties();
                    InputStream is = dav.getResourceStream("nodes.properties", URI);
                    origprops.load(is);
                    for (Iterator iterator = origprops.keySet().iterator(); iterator.hasNext();) {
                        String key = (String) iterator.next();
                        if (key.startsWith("node.") || key.startsWith("nodes.")) {
                            iterator.remove();
                        }
                    }
                    props.putAll(origprops);
                }
                if (!dav.hasStoredCollection(URI)) {
                    dav.addStoredCollection(URI);
                }
                props.store(new FileOutputStream(tempfile), "Generated by Workbench");
                DAVResource dvr = new DAVResource("nodes.properties", URI, "DAVResource", "BINARY");
                if (!dav.addStoredResource(dvr, new FileInputStream(tempfile), true)) {
                    throw new ResourceException("Error generating nodes.properties: failed to store on DAV share");
                }

                if (IntegrationService.isIntegrationEnabled()) {
                    //write nodes.properties to integration CTL Base if enabled
                    CtlIntegration ctl = IntegrationService.instance();
                    try {
                        ctl.copyLocalNodesPropertiesFile(project,tempfile);
                    } catch (CtlIntegrationException e) {
                        logger.warn("Unable to write nodes.properties file to CTL integration location: "+e.getMessage(), e);
                    }
                }
            }
            tempfile.delete();
            long endtime = System.currentTimeMillis();
            logger.debug("generateNodesProperties: addStoredResource: " + (endtime - it2end) + "ms");
            logger.debug("generateNodesProperties: " + (endtime - time) + "ms");
        } catch (DepoException e) {
            throw new ResourceException("Query error: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new ResourceException("Error generating Nodes properties: " + e, e);
        }
    }

    /**
     * Generate the resources.xml file for the project, storing it on the DAV share and if enabled, copying it to the
     * CTL integration project's appropriate location.
     * @param project
     * @throws ResourceException
     */
    private static void generateNodesXML(final String project) throws ResourceException {
        long time = System.currentTimeMillis();
        try {

            long q2start = System.currentTimeMillis();
            HashMap entcache = new HashMap();
            ExtMap map = MetadataFacility.instance().getProject(project);
            ClsRef cls = Utility.clsRef("Node");
            long nstart = System.currentTimeMillis();
            Collection nodes = map.getInstances(cls);
            logger.debug("generateNodesXML: query time: " + (System.currentTimeMillis() - q2start) + "ms");
            long q2end = System.currentTimeMillis();
            Document nodesdoc= ProjectDocumentGenerator.getProjectDocument(map, new ProjectDocumentOptions() {
                public boolean isIncludeDeploymentNodeReferrers() {
                    return false;
                }

                public String getMaprefUri() {
                    return null;
                }

                public String getDirectionConstraint() {
                    return DepoConstants.INTERNAL;
                }

                public int getProximityConstraint() {
                    return 1;
                }

                public String getFrameworkProject() {
                    return project;
                }
            }, nodes);


            long it2start = System.currentTimeMillis();

            logger.debug("generateNodesXML: getProjectDocument: " + ( it2start - q2end) + "ms");

            File tempfile = File.createTempFile("resources", ".xml");

            //write xml to tempile
            nodesdoc.content()
                .add(0,
                    DocumentHelper.createComment("\nresources-xml.generated.date: " + (new Date()) + "\n"
                                                 + "resources-xml.generator.classname: " + Access.class.getName() + "\n"
                                                 ));
            writeXMLDocument(nodesdoc, tempfile);

            DAVMgr dav = DAVFacility.instance();
            String URI = DAVFacility.uriForPath(project, "/etc");

            synchronized (Access.class) {
                //synchronize around the class so that simultaneous threads do not conflict
                if (!dav.hasStoredCollection(URI)) {
                    dav.addStoredCollection(URI);
                }
                DAVResource dvr = new DAVResource("resources.xml", URI, "DAVResource", "BINARY");
                if (!dav.addStoredResource(dvr, new FileInputStream(tempfile), true)) {
                    throw new ResourceException("Error generating resources.xml: failed to store on DAV share");
                }

                if (IntegrationService.isIntegrationEnabled()) {
                    //write nodes.properties to integration CTL Base if enabled
                    CtlIntegration ctl = IntegrationService.instance();
                    try {
                        ctl.copyLocalNodesXMLFile(project,tempfile);
                    } catch (CtlIntegrationException e) {
                        logger.warn("Unable to write resources.xml file to CTL integration location: "+e.getMessage(), e);
                    }
                }
            }
            tempfile.delete();
            long endtime = System.currentTimeMillis();
            logger.debug("generateNodesXML: addStoredResource: " + (endtime - it2start) + "ms");
            logger.debug("generateNodesXML: " + (endtime - time) + "ms");
        } catch (DepoException e) {
            throw new ResourceException("Error generating Nodes file: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new ResourceException("Error generating Nodes file: " + e, e);
        }
    }

    private static void writeXMLDocument(Document nodesdoc, File tempfile) throws IOException {
        OutputFormat format = OutputFormat.createPrettyPrint();
        FileOutputStream fileOutputStream = new FileOutputStream(tempfile);
        XMLWriter writer = new XMLWriter(fileOutputStream, format);
        writer.write(nodesdoc);
        writer.flush();
        fileOutputStream.close();
    }

    /**
     * Invoke any handlers for the case of a Node object being updated/added/removed
     * @param project name of the project
     * @throws ResourceException
     */
    public static void fireNodeUpdated(final String project) throws ResourceException {
        ResourcesFile.generateFile(project);
        generateNodesDatafile(project);
    }

    public static void generateNodesDatafile(String project) throws ResourceException {
        final String format = DepoConstants.NODES_FILE_FORMAT;
        boolean writexml = null == format || "projectxml".equals(format);
        if (writexml) {
            generateNodesXML(project);
        } else {
            generateNodesProperties(project);
        }
    }


    /**
     * Queries the model using the inference engine and returns the deployment to node mapping.  This is a mapping from deploymentUri
     * to a HashSet of node Uris that the deployment is to be deployed to.
     * The entcache should be filled with uri=>Instance object for each node or deployment URI seen.
     * @param project project name
     * @param entcache cache of Instance objects keyed by URI
     * @return mapping from deployment uri to collection of node uris
     * @throws DepoException
     * @throws ResourceException
     * @deprecated this is incredibly slow on larger models because it uses the inference engine
     */
    private static HashMap infDepPropsQuery(String project, HashMap entcache)
        throws DepoException, ResourceException {
        try {
            /** used to name (and hence return) matches for the relation clause */
            final String DEPS_KEY = "deps";
            HashMap deps2node = new HashMap();
            //query: finds entities with: order==Node, and Deployment resources (which have no additional restrictions)
            //setting the key for the ResourcesFile returns their URIs as well.
            Query depsQuery = QParser.parse("order:<Node>\n"
                                            + "deployments:" + DEPS_KEY + "{\n"
                                            + "}");
            QueryEngine qe = QueryEngineService.forProject(project);
            long qstart = System.currentTimeMillis();
            Collection results = qe.processQuery(depsQuery);
            long qend = System.currentTimeMillis();
            logger.debug("generateDeploymentsProperties: query time: " + (System.currentTimeMillis() - qstart) + "ms");

            HashMap mods2node = new HashMap();
            ExtMap map = MetadataFacility.instance().getProject(project);

            //iterate the results, which are Maps, giving KEY=>URI mappings
            //the key "default" is the URI of the main entity matched (in this case Nodes)
            logger.debug("generateDeploymentsProperties: interim: " + (System.currentTimeMillis() - qend) + "ms");
            long it1start = System.currentTimeMillis();
            for (Iterator i = results.iterator(); i.hasNext();) {
                java.util.Map resset = (java.util.Map) i.next();
                String nodeuri = (String) resset.get("default");
                String depuri = (String) resset.get(DEPS_KEY);
                //use entcache to cache Instances from the model
                if (null == entcache.get(nodeuri)) {
                    entcache.put(nodeuri, map.getInstance(Utility.instanceRef(nodeuri)));
                }
                if (null == entcache.get(depuri)) {
                    entcache.put(depuri, map.getInstance(Utility.instanceRef(depuri)));
                }
                Instance dep = (Instance) entcache.get(depuri);
                String depcls = dep.getResourceType();

                if (null == deps2node.get(depuri)) {
                    deps2node.put(depuri, new HashSet());
                }

                Set s = (Set) deps2node.get(depuri);
                s.add(nodeuri);

                logger.debug("adding node (" + nodeuri + ") to deployment(" + depuri + ") and module(" + ")");

            }
            long it1end = System.currentTimeMillis();
            logger.debug("generateDeploymentsProperties: loop 1: " + (it1end - it1start) + "ms");
            return deps2node;
        } catch (QParser.ParserException e) {
            throw new ResourceException("Query error: " + e.getMessage(), e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException("Query error: " + e.getMessage(), e);
        }
    }

    /**
     * Creates a duplicate object given mapref and copy name.
     *
     * @param maprefUri a <code>String</code> value
     * @param copyName  a <code>String</code> value
     * @param project     a <code>String</code> value
     * @param author    a <code>String</code> value
     *
     * @return a <code>Bean</code> value
     *
     * @throws ResourceException if an error occurs
     */
    public static Bean copyInstance(String maprefUri,
                                    String copyName,
                                    String project,
                                    String author,
                                    boolean copyReferers,
                                    boolean copyResources,
                                    boolean copyTransforms)

        throws ResourceException {
        Instance instanceCopy;
        ExtMap map;
        try {
            map = MetadataFacility.instance().getProject(project);
            Instance instance = map.getInstance(Utility.instanceRef(maprefUri));
            map = MetadataFacility.instance().getProject(project, author, "Copy of " + instance.getName());
            instanceCopy = map.copyInstance(instance, copyName, copyReferers, copyResources);
            if (copyTransforms) {
                map.copyXforms(instance, instanceCopy);
            }
            return getInstance(map, instanceCopy, project, new Bean(), false);
        } catch (DepoException e) {
            throw new ResourceException("Failed making copy of object. " + e.getMessage());
        }

    }


    public static boolean existsInstance(String maprefUri, String project)
        throws ResourceException {
        ExtMap map;
        boolean exists;
        try {
            map = MetadataFacility.instance().getProject(project);
            exists = map.instanceExists(Utility.instanceRef(maprefUri));
        } catch (DepoException e) {
            throw new ResourceException("Failed checking existance of object. " + e.getMessage());
        }
        return exists;
    }


    public static boolean existsInstance(String resourceName, String resourceType, String project)
        throws ResourceException {
        ExtMap map;
        boolean exists = false;
        try {
            map = MetadataFacility.instance().getProject(project);
            Collection found = map.getInstances(resourceType,resourceName);
            if (found.size() > 0) {
                exists = true;
            }
        } catch (DepoException e) {
            throw new ResourceException("Failed checking existance of object. " + e.getMessage());
        }
        return exists;
    }


    public static void fillEntityAttributes(Bean input) throws ResourceException {
        ResourceEntity re = input.getResourceEntity();
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());
            re.populateEntityAttributes(map);
        } catch (DepoException e) {
            throw new ResourceException("failed looking up entity attributes, ", e);
        }
    }

    /**
     * Filter the resources using property facets and return. Used by the ResourceInput action class. fills the bean
     * with the resource information.
     */
    public static void fillConstrainedResourceCollection(Bean input) throws ResourceException {
        String order = input.getResourceOrder();
        AssemblyEntity re;
        if (order.equals("Assembly")) {
            re = input.getAssemblyEntity();
        } else if (order.equals("Node")) {
            re = (AssemblyEntity) input.getNodeEntity();
        } else if (order.equals("Package")) {
            re = (PackageEntity) input.getPackageEntity();
        } else if (order.equals("Deployment")
                   || order.equals("Service")
                   || order.equals("Mediator")) {
            re = (DeploymentEntity) input.getDeploymentEntity();
        } else {
            throw new ResourceException("Entity order: " + order + " cannot have constrained resource collection");
        }
        HashMap hash = null;
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());
            re.getConstrainedResourceCollection(map);
        } catch (DepoException e) {
            logger.error("Failed removing instance: " + e.getMessage());
            throw new ResourceException("Failed removing instance: " + e.getMessage());
        }

    }

    /**
     * Filter the resources using property facets and return. Used by the ResourceInput action class. fills the bean
     * with the resource information.
     */
    public static void fillConstrainedReferrerCollection(Bean input) throws ResourceException {
        String order = input.getResourceOrder();
        ResourceEntity re = input.getResourceEntity();
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());
            re.getConstrainedReferrersCollection(map);
        } catch (DepoException e) {
            logger.error("Failed removing instance: " + e.getMessage());
            throw new ResourceException("Failed removing instance: " + e.getMessage());
        }

    }

    public static Collection findByProperty(KeywordQuery input) throws ResourceException {
        Collection found = new ArrayList();
        Property property = null;
        String keywordName = input.getKeywordName();
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getProject());


            String regexp = input.getKeywordValue();
            Collection matching;

            if (keywordName.equals("any")) {
                matching = map.propertyValueRegexQuery(regexp);
            } else if ("name".equals(keywordName)) {

                matching = map.propertyValueRegexQuery(RDFS.label, regexp);
            } else if ("tag".equals(keywordName)) {

                matching = map.propertyValueRegexQuery(KM.resource_tag, regexp);
            } else if ("type".equals(keywordName)) {
                matching = map.instancesForType(regexp);
            } else if ("author".equals(keywordName)) {
                matching = map.instancesForAuthor(regexp);
            } else if ("module".equals(keywordName)) {
                matching = map.instancesWithResourceProperty(Types.controller_module.getURI(), regexp);
            } else {
                throw new ResourceException("Can't take keyword: " + keywordName);
            }

            for (Iterator iter = matching.iterator(); iter.hasNext();) {
                Instance inst = (Instance) iter.next();
                if(!map.instanceExists(inst)){
                    logger.warn("Search result instance doesn't exist: " + inst.getMaprefUri());
                    continue;
                }
                String clsUri = inst.getResourceProperty(RDF.type.getURI());
                if (!map.clsExists(clsUri)) {

                    logger.warn("Search result class doesn't exist: " + inst.getMaprefUri() + " class: "
                                + clsUri);
                    continue;
                }
//                Cls instCls = map.getCls(inst.getType().getMaprefUri());
                Bean matchingBean = Access.getInstance(map,inst,input.getProject(), new Bean(), true);
                matchingBean.getResourceEntity().loadBasic(map);

                found.add(matchingBean);
            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
        return sortedBeanList(found);
    }


    
    /* -------------------------------------------------------------------
     * WRITE OPERATIONS
     * -------------------------------------------------------------------
     */

    public static Bean remove(Bean input) throws ResourceException {
        ResourceEntity re = input.getResourceEntity();
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), re.getAuthor(), re.getComment());
            return remove(input, map);
        } catch (DepoException e) {
            logger.error("Failed removing instance: " + e.getMessage());
            throw new ResourceException("Failed removing instance: " + e.getMessage());
        }
    }
 
    public static Bean remove(Bean input, ExtMap map) throws ResourceException {
        ResourceEntity re = input.getResourceEntity();
        logger.debug("remove instance :" + re.getResourceName() + ", author:" + re.getAuthor() + ", comment: " +
                     re.getComment());
        boolean isNode;
        boolean needsUpdate=false;
        String name;
        String type;
        String order;
        try {
            Instance ins = map.getInstance(re);
            order = ins.getOrder().getName();
            isNode = "Node".equals(order);

            for (Iterator i = ins.getReferers().iterator(); i.hasNext() ;) {
                Instance ref = (Instance) i.next();
                if ("Node".equals(ref.getOrder().getName())) {
                    needsUpdate = true;
                    break;
                }
            }
            name = ins.getName();
            type = ins.getType().getName();
            if (isNode && IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                if (ctl.isFrameworkNode(map,ins)) {
                    throw new ResourceException(
                        "Cannot remove Node \"" + name + "\", because it is needed by CTL integration services.");
                }
            }

            // Remove it
            re.remove(map);
            logger.info("Removed instance " + re.getMaprefUri()
                        + " name: " + re.getResourceName() + " type: " + re.getResourceType());

        } catch (DepoException e) {
            logger.error("Failed removing instance: " + e.getMessage());
            throw new ResourceException("Failed removing instance: " + e.getMessage());
        }

        if ("Package".equals(order) && null != input.getPackageEntity()) {
            final PackageEntity pent = input.getPackageEntity();
            if (pent.getPackageDeleteRepoUrlSet()  && null != pent.getPackageRepoURL()) {

                DAVMgr dav = DAVFacility.instance();

                try {

                    if (dav.hasStoredResource(pent.getPackageRepoURL())) {
                        dav.removeStoredResource(pent.getPackageRepoURL());
                        logger.info("Removed WebDAV repository file, '" + pent.getPackageRepoURL()+"',"
                                +" during deletion of the following instance: "  + pent.toString());
                    }

                } catch (DepoException e) {
                    logger.error("Error when attempting to remove WebDAV repository file: " + e.getMessage(), e);
                }
            } 

        }

        if(isNode ||  needsUpdate){
            logger.debug("Node object was deleted, regenerating resources.properties");
            try {
                fireNodeUpdated(input.getProject());
            } catch (ResourceException e) {
                logger.error("Could not generate ResourcesFile.properties file after removing Node object: "
                             + e.getMessage(),
                             e);
            }
        }
        if(IntegrationService.isIntegrationEnabled()){
            CtlIntegration ctl = IntegrationService.instance();
            try {
                ctl.undeployObject(input.getFrameworkProject(), type, name);
            } catch (CtlIntegrationException e) {
                logger.warn("Unable to undeploy object: " + e.getMessage());
                logger.debug("Unable to undeploy object: " + e.getMessage(), e);
            }
        }



        return input;
    }
    
    /*
     * Storage Operations
     */
    
    public static Bean store(final Bean input) throws ResourceException {
        final ResourceEntity res = input.getResourceEntity();
        Access.store(res);
        input.setMaprefUri(res.getMaprefUri());

        return input;
    }

    /*
    * Storage Operations
    */

    /**
     * Store resources for a resource entity
     * @param res the resource entity
     * @return the maprefUri of the resource
     * @throws ResourceException
     */
    public static void storeResources(final ResourceEntity res) throws ResourceException {
        if (!(res instanceof AssemblyEntity)) {
            throw new ResourceException("Cannot store resources for a non-Assembly instance");
        }
        AssemblyEntity aes = (AssemblyEntity) res;
        AssemblyEntity a = new AssemblyEntity(aes.getMaprefUri());
        a.setResources(aes.getResources());
        a.setSelectedResources(aes.getSelectedResources());
        a.setSelectedSingletonInstanceMap(aes.getSelectedSingletonInstanceMap());
        storeResources(res.getProject(),
                       res.getMaprefUri(),
                       aes.getSelectedResources(),
                       aes.getSelectedSingletonInstanceMap().values(),
                       res.getAuthor(),
                       res.getComment());
    }

    public static void storeResourcesMulti(final String project,
                                           final String user,
                                           final String comment,
                                           java.util.Map entityMap,
                                           java.util.Map singletonMap) throws ResourceException {

        boolean didnode=false;
        ResourceChangeSet changes = new ResourceChangeSet();
        ExtMap map;
        try {
            map = MetadataFacility.instance().getProject(project, user, comment);
        } catch (DepoException e) {
            throw new ResourceException("Error getting project: " + e.getMessage(), e);
        }
        for (Iterator i = entityMap.keySet().iterator(); i.hasNext();) {
            String maprefUri = (String) i.next();
            Collection reslist = (Collection) entityMap.get(maprefUri);
            String[] resarray = (String[]) reslist.toArray(new String[reslist.size()]);
            Collection singletonResources;
            if (null != singletonMap.get(maprefUri)) {
                java.util.Map map1 = (java.util.Map) singletonMap.get(maprefUri);
                singletonResources = map1.values();
            } else {
                singletonResources=new ArrayList();
            }


            logger.debug("execute() resourceEntity.maprefUri: " + maprefUri);
            // if InstanceForm maprefUri prop is set but the ResourceEntity's is not then set from Form data.
            if (null == maprefUri) {
                throw new ResourceException("Resource maprefUri was null");
            }

            if (!"".equals(maprefUri) &&
                com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, maprefUri)) {
                logger.debug("Cannot modify instance: version history is locked");
                throw new ResourceException("Cannot modify instance " + maprefUri,
                                            new DepoException(DepoErrorCodes.VERSION_HISTORY_LOCKED,
                                                              "Version History is locked for maprefUri: " + maprefUri));
            } else {
                // Call the appropriate class/order specific validation and storage method
                Access.storeResources(project,
                                      maprefUri,
                                      resarray,
                                      singletonResources,
                                      user,
                                      comment,
                                      changes,
                                      false);
                Bean obj = Access.getInstance(maprefUri, project, new Bean(), true);
                if ("Node".equals(obj.getResourceOrder())) {
                    didnode = true;
                }
            }

        }

        if (didnode) {
            try {
                Access.fireNodeUpdated(project);

            } catch (ResourceException e) {
                logger.warn(e);
            }
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    logger.warn("Unable to process changes for CTL integration: " + e.getMessage());
                    logger.debug("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }
    }
    /**
     * Store resources for a resource entity
     *
     * @param project the project
     * @param maprefUri the maprefURI
     * @param resources the resources to add
     * @param singletonInstances the singleton resources
     * @param author the author name
     * @param comment the change comment 
     *
     *
     * @return the maprefUri of the resource
     *
     * @throws ResourceException
     */
    public static void storeResources(String project, String maprefUri, String[] resources, Collection singletonInstances, String author, String comment) throws ResourceException {
        storeResources(project, maprefUri, resources, singletonInstances, author, comment, null, true);
    }

    public static void storeResources(String project,
                                      String maprefUri,
                                      String[] resources,
                                      Collection singletonInstances,
                                      String author,
                                      String comment,
                                      ResourceChangeSet changes,
                                      boolean performDeployment) throws ResourceException {
        String order;
        String nname = null;
        HashSet oldresources = new HashSet();
        HashSet newresources = new HashSet();
        if(null==changes){
            changes = new ResourceChangeSet();
        }
        ExtMap map;
        try {
            map = MetadataFacility.instance().getProject(project, author, comment);

            final Instance inst = map.getInstance(Utility.instanceRef(maprefUri));
            order = inst.getType().getOrderName();
            if (!"Assembly".equals(order) && !"Deployment".equals(order) && !"Package".equals(order)
                && !"Node".equals(order)
                && !"Service".equals(order)
                && !"Mediator".equals(order)) {

                throw new ResourceException("Cannot store resources for a non-Assembly instance");
            }
            if("Node".equals(order)) {
                nname = inst.getName();
            }
            oldresources.addAll(inst.getResourcesProperty(Types.resources.getURI()));
//            final String[] resources = aes.getSelectedResources();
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

            if (null!=singletonInstances) {
                logger.debug("store selected singleton instances: " + singletonInstances.size());
                for (Iterator i = singletonInstances.iterator(); i.hasNext();) {
                    final String uri = (String) i.next();
                    if (null == uri || "".equals(uri.trim())) {
                        continue;
                    }
                    if (!uris.contains(uri)) {
                        final InstanceRef resInst = Utility.instanceRef(uri);
                        resourcesToSave.add(resInst);
                    }
                }
            }
            newresources.addAll(Mapper.beanMap("maprefUri", resourcesToSave));
            changes.resourcesChanged(maprefUri, oldresources, newresources);
            inst.setResources(map.getProp(Types.resources.getURI()), resourcesToSave);
            ReportAgent.logObjectInfo(maprefUri,
                                     map.getProject().getName(),
                                     author,
                                     inst.getResourceName(),
                                     inst.getResourceType(),
                                     "Update Object Resources",
                                     Constants.ActionType.UPDATE,
                                     comment);
        } catch (DepoException e) {
            throw new ResourceException("Failed to store resources for entity: " + e.getMessage(), e);
        }
        if (performDeployment && "Node".equals(order)) {
            try {
                Access.fireNodeUpdated(project);

            } catch (ResourceException e) {
                logger.warn(e);
            }
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    logger.warn("Unable to process changes for CTL integration: " + e.getMessage());
                    logger.debug("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }


    }
    public static Bean storeResources(final Bean input) throws ResourceException {
        final ResourceEntity res = input.getResourceEntity();
        String maprefUri = res.getMaprefUri();
        storeResources(res);
        input.setMaprefUri(maprefUri);
        Bean resultBean = Access.getInstance(input.getMaprefUri(), input.getFrameworkProject(), input, false);
        
        return input;
    }

    /**
     * Automatically add suggested referrers for the given URIs
     * @param project project name
     * @param uris list of URIs to add referrers for
     * @param author
     * @param comment
     * @throws ResourceException
     */
    public static void autoStoreSuggestedReferrers(String project, String[] uris, String author, String comment)
        throws ResourceException {
        try {
            autoStoreSuggestedReferrers(MetadataFacility.instance().getProject(project, author, comment), uris);
        } catch (DepoException e) {
            throw new ResourceException("Error getting ExtMap instance: " + e.getMessage(), e);
        }

    }

    /**
     * Automatically add suggested referrers for the given URIs
     *
     * @param map   the project map
     * @param uris    list of URIs to add referrers for
     *
     * @throws ResourceException
     */
    public static void autoStoreSuggestedReferrers(ExtMap map, String[] uris)
        throws ResourceException {
        try {
            for(int i=0;i<uris.length;i++){
                String uri = uris[i];
                Collection sug = map.getSuggestedReferrers(Utility.instanceRef(uri));
                for (Iterator j = sug.iterator(); j.hasNext();) {
                    String refuri = (String) j.next();
                    HashSet s = new HashSet();
                    s.add(Utility.instanceRef(uri));
                    map.addResources(Utility.instanceRef(refuri), s, true);
                }
            }
        } catch (DepoException e){
            throw new ResourceException("Could not store suggestions: " + e.getMessage(), e);
        }
    }

    /**
     * Automatically add suggested resources for the given URIs
     * @param project project name
     * @param uris list of URIs to add resources for
     * @param author
     * @param comment
     * @throws ResourceException
     */
    public static void autoStoreSuggestedResources(String project, String[] uris, String author, String comment)
        throws ResourceException {
        try {
            autoStoreSuggestedResources(MetadataFacility.instance().getProject(project, author, comment), uris);
        } catch (DepoException e) {
            throw new ResourceException("Error getting ExtMap instance: " + e.getMessage(), e);
        }
    }

    /**
     * Automatically add suggested resources for the given URIs
     *
     * @param map   the project map
     * @param uris    list of URIs to add resources for
     *
     * @throws ResourceException
     */
    public static void autoStoreSuggestedResources(ExtMap map, String[] uris) throws ResourceException {
        try {
            for (int i = 0; i < uris.length; i++) {
                String uri = uris[i];
                Collection sug = map.getSuggestedResources(Utility.instanceRef(uri));
                map.addResources(Utility.instanceRef(uri), Mapper.map(Utility.instanceRefMapper, sug), true);
            }
        } catch (DepoException e) {
            throw new ResourceException("Could not store suggestions: " + e.getMessage(), e);
        }
    }

    /**
     * Store all the referrers specified in the input entity map.
     * The entityMap contains mapping from URI of an entity, to a Collection of
     * URI Strings to be used for the referrers for that entity.
     * @param project
     * @param user
     * @param comment
     * @param entityMap
     * @throws ResourceException
     */
    public static void storeReferrersMulti(String project, String user, String comment, java.util.Map entityMap ) throws ResourceException{
        boolean isnode = false;
        ResourceChangeSet changes=new ResourceChangeSet();
        ExtMap map;
        try {
            map = MetadataFacility.instance().getProject(project, user, comment);
            for (Iterator i = entityMap.keySet().iterator(); i.hasNext();) {
                String uri = (String) i.next();
                Collection reslist = (Collection) entityMap.get(uri);
                ResourceEntity re = new ResourceEntity(uri);

                re.setSelectedReferrers((String[]) reslist.toArray(new String[reslist.size()]));

                String maprefUri = re.getMaprefUri();
                // if InstanceForm maprefUri prop is set but the ResourceEntity's is not then set from Form data.
                if (null == maprefUri) {
                    throw new ResourceException("Resource maprefUri was null");
                }


                if (null == project) {
                    throw new ResourceException("Project name not specified");
                }
                re.setProject(project);

                re.setAuthor(user);
                re.setComment(comment);

                Instance in = map.getInstance(re);
                HashSet oldrefs = new HashSet(Mapper.beanMap("maprefUri", in.getReferers()));
                HashSet newrefs = new HashSet(reslist);
                changes.referrersChanged(uri, oldrefs, newrefs);
                Access.storeReferrers(re);
                for (Iterator j = reslist.iterator(); j.hasNext();) {
                    String refuri = (String) j.next();
                    Instance inst = map.getInstance(Utility.instanceRef(refuri));
                    if("Node".equals(inst.getOrder().getName())){
                        isnode=true;
                    }

                }

            }
        } catch (DepoException e) {
            throw new ResourceException("Error storing multiple referrers: " + e.getMessage(), e);
        }
        if(isnode){
            try {
                Access.fireNodeUpdated(project);
            } catch (ResourceException e) {
                logger.warn(e);
            }
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    logger.warn("Unable to process changes for CTL integration: " + e.getMessage());
                    logger.debug("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }
    }
    /**
     * Store referrers for a resource entity
     *
     * @param res the resource entity
     *
     *
     * @throws ResourceException
     */
    public static void storeReferrers(final ResourceEntity res) throws ResourceException {
        storeReferrers(res.getProject(),
                       res.getMaprefUri(),
                       res.getSelectedReferrers(),
                       res.getAuthor(),
                       res.getComment());
        //if node, gen dep props
    }

    /**
     * Store referrers for a resource entity
     *
     * @param project the project name
     * @param maprefUri the mapref URI
     * @param refs the referrer URIs
     * @param author the author name
     * @param comment the change comment
     *
     * @throws ResourceException
     */
    public static void storeReferrers(String project, String maprefUri, String[] refs, String author, String comment) throws ResourceException {
        storeReferrers(project, maprefUri, refs, author, comment, null, true);
    }

    public static void storeReferrers(String project,
                                      String maprefUri,
                                      String[] refs,
                                      String author,
                                      String comment,
                                      ResourceChangeSet changes,
                                      boolean performDeployment) throws ResourceException {
        if(null==changes) {
            changes = new ResourceChangeSet();
        }
        ExtMap map;
        boolean didnode=false;
        try {
            map = MetadataFacility.instance().getProject(project, author, comment);

            Instance ins = map.getInstance(Utility.instanceRef(maprefUri));
            Collection oldrefs = ins.getReferers();
            HashSet refhash = new HashSet(Mapper.beanMap("maprefUri", oldrefs));
            ArrayList newRes = new ArrayList();
            newRes.add(Utility.instanceRef(maprefUri));

            //add any referrer that doesn't already exist
            for (int i = 0; i < refs.length; i++) {
                String uri = refs[i];
                if (refhash.contains(uri)) {
                    refhash.remove(uri);
                    continue;
                }
                if (com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, uri)) {
                    logger.warn("can't add referrer " + uri + ", history of referrer is locked");
                    continue;
                }
                InstanceRef instref = Utility.instanceRef(uri);
                map.addResources(instref, newRes, true);
                changes.resourceAdded(uri, maprefUri);
                Instance refinst = map.getInstance(instref);
                if("Node".equals(refinst.getOrder().getName())){
                    didnode=true;
                }
            }

            //remove any referrer that existed but wasn't in the list
            for (Iterator i = refhash.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                if (com.networkgps.itnav.version.Access.isObjectVersionHistoryLocked(project, uri)) {
                    logger.warn("can't remove referrer " + uri + ", history of referrer is locked");
                    continue;
                }
                InstanceRef instref = Utility.instanceRef(uri);
                map.removeResources(instref, newRes);
                changes.resourceRemoved(uri, maprefUri);
                Instance refinst = map.getInstance(instref);
                if ("Node".equals(refinst.getOrder().getName())) {
                    didnode = true;
                }
            }
            ReportAgent.logObjectInfo(maprefUri,
                                     map.getProject().getName(),
                                     author,
                                     ins.getResourceName(),
                                     ins.getResourceType(),
                                     "Update Object Referrers",
                                     Constants.ActionType.UPDATE,
                                     comment);
        } catch (DepoException e) {
            throw new ResourceException("Unable to store referrers for resource: " + e.getMessage(), e);
        }
        if (performDeployment && didnode) {
            try {
                Access.fireNodeUpdated(project);
            } catch (ResourceException e) {
                logger.warn(e);
            }
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    logger.warn("Unable to process changes for CTL integration: " + e.getMessage());
                    logger.info("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }

    }

    /**
     * Create an instance from a resource entity
     *
     * @param re a ResourceEntity
     * @param autoDefault if true, include the type's default resources when creating an Assembly-subtype object.
     *
     * @throws ResourceException
     */
    public static void createInstance(final ResourceEntity re, final boolean autoDefault) throws ResourceException {

        try {
            ExtMap map = MetadataFacility.instance().getProject(re.getProject(),
                                                                re.getAuthor(),
                                                                re.getComment());
            store(re, map, autoDefault);
        } catch (DepoException e) {
            logger.error("Failed storing instance: " + e.getMessage(), e);
            throw new ResourceException("Failed storing instance: " + e.getMessage(), e);
        }
    }
    /**
     * Stores the supplied ResourceEntity object
     *
     * @param re a ResourceEntity value
     *
     * @throws ResourceException
     */
    public static void store(final ResourceEntity re) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(re.getProject(),
                                                                re.getAuthor(),
                                                                re.getComment());
            store(re, map);
        } catch (DepoException e) {
            logger.error("Failed storing instance: " + e.getMessage(), e);
            throw new ResourceException("Failed storing instance: " + e.getMessage(), e);
        }
    }

    /**
     * Stores the supplied ResourceEntity object
     *
     * @param re a ResourceEntity value
     * @param map the map
     *
     * @throws ResourceException
     */
    public static void store(final ResourceEntity re, final ExtMap map) throws ResourceException {
        store(re, map, false);
    }

    /**
     * Stores the supplied ResourceEntity object
     *
     * @param re          a ResourceEntity value
     * @param map         the map
     * @param autoDefault if true, automatically include default resource objects for the type, when creating an
     *                    Assembly-subtype instance.
     *
     * @throws ResourceException
     */
    public static void store(final ResourceEntity re, final ExtMap map, final boolean autoDefault)
        throws ResourceException {
        store(re, map, autoDefault, true, true);
    }

    /**
     * Stores the supplied ResourceEntity object
     *
     * @param re          a ResourceEntity value
     * @param map         the map
     * @param autoDefault if true, automatically include default resource objects for the type, when creating an
     *                    Assembly-subtype instance.
     *
     * @throws ResourceException
     */
    public static void store(final ResourceEntity re, final ExtMap map, final boolean autoDefault, final boolean reload, final boolean gendeps)
        throws ResourceException {
        logger.debug("storing resource entity. name: " + re.getResourceName());
        try {

            logger.debug("Storing entity: " + re);
            boolean notexists = null == re.getMaprefUri();
            boolean isrename = false;
            if (!notexists) {
                final Instance originsta = map.getInstance(re);
                isrename = !originsta.getResourceName().equals(re.getResourceName());
            }
            if (autoDefault && re.isAssembly() && notexists) {

                Collection defvals = map.getDefaultValues(Utility.propertyRef(Types.resources),
                                                          Utility.clsRef(re.getResourceType()));
                AssemblyEntity aent = (AssemblyEntity) re;
                if (null != defvals) {
                    if (null != aent.getSelectedResources() && aent.getSelectedResources().length > 0) {
                        HashSet ress = new HashSet(defvals);
                        ress.addAll(Arrays.asList(aent.getSelectedResources()));
                        defvals = ress;
                    }
                    aent.setSelectedResources((String[]) defvals.toArray(new String[defvals.size()]));
                }
            }
            re.store(map);
            if(reload) {
                re.load(map);
            }
            if (!notexists) {
                ReportAgent.logObjectInfo(re.getMaprefUri(),
                                         map.getProject().getName(),
                                         map.getDeltaContext().getAuthor(),
                                         re.getResourceName(),
                                         re.getResourceType(),
                                         "Update Object",
                                         Constants.ActionType.UPDATE,
                                         map.getDeltaContext().getComment());
            }
            logger.debug("Stored new entity: " + re.getMaprefUri());

            //XXX:start superficial meld code
            if (notexists) {

                String typename = re.getResourceType();
                Cls c = map.getCls(map.getTypeURI(typename));
                if (c.hasSuperclass(Utility.clsRef("Module"))) {
                    //automatically set the controller for the object if the
                    //module named by the type name exists

                    try {
                        ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
                        if (mbuilder.moduleExistsWithName(typename)) {
                            String moduleUri = mbuilder.getModuleUri(typename);
                            map.setProperty(Utility.instanceRef(re.getMaprefUri()),
                                            Types.controller_module,
                                            Utility.mapRef(moduleUri));
                        }
                    } catch (Exception e) {
                        logger.error("unable to set controller module for created instance: "
                                + re.getResourceName() + ", type: " + re.getResourceType()
                                + ". Exception message: " + e.getMessage(), e);
                    }

                }

            }
            //XXX:end superficial meld code

            if (isrename && gendeps) {
                //check whether the resources.properties file should be regenerated.

                String typename = re.getResourceType();
                Cls c = map.getCls(map.getTypeURI(typename));
                if (c.hasSuperclass(Utility.clsRef("Deployment"))) {
                    final Instance theinst = map.getInstance(re);
                    boolean shouldupdate = false;
                    for (Iterator i = theinst.getReferers().iterator(); i.hasNext();) {
                        Instance ref = (Instance) i.next();
                        if ("Node".equals(ref.getOrder().getName())) {
                            shouldupdate = true;
                            break;
                        }
                    }
                    if (shouldupdate) {
                        ResourcesFile.generateFile(re.getProject());
                    }
                }
            }
            //check if the instance was a node, and if so generate the node properties
            final Instance instb = map.getInstance(re);
            if (gendeps || "Node".equals(instb.getOrder().getName())) {
                generateNodesDatafile(re.getProject());
            }

        } catch (DepoException e) {
            logger.error("Failed storing instance: "
                                + re.getResourceName() + ", type: " + re.getResourceType()
                                + ". Exception message: " + e.getMessage(), e);
            throw new ResourceException("Failed storing instance: "
                    + re.getResourceName() + ", type: " + re.getResourceType()                    
                    + ". Exception message: " + e.getMessage(), e);
        }
    }

    /**
     * setInstanceLocked sets the locked state of the version history for the instance.
     *
     * @param input  the Bean representing the Instance
     * @param locked true to lock the version history, false to unlock
     *
     * @return the bean
     *
     * @throws ResourceException if a {@link DepoException} is thrown by the {@link ExtMap}
     * @throws ResourceException if the locked state is already set to the same state
     */
    public static Bean setInstanceLocked(Bean input, boolean locked) throws ResourceException {
        ResourceEntity re = input.getResourceEntity();
        if (re == null || re.getMaprefUri() == null) {
            throw new ResourceException("Input parameter invalid");
        }
        String maprefUri = re.getMaprefUri();
        String author = re.getAuthor();
        String comment = re.getComment();
        logger.debug(
            "setting lock for instance, '" + maprefUri + "', in project, '" + input.getFrameworkProject() + "', to: " + locked);
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, comment);
            InstanceRef in = Utility.instanceRef(maprefUri);
            map.setVersionHistoryLocked(in, locked);
            re.load(map);
            input.setMaprefUri(re.getMaprefUri());
            input.setResourceType(re.getResourceType());
            input.setResourceName(re.getResourceName());
            input.setResourceOrder(re.getResourceOrder());
        } catch (DepoException e) {
            throw new ResourceException("Failed setting history locked state for instance: " + e.getMessage(), e);
        }
        return input;
    }


    private static Comparator ordering = null;

    /**
     * Return a comparator comparing instance beans first on order, then type, the resource name.  This is the canonical
     * comparator for lists of instances.
     */
    public static Comparator instancesOrdering() {
        if (ordering == null) {
            Comparator c1 = com.networkgps.itnav.classes.Access.typesOrdering();
            Comparator c2 = new ResourceNameComparator();
            /*
            Comparator c3 = new Comparator() {
                public int compare(Object o, Object o1) {
                    return ((Bean) o).getMaprefUri().compareTo(((Bean) o1).getMaprefUri());
                }
            };*/
            ordering = new AppendingComparator(c1, c2);
            //ordering = new AppendingComparator(ordering, c3);
        }
        return ordering;

    }


    /**
     * Returns a collection of Beans sorted by their appropriate ordering.
     */
    public static Collection sortedBeanList(Collection beans) {
        TreeSet ts = new TreeSet(instancesOrdering());
        ts.addAll(beans);
        return ts;
    }

    public static String getMaprefUri(String resourceName, String resourceType, String project) throws ResourceException {
        ExtMap map;
        String mapref;
        try {
            map = MetadataFacility.instance().getProject(project);
            Collection found = map.getInstances(resourceType,resourceName);
            if (found.size() == 1) {
                final Iterator iter = found.iterator();
                final Instance inst = (Instance) iter.next();
                mapref = inst.getMaprefUri();
            } else {
                throw new ResourceException("found "+(found.size()>1? "more than one object" : "no objects")+" with name '" + resourceName
                                            + "' and type '" + resourceType + "'");
            }
        } catch (DepoException e) {
            throw new ResourceException("Failed getting maprefuri of object. " + e.getMessage());
        }
        return mapref;
    }

    /**
     * Creates a new Reference object then updaes the AssemblyEntity object with a new ReferenceBean.
     *
     * @param rb
     * @param assembly
     *
     * @throws ResourceException
     */
    public static void addReference(final ReferenceBean rb,
                                    final AssemblyEntity assembly,
                                    String author,
                                    String comment) throws ResourceException {
        final ExtMap map;
        try {
            map = MetadataFacility.instance().getProject(rb.getFrameworkProject(), author, comment);
            final InstanceRef inst = Utility.instanceRef(assembly.getMaprefUri());
            if (map.instanceExists(inst)) {
                final Reference ref = map.addReference(rb, inst);
                rb.setMaprefUri(ref.getMaprefUri());
                logger.error("Access.addReference(): created new Reference: " + ref.getMaprefUri());
            } else {
                throw new ResourceException("Assembly object does not exist in map: " + inst.getMaprefUri()
                                            + " for project: " + rb.getFrameworkProject());
            }
        } catch (DepoException e) {
            throw new ResourceException("Failed adding new Reference: " + e.getMessage());
        }
        logger.error("Access.addReference(): adding new ReferenceBean to assembly");
        assembly.updateReferences(rb);
    }

    /**
     * Updates an existing Reference
     *
     * @param rb
     *
     * @throws ResourceException
     */
    public static void updateReference(final ReferenceBean rb, String author, String comment) throws ResourceException {
        final ExtMap map;
        try {
            map = MetadataFacility.instance().getProject(rb.getFrameworkProject(), author, comment);
            if (!map.referenceExists(rb)) {
                throw new ResourceException("Tried to update a reference that does not exist in map: " + rb);
            }
            map.updateReference(rb);
        } catch (DepoException e) {
            throw new ResourceException("Failed updating Reference: " + e.getMessage(), e);
        }
    }

    /**
     * Retruns the specified Reference object
     *
     * @param refRef the Reference ref
     * @param project     the project the Reference resides
     *
     * @return
     *
     * @throws ResourceException
     */
    public static ReferenceBean getReference(final ReferenceRef refRef, final String project) throws ResourceException {
        try {
            final ExtMap map = MetadataFacility.instance().getProject(project);
            final Reference ref = map.getReference(refRef);
            final ReferenceBean rb = new ReferenceBean();
            rb.setFrameworkProject(project);
            rb.fill(ref);
            return rb;
        } catch (DepoException e) {
            throw new ResourceException("Failed getting Reference: " + e.getMessage(), e);
        }
    }

    /**
     * Deletes the specifed Reference from the map
     *
     * @param rb the Refeerence to remove
     *
     * @throws ResourceException
     */
    public static void removeReference(final ReferenceBean rb, String username, String comment)
        throws ResourceException {
        try {
            final ExtMap map = MetadataFacility.instance().getProject(rb.getFrameworkProject(), username,
                                                                      comment);
            logger.debug("calling map.deleteReference(" + rb + ")");
            map.deleteReference(rb);
        } catch (DepoException e) {
            throw new ResourceException("Failed removing Reference: " + e.getMessage(), e);
        }
    }


    /**
     * Add the selectedResources for the AssemblyEntity as resources to the entity. .
     * @param ae the AssemblyEntity bean
     * @throws ResourceException
     */
    public static void addResources(final AssemblyEntity ae) throws ResourceException {
        addResources(ae, false);
    }

    /**
     * Add the selectedResources for the AssemblyEntity as resources to the entity.
     * @param ae the AssemblyEntity bean
     * @param replaceSingletons if true, replace existing singleton-constraint resources with new ones from the selectedResources, rather than failing.
     * @throws ResourceException
     */
    public static void addResources(final AssemblyEntity ae, boolean replaceSingletons) throws ResourceException {
        try {
            logger.debug("calling map for project: " + ae.getProject());
            final ExtMap map = MetadataFacility.instance().getProject(ae.getProject(), ae.getAuthor(),
                                                                      ae.getComment());
            final Instance instance = map.getInstance(Utility.instanceRef(ae.getMaprefUri()));
            /**
             * merge in resources
             */
            logger.debug("calling addResources() with #selectedResources: "
                         + ae.getSelectedResources().length);
            map.addResources(instance, Utility.toInstanceRefs(ae.getSelectedResources()), true, replaceSingletons);
        } catch (DepoException e) {
            throw new ResourceException("Failed adding  resources: " + e.getMessage(), e);
        }
    }

    public static void removeResources(final AssemblyEntity ae) throws ResourceException {
        try {
            final ExtMap map = MetadataFacility.instance().getProject(ae.getProject(), ae.getAuthor(),
                                                                      ae.getComment());
            final Instance instance = map.getInstance(Utility.instanceRef(ae.getMaprefUri()));
            /**
             * remove the resources
             */
            map.removeResources(instance, Utility.toInstanceRefs(ae.getSelectedResources()));
        } catch (DepoException e) {
            throw new ResourceException("Failed removing  resources: " + e.getMessage(), e);
        }
    }

    /**
     * Checks an array of URIs, if any are Nodes, then generateDeploymentProperties is called.
     * @param project
     * @param uris
     * @return true if a node was found
     * @throws ResourceException if DepoException occurs
     */
    public static boolean checkAndGenerateDeploymentProperties(final String project, final String[] uris) throws ResourceException {
        boolean isnode=false;
        try {
            final ExtMap map = MetadataFacility.instance().getProject(project);
            for (int i = 0; i < uris.length; i++) {
                final String refuri = uris[i];
                if (map.instanceExists(Utility.instanceRef(refuri))) {
                    final Instance inst = map.getInstance(Utility.instanceRef(refuri));
                    if ("Node".equals(inst.getOrder().getName())) {
                        isnode = true;
                        break;
                    }
                }else{
                    //possibly was a node that was deleted
                    isnode=true;
                    break;
                }

            }
        } catch (DepoException e) {
            throw new ResourceException("Error checking referrers: " + e.getMessage(), e);
        }
        if(isnode){
            try{
                fireNodeUpdated(project);
            } catch (ResourceException e){
                logger.warn(e);
            }
        }
        return isnode;
    }

    /**
     * Returns an EntityResultSet, containing the ClassDefImpl objects that are the result. 
     * @param input
     * @return
     * @throws ResourceException
     */
    public static Object colonyGetAllowedTypes(GetAllowedTypes input) throws ResourceException {

        logger.debug("colonyGetAllowedTypes: " + input.getMaprefUri());
        String project = input.getProject();
        PropertyRef directionProp = input.isResources() ?
                                    Utility.propertyRef(Types.resources) :
                                    Utility.propertyRef(Types.referrers);
        PropertyRef reverseProp= input.isResources() ?
                                 Utility.propertyRef(Types.referrers) :
                                 Utility.propertyRef(Types.resources);
        final boolean objectsCheck = input.isCheckObjects();

        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            Instance i = map.getInstance(Utility.instanceRef(input.getMaprefUri()));
            Cls c = i.getType();
            Collection supers = map.getSuperclasses(c);
            supers.add(c);
            HashSet superUris = new HashSet(Mapper.beanMap("maprefUri", supers));

            Collection allwed = map.getAllowedClses(directionProp, c);

            Collection singleton = map.getSingletonAllowedClses(directionProp, c);
            ArrayList allallowed=new ArrayList(allwed);
            allallowed.addAll(singleton);
            Cls subclassCheck=null;
            logger.debug("restrictToSubclass: " + input.getRestrictToSubclass());
            if(null!=input.getRestrictToSubclass()){
                subclassCheck = map.getCls(map.getTypeURI(input.getRestrictToSubclass()));
            }
            EntityResultSet resset = new EntityResultSet();

            HashMap hash = new HashMap();
            for (Iterator j = allallowed.iterator(); j.hasNext();) {
                Cls cls = (Cls) j.next();
                Collection refs = map.getSubClsList(cls);
                ArrayList l = new ArrayList(refs);
                l.add(cls);
                logger.debug("Checking allowed class: " + cls.getName());
                for (Iterator k = l.iterator(); k.hasNext();) {
                    ClsMapRef ref = (ClsMapRef) k.next();
                    if (!hash.containsKey(ref.getMaprefUri())) {
                        logger.debug("Checking allowed cls subtype: " + ref.getName());

                        Cls refcls = map.getCls(ref.getMaprefUri());


                        if(null!=subclassCheck){
                            Collection refsupers = map.getSuperclasses(refcls);
                            refsupers.add(refcls);
                            HashSet refsuperUris = new HashSet(Mapper.beanMap("maprefUri", refsupers));
                            if(!refsuperUris.contains(subclassCheck.getMaprefUri())){
                                logger.debug("Not allowed subclass("+subclassCheck.getName()+"): " + ref.getName());
                                continue;

                            }
                        }

                        Collection allowedRefs = map.getAllowedClses(reverseProp, refcls);
                        boolean allowed = false;
                        for (Iterator m = allowedRefs.iterator(); m.hasNext();) {
                            Cls allowedRef = (Cls) m.next();
                            if (superUris.contains(allowedRef.getMaprefUri())) {
                                allowed = true;
                                logger.debug("Allowed reverse: " + ref.getName());
                                break;
                            }
                        }
                        Collection singleallowedRefs = map.getSingletonAllowedClses(reverseProp, refcls);
                        for (Iterator m = singleallowedRefs.iterator(); m.hasNext();) {
                            Cls allowedRef = (Cls) m.next();
                            if (superUris.contains(allowedRef.getMaprefUri())) {
                                allowed = true;
                                logger.debug("Allowed reverse singleton: " + ref.getName());
                                break;
                            }
                        }

                        if(!allowed){
                            logger.debug("Not allowed reverse: " + ref.getName());
                            continue;
                        }
                        if(objectsCheck){
                            Collection instances = map.getInstances(refcls);
                            if (null==instances || 0 == instances.size()) {
                                allowed = false;
                                logger.debug("Not allowed (no objects): " + ref.getName());
                            }
                        }
                        if (!allowed) {
                            continue;
                        }
                        com.networkgps.itnav.classes.Bean cbean =
                            com.networkgps.itnav.classes.Access.getCls(map, refcls, project);

                        hash.put(ref.getMaprefUri(), cbean.colonyResult());
                        logger.debug(
                            "adding result: " + cbean.getResourceType() + ", superclass: "
                            + cbean.getResourceSupertype());
                    }
                }

            }
            HashMap resMap = new HashMap();
            int count = 0;
            for (Iterator j = hash.values().iterator(); j.hasNext(); count++) {
                Object o = j.next();
                resMap.put("result." + count + ".default", o);
            }
            resset.setResultSet(resMap);

            return resset;

        } catch (DepoException e) {
            throw new ResourceException("Error checking referrers: " + e.getMessage(), e);
        }
    }

    public static void generateYAWL(final GenerateYAWL input) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getProject());
            

        } catch (DepoException e) {
            throw new ResourceException("Error checking referrers: " + e.getMessage(), e);
        }
    }
    public static IModel generateProcessModel(final GenerateProcessModel input) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getProject());
            ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
            MappingSource deployments = ResourcesFile.getMappingSource();
            ModelGenerator gen=new ModelGeneratorImpl(map, mbuilder, input.getProject(), deployments);

            IModel model = gen.generate(input.getMaprefUri(), input.getCommandName(), input.getNodeName());
            return model;
        } catch (DepoException e) {
            throw new ResourceException("Error generating process model: " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            throw new ResourceException("Error generating process model: " + e.getMessage(), e);
        } catch (ModelGeneratorException e) {
            throw new ResourceException("Error generating process model: " + e.getMessage(), e);
        }
    }

    /**
     * Generate a Project.xml formatted document given the input options, using Type/Module context view defaults.
     * @param options the input options.  Type/Module context view is used by default for the target instance
     * @return Document object containing the project.xml document.
     * @throws ResourceException if an error occurs
     */
    public static Document generateProjectXML(final GenerateProjectXML options) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(options.getFrameworkProject());
            if(null==options.getDirectionConstraint()||0==options.getProximityConstraint()) {
                //acquire view information from the Type definition.
                Instance in = map.getInstance(options);
                ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
                if (mbuilder.moduleExists(mbuilder.getModuleUri(in.getResourceType()))) {
                    Module m = mbuilder.getModule(mbuilder.getModuleUri(in.getResourceType()));
                    if (null == options.getDirectionConstraint()) {
                        options.setDirectionConstraint(m.getDirectionConstraint());
                    }
                    if (0 == options.getProximityConstraint()) {
                        options.setProximityConstraint(m.getProximityConstraint());
                    }
                } else {
                    options.setDirectionConstraint("internal");
                    options.setProximityConstraint(1);
                }
            }
            
            return ProjectDocumentGenerator.getProjectDocument(map, options);
        } catch (DepoException e) {
            throw new ResourceException("Error generating project model: " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            throw new ResourceException("Error generating project model: " + e.getMessage(), e);
        } catch (MbuilderException e) {
            throw new ResourceException("Error generating project model: " + e.getMessage(), e);
        }

    }

    /**
     * Generate a collection of process models for the given input.  Generates process models for every
     * available command for the input entity.
     * @param input
     * @return
     * @throws ResourceException
     */
    public static Collection generateProcessModelSet(final GenerateProcessModel input) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getProject());
            ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
            MappingSource deployments = ResourcesFile.getMappingSource();
            ModelGenerator gen=new ModelGeneratorImpl(map, mbuilder, input.getProject(), deployments);

            Instance i = map.getInstance(Utility.instanceRef(input.getMaprefUri()));
            Module mod = mbuilder.getModule(mbuilder.getModuleUri(i.getTypeRep().getName()));
            Collection cmds = mod.getCommands();
            ArrayList modelList = new ArrayList();
            for (Iterator j = cmds.iterator(); j.hasNext() ;) {
                Command cmd = (Command) j.next();
                IModel model = gen.generate(input.getMaprefUri(), cmd.getName(), input.getNodeName());
                modelList.add(model);
            }
            return modelList;
        } catch (DepoException e) {
            throw new ResourceException("Error generating process model: " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            throw new ResourceException("Error generating process model: " + e.getMessage(), e);
        } catch (ModelGeneratorException e) {
            throw new ResourceException("Error generating process model: " + e.getMessage(), e);
        } catch (MbuilderException e) {
            throw new ResourceException("Error generating process model: " + e.getMessage(), e);
        }
    }

    /**
     * An exception with an entire batch request set.
     */
    public static class BatchProcessingException extends Exception {
        public BatchProcessingException() {
            super();
        }

        public BatchProcessingException(String s) {
            super(s);
        }

        public BatchProcessingException(String s, Throwable throwable) {
            super(s, throwable);
        }

        public BatchProcessingException(Throwable throwable) {
            super(throwable);
        }
    }
    /**
     * An exception with a particular batch request.  Includes the BatchRequest object.
     */
    public static class BatchRequestException extends BatchProcessingException{
        private BatchRequest batchRequest;
        public BatchRequestException(BatchRequest request) {
            super();
            this.batchRequest=request;
        }

        public BatchRequestException(BatchRequest request,String s) {
            super(s);
            this.batchRequest = request;
        }

        public BatchRequestException(BatchRequest request,String s, Throwable throwable) {
            super(s, throwable);
            this.batchRequest = getBatchRequest();
        }

        public BatchRequestException(BatchRequest request,Throwable throwable) {
            super(throwable);
            this.batchRequest = getBatchRequest();
        }

        public BatchRequest getBatchRequest() {
            return batchRequest;
        }
    }

    /**
     * Processes a batch request using Properties formatted input.
     *
     * @param project project name
     * @param author author name
     * @param comment change comment
     * @param input the properties input.
     * @throws BatchProcessingException
     */
    public static void colonyBatchProcess(String project, String author, String comment, Properties input) throws BatchProcessingException {
        BatchRequestSet brset = BatchRequestSet.fromProperties(input);
        batchProcess(project, author, comment, brset);
    }

    /**
     * Processes a batch request.  The BatchRequestSet describes the set of batch request operations.
     * @param project
     * @param author
     * @param comment
     * @param batchSet
     * @throws BatchProcessingException
     */
    public static void batchProcess(String project, String author, String comment, BatchRequestSet batchSet) throws BatchProcessingException {
        if(batchSet.getRequests().size()<1){
            throw new BatchProcessingException("No operations found in batch request set: " + batchSet);
        }
        logger.debug("Processing " + batchSet.getRequests().size() + " requests");

        long time = System.currentTimeMillis();
        long gentime=0, genfinish = 0;
        HashSet modifiedUris = new HashSet();
        ArrayList times = new ArrayList();
        try {
            ExtMap map = MetadataFacility.instance().getProject(project, author, comment);
            long transend = 0;
            logger.debug("starting transaction");
            long transstart = System.currentTimeMillis();
            map.beginWriteMap();
            map.beginWriteType();
            map.beginWriteObject();
            long transstartfin = System.currentTimeMillis();
            boolean commit = false;
            boolean genprops = false;
            try {


                for (Iterator i = batchSet.getRequests().iterator(); i.hasNext();) {
                    BatchRequest request = (BatchRequest) i.next();
                    long start = System.currentTimeMillis();
                    if (processBatchRequest(map, request, modifiedUris)) {
                        genprops = true;
                    }
                    long end = System.currentTimeMillis();
                    times.add(new Object[]{
                        request.getOperation(),
                        new Long(end - start)
                    });
                }

                if (genprops || modifiedUris.size() > 0) {
                    gentime = System.currentTimeMillis();
                    if (genprops) {
                        try {
                            fireNodeUpdated(map.getProject().getName());
                        } catch (ResourceException e) {
                            logger.error("Error generating deployment properties: " + e.getMessage(), e);
                        }
                    } else {
                        checkAndGenerateDeploymentProperties(map.getProject().getName(),
                                                             (String[]) modifiedUris.toArray(new String[modifiedUris.size()]));

                    }
                    genfinish = System.currentTimeMillis();

                }
                commit = true;
                transend = System.currentTimeMillis();
            } finally {
                map.endWriteObject(commit);
                map.endWriteType(commit);
                map.endWriteMap(commit);
            }
            long fintime = System.currentTimeMillis();

            int i=0;
            HashMap opTimes = new HashMap();
            for (Iterator iterator = times.iterator(); iterator.hasNext();i++) {
                Object[] objects = (Object[]) iterator.next();
                logger.debug("batchProcess"+time+","+i+","+objects[0]+","+objects[1]);
                long[] optime;
                if(opTimes.containsKey(objects[0])) {
                    optime = (long[])  opTimes.get(objects[0]);
                    optime[0] += ((Long) objects[1]).longValue();
                    optime[1]++;
                }else {
                    opTimes.put(objects[0], new long[]{((Long) objects[1]).longValue(), 1L});
                }
            }
            logger.debug("batchProcess: finished transaction: " + (fintime - time)
                         + "ms.");
            logger.debug("batchProcess: genprops: " + (genfinish - gentime) + "ms");
            logger.debug("batchProcess: write models: " + (fintime - transend));
            logger.debug("batchProcess: read models: " + (transstartfin - transstart) + "ms");
            long tot=0;
            logger.debug("operation, avg, total, count");

            for (Iterator iterator = opTimes.keySet().iterator(); iterator.hasNext();) {
                String op = (String) iterator.next();
                long[] longs = (long[]) opTimes.get(op);
                float avg = longs[0] / (float) longs[1];
                logger.debug(op + ", " + avg + "," + longs[0] + ",  " + longs[1]);
                tot += longs[0];

            }
            logger.debug("batchProcess: operations total time: " + tot + "ms");
        } catch (ResourceException e) {
            throw new BatchProcessingException(
                "Unable to Generate Deployment properties: " + e.getMessage(), e);

        } catch (DepoException e) {
            throw new BatchProcessingException("Unable to perform batch operations: " + e.getMessage(), e);
        }

    }

    /**
     * Processes a batch request operation.
     * Available operations: <br>
     * <ul>
     * <li>createObject: creates a new entity using the entity properties supplied as parameters (one for each set of properties parameters)</li>
     * <li>updateObject: updates an existing entity using the entity properties supplied as parameters (one for each set of properties parameters).  Requires a maprefUri property.</li>
     * <li>removeResources: removes the supplied resources from an entity.  entity Uri is the "maprefUri" parameter property. resources are every "resourceUri.*" parameter property.  </li>
     * <li>addResources: adds the supplied resources to an entity.  entity Uri is the "maprefUri" parameter property. resources are every "resourceUri.*" parameter property.  </li>
     * <li>setResources: sets the supplied resources for an entity.  entity Uri is the "maprefUri" parameter property. resources are every "resourceUri.*" parameter property.  </li>
     * </ul>
     * @param map
     * @param request
     * @throws BatchRequestException
     */
    private static boolean processBatchRequest(ExtMap map, BatchRequest request, Collection modifiedUris) throws BatchRequestException {
        String operation = request.getOperation();
        logger.debug("Request: " + request);
        boolean nodedeleted=false;
        if(BATCH_CREATE_OBJECT.equals(operation)) {
            store_batchRequest(map, request, true, modifiedUris);
        }else if (BATCH_UPDATE_OBJECT.equals(operation)) {
            store_batchRequest(map, request, false, modifiedUris);
        }else if(BATCH_DELETE_OBJECT.equals(operation)) {
            nodedeleted = delete_batchRequest(map, request, modifiedUris);
        }else if(BATCH_REMOVE_RESOURCES.equals(operation)){
            changeResources_batchRequest(map, request, false, false, modifiedUris);
        }else if(BATCH_ADD_RESOURCES.equals(operation)){
            changeResources_batchRequest(map, request, true, true, modifiedUris);
        } else if (BATCH_SET_RESOURCES.equals(operation)) {
            changeResources_batchRequest(map, request, true, false, modifiedUris);

        }else{
            throw new BatchRequestException(request, "Unknown operation: " + operation);
        }
        return nodedeleted;
    }

    /**
     * Change the set of resources of an entity somehow.  Either adds the resources, or removes them, and optionally merges with existing resources if an add operation
     *
     * @param map
     * @param request
     * @param add true to add the parameter resources to the entity, false to remove them from the entity.
     * @param addMerged true to merge the resources when adding, false to replace the resources when adding.
     * @throws BatchRequestException
     */
    private static void changeResources_batchRequest(ExtMap map, BatchRequest request, boolean add, boolean addMerged, Collection modifiedUris) throws BatchRequestException {


        Collection params = request.getParameters();
        if (params.size() < 1) {
            throw new BatchRequestException(request, "Expected a properties parameter");
        }
        HashMap pairings=new HashMap();
        for (Iterator i = params.iterator(); i.hasNext();) {
            Object param = i.next();
            if (!(param instanceof Properties)) {
                throw new BatchRequestException(request, "Expected a properties parameter");
            }
            Properties beanprops = (Properties) param;
            String maprefUri = beanprops.getProperty("maprefUri");
            HashSet removeUris;
            if(null==pairings.get(maprefUri)){
                removeUris=new HashSet();
                pairings.put(maprefUri, removeUris);
            }else{
                removeUris=(HashSet) pairings.get(maprefUri);
            }
            for (Iterator j = beanprops.keySet().iterator(); j.hasNext();) {
                String key = (String) j.next();
                if(key.startsWith("resourceUri.")){
                    removeUris.add(beanprops.getProperty(key));
                }
            }
        }
        for(Iterator i = pairings.keySet().iterator();i.hasNext();){
            String maprefUri = (String) i.next();
            Collection removeUris = (Collection) pairings.get(maprefUri);
            try {
                if(add){
                    map.addResources(Utility.instanceRef(maprefUri),
                                     Utility.instanceRefMapper.apply(removeUris),
                                     addMerged);

                }else{
                    map.removeResources(Utility.instanceRef(maprefUri), Utility.instanceRefMapper.apply(removeUris));
                }
                modifiedUris.add(maprefUri);

            } catch (DepoException e) {
                throw new BatchRequestException(request, "Error performing request: " + e.getMessage(), e);
            }

        }
    }


    /**
     * process a batchrequest for a "createObject" or "updateObject" operation.
     * The batchrequest parameters should be Properties and have all of the properties needed for
     * a ResourceEntity.
     * @param request
     * @param createObject if true, create a new object, otherwise update the object using the maprefUri property
     * @throws BatchRequestException
     */
    private static void store_batchRequest(ExtMap map, BatchRequest request, boolean createObject, Collection modifiedUris) throws BatchRequestException {

        Collection params = request.getParameters();
        if(params.size()<1){
            throw new BatchRequestException(request, "Expected a properties parameter");
        }
        for(Iterator i = params.iterator();i.hasNext();){
            Object param = i.next();
            if(!(param instanceof Properties)){
                throw new BatchRequestException(request, "Expected a properties parameter");
            }
            Properties beanprops = (Properties) param;
            String mapref = beanprops.getProperty("maprefUri");
            if ((null == mapref || "".equals(mapref.trim())) && !createObject) {
                throw new BatchRequestException(request, "maprefUri required");
            }else if(createObject){
                mapref=null;
                beanprops.remove("maprefUri");
            }
            String order = beanprops.getProperty("resourceOrder");
            try {
                ResourceEntity ent = ResourceEntity.instanceForOrder(mapref, order);
                BeanUtils.populate(ent, beanprops);
                if (beanprops.containsKey("selectedResourceTags")
                        && !"Setting".equals(order)) {
                    final String propVal = beanprops.getProperty("selectedResourceTags");
                    final AssemblyEntity ae = (AssemblyEntity)ent;
                    ae.setResourceTags(propVal.split("\\s*,\\s*"));
                }
                logger.debug("Storing entity: " + ent);

                Access.store(ent, map, true, false, false);
                modifiedUris.add(mapref);
            } catch (IllegalAccessException e) {
                throw new BatchRequestException(request, "Error populating bean: "+e.getMessage(),e);
            } catch (InvocationTargetException e) {
                throw new BatchRequestException(request, "Error populating bean: " + e.getMessage(), e);
            } catch (ResourceException e) {
                throw new BatchRequestException(request, "Error populating bean: " + e.getMessage(), e);
            }
        }
    }

    /**
     * process a batchrequest for a "deleteObject"  operation.
     * The batchrequest parameters should be Properties and have one property named "maprefUri" per
     * properties parameter.
     * @param request the batch request
     * @param map the project map
     * @param modifiedUris a Collection of URIs which have been modified by other batch operations
     * @throws BatchRequestException
     */
    private static boolean delete_batchRequest(ExtMap map, BatchRequest request, Collection  modifiedUris) throws BatchRequestException {

        Collection params = request.getParameters();
        if(params.size()<1){
            throw new BatchRequestException(request, "Expected a properties parameter");
        }
        HashSet uris = new HashSet();
        boolean isnode = false;
        try {
            for (Iterator i = params.iterator(); i.hasNext();) {
                Object param = i.next();
                if (!(param instanceof Properties)) {
                    throw new BatchRequestException(request, "Expected a properties parameter");
                }
                Properties beanprops = (Properties) param;
                String mapref = beanprops.getProperty("maprefUri");
                if (null == mapref) {
                    throw new BatchRequestException(request, "maprefUri required");
                }
                InstanceRef ref = Utility.instanceRef(mapref);
                if(map.instanceExists(ref)){
                    uris.add(ref);
                    Instance inst = map.getInstance(ref);
                    if ("Node".equals(inst.getOrder().getName())) {
                        isnode=true;
                    }
                }else {
                    logger.warn("batchRequest: deleteObject: Instance does not exist: " + mapref);
                }

            }
            logger.debug("Deleting instances: " + uris);
            for (Iterator i = uris.iterator(); i.hasNext();) {
                InstanceRef ref = (InstanceRef) i.next();
                map.deleteInstance(ref);
                modifiedUris.add(ref.getMaprefUri());
            }
        } catch (DepoException e) {
            throw new BatchRequestException(request, "Error deleting instances: " + e.getMessage(), e);
        }
        return isnode;
    }
    /**
     * An Exception with a DependencyChange request.  Contains a Properties object describing the dependency tree that
     * caused the exception.
     */
    public static class DependencyChangeException extends Exception{
        private Properties props;

        public DependencyChangeException(Properties props) {
            super();
            this.props = props;
        }

        public DependencyChangeException(Properties props,String s) {
            super(s);
            this.props=props;
        }

        public DependencyChangeException(Properties props, String s, Throwable throwable) {
            super(s, throwable);
            this.props=props;
        }

        public DependencyChangeException(Properties props,Throwable throwable) {
            super(throwable);
            this.props = props;
        }

        public Properties getProps() {
            return props;
        }
    }

    /**
     * DependencyTree manages a simplified 3-level tree with a single root:
     * 1 top-level entity (maprefUri, resourceName, resourceType)<br>
     * multiple Deployment entities (maprefUri, resourceName, resourceType)<br>
     * each deployment may have multiple dependencies and stores the dependency as (uri,name,type), organized by type.
     */
    private static class DependencyTree {
        private String maprefUri;
        private String resourceName;
        private String resourceType;
        private HashSet deploymentUris;
        private HashMap deploymentNames;
        private HashMap deploymentTypes;
        private HashMap deploymentDependencies;
        /**
         * Create the tree rooted at the given entity.
         * @param maprefUri entity URI
         * @param name entity Name
         * @param type entity Type
         */
        public DependencyTree(String maprefUri, String name, String type){
            this.resourceName=name;
            this.resourceType=type;
            this.maprefUri = maprefUri;
            deploymentUris=new HashSet();
            deploymentNames=new HashMap();
            deploymentTypes=new HashMap();
            deploymentDependencies = new HashMap();
        }

        /**
         * Add a deployment dependency of the root.
         * @param maprefUri deployment URI
         * @param resourceName deployment Name
         * @param resourceType deployment Type
         */
        public void addDeployment(String maprefUri, String resourceName, String resourceType){
            deploymentUris.add(maprefUri);
            deploymentNames.put(maprefUri, resourceName);
            deploymentTypes.put(maprefUri, resourceType);
        }
        /**
         * Add a dependency of a deployment
         * @param deploymentUri
         * @param depUri
         * @param depName
         * @param depType
         */
        public void addDependency(String deploymentUri, String depUri, String depName, String depType){
            HashMap map = new HashMap();
            map.put("name", depName);
            map.put("type", depType);
            if(null==deploymentDependencies.get(deploymentUri)){
                deploymentDependencies.put(deploymentUri, new HashMap());
            }
            HashMap dep = (HashMap) deploymentDependencies.get(deploymentUri);
            dep.put(depUri, map);
        }

        /**
         * Generate the properties to describe the dependency tree.
         * @param props Properties object where properties will be added
         * @param prefix a string prefix to prepend to all property names used.  should not end in ".".
         */
        public void addProperties(Properties props, String prefix){
            StringBuffer countlist = new StringBuffer();
            int uncount = 0;
            HashSet deploymentsUsed=new HashSet();
            for (Iterator i = deploymentUris.iterator(); i.hasNext(); uncount++) {
                String depuri = (String) i.next();
                props.setProperty(prefix + "." + uncount + ".maprefUri", depuri);
                HashMap dependencymap = (HashMap) deploymentDependencies.get(depuri);
                if(null==dependencymap){
                    continue;
                }
                if(dependencymap.size()>0){
                    deploymentsUsed.add(depuri);
                }
                HashMap unmatchedtypes = new HashMap();
                for (Iterator j = dependencymap.keySet().iterator(); j.hasNext();) {
                    String pkguri = (String) j.next();
                    HashMap pkgmap = (HashMap) dependencymap.get(pkguri);
                    String pkgname = (String) pkgmap.get("name");
                    String pkgtype = (String) pkgmap.get("type");
                    if(null==unmatchedtypes.get(pkgtype)){
                        unmatchedtypes.put(pkgtype, new HashSet());
                    }
                    HashSet pkgs = (HashSet) unmatchedtypes.get(pkgtype);
                    pkgs.add(pkgname);
                }

                StringBuffer tnames = new StringBuffer();
                for (Iterator j = unmatchedtypes.keySet().iterator(); j.hasNext();) {
                    String tname = (String) j.next();
                    if (tnames.length() > 0) {
                        tnames.append(",");
                    }
                    tnames.append(tname);
                }
                props.setProperty(prefix+"." + uncount + ".typeNames.list", tnames.toString());
                props.setProperty(prefix+"." + uncount + ".typeNames.size", Integer.toString(unmatchedtypes.size()));
                String entname = (String) deploymentNames.get(depuri);
                props.setProperty(prefix+"." + uncount + ".name", entname);
                String enttype = (String) deploymentTypes.get(depuri);
                props.setProperty(prefix+"." + uncount + ".resourceType", enttype);

                if (countlist.length() > 0) {
                    countlist.append(",");
                }
                countlist.append(Integer.toString(uncount));


                StringBuffer typenames = new StringBuffer();
                for (Iterator k = unmatchedtypes.keySet().iterator(); k.hasNext();) {
                    String pkgtype = (String) k.next();
                    Collection col = (Collection) unmatchedtypes.get(pkgtype);
                    StringBuffer buf = new StringBuffer();
                    for (Iterator j = col.iterator(); j.hasNext();) {
                        String name = (String) j.next();
                        if (buf.length() > 0) {
                            buf.append(",");
                        }
                        buf.append(name);
                    }
                    props.put(prefix + "." + uncount + ".packageType." + pkgtype + ".entities.list", buf.toString());
                    props.put(prefix + "." + uncount + ".packageType." + pkgtype + ".entities.size", Integer.toString(col.size()));
                    if (typenames.length() > 0) {
                        typenames.append(",");
                    }
                    typenames.append(pkgtype);
                }

                props.setProperty(prefix + "." + uncount + ".packageTypes.list", typenames.toString());
                props.setProperty(prefix + "." + uncount + ".packageTypes.size", Integer.toString(unmatchedtypes.size()));

            }
            props.setProperty(prefix+".list", countlist.toString());
            props.setProperty(prefix+".size", Integer.toString(deploymentsUsed.size()));
            props.setProperty(prefix + ".maprefUri", maprefUri);
            props.setProperty(prefix + ".resourceName", resourceName);
            props.setProperty(prefix + ".resourceType", resourceType);

        }

        /**
         * Removes all dependencies for the deployment uri that are of the specified type
         * @param deploymentUri
         * @param dependencyType
         */
        public void removeMatchedDependencies(String deploymentUri, String dependencyType) {
            HashMap depmap = (HashMap) deploymentDependencies.get(deploymentUri);
            if(null!=depmap){
                HashSet matched=new HashSet();
                for (Iterator i = depmap.keySet().iterator(); i.hasNext();) {
                    String pkguri = (String) i.next();
                    HashMap pkg = (HashMap) depmap.get(pkguri);
                    if(dependencyType.equals(pkg.get("type"))){
                        matched.add(pkguri);
                    }
                }
                depmap.keySet().removeAll(matched);

            }
        }

        /**
         * Removes all dependencies for the deployment uri that are in the collection
         *
         * @param deploymentUri
         * @param depUris collection of dependency uris
         */
        public void removeMatchedDependencies(String deploymentUri, Collection depUris) {
            HashMap depmap = (HashMap) deploymentDependencies.get(deploymentUri);
            if (null != depmap) {
                depmap.keySet().removeAll(depUris);
            }
        }

        /**
         * Removes a dependency for the deployment uri, as specified
         *
         * @param deploymentUri
         * @param depUri uri of dependency
         */
        public void removeMatchedDependency(String deploymentUri, String depUri) {
            HashMap depmap = (HashMap) deploymentDependencies.get(deploymentUri);
            if (null != depmap) {
                depmap.remove(depUri);
            }
        }

        /**
         * Returns true if any deployments with dependencies exist in this tree.
         * @return
         */
        public boolean containsDependencies() {
            for (Iterator i = deploymentDependencies.keySet().iterator(); i.hasNext();) {
                String depuri = (String) i.next();
                HashMap deps = (HashMap) deploymentDependencies.get(depuri);
                if(deps.size()>0){
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Performs a Change-Dependencies operation.
     * @param project project name
     * @param author author
     * @param comment change comment
     * @param updaterUri URI of Updater
     * @param pkgType type name of Package subtype of dependencies to use
     * @param deploymentType type name of Deployment subtype of deployments to modify
     * @param versionMatch version string to match on new dependencies
     * @param defaultPackageName regex used to match package names when multiple instances of allowed type are found
     * @param multiChoices Map of user choicees for multiple dependency matches.  This Map should be in the form: deploymentUri-&gt;[HashMap: typename-&gt; dependencyname]
     * @param allowMultipleMatches if true, the defaultPackageName will be used to match multiple options when it is specified and a specific resource name is not specified for a particular deployment and package pair.
     * @param failIfUnmatched if true, any dependency matches that have multiple options will cause a ResourceException to be thrown in failure.  If false, a DependencyChangeException will be thrown containing Properties describing the multiple options.
     * @param failIfNotReplaced if true, any package dependency that will be removed must have a corresponding dependency of the same type added, otherwise an exception is thrown.
     * @param matchLongestNamePrefix if true and defaultPackageName is specified, pick the package which matches and has the name with the longest matching prefix with the deployment's name
     * @throws DepoException
     * @throws ResourceException
     * @throws DependencyChangeException
     */
    public static void changePackageDependencies(final String project,
                                                 final String author,
                                                 final String comment,
                                                 final String updaterUri,
                                                 final String pkgType,
                                                 final String deploymentType,
                                                 final String versionMatch,
                                                 final String defaultPackageName,
                                                 final java.util.Map multiChoices,
                                                 final boolean allowMultipleMatches,
                                                 final boolean failIfUnmatched,
                                                 final boolean failIfNotReplaced,
                                                 final boolean matchLongestNamePrefix) throws DepoException,
                                                                                         ResourceException,
                                                                                         DependencyChangeException {
        final boolean regexForPackageType = true;
        //perform query for deployments dependencies of the updater.
        ExtMap map = MetadataFacility.instance().getProject(project);
        String deploymentTypeMatch = deploymentType;
        if (null == deploymentType) {
            deploymentTypeMatch = "Deployment";
        }
        String deploymentTypeUri = map.getTypeURI(deploymentTypeMatch);

        java.util.regex.Pattern defaultPackageNamePattern = null;
        if (null != defaultPackageName && !"".equals(defaultPackageName)) {
            defaultPackageNamePattern = java.util.regex.Pattern.compile(defaultPackageName);
        }
        /*logger.debug(
            "pkgType: " + pkgType + ", deploymentType: " + deploymentType + ", versionMatch: " + versionMatch
            + ", defaultPackageName: "
            + defaultPackageNamePattern
            + ", allowMultipleMatches: "
            + allowMultipleMatches
            + ", failIfUnmatched: "
            + failIfUnmatched
            + ", failIfNotReplaced: "
            + failIfNotReplaced
            + ", matchLongestNamePrefix: "
            + matchLongestNamePrefix);*/

        try {
            Instance updater = map.getInstance(Utility.instanceRef(updaterUri));

            //list the instances of the type
            Cls cls = map.getCls(deploymentTypeUri);
            Collection depinsts = map.getInstances(cls);
            final HashSet insturis = new HashSet();
            for (Iterator i = depinsts.iterator(); i.hasNext();) {
                Instance instance = (Instance) i.next();
                insturis.add(instance.getMaprefUri());
            }

            //find any dependencies of the Updater that are in the set of deployment instances.
            Collection qres = map.findDependencies(Utility.instanceRef(updaterUri),new Predicate(){
                public boolean evaluate(Object o) {
                    return insturis.contains(o);
                }
            });

            Cls pkgCls = map.getCls(Types.Package.getURI());

            java.util.regex.Pattern pkgTypePattern = null;
            HashSet pkgrefsuperUris;
            if(!regexForPackageType) {
                pkgCls = map.getCls(map.getTypeURI(pkgType));
                Collection pkgsupers = map.getSuperclasses(pkgCls);
                pkgsupers.add(pkgCls);
                pkgrefsuperUris = new HashSet(Mapper.beanMap("maprefUri", pkgsupers));
            }else {
                pkgTypePattern = java.util.regex.Pattern.compile(pkgType);
            }
            HashMap results = new HashMap();
            HashMap depnames = new HashMap();
            HashMap deptypes = new HashMap();
            DependencyTree allowedTree = new DependencyTree(updaterUri, updater.getName(), updater.getResourceType());
            DependencyTree currentTree = new DependencyTree(updaterUri, updater.getName(), updater.getResourceType());
            DependencyTree unmatchedTree = new DependencyTree(updaterUri, updater.getName(), updater.getResourceType());
            // adding the updaterUri too, in case it has its own dependencies to fulfill
            qres.add(updaterUri);
            //for each deployment found
            for (Iterator i = qres.iterator(); i.hasNext();) {
                String depuri = (String) i.next();
                Instance inst = map.getInstance(Utility.instanceRef(depuri));
                String depname = inst.getName();
                depnames.put(depuri, depname);
                deptypes.put(depuri, inst.getResourceType());

                allowedTree.addDeployment(depuri, depname, inst.getResourceType());
                currentTree.addDeployment(depuri, depname, inst.getResourceType());
                unmatchedTree.addDeployment(depuri, depname, inst.getResourceType());

                //find the set of allowed package instances that match the version
                final Cls deptype = inst.getType();
                final ArrayList allowed = new ArrayList(map.getAllowedClses(Utility.propertyRef(Types.resources),
                    deptype));
                final Collection colsing = map.getSingletonAllowedClses(Utility.propertyRef(Types.resources),
                    deptype);
                allowed.addAll(colsing);
                if(allowed.size()<1) {
                    //add Resource default allowedClasses
                    allowed.add(map.getCls(Types.Resource.getURI()));
                }
                HashSet seentypes = new HashSet();
                HashSet addresources = new HashSet();

                //create list of Deployment object's type's supertypes
                final Collection depsupers = map.getSuperclasses(deptype);
                depsupers.add(deptype);

                /**
                 * Collection of Uris of all supertypes of deployment, including the deployment type itself
                 */
                final HashSet depsupersUris = new HashSet(Mapper.beanMap("maprefUri", depsupers));

                //for each allowed class
                for (Iterator j = allowed.iterator(); j.hasNext();) {
                    Cls allowedCls = (Cls) j.next();
                    if (seentypes.contains(allowedCls.getName())) {
                        continue;
                    }
                    //see if Cls is subclass of the pkgType.
                    Collection supers = map.getSuperclasses(allowedCls);
                    supers.add(allowedCls);
                    HashSet refsuperUris = new HashSet(Mapper.beanMap("maprefUri", supers));

                    /** class to search within */
                    Cls testCls = null;


                    if(regexForPackageType){
                        //instead of checking type hierarchy intersection, check that allowedclass is a Package subtype
                        //only, and that it matches the Package type string as a regex.

                        if (!refsuperUris.contains(Types.Package.getURI()) ) {
                            continue;
                        }
                        //set testCls to intersection of allowedCls and pkgCls == lowest in hierarchy
                        testCls = allowedCls;
                    }else{
                        //if allowed class not subtype of pkg class, or vice versa, then skip this allowed class
                        if (!refsuperUris.contains(pkgCls.getMaprefUri()) && !pkgrefsuperUris.contains(allowedCls.getMaprefUri())) {
                            continue;
                        }
                        //set testCls to intersection of allowedCls and pkgCls == lowest in hierarchy
                        if (refsuperUris.contains(pkgCls.getMaprefUri())) {
                            testCls = allowedCls;
                        } else if (pkgrefsuperUris.contains(allowedCls.getMaprefUri())) {
                            testCls = pkgCls;
                        }
                    }




                    //get instances of type that match the version
                    //get subtypes and add the allowed type to the set
                    Collection subs = map.getSubClsList(testCls);
                    subs.add(testCls);
                    // test subtypes for matching package type name regex
                    if(regexForPackageType) {
                        //filter subs that match the regular expression

                        ArrayList matchedPkgtypes = new ArrayList();
                        for (Iterator iterator = subs.iterator(); iterator.hasNext() ;) {
                            ClsMapRef cls1 = (ClsMapRef) iterator.next();
                            if(pkgTypePattern.matcher(cls1.getName()).matches()) {
                                matchedPkgtypes.add(cls1);
                            }
                        }
                        subs = matchedPkgtypes;
                    }
                    //Re-filter the package subtypes to see if they have matching allowed-referrer types for the Deployment's type

                    final ArrayList matchedPkgTypes=new ArrayList();
                    for (final Object sub : subs) {
                        final ClsMapRef cls1 = (ClsMapRef) sub;
                        //get allowed referrer types for cls1, and see if any match depsupers:

                        boolean found = false;
                        //get the allowed referrer types for package type, including singleton allowed referrer types
                        final ArrayList pallowed = new ArrayList(map.getAllowedClses(Utility.propertyRef(Types.referrers),
                            cls1));
                        final Collection pcolsing = map.getSingletonAllowedClses(Utility.propertyRef(Types.referrers), cls1);
                        pallowed.addAll(pcolsing);

                        //test whether deployment type's hierarcy contains the allowed class. if so it is allowed 
                        for (final Object pclsobj : pallowed) {
                            Cls pcls = (Cls) pclsobj;
                            if (depsupersUris.contains(pcls.getMaprefUri())) {
                                found = true;
                                break;
                            }
                        }
                        if (found) {
                            matchedPkgTypes.add(cls1);
                        }

                    }
                    subs = matchedPkgTypes;

                    if(0==subs.size()) {
                        continue;
                    }
                    //query for instances that are of one of the types and have a matching package version
                    final Collection pqres = map.propertyValueQuery(subs, Types.package_version, versionMatch, true, false);
                    logger.debug("Found " + pqres.size() + " matching package instances");
                    if (1 == pqres.size()) {
                        //if only a single instance, it is the one to use.
                        Instance in = (Instance) pqres.iterator().next();
                        String pkguri = in.getMaprefUri();
                        addresources.add(pkguri);
                        allowedTree.addDependency(depuri, pkguri, in.getName(), in.getResourceType());
                    }
                    if (pqres.size() > 1) {
                        //multiple instances found that match, so see if the user input picks a specific one.
                        //iterate through the pkg options, and if one matches the selection, use it
                        boolean found = false;
                        HashMap matchingPkgs = new HashMap();
                        HashSet matchUris = new HashSet();

                        for (Iterator k = pqres.iterator(); k.hasNext();) {
                            Instance in = (Instance) k.next();
                            String pkguri = in.getMaprefUri();
                            matchUris.add(pkguri);
                            allowedTree.addDependency(depuri, pkguri, in.getName(), in.getResourceType());
                            if (allowMultipleMatches || !found) {
                                unmatchedTree.addDependency(depuri, pkguri, in.getName(), in.getResourceType());
                                if (multiChoices.containsKey(depuri)) {
                                    java.util.Map pkgtypes = (java.util.Map) multiChoices.get(depuri);
                                    if (pkgtypes.containsKey(allowedCls.getName())) {
                                        String pkgchoice = (String) pkgtypes.get(allowedCls.getName());
                                        if (in.getName().equals(pkgchoice)) {
                                            addresources.add(pkguri);
                                            found = true;
                                        }
                                    }
                                } else if (null != defaultPackageNamePattern
                                           && defaultPackageNamePattern.matcher(in.getName()).matches()) {
                                    if(matchLongestNamePrefix){
                                        matchingPkgs.put(pkguri,in.getName());
                                    }else{
                                        addresources.add(pkguri);
                                        found = true;
                                    }
                                }
                            }
                        }
                        if (matchLongestNamePrefix && matchingPkgs.size() > 0) {
                            //compare depname to pkg name and find pkg with largest matching prefix
                            int max=0;
                            HashSet longestMatches = new HashSet();
                            for (Iterator mpi = matchingPkgs.keySet().iterator(); mpi.hasNext();) {
                                String pkguri = (String) mpi.next();
                                String pkgname = (String) matchingPkgs.get(pkguri);
                                int n=0;
                                while (pkgname.length() > n && depname.length() > n
                                       && pkgname.charAt(n) == depname.charAt(n)) {

                                    n++;
                                }
                                if(n>max){
                                    max=n;
                                    longestMatches = new HashSet();
                                    longestMatches.add(pkguri);

                                }else if(n==max) {
                                    longestMatches.add(pkguri);
                                }
                            }
                            if (longestMatches.size() > 0){
                                //found one or more match which was the longest, pick the first one
                                String pkguri = (String) longestMatches.iterator().next();
                                addresources.add(pkguri);
                                found = true;
                            }
                        }
                        if(found ){
                            unmatchedTree.removeMatchedDependencies(depuri, matchUris);
                        }
                        if(!found){
                            if (failIfUnmatched) {

                                throw new ResourceException("Could not perform change-dependencies: Multiple instances of type "
                                                            + allowedCls.getName()
                                                            + " found that match package-version: "
                                                            + versionMatch
                                                            + ", could not update instance: "
                                                            + depname
                                                            + " <" + depuri + ">");
                            }
                        }

                    }


                    seentypes.add(allowedCls.getName());
                }
                if (addresources.size() > 0) {
                    results.put(depuri, addresources);
                }


            }


            //Create batch requests for removing resources and adding new resources.

            BatchRequestSet breq = new BatchRequestSet();
            StringBuffer notReplaced = new StringBuffer();
            //process each deployment, add batch operation to remove all pkg resources of the chosen types, add batch operation to add chosen resources
            for (Iterator i = qres.iterator(); i.hasNext();) {
                String depuri = (String) i.next();
                Collection resourcesToAdd = (Collection) results.get(depuri);
                Instance in = map.getInstance(Utility.instanceRef(depuri));
                currentTree.addDeployment(depuri, in.getName(), in.getResourceType());
                //find resources to remove...pkgs of the given type that are resources of the deployment
                //get instances of type
                Collection inress = map.getResources(Utility.instanceRef(depuri));
                ArrayList rmresources = new ArrayList();
                for (Iterator j = inress.iterator(); j.hasNext();) {
                    Instance instance = (Instance) j.next();
                    Cls incls = instance.getType();

                    if(regexForPackageType){
                        if(map.hasSuperclass(incls, pkgCls) && pkgTypePattern.matcher(incls.getName()).matches()){
                            rmresources.add(instance);
                        }
                    }else if (incls.getMaprefUri().equals(pkgCls.getMaprefUri()) ||
                              map.hasSuperclass(incls, pkgCls) || incls.getName().equals(pkgType)) {
                        rmresources.add(instance);
                    }
                }
                HashSet removedTypes = new HashSet();
                if (rmresources.size() > 0) {
                    //create resource remove batch operation
                    BatchRequest reqopremove = new BatchRequest(BATCH_REMOVE_RESOURCES);
                    Properties props = new Properties();
                    props.setProperty("maprefUri", depuri);
                    int c = 0;
                    for (Iterator j = rmresources.iterator(); j.hasNext(); c++) {
                        Instance pkg = (Instance) j.next();
                        String pkguri = pkg.getMaprefUri();
                        removedTypes.add(pkg.getResourceType());
                        currentTree.addDependency(depuri, pkguri, pkg.getName(), pkg.getResourceType());
                        props.setProperty("resourceUri." + c, pkguri);
                    }
                    reqopremove.addParameter(props);
                    breq.addRequest(reqopremove);
                }

                if (null!=resourcesToAdd && resourcesToAdd.size() > 0) {
                    //create resource add batch operation
                    BatchRequest reqopadd = new BatchRequest(BATCH_ADD_RESOURCES);
                    Properties props = new Properties();
                    props.setProperty("maprefUri", depuri);
                    int c = 0;
                    for (Iterator j = resourcesToAdd.iterator(); j.hasNext(); c++) {
                        String pkguri = (String) j.next();
                        props.setProperty("resourceUri." + c, pkguri);
                        Instance pkg = map.getInstance(Utility.instanceRef(pkguri));
                        removedTypes.remove(pkg.getResourceType());
                    }
                    reqopadd.addParameter(props);
                    breq.addRequest(reqopadd);
                }
                if(removedTypes.size()>0 && failIfNotReplaced){
                    notReplaced.append("Replacement packages were not found for the deployment ")
                        .append(depnames.get(depuri))
                        .append(" (")
                        .append(deptypes.get(depuri))
                        .append(") for these package types: ")
                        .append(removedTypes)
                        .append("\n");

                }


            }
            if(!unmatchedTree.containsDependencies() && failIfNotReplaced && notReplaced.length()>0){
                throw new ResourceException(notReplaced.toString());
            }

            // if there are unmatched dependencies, we either fail completely, or return the dependency trees that we
            // have created for use by the client-side.

            if (unmatchedTree.containsDependencies()) {
                if (failIfUnmatched) {
                    throw new ResourceException("Could not perform change-dependencies: some instances had multiple matching packages of type "
                                                + pkgType
                                                + " and package-version "
                                                + versionMatch);
                } else {
                    // return depunmatched to client...
                    Properties props = new Properties();
                    unmatchedTree.addProperties(props, "unmatched");
                    allowedTree.addProperties(props, "allowed");
                    currentTree.addProperties(props, "current");

                    throw new DependencyChangeException(props, "Could not perform change-dependencies: some types had multiple matching package instances with package-version "
                                                               + versionMatch);
                }
            }

            if (breq.getRequests().size() < 1) {
                logger.debug("No changes found to be made.");
                return;
            }
            //process the batch request.
            batchProcess(project, author, comment, breq);
        } catch (BatchProcessingException e) {
            throw new ResourceException("Unable to perform query: " + e.getMessage(), e);
        }


    }
    /**
     * Uploads a file to the DAV URL specified in the package's package-repo-url path.
     *
     * @param project          project name
     * @param user             username
     * @param comment          history change comment
     * @param maprefUri        URI of the package object
     * @param filepath         new path on dav for the file, or null
     * @param confirmOverwrite true to allow overwriting an existing file, false to throw an exception if the file
     *                         already exists (in the case where no filepath/repository URL is found and it must be
     *                         assumed)
     *
     * @param uploadedFilename
     * @param inputStream
     * @throws DepoException
     * @throws ResourceException
     */
    public static void uploadPackageFile(String project,
                                         String user,
                                         String comment,
                                         String maprefUri,
                                         String filepath,
                                         boolean confirmOverwrite,
                                         final String uploadedFilename,
                                         final InputStream inputStream) throws DepoException,

                                                                 ResourceException {
        if (null != filepath && "".equals(filepath.trim())) {
            filepath = null;
        }
        ExtMap map = MetadataFacility.instance().getProject(project, user, comment);
        Instance in = map.getInstance(Utility.instanceRef(maprefUri));
        if (!"Package".equals(in.getOrder().getName())) {
            throw new ResourceException(
                "The instance is not a Package object: " + maprefUri + ", order: " + in.getOrder().getName());
        }
        String repourl = in.getStringProperty(Types.package_repo_url.getURI());
        if(null!=repourl && "".equals(repourl.trim())){
            repourl=null;
        }
        String repopath = null;
        String reponame = null;
        if (null != repourl) {
            if (repourl.startsWith(DepoConstants.DAV_URI)) {
                repopath = repourl.substring(DepoConstants.DAV_URI.length());
                reponame = DepoPath.getBaseName(repopath);
                repopath = DepoPath.getDirName(repopath);
            }
            if ("FILENAME".equals(reponame) || "@FILENAME@".equals(reponame)) {
                reponame = null;
            }
        }
        boolean needcheck = false;

        String realpath = filepath;
        if (null == realpath) {
            realpath = repopath;
        }else{
            needcheck=true;
        }
        if (null == realpath) {
            throw new ResourceException("Please specify a DAV path to upload the file to.");
        }
        if (needcheck) {
            logger.debug("encoded URI: " + DAVMgr.encode(uploadedFilename) + " path: " + DAVMgr.encode(
                    DAVFacility.uriForPath(
                            realpath)));
            boolean exists = DAVFacility.instance().hasStoredResource(DAVMgr.encode(uploadedFilename), DAVMgr.encode(
                    DAVFacility.uriForPath(realpath)));
            if (exists && !confirmOverwrite) {
                throw new ResourceException(
                        "A file exists at the path specified: " + realpath + "/" + uploadedFilename);
            }
        }
        realpath = DepoPath.fixPath(realpath);
        uploadDAVFile(realpath + "/" + uploadedFilename, inputStream);
        String newpkgRepoProp = DAVMgr.encode(DepoConstants.DAV_URI + realpath + "/" + uploadedFilename);
        boolean commit=false;
        map.beginWriteObject();
        try{
            in.setProperty(Types.package_repo_url, newpkgRepoProp);
            in.setProperty(Types.package_filename, uploadedFilename);
            commit=true;
        }finally{
            map.endWriteObject(commit);
        }


    }

    /**
     * Upload a file to the given DAV path
     * @param path
     * @param inputStream
     * @throws ResourceException
     * @throws DepoException
     */
    public static void uploadDAVFile(String path, final InputStream inputStream) throws ResourceException, DepoException {
        String filename = DepoPath.getBaseName(path);
        String filepath = DepoPath.getDirName(path);
        if("/".equals(filename)){
            throw new ResourceException("The DAV upload path does not specify a filename");
        }
        if (null == inputStream) {
            throw new ResourceException("Uploaded file has empty input stream");
        }


        DAVMgr davMgr = DAVFacility.instance();
        //upload the file to the path on DAV
        try{

            logger.debug("creating StoredResource " + path);

            final String encodedColUri = DAVMgr.encode(DAVFacility.uriForPath(filepath));
            if(!davMgr.hasStoredCollection(encodedColUri)){
                if(!davMgr.addStoredCollection(encodedColUri)){
                    throw new ResourceException("Unable to add required collection path on DAV: " + filepath);
                }
            }
            final String encodedName = DAVMgr.encode(filename);
            StoredResource webResource = StoredResource.create(encodedName, encodedColUri, "DAVResource", "BINARY");
            logger.debug("adding resource at path: " + filepath + "/" + filename);
            if (!davMgr.addStoredResource(webResource, inputStream, true)) {
                throw new ResourceException("Unable to upload the file at the specified DAV path: "+filepath+"/"+filename);
            }
            inputStream.close();
        } catch (IOException e) {
            logger.error("caught IOException " + "message: " + e.getMessage());
            throw new ResourceException("Failed uploading file: " + e.getMessage(), e);
        }
    }
}
