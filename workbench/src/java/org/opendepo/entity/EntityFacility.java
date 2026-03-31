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
 * EntityFacility.java
 *
 * Created on September 15, 2003, 3:15 PM
 * $Id: EntityFacility.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;


import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.AbstractFacility;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.Workbench;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;


/**
 * Facility for
 *
 * @author greg
 */
public final class EntityFacility extends AbstractFacility {
    static Logger logger = Logger.getLogger(EntityFacility.class);

    static String ONTOLOGY = DepoConstants.DEPONT_URI;

    /**
     * Setting order name
     */
    public static String SET_ORDER = "Setting";
    /**
     * Command order name
     */
    public static String COM_ORDER = "Command";
    /**
     * Statistic order name
     */
    public static String STA_ORDER = "Statistic";
    /**
     * ProjectTask order name
     */
    public static String TAS_ORDER = "ProjectTask";
    /**
     * Assembly order name
     */
    public static String ASM_ORDER = "Assembly";
    /**
     * Resource order name
     */
    public static String RES_ORDER = "Resource";
    /**
     * Node order name
     */
    public static String NOD_ORDER = "Node";
    /**
     * Package order name
     */
    public static String PAC_ORDER = "Package";
    /**
     * Deployment order name
     */
    public static String DEP_ORDER = "Deployment";

    public static String REF_ORDER = "Reference";

    private static EntityFacility int_inst = new EntityFacility();

    public static EntityFacility getInstance() {
        return int_inst;
    }


    private static simpleResourceEntityBuilder simpleResourceEntityBuilderInst;
    private static simpleSettingEntityBuilder simpleSettingEntityBuilderInst;

    /**
     * Creates a new instance of EntityFacility
     */
    private EntityFacility() {
    }


    private static simpleResourceEntityBuilder getSimpleResourceEntityBuilderInstance() {
        if (simpleResourceEntityBuilderInst == null) {
            simpleResourceEntityBuilderInst = new simpleResourceEntityBuilder();
        }
        return simpleResourceEntityBuilderInst;
    }

    private static simpleSettingEntityBuilder getSimpleSettingEntityBuilderInstance() {
        if (simpleSettingEntityBuilderInst == null) {
            simpleSettingEntityBuilderInst = new simpleSettingEntityBuilder();
        }
        return simpleSettingEntityBuilderInst;
    }

    public static boolean isSettingResourceOrder(ResourceEntity re) {
        return SET_ORDER.equals(re.getResourceOrder());
    }

    public static boolean isCommandResourceOrder(ResourceEntity re) {
        return COM_ORDER.equals(re.getResourceOrder());
    }

    public static boolean isStatisticResourceOrder(ResourceEntity re) {
        return STA_ORDER.equals(re.getResourceOrder());
    }

    public static boolean isProjectTaskResourceOrder(ResourceEntity re) {
        return TAS_ORDER.equals(re.getResourceOrder());
    }

    public static boolean isAssemblyResourceOrder(ResourceEntity re) {
        return ASM_ORDER.equals(re.getResourceOrder());
    }

    /**
     * Returns the list of entity orders.
     */
    public static List resourceOrders() {
        return java.util.Arrays.asList(new String[]{
            /*RES_ORDER,*/ ASM_ORDER, SET_ORDER, STA_ORDER, COM_ORDER, PAC_ORDER, DEP_ORDER
        });
    }

    /**
     * Returns an instance of a mutable resource entity.
     *
     * @return ResourceEntityBean instance.
     */
    public static ResourceEntityBean newMutableResourceEntity() {
        return new ResourceEntityBeanBase();
    }


    public static Collection simpleListResourcesOfOrderForEntity(ResourceEntity ent, String order)
        throws EntityException {
        //logger.debug("listResourcesOfOrderForEntity(): req order :"+order+" resources of "+ent.getMaprefUri());
        Stopwatch sp = new Stopwatch(logger, true, "simpleListResourcesOfOrderForEntity");

        Collection instances = new ArrayList();
        String project = ent.getFrameworkProject();
        String ord = order;
        if (ord == null) {
            ord = RES_ORDER;
        }
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            Cls entCls = map.getCls(map.getTypeURI(ord));
            if (entCls == null) {
                throw new EntityException("Order " + order + " not found");
            }
            Instance inst = map.getInstance(Utility.instanceRef(ent.getMaprefUri()));
            if (inst == null) {
                throw new EntityException("Instance " + ent.getMaprefUri() + " not found");
            }
            sp.start("getResources from map for instance");
            Collection res = map.getResources(inst);
            sp.mark("getResources done");
            logger.debug("got resources: " + res.size());
            for (Iterator i = res.iterator(); i.hasNext();) {
                Instance resinst = (Instance) i.next();
                Cls rescls = resinst.getType();
                if (ord.equals(RES_ORDER) || rescls.getOrderName().equals(ord)) {//map.hasSuperclass(rescls, entCls)){
                    try {
                        logger.debug("get simple resource entity: " + resinst.getMaprefUri());
                        ResourceEntity r2 = simpleResourceEntityForUri(resinst.getMaprefUri(), project, order);
                        if (r2 != null) {
                            instances.add(r2);
                        }
                    } catch (EntityException exc) {
                        logger.warn(
                            "Couldn't get resource entity for instance of order " + order + ": " + exc.toString());
                    }
                }
            }
            sp.mark("iterate done");
            sp.report();
        } catch (DepoException e) {
            logger.error("Failed listing instances", e);
            throw new EntityException(e);
        }

        return instances;
    }

    public static Collection simpleListReferencesForEntity(ResourceEntity ent) throws EntityException {
        logger.debug("simpleListReferencesForEntity(): resources of " + ent.getMaprefUri());
        Stopwatch sp = new Stopwatch(logger, true, "simpleListReferencesForEntity");

        Collection references = new ArrayList();
        String project = ent.getFrameworkProject();

        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            Instance inst = map.getInstance(Utility.instanceRef(ent.getMaprefUri()));
            if (inst == null) {
                throw new EntityException("Instance " + ent.getMaprefUri() + " not found");
            }
            sp.start("getReferences from map for instance");
            Collection res = map.getReferences(inst);
            sp.mark("getReferences done");
            logger.debug("got references: " + res.size());
            for (Iterator i = res.iterator(); i.hasNext();) {
                Reference refinst = (Reference) i.next();
                logger.debug("get simple resource entity: " + refinst.getReferenceMaprefUri());
                ResourceEntityBean rb = new ResourceEntityBeanBase(refinst.getReferenceMaprefUri(), ent.getFrameworkProject());
                rb.setResourceName(refinst.getName());
                rb.setResourceType("Reference");
                rb.setResourceOrder("Reference");
                rb.setDescription(refinst.getDescription());
                references.add(rb);
            }
            sp.mark("iterate done");
            sp.report();
        } catch (DepoException e) {
            logger.error("Failed listing references", e);
            throw new EntityException(e);
        }
        logger.debug("simpleListReferencesForEntity(): number of references found: " + references.size());
        return references;
    }

    public static Collection simpleListResourcesForOrder(String order, String project) throws EntityException {
        Collection instances = Collections.synchronizedList(new ArrayList());
        Collection found = Collections.synchronizedList(new ArrayList());
        Stopwatch stp = new Stopwatch(logger, true);
        if (order == null) {
            order = RES_ORDER;
        }
        ExtMap map;
        try {
            stp.start("get order class " + order);
            map = MetadataFacility.instance().getProject(project);
            Cls entCls = map.getCls(map.getTypeURI(order));
            if (entCls == null) {
                throw new EntityException("Order " + order + " not found");
            }
            stp.mark("get order done");
            stp.mark("get subclasses of " + order);
            Collection subclasses = map.getSubClsList(entCls);
            stp.mark("got subclasses");
            logger.debug("found " + subclasses.size() + " subclasses");
            stp.mark("iterate subclasses start");
            found.addAll(map.getDirectInstances(subclasses));
            stp.mark();
            logger.debug("found " + instances.size() + " total instances");
        } catch (DepoException e) {
            logger.error("Failed listing instances: " + e.getMessage());
            throw new EntityException(e);
        }
        stp.mark("start iterate instances");
        // package the entities up as beans
        for (Iterator iter = found.iterator(); iter.hasNext();) {
            InstanceRef inst = (InstanceRef) iter.next();
            try {
                ResourceEntity res = simpleResourceEntityForUri(inst.getMaprefUri(), map);

                instances.add(res);
                logger.debug("added entity, name: " + res.getResourceName());
            } catch (EntityException exc) {
                logger.warn("Couldn't get resource entity for instance of order " + order + ": " + exc.toString());
            }
        }
        stp.mark();
        stp.report();
        return instances;
    }


    /**
     * Factory method to build a new ResourceEntity from the Map.
     *
     * @param inst  the entity
     * @param project the project name
     *
     * @throws EntityException if the URI is invalid, or does not exist, or the entity has no type
     * @throws EntityException if there is a DepoException thrown from the KnowledgeMap
     */
    private static String resourceOrderForUri(Instance inst, String project) throws EntityException {
        try {
            ExtMap map = inst.getKnowledgeMap();

            Cls ord = map.getOrder(inst);
            return ord.getName();

        } catch (DepoException exc) {
            throw new EntityException("Unable to get KnowledgeMap", exc);
        }
    }


    /**
     * Factory method to build a new ResourceEntity from the Map.
     *
     * @param maprefUri the URI for the entity
     * @param project     the project name
     *
     * @throws EntityException if the URI is invalid, or does not exist, or the entity has no type
     * @throws EntityException if there is a DepoException thrown from the KnowledgeMap
     */
    public static ResourceEntity simpleResourceEntityForUri(String maprefUri, String project) throws EntityException {
        return simpleResourceEntityForUri(maprefUri, project, null);
    }

    /**
     * Factory method to build a new ResourceEntity from the Map.
     *
     * @param maprefUri the URI for the entity
     * @param project     the project name
     *
     * @throws EntityException if the URI is invalid, or does not exist, or the entity has no type
     * @throws EntityException if there is a DepoException thrown from the KnowledgeMap
     */
    public static ResourceEntity simpleResourceEntityForUri(String maprefUri, ExtMap map) throws EntityException {
        return simpleResourceEntityForUri(maprefUri, map, null);
    }

    private static builder getSimpleBuilderForOrder(String detOrder) {
        if (SET_ORDER.equals(detOrder)) {
            return getSimpleSettingEntityBuilderInstance();
        } else {//add more later
            return getSimpleResourceEntityBuilderInstance();
        }
    }

    private static ResourceEntity buildResourceEntityForUri(builder build, Instance inst, String project)
        throws EntityException {
        try {
            return build.build(inst, project);
        } catch (DepoException exc) {
            logger.error("Failed to build instance", exc);
            throw new EntityException("Failed to build instance: " + exc.getMessage());
        }
    }

    public static ResourceEntity simpleResourceEntityForUri(String maprefUri, String project, String order)
        throws EntityException {
        try {
            URI uri = new URI(maprefUri);
        } catch (URISyntaxException e) {
            throw new EntityException("Invalid map URI '" + maprefUri + "': " + e.getReason());
        }
        Instance inst;
        try {
            long time = System.currentTimeMillis();
            ExtMap map = MetadataFacility.instance().getProject(project);
            return simpleResourceEntityForUri(maprefUri, map, order);
        } catch (DepoException e) {
            throw new EntityException("unable to retrieve instance: " + e, e);
        }
    }

    public static ResourceEntity simpleResourceEntityForUri(String maprefUri, ExtMap map, String order)
        throws EntityException {
        String project = map.getProject().getName();
        try {
            URI uri = new URI(maprefUri);
        } catch (URISyntaxException e) {
            throw new EntityException("Invalid map URI '" + maprefUri + "': " + e.getReason());
        }
        Instance inst;
        try {
            inst = map.getInstance(Utility.instanceRef(maprefUri));
            if (null == inst) {
                throw new EntityException("The instance '" + maprefUri + "' does not exist in map.");
            }
            if (inst == null) {
                throw new EntityException("couldn't retrieve instance from map");
            }
            String detOrder = resourceOrderForUri(inst, project);
            if (order != null && !order.equals(detOrder)) {
                //requested Uri is not the right order
                return null;
            }

            ResourceEntityBase rei = null;
            if (SET_ORDER.equals(detOrder)) {
                SettingEntityBase sei = new SettingEntityInstance(inst, project);
                String settype = inst.getStringProperty(Types.settingType.getURI());
                String setval = inst.getStringProperty(Types.settingValue.getURI());
                sei.setSettingType(settype);
                sei.setSettingValue(setval);
                rei = sei;
            } else {
                rei = new ResourceEntityInstance(inst, project);
                rei.setResourceType(inst.getResourceType());
                rei.setResourceOrder(detOrder);
            }

            rei.setResourceName(inst.getName());
            rei.setDescription(inst.getDocumentation());

            // Parent components
            rei.setReferers(EntityFacility.getReferersCollection(map, inst, rei));
            if (Workbench.getPlugin("Modules") != null) {
                if (DEP_ORDER.equals(detOrder)) {
                    String modUri = map.getResourceProperty(inst, Types.controller_module.getURI());
                    if (null != modUri) {
                        try {
                            com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(map);
                            com.networkgps.mbuilder.BaseModuleBean bean = a.getModuleBasic(modUri);
                            rei.setDeploymentControllerModuleName(bean.getModuleName());
                            rei.setDeploymentControllerModuleUri(modUri);
                        } catch (Exception e) {
                            logger.warn(e);
                            throw new EntityException("Error getting Module Builder plugin access", e);
                        }
                    }
                }
            }
            return rei;
        } catch (DepoException e) {
            throw new EntityException("unable to retrieve instance: " + e, e);
        }

    }


    /*
     * Referers...
     */
    static HashMap getReferersCollection(Instance instance, ResourceEntityBase reb) throws EntityException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(reb.getFrameworkProject());
            return getReferersCollection(map, instance, reb);
        } catch (DepoException exc) {
            throw new EntityException("Unable to get KnowledgeMap", exc);
        }
    }

    static HashMap getReferersCollection(ExtMap map, Instance instance, ResourceEntityBase reb) throws EntityException {
        try {
            HashMap resourceMap = new HashMap();

            Collection referers = map.getReferers(instance);
            for (Iterator iter = referers.iterator(); iter.hasNext();) {
                Instance referer = (Instance) iter.next();
                Cls rc = referer.getType();

                ResourceEntityBean rb = new ResourceEntityBeanBase(referer.getMaprefUri(), reb.getFrameworkProject());
                rb.setResourceName(referer.getName());
                rb.setResourceType(rc.getName());
                rb.setDescription(referer.getDocumentation());
                resourceMap.put(referer.getMaprefUri(), rb);
            }
            return resourceMap;
        } catch (DepoException exc) {
            throw new EntityException("Unable to get KnowledgeMap", exc);
        }
    }

    /// initializers for the types
    public static interface builder {
        /**
         * build an entity using a factory for instantiation
         */
        public ResourceEntityBase build(entityFactory factory, Instance inst, String project) throws EntityException,
                                                                                                   DepoException;

        /**
         * build an entity using a default factory
         */
        public ResourceEntityBase build(Instance inst, String project) throws EntityException, DepoException;
    }

    public static interface entityFactory {
        /**
         * factory method for obtaining instance
         */
        public ResourceEntityBase getInstance(Instance inst, String project) throws EntityException;
    }

    static class simpleResourceEntityBuilder implements builder, entityFactory {
        public ResourceEntityBase getInstance(Instance inst, String project) throws EntityException {
            return new ResourceEntityInstance(inst, project);
        }

        public ResourceEntityBase build(Instance inst, String project) throws EntityException, DepoException {
            return build(this, inst, project);
        }

        public ResourceEntityBase build(entityFactory factory, Instance inst, String project) throws EntityException,
                                                                                                   DepoException {
            ExtMap map = inst.getKnowledgeMap();
            String detOrder = resourceOrderForUri(inst, project);
            Cls c = inst.getType();
            logger.debug("building resource: " + inst.getMaprefUri());

            ResourceEntityBase rei = factory.getInstance(inst, project);
            rei.setResourceType(c.getName());
            rei.setResourceOrder(detOrder);

            rei.setResourceName(inst.getName());
            rei.setDescription(inst.getDocumentation());

            // Parent components
            rei.setReferers(EntityFacility.getReferersCollection(map, inst, rei));
            return rei;
        }
    }


    static class simpleSettingEntityBuilder extends simpleResourceEntityBuilder implements builder, entityFactory {
        public ResourceEntityBase getInstance(Instance inst, String project) throws EntityException {
            return new SettingEntityInstance(inst, project);
        }

        public ResourceEntityBase build(Instance inst, String project) throws EntityException, DepoException {
            return build(this, inst, project);
        }

        public ResourceEntityBase build(entityFactory factory, Instance inst, String project) throws EntityException,
                                                                                                   DepoException {
            SettingEntityBase sei = (SettingEntityBase) super.build(factory, inst, project);
            if (sei == null) {
                return null;
            }
            logger.debug("building setting: " + inst.getMaprefUri());
            ExtMap map = inst.getKnowledgeMap();
            Cls cls = inst.getType();
            String settype = inst.getStringProperty(Types.settingType.getURI());
            String setval = inst.getStringProperty(Types.settingValue.getURI());
            sei.setSettingType(settype);
            sei.setSettingValue(setval);
            return sei;
        }
    }


}
