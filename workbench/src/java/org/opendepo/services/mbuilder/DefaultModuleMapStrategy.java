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
 * DefaultModuleMapStrategy.java
 * 
 * User: greg
 * Created: Jun 24, 2004 2:12:05 PM
 * $Id: DefaultModuleMapStrategy.java 9654 2010-01-08 20:46:10Z ahonor $
 */
package org.opendepo.services.mbuilder;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.controltier.model.gen.ModuleRep;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtKnowledgeMap;
import org.opendepo.depo.map.ImportEntityListener;
import org.opendepo.depo.map.ImportTypeMappingListener;
import org.opendepo.depo.map.LockingAccess;
import org.opendepo.depo.map.ModelLockPlugin;
import org.opendepo.depo.map.Revis;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.mbuilder.query.InheritanceQuery;
import org.opendepo.services.mbuilder.query.InheritedCommandsQuery;
import org.opendepo.services.mbuilder.query.ModulesQuery;
import org.opendepo.services.mbuilder.utils.Utility;
import org.opendepo.services.mbuilder.vocabulary.Modules;
import org.opendepo.services.metadata.DeltaType;
import org.opendepo.services.metadata.RevisionItemStrategy;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.utils.Mapper;
import org.opendepo.utils.ModelHelper;
import org.opendepo.utils.Resources;

import java.util.*;


/**
 * DefaultModuleMapStrategy implements ModuleMapStrategy.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9654 $
 */
class DefaultModuleMapStrategy implements ModuleMapStrategy {
    private static Logger logger = Logger.getLogger(DefaultModuleMapStrategy.class);
    private ExtKnowledgeMap knowledgeMap = null;
    private MbuilderPlugin plugin;
    private Model pluginModel;
    private Model archiveModel;
    private LockingAccess lockAccess;

    /**
     * Create a DefaultModuleMapStrategy
     *
     * @param plugin      the module builder plugin
     * @param pluginModel the Model to use
     */
    public DefaultModuleMapStrategy(MbuilderPlugin plugin, Model pluginModel, Model archiveModel) {
        this.plugin = plugin;
        this.pluginModel = pluginModel;
        this.archiveModel = archiveModel;
    }

    public ExtKnowledgeMap getKnowledgeMap() {
        return knowledgeMap;
    }

    public void setKnowledgeMap(ExtKnowledgeMap ext) {
        //only ever do it once.
        if (null != this.knowledgeMap) {
            return;
        }
        this.knowledgeMap = ext;
        postSetKnowledgeMap();
    }

    /**
     * Configures the LockAccess for the newly set knowledge map.
     */
    private void postSetKnowledgeMap() {
        final String key = plugin.getPluginName();
        final Model model = getPluginModel();
        final Model archive = getArchiveModel();
        final RevisionItemStrategy revStrat = plugin.getModuleRevisionItemStrategyInstance();
        final String uribase = plugin.getModelUriBase(getKnowledgeMap().getProject());
        lockAccess = getKnowledgeMap().registerModelLockPlugin(new ModelLockPlugin() {
            public String getLockingKey() {
                return key;
            }

            public String getLockingModelURIBase() {
                return uribase;
            }

            public Model getLockingModel() {
                return model;
            }
            public Model getArchiveModel(){
                return archive;
            }

            public RevisionItemStrategy getRevisionItemStrategy() {
                return revStrat;
            }

            public Object getOwner() {
                return DefaultModuleMapStrategy.this;
            }
        });
    }

    /**
     * Get the plugin used.
     */
    MbuilderPlugin getPlugin() {
        return plugin;
    }

    /**
     * Return the LockAccess.
     */
    LockingAccess getLockAccess() {
        return lockAccess;
    }

    /**
     * Return the model.
     */
    public Model getPluginModel() {
        return pluginModel;
    }

    public void setPluginModel(Model pluginModel) {
        this.pluginModel = pluginModel;
    }

    ////////// Interface method /////////////


    private void verifyNewName(String name) throws MbuilderException {
        if (null == name) {
            throw new MbuilderException("module or command name cannot be null");
        }
        // fragment    = uric*
        // uric        = reserved | unreserved | escaped
        // reserved    = ";" | "/" | "?" | ":" | "@" | "&" | "=" | "+" | "$" | ","
        // unreserved  = alphanum | mark
        // mark        = "-" | "_" | "." | "!" | "~" | "*" | "'" | "(" | ")"
        // escaped     = "%" hex hex

        //if(!name.matches("^[\\p{Alpha}\\p{Digit}-_.!~*'();/?:@&=+$]+$")){
        //if (!name.matches("^\\p{Alpha}\\w+$")) {
        //if (!name.matches("^[a-zA-Z][-a-zA-Z0-9+]*$")) {
        if (!name.matches(DepoConstants.MODULE_REGEXP_MATCH)) {
            throw new MbuilderException("Name for Module/Command is invalid: " + name);
        }
    }

    public ModuleRep getModuleRep(String maprefUri) throws MbuilderException {
        return getModule(maprefUri);
    }

    /**
     * Get the URI for the named module.
     *
     * @param name
     * @return
     */
    public String getModuleUri(String name) {
        return getPlugin().getModuleUri(getKnowledgeMap().getProject(), name);
    }

    /**
     * Update the settings for the module
     *
     * @param ref        reference to the module
     * @param newDesc    new description.  null properties are not changed.
     * @param newparents new supermodules URIs or null
     * @return
     * @throws MbuilderException
     */
    public Module updateModule(ModuleRef ref, ModuleDesc newDesc, Collection newparents) throws MbuilderException {
        String maprefUri = ref.getMaprefUri();
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (!moduleExists(ref.getMaprefUri())) {
                throw new MbuilderException("No such module found: " + ref.getMaprefUri());
            }

            Resource res = mod.getResource(maprefUri);
            getKnowledgeMap().assertHistoryLock(mod, res, true);
            if (null != newDesc.getDescription() &&
                    (!res.hasProperty(RDFS.comment) || !res.hasProperty(RDFS.comment, newDesc.getDescription()))) {
                mod.remove(res.listProperties(RDFS.comment));
                res.addProperty(RDFS.comment, newDesc.getDescription());
                getLockAccess().changedItem(res);
            }
            if (null != newDesc.getXformsDir()
                    &&
                    (!res.hasProperty(Modules.moduleXformsDir)
                    || !res.hasProperty(Modules.moduleXformsDir, newDesc.getXformsDir()))) {
                mod.remove(res.listProperties(Modules.moduleXformsDir));
                res.addProperty(Modules.moduleXformsDir, newDesc.getXformsDir());
                getLockAccess().changedItem(res);

            }
            if (!res.hasProperty(Modules.moduleNotify, newDesc.isNotifyOnFailure())) {
                mod.remove(res.listProperties(Modules.moduleNotify));
                res.addProperty(Modules.moduleNotify, newDesc.isNotifyOnFailure());
                getLockAccess().changedItem(res);
            }
            if (null != newDesc.getDirectionConstraint()
                    && (!res.hasProperty(Modules.module_direction_constraint)
                    || !res.hasProperty(Modules.module_direction_constraint, newDesc.getDirectionConstraint()))) {
                mod.remove(res.listProperties(Modules.module_direction_constraint));
                res.addProperty(Modules.module_direction_constraint, newDesc.getDirectionConstraint());
                getLockAccess().changedItem(res);
            }
            if (0 < newDesc.getProximityConstraint()
                    && (!res.hasProperty(Modules.module_proximity_constraint)
                    || !res.hasProperty(Modules.module_proximity_constraint, newDesc.getProximityConstraint()))) {
                mod.remove(res.listProperties(Modules.module_proximity_constraint));
                res.addProperty(Modules.module_proximity_constraint, newDesc.getProximityConstraint());
                getLockAccess().changedItem(res);
            }
            if (null != newDesc.getLoggerName()
                    && (!res.hasProperty(Modules.module_logger_name)
                    || !res.hasProperty(Modules.module_logger_name, newDesc.getLoggerName()))) {
                mod.remove(res.listProperties(Modules.module_logger_name));
                res.addProperty(Modules.module_logger_name, newDesc.getLoggerName());
                getLockAccess().changedItem(res);
            }
            if (null != newDesc.getNotifyEmail()
                    && (!res.hasProperty(Modules.moduleNotifyEmail)
                    || !res.hasProperty(Modules.moduleNotifyEmail, newDesc.getNotifyEmail()))) {
                mod.remove(res.listProperties(Modules.moduleNotifyEmail));
                res.addProperty(Modules.moduleNotifyEmail, newDesc.getNotifyEmail());
                getLockAccess().changedItem(res);
            }

            if (null != newparents) {
                updateSuperModules(maprefUri, newparents);

            }

            commit = true;

        } catch (DepoException e) {
            throw new MbuilderException("Unable to modify the module: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return getModule(maprefUri);
    }

    /**
     * Set the stagingDirty flag for a module to true or false
     *
     * @param ref   the module ref
     * @param dirty true or false
     * @throws MbuilderException
     */
    public void setStagingDirty(ModuleRef ref, boolean dirty) throws MbuilderException {
        setStagingDirty(ref, dirty, false);
    }

    /**
     * Set the stagingDirty flag for a module to true or false
     *
     * @param ref       the module ref
     * @param dirty     true or false
     * @param increment if true, also increment the revision number of the module.
     * @throws MbuilderException
     */
    public void setStagingDirty(ModuleRef ref, boolean dirty, boolean increment) throws MbuilderException {

        String maprefUri = ref.getMaprefUri();
        logger.debug("setStagingDirty(" + ref.getMaprefUri() + ", " + dirty + ", " + increment + ")");
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("No such module found: " + ref.getMaprefUri());
            }
            Resource r = mod.getResource(maprefUri);
            if (r.hasProperty(Modules.dirty_module_staging)) {
                mod.remove(r.getProperty(Modules.dirty_module_staging));
                logger.debug("setStagingDirty(" + ref.getMaprefUri() + "," + dirty + "): removed existing statement");
            }
            if (dirty) {
                r.addProperty(Modules.dirty_module_staging, true);
                logger.debug("setStagingDirty(" + ref.getMaprefUri() + "," + dirty + "): add statement: true");
            }
            if (increment) {
                getKnowledgeMap().assertHistoryLock(mod, r, true);
                getLockAccess().changedItem(r);
            }
            commit = true;
        } catch (DepoException e) {
            throw new MbuilderException("Unable to modify the module: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Return true if the module staging dirty flag is on for a module.
     *
     * @param ref the module ref
     * @return true if the dirty flag is set
     * @throws MbuilderException
     */
    public boolean isStagingDirty(ModuleRef ref) throws MbuilderException {
        String maprefUri = ref.getMaprefUri();
        Model mod = getLockAccess().readlockModel();
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("No such module found: " + ref.getMaprefUri());
            }
            Resource r = mod.getResource(maprefUri);
            return r.hasProperty(Modules.dirty_module_staging, true);

        } finally {
            getLockAccess().unlockModel();
        }
    }

    /**
     * Remove a module.
     *
     * @param ref reference to the module.
     * @throws MbuilderException
     */
    public void removeModule(ModuleRef ref) throws MbuilderException {
        String maprefUri = ref.getMaprefUri();
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        Model rmod = ModelFactory.createRDFSModel(mod);
        boolean commit = false;
        try {
            if (!moduleExists(ref.getMaprefUri())) {
                throw new MbuilderException("No such module found: " + ref.getMaprefUri());
            }
            Resource res = rmod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            ResIterator ri = rmod.listSubjectsWithProperty(RDFS.subClassOf, res);
            while (ri.hasNext()) {
                Resource r = ri.nextResource();
                if (r.equals(Modules.Module) || r.equals(res)) {
                    continue;
                }
                throw new MbuilderException("Cannot remove module " + rdfslabel(res) + ", it has submodules:" + r);
            }
            ri.close();
            if (getKnowledgeMap().instancesExistWithResourceProperty(Types.controller_module, res)) {
                throw new MbuilderException("Cannot remove module " + rdfslabel(res) + ", it is in use by ResourcesFile in Workbench.");
            }
            Collection stms = plugin.getModuleRevisionItemStrategyInstance()
                .getStatements(res, DeltaType.DELETE);

            mod.remove(new ArrayList(stms));
            getLockAccess().deletedItem(res);

            commit = true;
        } catch (DepoException e) {
            logger.debug(e);
            throw new MbuilderException("Unable to remove the module", e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Copy a module
     *
     * @param originalMaprefUri
     * @param desc
     * @return
     * @throws MbuilderException
     */
    public Module copyModule(final String originalMaprefUri, ModuleDesc desc) throws MbuilderException {
        String name = desc.getName();
        verifyNewName(name);
        String maprefUri = getPlugin().getModuleUri(getKnowledgeMap().getProject(), name);
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {

            if (moduleExists(maprefUri)) {
                throw new MbuilderException("Module already exists: " + maprefUri);
            }
            if (moduleExistsWithName(name)) {
                throw new MbuilderException("Module already exists with name: " + name);

            }
            Module orig = getModule(originalMaprefUri);

            HashMap cmds = new HashMap();
            HashSet wfcmds = new HashSet();
            HashMap uriMap = new HashMap();
            //iterate through the commands of the original module
            for (Iterator i = orig.getCommands().iterator(); i.hasNext();) {
                Command command = (Command) i.next();
                if(originalMaprefUri.equals(command.getOwnerModuleURI())){
                    //if it is not inherited
                    if (CommandDesc.WORKFLOWCOMMAND_TYPE.equals(command.getCommandType())) {
                        //if it is a workflow, then record the name
                        wfcmds.add(command.getName());
                    }
                    //store the command
                    cmds.put(command.getName(), command);
                    //store the uri->name mapping of all commands for the module
                    uriMap.put(command.getMaprefUri(), command.getName());
                }
            }
            //for all workflow commands, replace the cmdUris used in the errorHandler and the workflow with
            //the names of the commands being referenced.  The createModule command will convert the names into
            //the correct URIs of the commands, since the non-inherited commands will be given new URIs in
            //the new module.
            for (Iterator i = wfcmds.iterator(); i.hasNext();) {
                String cmdName = (String) i.next();
                Command cmd = (Command) cmds.get(cmdName);
                String handlerUri = cmd.getErrorHandlerCommandURI();
                ArrayList newwfcmds = new ArrayList();

                //go throught the workflow items
                for (Iterator j = cmd.getWorkflowCommands().iterator(); j.hasNext();) {
                    String wfcmduri = (String) j.next();
                    if(null!=uriMap.get(wfcmduri)) {
                        //if it is a non-inherited command, replace the URI with the name
                        newwfcmds.add(uriMap.get(wfcmduri));
                    }else {
                        //otherwise, keep the URI
                        newwfcmds.add(wfcmduri);
                    }
                }
                if(null!=handlerUri && !"".equals(handlerUri) && null!=uriMap.get(handlerUri)) {
                    handlerUri = (String) uriMap.get(handlerUri);
                }

                CommandDesc newCmd = Utility.workflowCommandDesc(cmd.getName(),
                                                             cmd.getDescription(),
                                                             newwfcmds,
                                                             cmd.getErrorHandlerType(),
                                                             cmd.getErrorHandlerPrompt(),
                                                             cmd.getErrorHandlerNotifyEmail(),
                                                             cmd.getErrorHandlerNotifySubject(),
                                                             cmd.getErrorHandlerNotifyMessagefile(),
                                                             handlerUri,
                                                             cmd.getErrorHandlerReportMessage(),
                                                             cmd.isErrorHandlerQuiet(),
                                                             cmd.getSuccessHandlerNotifyEmail(),
                                                             cmd.getSuccessHandlerNotifySubject(),
                                                             cmd.getSuccessHandlerNotifyMessagefile(),
                                                             cmd.getThreadCount(),
                                                             cmd.isPrivateAccess(),
                        cmd.isStaticAccess(),
                                                             cmd.getLastHandlerGenerationDate(),
                                                             cmd.getCommandlineOptions(),
                                                             cmd.isCommandlineOptionsEnabled());
                cmds.put(cmd.getName(), newCmd);

            }

            Collection parents = orig.getSuperModules();

            if (null == parents) {
                parents = new ArrayList();
            }

            Module newModule = createModule(desc, parents, cmds.values());
            commit = true;
            return newModule;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }

    }


    /**
     * Add the given options to the Seq supplied.
     *
     * @param mod
     * @param seq
     * @param options
     */
    private void addOptions(Model mod, Seq seq, CLIOption[] options) {
        for (int i = 0; i < options.length; i++) {
            CLIOption option = options[i];
            Resource r = mod.createResource(Modules.CLIOption);
            r.addProperty(Modules.option_type, option.isStringType() ? "string" : "boolean");
            r.addProperty(Modules.option_required, option.isRequired());
            r.addProperty(RDFS.label, option.getName());
            r.addProperty(RDFS.comment, option.getDescription());
            if (option.isStringType() && null != option.getDefaultValue() && !"".equals(
                    option.getDefaultValue())) {
                r.addProperty(Modules.option_default_value, option.getDefaultValue());
            }
            if (option.isStringType() && null != option.getDefaultProperty() && !"".equals(
                    option.getDefaultProperty())) {
                r.addProperty(Modules.option_default_property, option.getDefaultProperty());
            }
            seq.add(r);
        }
    }

    /**
     * Modify the options for a command
     *
     * @param maprefUri
     * @param commandUri
     * @param useOptions if true then use commandline options
     * @param options    COllection of CLIOption instances
     * @throws MbuilderException
     */
    public void updateModuleCommandOptions(String maprefUri, String commandUri, boolean useOptions, Collection options)
            throws MbuilderException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }

            Resource res = mod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            Resource cmd = mod.getResource(commandUri);
            if (res.hasProperty(Modules.commands, cmd)) {
                //get all the existing options and delete them
                if (cmd.hasProperty(Modules.cli_options)) {
                    Seq seq = cmd.getProperty(Modules.cli_options).getSeq();

                    for (NodeIterator i = seq.iterator(); i.hasNext();) {
                        RDFNode node = (RDFNode) i.next();
                        if (node.canAs(Resource.class)) {
                            ((Resource) node).removeProperties();
                        }
                    }
                    seq.removeProperties();
                    cmd.removeAll(Modules.cli_options);
                }

                Seq seq = mod.createSeq();
                addOptions(mod, seq, (CLIOption[]) options.toArray(new CLIOption[options.size()]));
                cmd.addProperty(Modules.cli_options, seq);
                if (cmd.hasProperty(Modules.uses_options)) {
                    cmd.getProperty(Modules.uses_options).changeObject(useOptions);
                } else {
                    cmd.addProperty(Modules.uses_options, useOptions);
                }


                getLockAccess().changedItem(res);
                commit = true;
            } else {
                throw new MbuilderException("The Module " + rdfslabel(res) + " has no command with uri " + commandUri);
            }
        } catch (DepoException e) {
            throw new MbuilderException("Unable to modify command options: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Create a new Module
     *
     * @param desc     the module descriptor
     * @param parents  a collection of URIs for parent modules
     * @param commands a collection of CommandDescs for commands.
     * @return the module.  note that the headRevision property will be null in the returned module.
     * @throws MbuilderException
     */
    public Module createModule(ModuleDesc desc, Collection parents, Collection commands) throws MbuilderException {
        String name = desc.getName();
        verifyNewName(name);
        final String maprefUri = getPlugin().getModuleUri(getKnowledgeMap().getProject(), name);
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (moduleExists(maprefUri)) {
                throw new MbuilderException("Module already exists: " + maprefUri);
            }
            if (moduleExistsWithName(name)) {
                throw new MbuilderException("Module already exists with name: " + name);

            }
            if (null == parents) {
                parents = new ArrayList();
            }

            Resource clsResource = mod.createResource(maprefUri, RDFS.Class)
                    .addProperty(RDFS.label, name)
                    .addProperty(Types.order, Modules.Module);

            if (parents.size() == 0) {
//                String firstParent = Modules.Module.getURI();
//                clsResource.addProperty(RDFS.subClassOf, mod.getResource(firstParent));
            } else {
                Model rmod = ModelFactory.createRDFSModel(mod);
                Resource modRes = rmod.getResource(maprefUri);
                String[] supers = validateSuperModules(parents, modRes, rmod);
                for (Iterator i = parents.iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    if (null == uri || "".equals(uri.trim())) {
                        continue;
                    }
                    clsResource.addProperty(RDFS.subClassOf, mod.getResource(uri));

                }
            }
            String comment = desc.getDescription();
            if (null == comment) {
                comment = "";
            }
            clsResource.addProperty(RDFS.comment, comment);

            clsResource.addProperty(Modules.moduleNotify, desc.isNotifyOnFailure());
            String xdir = desc.getXformsDir();
            if (null == xdir) {
                xdir = "";
            }
            clsResource.addProperty(Modules.moduleXformsDir, xdir);

            String direction = desc.getDirectionConstraint();
            if (null == direction) {
                direction = "internal";
            }
            clsResource.addProperty(Modules.module_direction_constraint, direction);

            int proximity = desc.getProximityConstraint();
            if (proximity <= 0) {
                proximity = 1;
            }
            if (proximity > 4) {
                proximity = 4;
            }
            clsResource.addProperty(Modules.module_proximity_constraint, proximity);

            String loggerName = desc.getLoggerName();
            if (null == loggerName) {
                loggerName = name;
            }
            clsResource.addProperty(Modules.module_logger_name, loggerName);

            String notifyEmail = desc.getNotifyEmail();
            if (null != notifyEmail) {
                clsResource.addProperty(Modules.moduleNotifyEmail, notifyEmail);
            }

            ModuleImpl newModule = new ModuleImpl(desc, maprefUri, this, parents, new ArrayList());
            newModule.setDirectionConstraint(direction);
            newModule.setProximityConstraint(proximity);
            newModule.setLoggerName(loggerName);

            InheritedCommandsQuery q = new InheritedCommandsQuery(this, mod, maprefUri);
            Collection inherited = q.exec();
            if (null != commands) {
                HashMap cmdUris = new HashMap();
                //pre-generate all new Command URIs so that Workflows and workflow error handlers can
                //know the uri before the command is created.
                for (Iterator i = commands.iterator(); i.hasNext();) {
                    CommandDesc cmd = (CommandDesc) i.next();

                    String uri = getPlugin().newCommandUri(getKnowledgeMap().getProject(), mod);
                    cmdUris.put(cmd.getName(), uri);
                    logger.debug("Pregenerated URI for command: " + cmd.getName() + ", URI: " + uri);
                }
                HashSet urisCol = new HashSet(cmdUris.values());
                urisCol.addAll(Mapper.map(new Mapper() {
                    public Object map(Object a) {
                        return ((CommandMapRef) a).getMaprefUri();

                    }
                }, inherited));

                logger.debug("AllowedURIs: " + urisCol);
                //go through the commandDescs and create the resources for each command, using the pre-generated
                //URIs. 
                for (Iterator i = commands.iterator(); i.hasNext();) {
                    CommandDesc cmd = (CommandDesc) i.next();
                    String uri = (String) cmdUris.get(cmd.getName());
                    createCommandResource(mod, clsResource, cmd, urisCol, uri, cmdUris);
                }
            }
            fillModuleCommands(mod, newModule);

            //newModule = buildEntityModule(clsResource.toString(), name);

            getLockAccess().createdItem(clsResource);
            commit = true;
            return newModule;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    private String createCommandResource(Model mod, Resource modRes, CommandDesc cmd, Collection availableCommands) {
        String uri = getPlugin().newCommandUri(getKnowledgeMap().getProject(), mod);
        return createCommandResource(mod, modRes, cmd, availableCommands, uri);
    }

    private String createCommandResource(Model mod, Resource modRes, CommandDesc cmd,
                                         Collection availableCommands,
                                         String newCmdUri) {
        return createCommandResource(mod, modRes, cmd, availableCommands, newCmdUri, null);
    }
    private String createCommandResource(Model mod, Resource modRes, CommandDesc cmd, Collection availableCommands,
                                         String newCmdUri,
                                         Map commandUris) {
        if(null==newCmdUri){
            newCmdUri = getPlugin().newCommandUri(getKnowledgeMap().getProject(), mod);

        }
        Resource cmdRes;
        if (cmd.getCommandType() == null || cmd.getCommandType().equals(CommandDesc.COMMAND_TYPE)) {
            cmdRes = mod.createResource(newCmdUri, Modules.Command);
            cmdRes.addProperty(RDFS.label, cmd.getName());
            cmdRes.addProperty(RDFS.comment, cmd.getDescription());
            cmdRes.addProperty(Types.executionString, cmd.getExecutionString());
            cmdRes.addProperty(Types.argumentString, cmd.getArgumentString());
            cmdRes.addProperty(Modules.daemonize_execution, cmd.isExecutionDaemonized());

            modRes.addProperty(Modules.commands, cmdRes);
        } else if (cmd.getCommandType().equals(CommandDesc.ANTCOMMAND_TYPE)) {
            cmdRes = mod.createResource(newCmdUri, Modules.AntCommand);
            cmdRes.addProperty(RDFS.label, cmd.getName());
            cmdRes.addProperty(RDFS.comment, cmd.getDescription());

            modRes.addProperty(Modules.commands, cmdRes);
        } else if (cmd.getCommandType().equals(CommandDesc.BSFCOMMAND_TYPE)) {
            cmdRes = mod.createResource(newCmdUri, Modules.BsfCommand);
            cmdRes.addProperty(RDFS.label, cmd.getName());
            cmdRes.addProperty(RDFS.comment, cmd.getDescription());

            modRes.addProperty(Modules.commands, cmdRes);
        } else if (cmd.getCommandType().equals(CommandDesc.WORKFLOWCOMMAND_TYPE)) {
            cmdRes = mod.createResource(newCmdUri, Modules.WorkflowCommand);
            cmdRes.addProperty(RDFS.label, cmd.getName());
            cmdRes.addProperty(RDFS.comment, cmd.getDescription());
            String htype = cmd.getErrorHandlerType();
            if (htype != null
                    && (htype.equals(CommandDesc.ERROR_HANDLER_HANDLER)
                    || htype.equals(CommandDesc.ERROR_HANDLER_FAIL)
                    || htype.equals(CommandDesc.ERROR_HANDLER_IGNORE))) {

                cmdRes.addProperty(Modules.error_handler_type, cmd.getErrorHandlerType());

                if (htype.equals(CommandDesc.ERROR_HANDLER_HANDLER)) {

                    if (null != cmd.getErrorHandlerPrompt()
                            && !"".equals(cmd.getErrorHandlerPrompt().trim())) {
                        cmdRes.addProperty(Modules.error_handler_prompt_message, cmd.getErrorHandlerPrompt());
                    }

                    if (null != cmd.getErrorHandlerCommandURI()
                            && !"".equals(cmd.getErrorHandlerCommandURI().trim())) {

                        String errUri = cmd.getErrorHandlerCommandURI();
                        Resource errCmdRes = ResourceFactory.createResource(errUri);
                        if(!availableCommands.contains(errUri) ) {
                            //uri points to nonexistant CMD.
                            //we will try to resolve with the commandUris map if available
                            logger.debug("errorHandler invalid, checking options: " + errUri);
                            if (null != commandUris && null != commandUris.get(errUri)) {
                                errUri = (String) commandUris.get(errUri);
                                errCmdRes = ResourceFactory.createResource(errUri);
                                logger.debug("errorHandler invalid, found URI: " + errUri);
                            }
                        }
                        if(null!=errUri && availableCommands.contains(errUri)){
                            cmdRes.addProperty(Modules.error_handler_command, errCmdRes);
                        }else {
                            logger.warn("The Error Handler command for the workflow was configured with URI: "
                                        + cmd.getErrorHandlerCommandURI()
                                        + ", but there is no valid Command with this URI.");
                        }

                    }

                    if (null != cmd.getErrorHandlerNotifyEmail()
                            && !"".equals(cmd.getErrorHandlerNotifyEmail().trim())) {

                        cmdRes.addProperty(Modules.error_handler_notify_email, cmd.getErrorHandlerNotifyEmail());
                    }
                    if (null != cmd.getErrorHandlerNotifySubject()
                        && !"".equals(cmd.getErrorHandlerNotifySubject().trim())) {

                        cmdRes.addProperty(Modules.error_handler_notify_subject, cmd.getErrorHandlerNotifySubject());
                    }
                    if (null != cmd.getErrorHandlerNotifyMessagefile()
                        && !"".equals(cmd.getErrorHandlerNotifyMessagefile().trim())) {

                        cmdRes.addProperty(Modules.error_handler_notify_messagefile, cmd.getErrorHandlerNotifyMessagefile());
                    }

                    if (null != cmd.getErrorHandlerReportMessage() && !"".equals(cmd.getErrorHandlerReportMessage())) {
                        cmdRes.addProperty(Modules.error_handler_report_message, cmd.getErrorHandlerReportMessage());
                    }

                    cmdRes.addProperty(Modules.error_handler_quiet, String.valueOf(cmd.isErrorHandlerQuiet()));
                }


                final String shemail = cmd.getSuccessHandlerNotifyEmail();
                writeCommandProperty(shemail, Modules.success_handler_notify_email, cmdRes, mod, modRes);
                final String shsubject = cmd.getSuccessHandlerNotifySubject();
                writeCommandProperty(shsubject, Modules.success_handler_notify_subject, cmdRes, mod, modRes);
                final String shmessagefile = cmd.getSuccessHandlerNotifyMessagefile();
                writeCommandProperty(shmessagefile, Modules.success_handler_notify_messagefile, cmdRes, mod, modRes);


            }
            cmdRes.addProperty(Modules.thread_count, new Integer(cmd.getThreadCount()));

            Seq s = mod.createSeq();

            cmdRes.addProperty(Modules.workflow_commands, s);

            for (Iterator i = cmd.getWorkflowCommands().iterator(); i.hasNext();) {
                String cmduri = (String) i.next();
                String turi=cmduri;

                if (!availableCommands.contains(cmduri)) {
                    //uri points to nonexistant CMD.
                    //we will try to resolve with the commandUris map if available
                    logger.debug("Workflow entry invalid, checking options: " + turi);
                    if (null != commandUris && null != commandUris.get(cmduri)) {
                        cmduri = (String) commandUris.get(cmduri);
                        logger.debug("Workflow entry invalid, using URI: " + cmduri);
                    }
                }
                if (null != cmduri && availableCommands.contains(cmduri) ) {
                    Resource cres = mod.getResource(cmduri);
                    s.add(cres);
                }else {
                    logger.warn("The Workflow contained an invalid command URI: " + turi+", skipping it.");
                }
            }

            modRes.addProperty(Modules.commands, cmdRes);
        } else if (cmd.getCommandType().equals(CommandDesc.DISPATCHCOMMAND_TYPE)) {
            cmdRes = mod.createResource(newCmdUri, Modules.DispatchCommand);
            cmdRes.addProperty(RDFS.label, cmd.getName());
            cmdRes.addProperty(RDFS.comment, cmd.getDescription());
            String htype = cmd.getErrorHandlerType();
            if (htype != null
                    && (htype.equals(CommandDesc.ERROR_HANDLER_HANDLER)
                    || htype.equals(CommandDesc.ERROR_HANDLER_FAIL)
                    || htype.equals(CommandDesc.ERROR_HANDLER_IGNORE))) {

                cmdRes.addProperty(Modules.error_handler_type, cmd.getErrorHandlerType());

                if (htype.equals(CommandDesc.ERROR_HANDLER_HANDLER)) {

                    if (null != cmd.getErrorHandlerPrompt()
                            && !"".equals(cmd.getErrorHandlerPrompt().trim())) {
                        cmdRes.addProperty(Modules.error_handler_prompt_message, cmd.getErrorHandlerPrompt());
                    }

                    if (null != cmd.getErrorHandlerCommandURI()
                            && !"".equals(cmd.getErrorHandlerCommandURI().trim())) {

                        String errUri = cmd.getErrorHandlerCommandURI();
                        Resource errCmdRes = ResourceFactory.createResource(errUri);
                        if(!availableCommands.contains(errUri) ) {
                            //uri points to nonexistant CMD.
                            //we will try to resolve with the commandUris map if available
                            logger.debug("errorHandler invalid, checking options: " + errUri);
                            if (null != commandUris && null != commandUris.get(errUri)) {
                                errUri = (String) commandUris.get(errUri);
                                errCmdRes = ResourceFactory.createResource(errUri);
                                logger.debug("errorHandler invalid, found URI: " + errUri);
                            }
                        }
                        if(null!=errUri && availableCommands.contains(errUri)){
                            cmdRes.addProperty(Modules.error_handler_command, errCmdRes);
                        }else {
                            logger.warn("The Error Handler command for the workflow was configured with URI: "
                                        + cmd.getErrorHandlerCommandURI()
                                        + ", but there is no valid Command with this URI.");
                        }

                    }

                    if (null != cmd.getErrorHandlerNotifyEmail()
                            && !"".equals(cmd.getErrorHandlerNotifyEmail().trim())) {

                        cmdRes.addProperty(Modules.error_handler_notify_email, cmd.getErrorHandlerNotifyEmail());
                    }
                    if (null != cmd.getErrorHandlerNotifySubject()
                        && !"".equals(cmd.getErrorHandlerNotifySubject().trim())) {

                        cmdRes.addProperty(Modules.error_handler_notify_subject, cmd.getErrorHandlerNotifySubject());
                    }
                    if (null != cmd.getErrorHandlerNotifyMessagefile()
                        && !"".equals(cmd.getErrorHandlerNotifyMessagefile().trim())) {

                        cmdRes.addProperty(Modules.error_handler_notify_messagefile, cmd.getErrorHandlerNotifyMessagefile());
                    }

                    if (null != cmd.getErrorHandlerReportMessage() && !"".equals(cmd.getErrorHandlerReportMessage())) {
                        cmdRes.addProperty(Modules.error_handler_report_message, cmd.getErrorHandlerReportMessage());
                    }

                    cmdRes.addProperty(Modules.error_handler_quiet, String.valueOf(cmd.isErrorHandlerQuiet()));
                }


                final String shemail = cmd.getSuccessHandlerNotifyEmail();
                writeCommandProperty(shemail, Modules.success_handler_notify_email, cmdRes, mod, modRes);
                final String shsubject = cmd.getSuccessHandlerNotifySubject();
                writeCommandProperty(shsubject, Modules.success_handler_notify_subject, cmdRes, mod, modRes);
                final String shmessagefile = cmd.getSuccessHandlerNotifyMessagefile();
                writeCommandProperty(shmessagefile, Modules.success_handler_notify_messagefile, cmdRes, mod, modRes);


            }
            cmdRes.addProperty(Modules.thread_count, new Integer(cmd.getThreadCount()));

            //add DispatchCommand options
            if(cmd instanceof DispatchCommandDesc) {
                DispatchCommandDesc dcmd = (DispatchCommandDesc) cmd;
                if (null != dcmd.getThreadCountAttribute()) {
                    cmdRes.addProperty(Modules.dispatch_thread_count_attribute, dcmd.getThreadCountAttribute());
                }
                if(null!=dcmd.getDispatchCommand()){
                    cmdRes.addProperty(Modules.dispatch_command, dcmd.getDispatchCommand());
                }
                if(null!=dcmd.getRequireMatchAttribute()){
                    cmdRes.addProperty(Modules.dispatch_require_match_attribute, dcmd.getRequireMatchAttribute());
                }else{
                    cmdRes.addProperty(Modules.dispatch_require_match, dcmd.isRequireMatch());
                }
                if(null!=dcmd.getDispatchTargetType()){
                    cmdRes.addProperty(Modules.dispatch_target_type, dcmd.getDispatchTargetType());
                }else{
                    //???
                }
                if(null!=dcmd.getDispatchOptionsAttribute()){
                    cmdRes.addProperty(Modules.dispatch_options_attribute, dcmd.getDispatchOptionsAttribute());
                }
                if(null!=dcmd.getDispatchOptions()){
                    cmdRes.addProperty(Modules.dispatch_options, dcmd.getDispatchOptions());
                }
                if(null!=dcmd.getResourceName()){
                    cmdRes.addProperty(Modules.dispatch_resource_name, dcmd.getResourceName());
                }
                if(null!=dcmd.getResourceNameAttribute()){
                    cmdRes.addProperty(Modules.dispatch_resource_name_attribute, dcmd.getResourceNameAttribute());
                }
                if(null!=dcmd.getResourceType()){
                    cmdRes.addProperty(Modules.dispatch_resource_type, dcmd.getResourceType());
                }
                if(null!=dcmd.getResourceTypeAttribute()){
                    cmdRes.addProperty(Modules.dispatch_resource_type_attribute, dcmd.getResourceTypeAttribute());
                }
                if(DispatchCommandDesc.DISPATCH_DEPENDENCIES.equals(dcmd.getDispatchTargetType())){
                    cmdRes.addProperty(Modules.dispatch_resource_order, dcmd.getResourceOrder());
                    if(null!=dcmd.getResourceOrderAttribute()){
                        cmdRes.addProperty(Modules.dispatch_resource_order_attribute, dcmd.getResourceOrderAttribute());
                    }
                }
                if(null!=dcmd.getSortKey()){
                    cmdRes.addProperty(Modules.dispatch_sortkey, dcmd.getSortKey());
                }
                if(null!=dcmd.getSortKeyAttribute()){
                    cmdRes.addProperty(Modules.dispatch_sortkey_attribute, dcmd.getSortKeyAttribute());
                }
                if(null!=dcmd.getSortOrder()){
                    cmdRes.addProperty(Modules.dispatch_sortorder, dcmd.getSortOrder());
                }
                if(null!=dcmd.getSortOrderAttribute()){
                    cmdRes.addProperty(Modules.dispatch_sortorder_attribute, dcmd.getSortOrderAttribute());
                }
                if(null!=dcmd.getDispatchStrategy()){
                    cmdRes.addProperty(Modules.dispatch_strategy, dcmd.getDispatchStrategy());
                }
                if(null!=dcmd.getDispatchStrategyAttribute()){
                    cmdRes.addProperty(Modules.dispatch_strategy_attribute, dcmd.getDispatchStrategyAttribute());
                }

            }else {
                throw new IllegalArgumentException(
                    "Cannot create DispatchCommand: desc instance is not of the correct type (expected DispatchCommandDesc): "
                    + cmd.getClass().getName());
            }

            modRes.addProperty(Modules.commands, cmdRes);
        } else {
            throw new IllegalArgumentException("Command type unrecognized: " + cmd.getCommandType());
        }

        // add CLI options
        Seq seq = mod.createSeq();
        if (null != cmd.getCommandlineOptions()) {
            addOptions(mod, seq, (CLIOption[]) cmd.getCommandlineOptions()
                .toArray(new CLIOption[cmd.getCommandlineOptions().size()]));
        }
        if(cmd.isStaticAccess()) {
            cmdRes.addProperty(Modules.is_static, true);
        }
        cmdRes.addProperty(Modules.cli_options, seq);
        cmdRes.addProperty(Modules.uses_options, cmd.isCommandlineOptionsEnabled());

        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        cal.setTimeInMillis(0);
        cmdRes.addProperty(Modules.last_handler_generated, mod.createTypedLiteral(cal));
        if (cmd.isPrivateAccess()) {
            cmdRes.addProperty(Modules.access_level, "private");
        }
        return cmdRes.getURI();
    }

    /**
     * Creates a duplicate of the inherited command with the same name.
     *
     * @param maprefUri
     * @param commandName
     * @throws MbuilderException
     */
    public void overrideModuleCommand(String maprefUri, String commandName) throws MbuilderException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        String newCmdUri;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }
            Resource res = mod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            InheritedCommandsQuery query = new InheritedCommandsQuery(this, mod, maprefUri);
            Collection rescol = query.exec();
            HashMap cmds = new HashMap();
            HashSet cmdUrisCol = new HashSet();
            for (Iterator rescoli = rescol.iterator(); rescoli.hasNext();) {
                CommandMapRef cmdMapRef = (CommandMapRef) rescoli.next();
                cmds.put(cmdMapRef.getName().toLowerCase(), cmdMapRef);
                cmdUrisCol.add(cmdMapRef.getMaprefUri());
            }
            if (!cmds.containsKey(commandName.toLowerCase())) {
                throw new MbuilderException("There is no inherited command with the name: " + commandName);
            }

            CommandMapRef cmd = (CommandMapRef) cmds.get(commandName.toLowerCase());
            if (null != cmd.getOverriddenModuleURI() && maprefUri.equals(cmd.getOwnerModuleURI())) {
                throw new MbuilderException("The command has already been overridden.");
            }
            newCmdUri = createCommandResource(mod, res, cmd, cmdUrisCol);


            getLockAccess().changedItem(res);
            commit = true;

        } catch (DepoException e) {
            throw new MbuilderException("Unable to add command: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    public String addModuleCommand(String maprefUri, CommandDesc desc) throws MbuilderException {
        verifyNewName(desc.getName());
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        String newCmdUri;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }

            Resource res = mod.getResource(maprefUri);
            getKnowledgeMap().assertHistoryLock(mod, res, true);
            HashMap cmds = new HashMap();
            InheritedCommandsQuery.getCommands(mod, maprefUri, cmds, maprefUri);
            if (cmds.containsKey(desc.getName().toLowerCase())) {
                throw new MbuilderException("There is already a command with the name: " + desc.getName());
            }
            InheritedCommandsQuery q = new InheritedCommandsQuery(this,mod, maprefUri);
            Collection commands = q.exec();
            HashSet cmdUrisCol = new HashSet();
            HashMap names = new HashMap();
            for (Iterator i = commands.iterator(); i.hasNext();) {
                CommandMapRef cmd = (CommandMapRef) i.next();
                cmdUrisCol.add(cmd.getMaprefUri());
                names.put(cmd.getName(), cmd.getMaprefUri());
            }
            newCmdUri = createCommandResource(mod, res, desc, cmdUrisCol, null, names);
            getLockAccess().changedItem(res);
            commit = true;

        } catch (DepoException e) {
            throw new MbuilderException("Unable to add command: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
        //return getModule(maprefUri);
        return newCmdUri;
    }

    /**
     * Copy a command with a new name
     * @param maprefUri the module URI
     * @param commandUri the original command URI
     * @param newCommandName the new command Name
     * @param newCommandDescription
     * @return the new command URI
     * @throws MbuilderException
     */
    public String copyModuleCommand(String maprefUri,
                                    String commandUri,
                                    final String newCommandName,
                                    final String newCommandDescription) throws MbuilderException {
        verifyNewName(newCommandName);
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        String newCmdUri;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }
            Resource res = mod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            InheritedCommandsQuery query = new InheritedCommandsQuery(this, mod, maprefUri);
            Collection rescol = query.exec();
            HashSet cmdUrisCol = new HashSet();
            HashSet ownedCommands = new HashSet();
            CommandMapRef origCommand=null;
            //iterate through all commands
            for (Iterator rescoli = rescol.iterator(); rescoli.hasNext();) {
                CommandMapRef cmdMapRef = (CommandMapRef) rescoli.next();
                cmdUrisCol.add(cmdMapRef.getMaprefUri());
                //if the command is owned by this module then
                if(cmdMapRef.getOwnerModuleURI().equals(maprefUri)) {
                    //store the name
                    ownedCommands.add(cmdMapRef.getName().toLowerCase());
                    //if the command is the one being copied, then store it
                    if (commandUri.equals(cmdMapRef.getMaprefUri())) {
                        origCommand = cmdMapRef;
                    }
                }
            }
            //if we saw an owned command with the same name
            if (ownedCommands.contains(newCommandName.toLowerCase())) {
                throw new MbuilderException("There is already a command in the module with the name: " + newCommandName);
            }

            //if no command matching the original URI was found
            if(null==origCommand) {
                throw new MbuilderException("No command found with URI: " + commandUri);
            }
            final CommandMapRef myorigCommand=origCommand;
            DispatchCommandMapRef origDispatch=null;
            if(myorigCommand instanceof DispatchCommandMapRef) {
                origDispatch = (DispatchCommandMapRef) myorigCommand;
            }
            final DispatchCommandMapRef myorigdispatch = origDispatch;
            CommandDesc desc = new DispatchCommandDesc(){

                public String getName() {
                    return newCommandName;
                }

                public String getMaprefUri() {
                    return null;
                }

                public String getDescription() {
                    return newCommandDescription;
                }

                public String getExecutionString() {
                    return myorigCommand.getExecutionString();
                }

                public String getArgumentString() {
                    return myorigCommand.getArgumentString();
                }

                public boolean isExecutionDaemonized() {
                    return myorigCommand.isExecutionDaemonized();
                }

                public String getCommandType() {
                    return myorigCommand.getCommandType();
                }

                public Collection getWorkflowCommands() {
                    return myorigCommand.getWorkflowCommands();
                }

                public String getErrorHandlerType() {
                    return myorigCommand.getErrorHandlerType();
                }

                public String getErrorHandlerPrompt() {
                    return myorigCommand.getErrorHandlerPrompt();
                }

                public String getErrorHandlerNotifyEmail() {
                    return myorigCommand.getErrorHandlerNotifyEmail();
                }

                public String getErrorHandlerNotifySubject() {
                    return myorigCommand.getErrorHandlerNotifySubject();
                }

                public String getErrorHandlerNotifyMessagefile() {
                    return myorigCommand.getErrorHandlerNotifyMessagefile();
                }

                public String getErrorHandlerCommandURI() {
                    return myorigCommand.getErrorHandlerCommandURI();
                }

                public String getErrorHandlerReportMessage() {
                    return myorigCommand.getErrorHandlerReportMessage();
                }

                public boolean isPrivateAccess() {
                    return myorigCommand.isPrivateAccess();
                }

                public boolean isStaticAccess() {
                    return myorigCommand.isStaticAccess();
                }


                public Date getLastHandlerGenerationDate() {
                    return myorigCommand.getLastHandlerGenerationDate();
                }

                public boolean isCommandlineOptionsEnabled() {
                    return myorigCommand.isCommandlineOptionsEnabled();
                }

                public Collection<CLIOption> getCommandlineOptions() {
                    return myorigCommand.getCommandlineOptions();
                }

                public int getThreadCount() {
                    return myorigCommand.getThreadCount();
                }

                public boolean isErrorHandlerQuiet() {
                    return myorigCommand.isErrorHandlerQuiet();
                }

                public String getSuccessHandlerNotifyEmail() {
                    return myorigCommand.getSuccessHandlerNotifyEmail();
                }

                public String getSuccessHandlerNotifySubject() {
                    return myorigCommand.getSuccessHandlerNotifySubject();
                }

                public String getSuccessHandlerNotifyMessagefile() {
                    return myorigCommand.getSuccessHandlerNotifyMessagefile();
                }

                public String getDispatchCommand() {
                    return null != myorigdispatch ? myorigdispatch.getDispatchCommand() : null;
                }

                public boolean isRequireMatch() {
                    return null != myorigdispatch ? myorigdispatch.isRequireMatch() : false;
                }

                public String getRequireMatchAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getRequireMatchAttribute() : null;
                }

                public String getSortOrder() {
                    return null != myorigdispatch ? myorigdispatch.getSortOrder() : null;
                }

                public String getSortOrderAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getSortOrderAttribute() : null;
                }

                public String getSortKey() {
                    return null != myorigdispatch ? myorigdispatch.getSortKey() : null;
                }

                public String getSortKeyAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getSortKeyAttribute() : null;
                }

                public String getDispatchStrategy() {
                    return null != myorigdispatch ? myorigdispatch.getDispatchStrategy() : null;
                }

                public String getDispatchStrategyAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getDispatchStrategyAttribute() : null;
                }

                public String getDispatchOptions() {
                    return null != myorigdispatch ? myorigdispatch.getDispatchOptions() : null;
                }

                public String getDispatchOptionsAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getDispatchOptionsAttribute() : null;
                }

                public String getDispatchTargetType() {
                    return null != myorigdispatch ? myorigdispatch.getDispatchTargetType() : null;
                }

                public String getResourceName() {
                    return null != myorigdispatch ? myorigdispatch.getResourceName() : null;
                }

                public String getResourceNameAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getResourceNameAttribute() : null;
                }

                public String getResourceType() {
                    return null != myorigdispatch ? myorigdispatch.getResourceType() : null;
                }

                public String getResourceTypeAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getResourceTypeAttribute() : null;
                }

                public String getResourceOrder() {
                    return null != myorigdispatch ? myorigdispatch.getResourceOrder() : null;
                }

                public String getResourceOrderAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getResourceOrderAttribute() : null;
                }

                public String getThreadCountAttribute() {
                    return null != myorigdispatch ? myorigdispatch.getThreadCountAttribute() : null;
                }
            };
            newCmdUri = createCommandResource(mod, res, desc, cmdUrisCol);


            getLockAccess().changedItem(res);
            commit = true;

        } catch (DepoException e) {
            throw new MbuilderException("Unable to add command: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return newCmdUri;
    }
    /**
     * Get the model for the given module
     *
     * @param maprefUri URI of the module
     * @param input     model to add statements to
     * @return the input model
     * @throws MbuilderException
     */
    public Model getModuleModel(String maprefUri, Model input) throws MbuilderException {
        Model mod = getLockAccess().readlockModel();
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }
            Resource res = mod.getResource(maprefUri);
            Collection stmts = getPlugin().getModuleRevisionItemStrategyInstance().getStatements(res, null);
            input.add(new ArrayList(stmts));
            return input;
        } finally {
            getLockAccess().unlockModel();
        }

    }

    /**
     * get the model including statements for aall the given modules
     *
     * @param uris  collection of URIs of the modules
     * @param input model to add statements to
     * @return the input model
     * @throws MbuilderException
     */
    public Model getModuleModel(Collection uris, Model input) throws MbuilderException {
        Model mod = getLockAccess().readlockModel();
        try {
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                getModuleModel(uri, input);
            }
            return input;
        } finally {
            getLockAccess().unlockModel();
        }

    }


    /**
     * Set the last handler generation time for a command.
     *
     * @param maprefUri  the module URI
     * @param commandUri the command URI
     * @throws MbuilderException
     */
    public void setModuleCommandHandlerGenerationTime(String maprefUri, String commandUri, Date when)
            throws MbuilderException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }

            Resource res = mod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            Resource cmd = mod.getResource(commandUri);
            if (res.hasProperty(Modules.commands, cmd)) {
                if (cmd.hasProperty(Modules.last_handler_generated)) {
                    cmd.removeAll(Modules.last_handler_generated);
                }
                Calendar cal = GregorianCalendar.getInstance(TimeZone.getTimeZone("GMT"));
                cal.setTime(when == null ? new Date(0) : when);
                cmd.addProperty(Modules.last_handler_generated, mod.createTypedLiteral(cal));
                commit = true;
            } else {
                throw new MbuilderException("The command (" + commandUri + ") does not belong to the module: " + maprefUri);
            }
        } catch (DepoException e) {
            throw new MbuilderException("Unable to modify module: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Change the type of a command.
     *
     * @param maprefUri
     * @param commandUri
     * @param desc       the command desc
     * @return
     * @throws MbuilderException
     */
    public Module changeModuleCommandType(String maprefUri, String commandUri, CommandDesc desc) throws MbuilderException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }

            Resource res = mod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            Resource cmd = mod.getResource(commandUri);
            if (!res.hasProperty(Modules.commands, cmd)) {
                throw new MbuilderException("Specified command URI is not a command of the given module: "
                        + commandUri);
            }

            Resource typeres = cmd.getRequiredProperty(RDF.type).getResource();
            if (desc.getCommandType() == null || desc.getCommandType().equals(CommandDesc.COMMAND_TYPE)) {
                if (typeres.equals(Modules.Command)) {
                    throw new MbuilderException("Command is already a Shell command type");
                }
                cmd.getProperty(RDF.type).changeObject(Modules.Command);
            } else if (desc.getCommandType().equals(CommandDesc.ANTCOMMAND_TYPE)) {
                if (typeres.equals(Modules.AntCommand)) {
                    throw new MbuilderException("Command is already an Ant command type");
                }
                cmd.getProperty(RDF.type).changeObject(Modules.AntCommand);
            } else if (desc.getCommandType().equals(CommandDesc.BSFCOMMAND_TYPE)) {
                if (typeres.equals(Modules.BsfCommand)) {
                    throw new MbuilderException("Command is already an BSF command type");
                }
                cmd.getProperty(RDF.type).changeObject(Modules.BsfCommand);
            } else if (desc.getCommandType().equals(CommandDesc.WORKFLOWCOMMAND_TYPE)) {
                if (typeres.equals(Modules.WorkflowCommand)) {
                    throw new MbuilderException("Command is already a Workflow command type");
                }
                cmd.getProperty(RDF.type).changeObject(Modules.WorkflowCommand);
            }else if (desc.getCommandType().equals(CommandDesc.DISPATCHCOMMAND_TYPE)) {
                if (typeres.equals(Modules.DispatchCommand)) {
                    throw new MbuilderException("Command is already a Workflow command type");
                }
                cmd.getProperty(RDF.type).changeObject(Modules.DispatchCommand);
            }

            commit = true;
            return updateModuleCommand(maprefUri, commandUri, desc);
        } catch (DepoException e) {
            throw new MbuilderException("Unable to modify command: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Update a command definition.
     *
     * @param maprefUri  the module URI
     * @param commandUri the command URI
     * @param desc       the new command description
     * @return the updated module
     * @throws MbuilderException
     */
    public Module updateModuleCommand(String maprefUri, String commandUri, CommandDesc desc) throws MbuilderException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }

            Resource res = mod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            Resource cmd = mod.getResource(commandUri);
            String origCmdName = null;
            if(cmd.hasProperty(RDFS.label)) {
                origCmdName = cmd.getRequiredProperty(RDFS.label).getString();
            }
            if (res.hasProperty(Modules.commands, cmd)) {
                InheritedCommandsQuery query = new InheritedCommandsQuery(this, mod, maprefUri);
                Collection c = query.exec();

                String newName = desc.getName();
                if (null != newName
                    && null != origCmdName
                    && !origCmdName.equals(newName)) {
                    //renaming the command so check if the command is inherited, in which case fail
                    for (Iterator i = c.iterator(); i.hasNext();) {
                        CommandMapRef cmr2 = (CommandMapRef) i.next();
                        if (cmr2.getName().equals(origCmdName) && null != cmr2.getOverriddenModuleURI()) {
                            throw new MbuilderException(
                                "Cannot rename a command that overrides an inherited command: '" + origCmdName
                                + "' changed to '" + newName + "'");
                        }
                    }
                }
                if (newName != null && (!cmd.hasProperty(RDFS.label) || !cmd.hasProperty(RDFS.label, newName))) {

                    HashMap cmds = new HashMap();
                    InheritedCommandsQuery.getCommands(mod, maprefUri, cmds, maprefUri);
                    if (cmds.containsKey(newName.toLowerCase())) {
                        CommandMapRef cmr = (CommandMapRef) cmds.get(newName.toLowerCase());
                        if (!cmr.getMaprefUri().equals(commandUri)) {
                            throw new MbuilderException("There is already a command with the name: " + desc.getName());
                        }
                    }

                    if (updateProperty(cmd, newName, RDFS.label)) {
                        getLockAccess().changedItem(res);
                    }
                }
                if (updateProperty(cmd, desc.getDescription(), RDFS.comment)) {
                    getLockAccess().changedItem(res);
                }
                if (!desc.isPrivateAccess() && cmd.hasProperty(Modules.access_level, "private")) {
                    //remove private access.
                    cmd.removeAll(Modules.access_level);
                    getLockAccess().changedItem(res);
                } else if (desc.isPrivateAccess() && !cmd.hasProperty(Modules.access_level, "private")) {
                    //make the command private. it must not override a parent module's definition
                    InheritedCommandsQuery q = new InheritedCommandsQuery(this,
                            mod,
                            maprefUri,
                            cmd.getProperty(RDFS.label).getString());
                    Collection cmds = q.exec();
                    HashMap cmdMap = new HashMap();
                    for (Iterator i = cmds.iterator(); i.hasNext();) {
                        CommandMapRef cmr = (CommandMapRef) i.next();
                        cmdMap.put(cmr.getMaprefUri(), cmr);
                    }
                    CommandMapRef foundCmd = (CommandMapRef) cmdMap.get(commandUri);
                    if (null == foundCmd) {
                        throw new MbuilderException("Couldn't find command " + commandUri + " with name "
                                + cmd.getProperty(RDFS.label).getString());
                    }
                    if (foundCmd.getOverriddenModuleURI() != null) {
                        throw new MbuilderException("Cannot set the command's Access level to private: it overrides a parent module's command named "
                                + cmd.getProperty(RDFS.label).getString());
                    } else {
                        if (cmd.hasProperty(Modules.access_level)) {
                            mod.remove(cmd.getProperty(Modules.access_level));
                        }
                        cmd.addProperty(Modules.access_level, "private");
                        getLockAccess().changedItem(res);
                    }

                }
                if (updateProperty(cmd, desc.isStaticAccess(), Modules.is_static)) {
                    getLockAccess().changedItem(res);
                }
                if (cmd.hasProperty(RDF.type, Modules.Command)) {
                    if (updateProperty(cmd, desc.getExecutionString(), Types.executionString)) {
                        getLockAccess().changedItem(res);
                    }
                    if (updateProperty(cmd, desc.getArgumentString(), Types.argumentString)) {
                        getLockAccess().changedItem(res);
                    }
                    if(updateProperty(cmd,desc.isExecutionDaemonized(),Modules.daemonize_execution)){
                        getLockAccess().changedItem(res);
                    }
                } else if (cmd.hasProperty(RDF.type, Modules.AntCommand)) {

                } else if (cmd.hasProperty(RDF.type, Modules.BsfCommand)) {

                } else if (cmd.hasProperty(RDF.type, Modules.WorkflowCommand)) {
                    String htype = desc.getErrorHandlerType();
                    if (updateProperty(cmd,
                                       desc.getErrorHandlerType(),
                                       Modules.error_handler_type)) {
                        getLockAccess().changedItem(res);
                    }
                    if (cmd.hasProperty(Modules.error_handler_type)) {
                        htype = cmd.getProperty(Modules.error_handler_type).getString();
                        if (CommandDesc.ERROR_HANDLER_HANDLER.equals(htype)) {
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerPrompt(),
                                               Modules.error_handler_prompt_message, true)) {
                                getLockAccess().changedItem(res);
                            }

                            String hcmduri = desc.getErrorHandlerCommandURI();
                            if (updateProperty(cmd,
                                               null == hcmduri ? null : mod.getResource(hcmduri),
                                               Modules.error_handler_command, true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerNotifyEmail(),
                                               Modules.error_handler_notify_email, true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerNotifySubject(),
                                               Modules.error_handler_notify_subject, true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerNotifyMessagefile(),
                                               Modules.error_handler_notify_messagefile, true)) {
                                getLockAccess().changedItem(res);
                            }


                            if (updateProperty(cmd,
                                               desc.getErrorHandlerReportMessage(),
                                               Modules.error_handler_report_message, true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.isErrorHandlerQuiet(),
                                               Modules.error_handler_quiet)) {
                                getLockAccess().changedItem(res);
                            }
                        }
                        if (updateProperty(cmd,
                                           desc.getSuccessHandlerNotifyEmail(),
                                           Modules.success_handler_notify_email, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd,
                                           desc.getSuccessHandlerNotifySubject(),
                                           Modules.success_handler_notify_subject, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd,
                                           desc.getSuccessHandlerNotifyMessagefile(),
                                           Modules.success_handler_notify_messagefile, true)) {
                            getLockAccess().changedItem(res);
                        }
                    }
                    Collection wfuris = desc.getWorkflowCommands();
                    if (null != wfuris) {
                        Seq ns = mod.createSeq();
                        for (Iterator i = wfuris.iterator(); i.hasNext();) {
                            String wfuri = (String) i.next();
                            Resource wf = mod.getResource(wfuri);
                            if (wf.hasProperty(RDF.type) && resourceHasValidCommandType(wf)) {
                                ns.add(wf);
                            }
                        }

                        if (cmd.hasProperty(Modules.workflow_commands)) {
                            Seq s = cmd.getProperty(Modules.workflow_commands).getSeq();
                            mod.remove(cmd.getProperty(Modules.workflow_commands));
                            s.removeProperties();
                        }
                        cmd.addProperty(Modules.workflow_commands, ns);

                        getLockAccess().changedItem(res);

                    }

                    if (desc.getThreadCount() >= 1
                        && updateProperty(cmd, desc.getThreadCount(), Modules.thread_count)) {
                        getLockAccess().changedItem(res);
                    }
                } else if (cmd.hasProperty(RDF.type, Modules.DispatchCommand)) {
                    String htype = desc.getErrorHandlerType();
                    if (updateProperty(cmd,
                                       desc.getErrorHandlerType(),
                                       Modules.error_handler_type)) {
                        getLockAccess().changedItem(res);
                    }
                    if (cmd.hasProperty(Modules.error_handler_type)) {
                        htype = cmd.getProperty(Modules.error_handler_type).getString();
                        if (CommandDesc.ERROR_HANDLER_HANDLER.equals(htype)) {
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerPrompt(),
                                               Modules.error_handler_prompt_message, true)) {
                                getLockAccess().changedItem(res);
                            }
                            String hcmduri = desc.getErrorHandlerCommandURI();
                            if (updateProperty(cmd,
                                               null==hcmduri?null: mod.getResource(hcmduri),
                                               Modules.error_handler_command, true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerNotifyEmail(),
                                               Modules.error_handler_notify_email, true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerNotifySubject(),
                                               Modules.error_handler_notify_subject,true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerNotifyMessagefile(),
                                               Modules.error_handler_notify_messagefile,true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.getErrorHandlerReportMessage(),
                                               Modules.error_handler_report_message,true)) {
                                getLockAccess().changedItem(res);
                            }
                            if (updateProperty(cmd,
                                               desc.isErrorHandlerQuiet(),
                                               Modules.error_handler_quiet)) {
                                getLockAccess().changedItem(res);
                            }
                        }
                        if (updateProperty(cmd,
                                           desc.getSuccessHandlerNotifyEmail(),
                                           Modules.success_handler_notify_email,true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd,
                                           desc.getSuccessHandlerNotifySubject(),
                                           Modules.success_handler_notify_subject, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd,
                                           desc.getSuccessHandlerNotifyMessagefile(),
                                           Modules.success_handler_notify_messagefile, true)) {
                            getLockAccess().changedItem(res);
                        }
                    }
                    if(desc instanceof DispatchCommandDesc) {
                        DispatchCommandDesc ddesc = (DispatchCommandDesc) desc;
                        if (updateProperty(cmd, ddesc.getDispatchCommand(), Modules.dispatch_command)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getDispatchOptions(), Modules.dispatch_options, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getDispatchOptionsAttribute(), Modules.dispatch_options_attribute,
                                true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getDispatchStrategy(), Modules.dispatch_strategy, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getDispatchStrategyAttribute(), Modules.dispatch_strategy_attribute,
                                true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getDispatchTargetType(), Modules.dispatch_target_type)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getSortKey(), Modules.dispatch_sortkey, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getSortKeyAttribute(), Modules.dispatch_sortkey_attribute, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getSortOrder(), Modules.dispatch_sortorder, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getSortOrderAttribute(), Modules.dispatch_sortorder_attribute,
                                true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getResourceName(), Modules.dispatch_resource_name, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getResourceNameAttribute(), Modules.dispatch_resource_name_attribute,
                                true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getResourceType(), Modules.dispatch_resource_type, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getResourceTypeAttribute(), Modules.dispatch_resource_type_attribute,
                                true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getResourceOrder(), Modules.dispatch_resource_order, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getResourceOrderAttribute(), Modules.dispatch_resource_order_attribute, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.isRequireMatch(), Modules.dispatch_require_match)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getRequireMatchAttribute(), Modules.dispatch_require_match_attribute, true)) {
                            getLockAccess().changedItem(res);
                        }
                        if (updateProperty(cmd, ddesc.getThreadCountAttribute(), Modules.dispatch_thread_count_attribute,
                                true)) {
                            getLockAccess().changedItem(res);
                        }
                    }else {
                        throw new MbuilderException("Expected DispatchCommandDesc: " + desc.getClass().getName());
                    }

                    if (desc.getThreadCount() >= 1
                        && updateProperty(cmd, desc.getThreadCount(), Modules.thread_count)) {
                        getLockAccess().changedItem(res);
                    }
                }
                commit = true;
            } else {
                throw new MbuilderException("The Module " + rdfslabel(res) + " has no command with uri " + commandUri);
            }
        } catch (DepoException e) {
            throw new MbuilderException("Unable to modify command: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return getModule(maprefUri);
    }

    /**
     * Update the specified property for the given rdf resource, and return true if the property was changed/added.
     * @param resource resource to modify
     * @param value value to set
     * @param property property to change
     * @return true if the property was modified or added, false if it was not modified or the value was null
     */
    private boolean updateProperty(Resource resource, String value, final Property property) {
        return updateProperty(resource, value, property, false);
    }

    /**
     * Update the specified property for the given rdf resource, and return true if the property was changed/added.
     * @param resource resource to modify
     * @param value value to set
     * @param property property to change
     * @return true if the property was modified or added, false if it was not modified or the value was null
     */
    private boolean updateProperty(Resource resource, String value, final Property property, boolean clearOnNull) {
        Model mod = resource.getModel();
        if (null != value && !"".equals(value) && (!resource.hasProperty(property)
                             || !resource.hasProperty(property, value))) {

            if (resource.hasProperty(property)) {
                mod.remove(resource.getProperty(property));
            }
            resource.addProperty(property, value);
            return true;
        } else if (clearOnNull && (null == value || "".equals(value.trim())) && resource.hasProperty(property)) {
            mod.remove(resource.getProperty(property));
            return true;
        }
        return false;
    }


    /**
     * Update the specified property for the given rdf resource, and return true if the property was changed/added.
     *
     * @param resource resource to modify
     * @param value    resource value to set
     * @param property property to change
     *
     * @return true if the property was modified or added, false if it was not modified or the value was null
     */
    private boolean updateProperty(Resource resource, Resource value, final Property property) {
        return updateProperty(resource, value, property, false);
    }

    /**
     * Update the specified property for the given rdf resource, and return true if the property was changed/added.
     *
     * @param resource resource to modify
     * @param value    resource value to set
     * @param property property to change
     *
     * @return true if the property was modified or added, false if it was not modified or the value was null
     */
    private boolean updateProperty(Resource resource, Resource value, final Property property, boolean clearOnNull) {
        Model mod = resource.getModel();
        if (null != value && (!resource.hasProperty(property)
                              || !resource.hasProperty(property, value))) {

            if (resource.hasProperty(property)) {
                mod.remove(resource.getProperty(property));
            }
            resource.addProperty(property, value);
            return true;
        } else if (clearOnNull && null == value  && resource.hasProperty(property)) {
            mod.remove(resource.getProperty(property));
            return true;
        }
        return false;
    }
    /**
     * Update the specified property for the given rdf resource, and return true if the property was changed/added.
     * @param resource resource to modify
     * @param value boolean value to set
     * @param property property to change
     * @return true if the property was modified or added, false if it was not modified or the value was null
     */
    private boolean updateProperty(Resource resource, boolean value, final Property property) {
        Model mod = resource.getModel();
        if ( (!resource.hasProperty(property)
                             || !resource.hasProperty(property, value))) {

            if (resource.hasProperty(property)) {
                mod.remove(resource.getProperty(property));
            }
            resource.addProperty(property, value);
            return true;
        }
        return false;
    }
    /**
     * Update the specified property for the given rdf resource, and return true if the property was changed/added.
     * @param resource resource to modify
     * @param value integer value to set
     * @param property property to change
     * @return true if the property was modified or added, false if it was not modified or the value was null
     */
    private boolean updateProperty(Resource resource, int value, final Property property) {
        Model mod = resource.getModel();
        if ( (!resource.hasProperty(property)
                             || !resource.hasProperty(property, new Integer(value)))) {

            if (resource.hasProperty(property)) {
                mod.remove(resource.getProperty(property));
            }
            resource.addProperty(property, new Integer(value));
            return true;
        }
        return false;
    }

    private void writeCommandProperty(final String value, final Property property,
                                      final Resource cmd, final Model model, final Resource resource) {
        if (null != value && (!cmd.hasProperty(property) || !cmd.hasProperty(property, value))) {
            if (cmd.hasProperty(property)) {
                model.remove(cmd.getProperty(property));
            }
            if (!"".equals(value.trim())) {
                cmd.addProperty(property, value);
            }
            getLockAccess().changedItem(resource);
        } else if ((null == value || "".equals(value.trim())) && cmd.hasProperty(property)) {
            model.remove(cmd.getProperty(property));
            getLockAccess().changedItem(resource);
        }
    }

    /**
     * Remove a command from the given Module.
     *
     * @param maprefUri
     * @param commandUri
     * @return
     * @throws MbuilderException
     */
    public Module removeModuleCommand(String maprefUri, String commandUri) throws MbuilderException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }

            Resource res = mod.getResource(maprefUri);

            getKnowledgeMap().assertHistoryLock(mod, res, true);
            Resource cmdRes = mod.getResource(commandUri);
            String cmdname = cmdRes.getRequiredProperty(RDFS.label).getString();
            Module module = getModule(maprefUri);
            Command cmdcmd = module.getCommandByURI(commandUri);
            Resource overcmdRes=null;
            if(cmdcmd.getOverriddenModuleURI()!=null) {
                Module override = getModule(cmdcmd.getOverriddenModuleURI());
                Command overcmd = override.getCommand(cmdname);
                String overcmdUri = overcmd.getMaprefUri();
                overcmdRes = mod.getResource(overcmdUri);
            }
            //search for workflows which reference this command.
            ResIterator ni = mod.listSubjectsWithProperty(RDF.type, Modules.WorkflowCommand);

            while (ni.hasNext()) {
                Resource nr = ni.nextResource();
                ResIterator ri = mod.listSubjectsWithProperty(Modules.commands, nr);
                if (!ri.hasNext()) {
                    continue;
                }
                Resource parentModule = ri.nextResource();
                if (nr.equals(cmdRes)) {
                    continue;
                }
                Seq seq = nr.getProperty(Modules.workflow_commands).getSeq();
                if (seq.contains(cmdRes)) {

                    if(!res.equals(parentModule)){
                        throw new MbuilderException("Cannot remove command " + rdfslabel(cmdRes)
                                + ": A workflow command in a subtype uses it: Command '"
                                + rdfslabel(nr) + "' of Type " + rdfslabel(parentModule));
                    }else if(null==overcmdRes) {
                        throw new MbuilderException("Cannot remove command " + rdfslabel(cmdRes)
                                                    + ": A workflow command from the same type uses it: Command '"
                                                    + rdfslabel(nr) + "'");
                    }else if(null!=overcmdRes){
                        //replace usage of cmdRes in the Seq with the overcmdRes.
                        int loc = seq.indexOf(cmdRes);
                        seq.set(loc, overcmdRes);
                    }
                }
            }
            if (res.hasProperty(Modules.commands, cmdRes)) {
                //remove the command.
                mod.remove(cmdRes.listProperties());
                mod.remove(ResourceFactory.createStatement(res, Modules.commands, cmdRes));

                getLockAccess().changedItem(res);
                commit = true;
            } else {
                throw new MbuilderException("No such command " + commandUri + "for this module: " + rdfslabel(res));
            }

        } catch (DepoException e) {
            throw new MbuilderException("Unable to remove command: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
        return getModule(maprefUri);
    }

    /**
     * Return a minimal description of a Module
     *
     * @param maprefUri the Module URI
     * @return
     * @throws MbuilderException
     */
    public ModuleDesc getModuleDesc(String maprefUri) throws MbuilderException {
        Model mod = getLockAccess().readlockModel();
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("No such Module found: " + maprefUri);
            }
            Resource res = mod.getResource(maprefUri);
            String name = res.getProperty(RDFS.label).getString();
            String desc = res.getProperty(RDFS.comment).getString();
            String xformsDir = res.getProperty(Modules.moduleXformsDir).getString();
            boolean isnotify = res.getProperty(Modules.moduleNotify).getBoolean();
            String logger = name;
            if (res.hasProperty(Modules.module_logger_name)) {
                logger = res.getProperty(Modules.module_logger_name).getString();
            }
            String direction = "internal";
            if (res.hasProperty(Modules.module_direction_constraint)) {
                direction = res.getProperty(Modules.module_direction_constraint).getString();
            }
            int proximity = 1;
            if (res.hasProperty(Modules.module_proximity_constraint)) {
                proximity = res.getProperty(Modules.module_proximity_constraint).getInt();
            }
            String notifyEmail = null;
            if (res.hasProperty(Modules.moduleNotifyEmail)) {
                direction = res.getProperty(Modules.moduleNotifyEmail).getString();
            }
            return Utility.moduleDesc(name, desc, xformsDir, isnotify, notifyEmail, direction, proximity, logger);

        } finally {
            getLockAccess().unlockModel();
        }
    }

    public Module getModule(String maprefUri) throws MbuilderException {

        Model mod = getLockAccess().readlockModel();
        Model histModel = Workbench.archiveAllHistory() ? getArchiveModel() : mod;
        Workbench.readlock(histModel);
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("No such Module found: " + maprefUri);
            }
            Resource res = mod.getResource(maprefUri);
            String name = res.getProperty(RDFS.label).getString();
            String desc = res.getProperty(RDFS.comment).getString();
            String xformsDir = res.getProperty(Modules.moduleXformsDir).getString();
            boolean isnotify = res.getProperty(Modules.moduleNotify).getBoolean();
            ArrayList al = new ArrayList();
            NodeIterator ni = mod.listObjectsOfProperty(res, RDFS.subClassOf);
            while (ni.hasNext()) {
                RDFNode n = ni.nextNode();
                if (n.canAs(Resource.class)) {
                    Resource rn = (Resource) n.as(Resource.class);
                    al.add(rn.getURI());
                }
            }
            ArrayList al2 = new ArrayList();
            ResIterator ri = mod.listSubjectsWithProperty(RDFS.subClassOf, res);
            while (ri.hasNext()) {
                Resource rn = ri.nextResource();
                al2.add(rn.getURI());
            }
            String loggerName = name;
            if (res.hasProperty(Modules.module_logger_name)) {
                loggerName = res.getProperty(Modules.module_logger_name).getString();
            }
            String direction = "internal";
            if (res.hasProperty(Modules.module_direction_constraint)) {
                direction = res.getProperty(Modules.module_direction_constraint).getString();
            }
            int proximity = 1;
            if (res.hasProperty(Modules.module_proximity_constraint)) {
                proximity = res.getProperty(Modules.module_proximity_constraint).getInt();
            }
            String notifyEmail = null;
            if (res.hasProperty(Modules.moduleNotifyEmail)) {
                notifyEmail = res.getProperty(Modules.moduleNotifyEmail).getString();
            }
            ModuleImpl im = new ModuleImpl(name, desc, xformsDir, isnotify, notifyEmail, maprefUri, this, al, al2);
            im.setDirectionConstraint(direction);
            im.setProximityConstraint(proximity);
            im.setLoggerName(loggerName);
            im.setStagingDirty(res.hasProperty(Modules.dirty_module_staging, true));

            fillModuleCommands(mod, im);
            fillModuleHeadRevision(histModel, im);
            return im;
        } finally {
            Workbench.unlockread(histModel);
            getLockAccess().unlockModel();
        }
    }

    private String rdfslabel(Resource r) {
        String nm = r.getURI();
        Statement sm = r.getProperty(RDFS.label);
        if (sm != null) {
            nm = sm.getString();
        }
        return nm;
    }


    private Collection commandNames(Resource r) {
        HashSet l = new HashSet();
        StmtIterator si = r.listProperties(Modules.commands);

        while (si.hasNext()) {
            Statement s = si.nextStatement();
            Resource c = s.getResource();
            l.add(rdfslabel(c));
        }
        return l;
    }

    /**
     * Changes the set of super modules for a module.
     *
     * @param maprefUri       the module URI
     * @param superModuleUris a collection of URIs for the super modules
     * @throws MbuilderException
     */
    public void updateSuperModules(String maprefUri, Collection superModuleUris) throws MbuilderException {
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        Model rmod = ModelFactory.createRDFSModel(mod);
        boolean commit = false;
        try {
            if (!moduleExists(maprefUri)) {
                throw new MbuilderException("Module does not exist: " + maprefUri);
            }
            Resource res = mod.getResource(maprefUri);
            getKnowledgeMap().assertHistoryLock(mod, res, true);
            Resource modRes = rmod.getResource(maprefUri);

            String[] supers = validateSuperModules(superModuleUris, modRes, rmod);

            //now we can update the subClassOf statements
            rmod.remove(modRes.listProperties(RDFS.subClassOf));
            for (int i = 0; i < supers.length; i++) {
                Resource r = rmod.getResource(supers[i]);
                modRes.addProperty(RDFS.subClassOf, r);
            }
            getLockAccess().changedItem(modRes);
            commit = true;

        } catch (DepoException e) {
            throw new MbuilderException("Unable to change super modules: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    private String[] validateSuperModules(Collection superModuleUris, Resource modRes, Model rdfsModel)
            throws MbuilderException {
        String[] supers = (String[]) superModuleUris.toArray(new String[superModuleUris.size()]);

        //go through each of the super modules
        for (int i = 0; i < supers.length; i++) {
            String uri = supers[i];
            Resource r = rdfsModel.getResource(uri);

            // if the supermodule is already a submodule it is invalid
            if (r.hasProperty(RDFS.subClassOf, modRes)) {

                throw new MbuilderException("The module '" + rdfslabel(r) + "' cannot be a supermodule of "
                        + rdfslabel(modRes) +
                        " because it is a submodule of it");
            }

            //get the list of commands for this module.
            Collection cmdNames = commandNames(r);

            //go through the rest of the unvisited modules
            for (int j = i + 1; j < supers.length; j++) {
                Resource p = rdfsModel.getResource(supers[j]);

                //if either one is a submodule of the other, they are invalid
                if (p.hasProperty(RDFS.subClassOf, r)) {
                    throw new MbuilderException(rdfslabel(p) + " is a submodule of " + rdfslabel(r) +
                            ": they cannot both be supermodules of " +
                            rdfslabel(modRes));
                }
                if (r.hasProperty(RDFS.subClassOf, p)) {
                    throw new MbuilderException(rdfslabel(r) + " is a submodule of " + rdfslabel(p) +
                            ": they cannot both be supermodules of " +
                            rdfslabel(modRes));
                }

                //if either has a command with the same name, they are invalid
                for (Iterator cmdi = commandNames(p).iterator(); cmdi.hasNext();) {
                    String cmd = (String) cmdi.next();
                    if (cmdNames.contains(cmd.toLowerCase())) {
                        throw new MbuilderException("Modules " + rdfslabel(r) + " and " + rdfslabel(p) +
                                " both contain a command named '" + cmd +
                                "': they cannot both be supermodules of " +
                                rdfslabel(modRes));
                    }
                }

            }

        }
        return supers;
    }


    /**
     * Returns the Revis for the head revision of a module.
     *
     * @param mod the module ref
     * @return the head Revis
     * @throws MbuilderException
     */
    public Revis getModuleHeadRevision(ModuleRef mod) throws MbuilderException {
        Model model = getLockAccess().readlockModel();
        Model histModel = Workbench.archiveAllHistory() ? getArchiveModel() : model;
        Workbench.readlock(histModel);
        try {
            return Workbench.getRevisionModelStrategy().getResourceRevision(histModel,
                                                                                     histModel.getResource(
                                                                                         mod.getMaprefUri()));
        } catch (DepoException e) {
            throw new MbuilderException("found no head revision for resource " + mod.getMaprefUri() + ": " + e.getMessage(), e);
        } finally {
            Workbench.unlockread(histModel);
            getLockAccess().unlockModel();
        }
    }

    private static void fillModuleHeadRevision(Model model, ModuleImpl mod) throws MbuilderException {
        try {
            Revis headRev = Workbench.getRevisionModelStrategy().getResourceRevision(model,
                    model.getResource(mod.getMaprefUri()));
            mod.setHeadRevision(headRev);

        } catch (DepoException e) {
            logger.debug("found no head revision for resource " + mod.getMaprefUri(), e);
        }
    }


    /**
     * Get a ModuleRevision given a particculr revision of a module.
     *
     * @param revis the module revision
     * @return
     * @throws DepoException
     * @throws MbuilderException
     */
    public ModuleRevision getRevisionModule(final Revis revis) throws DepoException, MbuilderException {

        if (revis == null) {
            logger.error("Revis object was null");
            //throw new DepoException(DepoErrorCodes.INVALID_VERSION_ID, 0, "Revis object was null");
        }

        Model mod = getLockAccess().readlockModel();
        Model histModel = Workbench.archiveAllHistory() ? getArchiveModel() : mod;
        Workbench.readlock(histModel);
        try {
            Model tMod = ModelFactory.createDefaultModel();
            tMod.setNsPrefixes(histModel.getNsPrefixMap());
            Resource origin = histModel.getResource(revis.getMaprefUri());
            Resource revisRes = histModel.getResource(revis.getURI());
            final Model newMod = Workbench.getRevisionModelStrategy().loadResourceFromRevision(origin,
                                                                                               revisRes,
                                                                                               histModel,
                                                                                               tMod);
            ModelHelper help = new ModelHelper(newMod);
            Resource res = newMod.getResource(revis.getMaprefUri());
            String name = help.getStringOrBlank(res, RDFS.label);
            String desc = help.getStringOrBlank(res, RDFS.comment);
            String xformsDir = help.getStringOrBlank(res, Modules.moduleXformsDir);
            boolean isnotify = res.hasProperty(Modules.moduleNotify, true);
            ArrayList al = new ArrayList();
            NodeIterator ni = newMod.listObjectsOfProperty(res, RDFS.subClassOf);
            while (ni.hasNext()) {
                RDFNode n = ni.nextNode();
                if (n.canAs(Resource.class)) {
                    Resource rn = (Resource) n.as(Resource.class);
                    al.add(rn.getURI());
                }
            }
            ArrayList al2 = new ArrayList();
            ResIterator ri = newMod.listSubjectsWithProperty(RDFS.subClassOf, res);
            while (ri.hasNext()) {
                Resource rn = ri.nextResource();
                al2.add(rn.getURI());
            }
            String loggerName = name;
            if (res.hasProperty(Modules.module_logger_name)) {
                loggerName = res.getProperty(Modules.module_logger_name).getString();
            }
            String direction = "internal";
            if (res.hasProperty(Modules.module_direction_constraint)) {
                direction = res.getProperty(Modules.module_direction_constraint).getString();
            }
            int proximity = 1;
            if (res.hasProperty(Modules.module_proximity_constraint)) {
                proximity = res.getProperty(Modules.module_proximity_constraint).getInt();
            }
            String notifyEmail = null;
            if (res.hasProperty(Modules.moduleNotifyEmail)) {
                notifyEmail = res.getProperty(Modules.moduleNotifyEmail).getString();
            }
            ModuleRevisionImpl im = new ModuleRevisionImpl(name,
                    desc,
                    xformsDir,
                    isnotify,
                    notifyEmail,
                    revis.getMaprefUri(),
                    this,
                    al,
                    al2,
                    revis,
                    newMod);
            im.setDirectionConstraint(direction);
            im.setProximityConstraint(proximity);
            im.setLoggerName(loggerName);
            im.setStagingDirty(res.hasProperty(Modules.dirty_module_staging, true));

            fillModuleCommands(newMod, im);
            return im;
        } finally {
            Workbench.unlockread(histModel);
            getLockAccess().unlockModel();
        }
    }

    /**
     * Populate the ModuleImpl with its commands.
     *
     * @param model the Model
     * @param mod   the ModuleImpl
     */
    private void fillModuleCommands(Model model, ModuleImpl mod) throws MbuilderException {
        Resource res = model.getResource(mod.getMaprefUri());
        InheritedCommandsQuery q = new InheritedCommandsQuery(this, model, mod.getMaprefUri());
        Collection cmds = q.exec();
        for (Iterator i = cmds.iterator(); i.hasNext();) {
            CommandMapRef cmr = (CommandMapRef) i.next();
            mod.addCommand(cmr);
        }
    }


    /**
     * Return true if a module with the given name exists in the map
     *
     * @param name name of the module
     * @return true if the module exists
     * @throws MbuilderException
     */
    public boolean moduleExistsWithName(String name) throws MbuilderException {
        //return moduleExists(plugin.getModuleUri(getKnowledgeMap().getProject(), name));
        Model mod = getLockAccess().readlockModel();
        try {
            ResIterator rsi = mod.listSubjectsWithProperty(RDFS.label, name);
            while (rsi.hasNext()) {
                Resource res = rsi.nextResource();
                if (null != res.getURI() && moduleExists(res.getURI())) {
                    rsi.close();
                    return true;
                }
            }
            return false;
        } finally {
            getLockAccess().unlockModel();
        }
    }

    /**
     * Return true if a module with the maprefUri exists in the map
     *
     * @param maprefUri URI of the module
     * @return true if the module exists
     */
    public boolean moduleExists(String maprefUri) {
        Model mod = getLockAccess().readlockModel();
        try {
            Resource resource = mod.getResource(maprefUri);
            return getKnowledgeMap().entityExists(mod, resource) || getLockAccess().wasModifiedItem(resource);
        } finally {
            getLockAccess().unlockModel();
        }
    }

    /**
     * Retrieve a list of modules which inherit from all of the given super modules
     *
     * @param superModules a Collection of URIs
     * @return
     * @throws MbuilderException
     */
    public Collection findMatchingSubmodules(Collection superModules) throws MbuilderException {
        Model mmod = getLockAccess().readlockModel();
        Model rmod = ModelFactory.createRDFSModel(mmod);
        try {
            InheritanceQuery iq = new InheritanceQuery(this, rmod, superModules);
            Collection qres = iq.exec();
            ArrayList results = new ArrayList();
            for (Iterator i = qres.iterator(); i.hasNext();) {
                ModuleRef mref = (ModuleRef) i.next();
                results.add(getModule(mref.getMaprefUri()));
            }
            return results;
        } finally {
            getLockAccess().unlockModel();
        }

    }

    /**
     * Retrieve a list of all modules
     *
     * @return Collection of {@link Module}
     * @throws MbuilderException
     */
    public Collection listAllModules() throws MbuilderException {
        Model mmod = getLockAccess().readlockModel();
        try {
            ModulesQuery iq = new ModulesQuery(this, mmod);
            Collection qres = iq.exec();
            ArrayList results = new ArrayList();
            for (Iterator i = qres.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                results.add(getModule(uri));
            }
            return results;
        } finally {
            getLockAccess().unlockModel();
        }

    }

    /**
     * Retrieve a list of all modules which are submodules of the given module ref (includes the given module in the
     * results).
     *
     * @param ref the module ref
     * @return Collection of {@link Module}
     * @throws MbuilderException
     */
    public Collection listAllSubModules(ModuleRef ref) throws MbuilderException {
        Model mmod = getLockAccess().readlockModel();
        try {
            if (!moduleExists(ref.getMaprefUri())) {
                throw new MbuilderException("Module does not exist with URI: " + ref.getMaprefUri());
            }
            logger.debug("starting listAllSubModules");
            Resource mres = mmod.getResource(ref.getMaprefUri());
            ArrayList results = new ArrayList();
            boolean seenFirst = false;
            if (mmod.contains(null, RDFS.subClassOf, mres)) {
                ModulesQuery iq = new ModulesQuery(this, mmod, ref.getMaprefUri());
                Collection qres = iq.exec();
                for (Iterator i = qres.iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    results.add(getModule(uri));
                    if (uri.equals(ref.getMaprefUri())) {
                        seenFirst = true;
                    }
                }
            }
            if (!seenFirst) {
                results.add(getModule(ref.getMaprefUri()));
            }
            logger.debug("returning listAllSubModules");
            return results;
        } finally {
            getLockAccess().unlockModel();
        }

    }


    /**
     * Retrieve a list of all modules which are submodules of the given module ref (includes the given module in the
     * results).
     *
     * @param ref the module ref
     * @return Collection of {@link ModuleDesc}
     * @throws MbuilderException
     */
    public Map listAllSubModuleDescs(ModuleRef ref) throws MbuilderException {
        Model mmod = getLockAccess().readlockModel();

        try {
            if (!moduleExists(ref.getMaprefUri())) {
                throw new MbuilderException("Module does not exist with URI: " + ref.getMaprefUri());
            }
            Resource mres = mmod.getResource(ref.getMaprefUri());
            HashMap results = new HashMap();
            if (mmod.contains(null, RDFS.subClassOf, mres)) {
                ModulesQuery iq = new ModulesQuery(this, mmod, ref.getMaprefUri());
                Collection qres = iq.exec();
                for (Iterator i = qres.iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    results.put(uri, getModuleDesc(uri));
                }

            }
            if (!results.containsKey(ref.getMaprefUri())) {
                results.put(ref.getMaprefUri(), getModuleDesc(ref.getMaprefUri()));
            }
            return results;
        } finally {
            getLockAccess().unlockModel();
        }

    }

    /**
     * Set the stagingDirty flag for all submodules of a given module.  Also increments the version number of all
     * sub-modules, not including the super module.
     *
     * @param ref   the module ref
     * @param dirty the dirty flag value
     * @throws MbuilderException
     */
    public void setStagingDirtyForSubModules(ModuleRef ref, boolean dirty) throws MbuilderException {
        setStagingDirtyForSubModules(ref, dirty, false);
    }

    /**
     * Set the stagingDirty flag for all submodules of a given module.  Also increments the version number of all
     * sub-modules, not including the super module, unless increment is set to true.
     *
     * @param ref       the module ref
     * @param dirty     the dirty flag value
     * @param increment true to also increment the version number of the parent module.
     * @throws MbuilderException
     */
    public void setStagingDirtyForSubModules(ModuleRef ref, boolean dirty, boolean increment) throws MbuilderException {
        logger.debug("setStagingDirtyForSubModules(" + ref.getMaprefUri() + "," + dirty + ")");
        getKnowledgeMap().writelockMap();
        Model omod = getLockAccess().writelockModel();
        boolean commit = false;
        try {

            Resource res = omod.getResource(ref.getMaprefUri());
            Collection subs = listAllSubModules(ref);
            for (Iterator i = subs.iterator(); i.hasNext();) {
                Module desc = (Module) i.next();
                setStagingDirty(desc, dirty);
                if (!desc.getMaprefUri().equals(ref.getMaprefUri()) || increment) {
                    Resource r = omod.getResource(desc.getMaprefUri());

                    getKnowledgeMap().assertHistoryLock(omod, r, true);
                    getLockAccess().changedItem(r);
                }
            }
            commit = true;
        } catch (DepoException e) {
            throw new MbuilderException("Unable to change the staging dirty bit: " + e.getMessage(), e);
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Retrieve a list of all modules as descriptions
     *
     * @return Collection of {@link ModuleDesc}
     * @throws MbuilderException
     */
    public Map listAllModuleDescs() throws MbuilderException {
        Model mmod = getLockAccess().readlockModel();
        try {
            ModulesQuery iq = new ModulesQuery(this, mmod);
            Collection qres = iq.exec();
            HashMap results = new HashMap();
            for (Iterator i = qres.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                results.put(uri, getModuleDesc(uri));
            }
            return results;
        } finally {
            getLockAccess().unlockModel();
        }

    }

    /**
     * Set the version history lock to true or false.
     *
     * @param ref    the module
     * @param locked the lock value
     * @throws MbuilderException
     * @throws DepoException
     */
    public void setVersionHistoryLocked(ModuleRef ref, boolean locked) throws MbuilderException, DepoException {

        getKnowledgeMap().writelockMap();
        Model omod = getLockAccess().writelockModel();
        boolean commit = false;
        try {
            Resource res = omod.getResource(ref.getMaprefUri());
            getKnowledgeMap().assertHistoryLock(omod, res, locked);
            getLockAccess().lockedItem(res, locked);
            commit = true;
        } finally {
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Return true if the module is locked.
     *
     * @param ref The Module
     * @return
     * @throws MbuilderException
     */
    public boolean isVersionHistoryLocked(ModuleRef ref) throws MbuilderException {
        Model omod = getLockAccess().readlockModel();
        Model histModel = Workbench.archiveAllHistory() ? getArchiveModel() : omod;
        Workbench.readlock(histModel);
        try{
            Resource res = histModel.getResource(ref.getMaprefUri());
            Revis head = Workbench.getRevisionModelStrategy().getResourceRevision(histModel, res);
            return head != null && head.getType().isLock();
        } catch (DepoException e) {
            throw new MbuilderException("Unable to check version history lock: " + e.getMessage(), e);
        } finally{
            Workbench.unlockread(histModel);
            getLockAccess().unlockModel();
        }
    }

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in       the input RDF
     * @param listener a listener for activity during the import, or null
     * @throws MbuilderException
     */
    public void importModules(Model in, ImportEntityListener listener) throws MbuilderException {
        importModules(in, listener, null);
    }

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in              the input RDF
     * @param listener        a listener for activity during the import, or null
     * @param mappingListener a listener to report the mapping of converted URIs
     * @throws MbuilderException
     */
    public void importModules(Model in, ImportEntityListener listener, ImportTypeMappingListener mappingListener) throws MbuilderException {
        importModules(in, null, listener, mappingListener);
    }

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in              the input RDF
     * @param history         a model containing any existing version histories for the imported Modules
     * @param listener        a listener for activity during the import, or null
     * @param mappingListener a listener to report the mapping of converted URIs
     * @throws MbuilderException
     */
    public void importModules(Model in, Model history, ImportEntityListener listener, ImportTypeMappingListener mappingListener)
        throws MbuilderException {
        importModules(in, history, listener, mappingListener, null);
    }

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in              the input RDF
     * @param history         a model containing any existing version histories for the imported Modules
     * @param listener        a listener for activity during the import, or null
     * @param mappingListener a listener to report the mapping of converted URIs
     * @param inputMapping    a set of URI mappings to start with
     * @throws MbuilderException
     */
    public void importModules(Model in,
                              Model history,
                              ImportEntityListener listener,
                              ImportTypeMappingListener mappingListener,
                              java.util.Map inputMapping)
            throws MbuilderException {
        logger.debug("Import Modules from model: " + in.size() + " statements");
        getKnowledgeMap().writelockMap();
        Model mod = getLockAccess().writelockModel();
        Model histMod = Workbench.archiveAllHistory() ? getArchiveModel() : mod;
        Workbench.readlock(histMod);
        boolean commit = false;
        try {
            class mapTypes {
                //Use generic Map type
                Map m;

                public mapTypes(Map hm) {
                    this.m = hm;
                }

                public Resource map(Resource r) {
                    if (m.containsKey(r)) {
                        return (Resource) m.get(r);
                    } else {
                        return r;
                    }
                }

                public Statement map(Statement s) {
                    Resource subj = map(s.getSubject());
                    RDFNode obj = s.getObject().canAs(Resource.class) ?
                            map(s.getResource()) :
                            s.getObject();
                    return ResourceFactory.createStatement(subj, s.getPredicate(), obj);
                }
            }
            HashMap newModulesMapping = new HashMap(); //remember URIs of new types: Resource -> Resource
            HashMap replacedCommandsMapping = new HashMap(); //remember URIs of existing commands:
            HashMap replacedModulesMapping = new HashMap(); //remember URIs of existing types: Resource -> Resource
            HashMap supers = new HashMap(); //remember URIs of super types
            //first search all of the types.  determine if they are new or already exist
            Selector s = Workbench.safeSelector(null, RDF.type, RDFS.Class);
            HashMap inputResourceMapping = new HashMap();
            if (null != inputMapping) {
                for (Iterator i = inputMapping.keySet().iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    String resuri = (String) inputMapping.get(uri);
                    inputResourceMapping.put(ResourceFactory.createResource(uri), ResourceFactory.createResource(resuri));
                }
            }
            /** store the map of Module uris to workflowCmdsSet.  workflowCmdsSet stores workflow command res's.*/
            HashMap moduleLiteralWorkflowsMap = new HashMap();
            HashMap uriTrans = new HashMap(inputResourceMapping); //map translating command URIs from old to new: Resource -> Resource;
            for (StmtIterator stmts = in.listStatements(s); stmts.hasNext();) {
                Statement stm = stmts.nextStatement();
                Resource res = stm.getSubject();
                if (!res.hasProperty(Types.order, Modules.Module)) {
                    continue;
                }
                if (res.equals(Modules.Module)) {
                    continue;
                }
                String localName = res.getLocalName();
                String mapped = plugin.getModuleUri(getKnowledgeMap().getProject(), localName);
                
                HashSet workflowCmdsSet = null;
                if(null==moduleLiteralWorkflowsMap.get(mapped)){
                    workflowCmdsSet=new HashSet();
                    moduleLiteralWorkflowsMap.put(mapped, workflowCmdsSet);
                }else {
                    workflowCmdsSet = (HashSet) moduleLiteralWorkflowsMap.get(mapped);
                }


                if (res.hasProperty(RDFS.subClassOf)
                        && res.getProperty(RDFS.subClassOf).getObject().canAs(Resource.class)) {
                    Resource subres = res.getProperty(RDFS.subClassOf).getResource();
                    String supmapped = plugin.getModuleUri(getKnowledgeMap().getProject(), subres.getLocalName());
                    supers.put(subres, mod.getResource(supmapped));
                }
                Resource r2 = mod.getResource(mapped);
                if (mod.contains(r2, RDF.type) && histMod.contains(r2, KM.version_history)) {

                    getKnowledgeMap().assertHistoryLock(histMod, r2, true);
                    logger.debug("Importing statements for Module that already exists: " + r2.getURI()
                                 + ", orig URI: " +
                                 res.getURI());
                    replacedModulesMapping.put(res, r2); //import -> existing
                    for (NodeIterator ni = in.listObjectsOfProperty(res, Modules.commands); ni.hasNext();) {
                        RDFNode cmdNode = ni.nextNode();
                        if (cmdNode.canAs(Resource.class)) {
                            Resource cmdRes = (Resource) cmdNode.as(Resource.class);
                            if (!cmdRes.hasProperty(RDF.type) || !cmdRes.hasProperty(RDFS.label)) {
                                //do not attempt to process commands that are missing required statements
                                continue;
                            }
                            String label = cmdRes.getRequiredProperty(RDFS.label).getString();
                            if (uriTrans.containsKey(cmdRes)) {
                                /** store the "Module:command" -> newCmdUri mapping. */
                                replacedCommandsMapping.put(localName + ":" + label,
                                                            ((Resource) uriTrans.get(cmdRes)).getURI());
                            } else {
                                String ncmdUri = plugin.newCommandUri(getKnowledgeMap().getProject(), mod);
                                uriTrans.put(cmdRes, mod.getResource(ncmdUri)); //imported -> new

                                /** store the "Module:command" -> newCmdUri mapping. */
                                replacedCommandsMapping.put(localName + ":" + label,
                                                            ncmdUri);
                            }
                        }
                    }
                } else {
                    logger.debug("Importing new Module: " + r2.getURI() + ", orig URI: " + res.getURI());
                    newModulesMapping.put(res, r2); //import -> new
                    for (NodeIterator ni = in.listObjectsOfProperty(res, Modules.commands); ni.hasNext();) {
                        RDFNode cmdNode = ni.nextNode();
                        if (cmdNode.canAs(Resource.class)) {
                            Resource cmdRes = (Resource) cmdNode.as(Resource.class);
                            if (!cmdRes.hasProperty(RDFS.label) || !cmdRes.hasProperty(RDF.type)) {
                                //do not attempt to process commands that are missing required statements
                                continue;
                            }
                            String label = cmdRes.getRequiredProperty(RDFS.label).getString();
                            if (uriTrans.containsKey(cmdRes)) {
                                continue;
                            }

                            String ncmdUri = plugin.newCommandUri(getKnowledgeMap().getProject(), mod);
                            uriTrans.put(cmdRes, mod.getResource(ncmdUri)); //import -> new
                        }
                    }
                }

                //remember the workflow commands, so that we can update them later if they use string values
                //rather than resources in the workflow sequence and errorhandler.
                //also, if a workflow command ref refers to a commandURI that is unknown, i.e. not within
                //this module, then we have to convert that URI ahead of time, so that if a later module
                //that has that command gets imported (during seed import sequence), that URI is properly referred to
                for (NodeIterator ni = in.listObjectsOfProperty(res, Modules.commands); ni.hasNext();) {
                    RDFNode cmdNode = ni.nextNode();
                    if (cmdNode.canAs(Resource.class)) {
                        Resource cmdRes = (Resource) cmdNode.as(Resource.class);
                        if (!cmdRes.hasProperty(RDF.type) || !cmdRes.hasProperty(RDFS.label)) {
                            //do not attempt to process commands that are missing required statements
                            continue;
                        }
                        String label = cmdRes.getRequiredProperty(RDFS.label).getString();
                        //For workflow commands, make sure all subcommand statements get converted to the new
                        //URIs used for those commands.  If uriTrans doesnt already have that conversion
                        //then generate a new URI at this time.  The command with the oldUri will later
                        // use the new URI generated when the module is loaded for import.
                        if (cmdRes.hasProperty(RDF.type, Modules.WorkflowCommand)
                            && cmdRes.hasProperty(Modules.workflow_commands)
                            && cmdRes.getProperty(Modules.workflow_commands).getObject().canAs(Seq.class)) {
                            workflowCmdsSet.add(uriTrans.get(cmdRes));

                            Seq seq = cmdRes.getProperty(Modules.workflow_commands).getSeq();

                            for (NodeIterator i = seq.iterator(); i.hasNext();) {
                                RDFNode node = i.nextNode();
                                if (node.canAs(Resource.class)) {
                                    Resource r = (Resource) node.as(Resource.class);
                                    if (!uriTrans.containsKey(r)) {

                                        String ncmdUri = plugin.newCommandUri(getKnowledgeMap().getProject(), mod);
                                        uriTrans.put(r, mod.getResource(ncmdUri)); //import -> new
                                    }
                                }
                            }

                        }


                    }
                }
            }


            HashMap typeMap = new HashMap(newModulesMapping);
            typeMap.putAll(replacedModulesMapping);
            typeMap.putAll(supers);
            typeMap.putAll(uriTrans);
            mapTypes mapping = new mapTypes(typeMap);


            //copy the new modules, by statement.  convert objects of statements that are resources to
            // the new namespace if necessary
            for (Iterator i = newModulesMapping.keySet().iterator(); i.hasNext();) {
                Resource origRes = (Resource) i.next();
                Resource newRes = (Resource) newModulesMapping.get(origRes);

                Collection newProps = getPlugin().getModuleRevisionItemStrategyInstance().getStatements(origRes, null);
                Model newMod = ModelFactory.createDefaultModel();
                newMod.add(new ArrayList(newProps));

                for (StmtIterator stmi = newMod.listStatements(); stmi.hasNext();) {
                    Statement sn = stmi.nextStatement();

                    Resource rres = sn.getSubject();
                    RDFNode oobj = sn.getObject();
                    Statement mappedstmt = mapping.map(sn);

                    mod.add(mappedstmt);
                }
                if (null != history && history.contains(origRes, KM.version_history)) {
                    //extract the version history components.
                    Resource o = history.getResource(origRes.getURI());
                    Resource vers = o.getProperty(KM.version_history).getResource();
                    Model newmod = ModelFactory.createDefaultModel();
                    Model nore = ModelFactory.withHiddenStatements(history);
                    StmtIterator sti = nore.listStatements();
                    while (sti.hasNext()) {
                        Statement sn = sti.nextStatement();
                        Statement mapped2 = mapping.map(sn);

                        newmod.add(mapped2);
                    }
                    getLockAccess().importItemHistory(newmod.getResource(newRes.getURI()), newmod);
                    getLockAccess().changedItem(newRes);
                } else {
                    //new
                    getLockAccess().createdItem(newRes);
                }


                if (null != listener) {
                    String label = null;
                    if (origRes.hasProperty(RDFS.label)) {
                        label = origRes.getProperty(RDFS.label).getString();
                    }
                    listener.importedEntity(null == label ? "(No label)" : label);
                }
            }

            // Import the statements for the replaced Modules.
            for (Iterator i = replacedModulesMapping.keySet().iterator(); i.hasNext();) {

                Resource origRes = (Resource) i.next();
                Resource newRes = (Resource) replacedModulesMapping.get(origRes);

                /*
               if Module already exists in target model, we need to replace any Workflow subcommands that
               reference the commands of the replaced Module, since all imported commands get new URIs.

                  List the commands of the target Module in the target model, and use the "Module:command"
                  string to get the new URI from the replacedCommandsMapping map.

                  Store the mapping of old to new URIs in the cmdUrisToReplace map.
                */
                HashMap cmdUrisToReplace = new HashMap();
                String modLabel = newRes.getLocalName();
                StmtIterator stmi2 = mod.listStatements(newRes, Modules.commands, (RDFNode) null);
                while(stmi2.hasNext()){
                    Statement cmdStm = stmi2.nextStatement();
                    RDFNode obj = cmdStm.getObject();
                    if(obj.canAs(Resource.class)) {
                        Resource cmdRes = (Resource) obj.as(Resource.class);
                        if(!cmdRes.hasProperty(RDF.type) && !cmdRes.hasProperty(RDFS.label)){
                            //skip commands that are not valid.
                            //XXX: should we actually remove the statements referencing these invalid commands at this time?

                            continue;
                        }
                        String cmdLabel = cmdRes.getRequiredProperty(RDFS.label).getString();
                        logger.debug("Checked command: " + cmdRes + ", "+cmdLabel);
                        if(null!=replacedCommandsMapping.get(modLabel +":"+cmdLabel)) {
                            cmdUrisToReplace.put(cmdRes.getURI(),
                                                 replacedCommandsMapping.get(modLabel + ":" + cmdLabel));
                        }
                    }

                }


                //first update the statements for the modified module without changing the version history
                Statement vh = null;
                if (!Workbench.archiveAllHistory()) {
                    vh = newRes.getProperty(KM.version_history);
                }
                Collection rmProps = getPlugin().getModuleRevisionItemStrategyInstance().getStatements(newRes, null);
                if (rmProps != null) {
                    mod.remove(new ArrayList(rmProps));
                } else {
                    logger.warn("new resource: " + newRes + " had empty list of revision statements");
                }
                newRes.removeProperties();
                
                if (!Workbench.archiveAllHistory()) {
                    mod.add(vh);
                }
                Collection newProps = getPlugin().getModuleRevisionItemStrategyInstance().getStatements(origRes, null);

                for (Iterator stmi = newProps.iterator(); stmi.hasNext();) {
                    Statement sn = (Statement) stmi.next();
                    Statement mappedstmt = mapping.map(sn);
                    mod.add(mappedstmt);
                }
                getLockAccess().changedItem(newRes);

                if (null != listener) {
                    String label = null;
                    if (origRes.hasProperty(RDFS.label)) {
                        label = origRes.getProperty(RDFS.label).getString();
                    }
                    listener.importedEntity(null == label ? "(No label)" : label);
                }

                /*
                   Finally, go through any existing references to the command URIs that were replaced, and
                   modify those used by Workflow statements to reference the translated command URIs.
                 */
                mapTypes cmdMapping = new mapTypes(Resources.uriToResourceMapper.applyToEntries(cmdUrisToReplace));

                for (Iterator j = cmdUrisToReplace.keySet().iterator(); j.hasNext();) {
                    String cmdUri = (String) j.next();
                    StmtIterator stmi = mod.listStatements(null,
                                                           null,
                                                           ResourceFactory.createResource(cmdUri));
                    logger.debug("checking statements for cmd: " + cmdUri + ": " + stmi.hasNext());
                    ArrayList toremove=new ArrayList();
                    while (stmi.hasNext()) {
                        Statement stm = stmi.nextStatement();
                        Resource sub = stm.getSubject();
                        Property prop = stm.getPredicate();
                        logger.debug("Saw statement: " + stm);
                        if (prop.equals(Modules.error_handler_command) || sub.hasProperty(RDF.type, RDF.Seq)) {
                            Statement newStm = cmdMapping.map(stm);
                            logger.debug("Workflow command statement mapped.  From: " + stm + ", to: " + newStm);
                            toremove.add(stm);
                            mod.add(newStm);

                        }
                    }
                    mod.remove(toremove);

                }

            }

            //Go through the workflow commands that were imported, and update any statements
            //that point to a literal string of a command name, rather than the resource,
            //for both workflow sequences and the error-handler-command statement.
            for (Iterator j = moduleLiteralWorkflowsMap.keySet().iterator(); j.hasNext();) {
                String modUri = (String) j.next();
                HashSet wfCmds = (HashSet) moduleLiteralWorkflowsMap.get(modUri);
                InheritedCommandsQuery ihq = new InheritedCommandsQuery(this, mod, modUri);
                Collection cmds = ihq.exec();
                HashMap cmdNameMap = new HashMap();
                for (Iterator k = cmds.iterator(); k.hasNext();) {
                    CommandMapRef ref = (CommandMapRef) k.next();
                    cmdNameMap.put(ref.getName(), ref.getMaprefUri());

                }
                for (Iterator k = wfCmds.iterator(); k.hasNext();) {
                    Resource wfcmd = (Resource) k.next();
                    Resource mwfcmd = mod.getResource(wfcmd.getURI());
                    logger.debug("checking workflow: " + wfcmd.getURI());
                    if (mwfcmd.hasProperty(Modules.error_handler_command)) {
                        RDFNode errhndle = mwfcmd.getProperty(Modules.error_handler_command).getObject();
                        if (errhndle.isLiteral()) {
                            String name = ((Literal) errhndle.as(Literal.class)).getString();

                            String newcmduri = (String) cmdNameMap.get(name);
                            logger.debug("saw literal: " + name + ", translated to uri: " + newcmduri);
                            if (null != newcmduri) {
                                mwfcmd.getProperty(Modules.error_handler_command)
                                    .changeObject(mod.getResource(newcmduri));
                            }
                        }
                    }

                    Seq wfcmds = mwfcmd.getProperty(Modules.workflow_commands).getSeq();
                    ArrayList newwf = new ArrayList();
                    boolean modified = false;
                    for (int l = 1; l <= wfcmds.size(); l++) {
                        RDFNode node = wfcmds.getObject(l);
                        logger.debug("saw node: " + node);
                        if (node.isLiteral()) {
                            Literal lit = wfcmds.getLiteral(l);
                            String str = lit.getString();
                            String newcmduri = (String) cmdNameMap.get(str);
                            if (null != newcmduri) {
                                newwf.add(ResourceFactory.createResource(newcmduri));
                            } else {
                                logger.warn(
                                    "Literal in workflow command sequence could not be resolved to a command, removing: "
                                    + str);
                            }

                            modified = true;
                        } else if (node.isResource()) {
                            newwf.add(node);
                        }
                    }
                    if (modified) {
                        wfcmds.removeProperties();
                        mwfcmd.removeAll(Modules.workflow_commands);
                        Seq nwf = mod.createSeq();
                        mwfcmd.addProperty(Modules.workflow_commands, nwf);
                        for (Iterator n = newwf.iterator(); n.hasNext();) {
                            Resource resource = (Resource) n.next();
                            nwf.add(resource);
                        }
                    }
                }

            }
            commit = true;
            if (null != mappingListener) {

                HashMap typeMap2 = new HashMap(newModulesMapping);
                typeMap2.putAll(replacedModulesMapping);
                typeMap2.putAll(supers);
                HashMap uriMap = new HashMap();
                for (Iterator i = typeMap2.keySet().iterator(); i.hasNext();) {
                    Resource orig = (Resource) i.next();
                    Resource newr = (Resource) typeMap2.get(orig);
                    uriMap.put(orig.getURI(), newr.getURI());
                }
                //report on new mapping of uris.
                mappingListener.importedTypeMap(uriMap);

            }
        } catch (DepoException e) {
            throw new MbuilderException("Unable to import modules: an existing module could not be modified because it was locked", e);
        } finally {
            Workbench.unlockread(histMod);
            getLockAccess().commitModel(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

    /**
     * Acquire a write lock on the model.
     *
     * @return the model
     */
    public Model beginWriteModel() {
        return getLockAccess().writelockModel();
    }

    /**
     * Acquire a readlock on the model.
     *
     * @return the model
     */
    public Model beginReadModel() {
        return getLockAccess().readlockModel();
    }

    /**
     * Finish read lock on the model.
     */
    public void endReadModel() {
        getLockAccess().unlockModel();
    }

    /**
     * Commit or abort a write on the model.
     *
     * @param commit true to commit changes.
     */
    public void endWriteModel(boolean commit) {
        getLockAccess().commitModel(commit);
    }

    /**
     * Return true if the RDF.type property of the resource is a valid command type
     * @param resource
     * @return
     */
    private boolean resourceHasValidCommandType(Resource resource) {
        return (resource.hasProperty(RDF.type, Types.Command)
                || resource.hasProperty(RDF.type, Modules.WorkflowCommand)
                || resource.hasProperty(RDF.type, Modules.DispatchCommand)
                || resource.hasProperty(RDF.type, Modules.AntCommand)
                || resource.hasProperty(RDF.type, Modules.BsfCommand));
    }
    /**
     * Given a ModuleRef returns a Jena model with all statements that pertain to it.
     *
     * @param module the module to return as a Model
     * @return
     */
    public Model moduleAsModel(final ModuleRef module) {
        final Model mod = getLockAccess().readlockModel();
        Model outmodel = null;
        try {
            final Resource resource = mod.getResource(module.getMaprefUri());
            final Collection c =
                    getPlugin().getModuleRevisionItemStrategyInstance().getStatements(resource, null);
            outmodel = ModelFactory.createDefaultModel();
            outmodel.setNsPrefix("depo", KM.getURI());
            for (Iterator iter = c.iterator(); iter.hasNext();) {
                final Statement s = (Statement) iter.next();
                outmodel.add(s);
            }
            Resource r = outmodel.getResource(module.getMaprefUri());
            for(NodeIterator ni = outmodel.listObjectsOfProperty(r,Modules.commands);ni.hasNext();){
                RDFNode node = ni.nextNode();
                if (node.isResource()) {
                    Resource cres = (Resource) node.as(Resource.class);
                    if (cres.hasProperty(RDF.type, Modules.WorkflowCommand)
                        && cres.hasProperty(Modules.workflow_commands)) {

                        Seq seq = cres.getProperty(Modules.workflow_commands).getSeq();
                        Seq newseq = outmodel.createSeq();
                        for(NodeIterator ni2=seq.iterator();ni2.hasNext();) {
                            RDFNode v = ni2.nextNode();
                            if(v.isResource()) {
                                Resource ccres = (Resource) v.as(Resource.class);
                                Resource mcres = mod.getResource(ccres.getURI());
                                if (resourceHasValidCommandType(mcres) && mcres.hasProperty(RDFS.label)) {
                                    String label = mcres.getRequiredProperty(RDFS.label).getString();
                                    newseq.add(label);


                                }
                            }
                        }
                        cres.getProperty(Modules.workflow_commands).remove();
                        seq.removeProperties();
                        cres.addProperty(Modules.workflow_commands, newseq);
                    }else if (cres.hasProperty(RDF.type, Modules.WorkflowCommand) && cres.hasProperty(Modules.error_handler_command)) {
                        Resource ehcmd = cres.getProperty(Modules.error_handler_command).getResource();
                        Resource mcres = mod.getResource(ehcmd.getURI());
                        if (resourceHasValidCommandType(mcres) && mcres.hasProperty(RDFS.label)) {
                            String label = mcres.getRequiredProperty(RDFS.label).getString();
                            cres.getProperty(Modules.error_handler_command).changeObject(label);
                        }
                    }
                }

            }
        } finally {
            getLockAccess().unlockModel();
        }
        return outmodel;
    }

    /**
     * Given a ModuleRef returns a Jena model with all statements that pertain to its version history only.
     *
     * @param module the module to return as a Model
     * @return
     */
    public Model moduleHistoryAsModel(final ModuleRef module) {
        final Model mod = getLockAccess().readlockModel();
        final Model histModel = Workbench.archiveAllHistory() ? getArchiveModel() : mod;
        Workbench.readlock(histModel);
        Model outmodel = null;
        try {
            final Resource resource = histModel.getResource(module.getMaprefUri());
            final Collection c =
                    Workbench.getRevisionModelStrategy().getHistoryRevisionItemStrategy().getStatements(resource, null);
            outmodel = ModelFactory.createDefaultModel();
            outmodel.setNsPrefix("depo", KM.getURI());
            outmodel.add(new ArrayList(c));
//            for (Iterator iter = c.iterator(); iter.hasNext();) {
//                final Statement s = (Statement) iter.next();
//                outmodel.add(s);
//            }
        } finally {
            Workbench.unlockread(histModel);
            getLockAccess().unlockModel();
        }
        return outmodel;
    }

    public Model getArchiveModel() {
        return archiveModel;
    }
}
