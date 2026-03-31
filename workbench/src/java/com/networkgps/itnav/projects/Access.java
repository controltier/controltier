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
// $Id: Access.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.projects;


import com.networkgps.itnav.instances.KeywordQuery;
import com.networkgps.itnav.process.TempFileManager;
import org.apache.commons.collections.Predicate;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.LabelValueBean;
import org.apache.log4j.Logger;
import org.apache.struts.upload.FormFile;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Project;
import org.opendepo.depo.map.Property;
import org.opendepo.depo.par.Manifest;
import org.opendepo.depo.par.ParInputStream;
import org.opendepo.depo.storedresource.DAVResource;
import org.opendepo.depo.storedresource.StoredCollection;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.storedresource.StoredResourceIterator;
import org.opendepo.services.cmdr.CtlIntegrationException;
import org.opendepo.services.cmdr.IntegrationService;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.MbuilderPlugin;
import org.opendepo.services.mbuilder.ModuleDesc;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.mbuilder.utils.Utility;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.project.ProjectExportParameters;
import org.opendepo.services.project.ProjectFacility;
import org.opendepo.services.project.SeedImportParameters;
import org.opendepo.services.project.ProjectCreateListener;
import org.opendepo.services.property.PropertyFacility;
import org.opendepo.utils.Format;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.jar.JarInputStream;


/**
 * Data access methods for ITNav <code>projectdoc</code> package.
 */
public final class Access {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Access.class.getName());

    public static final String ARCHIVE_COLLECTION = DepoConstants.DAV_ARCHIVE_URI;



    /**
     * Create a new ProjectDoc Obtain resourceOrder by using itnav.classes.Bean and using getResourceSupertype()
     */
    public static void createProject(Bean input)
            throws ResourceException {
        createProject(input, null);
    }
    /**
     * Create a new ProjectDoc Obtain resourceOrder by using itnav.classes.Bean and using getResourceSupertype()
     */
    public static void createProject(final Bean input, final ProjectCreateListener listener)
            throws ResourceException {

        boolean success=false;
        DepoException exception=null;
        try {
            if (Workbench.projectExists(input.getName())) {
                //project already exists.
                return;
            }
            else if(Workbench.isProjectBeingCreatedOrRemoved(input.getName())) {
                throw new ResourceException("Cannot create project " + input.getName()
                                            + ", it is already being created or is being removed. Please wait a few minutes.");
            }
        } catch (DepoException e) {
            throw new ResourceException("Unable to check if project is defined: " + e.getMessage());
        }
        try {
            ProjectFacility.instance().create(input.getName(), input.getAuthor(), input.getDescription(),
                    input.getOrganization(), listener);
            com.networkgps.itnav.instances.Access.fireNodeUpdated(input.getName());
            success=true;
        } catch (DepoException e) {
            exception = e;
            if(null!=listener) {
                listener.failProjectCreation(input.getName(), e);
            }
        }finally{
            if (!success) {
                //mark project as should be removed
                Workbench.prepareToRemoveProject(input.getName());
            }
            //clean up project Initialization state so it is no longer marked as being created
            Workbench.finishedProjectInitialization(input.getName());
        }
        if (!success) {
            //remove any created models prior to throwing exception
            logger.error("failed project create, removing models: " + input.getName());
            try {
                ProjectFacility.instance().remove(input.getName(), true, input.getAuthor());
            } catch (DepoException e) {
                logger.error("Unable to remove models for failed project create: " + e.getMessage(), e);
            }
            throw new ResourceException("Failed creating Project: " + exception.getMessage(), exception);
        }else{
            //if integration is enabled, run ctl-project-create command in ctl
            if(IntegrationService.isIntegrationEnabled()){
                logger.debug("CTL integration is ON.");
                try {
                    logger.info("Inititializing CTL project project: "+ input.getName());
                    IntegrationService.instance().projectSetupCreate(input.getName());
                    logger.info("CTL project project initialization completed.");
                } catch (CtlIntegrationException e) {
                    logger.error("Failed to run create command for ctl: " + e.getMessage(), e);
                }
            } else {
                logger.info("CTL integration is OFF.");
            }
        }
    }

    /**
     * Bootstraps a default project if the configuration has specified it.
     */
    public static void createDefaultProject() {
       /**
         * Create a default project if that setting has been configured and it doesn't already exist.
         */
        final String projectName = PropertyFacility.instance().get("app.project.default.name");
        final String projectDesc = PropertyFacility.instance().get("app.project.default.description");
        final String projectOrgn = PropertyFacility.instance().get("app.project.default.organization");
        try {
            if (null != projectName && !"".equals(projectName)
                    && Workbench.getProjectNames().length < 1
                    && !Workbench.isProjectDefined(projectName)) {
                logger.info("Creating a default project based on these configuration settings: "
                        +"app.project.default.name=" + projectName
                        +", app.project.default.description=" + projectDesc
                        +", app.project.default.organization=" + projectOrgn
                        + " ...");
                Bean input = new Bean();
                input.setAuthor("System");
                input.setName(projectName);
                input.setDescription((null==projectDesc)?"":projectDesc);
                input.setOrganization((null==projectOrgn)?projectName:projectOrgn);
                Access.createProject(input);
                logger.info("Completed creation of default project: " + projectName +".");

            }
        } catch (Exception e) {
            logger.error("Warning! Could not initialize with the default project: " + projectName, e);
        }        
    }


    /**
     * Remove the whole project, but 1st, let's archive it.
     */
    public static void removeProject(Bean input)
            throws ResourceException {

        String projectName = input.getName();
        if (null == projectName || "".equals(projectName)) {
            throw new ResourceException("projectName not provided");
        }

        try {
            Workbench.prepareToRemoveProject(projectName);
            logger.debug("implicitly archiving project " + projectName);
            ProjectFacility.instance().archiveProject(projectName, input.getAuthor(), new ProjectExportParameters() {
                public boolean isIncludeAllModuleJars() {
                    return false;
                }
            });
            logger.debug("removing project " + projectName);
            ProjectFacility.instance().remove(projectName, true, input.getAuthor());
        } catch (DepoException e) {
            throw new ResourceException("Failed archiving/removing Project: " + e.getMessage(), e);
        }
        //if integration is enabled, run ctl-project-remove command in ctl
        if (IntegrationService.isIntegrationEnabled()) {
            logger.debug("CTL integration is ON.");
            try {
                logger.info("Removing CTL project project: " + input.getName());
                IntegrationService.instance().projectSetupRemove(input.getName());
                logger.info("CTL project project removal completed.");
            } catch (CtlIntegrationException e) {
                logger.error("Failed to run remove command for ctl: " + e.getMessage(), e);
            }
        } else {
            logger.info("CTL integration is OFF.");
        }
    }

    /**
     * deserializes projectDoc into a bean
     */
    public static Bean deserializeProjectDoc(String projectName)
            throws ResourceException {
        Bean bean = new Bean();
        Project projectdoc = null;
        try {
            logger.debug("deserializing projectdoc:" + projectName);
            projectdoc = ProjectFacility.instance().getProjectDescription(projectName);
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
        bean.setCreateDate(Workbench.formatDate(projectdoc.getCreateDate()));
        bean.setName(projectdoc.getName());
        bean.setResourceId(projectName);
        bean.setFrameworkProject(projectdoc.getName());
        bean.setDescription(projectdoc.getDescription());
        bean.setAuthor(projectdoc.getAuthor());
        bean.setOrganization(projectdoc.getGroup());

        return bean;
    }


    /**
     * returns a list of existing project's (projects)
     */
    public static List getFrameworkProjects() throws ResourceException {
        String[] projects = {};
        java.util.List projectList = new ArrayList();
        try {
            projects = ProjectFacility.instance().listProjects();
            for (int i = 0; i < projects.length; i++) {
                projectList.add(new LabelValueBean(projects[i], projects[i]));
            }
        } catch (DepoException e) {
            logger.error("Failed listing projects: " + e.getMessage());
            throw new ResourceException("Failed listing documents: " + e.getMessage());
        }
        //return new projectList;
        Collection sortedCollection = new LabelValueBeanSortFilter((Collection) projectList).getResults();
        return new ArrayList(sortedCollection);
    }

    /**
     * copies old project (id by project) to new project (id by name)
     */
    public static void copyProject(Bean input) throws ResourceException, ParameterException {
        String projName = input.getName();
        String sourceDepotName = input.getFrameworkProject();

        logger.info("Copying " + sourceDepotName + " to " + projName);
        try {
            ProjectFacility.instance().copy(sourceDepotName, projName,
                                            input.getAuthor(), input.getDescription(), input.getOrganization(),
                                            "template".equals(input.getCopyContent()));
        } catch (DepoException e) {
            throw new ResourceException("Failed copying project: " +
                                        e.getMessage(), e);
        }
    }

    /**
     * returns # of autoDocs for an existing project
     */
    public static int countAutoDocs(String name) throws ResourceException {
        int nAutoDocs = 0;
        try {
            ExtMap map = MetadataFacility.instance().getProject(name);
                nAutoDocs = map.getAllXforms().size();
        } catch (DepoException e) {

            String msg = "Failed getting Transform count: " + e.getMessage();
            logger.error(msg, e);
            throw new ResourceException(msg, e);
        }
        return nAutoDocs;
    }


    /**
     * writes par data to the provided OutputStream
     */
    public static void writeParToOutputStream(String projectName, String author,
                                              ArchiveParameters params,
                                              OutputStream outputStream)
            throws ResourceException {

        try {
            ProjectFacility.instance().writeParToOutputStream(projectName,
                                                              author,
                                                              params,
                                                              outputStream);
        } catch (DepoException e) {
            throw new ResourceException("Caught DepoException for project " +
                                        projectName + " error " + e.getMessage(),e);
        }
    }

    /**
     * archive project based on its name, returns id of the archived resource
     */
    public static String archiveProject(String projectName, String authorName, ArchiveParameters params) throws ResourceException {
        try {
            return ProjectFacility.instance().archiveProject(projectName, authorName, params);
        } catch (DepoException e) {
            throw new ResourceException("Caught DepoException, error: " + e.getMessage(),e);
        }
    }
    /**
     * archive project based on its name, returns a key for retrieving
     * the temporary file with the {@link com.networkgps.itnav.process.TempFileManager}.
     */
    public static String tempArchiveProject(String projectName, String authorName, ArchiveParameters params) throws ResourceException {
        
        try{
            File f = File.createTempFile("par","par");
            f.deleteOnExit();
            OutputStream outputStream = new FileOutputStream(f);
            Access.writeParToOutputStream(
                projectName, 
                authorName, 
                params,
                outputStream
            );
            outputStream.close();
            return TempFileManager.instance().registerTempFile(f, projectName+"."+Format.stamp()+".par");
        }catch (IOException e){
            throw new ResourceException("Error: "+e.getMessage(),e);
        }
    }

    
    /**
     * unarchives project based on its name and archiveId of the par
     * @param name name of the project
     * @param archiveId name of the archive file
     * @param importOption option for overwriting
     * @param params other options
     */
    public static void unarchiveProject(String name,
                                        String archiveId,
                                        String importOption,
                                        UnarchiveParameters params) throws ResourceException {
        try {
            InputStream archiveIS = 
				ProjectFacility.instance().getArchiveStream(name, archiveId);
            Access.importData(importOption, archiveIS, params);
            archiveIS.close();
        } catch (DepoException e) {
            throw new ResourceException("Caught DepoException, error: " + e.getMessage(), e);
        } catch (IOException e) {
            logger.warn("IOException closing inputstream",e);
        }
    }
    

    /*
     * imports par data from inputStream into new project identified by projectName
     * importOption can be set as new, overwrite (update), and replace
     * @deprecated
     *
    public static void importData(String projectName, String importOption, InputStream inputStream) 
    throws ResourceException {

       try {
          if (importOption.equals("new")) {
             logger.debug("importOption set to new, checking existence of project");
             if (ProjectFacility.instance().projectExists(projectName)) {
                String msg = "Project " + projectName + " already exists";
                throw new ResourceException(msg);
             }
          } else if (importOption.equals("overwrite")) {
             logger.debug("importOption set to overwrite, archiving, then overwriting existing");
             ProjectFacility.instance().archiveProject(projectName);
          } else if (importOption.equals("replace")) {
             logger.debug("importOption set to replace, archiving, then removing, then re-creating");
             ProjectFacility.instance().archiveProject(projectName);
             ProjectFacility.instance().remove(projectName, true);
          }

          logger.debug("calling ProjectFacility.importParFromInputStream()");

          ProjectFacility.instance().importParFromInputStream(
             projectName,
             inputStream
          );
       } catch (DepoException e) {
          throw new ResourceException("Caught DepoException, error: " + e.getMessage());
       }

    }*/


    /**
     * imports par data from inputStream into new project identified by projectName importOption can be set as new,
     * overwrite (update), and replace
     *
     * @param importOption "new","overwrite", or "replace"
     *
     * @return name of the newly created project
     */
    public static void importSeedData(InputStream inputStream, SeedImportParameters params)
        throws ResourceException {

        logger.debug("importSeedData, entering");
        JarInputStream jarInputStream;
        try {
            jarInputStream = new JarInputStream(inputStream);
        } catch (IOException exc) {
            throw new ResourceException("Error reading PAR file: " + exc, exc);
        }
        java.util.jar.Manifest mf = jarInputStream.getManifest();

        try {

            ProjectFacility.instance().importSeedFromInputStream(mf,
                                                                jarInputStream,
                                                                params);
        } catch (DepoException e) {
            throw new ResourceException("Error trying to import Seed archive: " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            throw new ResourceException("Error trying to import Seed archive: " + e.getMessage(), e);
        }

    }
    
    /**
     * imports par data from inputStream into new project identified by projectName importOption can be set as new,
     * overwrite (update), and replace
     * @param importOption "new","overwrite", or "replace"
     * @return name of the newly created project
     */
    public static String importData(String importOption, InputStream inputStream, UnarchiveParameters params)
            throws ResourceException {
        boolean success=false;
        ParInputStream parInputStream;
        try {
            parInputStream = new ParInputStream(inputStream);
        } catch (IOException exc) {
            throw new ResourceException("Error reading PAR file: " + exc, exc);
        }
        Manifest mf = parInputStream.getParManifest();
        String projectName = mf.getProjectName();
        if (mf.getFloatParVersion() < 0.0f || projectName == null || "".equals(projectName)) {
            logger.debug("Bad PAR file: float version: " + mf.getFloatParVersion() + " projectName: " + projectName);
            throw new ResourceException(
                    "Error trying to import PAR file: The file does not appear to be a PAR archive. (Archive version or project name metadata not found.)");
        }
        Exception exception=null;
        try {
            if (importOption.equals("new")) {
                logger.debug("importOption set to new, checking existence of project");
                if (ProjectFacility.instance().projectExists(projectName)) {
                    String msg = "Project " + projectName + " already exists";
                    throw new ResourceException(msg);
                }
            } else if (importOption.equals("overwrite")) {
                logger.debug("importOption set to overwrite, archiving, then overwriting existing");
                ProjectFacility.instance().archiveProject(projectName, "system", new ProjectExportParameters(){
                    public boolean isIncludeAllModuleJars() {
                        return false;
                    }
                }); //XXX could get actual username
                ProjectFacility.instance().remove(projectName, true, params.getAuthor());
            } else if (importOption.equals("replace")) {
                logger.debug("importOption set to replace, archiving, then removing, then re-creating");
                ProjectFacility.instance().archiveProject(projectName, "system", new ProjectExportParameters() {
                    public boolean isIncludeAllModuleJars() {
                        return false;
                    }
                }); //XXX could get actual username
                ProjectFacility.instance().remove(projectName, true, params.getAuthor());
            }

            logger.debug("calling ProjectFacility.importParFromInputStream()");

            ProjectFacility.instance().importParFromInputStream(mf,
                                                                parInputStream,
                                                                params);

            restageAllModules(projectName);
            com.networkgps.itnav.instances.Access.fireNodeUpdated(projectName);
            success=true;

        } catch (DepoException e) {
            success=false;
            exception= new ResourceException("Error trying to import PAR file: " + e.getMessage(), e);
        }finally{

            if (!success) {
                //mark project as should be removed
                Workbench.prepareToRemoveProject(projectName);
            }
            //clean up project Initialization state so it is no longer marked as being created
            Workbench.finishedProjectInitialization(projectName);
        }
        if (!success) {
            //remove any created models prior to throwing exception
            logger.error("failed project create, removing models: " + projectName);
            try {
                ProjectFacility.instance().remove(projectName, true, params.getAuthor());
            } catch (DepoException e) {
                logger.error("Unable to remove models for failed project create: " + e.getMessage(), e);
            }
            throw new ResourceException("Failed creating Project: " + exception.getMessage(), exception);
        } else {
            //if integration is enabled, run ctl-project-create command in ctl
            if (IntegrationService.isIntegrationEnabled()) {
                logger.debug("CTL integration is ON.");
                try {
                    logger.info("Inititializing CTL project project: " + projectName );
                    IntegrationService.instance().projectSetupCreate(projectName);
                    logger.info("CTL project project initialization completed.");
                } catch (CtlIntegrationException e) {
                    logger.error("Failed to run create command for ctl: " + e.getMessage(), e);
                }
            } else {
                logger.info("CTL integration is OFF.");
            }
        }
        return projectName;
    }

    /**
     * go through each type, and determine whether it is staged.
     * if not, then restage it.
     * @param projectName name of the project
     * @throws DepoException
     */
    public static void restageAllModules(String projectName) throws DepoException {
        //
        try {
            ExtMap map = MetadataFacility.instance().getProject(projectName);
            ModuleMapStrategy mod = MbuilderPlugin.get().getModuleMapStrategy(map);
            com.networkgps.mbuilder.Access maccess = new com.networkgps.mbuilder.Access(mod);
            ArrayList redeployModuleNames = new ArrayList();
            Map mods = mod.listAllModuleDescs();
            map.beginWriteMap();
            mod.beginWriteModel();
            boolean modcommit = false;
            try {
                for (Iterator i = mods.keySet().iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    ModuleDesc m = (ModuleDesc) mods.get(uri);
                    if(!map.clsExists(map.getTypeURI(m.getName()))){
                        logger.debug("restageAllModules, test: " + m.getName() + ", no type");
                        continue;
                    }
                    String moduleUri = mod.getModuleUri(m.getName());
                    if (!maccess.hasCurrentRevisionStaged(moduleUri, m)) {
                        try {
                            maccess.generateAndStageHandlers(Utility.moduleRef(moduleUri));
                            redeployModuleNames.add(m.getName());
                        } catch (MbuilderException e) {
                            logger.error("Error generating handler for module: " + m.getName() + ": " + e.getMessage(), e);
                        }
                    }else{
                        try {
                            maccess.copyHeadModuleJar(moduleUri, m);
                        } catch (MbuilderException e) {
                            logger.error("Error copying module head jar for module: " + m.getName() + ": " + e.getMessage(), e);
                        }
                    }
                }
                modcommit=true;
            }finally {
                mod.endWriteModel(modcommit);
                map.endWriteMap(modcommit);
            }
            maccess.redeployIntegrationModules(redeployModuleNames);
        } catch (WorkbenchPluginException e) {
            logger.error("Error generating handlers: " + e.getMessage(), e);
        } catch (MbuilderException e) {
            logger.error("Error generating handlers: " + e.getMessage(), e);
        }
    }

    /**
     * Searches all projects for objects matching the query
     * @param keywordName name of the query type
     * @param keywordValue value of the query
     * @return Collection of {@link com.networkgps.itnav.instances.Bean}s
     * @throws ResourceException
     */
    public static Collection findByProperty(final String keywordName, final String keywordValue) throws ResourceException {
        Collection found = new ArrayList();
        Property property = null;
        class myKQ implements KeywordQuery {
            private String project;


            public String getProject() {
                return project;
            }

            public void setProject(String project) {
                this.project = project;
            }

            public String getKeywordName() {
                return keywordName;
            }

            public String getKeywordValue() {
                return keywordValue;
            }
        }
        myKQ kquery = new myKQ();
        try {
            String[] projects = ProjectFacility.instance().listProjects();
            for (int i=0;i<projects.length;i++) {
                String projectName = projects[i];
                kquery.setProject(projectName);
                found.addAll(com.networkgps.itnav.instances.Access.findByProperty(kquery));
            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
        return found;
    }


    /**
     * imports par data from inputStream into new project identified by projectName importOption can be set as new,
     * overwrite (update), and replace
     */
    public static Manifest readParManifest(FormFile uploaded)
            throws ResourceException {
        try {
            return readParManifest(uploaded.getInputStream());
        } catch (FileNotFoundException exc) {
            throw new ResourceException("File not found: " + exc);
        } catch (IOException exc) {
            throw new ResourceException("IOException :" + exc);
        }
    }

    /**
     * imports par data from inputStream into new project identified by projectName importOption can be set as new,
     * overwrite (update), and replace
     */
    public static Manifest readParManifest(InputStream input)
            throws ResourceException {

        try {
            return ProjectFacility.instance().readParManifest(input);
        } catch (DepoException e) {
            throw new ResourceException("Caught DepoException, error: " + e.getMessage());
        }

    }

    /*
     * import a project based on Bean's uploadFile, projetName, and importOption
     * if importOption is "new", requires project to not exist before import
     * if importOption is "overwrite", performs an archive, then overwrites project 
     *    (prior project existence is insignificant)
     * if importOption is "replace", performs an archive, removes existing project, then writes import data
     *    (prior project existence is insignificant)
     *
     * @deprecated
     *
    public static void importProject(String projectName, Bean input) throws ResourceException {

       logger.debug("importProject, entering");

       FormFile uploadFile = input.getUploadFile();
       String importOption = input.getImportOption();

       InputStream inputStream = null;
       try {

          logger.debug("obtaining projectName's inputStream");

          inputStream = uploadFile.getInputStream();

          Access.importData(projectName, importOption, inputStream);

       } catch (IOException e) {
          throw new ResourceException("Caught IOException, error: " + e.getMessage());
       }
    }
    */
    
    /**
     * import a project based on Bean's uploadFile, projetName, and importOption if importOption is "new", requires
     * project to not exist before import if importOption is "overwrite", performs an archive, then overwrites project
     * (prior project existence is insignificant) if importOption is "replace", performs an archive, removes existing
     * project, then writes import data (prior project existence is insignificant)
     * @return Name of the newly created project
     */
    public static String importProject(Bean input, UnarchiveParameters params) throws ResourceException {

        logger.debug("importProject, entering");

        FormFile uploadFile = input.getUploadFile();
        //Manifest mf = readParManifest(uploadFile);
        //String projectName=mf.getProjectName();
        String importOption = input.getImportOption();

        InputStream inputStream = null;
        try {

            logger.debug("obtaining projectName's inputStream");

            inputStream = uploadFile.getInputStream();

            if (inputStream == null) {
                throw new ResourceException("InputStream from uploaded file was null");
            }
            if (inputStream.available() < 0) {
                throw new ResourceException("InputStream from uploaded file ended prematurely");
            }

            return Access.importData(importOption, inputStream, params);

        } catch (IOException e) {
            throw new ResourceException("Caught IOException, error: " + e.getMessage(), e);
        }
    }

    /**
     * import a project based on Bean's uploadFile, projetName, and importOption if importOption is "new", requires
     * project to not exist before import if importOption is "overwrite", performs an archive, then overwrites project
     * (prior project existence is insignificant) if importOption is "replace", performs an archive, removes existing
     * project, then writes import data (prior project existence is insignificant)
     *
     * @return Name of the newly created project
     */
    public static void installSeed(Bean input, SeedImportParameters params) throws ResourceException {
        try {
            installSeed(input.getUploadFile().getInputStream(), params);
        } catch (IOException e) {
            throw new ResourceException("Caught IOException, error: " + e.getMessage(), e);
        }
    }


    /**
     * import a project based on Bean's uploadFile, projetName, and importOption if importOption is "new", requires
     * project to not exist before import if importOption is "overwrite", performs an archive, then overwrites project
     * (prior project existence is insignificant) if importOption is "replace", performs an archive, removes existing
     * project, then writes import data (prior project existence is insignificant)
     *
     * @param inputStream InputStream of seed to import
     * @param params ImportParameters
     *
     * @return Name of the newly created project
     */
    public static void installSeed(InputStream inputStream, SeedImportParameters params) throws ResourceException {

        logger.debug("InstallSeed, entering");

        try {

            if (inputStream == null) {
                throw new ResourceException("InputStream from uploaded file was null");
            }
            if (inputStream.available() < 0) {
                throw new ResourceException("InputStream from uploaded file ended prematurely");
            }


            Access.importSeedData(inputStream, params);

        } catch (IOException e) {
            throw new ResourceException("Caught IOException, error: " + e.getMessage(), e);
        }
    }
    /**
     * gets list of projects that have archive directories in archive root collection
     */
    public static List getArchiveDirs() throws ResourceException {
        String uri = ARCHIVE_COLLECTION;

        return Access.getDirEnts(uri);
    }

    /**
     * gets list of archived pars for a project
     */
    public static List getArchiveDirEnts(String project) throws ResourceException {

        String uri = ARCHIVE_COLLECTION + "/" + project;
        return Access.getDirEnts(uri);
    }

    public static List getArchiveDirParEnts(String project) throws ResourceException{


        String uri = ARCHIVE_COLLECTION + "/" + project;
        return Access.getDirEnts(uri,new Predicate(){
            public boolean evaluate(Object o) {

                if(o instanceof StoredResource){
                    StoredResource res = (StoredResource) o;
                    if (o instanceof DAVResource) {
                        if (((DAVResource) o).isActuallyCollection()) {
                            return false;
                        }
                    }
                    return res.getDocKey().endsWith(".par");
                }else{
                    return false;
                }
            }
        });
    }
    /**
     * gets list of directory entries for a directory directory is a path name and gets translated to a full uri.
     */

    private static List getDirEnts(String uri) throws ResourceException {

        List dirEnts = new ArrayList();
        StoredCollection webResourceCollection = Access.getWebResourceCollection(uri);

        if (webResourceCollection.isEmpty()) {
            return null;
        }

        //Iterator iter = webResourceCollection.iterator();
        StoredResourceIterator iter = webResourceCollection.getIterator();
        while (iter.hasNext()) {
            StoredResource res = iter.next();

            //String resourceId = DepoPath.getBaseName(res.getPath());
            String resourceId = res.getDocKey();
            logger.debug("Access.getDirEnts(), adding collectionId " + resourceId);
            dirEnts.add(new LabelValueBean(resourceId, resourceId));
        }

        //return dirEnts;
        Collection sortedCollection = new LabelValueBeanSortFilter((Collection) dirEnts).getResults();
        return new ArrayList(sortedCollection);

    }

    /**
     * gets list of directory entries for a directory directory is a path name and gets translated to a full uri.
     */

    private static List getDirEnts(String uri, Predicate pred) throws ResourceException {

        List dirEnts = new ArrayList();
        StoredCollection webResourceCollection = Access.getWebResourceCollection(uri);

        if (webResourceCollection.isEmpty()) {
            return null;
        }

        //Iterator iter = webResourceCollection.iterator();
        StoredResourceIterator iter = webResourceCollection.getIterator();
        while (iter.hasNext()) {
            StoredResource res = iter.next();

            if(!pred.evaluate(res)){
                continue;
            }
            //String resourceId = DepoPath.getBaseName(res.getPath());
            String resourceId = res.getDocKey();
            logger.debug("Access.getDirEnts(), adding collectionId " + resourceId);
            dirEnts.add(new LabelValueBean(resourceId, resourceId));
        }

        //return dirEnts;
        Collection sortedCollection = new LabelValueBeanSortFilter((Collection) dirEnts).getResults();
        return new ArrayList(sortedCollection);

    }
    /**
     * gets a WebResourceCollection identified by its uri
     */
    private static StoredCollection getWebResourceCollection(String uri)
            throws ResourceException {

        StoredCollection webResourceCollection = null;

        DAVMgr davMgr = DAVFacility.instance();

        try {
            // get WebResourceCollection of this collection
            logger.debug("getting StoredCollection " + DepoConstants.DAV_URI + uri);
            webResourceCollection = davMgr.getStoredCollection(uri);

        } catch (DepoException e) {
            logger.error("Access.getWebResourceCollection(), " +
                         "Caught DepoException, message:  " + e.getMessage());
            throw new ResourceException("Failed retrieving web resource: " + e.getMessage());
        }

        // null -> file not directory
        if (null == webResourceCollection) {
            return (StoredCollection) null;
        }


        if (webResourceCollection.isEmpty()) {
            logger.debug("Autodoc.Access.getWebResourceCollection(), " +
                         "webResourceCollection is empty");
        } else {
            logger.debug("Autodoc.Access.getWebResourceCollection(), " +
                         "webResourceCollection is not empty");
        }

        logger.debug("Autodoc.Access.getWebResourceCollection(), returning webResourceCollection");

        return webResourceCollection;
    }

    /**
     * boolean representing existence of the project
     */
    public static boolean projectExists(String projectName) throws ResourceException {
        try {
            return ProjectFacility.instance().projectExists(projectName);
        } catch (DepoException e) {
            throw new ResourceException(e.getMessage());
        }
    }

    /**
     * Performs the workbench archiveModelHistory function on the given model.
     * @param project name of the project
     * @param model "objects","types", or "xforms" to archive the history in that model.
     * @throws ResourceException
     */
    public static void performHistoryArchive(String project, String model) throws ResourceException {
        try {
            if("objects".equals(model)){
                Workbench.archiveObjectModelHistory(project);
            }else if("types".equals(model)){
                Workbench.archiveTypeModelHistory(project);
            }else if("xforms".equals(model)){
                Workbench.archiveXformModelHistory(project);
            } else if ("modules".equals(model)) {
                Workbench.archiveModuleModelHistory(project);
            } else if ("map".equals(model)) {
                Workbench.archiveMapModelHistory(project);
            }else{
                throw new ResourceException("Model to archive was not specified");
            }
        } catch (DepoException e) {
            throw new ResourceException(e.getMessage(), e);
        }
    }
}
