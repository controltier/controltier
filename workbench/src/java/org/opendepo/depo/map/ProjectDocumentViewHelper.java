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
 * DOMViewHelper.java
 * 
 * User: greg
 * Created: Jun 14, 2005 11:10:19 AM
 * $Id: ProjectDocumentViewHelper.java 10347 2011-06-22 22:01:01Z moseslei $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.Statement;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.dom4j.Element;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.document.DocumentFacility;
import org.opendepo.utils.Mapper;
import org.opendepo.utils.Stopwatch;

import java.util.*;
import java.util.Map;


/**
 * A class to build the DOM structure for the project.xml document.  This class caches every resource used locally,
 * to minimize Model access. Each resource will be wrapped as a {@link ResourceWrap} instance
 * for convenience and caching of the statements.
 */
class ProjectDocumentViewHelper {
    private static Logger logger = Logger.getLogger(ProjectDocumentViewHelper.class);
    /**
     * constance for INTERNAL direction: {@value}
     */
    final static int INTERNAL = 0;
    /**
     * constance for EXTERNAL direction: {@value}
     */
    final static int EXTERNAL = 1;
    /**
     * constance for BIDIRECTIONAL direction: {@value}
     */
    final static int BIDIRECTIONAL = 2;


    HashSet visitedEntities = new HashSet();
    HashMap<String,ResourceWrap> cachedEntities = new HashMap<String, ResourceWrap>();
    Model oMod;
    Model tMod;
    Model histMod;
    final int proximity;
    final int direction;
    final boolean includeDeploymentNodeReferrers;
    Collection<InstanceRef> targetInstanceSet;
    Element allEntities;
    private ExtMap knowledgeMap;
    private Model typeHistMod;
    HashSet<String> nodeSet = new HashSet<String>();
    HashSet<String> settingSet = new HashSet<String>();
    HashSet<String> packageSet = new HashSet<String>();
    HashSet<String> deploymentSet = new HashSet<String>();
    boolean cacheinited=false;

    /**
     * Create the buildHelper
     *
     * @param oMod           the Objects model
     * @param targetInstances a collection of target instances to include in the data view
     * @param prox           the proximity value
     * @param dir            the direction value constant.  Either INTERNAL, EXTERNAL, or BIDIRECTIONAL.
     * @param allEntities    the "entities" element, which will be the base for writing the DOM structure.
     */
    public ProjectDocumentViewHelper(ExtMap knowledgeMap,
                                     Model oMod,
                                     Model tMod,
                                     Model histMod,
                                     Model typeHistMod,
                                     final Collection<InstanceRef> targetInstances,
                                     int prox,
                                     int dir,
                                     boolean includeDeploymentNodeReferrers,
                                     Element allEntities) {

        this.knowledgeMap = knowledgeMap;
        this.oMod = oMod;
        this.tMod = tMod;
        this.histMod = histMod;
        this.typeHistMod = typeHistMod;
        proximity = prox;
        direction = dir;
        this.includeDeploymentNodeReferrers = includeDeploymentNodeReferrers;
        this.allEntities = allEntities;
        this.targetInstanceSet = new ArrayList<InstanceRef>();
        if(null!=targetInstances && 0<targetInstances.size()) {
            targetInstanceSet.addAll(targetInstances);
        }
        Stopwatch T = new Stopwatch(logger);
        T.start();
        initCache();
        T.mark("Finished initCache for view builder");
    }

    /**
     * get the proximity value
     */
    public int getProximityConstraint() {
        return proximity;
    }

    /**
     * a Mapper that maps Resources to cached {@link ResourceWrap} objects.
     */
    Mapper wrapper = new Mapper() {
        public Object map(Object o) {
            Resource r = (Resource) o;
            return findResource(r);
        }
    };

    /**
     * effectively cache a resourceWrap object if it wasn't cached before
     */
    ResourceWrap findResource(ResourceWrap res) {
        if (!cachedEntities.containsKey(res.getURI())) {
            cachedEntities.put(res.getURI(), res);
        }
        return res;
    }

    /**
     * create and then cache, or retrieve from the cache, a resourceWrap object for the Resource
     */
    ResourceWrap findResource(Resource res) {
        return findResource(res.getURI(), res);
    }

    /**
     * create and then cache, or retrieve from the cache, a resourceWrap object for the Resource given by the URI
     */
    ResourceWrap findResource(String uri) {
        return findResource(uri, null);
    }

    /**
     * create and then cache, or retrieve from the cache, a resourceWrap object for the Resource
     */
    ResourceWrap findResource(String uri, Resource res) {
        if (!cachedEntities.containsKey(uri)) {
            if (res == null) {
                res = oMod.getResource(uri);
            }
            ResourceWrap rw = new ResourceWrap(res);
            cachedEntities.put(res.getURI(), rw);
            return rw;
        } else {
            return cachedEntities.get(uri);
        }
    }

    /**
     * Pre-build the list of interesting entities, where interesting is defined as those entities which come within
     * the proximity and direction scope.
     */
    void initCache() {
        if (null != targetInstanceSet && targetInstanceSet.size()>0) {
            for(final InstanceRef targetInstance:targetInstanceSet){
                final ArrayList<Set<ResourceWrap>> depthList = new ArrayList<Set<ResourceWrap>>();
                final ResourceWrap targetResource = findResource(targetInstance.getMaprefUri());
                final HashSet<ResourceWrap> depth0 = new HashSet<ResourceWrap>();
                depth0.add(targetResource);

                //depthList contains the entities found at depth i, from 0 to proximity.
                depthList.add(depth0);

                for (int i = 0; i <= proximity ; i++) {
                    final Set<ResourceWrap> resources =  depthList.get(i);
                    final HashSet<ResourceWrap> nextLevel = new HashSet<ResourceWrap>();
                    for (ResourceWrap res : resources) {
                        final ResourceWrap typeRes = new ResourceWrap(tMod.getResource(res.getObjectResource(
                                RDF.type).getURI()));
                        final String order = getOrder(typeRes);
                        if (null == order) {
                            logger.error("has no order: " + res.getURI() + ", [" + typeRes.getName());
                            continue;
                        }
                        if (order.equals(Types.Setting.getLocalName())) {
                            settingSet.add(res.getURI());
                        } else if (order.equals(Types.Node.getLocalName())) {
                            nodeSet.add(res.getURI());
                        } else if (order.equals(Types.Package.getLocalName())) {
                            packageSet.add(res.getURI());
                        } else if (
                                order.equals(Types.Deployment.getLocalName())
                                || order.equals(Types.Service.getLocalName())
                                || order.equals(Types.Mediator.getLocalName())
                            //                            || order.equals(Types.Assembly.getLocalName())
                                ) {
                            deploymentSet.add(res.getURI());
                        }

                        if (INTERNAL == direction || BIDIRECTIONAL == direction) {
                            nextLevel.addAll(Mapper.map(wrapper, res.getObjectResources(Types.resources)));
                        }
                        if (EXTERNAL == direction || BIDIRECTIONAL == direction) {
                            nextLevel.addAll(Mapper.map(wrapper, res.getSubjectReferers(Types.resources)));
                        }
                    }
                    depthList.add(nextLevel);
                }
            }
            cacheinited = true;
        }
    }


    /**
     * Get a string for the HEAD revision of the given resource
     */
    String getRevisionString(ResourceWrap inst) {
        return getRevisionString(inst, histMod);
    }

    /**
     * Get a string for the HEAD revision of the given resource
     */
    String getTypeRevisionString(ResourceWrap inst) {
        return getRevisionString(inst, typeHistMod);
    }


    /**
     * Get a string for the HEAD revision of the given resource
     */
    String getTypeRevisionString(Resource inst) {
        return getRevisionString(inst, typeHistMod);
    }
    /**
     * Get a string for the HEAD revision of the given resource
     */
    String getRevisionString(ResourceWrap inst, Model histMod) {
        Resource instres = inst.getResource();
        return getRevisionString(instres, histMod);
    }


    /**
     * Get a string for the HEAD revision of the given resource
     */
    String getRevisionString(Resource instres, Model histMod) {
        Statement vhstm = histMod.getProperty(instres, KM.version_history);
        if(null==vhstm){
            return "0";
        }
        Resource r = vhstm.getResource();
        if (null == r) {
            return "0";
        }
        Statement s = r.getProperty(KM.head_revision);
        if (null == s) {
            return "0";
        }
        r = s.getResource();
        if (null == r) {
            return "0";
        }
        s = r.getProperty(KM.revision_serial);
        if (null == s) {
            return "0";
        }
        int i = s.getInt();
        return Integer.toString(i);
    }

    /**
     * add elements for a Setting given the target instance
     */
    void addTargetSettingProperties(Element element, ResourceWrap instance) {

        element.addAttribute("settingValue",instance.getStringNotNull(Types.settingValue));
        element.addAttribute("settingType",instance.getStringNotNull(Types.settingType));
        final boolean encrypted = instance.getResource().hasProperty(Types.settingValueEncrypted, true);
        if(encrypted){
            element.addAttribute("settingValueEncrypted",encrypted ? "true" : "false");
        }
    }


    /**
     * add elements for a Node given the target instance
     */
    void addTargetNodeProperties(Element element, ResourceWrap instance) {

        element.addAttribute("ctlBase",instance.getStringNotNull(Types.ctl_base));
        element.addAttribute("ctlHome",instance.getStringNotNull(Types.ctl_home));
        element.addAttribute("ctlUsername",instance.getStringNotNull(Types.ctl_username));
        if (null != instance.getString(Types.ctl_password))
            element.addAttribute("ctlPasswordSet","true");
        element.addAttribute("osFamily",instance.getStringNotNull(Types.os_family));
        element.addAttribute("osName",instance.getStringNotNull(Types.os_name));
        element.addAttribute("osArch",instance.getStringNotNull(Types.os_arch));
        element.addAttribute("osVersion",instance.getStringNotNull(Types.os_version));
        element.addAttribute("hostname",instance.getStringNotNull(Types.hostname));
    }

    /**
     * add elements for a Package given the target instance
     */
    void addTargetPackageProperties(Element element, ResourceWrap instance) {
        element.addAttribute("filename",instance.getStringNotNull(Types.package_filename));
        element.addAttribute("filetype",instance.getStringNotNull(Types.package_filetype));
        element.addAttribute("base",instance.getStringNotNull(Types.package_base));
        element.addAttribute("version",instance.getStringNotNull(Types.package_version));
        element.addAttribute("release",instance.getStringNotNull(Types.package_release));
        element.addAttribute("arch",instance.getStringNotNull(Types.package_arch));
        element.addAttribute("buildtime",instance.getStringNotNull(Types.package_buildtime));
        element.addAttribute("vendor",instance.getStringNotNull(Types.package_vendor));
        element.addAttribute("restart",instance.getStringNotNull(Types.package_restart));
        element.addAttribute("installroot",instance.getStringNotNull(Types.package_install_root));
        element.addAttribute("repoUrl",instance.getStringNotNull(Types.package_repo_url));
        element.addAttribute("releasetag",instance.getStringNotNull(Types.package_release_tag));
        element.addAttribute("installrank",instance.getStringNotNull(Types.package_install_rank));
    }

    /**
     * add elements for a Deployment given the target instance
     */
    void addTargetDeploymentProperties(Element element, ResourceWrap instance) {
        element.addAttribute("basedir",instance.getStringNotNull(Types.deployment_basedir));
        element.addAttribute("installRoot",instance.getStringNotNull(Types.deployment_install_root));
        element.addAttribute("startuprank",instance.getStringNotNull(Types.deployment_startup_rank));

    }

    HashMap orders = new HashMap();

    /**
     * method to retrieve the order name for a type, and to cache the result to be used later
     */
    String getOrder(Resource type) throws DepoException {
        if (orders.containsKey(type.getURI())) {
            return (String) orders.get(type.getURI());
        } else {
            Cls ord = getKnowledgeMap().getOrder(Utility.clsRef(type.getLocalName()));
            orders.put(type.getURI(), ord.getName());
            return ord.getName();
        }
    }
    /**
     * method to retrieve the order name for a type, and to cache the result to be used later
     */
    String getOrder(ResourceWrap type) {
        if (orders.containsKey(type.getURI())) {
            return (String) orders.get(type.getURI());
        } else {
            final Resource resource = type.getObjectResource(Types.order);
            if(null!=resource){
                final ResourceWrap ordRes = new ResourceWrap(resource);

                orders.put(type.getURI(), ordRes.getName());
                return ordRes.getName();
            }else{
                return null;
            }
        }
    }

    HashMap supers = new HashMap();

    /**
     * method to retrieve the superclass name for a type, and to cache the result to be used later
     */
    String getSuper(Resource type) {
        if (supers.containsKey(type.getURI())) {
            return (String) supers.get(type.getURI());
        } else {
            Cls ord = getKnowledgeMap().getSuperclass(Utility.clsRef(type.getLocalName()));
            supers.put(type.getURI(), ord.getName());
            return ord.getName();
        }
    }

    /*
     * write correct elements to a parent Element, for the resource and depth and role.
     */
    protected void writeEntityElements(Element entities)
            throws DepoException {
        //iterate through the sequence of objects:
        //1. nodes
        //2. settings
        //3. packages
        //4. deployments

        //favor outputting deployments' resource entries vs. any other order's referrers entries
        for (String nodeuri : nodeSet) {
            ResourceWrap resinst = findResource(nodeuri);
            Element resent = entities.addElement("node");
            writeResourceCommonAttributes(resent, resinst);
            writeResourceElements(resent, resinst);
        }

        for (String settinguri : settingSet) {
            ResourceWrap resinst = findResource(settinguri);
            Element resent = entities.addElement("setting");
            writeResourceCommonAttributes(resent, resinst);
        }
        for (String packageUri : packageSet) {
            ResourceWrap resinst = findResource(packageUri);
            Element resent = entities.addElement("package");
            writeResourceCommonAttributes(resent, resinst);
            writeResourceElements(resent, resinst);
            if(includeDeploymentNodeReferrers) {
                writeReferrerElements(resent, resinst, true);
            }
        }
        for (String depUri : deploymentSet) {
            ResourceWrap resinst = findResource(depUri);
            Element resent = entities.addElement("deployment");
            writeResourceCommonAttributes(resent, resinst);
            writeResourceElements(resent, resinst);
            if (includeDeploymentNodeReferrers) {
                writeReferrerElements(resent, resinst, true);
            }
        }
    }




    /**
     * write "documents" elements for the given resource, to the Element
     */
    protected void writeTransforms(Element entity, ResourceWrap entityInstance, int depth) throws DepoException {

        Collection resSet = DocumentFacility.instance().getXforms(getKnowledgeMap().getProject().getName(),
                entityInstance.getURI());
        Element docs = entity.addElement("documents");
        if (null != resSet) {
            Iterator iter = resSet.iterator();
            while (iter.hasNext()) {
                Xform x = (Xform) iter.next();
                writeTransform(docs, entityInstance, x);
            }
        }
    }

    /**
     * write a single "document" for the Xform, for the given resource, to the Element
     */
    public void writeTransform(Element element, ResourceWrap instance, Xform autodoc) throws DepoException {
        //String outputUri = DepoConstants.DAV_URI + autodoc.getOutputDoc().getPath() + "/" + autodoc.getOutputDoc()
        //   .getName();
        Element document = element.addElement("document")
                .addAttribute("path", autodoc.getOutputDoc().getPath())
                .addAttribute("name", autodoc.getOutputDoc().getName())
                .addAttribute("type", autodoc.getOutputType())
                .addAttribute("management-view", Boolean.toString(autodoc.isManagementView()));
        Element desc = document.addElement("description")
                .addText(autodoc.getDescription());

        Doc template = null;

        if (getKnowledgeMap().docExists(Utility.fullpathFromDoc(autodoc.getTemplateDoc()))) {
            template = autodoc.getTemplate();
        }
        document.addElement("template")
                .addAttribute("path", autodoc.getTemplateDoc().getPath())
                .addAttribute("name", autodoc.getTemplateDoc().getName())
                .addAttribute("type", autodoc.getTemplateType());
        writeConstraints(document, autodoc.getConstraint().getDirection(), autodoc.getConstraint().getProximity());
    }

    /**
     * Append nodes for the context view constraints to an element
     *
     * @param parent the parent Element for the new elements
     * @param dir    the direction constant
     * @param prox   the proximity value
     * @return the new Constraints element
     */
    public Element writeConstraints(Element parent, String dir, int prox) {
        Element constraintsElement = parent.addElement("constraints");

        Element proxEl = constraintsElement.addElement("proximity-constraint");
        if (prox > 0) {
            proxEl.addText(Integer.toString(prox));
        }
        constraintsElement.addElement("direction-constraint").addText(dir);
        return constraintsElement;
    }


    /**
     * add the Resource attributes for an entity instance to an entity element
     */
    public void writeResourceCommonAttributes(Element entity, ResourceWrap entityInstance) throws DepoException {

        entity.addAttribute("type", entityInstance.getObjectResource(RDF.type).getLocalName())
                .addAttribute("name", entityInstance.getString(RDFS.label))
                .addAttribute("description", entityInstance.getString(RDFS.comment));
        final Collection tags = entityInstance.getStringsProperty(KM.resource_tag);
        if (null != tags && tags.size() > 0) {
            entity.addAttribute("tags", formatCollectionToString(tags, ","));
        }

        final ResourceWrap resourcetype = new ResourceWrap(tMod.getResource(entityInstance.getObjectResource(
                RDF.type).getURI()));
        
        String order = getOrder(resourcetype);

        if (order.equals(Types.Setting.getLocalName())) {
            addTargetSettingProperties(entity, entityInstance);
        } else if (order.equals(Types.Node.getLocalName())) {
            addTargetNodeProperties(entity, entityInstance);
        } else if (order.equals(Types.Package.getLocalName())) {
            addTargetPackageProperties(entity, entityInstance);
        } else if (
                order.equals(Types.Deployment.getLocalName())
                || order.equals(Types.Service.getLocalName())
                || order.equals(Types.Mediator.getLocalName())) {
            addTargetDeploymentProperties(entity, entityInstance);
        }
    }


    protected Map<String, List<String>> lookupEntityAttributes(final InstanceRef instanceRef) throws DepoException {
       return lookupEntityAttributes(findResource(instanceRef.getMaprefUri()));
    }

    /**
     * Lookup the attributes for the entity.
     */
    protected Map<String, List<String>> lookupEntityAttributes(final ResourceWrap resourceWrap)
            throws DepoException {
        // the map to return. The map is keyed by attribute name
        // and each element value is a List of String values.
        final Resource r =  resourceWrap.getResource();
        final HashMap<String, List<String>> attrsMap = new HashMap<String, List<String>>();
        /** map of startuprank values, URI to Integer */
        final HashMap<String,Integer> ranks = new HashMap<String, Integer>();
        /** uris used for attribute values, String name of attribute to HashSet of URI Strings */
        final HashMap<String,Collection<String>> attrToUri = new HashMap<String, Collection<String>>();
        /** attribute values for each URI, URI String to HashMap of attributes (name to value) */
        final HashMap<String, Map<String,String>> entAttrVals= new HashMap<String, Map<String, String>>();
        final Resource stypeRes = resourceWrap.getObjectResource(RDF.type);
        Map defaults = getKnowledgeMap().getAttributeDefaultsMap(Utility.clsRef(stypeRes.getLocalName()));
        final HashSet<String> seenAttributes = new HashSet<String>();
        /**
         * encapsulate process of importing attributes from a set of resources.
         */
        class Pump {
            public void process(Collection<Resource> input) {
                for (final Resource instRes: input) {
                    final String instUri = instRes.getURI();
                    final ResourceWrap instance = findResource(instRes);
                    final Resource typeRes = instance.getResource().getRequiredProperty(RDF.type).getResource();
                    if(instance.getResource().hasProperty(Types.deployment_startup_rank)){
                        String val = instance.getString(Types.deployment_startup_rank);
                        try{
                            Integer intval = Integer.valueOf(val);
                            ranks.put(instRes.getURI(), intval);
                        } catch (NumberFormatException e){

                        }
                    }

                    Map attrs = getKnowledgeMap().getPropertyAttributesMap(Utility.clsRef(typeRes.getLocalName()));
                    for (final Iterator i = attrs.keySet().iterator(); i.hasNext();) {
                        String puri = (String) i.next();
                        String aname = (String) attrs.get(puri);
                        String value = instance.getString(puri);
                        if(seenAttributes.contains(aname)){
                            //ignore attributes that were used by imported by a higher level
                            continue;
                        }
                        if (null == value) {
                            continue;
                        }else if (null != attrsMap.get(aname)) {
                            attrsMap.get(aname).add(value);
                        } else {
                            attrsMap.put(aname, new ArrayList<String>(Arrays.asList(value)));
                        }

                        if(null==attrToUri.get(aname)) {
                            attrToUri.put(aname, new ArrayList<String>());
                        }
                        final Collection<String> ress =  attrToUri.get(aname);
                        ress.add(instUri);

                        if (null == entAttrVals.get(instUri)) {
                            entAttrVals.put(instUri, new HashMap<String,String>());
                        }
                        final Map<String, String> entattrs =  entAttrVals.get(instUri);
                        entattrs.put(aname,value);


                    }
                }
            }
        }
        /**
         * Comparator implementation that uses a map of rankings to sort, falling back to string comparison
         * when rank is not found, and treating ranked entities as earlier in sort than all unranked entities.
         */
        class rankedComparator implements Comparator<String> {
            private Map<String,Integer> ranks;
            public rankedComparator(Map<String,Integer> ranks) {
                this.ranks = ranks;
            }
            public int compare(final String o, final String o1) {
                if(null!= this.ranks.get(o) && null!= this.ranks.get(o1)) {
                    final Integer lev1 =  this.ranks.get(o);
                    final Integer lev2 =  this.ranks.get(o1);
                    if(0==lev1.compareTo(lev2)){
                        return o.compareTo(o1);
                    }else{
                        return lev1.compareTo(lev2);
                    }
                }else if(null != this.ranks.get(o)){
                    return -1;
                }else if(null != this.ranks.get(o1)){
                    return 1;
                }
                return o.compareTo(o1);
            }
        }

        final Pump myPump = new Pump();
        //initialize resource/referrer sets with the target entity
        Collection<Resource> processResources = new ArrayList<Resource>();
        processResources.add(r);
        Collection<Resource> processReferrers = new ArrayList<Resource>();
        processReferrers.add(r);

        //start at proximity=0 (target entity only) and go up to desired proximity
        for(int i=0;i<=getProximityConstraint();i++){
            HashSet<String> resUris = new HashSet<String>();
            HashSet<String> refUris = new HashSet<String>();
            if (INTERNAL == direction || BIDIRECTIONAL == direction) {
                myPump.process(processResources);
                final ArrayList<Resource> newResources = new ArrayList<Resource>();
                for (final Resource resource: processResources) {
                    final ResourceWrap resWrap = findResource(resource);
                    final Collection resources = resWrap.getObjectResources(Types.resources);
                    for (Iterator iterator1 = resources.iterator(); iterator1.hasNext();) {
                        final Resource resource1 = (Resource) iterator1.next();
                        if(!resUris.contains(resource1.getURI())) {
                            newResources.add(resource1);
                            resUris.add(resource1.getURI());
                        }
                    }
                }
                processResources=newResources;
            }
            if (EXTERNAL == direction || BIDIRECTIONAL == direction) {
                myPump.process(processReferrers);
                final ArrayList<Resource> newReferrers = new ArrayList<Resource>();
                for (final Resource resource: processReferrers) {
                    final ResourceWrap resWrap = findResource(resource);
                    final Collection resources = resWrap.getSubjectReferers(Types.resources);
                    for (Iterator iterator1 = resources.iterator(); iterator1.hasNext();) {
                        final Resource resource1 = (Resource) iterator1.next();
                        if (!refUris.contains(resource1.getURI())) {
                            newReferrers.add(resource1);
                            refUris.add(resource1.getURI());
                        }
                    }
                }
                processReferrers = newReferrers;
            }

            //mark all currently used attributes as being defined, to cut out attrs from higher proximities
            seenAttributes.addAll(attrsMap.keySet());
        }

        for (final String attr: attrsMap.keySet()) {
            final List<String> vals =  attrsMap.get(attr);
            final ArrayList<String> sortedVals=new ArrayList<String>();
            // if there are multible values, then sort the values list
            if(vals.size()>1) {
                final Collection uris = (Collection) attrToUri.get(attr);
                if(null!=uris) {
                    // sort by runlevel if multiple values
                    final TreeSet<String> sorted = new TreeSet<String>(new rankedComparator(ranks));
                    sorted.addAll(uris);
                    for (String uri:sorted) {
                        final Map<String,String> usedattrs =  entAttrVals.get(uri);
                        if (null != usedattrs.get(attr)) {
                            sortedVals.add(usedattrs.get(attr));
                        }
                    }
                }
                attrsMap.put(attr, sortedVals);
            }
        }
        // cycle through the Type-level defaults
        for (Iterator i = defaults.keySet().iterator(); i.hasNext();) {
            final String attr = (String) i.next();
            final String val = (String) defaults.get(attr);
            if(attrsMap.containsKey(attr)){
                continue;
            }
            if (!attrsMap.containsKey(attr)) {
                attrsMap.put(attr, new ArrayList<String>());
            }
            final List<String> l = attrsMap.get(attr);
            l.add(val); // set the type-level default as the attr's value
        }
        return attrsMap;
    }


    /**
     * write the elements for the resources of the given instance
     *
     * @param entity         the resource definition element
     * @param entityInstance the ResourceWrap for the target resource
     *
     * @return created "resource" element containing "resource" entries, or null if none was created
     *
     * @throws DepoException if an error occurs
     */
    protected Element writeResourceElements(final Element entity, final ResourceWrap entityInstance) throws
            DepoException {
        final Collection resources = entityInstance.getObjectResources(Types.resources);
        if (null != resources && resources.size() > 0) {
            Element resourcesElement = null;
            for (final Object o : resources) {
                final Resource instRes = (Resource) o;
                if (!settingSet.contains(instRes.getURI())
                    && !nodeSet.contains(instRes.getURI())
                    && !packageSet.contains(instRes.getURI())
                    && !deploymentSet.contains(instRes.getURI())) {
                    //if given resource is not within the context, then skip it completely
                    continue;
                }
                if (null == resourcesElement) {
                    resourcesElement = entity.addElement("resources");
                }

                final ResourceWrap instance = findResource(instRes);
                final Element resourceElement = resourcesElement.addElement("resource");
                resourceElement.addAttribute("name", instance.getName());
                resourceElement.addAttribute("type", instance.getType().getLocalName());
            }
            return resourcesElement;
        } else {
            return null;
        }
    }

    /**
     * write the elements for the referrers of the given instance
     *
     * @param entity         the resource definition element
     * @param entityInstance the ResourceWrap for the target resource
     * @param nodeOnly       if true, only include Node referrers
     *
     * @return created "referrers" element containing "resource" entries, or null if none was created
     *
     * @throws DepoException if an error occurs
     */
    protected Element writeReferrerElements(final Element entity, final ResourceWrap entityInstance,
                                            final boolean nodeOnly) throws DepoException {
        final Collection referrers = entityInstance.getSubjectReferers(Types.resources);
        if (null != referrers && referrers.size() > 0) {
            Element referrersElement = null;
            for (final Object o : referrers) {
                final Resource instRes = (Resource) o;

                final ResourceWrap instance = findResource(instRes);

                if (nodeOnly) {
                    final String order = getOrder(instance.getType());
                    if (!order.equals(Types.Node.getLocalName())) {
                        //if given resource is not a node, skip it
                        continue;
                    }
                }
                if (null == referrersElement) {
                    referrersElement = entity.addElement("referrers");
                    if (nodeOnly) {
                        referrersElement.addAttribute("replace", "false");
                    }
                }

                final Element resourceElement = referrersElement.addElement("resource");
                resourceElement.addAttribute("name", instance.getName());
                resourceElement.addAttribute("type", instance.getType().getLocalName());
            }
            return referrersElement;
        } else {
            return null;
        }


    }


    private String formatCollectionToString(final Collection input, final String delim) {
        final StringBuffer sb = new StringBuffer();
        int i = 0;
        for (Iterator iter = input.iterator(); iter.hasNext();) {
            sb.append((String)iter.next());
            if (i < input.size() - 1) sb.append(delim);
            i++;
        }
        return sb.toString();
     }

    public ExtMap getKnowledgeMap() {
        return knowledgeMap;
    }

    public String toString() {
        return "DOMViewHelper{" +
                "targetInstanceSet=" + targetInstanceSet +
                ", proximity=" + proximity +
                ", direction=" + direction +
                "}";
    }
}
