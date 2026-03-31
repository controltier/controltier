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
 * ModuleMapStrategy.java
 * 
 * User: greg
 * Created: Jun 24, 2004 2:11:54 PM
 * $Id: ModuleMapStrategy.java 8723 2008-10-03 22:09:02Z gschueler $
 */
package org.opendepo.services.mbuilder;


import com.hp.hpl.jena.rdf.model.Model;
import com.controltier.model.gen.ModuleFinder;
import org.opendepo.depo.map.ImportEntityListener;
import org.opendepo.depo.map.MapStrategy;
import org.opendepo.depo.map.Revis;
import org.opendepo.depo.map.ImportTypeMappingListener;
import org.opendepo.depo.DepoException;

import java.util.Collection;
import java.util.Date;
import java.util.Map;


/**
 * ModuleMapStrategy provides methods for manipulating Modules.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8723 $
 */
public interface ModuleMapStrategy extends MapStrategy, ModuleFinder {
    /**
     * Create a new Module
     *
     * @param desc     the module descriptor
     * @param parents  a collection of URIs for parent modules
     * @param commands a collection of URIs for commands.
     *
     * @throws MbuilderException
     */
    public Module createModule(ModuleDesc desc, Collection parents, Collection commands) throws MbuilderException;

    /**
     * Retrieve a module definition.
     *
     * @param maprefUri URI of the module
     *
     * @return a Module instance
     *
     * @throws MbuilderException
     */
    public Module getModule(String maprefUri) throws MbuilderException;

    /**
     * Return true if a module with the maprefUri exists in the map
     *
     * @param maprefUri URI of the module
     *
     * @return true if the module exists
     *
     * @throws MbuilderException
     */
    public boolean moduleExists(String maprefUri) throws MbuilderException;

    /**
     * Retrieve a list of modules which inherit from all of the given super modules
     *
     * @param superModules a Collection of URIs
     *
     * @return
     *
     * @throws MbuilderException
     */
    Collection findMatchingSubmodules(Collection superModules) throws MbuilderException;

    /**
     * Retrieve a list of all modules
     *
     * @return
     *
     * @throws MbuilderException
     */
    Collection listAllModules() throws MbuilderException;

    /**
     * Add a new command definition to a module.
     *
     * @param maprefUri the module URI
     * @param desc      the command description
     *
     * @return the Module
     *
     * @throws MbuilderException
     */
    String addModuleCommand(String maprefUri, CommandDesc desc) throws MbuilderException;

    /**
     * Return a minimal description of a Module
     *
     * @param maprefUri the Module URI
     *
     * @return
     *
     * @throws MbuilderException
     */
    ModuleDesc getModuleDesc(String maprefUri) throws MbuilderException;

    /**
     * Retrieve a list of all modules as descriptions
     *
     * @return Collection of {@link ModuleDesc}
     *
     * @throws MbuilderException
     */
    Map listAllModuleDescs() throws MbuilderException;

    /**
     * Changes the set of super modules for a module.
     *
     * @param maprefUri       the module URI
     * @param superModuleUris a collection of URIs for the super modules
     *
     * @throws MbuilderException
     */
    void updateSuperModules(String maprefUri, Collection superModuleUris) throws MbuilderException;

    /**
     * Remove a command from the given Module.
     *
     * @param maprefUri
     * @param commandUri
     *
     * @return
     *
     * @throws MbuilderException
     */
    Module removeModuleCommand(String maprefUri, String commandUri) throws MbuilderException;

    /**
     * Search for all Modules which have all of the command names.
     * @param names
     * @return
     * @throws MbuilderException
     *
     public Collection findModulesByCommandName(Collection names) throws MbuilderException{
     Model mmod = getLockAccess().readlockModel();
     Model rmod = ModelFactory.createRDFSModel(mmod);
     try {

     } finally {
     getLockAccess().unlockModel();
     }
     }*/

    /**
     * Update a command definition.
     *
     * @param maprefUri  the module URI
     * @param commandUri the command URI
     * @param desc       the new command description
     *
     * @return the updated module
     *
     * @throws MbuilderException
     */
    Module updateModuleCommand(String maprefUri, String commandUri, CommandDesc desc) throws MbuilderException;

    /**
     * Update the settings for the module
     *
     * @param ref        reference to the module
     * @param newDesc    new description.  null properties are not changed.
     * @param newparents new supermodules URIs or null
     *
     * @return the updated module
     *
     * @throws MbuilderException
     */
    Module updateModule(ModuleRef ref, ModuleDesc newDesc, Collection newparents) throws MbuilderException;

    /**
     * Remove a module.
     *
     * @param ref reference to the module.
     *
     * @throws MbuilderException
     */
    void removeModule(ModuleRef ref) throws MbuilderException;

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in       the input RDF
     * @param listener a listener for activity during the import
     *
     * @throws MbuilderException
     */
    void importModules(Model in, ImportEntityListener listener) throws MbuilderException;

    /**
     * Return true if a module with the given name exists in the map
     *
     * @param name name of the module
     *
     * @return true if the module exists
     *
     * @throws MbuilderException
     */
    boolean moduleExistsWithName(String name) throws MbuilderException;

    /**
     * Returns a jena model with all statements for the module resource closure
     *
     * @param module the module ref
     *
     * @return
     *
     * @throws MbuilderException
     */
    Model moduleAsModel(ModuleRef module) throws MbuilderException;

    /**
     * Set the last handler generation time for a command.
     *
     * @param maprefUri  the module URI
     * @param commandUri the command URI
     * @param desc       the new command description
     *
     * @return the updated module
     *
     * @throws MbuilderException
     */
    void setModuleCommandHandlerGenerationTime(String maprefUri, String commandUri, Date when)
        throws MbuilderException;


    /**
     * Set the stagingDirty flag for a module to true or false
     *
     * @param ref   the module ref
     * @param dirty true or false
     *
     * @throws MbuilderException
     */
    void setStagingDirty(ModuleRef ref, boolean dirty) throws MbuilderException;

    /**
     * Retrieve a list of all modules which are submodules of the given module ref
     * (includes the given module in the results).
     *
     * @param ref the module ref
     * @return Collection of {@link Module}
     *
     * @throws MbuilderException
     */
    Collection listAllSubModules(ModuleRef ref) throws MbuilderException;


    /**
     * Set the stagingDirty flag for all submodules of a given module.  Also increments the version number of all
     * sub-modules, not including the super module.
     *
     * @param ref   the module ref
     * @param dirty the dirty flag value
     *
     * @throws MbuilderException
     */
    void setStagingDirtyForSubModules(ModuleRef ref, boolean dirty) throws MbuilderException;

    /**
     * Returns the Revis for the head revision of a module.
     * @param mod the module ref
     * @return the head Revis
     * @throws MbuilderException
     */
    Revis getModuleHeadRevision(ModuleRef mod) throws MbuilderException;

    /**
     * Retrieve a list of all modules which are submodules of the given module ref (includes the given module in the
     * results).
     *
     * @param ref the module ref
     *
     * @return Collection of {@link ModuleDesc}
     *
     * @throws MbuilderException
     */
    Map listAllSubModuleDescs(ModuleRef ref) throws MbuilderException;

    /**
     * Return true if the module staging dirty flag is on for a module.
     * @param ref the module ref
     * @return true if the dirty flag is set
     * @throws MbuilderException
     */
    boolean isStagingDirty(ModuleRef ref) throws MbuilderException;

    /**
     * Get a ModuleRevision given a particular revision of a module.
     * @param revis the module revision
     * @return
     * @throws org.opendepo.depo.DepoException
     * @throws MbuilderException
     */
    ModuleRevision getRevisionModule(Revis revis) throws DepoException, MbuilderException;

    /**
     * Set the stagingDirty flag for all submodules of a given module.  Also increments the version number of all
     * sub-modules, not including the super module, unless increment is set to true.
     *
     * @param ref   the module ref
     * @param dirty the dirty flag value
     * @param increment true to also increment the version number of the parent module.
     *
     * @throws MbuilderException
     */
    void setStagingDirtyForSubModules(ModuleRef ref, boolean dirty, boolean increment) throws MbuilderException;

    /**
     * Set the stagingDirty flag for a module to true or false
     *
     * @param ref   the module ref
     * @param dirty true or false
     * @param increment if true, also increment the revision number of the module.
     *
     * @throws MbuilderException
     */
    void setStagingDirty(ModuleRef ref, boolean dirty, boolean increment) throws MbuilderException;

    /**
     * get the model including statements for aall the given modules
     * @param uris collection of URIs of the modules
     * @param input model to add statements to
     * @return the input model
     * @throws MbuilderException
     */
    Model getModuleModel(Collection uris, Model input) throws MbuilderException;

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in       the input RDF
     * @param listener a listener for activity during the import, or null
     * @param mappingListener a listener to report the mapping of converted URIs
     *
     * @throws MbuilderException
     */
    void importModules(Model in, ImportEntityListener listener, ImportTypeMappingListener mappingListener) throws MbuilderException;

    /**
     * Given a ModuleRef returns a Jena model with all statements that pertain to its version history only.
     *
     * @param module the module to return as a Model
     *
     * @return
     */
    Model moduleHistoryAsModel(ModuleRef module);

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in              the input RDF
     * @param history         a model containing any existing version histories for the imported Modules
     * @param listener        a listener for activity during the import, or null
     * @param mappingListener a listener to report the mapping of converted URIs
     *
     * @throws MbuilderException
     */
    void importModules(Model in, Model history, ImportEntityListener listener, ImportTypeMappingListener mappingListener)
        throws MbuilderException;

    /**
     * Get the URI for the named module.
     * @param name
     * @return
     */
    String getModuleUri(String name);

    /**
     * Set the version history lock to true or false.
     * @param ref the module
     * @param locked the lock value
     * @throws MbuilderException
     * @throws org.opendepo.depo.DepoException
     */
    void setVersionHistoryLocked(ModuleRef ref, boolean locked) throws MbuilderException, DepoException;

    /**
     * Return true if the module is locked.
     * @param ref The Module
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    boolean isVersionHistoryLocked(ModuleRef ref) throws MbuilderException;

    /**
     * Copy a module
     * @param originalMaprefUri
     * @param desc
     * @return
     * @throws MbuilderException
     */
    Module copyModule(String originalMaprefUri, ModuleDesc desc) throws MbuilderException;

    /**
     * Modify the options for a command
     * @param maprefUri
     * @param commandUri
     * @param useOptions if true, then use options for the command
     * @param options COllection of CLIOption instances
     * @throws MbuilderException
     */
    void updateModuleCommandOptions(String maprefUri, String commandUri, boolean useOptions, Collection options) throws MbuilderException;

    /**
     * Acquire a write lock on the model.
     * @return the model
     */
    Model beginWriteModel();

    /**
     * Acquire a readlock on the model.
     * @return the model
     */
    Model beginReadModel();

    /**
     * Finish read lock on the model.
     */
    void endReadModel();

    /**
     * Commit or abort a write on the model.
     * @param commit true to commit changes.
     */
    void endWriteModel(boolean commit);

    /**
     * Creates a duplicate of the inherited command with the same name.
     * @param maprefUri
     * @param commandName
     * @throws MbuilderException
     */
    void overrideModuleCommand(String maprefUri, String commandName) throws MbuilderException;

    /**
     * Change the type of a command.
     * @param maprefUri
     * @param commandUri
     * @param desc the command desc
     * @return
     * @throws MbuilderException
     */
    Module changeModuleCommandType(String maprefUri, String commandUri, CommandDesc desc) throws MbuilderException;

    /**
     * Import RDF statements into the Modules model.
     *
     * @param in              the input RDF
     * @param history         a model containing any existing version histories for the imported Modules
     * @param listener        a listener for activity during the import, or null
     * @param mappingListener a listener to report the mapping of converted URIs
     * @param inputMapping    a set of URI mappings to start with
     *
     * @throws MbuilderException
     */
    void importModules(Model in,
                              Model history,
                              ImportEntityListener listener,
                              ImportTypeMappingListener mappingListener,
                              Map inputMapping)
        throws MbuilderException;

    /**
     * Copy a command with a new name
     * @param maprefUri the module URI
     * @param commandUri the original command URI
     * @param newCommandName the new command Name
     * @param newCommandDescription
     * @return the new command URI
     * @throws org.opendepo.services.mbuilder.MbuilderException
     */
    String copyModuleCommand(String maprefUri, String commandUri, String newCommandName, String newCommandDescription) throws MbuilderException;
}
