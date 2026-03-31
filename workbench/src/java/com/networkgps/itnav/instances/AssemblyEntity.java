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
// $Id: AssemblyEntity.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import com.networkgps.itnav.colony.wrap.AssemblyEntImpl;
import com.networkgps.itnav.colony.wrap.IResourceEnt;
import com.networkgps.mbuilder.IModuleBean;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.Map;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.entity.EntityFacility;
import org.opendepo.services.entity.EntityManager;
import org.opendepo.services.entity.EntityManagerException;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.project.ProjectFacility;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.mbuilder.MbuilderFacility;
import org.opendepo.services.mbuilder.Module;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.utils.Mapper;

import java.util.*;


/**
 * Base class for instance entity objects
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class AssemblyEntity extends ResourceEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(AssemblyEntity.class.getName());
    public static final String ORDERNAME = "Assembly";
    private IModuleBean controllerModule = null;
    private String controllerModuleUri = null;
    private boolean updateControllerModule = false;
    /**
     * if true, preserve existing resources when updating.
     */
    private boolean includeExistingResources = true;

    /**
     * Constructor
     *
     * @param maprefUri
     *
     * @since			JDK1.3
     */

    public AssemblyEntity(String maprefUri) {
        super(maprefUri);
        setIsAssembly(true);
        setResourceOrder(getOrderName());
        this.resources = new String[0];
        this.selectedResources = new String[0];
        this.sortedResources=new ArrayList();
        this.resourceTags = new String[0];
        this.suggestedResources = new HashMap();
        this.allowedClasses = new ArrayList();
        this.singletonAllowedClasses = new HashMap();
        this.references = new HashMap();
        this.resourceMap = new HashMap();
        this.selectedResourceMap = new HashMap();
        this.selectedSingletonInstance = new HashMap();

    }

    private String[] resourceTags = {};
    private String newResourceTagName;
    private String newResourceTagDescription;
    private java.util.Map suggestedResources;

    private String orderName = ORDERNAME;

    public String getOrderName() {return this.orderName;}

    // Resources.
    private String[] resources = {};

    public String[] getResources() {return this.resources;}

    public void setResources(String[] resourceUris) { this.resources = resourceUris;}

    /**
     * Returns true if the given uri is present in the resources String[]
     * @param uri
     * @return
     */
    public boolean getResourcesContainsUri(String uri) {
        if(null==getResources() || getResources().length<1){
            return false;
        }
        HashSet set = new HashSet(Arrays.asList(getResources()));
        return set.contains(uri);
    }
    private Collection sortedResources = null;

    /**
     * set the sorted collection of resources (should be sorted)
     */
    public void setSortedResources(Collection sortedResources) {
        this.sortedResources = sortedResources;
    }

    /**
     * get the sorted collection of resources
     */
    public Collection getSortedResources() {
        return sortedResources;
    }

    private HashMap selectedResourceMap;

    public HashMap getSelectedResourceMap() {return this.selectedResourceMap;}

    public void setSelectedResourceMap(HashMap hm) {this.selectedResourceMap = hm;}

    private String[] selectedResources = {};

    public String[] getSelectedResources() {return this.selectedResources;}

    public void setSelectedResources(String[] selectedUris) {this.selectedResources = selectedUris;}

    /**
     * Takes an array of URI strings and adds them to the selectedResources array
     *
     * @param selectedUris a <code>String[]</code> array of maprefUris
     */
    public void mergeSelectedResources(String[] selectedUris) {
        java.util.List mergedSelectedResources = new ArrayList();
        mergedSelectedResources.addAll(Arrays.asList(getSelectedResources()));
        for (int i = 0; i < selectedUris.length; i++) {
            String mapref = selectedUris[i];
            if (!mergedSelectedResources.contains(mapref)) {
                logger.debug("adding selected resource mapref: " + mapref);
                mergedSelectedResources.add(mapref);
            }
        }
        this.selectedResources = (String[]) mergedSelectedResources.toArray(new String[mergedSelectedResources.size()]);
    }

    private HashMap resourceMap;

    public HashMap getResourceMap() {return this.resourceMap;}

    public void setResourceMap(HashMap hm) {this.resourceMap = hm;}

    public void setResource(String key, Object value) {
        getResourceMap().put(key, value);
    }

    public Object getResource(String key) {
        return getResourceMap().get(key);
    }

    private Collection allowedClasses;

    public Collection getAllowedClasses() {return this.allowedClasses;}

    public void setAllowedClasses(Collection clses) {this.allowedClasses = clses;}

    private HashMap singletonAllowedClasses;

    private HashMap resourcesOrderCountMap = new HashMap();

    /**
     * Returns a list of Reference objects for this Assembly
     *
     * @return
     */
    public Collection getReferences() {
        return references.values();
    }

    /**
     * Reference to a Map of Reference objects
     */
    private final java.util.Map references;


    /**
     * Updates the references map with a Reference object
     *
     * @param rb
     */
    public void updateReferences(final ReferenceBean rb) {
        references.put(rb.getReferenceMaprefUri(), rb);
    }

    public void removeReference(final ReferenceBean rb) {
        if (references.containsKey(rb.getReferenceMaprefUri())) {
            references.remove(rb.getReferenceMaprefUri());
        }
    }

    public String toString() {
        return "AssemblyEntity[" +
               "uri: " + getMaprefUri() +
               ", name: " + getResourceName() +
               ", desc: " + getDescription() +
               ", order: " + getOrderName() +

               "]"

            ;
    }

    public void initializeFromDefaults(ExtMap map) throws ResourceException {
        super.initializeFromDefaults(map);
        ClassEntity ce = new ClassEntity(map.getTypeURI(getResourceType()));
        ce.setProject(getProject());
        ce.load(map);
        ce.setPropertiesMap(map);
        java.util.Map propMap = ce.getPropertiesMap();
        Set keys = propMap.keySet();
        String[] defaults = {};
        for (Iterator iter = keys.iterator(); iter.hasNext();) {
            String propMapref = (String) iter.next();
            logger.debug("initializeFromDefaults() processing prop: " + propMapref);
            PropertyEntity pe = (PropertyEntity) propMap.get(propMapref);

            // Own props
            if (propMapref.equals(Types.resources.getURI())) {
                defaults = pe.getDefaultValues(map);
            }
        }
        Vector v = new Vector();
        v.addAll(Arrays.asList(defaults));
        getSelectedResourceCollection(v, map);

    }


    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateBasicProperties(ExtMap map) throws ResourceException {
        super.populateBasicProperties(map);
        logger.debug(this.getClass().getName() + ": populateBasicProperties for URI: " + getMaprefUri());

        Collection tags = getEntityInstance().getResourceTags();
        setResourceTags((String[]) tags.toArray(new String[tags.size()]));
    }

    /*
    * Retrieve the properties collection and iterate over each item
    * setting member attributes from the map data. This method should
    * be overridden by subclasses to add their own specific data.
    */
    protected void populateProperties(ExtMap map) throws ResourceException {
        super.populateProperties(map);
        logger.debug(this.getClass().getName() + ": populateProperties for URI: " + getMaprefUri());

        Vector rv = new Vector();
        final Vector refs = new Vector();
        for (Iterator iter = getProperties().iterator(); iter.hasNext();) {

            final HashMap hashMap = (HashMap) iter.next();

            final String pred = (String) hashMap.get("predicate");
            // Resources
            if (pred.equals(Types.resources.getURI())) {
                String resMaprefUri = (String) hashMap.get("maprefUri");
                rv.add(resMaprefUri);
            }
            // References
            if (pred.equals(Types.references.getURI())) {
                final String refMaprefUri = (String) hashMap.get("maprefUri");
                refs.add(refMaprefUri);
            }

        }
        // Child resources
        getSelectedResourceCollection(rv, map);

        // refererence objects
        fillReferences(refs, map);

        //if a Module object, set the controller module correctly
            if(map.hasSuperclass(Utility.clsRef(getResourceType()),Utility.clsRef("Module"))){
        String modUri = getEntityInstance().getResourceProperty(Types.controller_module.getURI());
            //TODO: assume controller module based on type name if not set
            if (null != modUri) {
                try {
                    com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(map);

                    setControllerModule(a.getModuleNoDAV(org.opendepo.services.mbuilder.utils.Utility.moduleRef(modUri)));
                    setControllerModuleUri(modUri);
                } catch (Exception e) {
                    logger.warn("Error getting Module Builder plugin access: " + e.getMessage(),
                                e);
                    //throw new ResourceException("Error getting Module Builder plugin access", e);
                }
            }
        }

        try {
            final ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
            if (mbuilder.moduleExistsWithName(getResourceType())) {
                final String moduleUri = mbuilder.getModuleUri(getResourceType());
                final Module module = mbuilder.getModule(moduleUri);
                final int prox = module.getProximityConstraint();
                final String direction = module.getDirectionConstraint();
                if ((null != direction && !"".equals(direction)) ) {
                    setViewProximityConstraint(prox);
                    setViewDirectionConstraint(direction);
                }
            }
        } catch (MbuilderException e) {
            logger.warn("Error getting Module map strategy access: " + e.getMessage(), e);
        } catch (DepoException e) {
            logger.warn("Error getting Module map strategy access: " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            logger.warn("Error getting Module map strategy access: " + e.getMessage(), e);
        }
    }

    public IModuleBean getControllerModule() {
        return controllerModule;
    }

    public void setControllerModule(IModuleBean controllerModule) {
        this.controllerModule = controllerModule;
    }

    public String getControllerModuleUri() {
        return controllerModuleUri;
    }

    public void setControllerModuleUri(String controllerModuleUri) {
        this.controllerModuleUri = controllerModuleUri;
    }

    public boolean isUpdateControllerModule() {
        return updateControllerModule;
    }

    public void setUpdateControllerModule(boolean updateControllerModule) {
        this.updateControllerModule = updateControllerModule;
    }

    public boolean isIncludeExistingResources() {
        return includeExistingResources;
    }

    public void setIncludeExistingResources(boolean includeExistingResources) {
        this.includeExistingResources = includeExistingResources;
    }

    private static class orderCounter extends Mapper {
        ArrayList reslist;
        java.util.Map resorders;
        public orderCounter(java.util.Map resorders,ArrayList reslist){
            this.resorders=resorders;
            this.reslist=reslist;
        }
        public Object map(Object a) {
            Instance in = (Instance) a;
            if(null!=resorders){
                try {
                    String ordername = in.getOrder().getName();
                    if (null == resorders.get(ordername)) {
                        resorders.put(ordername, new Integer(1));
                    } else {
                        Integer count = (Integer) resorders.get(ordername);
                        resorders.put(ordername, new Integer(count.intValue() + 1));
                    }
                } catch (DepoException e) {

                }
            }
            if(null!=reslist){
                reslist.add(in.getMaprefUri());
            }
            return null;
        }
    }

    /*
     * Instances of the Assembly class or its subclasses have bound resources. These
     * bound resourecs are passed in as selectedUris. The web tier needs a string
     * array with their maprefUris and a hashmap to contain the objects converted to beans
     */
    protected void getSelectedResourceCollection(Collection selectedUris, ExtMap map) throws ResourceException {
        final HashMap resMap = new HashMap();
        final Vector rv = new Vector();
        HashMap ordercount=new HashMap();
        for (Iterator iter = selectedUris.iterator(); iter.hasNext();) {
            String maprefUri = (String) iter.next();
            // Firstly let's be sure this instance isn't a dangling reference!
            try {
                if (!map.instanceExists(Utility.instanceRef(maprefUri))) {
                    logger.error("Skipping object that does not exist in map: " + maprefUri);
                    continue;
                }
                Instance ri = map.getInstance(Utility.instanceRef(maprefUri));
                Cls rc = ri.getType();
                setSelectedSingletonInstance(rc.getName(), ri.getMaprefUri());
                String ordername = rc.getOrderName();
                ResourceEntity rb = ResourceEntity.instanceForOrder(maprefUri,ordername);
                rb.setProject(getProject());
                rb.setResourceName(ri.getName());
                rb.setResourceType(rc.getName());
                rb.setEntityInstance(ri);
                rb.setDescription(ri.getDocumentation());
                Collection referrerTags1 = ri.getReferrerTags();
                rb.setReferrerTags((String[]) referrerTags1.toArray(new String[referrerTags1.size()]));
                rb.loadBasic(map);
                resMap.put(maprefUri, rb);
                if(rb.isAssembly()){
                    AssemblyEntity ent=(AssemblyEntity) rb;
                    Collection resources = map.getResources(ri);
                    final HashMap resorders=new HashMap();
                    final ArrayList reslist=new ArrayList();
                    Mapper.map(new orderCounter(resorders, reslist), resources);
                    ent.setResources((String[]) reslist.toArray(new String[reslist.size()]));
                    ent.setResourcesOrderCountMap(resorders);
                }
                Collection referrers=map.getReferers(ri);
                final HashMap reforders = new HashMap();
                final ArrayList reflist = new ArrayList();
                Mapper.map(new orderCounter(reforders, reflist), referrers);
                rb.setReferers((String[]) reflist.toArray(new String[reflist.size()]));
                rb.setReferrersOrderCountMap(reforders);
                rv.add(maprefUri);

            } catch (DepoException e) {
                throw new ResourceException(e);
            }
        }

        String[] maprefUris = (String[]) rv.toArray(new String[rv.size()]);
        setSortedResources(ResourceEntity.sortInstancesList(resMap.values()));
        setResourceMap(resMap);
        setResources(maprefUris);
        setSelectedResources(maprefUris);
        setSelectedResourceMap(resMap);
        setResourcesOrderCountMap(ordercount);
    }

    /**
     * Populates the references collection with ReferenceBean objects
     *
     * @param referenceUris
     * @param map
     *
     * @throws ResourceException
     */
    protected void fillReferences(final Collection referenceUris, final ExtMap map) throws ResourceException {
        logger.debug("AssemblyEntity.fillReferences() number of references found: " + referenceUris.size());
        for (Iterator iter = referenceUris.iterator(); iter.hasNext();) {
            final String refUri = (String) iter.next();
            try {
                if (map.referenceExists(Utility.referenceRef(getMaprefUri(), refUri))) {
                    final Reference ref = map.getReference(Utility.referenceRef(getMaprefUri(), refUri));
                    final ReferenceBean rb = new ReferenceBean();
                    rb.fill(ref);
                    rb.setFrameworkProject(getProject());
                    /**
                     * If the reference object has a valid project, then lookup the referred object to see
                     * if it is resolvable.
                     */
                    if (ProjectFacility.instance().projectExists(ref.getResourceProject())) {
                        final Map aMap = MetadataFacility.instance().getProject(ref.getResourceProject());
                        final Collection found = aMap.getInstances(ref.getResourceType(), ref.getResourceName());
                        if (found.size() > 0) {
                            final Instance entinst = (Instance) found.iterator().next(); // take the 1st one.
                            rb.setResourceMaprefUri(entinst.getMaprefUri());
                            rb.setResourceExists(Boolean.TRUE.toString());
                        }
                    }
                    /**
                     * Update the References map with this ReferenceBean
                     */
                    updateReferences(rb);
                } else {
                    logger.error("Skipping Reference object which does not exist in map: " + refUri);
                }
            } catch (DepoException e) {
                throw new ResourceException(e);
            }
        }
    }

    /*
     * Filter the resources using property facets and return. Used by the
     * ResourceInput action class.
     */
    public void getConstrainedResourceCollection(ExtMap kMap) throws ResourceException {

        HashMap map = new HashMap();
        Instance instance;
        Property property;
        Property referrers;
        Cls cls;
        Collection found;
        Collection singleton;
        Collection supers;
        HashSet superUris;
        try {
            instance = kMap.getInstance(this);
            property = kMap.getProp(Types.resources.getURI());
            referrers = kMap.getProp(Types.referrers.getURI());
            cls = instance.getType();
            found = property.getAllowedClses(cls);
            singleton = property.getSingletonAllowedClses(cls);
            logger.debug("found singletonAllowedClses: " + singleton.size());
            supers = kMap.getSuperclasses(cls);
            supers.add(cls);
            superUris = new HashSet(Mapper.beanMap("maprefUri", supers));

        } catch (DepoException e) {
            throw new ResourceException(e);
        }


        final Vector rv = new Vector();
        final HashMap resourceMap = new HashMap();
        final HashSet seenClses = new HashSet();
        Collection ress = Arrays.asList(getSelectedResources());
        try {
            for (Iterator i = singleton.iterator(); i.hasNext();) {
                Cls allowedCls = (Cls) i.next();
                setSingletonAllowedClasses(allowedCls.getName(), "true");
                logger.debug("set singleton: " + allowedCls.getName() + ": true");
                ClassEntity ce = new ClassEntity(allowedCls.getMaprefUri());
                ce.setProject(getProject());
                ce.loadMinimal(kMap);
                getAllowedClasses().add(ce);
                seenClses.add(allowedCls.getName());
                logger.debug("looking for instances of singletonAllowedClass: "
                             + allowedCls.getName());

                    Collection allwedClsInstances = kMap.getInstances(allowedCls);
                    //allwedClsInstances.add(allowedCls);
                    for (Iterator siter = allwedClsInstances.iterator(); siter.hasNext();) {
                        Instance inst = (Instance) siter.next();
                        if ((inst.getMaprefUri()).equals(instance.getMaprefUri())) {
                            // don't allow yourself to be child
                            continue;
                        }

                        Cls c = inst.getType();
                        Collection allowedRefs = referrers.getAllowedClses(c);
                        boolean allowed=false;
                        for (Iterator j = allowedRefs.iterator(); j.hasNext();) {
                            Cls allowedRef = (Cls) j.next();
                            if(superUris.contains(allowedRef.getMaprefUri())){
                                allowed=true;
                                break;
                            }
                        }
                        if(!allowed){
                            continue;
                        }
                        ResourceEntity rb = new ResourceEntity(inst.getMaprefUri());
                        rb.setProject(getProject());
                        rb.setResourceName(inst.getName());
                        rb.setResourceType(c.getName());
                        rb.setResourceOrder(c.getOrderName());
                        rb.setDescription(inst.getDocumentation());
                        rb.setEntityInstance(inst);
                        rb.setExclusionGroup(allowedCls.getName());
                        Collection referrerTags1 = inst.getReferrerTags();
                        rb.setReferrerTags((String[]) referrerTags1.toArray(new String[referrerTags1.size()]));
                        resourceMap.put(inst.getMaprefUri(), rb);
                        if(ress.contains(rb.getMaprefUri())){
                            //this instance is a resource, so set the singleton instance value
                            logger.debug(
                                "found singleton instance which is already a resource, setting selectedSingletonInstance for "
                                + allowedCls.getName());
                            setSelectedSingletonInstance(allowedCls.getName(), rb.getMaprefUri());
                        }
                        rv.add(rb.getMaprefUri());
                        logger.debug("added singletonAllowed instance: " + rb.getResourceName());
                    }
            }
            // for each allowed class found, get it's subclasses and direct instances
            for (Iterator iter = found.iterator(); iter.hasNext();) {
                Cls allowedCls = (Cls) iter.next();
                if (seenClses.contains(allowedCls.getName())) {
                    continue;
                }
                ClassEntity ce = new ClassEntity(allowedCls.getMaprefUri());
                ce.setProject(getProject());
                ce.loadMinimal(kMap);
                getAllowedClasses().add(ce);
                logger.debug("looking for instances of allowedClass: "
                             + allowedCls.getName());
                    Collection allwedClsInstances = kMap.getInstances(allowedCls);
                    //allwedClsInstances.add(allowedCls);
                    for (Iterator siter = allwedClsInstances.iterator(); siter.hasNext();) {
                        Instance inst = (Instance) siter.next();
                        if (resourceMap.containsKey(inst.getMaprefUri())) {
                            continue;
                        }
                        if ((inst.getMaprefUri()).equals(instance.getMaprefUri())) {
                            // don't allow yourself to be child
                            continue;
                        }
                        Cls c = inst.getType();
                        Collection allowedRefs = referrers.getAllowedClses(c);
                        boolean allowed = false;
                        for (Iterator j = allowedRefs.iterator(); j.hasNext();) {
                            Cls allowedRef = (Cls) j.next();
                            if (superUris.contains(allowedRef.getMaprefUri())) {
                                allowed = true;
                                break;
                            }
                        }
                        if (!allowed) {
                            logger.debug("not allowed by referrer constraint: " + inst.getResourceName());
                            continue;
                        }
                        ResourceEntity rb = new ResourceEntity(inst.getMaprefUri());
                        rb.setProject(getProject());
                        rb.setResourceName(inst.getName());
                        rb.setResourceType(c.getName());
                        rb.setResourceOrder(c.getOrderName());
                        rb.setDescription(inst.getDocumentation());
                        rb.setEntityInstance(inst);
                        Collection referrerTags1 = inst.getReferrerTags();
                        rb.setReferrerTags((String[]) referrerTags1.toArray(new String[referrerTags1.size()]));
                        if ("true".equals(getSingletonAllowedClasses(allowedCls.getName()))) {
                            rb.setExclusionGroup(allowedCls.getName());
                        }
                        resourceMap.put(inst.getMaprefUri(), rb);
                        rv.add(rb.getMaprefUri());
                        logger.debug("added allowed instance: " + rb.getResourceName());
                    }
            }
            Collection suggestions = kMap.getSuggestedResources(this);
            for (Iterator i = suggestions.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                getSuggestedResources().put(uri, Boolean.TRUE);
            }
        } catch (DepoException exc) {
            throw new ResourceException(exc);
        }
        String[] maprefUris = (String[]) rv.toArray(new String[rv.size()]);

        setResources(maprefUris);
        setResourceMap(resourceMap);
        setSortedResources(ResourceEntity.sortInstancesList(resourceMap.values()));
    }

    public void store(ExtMap map) throws ResourceException {
        checkMaprefUri();
        String errmsg = "Failed storing object: " + getResourceName() + "["+getResourceType()+"]. Reason: ";
        try {
            EntityManager em = EntityFacility.getInstance(map);
            if (null == getMaprefUri() || !map.instanceExists(this)) {
                InstanceRef ir = em.create(this);
                setMaprefUri(ir.getMaprefUri());
            } else {
                em.store(this);
            }
        } catch (DepoException e) {
            throw new ResourceException(errmsg+e.getMessage(), e);
        } catch (EntityManagerException e) {
            throw new ResourceException(errmsg+e.getMessage(), e);
        }
    }

    public void populateAssemblyEnt(AssemblyEntImpl ent){
        ent.setSelectedResources(Arrays.asList(getSelectedResources()));
        ent.setSelectedResourceTags(Arrays.asList(getResourceTags()));
    }

    public IResourceEnt toResourceEnt() {
        logger.debug("Converting to ResourceEnt object");
        AssemblyEntImpl ent = new AssemblyEntImpl();
        super.populateResourceEnt(ent);
        populateAssemblyEnt(ent);
        return (IResourceEnt) ent;
    }

    /**
     * Return a map of resource tags for the entity.
     *
     * @return Map with string keys and "true" values.
     */
    public java.util.Map getResourceTagsMap() {
        HashMap hashMap = new HashMap();
        for (String tag : getResourceTags()) {
            hashMap.put(tag, "true");
        }
        return hashMap;
    }


    public HashMap getSingletonAllowedClassesMap() {
        return singletonAllowedClasses;
    }

    public void setSingletonAllowedClassesMap(HashMap singletonAllowedClasses) {
        this.singletonAllowedClasses = singletonAllowedClasses;
    }

    public Object getSingletonAllowedClasses(String key) {
        return singletonAllowedClasses.get(key);
    }

    public void setSingletonAllowedClasses(String key, Object o) {
        this.singletonAllowedClasses.put(key, o);
    }

    private HashMap selectedSingletonInstance;

    public HashMap getSelectedSingletonInstanceMap() {
        return selectedSingletonInstance;
    }

    public void setSelectedSingletonInstanceMap(HashMap map) {
        this.selectedSingletonInstance = map;
    }

    public Object getSelectedSingletonInstance(String key) {
        return selectedSingletonInstance.get(key);
    }

    public void setSelectedSingletonInstance(String key, Object o) {
        this.selectedSingletonInstance.put(key, o);
    }

    public String[] getResourceTags() {
        return resourceTags;
    }

    public void setResourceTags(String[] resourceTags) {
        this.resourceTags = resourceTags;
    }

    public String getNewResourceTagName() {
        return newResourceTagName;
    }

    public void setNewResourceTagName(String newResourceTagName) {
        this.newResourceTagName = newResourceTagName;
    }

    public String getNewResourceTagDescription() {
        return newResourceTagDescription;
    }

    public void setNewResourceTagDescription(String newResourceTagDescription) {
        this.newResourceTagDescription = newResourceTagDescription;
    }

    public java.util.Map getSuggestedResources() {
        return suggestedResources;
    }

    public void setSuggestedResources(java.util.Map suggestedResources) {
        this.suggestedResources = suggestedResources;
    }

    public HashMap getResourcesOrderCountMap() {
        return resourcesOrderCountMap;
    }

    public void setResourcesOrderCountMap(HashMap resourcesOrderCountMap) {
        this.resourcesOrderCountMap = resourcesOrderCountMap;
    }
}

