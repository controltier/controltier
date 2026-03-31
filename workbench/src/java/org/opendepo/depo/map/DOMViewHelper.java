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
 * $Id: DOMViewHelper.java 9382 2009-08-10 22:50:16Z gschueler $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.Statement;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.controltier.ctl.utils.StringArrayUtil;
import org.apache.log4j.Logger;
import org.dom4j.Element;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.document.DocumentFacility;
import org.opendepo.services.mbuilder.Command;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.MbuilderFacility;
import org.opendepo.services.mbuilder.Module;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.utils.Mapper;
import org.opendepo.utils.Stopwatch;

import java.util.*;
import java.util.Map;


/**
 * A class to build the DOM structure for a particular context view.  This class caches every resource used locally,
 * to minimize Model access. Each resource will be wrapped as a {@link org.opendepo.depo.map.ResourceWrap} instance
 * for convenience and caching of the statements.
 */
class DOMViewHelper {
    private static Logger logger = Logger.getLogger(DOMViewHelper.class);
    /**
     * constance for INTERNAL direction: @value
     */
    final static int INTERNAL = 0;
    /**
     * constance for EXTERNAL direction: @value
     */
    final static int EXTERNAL = 1;
    /**
     * constance for BIDIRECTIONAL direction: @value
     */
    final static int BIDIRECTIONAL = 2;

    final static String ROLE_TARGET = "target";
    final static String ROLE_RESOURCE = "resource";
    final static String ROLE_REFERRER = "referrer";
    final static String CLASS_TAG_NAME = "class";

    HashSet visitedEntities = new HashSet();
    HashMap cachedEntities = new HashMap();
    ArrayList depthList = new ArrayList();
    Model oMod;
    Model histMod;
    ResourceWrap targetResource;
    int proximity;
    int direction;
    InstanceRef targetInstance;
    Element allEntities;
    private ExtMap knowledgeMap;
    private Model typeHistMod;

    /**
     * Create the buildHelper
     *
     * @param oMod        the Objects model
     * @param allEntities the "entities" element, which will be the base for writing the DOM structure.
     */
    public DOMViewHelper(ExtMap knowledgeMap,
                         Model oMod,
                         Model histMod,
                         Model typeHistMod,
                         Element allEntities) {
        this(knowledgeMap, oMod, histMod,typeHistMod, null, 0, INTERNAL, allEntities);

    }

    /**
     * Create the buildHelper
     *
     * @param oMod           the Objects model
     * @param targetInstance a reference to the view target
     * @param prox           the proximity value
     * @param dir            the direction value constant.  Either INTERNAL, EXTERNAL, or BIDIRECTIONAL.
     * @param allEntities    the "entities" element, which will be the base for writing the DOM structure.
     */
    public DOMViewHelper(ExtMap knowledgeMap,
                         Model oMod,
                         Model histMod,
                         Model typeHistMod,
                         InstanceRef targetInstance,
                         int prox,
                         int dir,
                         Element allEntities) {
        this.knowledgeMap = knowledgeMap;
        this.oMod = oMod;
        this.histMod = histMod;
        this.typeHistMod = typeHistMod;
        this.targetInstance = targetInstance;
        proximity = prox;
        direction = dir;
        this.allEntities = allEntities;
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
     * a Mapper that maps Resources to cached {@link org.opendepo.depo.map.ResourceWrap} objects.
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
            return (ResourceWrap) cachedEntities.get(uri);
        }
    }

    /**
     * Pre-build the list of interesting entities, where interesting is defined as those entities which come within
     * the proximity and direction scope.
     */
    void initCache() {
        if (null != targetInstance) {
            targetResource = findResource(targetInstance.getMaprefUri());
            HashSet depth0 = new HashSet();
            depth0.add(targetResource);

            //depthList contains the entities found at depth i, from 0 to proximity.
            depthList.add(depth0);

            for (int i = 0; i < proximity; i++) {
                HashSet resources = (HashSet) depthList.get(i);
                HashSet nextLevel = new HashSet();
                for (Iterator z = resources.iterator(); z.hasNext();) {
                    ResourceWrap res = (ResourceWrap) z.next();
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

        element.addElement("setting-value").addText(instance.getStringNotNull(Types.settingValue));
        element.addElement("setting-type").addText(instance.getStringNotNull(Types.settingType));
        element.addElement("setting-value-encrypted").addText(instance.getResource().hasProperty(Types.settingValueEncrypted, true) ? "true" : "false");
    }

    /**
     * add elements for a Command given the target instance
     */
    void addTargetCommandProperties(Element element, ResourceWrap instance) {

        element.addElement("controller").addText(instance.getStringNotNull(Types.controller));
        element.addElement("execution-string").addText(instance.getStringNotNull(Types.executionString));
        element.addElement("argument-string").addText(instance.getStringNotNull(Types.argumentString));
    }

    /**
     * add elements for a Statistic given the target instance
     */
    void addTargetStatisticProperties(Element element, ResourceWrap instance) {

        element.addElement("metric-name").addText(instance.getStringNotNull(Types.metricName));
        element.addElement("metric-type").addText(instance.getStringNotNull(Types.metricType));
    }

    /**
     * add elements for a Node given the target instance
     */
    void addTargetNodeProperties(Element element, ResourceWrap instance) {

        element.addElement("ctl-base").addText(instance.getStringNotNull(Types.ctl_base));
        element.addElement("ctl-home").addText(instance.getStringNotNull(Types.ctl_home));
        element.addElement("ctl-username").addText(instance.getStringNotNull(Types.ctl_username));
        element.addElement("ctl-password-set")
            .addText(Boolean.toString(null != instance.getString(Types.ctl_password)));
        element.addElement("os-family").addText(instance.getStringNotNull(Types.os_family));
        element.addElement("os-name").addText(instance.getStringNotNull(Types.os_name));
        element.addElement("os-arch").addText(instance.getStringNotNull(Types.os_arch));
        element.addElement("os-version").addText(instance.getStringNotNull(Types.os_version));
        element.addElement("hostname").addText(instance.getStringNotNull(Types.hostname));
    }

    /**
     * add elements for a Package given the target instance
     */
    void addTargetPackageProperties(Element element, ResourceWrap instance) {
        element.addElement("package-filename").addText(instance.getStringNotNull(Types.package_filename));
        element.addElement("package-filetype").addText(instance.getStringNotNull(Types.package_filetype));
        element.addElement("package-base").addText(instance.getStringNotNull(Types.package_base));
        element.addElement("package-version").addText(instance.getStringNotNull(Types.package_version));
        element.addElement("package-release").addText(instance.getStringNotNull(Types.package_release));
        element.addElement("package-arch").addText(instance.getStringNotNull(Types.package_arch));
        element.addElement("package-buildtime").addText(instance.getStringNotNull(Types.package_buildtime));
        element.addElement("package-vendor").addText(instance.getStringNotNull(Types.package_vendor));
        element.addElement("package-restart").addText(instance.getStringNotNull(Types.package_restart));
        element.addElement("package-install-root").addText(instance.getStringNotNull(Types.package_install_root));
        element.addElement("package-repo-url").addText(instance.getStringNotNull(Types.package_repo_url));
        element.addElement("package-release-tag").addText(instance.getStringNotNull(Types.package_release_tag));
        element.addElement("package-install-rank").addText(instance.getStringNotNull(Types.package_install_rank));
    }

    /**
     * add elements for a Deployment given the target instance
     */
    void addTargetDeploymentProperties(Element element, ResourceWrap instance) {
        element.addElement("deployment-basedir").addText(instance.getStringNotNull(Types.deployment_basedir));
        element.addElement("deployment-install-root").addText(instance.getStringNotNull(Types.deployment_install_root));
        element.addElement("deployment-startup-rank").addText(instance.getStringNotNull(Types.deployment_startup_rank));
        element.addElement("deployment-runlevel").addText(instance.getStringNotNull(Types.deployment_startup_rank)); // backwards comapt
        element.addElement("deployment-manages").addText(instance.getStringNotNull(Types.manages_deployments));
        Resource r = instance.getObjectResource(Types.controller_module);
        if (null != r) {
            element.addElement("controller-module").addText(r.getLocalName());
            element.addElement("controller-module-uri").addText(r.getURI());
        }

    }

    /**
     * write all of the entities to the Element, starting at the target and at depth 1
     */
    protected void writeEntityElements(Element entities)
            throws DepoException {
        writeEntityElements(entities, targetResource, 1, ROLE_TARGET);
    }


    /**
     * write all of the instances to the Element
     *
     * @param instances a Collection of InstanceRef instances
     */
    protected void writeSetElements(Element entities, Collection instances)
            throws DepoException {
        for (Iterator i = instances.iterator(); i.hasNext();) {
            InstanceRef ref = (InstanceRef) i.next();
            ResourceWrap target = findResource(ref.getMaprefUri());
            writeEntityElements(entities, target, 1, ROLE_TARGET);

        }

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

    /**
     * write the entities for a given resource to the uppermost "entities" element with a given depth and role
     */
    protected void writeEntityElements(ResourceWrap entityInstance, int depth, String role)
            throws DepoException {
        writeEntityElements(allEntities, entityInstance, depth, role);
    }

    /*
     * write correct elements to a parent Element, for the resource and depth and role.
     */
    protected void writeEntityElements(Element entities, ResourceWrap entityInstance, int depth, String role)
            throws DepoException {
        if (null == entityInstance) {
            throw new DepoException(DepoErrorCodes.MAP_TRANSFORM_ERROR, "entityInstance was null: " + toString());
        }
        if (!this.visitedEntities.contains(entityInstance.getURI())) {
            Element entity = entities.addElement("entity")
                    .addAttribute("class", entityInstance.getObjectResource(RDF.type).getURI())
                    .addAttribute("classname", entityInstance.getObjectResource(RDF.type).getLocalName())
                    .addAttribute("mapref-uri", entityInstance.getURI())
                    .addAttribute("name", entityInstance.getString(RDFS.label))
                    .addAttribute("role", role)
                    .addAttribute("revision", getRevisionString(entityInstance))
                    .addAttribute("class-revision", getTypeRevisionString(entityInstance.getObjectResource(RDF.type)))
                    .addAttribute("order", getOrder(entityInstance.getObjectResource(RDF.type)))
                    .addAttribute("superclass", getSuper(entityInstance.getObjectResource(RDF.type)));
            entity.addElement("doc").addText(entityInstance.getString(RDFS.comment));
            String order = getOrder(entityInstance.getObjectResource(RDF.type));

            if (order.equals(Types.Setting.getLocalName())) {
                addTargetSettingProperties(entity, entityInstance);
            } else if (order.equals(Types.Command.getLocalName())) {
                addTargetCommandProperties(entity, entityInstance);
            } else if (order.equals(Types.Statistic.getLocalName())) {
                addTargetStatisticProperties(entity, entityInstance);
            } else if (order.equals(Types.Node.getLocalName())) {
                addTargetNodeProperties(entity, entityInstance);
            } else if (order.equals(Types.Package.getLocalName())) {
                addTargetPackageProperties(entity, entityInstance);
            } else if (order.equals(Types.Deployment.getLocalName())) {
                addTargetDeploymentProperties(entity, entityInstance);
            } else if (order.equals(Types.Service.getLocalName())) {
                addTargetDeploymentProperties(entity, entityInstance);
            } else if (order.equals(Types.Mediator.getLocalName())) {
                addTargetDeploymentProperties(entity, entityInstance);
            } else if (order.equals(Types.Assembly.getLocalName())) {
            } else {
                logger.warn("No specialized order recognized for instance: " + order);
            }

            /**
             * Generate attribute data
             */
            if(ROLE_TARGET.equals(role)){
                writeEntityAttributes(entity, entityInstance);
                writeEntityTags(entity, entityInstance);
            }

            Stopwatch T = new Stopwatch(logger);
            T.start();
            if (direction == EXTERNAL || direction == BIDIRECTIONAL) {
                /**
                 * referrer elements
                 */
                //if (role.equals(ROLE_TARGET) || (role.equals(ROLE_REFERRER) && depth < getProximityConstraint())) {
                writeRefererElements(entity, entityInstance, depth);
                writeResourceSummarizedElements(entity, entityInstance);
                T.mark(depth + " writeReferrerElements");
                //}
            }
            if (direction == INTERNAL || direction == BIDIRECTIONAL) {
//                if (role.equals(ROLE_TARGET) || (role.equals(ROLE_RESOURCE) && depth < getProximityConstraint())) {
                /**
                 * reference elements
                 */
                writeReferenceElements(entity, entityInstance, depth);
                /**
                 * resource elements
                 */
                Element resourcesEl = writeResourceElements(entity, entityInstance, depth);
                writeReferrerSummarizedElements(entity, entityInstance);
                Element commandsEl = entity.addElement("commands");
                /**
                 * If Modules are present, add in the commands from the referenced Module
                 * as if they were Command resources
                 */
                if (order.equals(Types.Deployment.getLocalName())
                        || order.equals(Types.Package.getLocalName())
                        || order.equals(Types.Service.getLocalName())
                        || order.equals(Types.Mediator.getLocalName())) {
                    if (Workbench.getPlugin("Modules") != null) {
                        Resource modRes = entityInstance.getObjectResource(Types.controller_module);
                        if (null != modRes) {
                            try {
                                ModuleMapStrategy mods = MbuilderFacility.instance(getKnowledgeMap());
                                Module m = mods.getModule(modRes.getURI());
                                /**
                                 * Formatting a Command type name via old convention to be backwards compatible
                                 */
                                final String cmdTypeName = Types.getURI() + m.getName() + "Command";
                                for (Iterator i = m.getCommands().iterator(); i.hasNext();) {
                                    Command mcmd = (Command) i.next();
                                    Element ncmd = writeCommandGeneric(commandsEl,
                                            m.getName(),
                                            mcmd.getExecutionString(),
                                            mcmd.getArgumentString(),
                                            mcmd.isExecutionDaemonized());


                                    Revis mheadRevision = m.getHeadRevision();
                                    writeCommonGeneric(ncmd, mcmd.getMaprefUri(), cmdTypeName,
                                                       mheadRevision != null
                                                       ? mheadRevision.getRevisionNumber().toString() : "0",
                                                       mcmd.getName(),
                                                       mcmd.getDescription());
                                    ncmd.addAttribute("module-uri", m.getMaprefUri());
                                    if (!m.getMaprefUri().equals(mcmd.getOwnerModuleURI())) {
                                        ncmd.addAttribute("owner-module-uri", mcmd.getOwnerModuleURI());
                                    } else if (null != mcmd.getOverriddenModuleURI()) {
                                        ncmd.addAttribute("overridden-module-uri", mcmd.getOverriddenModuleURI());
                                    }
                                    if (mcmd.isPrivateAccess()) {
                                        ncmd.addAttribute("private", "yes");
                                    }
                                }
                            } catch (WorkbenchPluginException e) {
                                logger.warn("Plugin Error getting Module (" + modRes.getURI() + ") for a Deployment ("
                                        + entityInstance.getURI() + ")", e);
                                throw new DepoException(DepoErrorCodes.WORKBENCH_PLUGIN_ERROR, e.getMessage());
                            } catch (MbuilderException e) {
                                logger.warn("Mbuilder Error getting Module (" + modRes.getURI()
                                        + ") for a Deployment ("
                                        + entityInstance.getURI() + ")", e);
                                throw new DepoException(DepoErrorCodes.WORKBENCH_PLUGIN_ERROR, e.getMessage());
                            }

                        }
//                        }
                    }

                    T.mark(depth + " writeResourceElements");
                    writeTransforms(entity, entityInstance, depth);
                    T.mark(depth + " writeTransforms");
                }
            }
            this.visitedEntities.add(entityInstance.getURI());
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
     * add the common attributes for an entity instance to an entity element
     */
    public void writeCommon(Element element, ResourceWrap instance) {
        element.addAttribute("mapref-uri", instance.getURI())
                .addAttribute(CLASS_TAG_NAME, instance.getType().getURI())
                .addAttribute("classname", instance.getType().getLocalName())
                .addAttribute("revision", getRevisionString(instance))
                .addAttribute("class-revision", getTypeRevisionString(instance.getType()))
            ;
        element.addElement("name").addText(instance.getName());
        element.addElement("doc").addText(instance.getComment());
    }

    /**
     * add the Setting attributes for an entity instance to an entity element
     */
    public void writeSetting(Element element, ResourceWrap instance) throws DepoException {
        //System.out.println("Writing to element: " + element.getPath());
        Element settingElement = element.addElement("setting");
        writeCommon(settingElement, instance);

        settingElement.addElement("value").addText(instance.getStringNotNull(Types.settingValue));
        settingElement.addElement("type").addText(instance.getStringNotNull(Types.settingType));
        settingElement.addElement("encrypted").addText(instance.getResource().hasProperty(Types.settingValueEncrypted, true) ? "true" : "false");
    }

    /**
     * add the Command attributes for an entity instance to an entity element
     */
    public void writeCommand(Element element, ResourceWrap instance) throws DepoException {
        Element commandElement = element.addElement("command");
        writeCommon(commandElement, instance);

        commandElement.addElement("controller").addText(instance.getStringNotNull(Types.controller));
        commandElement.addElement("execution-string").addText(instance.getStringNotNull(Types.executionString));
        commandElement.addElement("argument-string").addText(instance.getStringNotNull(Types.argumentString));
    }

    /**
     * Add a command element with the properties specified as parameters
     *
     * @param element    The element to ad the "command" element to
     * @param controller the value of a "controller" element added to the "command element
     * @param exec       the value of a "execution-string" element added to the "command element
     * @param arg        the value of a "argument-string" element added to the "command element
     * @return
     */
    public Element writeCommandGeneric(Element element, String controller, String exec, String arg, boolean daemon) {
        Element commandElement = element.addElement("command");

        commandElement.addElement("controller").addText(controller);
        commandElement.addElement("execution-string").addText(null == exec ? "" : exec);
        commandElement.addElement("argument-string").addText(null == arg ? "" : arg);
        commandElement.addElement("daemon").addText(Boolean.valueOf(daemon).toString());
        return commandElement;
    }

    /**
     * add the Reference attributes for an entity instance to an entity element
     */
    public void writeReference(final Element element, final ResourceWrap instance) throws DepoException {
        final Element refElement = element.addElement("reference");
        refElement.addElement("name").addText(instance.getStringNotNull(RDFS.label));
        refElement.addElement("doc").addText(instance.getStringNotNull(RDFS.comment));
        refElement.addElement("mapref-uri").addText(instance.getURI());
        refElement.addElement("resource-project").addText(instance.getStringNotNull(Types.resource_project));
        refElement.addElement("resource-type").addText(instance.getStringNotNull(Types.resource_classname));
        refElement.addElement("resource-name").addText(instance.getStringNotNull(Types.resource_name));
        refElement.addElement("resource-exists").addText(instance.getStringNotNull(Types.resource_exists));
    }


    /**
     * Write common attributes and elements for entities, with settings specified in parameters. null values will
     * skip that element or attribute.
     *
     * @param element   the Element to write to
     * @param maprefUri value for the "mapref-uri" attribute
     * @param type      value for the "type attribute
     * @param revision  value for the "revision" attribute
     * @param name      value for the "name" element
     * @param doc       value for the "doc" element
     * @return the element parameter
     */
    public Element writeCommonGeneric(Element element,
                                      String maprefUri,
                                      String type,
                                      String revision,
                                      String name,
                                      String doc) {
        if (null != maprefUri) {
            element.addAttribute("mapref-uri", maprefUri);
        }
        if (null != type) {
            element.addAttribute(CLASS_TAG_NAME, type);
        }
        if (null != revision) {
            element.addAttribute("revision", revision);
        }
        if (null != name) {
            element.addElement("name").addText(name);
        }
        if (null != doc) {
            element.addElement("doc").addText(doc);
        }
        return element;
    }

    /**
     * add the Statistic attributes for an entity instance to an entity element
     */
    public void writeStatistic(Element element, ResourceWrap instance) throws DepoException {
        Element statisticElement = element.addElement("statistic");
        writeCommon(statisticElement, instance);

        statisticElement.addElement("metric-name").addText(instance.getStringNotNull(Types.metricName));
        statisticElement.addElement("metric-type").addText(instance.getStringNotNull(Types.metricType));
    }

    /**
     * add the Node attributes for an entity instance to an entity element
     */
    public void writeNode(Element element, ResourceWrap instance) throws DepoException {
        Element nodeElement = element.addElement("node");
        writeCommon(nodeElement, instance);
        nodeElement.addAttribute("order", Types.Node.getLocalName());
        nodeElement.addElement("ctl-base").addText(instance.getStringNotNull(Types.ctl_base));
        nodeElement.addElement("ctl-home").addText(instance.getStringNotNull(Types.ctl_home));
        nodeElement.addElement("ctl-username").addText(instance.getStringNotNull(Types.ctl_username));
        nodeElement.addElement("ctl-password-set")
            .addText(Boolean.toString(null!=instance.getString(Types.ctl_password)));
        nodeElement.addElement("os-family").addText(instance.getStringNotNull(Types.os_family));
        nodeElement.addElement("os-name").addText(instance.getStringNotNull(Types.os_name));
        nodeElement.addElement("os-arch").addText(instance.getStringNotNull(Types.os_arch));
        nodeElement.addElement("os-version").addText(instance.getStringNotNull(Types.os_version));
        nodeElement.addElement("hostname").addText(instance.getStringNotNull(Types.hostname));
    }

    /**
     * add the Package attributes for an entity instance to an entity element
     */
    public void writePackage(Element element, ResourceWrap instance) throws DepoException {
        Element pkgElement = element.addElement("package");
        writeCommon(pkgElement, instance);
        pkgElement.addAttribute("order", "Package");

        pkgElement.addElement("package-filename").addText(instance.getStringNotNull(Types.package_filename));
        pkgElement.addElement("package-filetype").addText(instance.getStringNotNull(Types.package_filetype));
        pkgElement.addElement("package-base").addText(instance.getStringNotNull(Types.package_base));
        pkgElement.addElement("package-version").addText(instance.getStringNotNull(Types.package_version));
        pkgElement.addElement("package-release").addText(instance.getStringNotNull(Types.package_release));
        pkgElement.addElement("package-arch").addText(instance.getStringNotNull(Types.package_arch));
        pkgElement.addElement("package-buildtime").addText(instance.getStringNotNull(Types.package_buildtime));
        pkgElement.addElement("package-vendor").addText(instance.getStringNotNull(Types.package_vendor));
        pkgElement.addElement("package-restart").addText(instance.getStringNotNull(Types.package_restart));
        pkgElement.addElement("package-install-root").addText(instance.getStringNotNull(Types.package_install_root));
        pkgElement.addElement("package-repo-url").addText(instance.getStringNotNull(Types.package_repo_url));
        pkgElement.addElement("package-release-tag").addText(instance.getStringNotNull(Types.package_release_tag));
        pkgElement.addElement("package-install-rank").addText(instance.getStringNotNull(Types.package_install_rank));

    }

    /**
     * add the Deployment attributes for an entity instance to an entity element
     */
    public void writeDeployment(Element element, ResourceWrap instance) throws DepoException {
        Element depElement = element.addElement("deployment");
        writeCommon(depElement, instance);
        depElement.addAttribute("order", "Deployment");

        depElement.addElement("deployment-basedir").addText(instance.getStringNotNull(Types.deployment_basedir));
        depElement.addElement("deployment-install-root").addText(instance.getStringNotNull(Types.deployment_install_root));
        depElement.addElement("deployment-startup-rank").addText(instance.getStringNotNull(Types.deployment_startup_rank));
        depElement.addElement("deployment-runlevel").addText(instance.getStringNotNull(Types.deployment_startup_rank)); //backwards compat
        depElement.addElement("deployment-manages").addText(instance.getStringNotNull(Types.manages_deployments));

        Resource r = instance.getObjectResource(Types.controller_module);
        if (null != r) {
            depElement.addElement("controller-module").addText(r.getLocalName());
            depElement.addElement("controller-module-uri").addText(r.getURI());
        }
    }

    public void writeService(final Element element, final ResourceWrap instance) throws DepoException {
        final Element service = element.addElement("service");
        writeCommon(service, instance);
        service.addAttribute("order", "Service");

        service.addElement("deployment-basedir").addText(instance.getStringNotNull(Types.deployment_basedir));
        service.addElement("deployment-install-root").addText(instance.getStringNotNull(Types.deployment_install_root));
        service.addElement("deployment-startup-rank").addText(instance.getStringNotNull(Types.deployment_startup_rank));
        service.addElement("deployment-runlevel").addText(instance.getStringNotNull(Types.deployment_startup_rank)); //backwards compat

        final Resource r = instance.getObjectResource(Types.controller_module);
        if (null != r) {
            service.addElement("controller-module").addText(r.getLocalName());
            service.addElement("controller-module-uri").addText(r.getURI());
        }
    }

    public void writeMediator(final Element element, final ResourceWrap instance) throws DepoException {
        final Element mediator = element.addElement("mediator");
        writeCommon(mediator, instance);
        mediator.addAttribute("order", "Mediator");

        mediator.addElement("deployment-basedir").addText(instance.getStringNotNull(Types.deployment_basedir));
        mediator.addElement("deployment-install-root").addText(instance.getStringNotNull(Types.deployment_install_root));
        mediator.addElement("deployment-startup-rank").addText(instance.getStringNotNull(Types.deployment_startup_rank));
        mediator.addElement("deployment-runlevel").addText(instance.getStringNotNull(Types.deployment_startup_rank));

        final Resource r = instance.getObjectResource(Types.controller_module);
        if (null != r) {
            mediator.addElement("controller-module").addText(r.getLocalName());
            mediator.addElement("controller-module-uri").addText(r.getURI());
        }
    }

    /**
     * add the Assembly attributes for an entity instance to an entity element
     */
    public void writeAssembly(Element element, ResourceWrap instance) throws DepoException {
        Element settingElement = element.addElement("assembly");
        writeCommon(settingElement, instance);
    }

    /**
     * add the Resource attributes for an entity instance to an entity element
     */
    public void writeResource(Element element, ResourceWrap instance) throws DepoException {
        Element resource = element.addElement("resource")
            .addAttribute("class", instance.getType().getURI())
            .addAttribute("classname", instance.getType().getLocalName())
            .addAttribute("mapref-uri", instance.getURI())
            .addAttribute("revision", getRevisionString(instance))
            .addAttribute("class-revision", getTypeRevisionString(instance.getType()));

        resource.addElement("name").addText(instance.getName());

    }

   /**
     * Write the attributes for the entity.
     */
   protected void writeEntityAttributes(final Element entity, final ResourceWrap entityInstance)
           throws DepoException {
       // add an element called attributes
       final Element attrElem = entity.addElement("attributes");
       // collect the attributes for this entity
       final java.util.Map attrsMap = lookupEntityAttributes(entityInstance);
       // and generate a subelement for each attribute
        for (Iterator i = attrsMap.keySet().iterator(); i.hasNext();) {
            String attr = (String) i.next();
            ArrayList vals = (ArrayList) attrsMap.get(attr);
            String precedentValue = (String) vals.get(0);
            boolean exportMultipleValues=false;
            if(vals.size()>1) {
                exportMultipleValues=true;
            }
            attrElem.addElement("attribute")
                .addAttribute("name", attr)
                .addText(precedentValue);
            if (vals.size()>1 && exportMultipleValues){
                StringBuffer list=new StringBuffer();
                int count=1;
                for (Iterator j = vals.iterator(); j.hasNext();count++) {
                    String val = (String) j.next();

                    attrElem.addElement("attribute")
                        .addAttribute("name", attr + "." + count)
                        .addText(val);
                    if(list.length()>0) {
                        list.append(",");
                    }
                    list.append(val);
                }
                attrElem.addElement("attribute")
                    .addAttribute("name", attr + ".size")
                    .addText(Integer.toString(vals.size()));

                attrElem.addElement("attribute")
                    .addAttribute("name", attr + ".list" )
                    .addText(list.toString());
            }
        }
   }

    protected java.util.Map<String, java.util.List<String>> lookupEntityAttributes(final InstanceRef instanceRef) throws DepoException {
       return lookupEntityAttributes(findResource(instanceRef.getMaprefUri())); 
    }

    /**
     * Lookup the attributes for the entity.
     */
    protected java.util.Map<String, java.util.List<String>> lookupEntityAttributes(final ResourceWrap resourceWrap)
            throws DepoException {
        // the map to return. The map is keyed by attribute name
        // and each element value is a List of String values.
        final Resource r =  resourceWrap.getResource();
        final HashMap<String, java.util.List<String>> attrsMap = new HashMap<String, java.util.List<String>>();
        /** map of startuprank values, URI to Integer */
        final HashMap<String,Integer> ranks = new HashMap<String, Integer>();
        /** uris used for attribute values, String name of attribute to HashSet of URI Strings */
        final HashMap<String,Collection<String>> attrToUri = new HashMap<String, Collection<String>>();
        /** attribute values for each URI, URI String to HashMap of attributes (name to value) */
        final HashMap<String,java.util.Map<String,String>> entAttrVals= new HashMap<String, java.util.Map<String, String>>();
        final Resource stypeRes = resourceWrap.getObjectResource(RDF.type);
        java.util.Map defaults = getKnowledgeMap().getAttributeDefaultsMap(Utility.clsRef(stypeRes.getLocalName()));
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

                    java.util.Map attrs = getKnowledgeMap().getPropertyAttributesMap(Utility.clsRef(typeRes.getLocalName()));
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
            private java.util.Map<String,Integer> ranks;
            public rankedComparator(java.util.Map<String,Integer> ranks) {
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
     * write the summary for the resources of the given instance
     */
    protected void writeResourceSummarizedElements(final Element entity, final ResourceWrap entityInstance)
            throws DepoException {
        final Element resourcesElement = entity.addElement("resources");
        final Collection resources = entityInstance.getObjectResources(Types.resources);
        for (final Iterator iter = resources.iterator(); iter.hasNext();) {
            final Resource instRes = (Resource) iter.next();
            final ResourceWrap instance = findResource(instRes);
            resourcesElement.addElement(ROLE_RESOURCE)
                    .addAttribute("name", instance.getString(RDFS.label))
                    .addAttribute("class", instance.getObjectResource(RDF.type).getURI())
                    .addAttribute("classname", instance.getObjectResource(RDF.type).getLocalName())
                    .addAttribute("mapref-uri", instance.getURI());
        }
    }

    /**
     * write the elements for the resources of the given instance
     */
    protected Element writeResourceElements(Element entity, ResourceWrap entityInstance, int depth)
            throws DepoException {
        Stopwatch T = new Stopwatch(logger);
        T.start();
        Collection resources = entityInstance.getObjectResources(Types.resources);
        T.mark("writeResources: map.getResources finished");
        //logger.debug("Found " + resources.size() + " resources");
        Element resourcesElement = entity.addElement("resources")
                .addAttribute("target-proximity", Integer.toString(depth));
        for (Iterator iter = resources.iterator(); iter.hasNext();) {
            Resource instRes = (Resource) iter.next();
            ResourceWrap instance = findResource(instRes);
            String order = getOrder(instance.getType());
            if (order.equals(Types.Setting.getLocalName())) {
                T.start();
                writeSetting(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created SettingNode");
                }

            } else if (order.equals(Types.Command.getLocalName())) {
                T.start();
                writeCommand(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created CommandNode");
                }
            } else if (order.equals(Types.Statistic.getLocalName())) {
                T.start();
                writeStatistic(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created StatisticNode");
                }
            } else if (order.equals(Types.Node.getLocalName())) {
                T.start();
                writeNode(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created NodeNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    int newDepth = depth + 1;
                    //              logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_RESOURCE);
                    if (depth == 1) {
                        T.mark("NodeNode writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Package.getLocalName())) {
                T.start();
                writePackage(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created PackageNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    int newDepth = depth + 1;
                    //            logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_RESOURCE);
                    if (depth == 1) {
                        T.mark("packagenode writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Deployment.getLocalName())) {
                T.start();
                writeDeployment(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created DeploymentNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    int newDepth = depth + 1;
                    //logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_RESOURCE);
                    if (depth == 1) {
                        T.mark("DeploymentNode writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Service.getLocalName())) {
                T.start();
                writeService(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created Service Node");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    int newDepth = depth + 1;
                    //logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_RESOURCE);
                    if (depth == 1) {
                        T.mark("Service node writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Mediator.getLocalName())) {
                T.start();
                writeMediator(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created Mediator");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    int newDepth = depth + 1;
                    //logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_RESOURCE);
                    if (depth == 1) {
                        T.mark("Mediator node writeEntityElements");
                    }
                }

            } else if (order.equals(Types.Assembly.getLocalName())) {
                T.start();
                writeAssembly(resourcesElement, instance);
                if (depth == 1) {
                    T.mark("created AssemblyNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    int newDepth = depth + 1;
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_RESOURCE);
                    if (depth == 1) {
                        T.mark("AssemblyNode writeEntityElements");
                    }
                }
            } else {
                logger.warn("No order found for instance's type: " + entityInstance.getType().getURI()
                        + " Using default document node");
                writeResource(resourcesElement, instance);
            }
        }
        return resourcesElement;

    }

    /**
     * write the summary for the resources of the given instance
     */
    protected void writeReferrerSummarizedElements(Element entity, ResourceWrap entityInstance)
            throws DepoException {
        final Element referersElement = entity.addElement("referrers");
        final Collection referers = entityInstance.getSubjectReferers(Types.resources);
        for (Iterator iter = referers.iterator(); iter.hasNext();) {
            Resource instRes = (Resource) iter.next();
            ResourceWrap instance = findResource(instRes);
            Resource typeRes = instRes.getRequiredProperty(RDF.type).getResource();
            referersElement.addElement(ROLE_REFERRER)
                    .addAttribute("name", instRes.hasProperty(RDFS.label)?instRes.getRequiredProperty(RDFS.label).getString():null)
                    .addAttribute("class", typeRes.getURI())
                    .addAttribute("classname", typeRes.getLocalName())
                    .addAttribute("mapref-uri", instRes.getURI());
        }
    }

    /**
     * write the elements for the referers for the instance
     */
    protected void writeRefererElements(final Element entity, final ResourceWrap entityInstance, final int depth)
            throws DepoException {
        final Stopwatch T = new Stopwatch(logger);
        T.start();
        final Element referersElement = entity.addElement("referrers");
        /*
         * Query the map for instances which share a dependency with this instance
         */
        final Collection referers = entityInstance.getSubjectReferers(Types.resources);
        for (Iterator iter = referers.iterator(); iter.hasNext();) {
            final Resource refererRes = (Resource) iter.next();
            final ResourceWrap instance = findResource(refererRes);

            final String order = getOrder(instance.getType());
            if (order.equals(Types.Node.getLocalName())) {
                T.start();
                writeNode(referersElement, instance);
                if (depth == 1) {
                    T.mark("created NodeNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    final int newDepth = depth + 1;
                    //              logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_REFERRER);
                    if (depth == 1) {
                        T.mark("NodeNode writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Package.getLocalName())) {
                T.start();
                writePackage(referersElement, instance);
                if (depth == 1) {
                    T.mark("created PackageNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    final int newDepth = depth + 1;
                    //            logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_REFERRER);
                    if (depth == 1) {
                        T.mark("packagenode writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Deployment.getLocalName())) {
                T.start();
                writeDeployment(referersElement, instance);
                if (depth == 1) {
                    T.mark("created DeploymentNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    final int newDepth = depth + 1;
                    //logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_REFERRER);
                    if (depth == 1) {
                        T.mark("DeploymentNode writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Service.getLocalName())) {
                T.start();
                writeService(referersElement, instance);
                if (depth == 1) {
                    T.mark("created Service");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    final int newDepth = depth + 1;
                    //logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_REFERRER);
                    if (depth == 1) {
                        T.mark("DeploymentNode writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Mediator.getLocalName())) {
                T.start();
                writeMediator(referersElement, instance);
                if (depth == 1) {
                    T.mark("created Mediator");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    final int newDepth = depth + 1;
                    //logger.debug("Recurisng out to new depth: " + newDepth);
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_REFERRER);
                    if (depth == 1) {
                        T.mark("Mediator writeEntityElements");
                    }
                }
            } else if (order.equals(Types.Assembly.getLocalName())) {
                T.start();
                writeAssembly(referersElement, instance);
                if (depth == 1) {
                    T.mark("created AssemblyNode");
                }
                if (depth < getProximityConstraint()) {
                    // recursive call to traverse one level out
                    final int newDepth = depth + 1;
                    T.start();
                    writeEntityElements(instance, newDepth, ROLE_REFERRER);
                    if (depth == 1) {
                        T.mark("AssemblyNode writeEntityElements");
                    }
                }
            } else {
                logger.warn("No order found for instance's type: " + entityInstance.getType().getURI()
                        + " Using default document node");
                writeResource(referersElement, instance);
            }
            /*
             * Recursive call only if instance is the target

            final String entityInstanceUri = entityInstance.getURI();
            final String targetInstanceUri = targetInstance.getMaprefUri();
            if ((direction == EXTERNAL || direction == BIDIRECTIONAL)
                && (entityInstanceUri.equals(targetInstanceUri))) {
                final Element entitiesElement = entity.getParent();
                writeEntityElements(entitiesElement, refererInstance, proximity, ROLE_REFERRER);
            }
            */
        }

    }

    /**
     * write the elements for the references for the assembly instance
     */
    protected void writeReferenceElements(final Element entity,
                                          final ResourceWrap entityInstance,
                                          final int depth)
            throws DepoException {

        final Element referersElement = entity.addElement("references")
                .addAttribute("target-proximity", Integer.toString(depth));

        /*
         * Query the map for instances which share a dependency with this instance
         */
        final Collection references = entityInstance.getObjectResources(Types.references);
        for (Iterator iter = references.iterator(); iter.hasNext();) {
            final Resource referenceRes = (Resource) iter.next();
            final ResourceWrap referenceInstance = findResource(referenceRes);
            writeReference(referersElement, referenceInstance);
        }

    }

    /**
     * Insert "tags" element and include any resource, refererr tags.
     * A merged set of tags is included in a subtag called "all".
     * @param element Parent document element
     * @param entityInstance a {@ResoureWrap} instance
     */
    protected void writeEntityTags(Element element, final ResourceWrap entityInstance) {
        final List allTagList = new ArrayList();

        final Element tagsElement = element.addElement("tags");
        // use TreeSets to impose order to the values
        final Collection resourceTags = new TreeSet(entityInstance.getStringsProperty(KM.resource_tag));
        if (resourceTags.size()>0) {
            tagsElement.addElement("resource").setText(formatCollectionToString(resourceTags, ","));
            allTagList.addAll(resourceTags);
        }
        final Collection referrerTags = new TreeSet(entityInstance.getStringsProperty(KM.referrer_tag));
        if (referrerTags.size()>0) {
            tagsElement.addElement("referrer").setText(formatCollectionToString(referrerTags, ","));
            allTagList.addAll(referrerTags);
        }
        tagsElement.addElement("all").setText(formatCollectionToString(allTagList, ","));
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
                "targetInstance=" + targetInstance +
                ", proximity=" + proximity +
                ", direction=" + direction +
                "}";
    }
}
