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
// $Id: Access.java 9737 2010-01-21 04:37:38Z ahonor $
//
package com.networkgps.itnav.classes;


import com.hp.hpl.jena.rdf.model.ResourceFactory;
import com.networkgps.itnav.ItNavConstants;
import com.networkgps.itnav.instances.ClassEntity;
import com.networkgps.itnav.instances.PropertyEntity;
import com.networkgps.itnav.instances.PropertyNameConstants;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.apache.tools.ant.types.FilterSet;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.Cls;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Project;
import org.opendepo.depo.map.Property;
import org.opendepo.depo.map.PropertyRef;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.MbuilderFacility;
import org.opendepo.services.mbuilder.Module;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.mbuilder.MbuilderPlugin;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.project.ProjectFacility;
import org.opendepo.services.property.PropertyFacility;
import org.opendepo.utils.AppendingComparator;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;


/**
 * Data access methods for ITNav <code>classes</code> package.
 */
public final class Access {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Access.class.getName());
    public static final String DAVPATH_TEMPLATE_RUNTIME_KEY = "order.package.postcreation.davpath.template";
    public static final String PACKAGE_REPO_URL_TEMPLATE_RUNTIME_KEY = "order.package.defaults.packageRepoURL.template";

    /*
     * List the map projects
     */
    public static String[] getFrameworkProjects() throws ResourceException {
        String[] projects;
        try {
            projects = ProjectFacility.instance().listProjects();
        } catch (DepoException e) {
            throw new ResourceException("Failed listing projects: " + e.getMessage());
        }
        return projects;
    }


    /*
     * Retrieve a Class from the Map and return it as a Bean
     */
    public static Bean getCls(Bean input) throws ResourceException {
        return getClsFull(input.getResourceType(), input.getFrameworkProject(), input);
    }

    /*
     * Retrieve a Class from the Map and return it as a Bean
     */
    public static Bean getCls(String maprefUri, String project) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            Cls cls = map.getCls(maprefUri);
            if (null == cls) {
                throw new ResourceException("Type '" + maprefUri + "' does not exist in map.");
            }
            return getCls(map, cls, project);
        } catch (DepoException e) {
            throw new ResourceException("Failed looking up type: " + e.getMessage());
        }
    }

    public static Bean getCls(ExtMap map, Cls cls, String project) throws ResourceException {
        return getCls(map, cls, project, new Bean());
    }

    public static Bean getCls(ExtMap map, Cls cls, String project, Bean bean) throws ResourceException {
        bean.setMaprefUri(cls.getMaprefUri());
        bean.setResourceType(cls.getName());
        ClassEntity ce = new ClassEntity(cls.getMaprefUri());
        ce.setProject(project);
        long time = System.currentTimeMillis();
        ce.loadMinimal(map);
        try {
            bean.setHistoryLocked(map.isVersionHistoryLocked(cls));
        } catch (DepoException e) {
            throw new ResourceException("Error calling isVersionHistoryLocked: " + e.getMessage(), e);
        }

        long len = System.currentTimeMillis() - time;
        logger.debug("loadMinimal: " + len + "ms");
        //ce.setPropertiesMap(map);
        //XXX: begin superficial meld code
        //look for module with the same name
        try {
            ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
            if(mbuilder.moduleExistsWithName(cls.getName())){
                String moduleUri = mbuilder.getModuleUri(cls.getName());
                ce.setModuleUri(moduleUri);
            }
        } catch (Exception e) {
            logger.warn("unable to check for corresponding module for type " + cls.getName() + ": " + e.getMessage(),
                        e);
        }
        //XXX: end superficial meld
        bean.setModuleUri(ce.getModuleUri());
        bean.setClassEntity(ce);
        bean.setMaprefUri(ce.getMaprefUri());
        bean.setResourceOrder(ce.getResourceOrder());
        bean.setResourceSupertype(ce.getResourceSupertype());
        bean.setDescription(ce.getDescription());

        return bean;
    }

    public static Bean getClsFull(String clsName, String project, Bean bean) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            String maprefUri = map.getTypeURI(clsName);
            Cls cls = map.getCls(maprefUri);
            if (null == cls) {
                throw new ResourceException("Type '" + clsName + "' does not exist in map.");
            }
            bean.setMaprefUri(cls.getMaprefUri());
            bean.setResourceType(cls.getName());
            bean.setSelectedResourceTypees(new String[]{cls.getName()});
            ClassEntity ce = new ClassEntity(cls.getMaprefUri(), project);
            long time = System.currentTimeMillis();
            ce.load(map);
            long len = System.currentTimeMillis() - time;
            logger.debug("ClassEntity.load: " + len + "ms");
            time = System.currentTimeMillis();
            ce.setPropertiesMap(map);
            len = System.currentTimeMillis() - time;
            logger.debug("ClassEntity.setPropertiesMap: " + len + "ms");
            //XXX: begin superficial meld code
            //look for module with the same name
            if(map.hasSuperclass(cls, Utility.clsRef("Module"))){
                try {
                    ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
                    if (mbuilder.moduleExistsWithName(cls.getName())) {

                        //get module if it exists
                        com.networkgps.mbuilder.Access mbuild = new com.networkgps.mbuilder.Access(mbuilder);
                        com.networkgps.mbuilder.Bean mbean = mbuild.getModule(clsName);
                        String moduleUri = mbuilder.getModuleUri(cls.getName());
                        ce.setModuleUri(moduleUri);
                        bean.setModuleBean(mbean);
                    }
                } catch (Exception e) {
                    logger.warn("unable to check for corresponding module for type " + cls.getName() + ": "
                                + e.getMessage(),
                                e);
                }
            }
            //XXX: end superficial meld
            bean.setModuleUri(ce.getModuleUri());
            bean.setClassEntity(ce);
            bean.setMaprefUri(ce.getMaprefUri());
            bean.setResourceOrder(ce.getResourceOrder());
            bean.setResourceSupertype(ce.getResourceSupertype());
            bean.setDescription(ce.getDescription());
            ce.setPropertyAttributesMap(cls.getAttributeMap());
            ce.setInheritedPropertyAttributesMap(cls.getInheritedAttributeMap());
            ce.setImportedAttributes(map, cls);
            ce.setImportedAttributeDefaultsMap(cls.getAttributeDefaultsMap());
            ce.setInheritedImportedAttributeDefaultsMap(cls.getInheritedAttributeDefaultsMap());


            return bean;
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Copy a cls based on the input given
     *
     * @param input      the input bean
     * @param newClsName the new class name
     * @param comment    the new class comment
     *
     * @return a new Bean for the new Cls
     *
     * @throws ResourceException
     */
    public static Bean copyCls(Bean input, String newClsName, String comment) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(),
                                                                input.getClassEntity().getAuthor(),
                                                                "Created copy of Type " + input.getResourceType());
            Cls newCls = map.copyCls(Utility.clsRef(input.getResourceType()), newClsName, comment);
            //XXX: begin superficial meld code
            if (map.hasSuperclass(newCls, Utility.clsRef("Module"))) {

                try {
                    com.networkgps.mbuilder.Access mbuilder = new com.networkgps.mbuilder.Access(map);
                    if (!mbuilder.moduleExists(newCls.getName())) {
                        //copy the source module if it exists, otherwise create a new module.
                        if(mbuilder.moduleExists(input.getResourceType())){
                            ModuleMapStrategy strat = MbuilderFacility.instance(map);
                            String baseUri = strat.getModuleUri(input.getResourceType());
                            Module basem = strat.getModule(baseUri);
                            com.networkgps.mbuilder.BaseModuleBean makemodule = new com.networkgps.mbuilder.BaseModuleBean();
                            makemodule.setModuleName(newCls.getName());
                            makemodule.setModuleDescription("Control module for " + newCls.getName() + " type.");
                            makemodule.setDirectionConstraint(basem.getDirectionConstraint());
                            makemodule.setProximityConstraint(basem.getProximityConstraint());
                            makemodule.setModuleNotify(basem.isNotifyOnFailure());
                            makemodule.setNotifyEmail(basem.getNotifyEmail());
                            makemodule.setLoggerName(basem.getLoggerName());
                            makemodule.setModuleXformsDir(basem.getXformsDir());


                            mbuilder.copyModule(baseUri, makemodule);
                        }else{
                            Cls source = map.getCls(map.getTypeURI(input.getResourceType()));
                            String supertype = source.getSuperclassName();
                            com.networkgps.mbuilder.BaseModuleBean makemodule = new com.networkgps.mbuilder.BaseModuleBean();
                            makemodule.setModuleName(newCls.getName());
                            makemodule.setModuleDescription("Control module for " + newCls.getName() + " type.");
                            makemodule.setDirectionConstraint("internal");
                            makemodule.setProximityConstraint(1);
                            ArrayList l = new ArrayList();
                            if (mbuilder.moduleExists(supertype)) {
                                ModuleMapStrategy strat = MbuilderFacility.instance(map);
                                String moduleUri = strat.getModuleUri(supertype);
                                l.add(moduleUri);
                            }

                            mbuilder.createModule(makemodule, l, null);
                        }
                    }
                } catch (WorkbenchPluginException e) {
                    logger.warn("Unable to check module builder for module: " + e.getMessage(), e);
                } catch (MbuilderException e) {
                    logger.warn("Unable to check module builder for module: " + e.getMessage(), e);
                }
            }
            //XXX:end superifical meld code
            return getClsFull(newClsName, input.getFrameworkProject(), new Bean());
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * return true if the class exists
     */
    public static boolean existsCls(Bean input) throws ResourceException {

        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());
            return map.clsExists(map.getTypeURI(input.getResourceType()));
        } catch (DepoException e) {
            throw new ResourceException("Failed looking up type: " + e.getMessage());
        }
    }

    /**
     * return true if the class exists
     */
    public static boolean existsCls(String project, String className) throws ResourceException {

        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            return map.clsExists(map.getTypeURI(className));
        } catch (DepoException e) {
            throw new ResourceException("Failed looking up type: " + e.getMessage());
        }
    }

    /*
     * List all classes and basic information
     */
    public static Collection list(String project) throws ResourceException {
        Collection classes = new ArrayList();
        /*
         * Get subclasses for root class.
         */
        classes.addAll(Access.getSubclasses("Resource", project));

        return sortedBeanList(classes);

    }

    /**
     * Returns a Map mapping type name to type, if the input type exists.
     * @param project
     * @param names
     * @return
     * @throws ResourceException
     */
    public static Map getTypesByName(String project, Collection names) throws ResourceException{
        final HashMap result = new HashMap();
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            for (Iterator i = names.iterator(); i.hasNext();) {
                String name = (String) i.next();
                String turi = map.getTypeURI(name);
                if(map.clsExists(turi)){
                    Cls c = map.getCls(turi);
                    result.put(name, getCls(map, c, project));
                }
            }
            return result;
        } catch (DepoException e) {
            throw new ResourceException("unable to get classes: " + e.getMessage(), e);
        }
    }

    /**
     * Returns a Map mapping type name to type, if the input type exists.
     *
     * @param project
     * @param names
     *
     * @return
     *
     * @throws ResourceException
     */
    public static Map getTypesByNameFull(String project, Collection names) throws ResourceException {
        final HashMap result = new HashMap();
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            for (Iterator i = names.iterator(); i.hasNext();) {
                String name = (String) i.next();
                String turi = map.getTypeURI(name);
                if (map.clsExists(turi)) {
                    Cls c = map.getCls(turi);
                    Bean entBean = new Bean();
                    entBean.setResourceType(c.getName());
                    ClassEntity ce = new ClassEntity(c.getMaprefUri());
                    ce.setProject(project);
                    ce.load(map);
                    entBean.setClassEntity(ce);

                    result.put(name, entBean);
                }
            }
            return result;
        } catch (DepoException e) {
            throw new ResourceException("unable to get classes: " + e.getMessage(), e);
        }
    }


    /*
     * Called by MenuCreate to populate the classes in the navbar
     */
    public static Collection getDirectSubclasses(String classname, String project)
            throws ResourceException {
        Collection subclasses = new ArrayList();
        try {
            Project p = Workbench.getProjectDescription(project);
            String maprefUri = Workbench.getTypeUri(p, classname);
            ExtMap map = MetadataFacility.instance().getProject(project);
            Cls cls = map.getCls(maprefUri);

            Collection found = cls.getDirectSubclasses();
            for (Iterator iter = found.iterator(); iter.hasNext();) {
                ClsMapRef entcls = (ClsMapRef) iter.next();
                Bean entBean = new Bean();
                entBean.setResourceType(entcls.getName());
                ClassEntity ce = new ClassEntity(entcls.getMaprefUri());
                ce.setProject(project);
                ce.load(map);
                entBean.setClassEntity(ce);

                subclasses.add(entBean);
                logger.debug(classname + " subclass: " + entBean.getResourceType());
            }
        } catch (DepoException e) {
            throw new ResourceException("Failed lookup sub-types: " + e.getMessage(), e);
        }
        return sortedBeanList(subclasses);
    }

    /*
     * Called by MenuCreate to populate the classes in the navbar
     */
    public static java.util.Map getSubclassesTree(String classname, String project)
            throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            return map.getSubClsTree(Utility.clsRef(classname));
        } catch (DepoException e) {
            throw new ResourceException("Failed lookup sub-types: " + e.getMessage(), e);
        }
    }

    /**
     * Return a Map listing the types in the project categorized by their order name.
     * @param project name of the project
     * @param clses Map tree as returned by {@link #getSubclassesTree(String, String)}
     * @return Map with order names as keys, and Collection of Cls Beans as values
     * @throws ResourceException
     */
    public static Map getClsTreeWithOrders(String project, Map clses) throws ResourceException {
        HashMap out = new HashMap();
        ArrayList queue = new ArrayList();
        queue.add(clses);
        Comparator beancompare = new BeanComparator();
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);

            for(int i=0;i<queue.size();i++){
                Map themap = (Map) queue.get(i);

                for(Iterator j = themap.keySet().iterator();j.hasNext();){
                    ClsMapRef ref = (ClsMapRef) j.next();

                    Cls entcls = map.getCls(ref.getMaprefUri());
                    Bean entBean = new Bean();
                    entBean.setResourceType(entcls.getName());
                    entBean.setResourceOrder(entcls.getOrderName());
                    ClassEntity ce = new ClassEntity(entcls.getMaprefUri());
                    ce.setProject(project);
                    ce.loadMinimal(map);
                    entBean.setClassEntity(ce);

                    if(!out.containsKey(entBean.getResourceOrder())){
                        out.put(entBean.getResourceOrder(), new TreeSet(beancompare));
                    }
                    Collection col = (Collection) out.get(entBean.getResourceOrder());
                    col.add(entBean);


                    Map subs = (Map) themap.get(ref);
                    if (subs.size() > 0) {
                        queue.add(subs);
                    }
                }
            }
            return out;
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }
    /**
     * Get all direct and indirect subclasses of the given type
     * @param classname the type name
     * @param project project name
     * @return Collection of Bean instances for all subtypes.
     * @throws ResourceException
     */
    public static Collection getAllSubclasses(String classname, String project)
        throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
            com.networkgps.mbuilder.Access mbuild = new com.networkgps.mbuilder.Access(mbuilder);
            Collection col= map.getSubClsList(Utility.clsRef(classname));
            ArrayList result = new ArrayList();
            for (Iterator i = col.iterator(); i.hasNext();) {
                ClsMapRef ref = (ClsMapRef) i.next();
                Cls entcls = map.getCls(ref.getMaprefUri());
                Bean entBean = new Bean();
                entBean.setResourceType(entcls.getName());
                entBean.setResourceOrder(entcls.getOrderName());
                ClassEntity ce = new ClassEntity(entcls.getMaprefUri());
                ce.setProject(project);
                ce.load(map);
                entBean.setClassEntity(ce);
                result.add(entBean);
                if (mbuilder.moduleExistsWithName(ref.getName())) {

                    //get module if it exists
                    com.networkgps.mbuilder.Bean mbean = mbuild.getModule(ref.getName());
                    String moduleUri = mbuilder.getModuleUri(ref.getName());
                    ce.setModuleUri(moduleUri);
                    entBean.setModuleBean(mbean);
                }

            }
            return result;
        } catch (DepoException e) {
            throw new ResourceException("Failed lookup sub-types: " + e.getMessage(), e);
        } catch (MbuilderException e) {
            throw new ResourceException("Failed lookup sub-types: " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            throw new ResourceException("Failed lookup sub-types: " + e.getMessage(), e);
        }
    }

    /*
     * Called by Instances' FindByClass
     */
    public static Bean getSuperclass(String resourceType, String project) throws ResourceException {
        Bean entBean = new Bean();

        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            String maprefUri = map.getTypeURI(resourceType);
            Cls cls = map.getCls(maprefUri);

            Cls parentCls = cls.getSuperclass();

            entBean.setResourceType(parentCls.getName());
            ClassEntity ce = new ClassEntity(parentCls.getMaprefUri());
            ce.setProject(project);
            ce.load(map);
            entBean.setClassEntity(ce);

            logger.debug(resourceType + " superclass: " + entBean.getResourceType());

        } catch (DepoException e) {
            throw new ResourceException("Failed looking up super type: " + e.getMessage());
        }
        return entBean;

    }

    /**
    * Returns the list of superclasses for the given input class.
    */
    public static Collection getAllSuperclasses(String resourceType, String project) throws ResourceException {
        ArrayList l = new ArrayList();

        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            String maprefUri = map.getTypeURI(resourceType);
            Cls cls = map.getCls(maprefUri);

            HashSet supClses = new HashSet();
            supClses.add("Resource");
            Cls parentCls = cls;
            do {
                supClses.add(parentCls.getName());
                parentCls = parentCls.getSuperclass();

                Bean entBean = getCls(map, parentCls, project);
                l.add(entBean);

            } while (!supClses.contains(parentCls.getName()));


        } catch (DepoException e) {
            throw new ResourceException("Failed looking up super type: " + e.getMessage());
        }
        return l;

    }

    /**
     * Get All subclasses for specified class.
     * @param classname Name of the type
     * @param project name of the project
     * @return A Collection of {@link Bean} objects.
     */
    public static Collection getSubclasses(String classname, String project)
            throws ResourceException {
        Collection subclasses = new ArrayList();
        try {
            ExtMap map = MetadataFacility.instance().getProject(project);
            String maprefUri = map.getTypeURI(classname);
            Cls cls = map.getCls(maprefUri);
            Collection found = cls.getSubclasses();
            for (Iterator iter = found.iterator(); iter.hasNext();) {
                Cls entcls = (Cls) iter.next();
                Bean entBean = new Bean();
                entBean.setResourceType(entcls.getName());
                entBean.setResourceOrder(entcls.getOrderName());
                ClassEntity ce = new ClassEntity(entcls.getMaprefUri());
                ce.setProject(project);
                ce.load(map);
                entBean.setClassEntity(ce);
                subclasses.add(entBean);
                logger.debug(classname + " subclass: " + entBean.getResourceType() + " order: " +
                             entBean.getResourceOrder());
            }
        } catch (DepoException e) {
            throw new ResourceException("Failed looking up sub-type: " + e.getMessage());
        }
        return sortedBeanList(subclasses);
    }


    public static Collection findByProperty(Bean input) throws ResourceException {
        Collection found = new ArrayList();
        String keywordName = input.getKeywordName();
        String regexp = input.getKeywordValue();

        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());

            if (!"name".equals(keywordName)) {
                throw new ResourceException("Can't take keyword: " + keywordName);
            }

            Collection matching = map.clsesForName(regexp);
            for (Iterator iter = matching.iterator(); iter.hasNext();) {
                Cls cls = (Cls) iter.next();
                Bean matchingBean = Access.getCls(map, cls, input.getFrameworkProject());
                found.add(matchingBean);
            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
        return sortedBeanList(found);
    }

    private static String[] packageProperties = new String[]{
        "packageFilename",
        "packageFiletype",
        "packageBase",
        "packageVersion",
        "packageRelease",
        "packageArch",
        "packageBuildtime",
        "packageVendor",
        "packageRestart",
        "packageInstallRoot",
        "packageRepoURL",
    };
    /**
     * Called after storeCls is completed.
     *
     * @param input
     * @param created value will be true if the type is newly created
     * @param cls
     */
    private static void postStoreCls(ExtMap map, Bean input, boolean created, Cls cls) throws DepoException {
        if (created && "Package".equals(cls.getOrderName())) {
            //handle creation of appropriate webdav paths.
            DAVMgr davMgr = DAVFacility.instance();
            String uri = DepoConstants.DAV_URI;

            //get the template for the paths to be created from the runtime propertyes

            String davpath = expandDavPathTemplateForType(map, cls);
            if (null != davpath) {
                //split the path
                String[] parts = davpath.split("/");


                //process each part and create the appropriate dav directory if it does not exist.
                String base = uri;
                for (int j = 0; j < parts.length; j++) {
                    String part = parts[j];
                    if("".equals(part)){
                        continue;
                    }
                    base += "/" + part;
                    if (!davMgr.hasStoredCollection(base)) {
                        if (!davMgr.addStoredCollection(base)) {
                            logger.error("Unable to add collection: " + base);
                        } else {
                            logger.debug("Added new dav collection: " + base);
                        }

                    } else {

                        logger.debug("Dav collection exists: " + base);
                    }
                }


            } else {
                logger.warn("Not creating DAV paths for new Package type: can't find path template under runtime properties key '"
                            + DAVPATH_TEMPLATE_RUNTIME_KEY
                            + "'.");
            }
        }
    }

    /**
     *
     * Expand the runtime.properties DAVPATH_TEMPLATE value in the context of a Type
     * @param project
     * @param resourceType the type name
     * @return the expanded value, or null if the template property was not found.
     * @throws DepoException
     */
    public static String expandDavPathTemplateForType(String project, String resourceType) throws DepoException {
        ExtMap map = MetadataFacility.instance().getProject(project);
        Cls cls = map.getCls(map.getTypeURI(resourceType));
        return expandDavPathTemplateForType(map, cls);
    }

    /**
     * Expand the runtime.properties DAVPATH_TEMPLATE value in the context of a Type
     * @param map
     * @param cls the type
     * @return the expanded value, or null if the template property was not found.
     * @throws DepoException
     */
    public static String expandDavPathTemplateForType(ExtMap map, Cls cls) throws DepoException {
        String davpathtemplate = PropertyFacility.instance().get(DAVPATH_TEMPLATE_RUNTIME_KEY);
        if (null != davpathtemplate) {

            //create a filterset to apply to the template
            FilterSet filter = new FilterSet();

            filter.addFilter("project", map.getProject().getName());
            filter.addFilter("resourceType", cls.getName());
            //add a filter for each property default value that exists
            for (int i = 0; i < packageProperties.length; i++) {
                String propertyName = packageProperties[i];
                PropertyRef ref = Utility.propertyRef(ResourceFactory.createProperty((String) PropertyNameConstants.getPropertyNamesMap()
                                                                                              .get(propertyName)));
                Collection values = map.getDefaultValues(ref, cls);
                if (1 == values.size()) {
                    filter.addFilter("defaults." + propertyName, (String) values.iterator().next());
                }
            }

            //filter the path using the tokens
            String davpath = filter.replaceTokens(davpathtemplate);
            if (davpath.startsWith("/")) {
                davpath = davpath.substring(1);
            }
            return davpath;

        }
        return null;
    }

    /**
     * Called before storeCls stores a type.
     *
     * @param newCls
     * @param map
     * @param ce
     *
     * @throws DepoException
     */
    private static void preStoreCls(boolean newCls, ExtMap map, ClassEntity ce) throws DepoException {
        String clsName = ce.getResourceType();
        if (newCls) {
            Cls superCls = map.getCls(map.getTypeURI(ce.getResourceSupertype()));
            if ("Package".equals(superCls.getOrderName())) {
                //We are creating a new Package subtype, so set the default values for the appropriate
                //properties if they are not already specified.
                ce.getInputDefaults().put("packageVendor", map.getProject().getGroup());
                String repotemplate = PropertyFacility.instance().get(PACKAGE_REPO_URL_TEMPLATE_RUNTIME_KEY);
                if(null!=repotemplate){
                    FilterSet filter = new FilterSet();
                    filter.addFilter("project", map.getProject().getName());
                    filter.addFilter("resourceType", clsName);
                    for (Iterator i = ce.getInputDefaults().keySet().iterator(); i.hasNext();) {
                        String defkey = (String) i.next();
                        String value = (String) ce.getInputDefaults().get(defkey);
                        filter.addFilter("defaults." + defkey, value);
                    }
                    String repovalue = filter.replaceTokens(repotemplate);
                    ce.getInputDefaults().put("packageRepoURL", repovalue);

                } else {
                    logger.warn("Not adding packageRepoURL default for new Package type: can't find template under runtime properties key '"
                                + PACKAGE_REPO_URL_TEMPLATE_RUNTIME_KEY
                                + "'.");
                }
            }
        }
    }

    /**
     * Store the ClassEntity, or create if new.
     *
     * @param input
     *
     * @return
     *
     * @throws ResourceException
     */
    public static Bean storeCls(Bean input, String username, String comment) throws ResourceException {
        ClassEntity ce = input.getClassEntity();
        String clsName = ce.getResourceType();

        logger.info("Storing resourceType, '" + clsName + "', to project, '" + input.getFrameworkProject() + "', map");
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), username, comment);
            String typeUri = map.getTypeURI(clsName);
            boolean exists = map.clsExists(typeUri);

            preStoreCls(!exists, map, ce);

            ce.store(map);
            Cls c = map.getCls(typeUri);

            //XXX: begin superficial meld code
            if(!exists && map.hasSuperclass(c, Utility.clsRef("Module"))){

                try {
                    com.networkgps.mbuilder.Access mbuilder = new com.networkgps.mbuilder.Access(map);
                    if (!mbuilder.moduleExists(c.getName())) {
                        String supertype = c.getSuperclassName();
                        com.networkgps.mbuilder.BaseModuleBean makemodule = new com.networkgps.mbuilder.BaseModuleBean();
                        makemodule.setModuleName(c.getName());
                        makemodule.setModuleDescription("Control module for " + c.getName() + " type.");
                        makemodule.setDirectionConstraint("internal");
                        makemodule.setProximityConstraint(1);
                        ArrayList l = new ArrayList();
                        if (mbuilder.moduleExists(supertype)) {
                            ModuleMapStrategy strat = MbuilderFacility.instance(map);
                            String moduleUri = strat.getModuleUri(supertype);
                            l.add(moduleUri);
                        }

                        mbuilder.createModule(makemodule, l, null);
                    }
                } catch (WorkbenchPluginException e) {
                    logger.warn("Unable to check module builder for module: " + e.getMessage(), e);
                } catch (MbuilderException e) {
                    logger.warn("Unable to check module builder for module: " + e.getMessage(), e);
                }
            }
            //XXX:end superifical meld code

            // being called again to force a map serialization
            logger.debug("Entity class maprefUri: " + c.getMaprefUri());
            if (null!= ce.allowedClasses()) {
                /**
                 * Must be a subtype of Assembly
                 */
                final Cls assembly = map.getCls(Types.Assembly.getURI());
                if (c.hasSuperclass(assembly)) {
                    /**
                     * Generate the resources property facet
                     */
                    logger.info("generating resources property facet");
                    final Property p = map.getProp(Types.resources.getURI());
                    final PropertyEntity pe = new PropertyEntity(p.getMaprefUri(), c, input.getFrameworkProject());
                    pe.setProject(input.getFrameworkProject());
                    pe.setDomainCls(clsName);
                    pe.load(map);
                    logger.info("number of selectedAllowdClasses: " + ce.allowedClasses().size());
                    pe.setSelectedAllowedClasses((String[]) ce.allowedClasses()
                        .toArray(new String[ce.allowedClasses().size()]));
                    pe.store(map);
                } else {
                    throw new ResourceException("Cannot add allowedTypes constraint " +
                            "to non-Assembly subtype: " + clsName);
                }
            }

            postStoreCls(map, input, !exists, c);

            return getCls(map, c, input.getFrameworkProject());
        } catch (DepoException e) {
            throw new ResourceException("Failed creating type: " + e.getMessage());
        }
    }


    /**
     * Store or create a ClassEntity
     */
    public static Bean createCls(Bean input, String username, String comment) throws ResourceException {
        return Access.storeCls(input, username, comment);
    }

    /**
     * lockCls locks the version history for the class.
     *
     * @param input the Bean representing the Cls
     *
     * @return the bean
     *
     * @throws ResourceException
     */
    public static Bean lockCls(Bean input) throws ResourceException {
        ClassEntity ce = input.getClassEntity();
        if (ce == null) {
            throw new ResourceException("Input parameter invalid");
        }
        String clsName = ce.getResourceType();
        if (clsName == null || "".equals(clsName)) {
            throw new ResourceException("Input parameter invalid");
        }
        String author = ce.getAuthor();
        logger.debug("Locking resourceType, '" + clsName + "', in project, '" + input.getFrameworkProject() + "', map");
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, ce.getComment());
            ce.setMaprefUri(map.getTypeURI(clsName));
            ce.setVersionHistoryLocked(map, true);
            ce.load(map);
            // being called again to force a map serialization
            input.setMaprefUri(ce.getMaprefUri());
            input.setResourceType(clsName);
            logger.debug("Entity class maprefUri: " + ce.getMaprefUri());
        } catch (DepoException e) {
            throw new ResourceException("Failed creating type: " + e.getMessage());
        }
        return input;
    }

    /**
     * unlockCls unlocks the version history for the class.
     *
     * @param input the bean representing the Cls
     *
     * @return the bean
     *
     * @throws ResourceException
     */
    public static Bean unlockCls(Bean input) throws ResourceException {
        ClassEntity ce = input.getClassEntity();
        String clsName = ce.getResourceType();
        logger.info("Storing resourceType, '" + clsName + "', to project, '" + input.getFrameworkProject() + "', map");
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), ce.getAuthor(), ce.getComment());
            String uri = map.getTypeURI(clsName);
            ce.setVersionHistoryLocked(map, false);
            ce.load(map);
            ce.setPropertiesMap(map);
            input.setMaprefUri(uri);
            input.setResourceType(clsName);
            logger.debug("Entity class maprefUri: " + ce.getMaprefUri());
        } catch (DepoException e) {
            throw new ResourceException("Failed creating type: " + e.getMessage());
        }
        return input;
    }

    /*
    public static Bean renameCls(Bean input) throws ResourceException {
        //TODO: this method
    }
    */


    /*
     * Called by Remove action
     */
    public static void removeCls(Bean input) throws ResourceException {
        ClassEntity ce = input.getClassEntity();
        try {

            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), ce.getAuthor(), ce.getComment());
            Cls c = map.getCls(map.getTypeURI(ce.getResourceType()));


            //XXX: begin superficial meld code
            if ( map.hasSuperclass(c, Utility.clsRef("Module"))) {

                try {
                    com.networkgps.mbuilder.Access mbuilder = new com.networkgps.mbuilder.Access(map);
                    if (mbuilder.moduleExists(c.getName())) {
                        ModuleMapStrategy mod = MbuilderFacility.instance(map);

                        String moduleUri = mod.getModuleUri(c.getName());
                        mbuilder.removeModule(org.opendepo.services.mbuilder.utils.Utility.moduleRef(moduleUri));
                    }
                } catch (WorkbenchPluginException e) {
                    throw new ResourceException("Unable to remove module for type: " + input.getResourceType()+": "+e.getMessage(), e);
                } catch (MbuilderException e) {
                    throw new ResourceException("Unable to remove module for type: " + input.getResourceType() + ": " + e.getMessage(), e);
                }
            }
            //XXX:end superifical meld code

            //remove the type
            ce.remove(map);

        } catch (DepoException e) {
            throw new ResourceException("Failed removing type: " + e.getMessage());
        }
        logger.debug("Removed class: " + input.getResourceType());
    }

    private static Comparator ordering = null;

    /**
     * Return a Comparator for ordering beans first on the "resourceOrder" property, and then on the "resourceType"
     * property. This will be the canonical comparator for any list of Types or objects.
     */
    public static Comparator typesOrdering() {
        if (ordering == null) {
            Comparator c1 = new OrderNameComparator();
            Comparator c2 = new BeanComparator();
            ordering = new AppendingComparator(c1, c2);
        }
        return ordering;

    }

    /**
     * Returns a collection of Beans sorted by their appropriate ordering.
     */
    public static Collection sortedBeanList(Collection beans) {
        TreeSet ts = new TreeSet(typesOrdering());
        ts.addAll(beans);
        return ts;
    }


    public static void removeClsAttributeName(Bean input,String resourceType, String propUri, String author,String comment)
        throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, comment);
            map.removeAttributeForProperty(Utility.clsRef(resourceType), propUri);
        } catch (DepoException e) {
            throw new ResourceException("Failed removing attribute name: " + e.getMessage());
        }
    }

    public static void setClsAttributeName(Bean input,
                                           String resourceType,
                                           String propertyURI,
                                           String attribute,
                                           String author, String comment) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, comment);
            map.setPropertyAttribute(Utility.clsRef(resourceType),
                                     ResourceFactory.createProperty(propertyURI),
                                     attribute);
        } catch (DepoException e) {
            throw new ResourceException("Failed setting attribute: " + e.getMessage());
        }
    }

    public static void removeClsAttributeDefault(Bean input,
                                              String resourceType,
                                              String attribute,
                                              String author,
                                              String comment)
        throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, comment);
            map.removeAttributeDefault(Utility.clsRef(resourceType), attribute);
        } catch (DepoException e) {
            throw new ResourceException("Failed removing attribute name: " + e.getMessage());
        }
    }

    public static void setClsAttributeDefaultValue(Bean input,
                                           String resourceType,
                                           String attribute,
                                           String value,
                                           String author, String comment) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, comment);
            map.setAttributeDefault(Utility.clsRef(resourceType), attribute, value);
        } catch (DepoException e) {
            throw new ResourceException("Failed setting attribute: " + e.getMessage());
        }
    }

    public static void removeClsPropertyConstraint(Bean input,
                                           String resourceType,
                                           String propertyURI,
                                           String author, String comment) throws ResourceException {
        try {
            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, comment);
            String propName = propertyURI.substring(propertyURI.lastIndexOf("#") + 1);
            map.removePropertyConstraint(Utility.propertyRef(propertyURI,propName), Utility.clsRef(resourceType));

        } catch (DepoException e) {
            throw new ResourceException("Failed setting attribute: " + e.getMessage());
        }
    }
    /**
     * Read the data from the input stream and convert it into a string using the given encoding.
     * @param is
     * @param encoding
     * @return
     * @throws IOException
     */
    private static String readInputStreamToString(InputStream is, String encoding) throws  IOException{
        StringBuffer sb = new StringBuffer();
        byte[] buffer = new byte[10240];
        int c;
        c = is.read(buffer);
        while (c>=0) {
            if(c>0){
                sb.append(new String(buffer, 0, c, encoding));
            }
            c = is.read(buffer);
        }
        return sb.toString();
    }

    /**
     * Generates the template file data from the package-importer.template.properties template, for the
     * resourceType.
     * @param input
     * @return
     * @throws ResourceException
     */
    public static String generatePackageTemplate(Bean input) throws ResourceException {

        try {
            //load the template file
            InputStream template = Access.class.getClassLoader().getResourceAsStream(ItNavConstants.PACKAGE_IMPORTER_PROPERTIES_TEMPLATE_PATH);
            if (null == template) {
                throw new ResourceException("Could not find required template: "
                                            + ItNavConstants.PACKAGE_IMPORTER_PROPERTIES_TEMPLATE_PATH);
            }
            String content = readInputStreamToString(template, "UTF-8");

            ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());
            Cls c = map.getCls(map.getTypeURI(input.getResourceType()));

            FilterSet set = new FilterSet();
            HashMap filterProps = new HashMap();
            filterProps.put(Utility.propertyRef(Types.package_repo_url), "default.package-repo-url");
            filterProps.put(Utility.propertyRef(Types.package_arch), "default.package-arch");
            filterProps.put(Utility.propertyRef(Types.package_vendor), "default.package-vendor");
            filterProps.put(Utility.propertyRef(Types.package_filetype), "default.package-filetype");
            filterProps.put(Utility.propertyRef(Types.package_install_root), "default.package-install-root");
            filterProps.put(Utility.propertyRef(Types.package_base), "default.package-base");
            filterProps.put(Utility.propertyRef(Types.package_buildtime), "default.package-buildtime");
            filterProps.put(Utility.propertyRef(Types.package_filename), "default.package-filename");
            filterProps.put(Utility.propertyRef(Types.package_release), "default.package-release");
            filterProps.put(Utility.propertyRef(Types.package_release_tag), "default.package-release-tag");
            filterProps.put(Utility.propertyRef(Types.package_restart), "default.package-restart");
            filterProps.put(Utility.propertyRef(Types.package_version), "default.package-version");
            filterProps.put(Utility.propertyRef(Types.package_install_rank), "default.package-install-rank");

            for (Iterator i = filterProps.keySet().iterator(); i.hasNext();) {
                PropertyRef property = (PropertyRef) i.next();
                String filterkey = (String) filterProps.get(property);
                Collection vals = map.getDefaultValues(property, c);
                if(null!=vals && 1 == vals.size()) {
                    String val = (String) vals.iterator().next();
                    set.addFilter(filterkey,val);
                }else {
                    set.addFilter(filterkey, "");
                }

            }
            set.addFilter("default.description", c.getComment());
            set.addFilter("default.order", c.getOrderName());
            set.addFilter("default.project", input.getFrameworkProject());
            set.addFilter("resourceType", c.getName());


            return set.replaceTokens(content);
        } catch (DepoException e) {
            throw new ResourceException("Unable to generate package importer properties template: " + e.getMessage(), e);
        } catch (IOException e) {
            throw new ResourceException("Error reading package importer properties template: " + e.getMessage(), e);
        }

    }

    /**
     * Change the supertype for the input type.
     * @param project
     * @param author
     * @param comment
     * @param resourceType type to change
     * @param superClass new supertype to use
     * @throws ResourceException
     * @throws WorkbenchPluginException
     * @throws MbuilderException
     */
    public static void changeSuperType(String project, String author, String comment, String resourceType, String superClass)
        throws ResourceException, WorkbenchPluginException, MbuilderException {
        try {

            ExtMap map = MetadataFacility.instance().getProject(project, author, comment);
            map.changeSuperCls(Utility.clsRef(resourceType), Utility.clsRef(superClass));
            
            //also modify the supertype of the module
            ModuleMapStrategy modmap = MbuilderPlugin.get().getModuleMapStrategy(map);
            String modUri = modmap.getModuleUri(resourceType);
            String supmodUri = modmap.getModuleUri(superClass);
            if(modmap.moduleExists(modUri) && modmap.moduleExists(supmodUri)){
                ArrayList list = new ArrayList();
                list.add(supmodUri);
                modmap.updateSuperModules(modUri, list);

            }
        } catch (DepoException e) {
            throw new ResourceException("Could not change the supertype: " + e.getMessage(), e);
        }
    }

    /**
     * Return a Collection of Beans of the available supertypes for the given class, restricted to the types
     * with the same order as the original class.
     * @param project
     * @param resourceType
     * @return
     * @throws ResourceException
     */
    public static Collection listAvailableSupertypes(String project, String resourceType) throws ResourceException {
        try {

            ExtMap map = MetadataFacility.instance().getProject(project);
            Cls cls = map.getCls(map.getTypeURI(resourceType));
            final String orderName = cls.getOrderName();
            Collection beans = getSubclasses(orderName, project);

            HashMap clses = new HashMap();
            for (Iterator i = beans.iterator(); i.hasNext();) {
                Bean ref = (Bean) i.next();
                if(ref.getResourceOrder().equals(orderName)){
                    clses.put(ref.getResourceType(), ref);
                }
            }
            Collection subs = map.getSubClsList(cls);
            for (Iterator i = subs.iterator(); i.hasNext();) {
                ClsMapRef ref = (ClsMapRef) i.next();
                clses.remove(ref.getName());
            }
            clses.put(orderName, getCls(map.getTypeURI(orderName), project));
            clses.remove(resourceType);
            return sortedBeanList(clses.values());
        } catch (DepoException e) {
            throw new ResourceException("Couldn't list available supertypes: " + e.getMessage(), e);
        }
    }
}
