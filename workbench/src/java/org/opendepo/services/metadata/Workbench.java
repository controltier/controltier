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
// $Id: Workbench.java 9980 2010-05-14 01:39:54Z gschueler $
//

package org.opendepo.services.metadata;


import com.controltier.shared.reports.Constants;
import com.controltier.shared.reports.ReportAgent;
import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.ModelProvider;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.query.WorkbenchProjectsQuery;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.mbuilder.MbuilderPlugin;
import org.opendepo.services.query.QueryEngine;
import org.opendepo.services.query.QueryEngineImpl;
import org.opendepo.utils.Mapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.lang.reflect.Constructor;
import java.text.DateFormat;
import java.util.*;
import java.util.Map;


/**
 * Workbench manages ExtMaps and provides methods for finding and manipulating global Workbench server metadata. <br/>
 * Workbench also provides a plugin interface via {@link WorkbenchModelPlugin}. TODO: document plugin registration
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9980 $
 * @see org.opendepo.depo.map.ExtMap
 * @see DeltaContext
 */
public class Workbench implements PluginAccess {
    public static final String PLUGIN_CONFIG_FILE = "modules.properties";

    public static final String RESOURCE_SCHEMA_FILE = "rdf/schema/types.rdfs";
    public static final String RESOURCE_UPGRADE_FILE = "upgrade.rdf";
    public static final String MODEL_NAME_WORKBENCH = "Workbench";
    public static final String MODEL_NAME_PREFIX_MAP = "Map_";
    public static final String MODEL_NAME_PREFIX_ARCHIVE = "Arch_";
    public static final String MODEL_NAME_PREFIX_OBJECTS = "Objects_";
    public static final String MODEL_NAME_PREFIX_TYPES = "Types_";
    public static final String MODEL_NAME_PREFIX_XFORMS = "Xforms_";
    public static final String MODEL_NAME_PREFIX_MODULES = "Modules_";
    public static final String MODEL_NAME_PREFIX_TASKS = "Tasks_";

    public static final String URI_PATH_MAP = "Map";
    public static final String URI_PATH_OBJECTS = "Objects";
    public static final String URI_PATH_TYPES = "Types";
    public static final String URI_PATH_XFORMS = "Xforms";
    public static final String APP_URI_SIGIL = "ct";

    static Logger logger = Logger.getLogger(Workbench.class.getName());
    // Map registry table
    private static HashMap modelTable = new HashMap();
    private static Map queryTable = Collections.synchronizedMap(new HashMap());
    private static Map projDescTable = Collections.synchronizedMap(new HashMap());
    private static Map wbProjDescTable = null;
    private static Set wbProjCreationSet = Collections.synchronizedSet(new HashSet());
    private static Set wbProjRemovalSet = Collections.synchronizedSet(new HashSet());
    private static ModelMaker modelMaker = BackendFactory.getBackend().getBackendModelMaker();
    private static LockingStrategy lockingStrategy = BackendFactory.getBackend().getLockingStrategyInstance();
    private static final DateFormat dFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
    private static String wbBaseURI = null;
    private static RevisionModelStrategy revisionModel;

    private static HashMap projectPlugins = new HashMap();
    private static HashMap pluginsProperties = new HashMap();
    private static Workbench workbenchInst = new Workbench();
    private static boolean inited=false;

    static {
        //load the plugins
        java.net.URL mod = Workbench.class.getClassLoader().getResource(PLUGIN_CONFIG_FILE);
        if (null == mod) {
            logger.warn("Unable to find plugin modules configuration file: " + PLUGIN_CONFIG_FILE);
        } else {
            try {
                Properties p = new Properties();
                p.load(mod.openStream());
                String apps = p.getProperty("workbench.apps");
                if (null != apps) {
                    String[] appAr = apps.split(",");
                    for (int i = 0; i < appAr.length; i++) {
                        String anApp = appAr[i].trim();
                        logger.debug("Attempting to load WB Plugin " + anApp);
                        String enable = p.getProperty("workbench.app." + anApp + ".enabled");
                        if (null != enable && Boolean.parseBoolean(enable)) {
                            String appConf = p.getProperty("workbench.app." + anApp + ".config");
                            if (null == appConf) {
                                logger.info("Not loading WB Plugin " + anApp + ": property missing: workbench.app."
                                            + anApp
                                            + ".config");
                                continue;
                            }
                            InputStream confIn = Workbench.class.getClassLoader().getResourceAsStream(appConf);
                            Properties mp = new Properties();
                            mp.load(confIn);
                            logger.debug("Load WB Plugin: " + anApp);
                            workbenchInst.registerPluginFromProperties(anApp, mp);

                        } else {
                            logger.info("Not loading WB Plugin " + anApp + ": disabled.");
                        }
                    }
                }
            } catch (IOException e) {
                logger.fatal("Exception during Workbench initialization", e);
                throw new RuntimeException("Unable to initialize Workbench: " + e.getMessage(), e);
            }
        }
        //workbenchInst.registerPlugin(MbuilderPlugin.PLUGIN_NAME, MbuilderPlugin.class);
    }

    private Workbench() {
    }

    /**
     * Register a workbench plugin given an ID and Properties with configuration info
     *
     * @param appId
     * @param props
     */
    public void registerPluginFromProperties(String appId, Properties props) {
        String pref = "app.config.";
        String clsName = props.getProperty(pref + "className");
        if (null != clsName) {
            try {
                Class pluginClass = Class.forName(clsName);
                registerPlugin(appId, pluginClass, props);
            } catch (ClassNotFoundException e) {
                logger.warn("Unable to load Plugin with id" + appId, e);
            }
        }
    }

    /**
     * Register a workbench plugin given an ID, a main class, and configuration properties
     *
     * @param id          an ID string used for finding the correct properties
     * @param pluginClass
     * @param props
     */
    public void registerPlugin(String id, Class pluginClass, Properties props) {

        try {
            Constructor c = pluginClass.getConstructor(new Class[]{PluginAccess.class});
            Object plugin = c.newInstance(new Object[]{this});
            if (!(plugin instanceof WorkbenchModelPlugin)) {
                logger.error(
                    "Plugin is not an instance of WorkbenchModelPlugin: id:" + id + ", " + pluginClass.getName());
                return;
            }
            WorkbenchModelPlugin thePlugin = (WorkbenchModelPlugin) plugin;
            String pluginName = thePlugin.getPluginName();
            if (projectPlugins.containsKey(pluginName)) {
                logger.warn(
                    "Plugin name is already registered! (\"" + pluginName + "\", " + pluginClass.getName() + ")");
                return;
            }
            projectPlugins.put(pluginName, plugin);
            pluginsProperties.put(pluginName, props);
            thePlugin.configure(props);
            logger.debug("Loaded WB Plugin (id:" + id + "): " + pluginName);

        } catch (Throwable e) {
            logger.warn("Unable to register plugin (id:\"" + id + "\", " + pluginClass.getName() + ")", e);
        }
    }

    /**
     * Return a list of the plugin names.
     *
     * @return
     */
    public static Collection listPlugins() {
        return projectPlugins.keySet();
    }

    /**
     * Get the configuration properties for a plugin.
     *
     * @param key plugin ID
     *
     * @return
     */
    public static Properties getPluginProperties(String key) {
        return (Properties) pluginsProperties.get(key);
    }

    /**
     * Get a plugin registered with a given key
     *
     * @param key the plugin key
     *
     * @return a ProjectPlugin
     */
    public static WorkbenchModelPlugin getPlugin(String key) {
        if (!projectPlugins.containsKey(key)) {
            return null;
        }
        return (WorkbenchModelPlugin) projectPlugins.get(key);
    }

    public void registerProjectProperty(String project, Property p, String value) throws WorkbenchPluginException {
        Model wkb = getWorkBenchModel();
        writelock(wkb);
        boolean commit = false;
        try {
            WorkbenchProjDesc proj = getWorkbenchProjectDescription(project);
            Resource projRes = wkb.getResource(proj.getURI());
            if (wkb.contains(projRes, p)) {
                throw new WorkbenchPluginException("Project already has that property: " + p);
            }
            projRes.addProperty(p, value);
            commit = true;

        } catch (DepoException e) {
            throw new WorkbenchPluginException("Query error", e);
        } finally {
            if (commit) {
                unlockwrite(wkb);
            } else {
                unwrite(wkb);
            }

        }
    }

    public void removeProjectProperty(String project, Property p) throws WorkbenchPluginException {
        Model wkb = getWorkBenchModel();
        writelock(wkb);
        boolean commit = false;
        try {
            WorkbenchProjDesc proj = getWorkbenchProjectDescription(project);
            Resource projRes = wkb.getResource(proj.getURI());
            if (wkb.contains(projRes, p)) {
                wkb.remove(wkb.getProperty(projRes, p));
                commit = true;
            }

        } catch (DepoException e) {
            throw new WorkbenchPluginException("Query error", e);
        } finally {
            if (commit) {
                unlockwrite(wkb);
            } else {
                unwrite(wkb);
            }

        }
    }


    public static boolean archiveAllHistory(){
//        return Boolean.getBoolean(PropertyFacility.instance().get("options.archiveAllHistory"));
        return true;
    }
    /**
     * Configure a map strategy instance with access to the knowledgeMap
     *
     * @param project project name
     * @param dct     context
     * @param strat   the map strategy
     *
     * @throws DepoException if there is an error getting the knowledgeMap
     */
    public void configureMapStrategy(String project, DeltaContext dct, MapStrategy strat) throws DepoException {
        ExtKnowledgeMapFactory.configureMapStrategy(project, dct, strat);
    }

    public void configureMapStrategy(ExtMap extMap, MapStrategy strat) throws DepoException {
        ExtKnowledgeMapFactory.configureMapStrategy(extMap, strat);
    }

    /**
     * Return a project definition
     *
     * @param project name of the project
     * @param dct     context change information
     *
     * @return knowledgemap
     *
     * @throws DepoException if the project does not exist
     */
    public static ExtMap getProject(String project, DeltaContext dct) throws DepoException {
        ExtMap kMap = null;
        long time = System.currentTimeMillis();
        ExtKnowledgeMapFactory factory = ExtKnowledgeMapFactory.getInstance();
        kMap = factory.getMap(project, dct);
        long done = System.currentTimeMillis();
        //logger.debug("getProject: "+(done-time)+"ms");
        return kMap;
    }

    /**
     * Return the QueryEngine for the appropriate project.
     * @param project
     * @return
     * @throws DepoException
     */
    public static QueryEngine getProjectQueryEngine(String project) throws DepoException{
        WorkbenchProjDesc p = getWorkbenchProjectDescription(project);
        synchronized (queryTable){
            if(queryTable.containsKey(project)){
                return (QueryEngine) queryTable.get(project);

            }

            String typemodel = p.getTypeModel();
            String objmodel = p.getObjectModel();
            Model types = getModel(typemodel);
            Model objs = getModel(objmodel);
            return new QueryEngineImpl(types, objs);
        }
    }

    /**
     * Perform initialization of the app.
     */
    public synchronized static void init(){
        if(!inited){
            //do application initialization


            checkProjectUpgrades();


            inited = true;
        }
    }
    /**
     * comparator for sorting changesets by their version number
     */
    private static Comparator changeSetVersionComparator = new Comparator() {
        public int compare(Object o, Object o1) {
            return new Float(((Resource) o).getRequiredProperty(KM.change_version_number).getFloat())
                .compareTo(new Float(((Resource) o1).getRequiredProperty(KM.change_version_number).getFloat()));
        }
    };

    /**
     * Performs all outstanding upgrades to projects.
     */
    private static void checkProjectUpgrades() {
        //load the upgrade model
        Model upgrades = loadUpgradeModel();
        if(null==upgrades){

            return;
        }
        Resource bundle = null;
        //the bundle should be the singleton instance
        if(upgrades.contains(KM.ProjectUpgradeBundleInst,null)){
            bundle = upgrades.getResource(KM.ProjectUpgradeBundleInst.getURI());
        }else if(upgrades.contains(null,RDF.type,KM.ProjectUpgradeBundle)){
            //allow for an anonymous instance
            StmtIterator stmi = upgrades.listStatements(null, RDF.type, KM.ProjectUpgradeBundle);
            while(stmi.hasNext()){
                Statement next = stmi.nextStatement();
                Resource subj = next.getSubject();
                if(subj.hasProperty(KM.change_sets)){
                    bundle=subj;
                    break;
                }
            }
            stmi.close();
        }
        if(null==bundle){
            logger.error("Upgrade model was loaded, but no upgrade bundle was found.");

            return ;
        }

        //bundle is the ProjectUpgradeBundle
        float lowestPatchNumber=-1f;

        /** Map(name -> Float) */
        HashMap projectPatchVersions=new HashMap();

        /** Map(name -> Collection(Resource)) */
        HashMap projectPatches = new HashMap();
        try {
            if(bundle.hasProperty(KM.change_sets)){
                //get the list of project descriptors.  iterate through them to determine
                //the lowest patch version number.  then iterate through the change sets
                // to determine which changes need to be applied to the projects.

                Map projects = getWorkbenchProjectDescriptionsMap();
                for(Iterator i = projects.values().iterator();i.hasNext();){
                    WorkbenchProjDesc desc = (WorkbenchProjDesc) i.next();
                    if(desc.getPatchVersion() < lowestPatchNumber || lowestPatchNumber<0.0){
                        lowestPatchNumber = desc.getPatchVersion();
                    }
                    projectPatchVersions.put(desc.getName(), new Float(desc.getPatchVersion()));
                }
                logger.debug("lowest patch version found is " + lowestPatchNumber);


                //iterate through the change sets
                Seq seq = bundle.getRequiredProperty(KM.change_sets).getSeq();
                for(NodeIterator i = seq.iterator();i.hasNext();){
                    RDFNode node = i.nextNode();
                    if(node.canAs(Resource.class)){
                        Resource changeset = (Resource) node.as(Resource.class);
                        //if it is valid
                        if(changeset.hasProperty(KM.changes) && changeset.hasProperty(KM.change_version_number)){
                            float vers = changeset.getRequiredProperty(KM.change_version_number).getFloat();
                            if(vers <= lowestPatchNumber){
                                //can stop loop
                                break;
                            }
                            //iterate through the projects
                            for (Iterator j = projectPatchVersions.keySet().iterator(); j.hasNext();) {
                                String proj = (String) j.next();
                                Float pvers = (Float) projectPatchVersions.get(proj);
                                if(pvers.floatValue()<vers){
                                    //if the project needs the change, then add this change set
                                    //to the list for the project
                                    if(null==projectPatches.get(proj)){
                                        //use a TreeSet sorting on the changeSet version number
                                        projectPatches.put(proj, new TreeSet(changeSetVersionComparator));
                                    }
                                    Collection patches = (Collection) projectPatches.get(proj);

                                    patches.add(changeset);
                                }
                            }

                        }
                    }
                }

                if(projectPatches.size()>0){
                    //iterate through the projects, and apply the change sets
                    for (Iterator i = projectPatches.keySet().iterator(); i.hasNext();) {
                        String project = (String) i.next();
                        logger.info("Applying upgrade patches to project " + project);
                        Collection patches = (Collection) projectPatches.get(project);
                        float newvers = ((Float) projectPatchVersions.get(project)).floatValue();
                        for (Iterator j = patches.iterator(); j.hasNext();) {
                            Resource changeset = (Resource) j.next();
                            float vers = changeset.getRequiredProperty(KM.change_version_number).getFloat();
                            try {
                                applyChangeSetToProject((WorkbenchProjDesc) projects.get(project),
                                                        changeset,
                                                        upgrades);
                                newvers = vers;
                                updateWorkbenchProjectPatchVersion(project, newvers);
                                logger.info("Successfully Updated project " + project + " to version [v" + newvers
                                            + "]");
                            } catch (ProjectUpgradeException e) {
                                logger.error(
                                    "Failed to upgrade project " + project + " to version [v" + vers + "]", e);
                                break;
                            }

                        }
                        logger.info("Completed upgrade patches for project " + project);

                    }
                }else{
                    logger.info("Found no project upgrades to perform.");
                }

            }
        } catch (DepoException e) {
            logger.error("DepoException thrown during init: " + e.getMessage(), e);
        }
    }

    /**
     * Performs upgrades on a single project if needed.
     * @param project
     */
    private synchronized static void checkProjectUpgrade(String project){
        //load the upgrade model
        Model upgrades = loadUpgradeModel();
        if (null == upgrades) {

            return;
        }
        Resource bundle = null;
        //the bundle should be the singleton instance
        if (upgrades.contains(KM.ProjectUpgradeBundleInst, null)) {
            bundle = upgrades.getResource(KM.ProjectUpgradeBundleInst.getURI());
        } else if (upgrades.contains(null, RDF.type, KM.ProjectUpgradeBundle)) {
            //allow for an anonymous instance
            StmtIterator stmi = upgrades.listStatements(null, RDF.type, KM.ProjectUpgradeBundle);
            while (stmi.hasNext()) {
                Statement next = stmi.nextStatement();
                Resource subj = next.getSubject();
                if (subj.hasProperty(KM.change_sets)) {
                    bundle = subj;
                    break;
                }
            }
            stmi.close();
        }
        if (null == bundle) {
            logger.error("Upgrade model was loaded, but no upgrade bundle was found.");
            return;
        }
        try {
            if (bundle.hasProperty(KM.change_sets)) {
                //get the list of project descriptors.  iterate through them to determine
                //the lowest patch version number.  then iterate through the change sets
                // to determine which changes need to be applied to the projects.

                WorkbenchProjDesc projectDesc = getWorkbenchProjectDescription(project);
                logger.debug("Project " + project + " has patch version: [v" + projectDesc.getPatchVersion() + "]");


                //iterate through the change sets
                TreeSet projectPatches = new TreeSet(changeSetVersionComparator);
                Seq seq = bundle.getRequiredProperty(KM.change_sets).getSeq();
                for (NodeIterator i = seq.iterator(); i.hasNext();) {
                    RDFNode node = i.nextNode();
                    if (node.canAs(Resource.class)) {
                        Resource changeset = (Resource) node.as(Resource.class);
                        //if it is valid
                        if (changeset.hasProperty(KM.changes) && changeset.hasProperty(KM.change_version_number)) {
                            float vers = changeset.getRequiredProperty(KM.change_version_number).getFloat();
                            if (vers <= projectDesc.getPatchVersion()) {
                                //can stop loop
                                break;
                            }
                            //iterate through the projects
                            if (projectDesc.getPatchVersion() < vers) {
                                //if the project needs the change, then add this change set
                                //to the list for the project

                                projectPatches.add(changeset);
                            }


                        }
                    }
                }

                if (projectPatches.size() > 0) {
                    //iterate through the projects, and apply the change sets
                    logger.info("Applying upgrade patches to project " + project);
                    float newvers = projectDesc.getPatchVersion();
                    for (Iterator j = projectPatches.iterator(); j.hasNext();) {
                        Resource changeset = (Resource) j.next();
                        float vers = changeset.getRequiredProperty(KM.change_version_number).getFloat();
                        try {
                            applyChangeSetToProject(projectDesc,
                                                    changeset,
                                                    upgrades);
                            newvers = vers;
                            updateWorkbenchProjectPatchVersion(project, newvers);
                            logger.info("Successfully Updated project " + project + " to version [v" + newvers
                                        + "]");
                        } catch (ProjectUpgradeException e) {
                            logger.error("Failed to upgrade project " + project + " to version [v" + vers + "]", e);
                            break;
                        }

                    }
                    logger.info("Completed upgrade patches for project " + project);


                } else {
                    logger.info("Found no project upgrades to perform.");
                }

            }
        } catch (DepoException e) {
            logger.error("DepoException thrown during init: " + e.getMessage(), e);
        }
    }
    /**
     * Apply all changes in the given changeset to the project.
     * @param project the workbench project
     * @param changeset the resource for the changeset to be applied
     * @param bundle the upgrades model that contains all changes
     * @throws ProjectUpgradeException
     */
    private static void applyChangeSetToProject(WorkbenchProjDesc project, Resource changeset, Model bundle)
        throws ProjectUpgradeException {
        final float changeSetVers = changeset.getRequiredProperty(KM.change_version_number).getFloat();
        final String changeSetAuthor = changeset.getRequiredProperty(KM.change_creator).getString();
        final Date changeSetDate = ((XSDDateTime) changeset.getRequiredProperty(KM.change_version_date)
            .getLiteral()
            .getValue()).asCalendar()
            .getTime();
        final String changeSetComment = changeset.getRequiredProperty(RDFS.comment).getString();
        logger.info("Applying ChangeSet to Project " + project.getName() + ": [v" + changeSetVers + "]:"
                    + changeSetAuthor
                    + ":"
                    + changeSetDate
                    + ":"
                    + changeSetComment);

        //go through the list of changes
        Seq seq = changeset.getRequiredProperty(KM.changes).getSeq();
        for (NodeIterator i = seq.iterator(); i.hasNext();) {
            RDFNode node = i.nextNode();
            if (node.canAs(Resource.class)) {
                Resource change = (Resource) node.as(Resource.class);
                if (change.hasProperty(RDF.type, KM.ProjectUpgradeChange)) {
                    //get the Change's properties
                    String op = change.getRequiredProperty(KM.change_operation).getString();
                    String target = change.getRequiredProperty(KM.change_target_model).getString();
                    Resource targetRes = null;
                    if (change.hasProperty(KM.change_resource)) {
                        targetRes = change.getRequiredProperty(KM.change_resource).getResource();
                    }

                    Model tempModel = null;
                    //load reified change model if present
                    if (change.hasProperty(KM.change_model)) {
                        tempModel = ModelFactory.createDefaultModel();
                        Bag modelBag = change.getRequiredProperty(KM.change_model).getBag();

                        for (NodeIterator j = modelBag.iterator(); j.hasNext();) {
                            RDFNode rdfNode = j.nextNode();
                            if (rdfNode.canAs(ReifiedStatement.class)) {
                                ReifiedStatement reif = (ReifiedStatement) rdfNode.as(ReifiedStatement.class);
                                tempModel.add(reif.getStatement());
                            }

                        }
                    }
                    try {
                        applyChangeToProjectModel(project, target, op, targetRes, tempModel, changeset);
                    } catch (ProjectUpgradeException e) {
                        throw new ProjectUpgradeException("Failed to apply change version [v" + changeSetVers + "] to project "
                                                          + project.getName(), e);
                    }
                }
            }
        }
    }

    private static HashSet orderTypesCache = new HashSet();

    /**
     * Returns true if the URI is one of the Order types.
     * @param URI
     * @return
     */
    public static boolean isOrderType(String URI) {
        synchronized(orderTypesCache){
            if(orderTypesCache.size()<1){
                Model schema=getSchemaModel();
                for(NodeIterator ni=schema.listObjectsOfProperty(Types.order);ni.hasNext();){
                    RDFNode node=ni.nextNode();
                    if(node.isResource()) {
                        Resource order = (Resource) node.as(Resource.class);
                        if(!node.isAnon()) {
                            orderTypesCache.add(order.getURI());
                        }
                    }
                }
            }
        }

        return orderTypesCache.contains(URI);
    }

    private static class ProjectUpgradeException extends Exception{
        public ProjectUpgradeException() {
        }

        public ProjectUpgradeException(String s) {
            super(s);
        }

        public ProjectUpgradeException(String s, Throwable throwable) {
            super(s, throwable);
        }

        public ProjectUpgradeException(Throwable throwable) {
            super(throwable);
        }
    }

    /**
     * Applies the change specified to the appropriate model for the project.
     * @param project the workbench project
     * @param targetName the target model name
     * @param op the change operation.
     * @param changeRes the resource targetted for change
     * @param inputModel the input model for the change
     * @param changeset the ChangeSet resource, parent of the Change being performed
     * @throws ProjectUpgradeException
     */
    private static void applyChangeToProjectModel(final WorkbenchProjDesc project,
                                                  final String targetName,
                                                  final String op,
                                                  final Resource changeRes,
                                                  final Model inputModel,
                                                  final Resource changeset)

        throws ProjectUpgradeException {
        //find the correct target model
        Model target = null;
        if (UpgradeConstants.MODEL_TARGET_TYPES.equals(targetName)) {
            target = Workbench.getModel(project.getTypeModel());
        } else if (UpgradeConstants.MODEL_TARGET_OBJECTS.equals(targetName)) {
            target = Workbench.getModel(project.getObjectModel());
        } else if (UpgradeConstants.MODEL_TARGET_MAP.equals(targetName)) {
            target = Workbench.getModel(project.getMapModel());
        } else if (UpgradeConstants.MODEL_TARGET_XFORMS.equals(targetName)) {
            target = Workbench.getModel(project.getXformModel());
        } else {
            //assume that the target model is a plugin model
            try {
                WorkbenchModelPlugin plugin = Workbench.getPlugin(targetName);
                if (null != plugin) {
                    target = plugin.getPluginModel(project.getName());
                } else {
                    throw new ProjectUpgradeException("target model name was not a builtin model or plugin model: "
                                                      + targetName);
                }
            } catch (WorkbenchPluginException e) {
                throw new ProjectUpgradeException("error getting plugin:" + targetName);
            }
        }

        //now perform the appropriate operation on the model, given the input parameters

        if (UpgradeConstants.OP_INSERTTYPE.equals(op) || UpgradeConstants.OP_INSERTTYPEINE.equals(op)) {
            //insertType operation inserts the Class found in the input model
            //into the Types model, and then treats it as a new class for versioning

            //insertTypeINE (if not exists) does not insert the type if it already exists.
            boolean doExistCheck = UpgradeConstants.OP_INSERTTYPEINE.equals(op);
            if (null == changeRes) {
                throw new ProjectUpgradeException(op + " operation invalid: no resource specified");
            }
            if (null == inputModel) {
                throw new ProjectUpgradeException(op + " operation invalid: no model statements specified");
            }
            try {
                String comment = changeset.getProperty(RDFS.comment).getString();
                float vers = changeset.getProperty(KM.change_version_number).getFloat();
                ExtMap proj = getProject(project.getName(),
                                         Utility.deltaContext("system",
                                                              "System model upgrade [" + vers + "]: " + comment));
                boolean doInsert=true;
                if(doExistCheck){
                    if(proj.clsExists(changeRes.getURI())){
                        doInsert=false;
                    }
                }
                if(doInsert){
                    proj.insertType(inputModel, changeRes.getURI());
                }
            } catch (DepoException e) {
                throw new ProjectUpgradeException("Could not perform " + op + " operation: " + e.getMessage(), e);
            }

        } else if (UpgradeConstants.OP_LOCKTYPE.equals(op) || UpgradeConstants.OP_UNLOCKTYPE.equals(op)) {
            boolean dolock = UpgradeConstants.OP_LOCKTYPE.equals(op);
            //lockType sets the version history lock to true for the given type.
            //unlockType sets the version history lock to false
            if (null == changeRes) {
                throw new ProjectUpgradeException(op + " operation invalid: no resource specified");
            }
            try {
                String comment = changeset.getProperty(RDFS.comment).getString();
                float vers = changeset.getProperty(KM.change_version_number).getFloat();
                ExtMap proj = getProject(project.getName(),
                                         Utility.deltaContext("system",
                                                              "System model upgrade [" + vers + "]: " + comment));
                if (!proj.clsExists(changeRes.getURI())) {
                    throw new ProjectUpgradeException(
                        "Could not perform " + op + ": no such type: " + changeRes.getURI());
                }
                Cls cls = proj.getCls(changeRes.getURI());
                if((dolock && !proj.isVersionHistoryLocked(cls)) || (!dolock && proj.isVersionHistoryLocked(cls))){
                    proj.setVersionHistoryLocked(cls, dolock);
                }

            } catch (DepoException e) {
                throw new ProjectUpgradeException("Could not perform " + op + " operation: " + e.getMessage(), e);
            }
        } else if(UpgradeConstants.OP_CHANGE_ORDER.equals(op)){
            //change the order of the input types to a certain other type
            if (null == changeRes) {
                throw new ProjectUpgradeException(op + " operation invalid: no resource specified");
            }
            if (null == inputModel) {
                throw new ProjectUpgradeException(op + " operation invalid: no model statements specified");
            }
            try {
                String comment = changeset.getProperty(RDFS.comment).getString();
                float vers = changeset.getProperty(KM.change_version_number).getFloat();
                ExtMap proj = getProject(project.getName(),
                                         Utility.deltaContext("system",
                                                              "System model upgrade [" + vers + "]: " + comment));

                ClsMapRef ordref = Utility.clsMapRef(changeRes.getLocalName(), changeRes.getURI());
                for(ResIterator rei = inputModel.listSubjectsWithProperty(RDF.type, RDFS.Class);rei.hasNext();){
                    Resource intype = rei.nextResource();

                    proj.changeClsOrder(Utility.clsRef(intype.getLocalName()), ordref);

                }

            } catch (DepoException e) {
                throw new ProjectUpgradeException("Could not perform " + op + " operation: " + e.getMessage(), e);
            }
        } else  if(UpgradeConstants.OP_ADDSTATEMENTS.equals(op) || UpgradeConstants.OP_REMOVESTATEMENTS.equals(op)){
            //addStatements or removeStatements to the target model

            if (null == inputModel) {
                throw new ProjectUpgradeException(op + " operation invalid: no model statements specified");
            }
            boolean doAdd = UpgradeConstants.OP_ADDSTATEMENTS.equals(op);
            Workbench.writelock(target);
            boolean commit = false;
            try {
                if (doAdd) {
                    target.add(inputModel);
                } else  {
                    target.remove(inputModel);
                }
                commit = true;
            } finally {
                Workbench.unlockwrite(target, commit);
            }
        }else if(UpgradeConstants.OP_CONVERT_TO_SEPARATE_HISTORY.equals(op)){
            //TODO: implement forced archive for models
        }else{
            throw new ProjectUpgradeException("Unknown upgrade operation: " + op
                                              + ", make sure that the codebase has been updated to the lastest version.");
        }
    }


    /**
     * Create a new Project.  The project will not be available until {@link #finishedProjectInitialization(String)} is
     * called, allowing the project to be initialized after the models are created.  You MUST call {@link #finishedProjectInitialization(String)}
     * after doing the initialization to complete the process.
     *
     * @param project     name of the project
     * @param groupName   name of the organizational group
     * @param description description of the project
     *
     * @return knowledgemap the ExtMap
     *
     * @throws DepoException if the name is invalid
     */
    public static synchronized ExtMap createProject(String project, String groupName, String description, DeltaContext dct)
        throws DepoException {
        ExtMap kMap = null;
        if(projectExists(project) || wbProjCreationSet.contains(project) || wbProjRemovalSet.contains(project)){
            throw new DepoException("Cannot create project: "+project+", it already exists or is currently being created or removed.");
        }
        beginProjectInitialization(project);
        ExtKnowledgeMapFactory factory = ExtKnowledgeMapFactory.getInstance();
        kMap = factory.createMap(project, groupName, description, dct);
        for (Iterator i = projectPlugins.values().iterator(); i.hasNext();) {
            WorkbenchModelPlugin plug = (WorkbenchModelPlugin) i.next();
            try {
                plug.createdProject(project);
            } catch (WorkbenchPluginException e) {
                logger.error("Error calling createdProject for some plugin: " + e.getMessage(), e);
            }
        }
        ReportAgent.logProjectInfo(project, dct.getAuthor(), "Create Project", Constants.ActionType.CREATE, dct.getComment());
        return kMap;
    }

    /**
     * Called after {@link #createProject(String, String, String, DeltaContext)} is called, to indicate that initialization
     * has completed.  Allows the new project to be used.
     * @param project
     */
    public static synchronized void finishedProjectInitialization(String project){
        if(wbProjCreationSet.contains(project)) {
            wbProjCreationSet.remove(project);
            refreshProjectList();
        }
    }
    /**
     * Call this prior to importing or manually creating a new project to indicate that the named project is going to
     * be created.  Called
     * automatically by {@link #createProject(String, String, String, DeltaContext)}.
     * @param project
     */
    public static synchronized void beginProjectInitialization(String project){
        wbProjCreationSet.add(project);
        refreshProjectList();
    }

    /**
     * Create a new Project
     *
     * @param project     name of the project
     * @param groupName   name of the organizational group
     * @param description description of the project
     *
     * @return knowledgemap the ExtMap
     *
     * @throws DepoException if the name is invalid
     */
    public static ExtMap copyProject(String origProject, String project, String groupName, String description, DeltaContext dct,
                                     boolean onlyTypesCopy)
        throws DepoException {
        ExtMap kMap = createProject(project, groupName, description, dct);
        ExtMap oMap = getProject(origProject, dct);

        for (Iterator i = projectPlugins.values().iterator(); i.hasNext();) {
            WorkbenchModelPlugin plug = (WorkbenchModelPlugin) i.next();
            try {
                plug.willCopyProject(oMap, kMap);
            } catch (WorkbenchPluginException e) {
                logger.error("Error calling copiedProject for some plugin: " + e.getMessage(), e);
            }
        }

        readlock(oMap.getModelFinder().getMapModel());
        readlock(oMap.getModelFinder().getTypesModel());
        readlock(oMap.getModelFinder().getObjectsModel());
        readlock(oMap.getModelFinder().getXformsModel());
        writelock(kMap.getModelFinder().getMapModel());
        boolean commit = false;
        try {
            Model tMod = oMap.getModelFinder().getTypesModel();
            kMap.importTypes(oMap.getModelFinder().getTypesModel(), true);
            if (!onlyTypesCopy) {
                kMap.importObjects(oMap.getModelFinder().getObjectsModel(), true);
                //kMap.importXforms(oMap.getModelFinder().getXformsModel(), true); //TODO: implement this
            }
            if (DAVFacility.instance().hasStoredCollection(DAVFacility.templateUri(origProject))) {
                logger.debug("Calling dav copy: " + DAVFacility.templateUri(origProject)
                             + " to /" + project + "/templates");
                if (!DAVFacility.instance().copyStoredCollection(DAVFacility.templateUri(origProject),
                                                                 DAVFacility.templatePath(project), //this is the server-relative PATH, not uri.
                                                                 true)) {
                    throw new DepoException(DepoErrorCodes.PROJECT_COPY_ERROR,
                                            "Failed to copy the DAV collection for the new project");
                }
                logger.debug("RECURSIVELY COPYING: " + DAVFacility.templateUri(origProject) + " TO: " + DAVFacility.templatePath(project));
                DAVFacility.instance().recursiveCopy(DAVFacility.templateUri(origProject), DAVFacility.templatePath(project));
            }
            if (DAVFacility.instance().hasStoredCollection(DAVFacility.moduleUri(origProject))) {
                logger.debug("Calling dav copy: " + DAVFacility.moduleUri(origProject)
                             + " to /" + project + "/modules");
                // copy the stored collection (just down to the directory, no files)
                if (!DAVFacility.instance().copyStoredCollection(DAVFacility.moduleUri(origProject),
                                                                 DAVFacility.modulePath(project), //this is the server-relative PATH, not uri.
                                                                 true)) {
                    throw new DepoException(DepoErrorCodes.PROJECT_COPY_ERROR,
                                            "Failed to copy the DAV collection for the new project");
                }
                logger.debug("RECURSIVELY COPYING: " + DAVFacility.moduleUri(origProject) + " TO: " + DAVFacility.modulePath(project));
                DAVFacility.instance().recursiveCopy(DAVFacility.moduleUri(origProject), DAVFacility.modulePath(project));
            }
            commit = true;
        } finally {
            if (commit) {
                unlockwrite(kMap.getModelFinder().getMapModel());
            } else {
                unwrite(kMap.getModelFinder().getMapModel());
            }
            unlockread(oMap.getModelFinder().getXformsModel());
            unlockread(oMap.getModelFinder().getObjectsModel());
            unlockread(oMap.getModelFinder().getTypesModel());
            unlockread(oMap.getModelFinder().getMapModel());
        }

        for (Iterator i = projectPlugins.values().iterator(); i.hasNext();) {
            WorkbenchModelPlugin plug = (WorkbenchModelPlugin) i.next();
            try {
                plug.copiedProject(oMap, kMap);
            } catch (WorkbenchPluginException e) {
                logger.error("Error calling copiedProject for some plugin: " + e.getMessage(), e);
            }
        }
        finishedProjectInitialization(project);
        return kMap;
    }


    /**
     * Call this method prior to performing backup/removal of a project.  Hides the project name
     * from the list of available projects, although it is still available.
     * @param project
     */
    public static synchronized void prepareToRemoveProject(String project){
        wbProjRemovalSet.add(project);
        refreshProjectList();
    }

    /**
     * remove a project
     *
     * @param project name of the project
     *
     * @throws DepoException if the project doesn't exist
     */
    public static void removeProject(String project, String author) throws DepoException {
        wbProjRemovalSet.add(project);
        getWorkbenchProjectDescriptionsMap().remove(project);
        ExtKnowledgeMapFactory.removeMap(project);

        try {
            for (Iterator i = projectPlugins.values().iterator(); i.hasNext() ;) {
                WorkbenchModelPlugin plug = (WorkbenchModelPlugin) i.next();
                plug.removedProject(project);
            }
        } catch (WorkbenchPluginException e) {
            logger.error("Error calling removedProject for some plugin: " + e.getMessage(), e);
        }
        projDescTable.remove(project);
        queryTable.remove(project);
        wbProjRemovalSet.remove(project);
        ReportAgent.logProjectInfo(project, author, "Delete Project", Constants.ActionType.DELETE, "Project removed");
    }

    /**
     * Invalidates cached items which may be referencing invalid data.
     * @param map
     */
    public static void touch(ExtMap map){
        synchronized (queryTable){
            queryTable.remove(map.getProject().getName());
        }
    }

    /**
     * Obtain a read lock on the model
     *
     * @param m the model
     */
    public static void readlock(Model m) {
        lockingStrategy.readlock(m);
    }

    public static void readlock(Model m, String name) {
        lockingStrategy.readlock(m);
        if (null != name && logger.isDebugEnabled()) {
            logger.debug("readlock called on model " + name);
        }
    }

    /**
     * Obtain a write lock on the model. Begin a transaction if supported.
     *
     * @param m the model
     */
    public static void writelock(Model m) {
        lockingStrategy.writelock(m);
    }

    public static void writelock(Model m, String name) {
        lockingStrategy.writelock(m);
        if(null!=name && logger.isDebugEnabled()){
            logger.debug("writelock called on model " + name);
        }
    }

    /**
     * Release the read or write lock.  commit the transaction if supported.
     *
     * @param m
     */
    public static void unlockwrite(Model m) {
        lockingStrategy.unlockwrite(m);
    }

    public static void unlockwrite(Model m, String name) {
        lockingStrategy.unlockwrite(m);
        if (null != name && logger.isDebugEnabled()) {
            logger.debug("unlockwrite called on model " + name);
        }
    }


    /**
     * Release the read or write lock.  optionally commit the transaction if supported.
     *
     * @param m
     * @param commit if true, commit changes, otherwise just release lock
     */
    public static void unlockwrite(Model m, boolean commit) {
        lockingStrategy.unlockwrite(m,commit);
    }

    public static void unlockwrite(Model m, String name, boolean commit) {
        lockingStrategy.unlockwrite(m, commit);
        if (null != name && logger.isDebugEnabled()) {
            logger.debug("unlockwrite ("+commit+") called on model " + name);
        }
    }
    /**
     * Release the read or write lock.  commit the transaction if supported.
     *
     * @param m
     */
    public static void unlockread(Model m) {
        lockingStrategy.unlockread(m);
    }

    public static void unlockread(Model m, String name) {
        lockingStrategy.unlockread(m);
        if (null != name && logger.isDebugEnabled()) {
            logger.debug("unlockread called on model " + name);
        }
    }

    /**
     * Release the write lock.  Abort the transaction if supported.
     *
     * @param m
     */
    public static void unwrite(Model m) {
        lockingStrategy.unwrite(m);
    }

    public static void unwrite(Model m, String name) {
        lockingStrategy.unwrite(m);
        if (null != name && logger.isDebugEnabled()) {
            logger.debug("unwrite called on model " + name);
        }
    }


    /**
     * Retrieve a named model.
     *
     * @param name the name of the model
     *
     * @return the model, or null if none exists
     */
    public static Model getModel(String name) {
        synchronized (modelTable){
            if (modelTable.containsKey(name)) {
                //logger.debug("Return cached model: "+name);
                return (Model) modelTable.get(name);
            } else if (modelMaker.hasModel(name)) {
                Model m = modelMaker.openModel(name, true);
                logger.debug("Loaded model: " + name);
                return rememberModel(name, m);
            } else {
                logger.debug("Model not found: " + name);
                return null;
            }
        }
    }


    /**
     * A ModelProvider that uses a given model object.
     */
    public static class DefaultModelProvider implements ModelProvider{
        private Model model;
        public DefaultModelProvider(Model model){
            this.model=model;
        }
        public Model getModel(){
            return model;
        }
    }

    /**
     * A ModelProvider that calls Workbench.getOrCreateModel for a particular model name.
     */
    public static class GetOrCreateModelProvider implements ModelProvider{
        private String name;
        public GetOrCreateModelProvider(String name){
            this.name=name;
        }

        public Model getModel() {
            return Workbench.getOrCreateModel(name);
        }
    }

    /**
     * A ModelProvider that calls Workbench.getModel for a particular model name.
     */
    public static class GetModelProvider implements ModelProvider{
        private String name;
        public GetModelProvider(String name){
            this.name=name;
        }

        public Model getModel() {
            return Workbench.getModel(name);
        }
    }
    
    /**
     * Retrieve a named model, or create it if it doesn't exist.
     *
     * @param name the name of the model
     *
     * @return the model
     */
    public static Model getOrCreateModel(String name) {
        synchronized (modelTable) {
            if (modelTable.containsKey(name)) {
                //logger.debug("Return cached model: "+name);
                Model m;

                m = (Model) modelTable.get(name);

                return m;
            } else if (modelMaker.hasModel(name)) {
                Model m = modelMaker.openModel(name, true);
                logger.debug("Loaded model: " + name);
                return rememberModel(name, m);
            } else {
                return Workbench.privateCreateModel(name);
            }
        }
    }

    /**
     * Remove a named model.
     *
     * @param name the model name
     */
    public static void removeModel(String name) {
        if (modelTable.containsKey(name)) {
            forgetModel(name);
        }
        if (modelMaker.hasModel(name)) {
            modelMaker.removeModel(name);
        }
    }

    /**
     * Return true if the named model exists.
     *
     * @param name the model name
     *
     * @return true if it exists
     */
    public static boolean hasModel(String name) {
        return modelMaker.hasModel(name);
    }

    private static Model rememberModel(String name, Model m) {
        synchronized (modelTable) {
            modelTable.put(name, m);
        }
        return m;
    }

    private static void forgetModel(String name) {
        synchronized (modelTable) {
            modelTable.remove(name);
        }
    }

    private static Model privateCreateModel(String name) {
        Model m = modelMaker.createModel(name, true);
        logger.debug("Created new model: " + name);
        return rememberModel(name, m);
    }

    /**
     * Synonym for {@link #getOrCreateModel(String)}
     * @param name
     * @return
     */
    public static Model createModel(String name) {
        return getOrCreateModel(name);
    }

    public static Model initializeObjectModel(Model m) {
        m.remove(m.listStatements());
        ExtKnowledgeMapFactory.getInstance().initializeObjectModel(m);
        return m;

    }

    public static Model initializeTypeModel(Model m, Model archive) {
        m.remove(m.listStatements());
        ExtKnowledgeMapFactory.getInstance().initializeTypeModel(m, archive);
        return m;

    }


    /**
     * @return the Workbench model
     */
    public static Model getWorkBenchModel() {
        Model workbenchModel;
        if (modelMaker.hasModel(MODEL_NAME_WORKBENCH)) {
            workbenchModel = getModel(MODEL_NAME_WORKBENCH);
        } else {
            //create a new workbench model...
            logger.error("Attempting to initialize new model: " + MODEL_NAME_WORKBENCH);
            workbenchModel = initWorkbenchModel();
        }
        return workbenchModel;
    }

    /**
     * Clean up a baseURI by removing trailing slash characters ('/').
     *
     * @param baseUri the base URI
     *
     * @return cleaned base URI
     */
    private static String cleanBaseUri(String baseUri) {
        String newBaseUri = baseUri;
        while (newBaseUri.endsWith("/")) {
            newBaseUri = newBaseUri.substring(0, newBaseUri.length() - 1);
        }
        return newBaseUri;
    }

    /**
     * Initialize the Workbench model.
     *
     * @return the Workbench model
     */
    private static Model initWorkbenchModel() {
        Model m = createModel(MODEL_NAME_WORKBENCH);
        writelock(m);
        {
            Resource wkbnch = m.createResource(KM.WorkbenchInst.getURI(), KM.Workbench);
            String baseUri = cleanBaseUri(DepoConstants.CLIENT_NAMESPACE);
            m.add(wkbnch, KM.workbench_base_ns, baseUri);
        }
        unlockwrite(m);
        return m;
    }

    /**
     * @return the template Schema model
     */
    public synchronized static Model getSchemaModel() {
        return loadSchemaModel();
    }

    /**
     * Attempts to load the schema model from a file named "schema.rdfs" on the classpath. throws a runtime exception if
     * it is not found or unsuccessful or empty.
     */
    private synchronized static Model loadSchemaModel() {
        java.net.URL mod = Workbench.class.getClassLoader().getResource(RESOURCE_SCHEMA_FILE);
        if (null == mod) {
            logger.fatal("Unable to load required model: " + RESOURCE_SCHEMA_FILE);
            throw new RuntimeException("Unable to load required model: " + RESOURCE_SCHEMA_FILE);
        }

        Model m = ModelFactory.createDefaultModel();
        m.read(mod.toExternalForm(), "RDF/XML");
        if (m.size() == 0) {
            throw new RuntimeException("Loaded schema was empty: " +
                                       RESOURCE_SCHEMA_FILE);
        }
        return m;
    }

    /**
     * Attempts to load the updated model from a file named "upgrade.rdf" on the classpath.
     * @return the loaded model, or null if it is not found
     */
    private synchronized static Model loadUpgradeModel() {
        java.net.URL mod = Workbench.class.getClassLoader().getResource(RESOURCE_UPGRADE_FILE);
        if (null == mod) {
            logger.warn("Unable to load model, not found: " + RESOURCE_UPGRADE_FILE);
            return null;
        }

        Model m = ModelFactory.createDefaultModel();
        m.read(mod.toExternalForm(), "RDF/XML");

        return m;
    }


    /**
     * return a serialized rep of the model in the given language.
     *
     * @param m        the model
     * @param language the language (RDF/XML, N3, NTRIPLE, RDF/XML-ABBREV, ...)
     *
     * @return String serialization
     */
    private static String serializeModel(Model m, String language) {
        StringWriter swr = new StringWriter();
        m.write(swr, null, language);
        return swr.toString();
    }

    /**
     * output a serialized rep of the model in the given language.
     *
     * @param m        the model
     * @param language the language (RDF/XML, N3, NTRIPLE, RDF/XML-ABBREV, ...)
     * @param out      and OutputStream to write the serialization to
     */
    private static void serializeModel(Model m, String language, OutputStream out) {
        m.write(out, language);
    }

    /**
     * Return a serialization of the Objects from a given project
     *
     * @param project  the project name
     * @param language the RDF language to export
     *
     * @return a String serialization
     */
    public static String exportObjects(String project, String language) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        Model t = getModel(desc.getTypeModel());
        readlock(t);
        Model o = getModel(desc.getObjectModel());
        readlock(o);
        try {
            Model output = ModelFactory.createDefaultModel();
            output.setNsPrefixes(t.getNsPrefixMap());
            output = exportElements(o, output);
            return serializeModel(output, language);
        } finally {
            unlockread(o);
            unlockread(t);
        }
    }

    /**
     * Write a serialization of the Objects from a given project to an outputstream.
     *
     * @param project  the project name
     * @param language the RDF language to export
     * @param out      an OutputStream to write the serialization to
     */
    public static void exportObjects(String project, String language, OutputStream out) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        Model t = getModel(desc.getTypeModel());
        readlock(t);
        Model o = getModel(desc.getObjectModel());
        readlock(o);
        try {
            Model output = ModelFactory.createDefaultModel();
            output.setNsPrefixes(t.getNsPrefixMap());
            output = exportElements(o, output);
            serializeModel(output, language, out);
        } finally {
            unlockread(o);
            unlockread(t);
        }
    }

    /**
     * Return a serialization of the Types from a given project.
     *
     * @param project  the project name
     * @param language the RDF language to export
     *
     * @return the serialization
     */
    public static String exportTypes(String project, String language) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        Model t = getModel(desc.getTypeModel());
        readlock(t);
        try {
            Model output = ModelFactory.createDefaultModel();
            output.setNsPrefixes(t.getNsPrefixMap());
            output = exportElements(t, output);
            return serializeModel(output, language);
        } finally {
            unlockread(t);
        }
    }

    /**
     * Write a serialization of the Types from a given project to an outputstream.
     *
     * @param project  the project name
     * @param language the RDF language to export
     * @param out      an OutputStream to write the serialization to
     */
    public static void exportTypes(String project, String language, OutputStream out) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        Model t = getModel(desc.getTypeModel());
        readlock(t);
        try {
            Model output = ModelFactory.createDefaultModel();
            output.setNsPrefixes(t.getNsPrefixMap());
            output = exportElements(t, output);
            serializeModel(output, language, out);
        } finally {
            unlockread(t);
        }
    }

    /**
     * Return a serialization of the Objects and Types from a given.
     *
     * @param project  the project name
     * @param language the RDF language to export
     *
     * @return the serialization string
     */
    public static String exportObjectsTypes(String project, String language) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        Model t = getModel(desc.getTypeModel());
        readlock(t);
        Model o = getModel(desc.getObjectModel());
        readlock(o);
        try {
            Model output = ModelFactory.createDefaultModel();
            output.setNsPrefixes(t.getNsPrefixMap());
            output = exportElements(t, output);
            output = exportElements(o, output);
            return serializeModel(output, language);
        } finally {
            unlockread(o);
            unlockread(t);
        }
    }

    /**
     * Write a serialization of the Objects and Types from a given project to an outputstream.
     *
     * @param project  the project name
     * @param language the RDF language to export
     * @param out      an OutputStream to write the serialization to
     */
    public static void exportObjectsTypes(String project, String language, OutputStream out) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        Model t = getModel(desc.getTypeModel());
        readlock(t);
        Model o = getModel(desc.getObjectModel());
        readlock(o);
        try {
            Model output = ModelFactory.createDefaultModel();
            output.setNsPrefixes(t.getNsPrefixMap());
            output = exportElements(t, output);
            output = exportElements(o, output);
            serializeModel(output, language, out);
        } finally {
            unlockread(o);
            unlockread(t);
        }
    }

    /**
     * write only the map data from one model to the output model. i.e. do not include
     * http://www.opendepo.org/DepOnt/System# statements.
     */
    private static Model exportElements(Model input, Model output) {
        Selector s = safeSelector(null, null, (RDFNode) null);
        StmtIterator stmts = input.listStatements(s);
        output.add(stmts);
        return output;
    }

    /**
     * Return a Project with the details of the Project definition.
     *
     * @param project the project name
     *
     * @return Collection of {@link org.opendepo.depo.map.WorkbenchProjDesc} instances
     */
    public static Project getProjectDescription(String project) throws DepoException {
        synchronized (projDescTable) {
            if (projDescTable.containsKey(project)) {
                return (Project) projDescTable.get(project);
            }
        }

        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        return getProjectDescription(desc);
    }

    /**
     * Return a Project with the details of the Project definition.
     *
     * @param desc a WorkbenchProjDesc instance
     *
     * @return Collection of {@link org.opendepo.depo.map.WorkbenchProjDesc} instances
     */
    public static Project getProjectDescription(WorkbenchProjDesc desc) throws DepoException {
        String project = desc.getName();
        synchronized (projDescTable) {
            if (projDescTable.containsKey(project)) {
                return (Project) projDescTable.get(project);
            }
        }
        Model map = getModel(desc.getMapModel());
        Project p = null;
        readlock(map);
        try {
            String nsUri = getProjectBaseNamespaceURI(desc);
            Resource projRes = map.getResource(desc.getURI());
            Resource projRev = projRes.getRequiredProperty(KM.version_history).getResource().getRequiredProperty(KM.head_revision)
                .getResource();
            String author = map.getRequiredProperty(projRev, KM.revision_author).getString();
            Date date = ((XSDDateTime) projRev.getRequiredProperty(KM.revision_date).getLiteral().getValue()).asCalendar()
                .getTime();
            p = new ProjectImpl(project, nsUri, desc.getGroup(), desc.getDesc(), author, date, desc.getURI());
            projDescTable.put(project, p);
            return p;
        } finally {
            unlockread(map);
        }


    }

    /**
     * Return true if the project exists, or is being created or removed.
     * @param project name of the project
     * @return true if the project is defined
     * @throws DepoException
     */
    public static synchronized boolean isProjectDefined(String project) throws DepoException{
        return projectExists(project) || wbProjCreationSet.contains(project) || wbProjRemovalSet.contains(project);
    }

    /**
     * Return true if the project is being created or removed.
     * @param project name of the project
     * @return true if the project is being created or removed
     * @throws DepoException
     */
    public static synchronized boolean isProjectBeingCreatedOrRemoved(String project) throws DepoException{
        return wbProjCreationSet.contains(project) || wbProjRemovalSet.contains(project);
    }

    /**
     * @return true if the project exists
     */
    public static boolean projectExists(String name) throws DepoException {
        String[] names = getProjectNames();
        if (null == names || names.length == 0) {
            return false;
        }
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Return a list of Projects in the Workbench
     *
     * @return String[] of Project names
     */
    public static String[] getProjectNames() throws DepoException {
        Collection c = getProjectDescriptions();
        if (0 == c.size()) {
            return new String[]{};
        }
        Collection names = Mapper.map(new Mapper() {
            public Object map(Object o) {
                WorkbenchProjDesc desc = (WorkbenchProjDesc) o;
                return desc.getName();
            }
        }, c);
        TreeSet treeSet = new TreeSet(names);
        return (String[]) treeSet.toArray(new String[treeSet.size()]);
    }

    /**
     * Return a Collection of project names of Projects that are currently in the process
     * of being created.
     * @return list of project names
     */
    public static Collection getProjectNamesInCreation() {
        final ArrayList list = new ArrayList();
        list.addAll(wbProjCreationSet);
        return list;
    }

    ////////////////// URI methods ///////////////////////////

    /**
     * return the <b>base URI</b> for the Workbench.
     *
     * @return base URI
     */
    public static String getWorkBenchBaseURI() {
        if (wbBaseURI == null) {
            readlock(getWorkBenchModel());
            try {
                wbBaseURI = getWorkBenchModel().getProperty(KM.WorkbenchInst, KM.workbench_base_ns).getString();
            } finally {
                unlockread(getWorkBenchModel());
            }
        }
        return wbBaseURI;
    }

    /**
     * return the <b>base namespace URI</b> for a Project. Requires read or write lock on workbench model.
     *
     * @param project project name
     *
     * @return base namespace URI
     */
    public static String getProjectBaseNamespaceURI(String project) throws DepoException {
        return getProjectBaseNamespaceURI(getWorkbenchProjectDescription(project));
    }

    /**
     * return the <b>base namespace URI</b> for a Project. Requires read or write lock on workbench model.
     *
     * @param project project name
     *
     * @return base namespace URI
     */
    public static String getProjectBaseNamespaceURI(WorkbenchProjDesc proj) {
        Model map = getModel(proj.getMapModel());
        Resource projRes = map.getResource(proj.getURI());
        Statement stm = projRes.getProperty(KM.project_base_ns);
        String baseUri = proj.getBaseNamespaceURI();
        return getProjectBaseNamespaceURI(baseUri, proj.getName());
    }

    /**
     * return the <b>base namespace URI</b> for a Project.
     *
     * @param baseUri base URI
     * @param project project name
     *
     * @return base namespace URI
     */
    public static String getProjectBaseNamespaceURI(String baseUri, String project) {
        return baseUri + "/" + Workbench.APP_URI_SIGIL + "/" + project;
    }

    /**
     * return the base URI for the Map history model of a project Requires read or write lock on workbench model.
     *
     * @param project the project name
     *
     * @return the base URI for the Map history model
     */
    public static String getMapModelUriBase(String project) throws DepoException {
        String namespaceUri = getProjectBaseNamespaceURI(project);
        return namespaceUri + "/" + URI_PATH_MAP;
    }

    /**
     * return the base URI for the Map history model of a project
     *
     * @param namespaceUri project base namespace URI
     * @param project      the project name
     *
     * @return the base URI for the Map history model
     */
    public static String getMapModelUriBase(String namespaceUri, String project) {
        return namespaceUri + "/" + URI_PATH_MAP;
    }

    /**
     * return the base URI for the Map history model of a project
     *
     * @param proj a Project
     *
     * @return the base URI for the Map history model
     */
    public static String getMapModelUriBase(Project proj) {
        return proj.getNSUriString() + "/" + URI_PATH_MAP;
    }

    /**
     * return the base URI for the Objects model of a project Requires read or write lock on workbench model.
     *
     * @param project the project name
     *
     * @return the base URI for the Objects model
     */
    public static String getObjModelUriBase(String project) throws DepoException {
        String namespaceUri = getProjectBaseNamespaceURI(project);
        return namespaceUri + "/" + URI_PATH_OBJECTS;
    }

    /**
     * return the base URI for the Objects model of a project
     *
     * @param namespaceUri project base namespace URI
     * @param project      the project name
     *
     * @return the base URI for the Objects model
     */
    public static String getObjModelUriBase(String namespaceUri, String project) {
        return namespaceUri + "/" + URI_PATH_OBJECTS;
    }

    /**
     * return the base URI for the Objects model of a project
     *
     * @param proj a Project
     *
     * @return the base URI for the Objects model
     */
    public static String getObjModelUriBase(Project proj) {
        return proj.getNSUriString() + "/" + URI_PATH_OBJECTS;
    }

    /**
     * Generate a URI for a new Object instance in the project and model. NOTE:  Callers of this method MUST hold a
     * write-lock on the the model prior to calling this method.
     *
     * @param model  the Model for the new URI
     * @param prefix an optional prefix for the localname of the generated URI. If this parameter is null, "inst_" will
     *               be the prefix.
     * @param proj   the project
     *
     * @return the full URI for a new Object
     */
    public static String newObjectUri(Project proj, Model model, String prefix) {
        String baseObjUri = proj.getNSUriString() + "/" + Workbench.URI_PATH_OBJECTS;

        String base = baseObjUri + "#" + (null == prefix ? "inst_" : prefix);
        return getRevisionModelStrategy().generateUri(base, model);

    }

    /**
     * Generate a URI for a new Xform instance in the project and model. NOTE:  Callers of this method MUST hold a
     * write-lock on the the model prior to calling this method.
     *
     * @param model  the Model for the new URI
     * @param prefix an optional prefix for the localname of the generated URI. If this parameter is null, "inst_" will
     *               be the prefix.
     * @param proj   the project
     *
     * @return the full URI for a new Object
     */
    public static String newXformUri(Project proj, Model model, String prefix) {
        String baseObjUri = proj.getNSUriString() + "/" + Workbench.URI_PATH_XFORMS;
        String base = baseObjUri + "#" + (null == prefix ? "xfrm_" : prefix);
        return getRevisionModelStrategy().generateUri(base, model);
    }

    /**
     * @return the RevisionModelStrategy for handling versioning.
     */
    public synchronized static RevisionModelStrategy getRevisionModelStrategy() {
        if(null==revisionModel) {
            revisionModel = new RevisionModelStrategyImpl(DepoConstants.DELETED_VERS_HIST_OPTION,
                    DepoConstants.MODIFIED_VERS_HIST_OPTION);
        }
        return revisionModel;
    }


    /**
     * return the base URI for the Types model of a project Requires read or write lock on workbench model.
     *
     * @param project the project name
     *
     * @return the base URI for the Types model
     */
    public static String getTypesModelUriBase(String project) throws DepoException {
        String namespaceUri = getProjectBaseNamespaceURI(project);
        return namespaceUri + "/" + URI_PATH_TYPES;
    }

    /**
     * return the base URI for the Types model of a project
     *
     * @param namespaceUri project base namespace URI
     * @param project      the project name
     *
     * @return the base URI for the Types model
     */
    public static String getTypesModelUriBase(String namespaceUri, String project) {
        return namespaceUri + "/" + URI_PATH_TYPES;
    }

    /**
     * return the base URI for the Types model of a project
     *
     * @param proj a Project
     *
     * @return the base URI for the Types model
     */
    public static String getTypesModelUriBase(Project proj) {
        return proj.getNSUriString() + "/" + URI_PATH_TYPES;
    }

    /**
     * return a full URI for a Type with the given name in this project.
     *
     * @param proj a Project
     * @param name a Type name
     *
     * @return the base URI for the Types model
     */
    public static String getTypeUri(Project proj, String name) {
        String uri = getBuiltinTypeUri(name);
        if (null != uri) {
            return uri;
        }

        return proj.getNSUriString() + "/" + URI_PATH_TYPES + "#" + name;
    }

    /**
     * Returns the URI of a builtin type with the given name, if it exists.
     *
     * @param name name of the type
     *
     * @return URI of the type, or null if it is not the name of a builtin type
     */
    public static String getBuiltinTypeUri(String name) {
        String uri = Types.getURI() + name;
        if (isBuiltinType(uri)) {
            return uri;
        } else {
            return null;
        }
    }

    private static final Set builtinTypesCache = new HashSet();

    /**
     * return true if the URI is of a builtin type.
     *
     * @param URI the URI of the type
     *
     * @return true if it is builtin
     */
    public static boolean isBuiltinType(String URI) {
        synchronized (builtinTypesCache) {
            if (builtinTypesCache.size() == 0) {
                builtinTypesCache.add(Types.Resource.getURI());
                Model schema = getSchemaModel();
                //schema = ModelFactory.createRDFSModel(schema);

                //ResIterator ri = rdfsm.listSubjectsWithProperty(RDFS.subClassOf, Types.Resource);
                ResIterator ri = schema.listSubjectsWithProperty(RDF.type, RDFS.Class);
                while (ri.hasNext()) {
                    Resource r = (Resource) ri.next();
                    logger.debug("adding to builtin types cache: " + r.getURI());

                    builtinTypesCache.add(r.getURI());
                }

                //XXX: backwards compatibility hack, which should be removed when type URIs are looked up
                //XXX: based on the type name, not generated from the type name.
                builtinTypesCache.add(Types.NS + "DeploymentCommand");
                builtinTypesCache.add(Types.NS + "NodeCommand");
                builtinTypesCache.add(Types.NS + "NodegroupCommand");
                builtinTypesCache.add(Types.NS + "DepotMgrCommand");
                //XXX: end hack.
            }
        }
        return builtinTypesCache.contains(URI);
    }


    /**
     * return the base URI for the Xforms model of a project Requires read or write lock on workbench model.
     *
     * @param project the project name
     *
     * @return the base URI for the Xforms model
     */
    public static String getXformsModelUriBase(String project) throws DepoException {
        String namespaceUri = getProjectBaseNamespaceURI(project);
        return namespaceUri + "/" + URI_PATH_XFORMS;
    }

    /**
     * return the base URI for the Xforms model of a project
     *
     * @param namespaceUri project base namespace URI
     * @param project      the project name
     *
     * @return the base URI for the Xforms model
     */
    public static String getXformsModelUriBase(String namespaceUri, String project) {
        return namespaceUri + "/" + URI_PATH_XFORMS;
    }

    /**
     * return the base URI for the Xforms model of a project
     *
     * @param proj a Project
     *
     * @return the base URI for the Xforms model
     */
    public static String getXformsModelUriBase(Project proj) {
        return proj.getNSUriString() + "/" + URI_PATH_XFORMS;
    }

    //////////////////MISC methods//////////////////////

    /**
     * format a date as a string
     *
     * @param d a Date
     *
     * @return a formatted String
     */
    public static String formatDate(Date d) {
        synchronized (dFormat) {
            return dFormat.format(d);
        }
    }

    /**
     * parse a string as a date, or return null if unable to parse
     *
     * @param s a date String
     *
     * @return a parsed Date
     */
    public static Date parseDate(String s) {
        synchronized (dFormat) {
            try {
                return dFormat.parse(s);
            } catch (java.text.ParseException exc) {
                logger.warn("Couldn't parse date string: " + s);
                return null;
            }
        }
    }


    /**
     * Return true if this property is a Workbench system property. Statements with this property should be ignored by
     * others when modifying or reading the ontology.
     *
     * @param pred a Property
     *
     * @return true if the property is a system property.
     */
    public static boolean isSystemProperty(Property pred) {
        return ModelHelper.isSystemProperty(pred);
    }

    /**
     * Return true if this resource is a Workbench system resource. Statements with this resource should be ignored by
     * others when modifying or reading the ontology.
     *
     * @param res a Resource
     *
     * @return true if the resource is a system resource
     */
    public static boolean isSystemResource(Resource res) {
        return ModelHelper.isSystemResource(res);
    }

    /**
     * Returns a Selector which will ignore statements related to the revisioning and structure of the ontology.
     *
     * @param res  a Resource
     * @param pred a Property
     * @param node a RDFNode
     *
     * @return a Selector
     */
    public static Selector safeSelector(Resource res, Property pred, RDFNode node) {
        return ModelHelper.safeSelector(res, pred, node);
    }


    /////////////////////Project metadata////////////////////

    public synchronized static WorkbenchProjDesc getWorkbenchProjectDescription(String project) throws DepoException {
        if(null==project || "".equals(project)){
            throw new IllegalArgumentException("project name cannot be blank");
        }
        synchronized (getWorkbenchProjectDescriptionsMap()) {
            if (null != getWorkbenchProjectDescriptionsMap().get(project)) {
                return (WorkbenchProjDesc) getWorkbenchProjectDescriptionsMap().get(project);
            }
        }
        Model wkb = getWorkBenchModel();
        readlock(wkb);
        try {
            String baseUri = getWorkBenchBaseURI();
            WorkbenchProjectsQuery query = new WorkbenchProjectsQuery(wkb, project, baseUri);
            Collection c = query.exec();
            if (c.size() < 1) {
                throw new DepoException(DepoErrorCodes.INVALID_MAP, "The specified project does not exist: " + project);
            }
            WorkbenchProjDesc desc = (WorkbenchProjDesc) c.iterator().next();
            if(!getWorkbenchProjectDescriptionsMap().containsKey(project)){
                refreshProjectList();
            }
            return desc;
        } finally {
            unlockread(wkb);
        }

    }

    /**
     * Return a Collection of {@link WorkbenchProjDesc} instances.
     */
    public synchronized static Collection getProjectDescriptions() throws DepoException {
        return getWorkbenchProjectDescriptionsMap().values();
    }


    /**
     * Clear the cached list of projects.
     */
    private synchronized static void refreshProjectList() {
        wbProjDescTable = null;
    }

    /**
     * Return a Map of name to {@link WorkbenchProjDesc} instances.
     */
    public synchronized static Map getWorkbenchProjectDescriptionsMap() throws DepoException {
        if (wbProjDescTable != null) {
            return wbProjDescTable;
        }
        Model wkb = getWorkBenchModel();
        readlock(wkb);
        try {
            String baseUri = getWorkBenchBaseURI();
            WorkbenchProjectsQuery query = new WorkbenchProjectsQuery(wkb, null, baseUri);
            Collection c = query.exec();
            Map hm = new HashMap();
            for (Iterator i = c.iterator(); i.hasNext();) {
                WorkbenchProjDesc d = (WorkbenchProjDesc) i.next();
                if (!wbProjCreationSet.contains(d.getName()) && !wbProjRemovalSet.contains(d.getName())) {
                    hm.put(d.getName(), d);
                }
            }
            wbProjDescTable = hm;
            return wbProjDescTable;
        } finally {
            unlockread(wkb);
        }

    }

    /**
     * Called after a new project has been imported to correctly add it to the
     * list of projects and perform any upgrades on it as necessary.
     * @param name
     * @throws DepoException
     */
    public synchronized static void registerImportedProject(String name) throws DepoException {

        //causes description to be added to the map
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(name);
        checkProjectUpgrade(name);


    }
    /**
     * Changes the "projectPatchVersion" property for a project defined in the workbench.
     * @param project the project name
     * @param version the new patch version
     * @throws DepoException
     */
    private synchronized static void updateWorkbenchProjectPatchVersion(String project, float version)
        throws DepoException {

        Model wkb = getWorkBenchModel();
        writelock(wkb);
        boolean commit = false;
        try {
            String baseUri = getWorkBenchBaseURI();
            WorkbenchProjectsQuery query = new WorkbenchProjectsQuery(wkb, project, baseUri);
            Collection c = query.exec();

            if (c.size() < 1) {
                throw new DepoException(DepoErrorCodes.INVALID_MAP, "Error finding project: " + project);
            }
            WorkbenchProjDesc desc = (WorkbenchProjDesc) c.iterator().next();
            Resource projres = wkb.getResource(desc.getURI());
            if(projres.hasProperty(KM.project_patch_version)){
                projres.getProperty(KM.project_patch_version).changeObject(wkb.createTypedLiteral(new Float(version)));

            }else{
                projres.addProperty(KM.project_patch_version, wkb.createTypedLiteral(new Float(version)));
            }
            refreshProjectList();
            commit=true;
        } finally {
            unlockwrite(wkb, commit);
        }
    }
    /**
     * Copies old revision information to the archive model, and cleans up the history.
     * @param project
     * @throws DepoException
     */
    public static void archiveObjectModelHistory(String project) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        ModelFinder mf = getModelFinder(desc);
        if(null==mf.getObjectsArchiveModel()){
            Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + desc.getObjectModel());
        }
        archiveModelHistory(mf.getObjectsModel(), mf.getObjectsArchiveModel(), true);
    }

    /**
     * Copies old revision information to the archive model, and cleans up the history.
     *
     * @param project
     *
     * @throws DepoException
     */
    public static void archiveTypeModelHistory(String project) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        ModelFinder mf = getModelFinder(desc);
        if (null == mf.getTypesArchiveModel()) {
            Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + desc.getTypeModel());
        }
        archiveModelHistory(mf.getTypesModel(), mf.getTypesArchiveModel(), true);
    }

    /**
     * Copies old revision information to the archive model, and cleans up the history.
     *
     * @param project
     *
     * @throws DepoException
     */
    public static void archiveXformModelHistory(String project) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        ModelFinder mf = getModelFinder(desc);
        if (null == mf.getXformsArchiveModel()) {
            Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + desc.getXformModel());
        }
        archiveModelHistory(mf.getXformsModel(), mf.getXformsArchiveModel(),true);
    }

    /**
     * Copies old revision information to the archive model, and cleans up the history.
     *
     * @param project
     *
     * @throws DepoException
     */
    public static void archiveModuleModelHistory(String project) throws DepoException {
        String modelname = MbuilderPlugin.get().getPluginModelName(project);
        String archname = MODEL_NAME_PREFIX_ARCHIVE + modelname;
        Model arch=Workbench.getOrCreateModel(archname);
        archiveModelHistory(Workbench.getModel(modelname), arch, true);
    }

    /**
     * Copies old revision information to the archive model, and cleans up the history.
     *
     * @param project
     *
     * @throws DepoException
     */
    public static void archiveMapModelHistory(String project) throws DepoException {
        WorkbenchProjDesc desc = getWorkbenchProjectDescription(project);
        ModelFinder mf = getModelFinder(desc);
        if (null == mf.getMapArchiveModel()) {
            Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + desc.getMapModel());
        }
        archiveModelHistory(mf.getMapModel(), mf.getMapArchiveModel());
    }

    /**
     * Removes the version-history objects from any subjects of the {@link KM#version_history} property.
     * @param target
     */
    public static void removeVersionHistories(Model target){
        RevisionModelStrategy revstrat = getRevisionModelStrategy();
        writelock(target);
        boolean commit=false;
        try{

            ResIterator ri = target.listSubjectsWithProperty(RDF.type, KM.Version_History);

            ArrayList toRemove=new ArrayList();
            while (ri.hasNext()) {
                Resource r = ri.nextResource();
                ResIterator ri2 = target.listSubjectsWithProperty(KM.version_history, r);
                Resource objr=null;
                if (ri2.hasNext()) {
                    objr = ri2.nextResource();
                    ri2.close();
                } else {
                    ri2.close();
                }
                if(null!=objr){
                    toRemove.addAll(revstrat.getHistoryRevisionItemStrategy().getStatements(objr, DeltaType.DELETE));
                }else {
                    toRemove.addAll(revstrat.getVersionHistoryRevisionItemStrategy().getStatements(r, DeltaType.DELETE));
                }

            }
            target.remove(toRemove);
            commit=true;
        }finally{
            unlockwrite(target, commit);
        }
    }


    public static void archiveModelHistory( Model source, Model target){
        archiveModelHistory(source, target, false);
    }

    /**
     * Archive the version histories found in the source model into the target model, optionally removing all history in the source.
     *
     * @param source
     * @param target
     * @param removeHistory if true, remove all history from the source, otherwise leave 1 revision in the source
     */
    public static void archiveModelHistory(Model source, Model target, boolean removeHistory) {
        RevisionModelStrategy revstrat = getRevisionModelStrategy();
        writelock(source);
        writelock(target);
        boolean commit=false;
        try {
            ResIterator ri = source.listSubjectsWithProperty(RDF.type, KM.Version_History);
            logger.debug("archiveModelHistory: checking VersionHistory objects");
            int removed=0;
            int added=0;
            int removedreif=0;
            while(ri.hasNext()){
                Resource r = ri.nextResource();
                ResIterator ri2=source.listSubjectsWithProperty(KM.version_history, r);
                Resource objr;
                if(ri2.hasNext()){
                    objr=ri2.nextResource();
                    ri2.close();
                }else{
                    ri2.close();
                    continue;
                }
                logger.debug("archiveModelHistory: checking revisions of " + objr);
                Resource srcheadr = r.getRequiredProperty(KM.head_revision).getResource();
                int srcheadrev = srcheadr.getRequiredProperty(KM.revision_serial).getInt();
                if (target.contains(objr, KM.version_history, r)) {
                    Resource tr = target.getResource(r.getURI());
                    Resource headr = tr.getRequiredProperty(KM.head_revision).getResource();
                    int lastrev = headr.getRequiredProperty(KM.revision_serial).getInt();

                    if(srcheadrev>lastrev){
                        //go through newer revisions and copy to the target. then update the head_revision
                        Resource currev=srcheadr;
                        Resource newheadr=headr;
                        int srccurrev=srcheadrev;
                        while(srccurrev>lastrev){
                            logger.debug("archiveModelHistory: copyRevision: " + srccurrev);
                            Resource copy = revstrat.copyRevision(source, currev, target);
                            if (srccurrev == srcheadrev) {
                                newheadr = copy;
                            }
                            tr.addProperty(KM.revision, copy);
                            Resource mycur = currev;
                            currev = currev.getRequiredProperty(KM.previous_revision).getResource();
                            if (currev.equals(KM.Null_Revision)) {
                                logger.debug("Found Null Revision during archiveModelHistory: (" + mycur.getURI()
                                             + " previous_revision Null_Revision) (lastrev: "
                                             + lastrev
                                             + ", srccurrev: "
                                             + srccurrev);
                                srccurrev = 0;
                            } else {
                                srccurrev = currev.getRequiredProperty(KM.revision_serial).getInt();
                            }
                        }
                        tr.removeAll(KM.head_revision);
                        tr.addProperty(KM.head_revision, newheadr);

                    }


                }else{
                    logger.debug("archiveModelHistory: copyAllRevs: " + objr);
                    target.add(new ArrayList(revstrat.getHistoryRevisionItemStrategy().getStatements(objr, null)));
                }
                //remove all revisions other than the head revision in the source.
                ArrayList toRemove=new ArrayList();
                ArrayList toAdd = new ArrayList();

                logger.debug("archiveModelHistory: removing non-head revisions in source.");
                for(StmtIterator stmi = source.listStatements(r,KM.revision, (RDFNode)null);stmi.hasNext();){
                    Statement stm = stmi.nextStatement();
                    Resource revres = stm.getResource();
                    if(srcheadr.equals(revres)){
                        toRemove.add(srcheadr.getProperty(KM.previous_revision));
                        toAdd.add(ResourceFactory.createStatement(srcheadr, KM.previous_revision, KM.Null_Revision));
                    }else{
                        //remove the revision and all associated statements
                        toRemove.add(stm);
                        toRemove.addAll(
                            Mapper.identity.apply(source.listStatements(revres, null, (RDFNode) null)));
                        for(NodeIterator ni=source.listObjectsOfProperty(revres,KM.revision_statement);ni.hasNext();){
                            RDFNode node = ni.nextNode();
                            if(node.canAs(Resource.class)){
                                Resource reifres = (Resource) node.as(Resource.class);
                                toRemove.addAll(Mapper.identity.apply(source.listStatements(reifres,
                                                                                            null,
                                                                                            (RDFNode) null)));
                            }
                        }
                    }
                }

                source.remove(toRemove);
                source.add(toAdd);
                removed += toRemove.size();
                added += toAdd.size();
                toRemove.clear();
                toAdd.clear();
            }

            if (removeHistory) {
                logger.debug("archiveModelHistory: removing all version histories");
                removeVersionHistories(source);
            }
            
            logger.debug("archiveModelHistory: clearing reified statements from source and target");
            removedreif += removeUnreferencedReifiedStatements(source);
            removedreif += removeUnreferencedReifiedStatements(target);

            logger.debug("archiveModelHistory: source model removed " + removed + ", added " + added
                         + ", reif source+target "
                         + removedreif);
            commit=true;
        }finally{
            unlockwrite(target, commit);
            unlockwrite(source, commit);
        }

    }

    /**
     * Remove from the model all reified statements that are unreferenced.
     * @param source the model to modify
     *
     * @return the number of reified statements removed.
     */
    static int removeUnreferencedReifiedStatements(Model source) {
        //iterate through all reified statements, and remove any that are not referenced
        ArrayList toRemoveRS = new ArrayList();
        int count=0;
        for (RSIterator rsi = source.listReifiedStatements(); rsi.hasNext();) {
            ReifiedStatement rs = rsi.nextRS();
            ResIterator resi = source.listSubjectsWithProperty(null, rs);
            if (!resi.hasNext()) {
                toRemoveRS.add(rs);
            }
            resi.close();
        }
        for (Iterator i = toRemoveRS.iterator(); i.hasNext();) {
            ReifiedStatement statement = (ReifiedStatement) i.next();
            source.removeReification(statement);
            count++;
        }
        return count;
    }

    public static ModelFinder getModelFinder(String project) throws DepoException {
        return getModelFinder(getWorkbenchProjectDescription(project));
    }

    public static ModelFinder getModelFinder(final WorkbenchProjDesc desc) {
        return new ModelFinder() {
            private WorkbenchProjDesc wdesc = desc;

            public Model getWorkbenchModel() {
                return Workbench.getWorkBenchModel();
            }

            public Model getObjectsModel() {
                return Workbench.getModel(wdesc.getObjectModel());
            }

            public Model getTypesModel() {
                return Workbench.getModel(wdesc.getTypeModel());
            }

            public Model getXformsModel() {
                return Workbench.getModel(wdesc.getXformModel());
            }

            public Model getObjectsArchiveModel() {
                Model arch = Workbench.getModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getObjectModel());
                if (null == arch) {
                    return Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getObjectModel());
                }
                return arch;
            }

            public Model getTypesArchiveModel() {
                Model arch = Workbench.getModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getTypeModel());
                if (null == arch) {
                    return Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getTypeModel());
                }
                return arch;
            }

            public Model getXformsArchiveModel() {
                Model arch = Workbench.getModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getXformModel());
                if (null == arch) {
                    return Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getXformModel());
                }
                return arch;
            }

            public Model getMapArchiveModel() {
                Model arch = Workbench.getModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getMapModel());
                if (null == arch) {
                    return Workbench.createModel(MODEL_NAME_PREFIX_ARCHIVE + wdesc.getMapModel());
                }
                return arch;
            }

            public Model getMapModel() {
                return Workbench.getModel(wdesc.getMapModel());
            }
        };
    }


    /**
     * Close all models which have been opened.  Called by {@link WorkbenchPlugIn} when Struts is shutting down.
     */
    static void flushAndClose() {
        logger.debug("Flushing models prior to shutdown");
        synchronized (modelTable) {
            Iterator i = modelTable.keySet().iterator();
            for (; i.hasNext();) {
                String name = (String) i.next();
                Model model = (Model) modelTable.get(name);

                logger.debug("Closing model :" + name);
                model.close();
                logger.debug("Closed model :" + name);
                
                //forgetModel(name);
            }
        }
        modelMaker.close();
    }


}
