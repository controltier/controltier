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
 * MapUtil2.java
 *
 * Created on October 28, 2002, 5:32 PM
 * $Id: MapUtil2.java 9711 2010-01-15 21:16:10Z ahonor $
 */

//package org.opendepo.services.viewer;
package org.opendepo.services.servlet.depo.viewer;


import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.entity.Stopwatch;
import org.opendepo.services.mbuilder.MbuilderFacility;
import org.opendepo.services.mbuilder.Module;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.utils.Mapper;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;


/**
 * MapUtil provides utility methods for accessing the information present in the KnowledgeMap. Uses the EntityFacility
 * and framework.
 *
 * @author greg
 */
public class MapUtil2 {
    Logger logger = Logger.getLogger(MapUtil2.class);

    /**
     * Setting order name
     */
    public static String SET_ORDER = Types.Setting.getLocalName();
    /**
     * Command order name
     */
    public static String COM_ORDER = Types.Command.getLocalName();
    /**
     * Statistic order name
     */
    public static String STA_ORDER = Types.Statistic.getLocalName();
    /**
     * ProjectTask order name
     */
    public static String TAS_ORDER = "ProjectTask";
    /**
     * Assembly order name
     */
    public static String ASM_ORDER = Types.Assembly.getLocalName();
    /**
     * Resource order name
     */
    public static String RES_ORDER = Types.Resource.getLocalName();
    /**
     * Node order name
     */
    public static String NOD_ORDER = Types.Node.getLocalName();
    /**
     * Package order name
     */
    public static String PAC_ORDER = Types.Package.getLocalName();
    /**
     * Deployment order name
     */
    public static String DEP_ORDER = Types.Deployment.getLocalName();

    public static String REF_ORDER = Types.Reference.getLocalName();
    private GraphQueryParameters params;
    private ExtMap map;

    /**
     * Creates a new instance of MapUtil
     */
    public MapUtil2(GraphQueryParameters params) {
        this.params = params;
    }

    private synchronized ExtMap getMap() throws MapUtilException {
        if (null != map) {
            return map;
        }
        try {
            map = MetadataFacility.instance().getProject(params.getFrameworkProject());
            return map;
        } catch (DepoException e) {
            throw new MapUtilException("Unable to get map for project: " + params.getFrameworkProject(), e);
        }
    }

    /**
     * get detail about a selected ManagedEntity from the Map
     */
    public ManagedEntity getManagedEntity(String maprefUri) throws MapUtilException {
        ManagedEntity me = null;
        try {
            URI uri = new URI(maprefUri);
        } catch (URISyntaxException exc) {
            throw new MapUtilException("Invalid mapref URI: " + maprefUri, exc);
        }


        return managedEntity(maprefUri, null, null);
    }


    private ManagedEntity managedEntity(String maprefUri, String order, Collection exclude)
            throws MapUtilException {
        return managedEntity(maprefUri, order, exclude, false);
    }


    private ManagedEntity managedEntity(String maprefUri, String order, Collection exclude, boolean isSelection)
            throws MapUtilException {
        final String project = params.getFrameworkProject();
        final ExtMap map = getMap();
        final Instance inst;
        final ManagedEntity me;
        try {
            inst = map.getInstance(Utility.instanceRef(maprefUri));
            if (null == inst) {
                throw new MapUtilException("The instance '" + maprefUri + "' does not exist in map.");
            }
            me = new ManagedEntity(inst);
            if (Types.Mediator.getLocalName().equals(me.getOrder())) {
                me.setManagesDeployments(true);
            } else if (DEP_ORDER.equals(me.getOrder())) {
                final Boolean isManager = map.getBooleanProperty(inst, Types.manages_deployments.getURI());
                me.setManagesDeployments(isManager != null && isManager.booleanValue());
            }
            if (!isSelection && order != null && !order.equals(me.getOrder())) {
                //requested Uri is not the right order
                logger.debug("exclude " + maprefUri + ", incorrect order found");
                return null;
            }

            if (!isSelection && me.isManagesDeployments() && exclude.contains(GraphConstants.OPTION_MANAGEMENT)) {
                return null;
            }

            if (!isSelection && null != exclude && exclude.contains(me.getOrder())) {
                if (!DEP_ORDER.equals(me.getOrder()) || !me.isManagesDeployments() || exclude.contains(GraphConstants.OPTION_MANAGEMENT)) {
                    logger.debug("exclude " + maprefUri + ", excluded.  manager? " + me.isManagesDeployments() + ", order: "
                            + me.getOrder());
                    return null;
                }
            }
            if (SET_ORDER.equals(me.getOrder())) {

                String settype = inst.getStringProperty(Types.settingType.getURI());
                String setval = inst.getStringProperty(Types.settingValue.getURI());
                me.setSettingType(settype);
                me.setSettingValue(setval);

            }
            me.setReferrerTags(new HashSet(inst.getReferrerTags()));
            me.setResourceTags(new HashSet(inst.getResourceTags()));
            me.setName(inst.getName());


            // Parent components
            Collection refs = inst.getReferers();
            me.setReferrerUris(Mapper.beanMap("maprefUri", refs));
            if (Workbench.getPlugin("Modules") != null) {
                if (DEP_ORDER.equals(me.getOrder())) {
                    String modUri = map.getResourceProperty(inst, Types.controller_module.getURI());
                    if (null != modUri) {
                        try {
                            ModuleMapStrategy modmap = MbuilderFacility.instance(map);
                            if (modmap.moduleExists(modUri)) {
                                Module m = modmap.getModule(modUri);
                                me.setControllerModuleName(m.getName());
                                Revis mHeadRev = m.getHeadRevision();
                                me.setControllerModuleVersion(null != mHeadRev
                                                              ? mHeadRev.getRevisionNumber().toInt() : 0);
                                me.setControllerModuleUri(modUri);
                            }

                        } catch (Exception e) {
                            logger.warn(e);
                            throw new MapUtilException("Error getting Module Builder plugin access", e);
                        }
                    }
                }
            }
            return me;
        } catch (DepoException e) {
            throw new MapUtilException("unable to retrieve instance: " + e, e);
        }

    }


    /**
     * Get all ManagedEntities for the given order
     *
     * @param order order name
     * @return Collection of ManagedEntity
     * @throws MapUtilException
     */
    private Collection listResourcesForOrder(String order, Collection exclude) throws MapUtilException {
        Collection instances = Collections.synchronizedList(new ArrayList());
        Collection found = Collections.synchronizedList(new ArrayList());
        Stopwatch stp = new Stopwatch(logger, true);
        if (order == null) {
            order = RES_ORDER;
        }
        ExtMap map;
        try {
            stp.start("get order class " + order);
            map = getMap();
            Cls entCls = map.getCls(map.getTypeURI(order));
            if (entCls == null) {
                throw new MapUtilException("Order " + order + " not found");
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
            throw new MapUtilException(e);
        }
        stp.mark("start iterate instances");
        // package the entities up as beans
        for (Iterator iter = found.iterator(); iter.hasNext();) {
            InstanceRef inst = (InstanceRef) iter.next();

            ManagedEntity res = managedEntity(inst.getMaprefUri(), null, exclude);
            if (null != res) {
                instances.add(res);
                logger.debug("added entity, name: " + res.getName());
            }

        }
        stp.mark();
        stp.report();
        return instances;
    }

    /**
     * get the URIs of all resources of the entity, of the given order
     *
     * @param maprefUri entity uri
     * @param order     name of order or null
     * @return Collection of String (URIs)
     * @throws MapUtilException
     */
    private Collection simpleListResourcesOfOrderForEntity(String maprefUri, String order)
            throws MapUtilException {
        //logger.debug("listResourcesOfOrderForEntity(): req order :"+order+" resources of "+ent.getMaprefUri());
        Stopwatch sp = new Stopwatch(logger, true, "simpleListResourcesOfOrderForEntity");

        Collection instances = new ArrayList();
        String project = params.getFrameworkProject();
        String ord = order;
        if (ord == null) {
            ord = RES_ORDER;
        }
        try {
            ExtMap map = getMap();
            Cls entCls = map.getCls(map.getTypeURI(ord));
            if (entCls == null) {
                throw new MapUtilException("Order " + order + " not found");
            }
            Instance inst = map.getInstance(Utility.instanceRef(maprefUri));
            if (inst == null) {
                throw new MapUtilException("Instance " + maprefUri + " not found");
            }
            sp.start("getResources from map for instance");
            Collection res = map.getResources(inst);
            sp.mark("getResources done");
            logger.debug("got resources: " + res.size());
            for (Iterator i = res.iterator(); i.hasNext();) {
                Instance resinst = (Instance) i.next();
                Cls rescls = resinst.getType();
                if (ord.equals(RES_ORDER) || rescls.getOrderName().equals(ord)) {//map.hasSuperclass(rescls, entCls)){
                    logger.debug("get simple resource entity: " + resinst.getMaprefUri());
//                    ManagedEntity r2 = managedEntity(resinst.getMaprefUri(), order);
//                    if (r2 != null) {

                    instances.add(resinst.getMaprefUri());
//                    }
                }
            }
            sp.mark("iterate done");
            sp.report();
        } catch (DepoException e) {
            logger.error("Failed listing instances", e);
            throw new MapUtilException(e);
        }

        return instances;
    }

    /**
     * Get the entities which refer to the module.
     *
     * @param entities  HashMap the entities will be added to
     * @param moduleUri URI of the module
     * @param exclusion set of exclusion options
     * @throws MapUtilException
     */
    public void getModuleReferrers(HashMap entities, String moduleUri, Collection exclusion) throws MapUtilException {
        ExtMap map = getMap();

        final Collection matching;
        try {
            matching = map.instancesWithResourceProperty(Types.controller_module.getURI(), moduleUri);
        } catch (DepoException e) {

            logger.error("Failed listing references", e);
            throw new MapUtilException(e);
        }
        for (Iterator i = matching.iterator(); i.hasNext();) {
            Instance instance = (Instance) i.next();
            String resUri = instance.getMaprefUri();
            ManagedEntity mres = (ManagedEntity) entities.get(resUri);
            if (mres == null) {
                mres = managedEntity(resUri, null, exclusion);
                if (null != mres) {
                    entities.put(resUri, mres);
                }
            }
        }
    }

    /**
     * Fills the entities HashTable with  ManagedEntities that should be displayed, based on the view direction.
     *
     * @param entities     a Hashtable of {@link ManagedEntity} objects, keyed by URI
     * @param selectionURI the URI of the selected entity
     * @param scope        the name of the scoped order
     * @param dirInternal  true to get internal dependencies, external otherwise
     * @param get          a collection of URI strings to get the resources for
     * @return Collection of new URI strings that have been added to the entities hash.
     */
    public Collection getResources(Hashtable entities,
                                   String selectionURI,
                                   String scope,
                                   boolean dirInternal,
                                   Collection get,
                                   Collection exclusion) throws MapUtilException {
        Iterator i = get.iterator();
        logger.debug("calling getResources");

        ArrayList newUris = new ArrayList();
        while (i.hasNext()) {
            String uri = (String) i.next();
            ManagedEntity me = (ManagedEntity) entities.get(uri);
            logger.debug("getResources for: " + uri);
            if ((selectionURI != null && !uri.equals(selectionURI))
                    && scope != null && !scope.equals(me.getOrder())) {
                //TODO: proximity
                //don't fill-in refs for entities we aren't scoped to examine
                continue;
            }
            if (me == null) {
                //logger.warn("managed entity missing from entities : " + uri);
                continue;
            }
            
            //determine the list of reference URIs which are not already
            // in the collection of entities by following the
            // resources/referer path as appropriate
            GraphVizDataGeneratorImpl.Stopwatch st = new GraphVizDataGeneratorImpl.Stopwatch();

            if (dirInternal) {//resources
                Collection t;
                st.start("simpelListResourcesOfOrderForEntity: " + me.getURI());
                t = simpleListResourcesOfOrderForEntity(me.getURI(), scope);
                st.mark("simpeListResourcesOfOrderForEntity returned");
                st.mark("iterate over resources start");
                for (Iterator ti = t.iterator(); ti.hasNext();) {
                    String resUri = (String) ti.next();
                    ManagedEntity mres = (ManagedEntity) entities.get(resUri);
                    if (mres == null) {
                        mres = managedEntity(resUri, null, exclusion);
                        if (null != mres) {
                            entities.put(resUri, mres);
                            newUris.add(resUri);
                        } else {
                            continue;
                        }
                    }
                    if (SET_ORDER.equals(mres.getOrder())) {
                        entities.remove(resUri);
                        //add setting values for the selected entity, but not as a resource
                        //logger.debug("getSettings: found setting: "+sres.getMaprefUri()+" name:" +sres.getResourceName()+" value:"+sres.getSettingValue());
                        me.setSetting(mres.getName(),
                                mres.getSettingValue(),
                                mres.getClassName(),
                                mres.getURI());

                    } else {
                        me.setResource(mres);
                        mres.setReferer(me);
                    }
                    //logger.warn("getResources: resource "+res.getMaprefUri()+" is of order "+res.getResourceOrder());

                }
                st.mark("iterate over resources end");
            } else {//referers

                for (Iterator ti = me.getReferrerUris().iterator(); ti.hasNext();) {
                    String refUri = (String) ti.next();
                    logger.debug("getResources external view: found referrer: " + refUri);
                    //NB: we wouldn't have a Setting as a referer would we?
                    if (!entities.containsKey(refUri)) {
                        ManagedEntity r2 = managedEntity(refUri, null, exclusion);
                        if (null == r2) {
                            continue;
                        }
                        me.setResource(r2);
                        r2.setReferer(me);
                        entities.put(refUri, r2);
                        newUris.add(refUri);
                        logger.debug("created new referrer ME: " + refUri);
                    } else {
                        //nb. "resource" and "referer" relations between
                        // managedEntities mean the opposite when the
                        // view direction is external.
                        ManagedEntity res = (ManagedEntity) entities.get(refUri);
                        me.setResource(res);
                        res.setReferer(me);
                        logger.debug("referrer ME already existed: " + refUri);
                    }
                }

            }

        }//while
        return newUris;
    }

    private Collection simpleListReferencesForEntity(String maprefUri) throws MapUtilException {
        logger.debug("simpleListReferencesForEntity(): resources of " + maprefUri);
        Stopwatch sp = new Stopwatch(logger, true, "simpleListReferencesForEntity");

        Collection references = new ArrayList();
        String project = params.getFrameworkProject();

        try {
            ExtMap map = getMap();
            Instance inst = map.getInstance(Utility.instanceRef(maprefUri));
            if (inst == null) {
                throw new MapUtilException("Instance " + maprefUri + " not found");
            }
            sp.start("getReferences from map for instance");
            Collection res = map.getReferences(inst);
            sp.mark("getReferences done");
            logger.debug("got references: " + res.size());
            for (Iterator i = res.iterator(); i.hasNext();) {
                Reference refinst = (Reference) i.next();
                logger.debug("get simple resource entity: " + refinst.getReferenceMaprefUri());
                ManagedEntity me = new ManagedEntity();
                me.setURI(refinst.getReferenceMaprefUri());
                me.setName(refinst.getName());
                me.setClassName("Reference");
                me.setOrder("Reference");
//                me.setDescription(refinst.getDescription());
                references.add(me);
            }
            sp.mark("iterate done");
            sp.report();
        } catch (DepoException e) {
            logger.error("Failed listing references", e);
            throw new MapUtilException(e);
        }
        logger.debug("simpleListReferencesForEntity(): number of references found: " + references.size());
        return references;
    }

    public Collection getReferences(final Hashtable entities,
                                    final String selectionURI,
                                    final String scope,
                                    final boolean dirInternal,
                                    final Collection get) throws MapUtilException {
        final Iterator i = get.iterator();
        logger.debug("calling getReferences");

        final List newUris = new ArrayList();
        while (i.hasNext()) {
            final String uri = (String) i.next();
            final ManagedEntity me = (ManagedEntity) entities.get(uri);
            if ((selectionURI != null && !uri.equals(selectionURI))
                    && scope != null && !scope.equals(me.getOrder())) {
                continue;
            }

            if (me == null) {
                //logger.warn("Entity was missing in getReferences: " + uri);
                continue;
            }
            //determine the list of reference URIs which are not already
            // in the collection of entities
            GraphVizDataGeneratorImpl.Stopwatch st = new GraphVizDataGeneratorImpl.Stopwatch();

            if (dirInternal) {
                final Collection refs;
                st.start("simpleListReferencesForEntity: " + me.getURI());
                refs = simpleListReferencesForEntity(me.getURI());
                logger.debug(" refs size: " + refs.size());
                st.mark("simpleListReferencesForEntity returned");
                st.mark("iterate over refs start.");
                for (Iterator iter = refs.iterator(); iter.hasNext();) {
                    ManagedEntity res = (ManagedEntity) iter.next();
                    logger.debug("processing reference: " + res.getURI());
                    ManagedEntity mres = (ManagedEntity) entities.get(res.getURI());
                    if (mres == null) {
                        logger.debug("creating new ManagedEntity for reference: " + res.getURI());


                        me.setReference(res);
                        res.setReferer(me);
                        //entities.put(r2.getURI(), r2);
                        newUris.add(res.getURI());
                    } else {
                        logger.debug("found existing Controller reference: " + res.getURI());
                        me.setReference(mres);
                        mres.setReferer(me);
                    }
                }
                st.mark("iterate over references end");
            }

        }
        return newUris;
    }

    /**
     * get all of the entities to be shown, given the selection URI and the scope
     *
     * @param selectionURI the URI of the selected entity or null
     * @param scope        the name of the scoped order, or null
     * @return all ManagedEntities matching the parameters
     */
    public Hashtable getManagedEntities(String selectionURI, String scope, Collection exclude) throws MapUtilException {
        Hashtable ents = new Hashtable();
        if (selectionURI != null) {
            ManagedEntity me = managedEntity(selectionURI, null, exclude, true);
            ents.put(me.getURI(), me);
        } else {

            Collection c;
            c = listResourcesForOrder(scope, exclude);
            for (Iterator i = c.iterator(); i.hasNext();) {
                ManagedEntity res = (ManagedEntity) i.next();
                ents.put(res.getURI(), res);
            }
        }
        return ents;
    }


    /**
     * Exception for map util
     */
    public class MapUtilException extends GeneratorException {
        public MapUtilException() {
            super();
        }

        public MapUtilException(String msg) {
            super(msg);
        }

        public MapUtilException(String msg, Throwable t) {
            super(msg, t);
        }

        public MapUtilException(Throwable t) {
            super(t);
        }
    }
}
