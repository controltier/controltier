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
 * MbuilderPlugin.java
 * 
 * User: greg
 * Created: Jun 24, 2004 11:44:01 AM
 * $Id: MbuilderPlugin.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.mbuilder;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtKnowledgeMap;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.ModelLockPlugin;
import org.opendepo.depo.map.Project;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.mbuilder.vocabulary.Modules;
import org.opendepo.services.metadata.DeltaContext;
import org.opendepo.services.metadata.DeltaType;
import org.opendepo.services.metadata.PluginAccess;
import org.opendepo.services.metadata.RevisionItemStrategy;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchModelPlugin;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.utils.Closures;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Properties;


/**
 * MbuilderPlugin is a {@link WorkbenchModelPlugin} defining a Modules model, and providing factory access to an
 * instance of {@link ModuleMapStrategy}. The method {@link #getModuleMapStrategy(java.lang.String,
    * org.opendepo.services.metadata.DeltaContext) getModuleMapStrategy} will return a ModuleMapStrategy configured for
 * access to the given project.
 * <p/>
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8009 $
 * @see PluginAccess
 */
public class MbuilderPlugin implements WorkbenchModelPlugin {
    public static final Logger logger = Logger.getLogger(MbuilderPlugin.class);
    public static final String MODULE_SCHEMA_SOURCE = "org/opendepo/services/mbuilder/moduleSchema.rdfs";
    public static final String PLUGIN_NAME = "Modules";

    public static final String URI_PATH_MODULES = "Modules";
    public static final String MODEL_NAME_PREFIX_MODULES = Workbench.MODEL_NAME_PREFIX_MODULES;

    private PluginAccess workbenchInst;
    private Model moduleSchema;

    /**
     * Create a new MbuilderPlugin given a PluginAccess.
     *
     * @param workbenchInst A PluginAccess provided by {@link Workbench}
     */
    public MbuilderPlugin(PluginAccess workbenchInst) {
        this.workbenchInst = workbenchInst;
    }

    /**
     * Returns the installed instance of MbuilderPlugin, if it exists.
     *
     * @return the MbuilderPlugin, or null if it is not installed, or the plugin that is installed is not the right
     *         type
     */
    public static MbuilderPlugin get() {
        WorkbenchModelPlugin wmp = Workbench.getPlugin(PLUGIN_NAME);
        if (null != wmp && wmp instanceof MbuilderPlugin) {
            return (MbuilderPlugin) wmp;
        } else {
            return null;
        }
    }

    public String getPluginName() {
        return PLUGIN_NAME;
    }

    public void configure(Properties props) {
        //nufn
    }

    public Model getPluginModel(String project) throws WorkbenchPluginException {
        String name = getPluginModelName(project);
        Model plug = Workbench.getModel(name);
        if (plug == null) {
            plug = Workbench.createModel(name);
            initModel(plug);
            workbenchInst.registerProjectProperty(project,
                                                  Modules.modules_model_name,
                                                  name);
        }
        return plug;
    }

    public Model getPluginArchiveModel(String project) throws WorkbenchPluginException{
        return Workbench.getOrCreateModel(getPluginArchiveModelName(project));
    }

    /**
     * Return the name of the plugin model for the given project.
     *
     * @param project the project name
     *
     * @return the Jena model name
     */
    public String getPluginArchiveModelName(String project) {
        return Workbench.MODEL_NAME_PREFIX_ARCHIVE + getPluginModelName(project);
    }

    /**
     * Return the name of the plugin model for the given project.
     *
     * @param project the project name
     *
     * @return the Jena model name
     */
    public String getPluginModelName(String project) {
        return MODEL_NAME_PREFIX_MODULES + project;
    }

    /**
     * Initialize a new Modules Model in a project.
     *
     * @param mod the model
     */
    public void initModel(Model mod) {
        if (moduleSchema == null) {
            moduleSchema = loadModuleSchema();
        }
        mod.add(moduleSchema);
    }

    /**
     * Attempts to load the schema model from a file named "schema.rdfs" on the classpath. throws a runtime exception if
     * it is not found or unsuccessful or empty.
     */
    private synchronized static Model loadModuleSchema() {
        java.net.URL mod = Workbench.class.getClassLoader().getResource(MODULE_SCHEMA_SOURCE);
        if (null == mod) {
            logger.fatal("Unable to load required model module schema file: " + MODULE_SCHEMA_SOURCE);
            throw new RuntimeException("Unable to load module schema file: " + MODULE_SCHEMA_SOURCE);
        }

        Model m = ModelFactory.createDefaultModel();
        m.read(mod.toExternalForm(), "RDF/XML");
        return m;
    }

    /**
     * Returns a ModuleMapStrategy for interacting with the model.
     *
     * @param project name of the project
     * @param ctx     change context
     *
     * @return a ModuleMapStrategy instance.
     *
     * @throws DepoException            if there is an error accessing the KnowledgeMap
     * @throws WorkbenchPluginException if there is an error with the plugin
     */
    public ModuleMapStrategy getModuleMapStrategy(String project, DeltaContext ctx) throws DepoException,
                                                                                           WorkbenchPluginException {
        Model moduleModel = getPluginModel(project);
        Model archModel = getPluginArchiveModel(project);
        ModuleMapStrategy strat = new DefaultModuleMapStrategy(this, moduleModel, archModel);
        workbenchInst.configureMapStrategy(project, ctx, strat);
        return strat;
    }

    /**
     * Returns a ModuleMapStrategy for interacting with the model.
     *
     * @param project name of the project
     * @param ctx     change context
     *
     * @return a ModuleMapStrategy instance.
     *
     * @throws DepoException            if there is an error accessing the KnowledgeMap
     * @throws WorkbenchPluginException if there is an error with the plugin
     */
    public ModuleMapStrategy getModuleMapStrategy(ExtMap map) throws DepoException, WorkbenchPluginException {
        if (map instanceof ExtKnowledgeMap) {
            ExtKnowledgeMap kmap = (ExtKnowledgeMap) map;
            if (kmap.isRegisteredPlugin(PLUGIN_NAME)) {
                ModelLockPlugin mlp = kmap.getRegisteredPlugin(PLUGIN_NAME);
                Object owner = mlp.getOwner();
                if (owner instanceof ModuleMapStrategy) {
                    return (ModuleMapStrategy) owner;
                } else {
                    throw new WorkbenchPluginException("Could not get access to the Modules map: a different plugin is already registered under the name "
                                                       + PLUGIN_NAME);
                }
            }
        }
        Model moduleModel = getPluginModel(map.getProject().getName());
        Model arModel = getPluginArchiveModel(map.getProject().getName());
        ModuleMapStrategy strat = new DefaultModuleMapStrategy(this, moduleModel, arModel);
        workbenchInst.configureMapStrategy(map, strat);
        return strat;
    }

    public void removedProject(String project) throws WorkbenchPluginException {
        logger.debug("removedProject: " + project);
        Workbench.removeModel(MODEL_NAME_PREFIX_MODULES + project);
        Workbench.removeModel(Workbench.MODEL_NAME_PREFIX_ARCHIVE + MODEL_NAME_PREFIX_MODULES + project);
    }

    public void copiedProject(ExtMap oMap, ExtMap nMap) throws WorkbenchPluginException {
        String oName = oMap.getProject().getName();
        String nName = nMap.getProject().getName();
        if(Workbench.hasModel(MODEL_NAME_PREFIX_MODULES + oName)){
            Model m = Workbench.getModel(MODEL_NAME_PREFIX_MODULES + oName);
            Workbench.readlock(m);
            try {
                ModuleMapStrategy nMod = getModuleMapStrategy(nMap);
                ModuleMapStrategy oMod = getModuleMapStrategy(oMap);
                nMod.importModules(m,null);
                //convert the controller_module statement for each deployment in the map
                Collection deps = nMap.getInstances(Utility.clsRef("Deployment"));
                for (Iterator i = deps.iterator(); i.hasNext();) {
                    Instance instance = (Instance) i.next();
                    String controller = instance.getResourceProperty(Types.controller_module.getURI());
                    if(null!=controller){
                        String cnturi=null;
                        if(  oMod.moduleExists(controller)){
                            Module origMod = oMod.getModule(controller);
                            String cntname = origMod.getName();
                            cnturi = getModuleUri(nMap.getProject(), cntname);
                            if(!nMod.moduleExists(cnturi)){
                                logger.warn("Equivalent module not found in new project "
                                            + nMap.getProject().getName()
                                            + ": Module "
                                            + controller
                                            + ". Removing invalid module for instance "
                                            + instance.getMaprefUri());
                                cnturi=null;
                            }
                        }else{
                            logger.warn(
                                "Original instance had invalid controller_module in project "+oMap.getProject().getName()
                                +": " + nMap.getProject().getName()
                                + ": Module "
                                + controller
                                + ". Removing invalid module for instance "
                                + instance.getMaprefUri());
                        }
                        try {
                            instance.setProperty(Types.controller_module, Utility.mapRef(cnturi));
                        } catch (DepoException e) {
                            logger.warn("DepoException while updating the controller module for a copied deployment: "
                                        + instance.getMaprefUri()+": "+e.getMessage(), e);


                        }

                    }
                }
            } catch (DepoException e) {
                throw new WorkbenchPluginException(
                    "Unable to copy the module data to the new project: " + e.getMessage(), e);
            } catch (MbuilderException e) {
                throw new WorkbenchPluginException(
                    "Unable to import the old module data to the new project: " + e.getMessage(), e);
            } finally{
                Workbench.unlockread(m);

            }
        }
    }

    public void willCopyProject(ExtMap original, ExtMap project) throws WorkbenchPluginException {

        String nName = project.getProject().getName();
        if (!Workbench.hasModel(MODEL_NAME_PREFIX_MODULES + nName)) {
            Model m = Workbench.createModel(MODEL_NAME_PREFIX_MODULES + nName);
        }
    }

    public void createdProject(String project) throws WorkbenchPluginException {
    }

    /**
     * return a full URI for a Module with the given name in this project.
     *
     * @param proj a Project
     * @param name a Type name
     *
     * @return the base URI for the Types model
     */
    public String getModuleUri(Project proj, String name) {
        return proj.getNSUriString() + "/" + URI_PATH_MODULES + "#" + name;
    }

    /**
     * return the base URI for the Xforms model of a project Requires read or write lock on workbench model.
     *
     * @param project the project name
     *
     * @return the base URI for the Xforms model
     */
    public String getModelUriBase(String project) throws DepoException {
        String namespaceUri = Workbench.getProjectBaseNamespaceURI(project);
        return namespaceUri + "/" + URI_PATH_MODULES;
    }

    /**
     * return the base URI for the Xforms model of a project
     *
     * @param namespaceUri project base namespace URI
     * @param project      the project name
     *
     * @return the base URI for the Xforms model
     */
    public String getModelUriBase(String namespaceUri, String project) {
        return Workbench.getProjectBaseNamespaceURI(namespaceUri, project) + "/" + URI_PATH_MODULES;
    }

    /**
     * return the base URI for the Xforms model of a project
     *
     * @param proj a Project
     *
     * @return the base URI for the Xforms model
     */
    public String getModelUriBase(Project proj) {
        return proj.getNSUriString() + "/" + URI_PATH_MODULES;
    }


    /**
     * Create a new unique URI for a command object.
     *
     * @param proj  the Project
     * @param model the Model
     *
     * @return a new and unused URI in the model namespace
     */
    public String newCommandUri(Project proj, Model model) {
        return newUri(proj, model, "cmd_");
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
    public String newUri(Project proj, Model model, String prefix) {
        String baseObjUri = proj.getNSUriString() + "/" + URI_PATH_MODULES;

        String base = baseObjUri + "#" + (null == prefix ? "cmd_" : prefix);
        return Workbench.getRevisionModelStrategy().generateUri(base, model);

    }

    /**
     * Return a {@link RevisionItemStrategy} to be used when creating new revisions of items in the Modules model.
     *
     * @return a RevisionItemStrategy instance.
     */
    public RevisionItemStrategy getModuleRevisionItemStrategyInstance() {
        return new ModuleRevisionItemStrategy();
    }


    /**
     * <p/>
     * Implementation of RevisionItemStrategy to determine the statements that apply to revisions of objects in the
     * Model. This implementation returns all of the statements for a Module instance, as well as the statements for any
     * Command instances that it refers to via the modules:commands predicate.</p>
     * <p/>
     * Used by {@link DefaultModuleMapStrategy} when registering a {@link org.opendepo.depo.map.ModelLockPlugin
     * ModelLockPlugin} with {@link org.opendepo.depo.map.ExtKnowledgeMap ExtKnowledgeMap}. </p>
     */
    static class ModuleRevisionItemStrategy implements RevisionItemStrategy {
        /**
         * Return a collection of Statements which should be stored for a particular revision of the given resource and
         * the given type of revision.
         *
         * @param resource The resource
         * @param type     the type of revision
         *
         * @return Collection of {@link com.hp.hpl.jena.rdf.model.Statement}
         */
        public Collection getStatements(Resource resource, DeltaType type) {

            if (!resource.hasProperty(RDF.type) || !resource.hasProperty(Types.order)) {
                return null;
            }

            // Revision statements to store:
            // all statements of the Module resource and those of
            // its Command nodes referenced by the depo:commands predicate.

            Resource resType = resource.getProperty(RDF.type).getResource();
            Resource ordType = resource.getProperty(Types.order).getResource();
            if (resType.equals(RDFS.Class) && ordType.equals(Modules.Module)) {
                ArrayList stmts = new ArrayList();
                stmts.addAll(Closures.statementClosure(resource, 1,
                                                       Closures.profile().addProfile(Modules.commands,
                                                                   Closures.profile()
                                                                   .addProperty(Modules.workflow_commands, 1)
                                                                   .addProperty(Modules.cli_options, 2))));

                return stmts;
            } else {
                return null;
            }


        }
    }
}
