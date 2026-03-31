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
// $Id: NewProjectMgr.java 10168 2010-06-28 20:42:08Z gschueler $
//

package org.opendepo.services.project;


import com.controltier.shared.SharedConstants;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Project;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.par.Manifest;
import org.opendepo.depo.par.ParInputStream;
import org.opendepo.depo.par.PatManifest;
import org.opendepo.depo.storedresource.DAVResource;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.services.metadata.DeltaContext;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.utils.DepoTime;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.Date;
import java.util.jar.JarInputStream;


/**
 * ProjectMgr provides interfaces to create and manage projects.
 *
 * @author Alex Honor
 * @version %I%, %G%
 * @since JDK1.3
 */
public class NewProjectMgr {

    // the log4j logging object
    static Logger logger = Logger.getLogger(NewProjectMgr.class.getName());

    public static String DAV_URI = DepoConstants.DAV_URI;

    /**
     * Creates a new <code>ProjectMgr</code> instance. No args
     */
    public NewProjectMgr() {

    }


    /**
     * Returns a String array of registered project definitions
     *
     * @return a <code>String[]</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public String[] listProjects() throws DepoException {
        String projects[] = Workbench.getProjectNames();
        logger.debug("project list is " + Arrays.asList(projects).toString());
        return projects;
    }


    /**
     * Returns a String array of registered project definitions
     *
     * @return a <code>String[]</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public Project getProjectDescription(String name) throws DepoException {
        return Workbench.getProjectDescription(name);
    }

    /**
     * Create a project doc def and associated repositories
     *
     * @param projectName        a <code>String</code> value for project name
     * @param author             a <code>String</code> value for user id creating project
     * @param description        a <code>String</code> value for brief description
     * @param organization       a <code>String</code> for personell group
     * @param guideCollectionUri a <code>String</code> value with default templates
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public ExtMap create(final String projectName, final String author, String description,
                         String organization)
        throws DepoException {
        return create(projectName, author, description, organization, null);
    }
    /**
     * Create a project doc def and associated repositories
     *
     * @param projectName        a <code>String</code> value for project name
     * @param author             a <code>String</code> value for user id creating project
     * @param description        a <code>String</code> value for brief description
     * @param organization       a <code>String</code> for personell group
     * @param guideCollectionUri a <code>String</code> value with default templates
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public ExtMap create(final String projectName, final String author, String description,
                         String organization, final ProjectCreateListener listener)
        throws DepoException {

        if(null!=listener){
            listener.beginProjectCreation(projectName);
        }

        if(null!=listener){
            listener.beginModelCreation(projectName);
        }
        org.opendepo.depo.map.ExtMap xm =
            org.opendepo.services.metadata.Workbench
            .createProject(projectName, organization,
                           description, new DeltaContext() {
                               public String getAuthor() { return author; }

                               public String getComment() { return "Create new Project: " + projectName;}
                           });
        if (null != xm) {
            logger.debug("OK: created ExtKnowledgeMap: " + xm.getProject().toString());
        }
        if(null!=listener){
            listener.finishModelCreation(projectName);
        }

        if(null!=listener){
            listener.beginSeedExtraction();
        }
        //load the seed into the project
        //look for base seed on DAV share
        DAVMgr dav = DAVFacility.instance();
        final DAVResource hres = new DAVResource(DepoConstants.BASE_SEED_JAR_NAME,
                                                 DepoConstants.DAV_SEED_URI,
                                                 "DAVResource",
                                                 "binary");
        URL seedurl = SharedConstants.class.getClassLoader().getResource(
            DepoConstants.RES_SEED_PATH + "/" + DepoConstants.BASE_SEED_JAR_NAME);
        if(null==seedurl) {
            throw new DepoException("Unable to create the new project: the base-seed resource was not found at classpath: "+ DepoConstants.RES_SEED_PATH
                                    + "/" + DepoConstants.BASE_SEED_JAR_NAME);
        }
        long lastmod=0;
        try {
            URLConnection urlConnection = seedurl.openConnection();
            lastmod = urlConnection.getLastModified();

        } catch (IOException e) {

        }
        if (!dav.hasStoredResource(hres) || dav.getModifyDateDate(hres).compareTo(new Date(lastmod)) < 0) {

            //load the base-seed.jar from classpath resources and copy to DAV.
            InputStream jis = NewProjectMgr.class.getClassLoader().getResourceAsStream(
                DepoConstants.RES_SEED_PATH + "/" + DepoConstants.BASE_SEED_JAR_NAME);
            if (null == jis) {
                logger.error(
                    "Could not load " + DepoConstants.BASE_SEED_JAR_NAME + ": seed not found on classpath: "
                    + DepoConstants.RES_SEED_PATH
                    + "/" + DepoConstants.BASE_SEED_JAR_NAME);
            } else {

                if (!dav.hasStoredCollection(DepoConstants.DAV_SEED_URI)) {
                    if (!dav.addStoredCollection(DepoConstants.DAV_SEED_URI)) {
                        logger.error("Could not create seed path on DAV: " + DepoConstants.DAV_SEED_URI);
                    }
                }
                if (!dav.addStoredResource(hres, jis, true)) {
                    logger.error("Could not copy " + DepoConstants.BASE_SEED_JAR_NAME + " to DAV");
                }
            }
        }
        if(null!=listener){
            listener.finishSeedExtraction();
        }
        if(dav.hasStoredResource(hres)){
            if(null!=listener){
                listener.beginSeedInstallation();
            }
            //import the seed from the input stream
            InputStream seedin = dav.getResourceStream(DepoConstants.BASE_SEED_JAR_NAME, DepoConstants.DAV_SEED_URI);
            try {
                JarInputStream jis = new JarInputStream(seedin);
                java.util.jar.Manifest mf = jis.getManifest();
                if(null!=mf){
                    importSeedFromInputStream(mf, jis, new SeedImportParameters() {
                        public String getProject() {
                            return projectName;
                        }

                        public String getAuthorName() {
                            return author;
                        }

                        public boolean isRestageAllSubmodules() {
                            return true;
                        }
                    });

                    if(null!=listener){
                        listener.beginModuleRestaging();
                    }
                    com.networkgps.itnav.projects.Access.restageAllModules(projectName);
                    if(null!=listener){
                        listener.finishModuleRestaging();
                    }
                }else{
                    logger.error(DepoConstants.BASE_SEED_JAR_NAME +
                                 " does not appear to be a valid Jar file");
                }
                jis.close();
            } catch (WorkbenchPluginException e){
                logger.error("Error loading seed into new project: " + e.getMessage(), e);
            } catch (IOException e) {
                logger.error("Error loading seed into new project: " + e.getMessage(), e);
            }
            if(null!=listener){
                listener.finishSeedInstallation();
            }
        }
        Workbench.finishedProjectInitialization(projectName);
        if(null!=listener){
            listener.finishProjectCreation(projectName);
        }
        return xm;

    }

    /**
     * remove a project doc def
     *
     * @param projectName a <code>String</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void remove(String projectName, String author) throws DepoException {
        this.remove(projectName, false, author);
    }

    /**
     * remove a project doc def and optionally associated repos
     *
     * @param projectName a <code>String</code> value
     * @param removeRepos a <code>boolean</code> value to remove associated repositories
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void remove(String projectName, boolean removeRepos, String author) throws DepoException {
        if (removeRepos) {
            // remove projectName collection under maps, views, docs, tasks


            DAVMgr davMgr = DAVFacility.instance();
            String davCollection = null;
            try {
                davCollection = DAV_URI + "/" + projectName;
                if (davMgr.hasStoredCollection(davCollection)) {
                    logger.debug("removing StoredCollection " + davCollection);
                    davMgr.removeStoredCollection(davCollection);
                } else {
                    logger.warn("StoredCollection " + davCollection + " not present");
                }
            } catch (DepoException e) {
                throw new DepoException(DepoErrorCodes.PROJECT_REMOVE_ERROR, 0,
                                        "Failed removing collection: " + davCollection
                                        + " error: " + e.getMessage());
            }
        }

        logger.debug("Removing ProjectDoc definition for project: " + projectName);
        try {
            Workbench.removeProject(projectName, author);
        } catch (DepoException e) {
            throw new DepoException(DepoErrorCodes.PROJECT_REMOVE_ERROR, 0,
                                    "Failed removing ProjectDoc: " + e.getMessage());
        }
    }


    /**
     * Takes one existing project name along with details for a new project and clones first and makes customizations
     * with specified params.
     *
     * @param sourceProjectName  a <code>String</code> value
     * @param targetProjectName  a <code>String</code> value
     * @param author             a <code>String</code> value
     * @param description        a <code>String</code> value
     * @param organization       a <code>String</code> value
     * @param copyContentParam   a <code>String</code> value
     * @param guideCollectionUri a <code>String</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void copy(String sourceProjectName,
                     String targetProjectName,
                     String author,
                     String description,
                     String organization,
                     boolean onlyTypesCopy)
            throws DepoException {
        Workbench.copyProject(sourceProjectName, targetProjectName, organization, description,
            Utility.deltaContext(author, "Duplication of project "+sourceProjectName),
            onlyTypesCopy);
                
    }

    /**
     * archives a project indicated by projectName the resulting parData is sent to a dav store w/timestamped par file.
     *
     * @param projectName a <code>String</code> value
     *
     * @return a <code>String</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public String archiveProject(String projectName, String authorName, ProjectExportParameters params) throws DepoException {
       logger.debug("entering, creating a ByteArrayOutputStream()");

       logger.debug("writing project " + projectName +" to byte stream");
        InputStream inputStream = ProjectHelper.createInputStream(projectName,
                                                                  authorName,
                                                                  params);

       String parName = projectName+"-"+DepoTime.stamp() + ".par";

       logger.debug("archiving data w/ parName " + parName);

       this.archiveData(parName, DepoConstants.DAV_ARCHIVE_URI  + "/" + projectName,
			inputStream);

       return DepoConstants.DAV_ARCHIVE_URI  + "/" + projectName + "/" + parName;
    }

    /**
     * archives a project indicated by projectName the resulting parData is sent to a dav store w/timestamped par file.
     *
     * @param projectName a <code>String</code> value
     *
     * @return a <code>String</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public String createPatternArchive(String projectName, String authorName, PatternExportParameters params)
        throws DepoException, WorkbenchPluginException {
        logger.debug("entering, creating a ByteArrayOutputStream()");
        if (!Workbench.projectExists(projectName)) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "Project does not exist: " + projectName);
        }

        logger.debug("writing project " + projectName + " to byte stream");
        InputStream inputStream = ProjectHelper.createPatternArchiveInputStream(projectName,
                                                                  authorName,
                                                                  params);

        String parName = "Pattern-" +params.getPatternName()+ "-" + DepoTime.stamp() + ".pat";

        logger.debug("archiving data w/ parName " + parName);

        this.archiveData(parName, DepoConstants.DAV_PATTERN_URI ,
                         inputStream);

        return DepoConstants.DAV_PATTERN_URI + "/"  + parName;
    }


    /**
     * archives a project indicated by projectName the resulting parData is sent to a dav store w/timestamped par file.
     *
     * @param projectName a <code>String</code> value
     *
     * @return a <code>String</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public File createTempPatternArchive(String projectName, String authorName, PatternExportParameters params)
        throws DepoException, WorkbenchPluginException, IOException {
        logger.debug("entering, creating a ByteArrayOutputStream()");
        if (!Workbench.projectExists(projectName)) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_MAP, "Project does not exist: " + projectName);
        }

        logger.debug("writing project " + projectName + " to byte stream");
        InputStream inputStream = ProjectHelper.createPatternArchiveInputStream(projectName,
                                                                                authorName,
                                                                                params);

        File tempFile = File.createTempFile("pattern", ".pat");
        FileOutputStream fos = new FileOutputStream(tempFile);
        int r=0;
        byte[] buf=new byte[10240];
        r = inputStream.read(buf);
        while(r>0){
            fos.write(buf, 0, r);
            r = inputStream.read(buf);
        }
        Arrays.fill(buf, (byte) 0);
        buf=null;
        tempFile.deleteOnExit();
        
        return tempFile;

    }
    /**
     * get a previously archived project as a byte stream in par format
     *
     * @param projectName a <code>String</code> value
     * @param archiveId   a <code>String</code> value
     *
     * @return a <code>byte[]</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public byte[] getArchiveData(String projectName, String archiveId) throws DepoException {
        String archiveCollection = DepoConstants.DAV_ARCHIVE_URI + "/" + projectName;

        DAVMgr davMgr = DAVFacility.instance();

        logger.debug("getting binary StoredResource " + archiveCollection + "/" + archiveId);
        StoredResource storedResource = davMgr.getStoredResource(archiveCollection
                                                                 + "/" + archiveId,
                                                                 "BINARY");
        return (byte[]) storedResource.getContents();
    }
    /**
     * get a previously archived project as a byte stream in par format
     * @param projectName a <code>String</code> value
     * @param archiveId a <code>String</code> value
     * @return an InputStream for reading the archive file
     * @exception DepoException if an error occurs
     */
    public InputStream getArchiveStream(String projectName, String archiveId) throws DepoException {
       String archiveCollection = DepoConstants.DAV_ARCHIVE_URI + "/" + projectName; 

       DAVMgr davMgr = DAVFacility.instance();
       
       logger.debug("getting binary StoredResource " + archiveCollection + "/" + archiveId);
       return davMgr.getResourceStream(archiveId,archiveCollection);
    }


    /**
     * imports project par data from the InputStream, identified by projectName.
     *
     * @param projectName a <code>String</code> value
     * @param inputStream an <code>InputStream</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void importParFromInputStream(InputStream inputStream, ProjectImportParameters params)
            throws DepoException {
        ProjectHelper.importParFromInputStream(inputStream, params);
    }


    /**
     * imports project par data from the InputStream, identified by projectName.
     *
     * @param projectName a <code>String</code> value
     * @param inputStream an <code>InputStream</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void importParFromInputStream(Manifest mf,
                                         ParInputStream inputStream, ProjectImportParameters params)
            throws DepoException {


        logger.debug("calling ProjectHelper.importParFromInputStream()");

        ProjectHelper.importParFromInputStream(mf, inputStream, params);

    }


    /**
     * imports project par data from the InputStream, identified by projectName.
     *
     * @param projectName a <code>String</code> value
     * @param inputStream an <code>InputStream</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void importSeedFromInputStream(java.util.jar.Manifest mf,
                                         JarInputStream inputStream, SeedImportParameters params)
        throws DepoException, WorkbenchPluginException {
        ProjectHelper.importSeedFromInputStream(mf, inputStream, params, null, null);
    }
    /**
     * imports project par data from the InputStream, identified by projectName.
     *
     * @param projectName a <code>String</code> value
     * @param inputStream an <code>InputStream</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public String importPatternFromInputStream(InputStream inputStream, PatternImportParameters params)
        throws DepoException {
        return ProjectHelper.importPatternFromInputStream(inputStream, params);
    }


    /**
     * imports project par data from the InputStream, identified by projectName.
     *
     * @param projectName a <code>String</code> value
     * @param inputStream an <code>InputStream</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void importPatternFromInputStream(PatManifest mf,
                                         ParInputStream inputStream, PatternImportParameters params)
        throws DepoException {


        logger.debug("calling ProjectHelper.importParFromInputStream()");

        ProjectHelper.importPatternFromInputStream(mf, inputStream, params);

    }

    /**
     * imports project par data from the InputStream, identified by projectName.
     *
     * @param projectName a <code>String</code> value
     * @param inputStream an <code>InputStream</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public Manifest readParManifest(InputStream inputStream)
            throws DepoException {
        return ProjectHelper.getParManifestFromInputStream(inputStream);
    }


    /**
     * Writes a project's image to provided OutputStream and optionally includes viewTemplates
     *
     * @param projectName          a <code>String</code> value
     * @param includeViewTemplates a <code>boolean</code> value
     * @param outputStream         an <code>OutputStream</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public void writeParToOutputStream(String projectName, String author,
                                       ProjectExportParameters params,
                                       OutputStream outputStream)
            throws DepoException {

        logger.debug("entering w/projectName " + projectName);

        if (null == outputStream) {
            String msg = "OutputStream is null";
            logger.error(msg + " throwing DepoException");
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

        if (!Workbench.projectExists(projectName)) {
            String msg = "Project " + projectName + " does not exist";
            logger.error(msg + " throwing DepoException");
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

        InputStream inputStream = ProjectHelper.createInputStream(projectName,
                                                                  author,
                                                                  params);

        try {
            logger.debug("Copying inputStream to outputStream");
            copyStream(inputStream, outputStream);
        } catch (IOException e) {
            String msg = "Caught IOException for project " + projectName +
                    " error " + e.getMessage();
            logger.error(msg + " throwing DepoException");
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

    }

    /**
     * determines if project projectName exists
     *
     * @param projectName a <code>String</code> value
     *
     * @return a <code>boolean</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    public boolean projectExists(String projectName) throws DepoException {
        String projects[] = this.listProjects();
        if (!Arrays.asList(projects).contains(projectName)) {
            logger.debug("project " + projectName + " does not show up in listProjects()");
            return false;
        }
        return true;

    }


    /**
     * copy project's dav docs
     *
     * @param targetProjectName a <code>String</code> value
     * @param sourceProjectName a <code>String</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    protected void copyProjectDAVDocs(String targetProjectName, String sourceProjectName)
            throws DepoException {

        DAVMgr davMgr = DAVFacility.instance();
        boolean copyStatus = false;


        if (!davMgr.hasStoredCollection(DepoConstants.DAV_URI + "/projects/" + sourceProjectName)) {
            logger.info(sourceProjectName + " does not have dav docs to copy");
            return;
        }

        logger.debug("services.project.ProjectMgr.copyProjectDAVDocs(), copying " +
                     DepoConstants.DAV_URI + "/projects/" + sourceProjectName +
                     " to " + DepoConstants.DAV_URI + "/" + targetProjectName);

        copyStatus = davMgr.copyStoredCollection(DepoConstants.DAV_URI + "/projects/" + sourceProjectName,
                                                 "/projects/" + targetProjectName,
                                                 true);

        if (!copyStatus) {
            String msg = "services.project.ProjectMgr.copyProjectDAVDocs(), failed copying " +
                    sourceProjectName + " to " + targetProjectName;
            logger.debug(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_COPY_ERROR, 0, msg);
        }
    }

    /**
     * writes contents of inputStream to outputStream
     *
     * @param inputStream  an <code>InputStream</code> value
     * @param outputStream an <code>OutputStream</code> value
     *
     * @throws java.io.IOException if an error occurs
     */
    private void copyStream(InputStream inputStream, OutputStream outputStream)
            throws IOException {

        if (null == inputStream) {
            throw new IOException("null inputStream");
        }

        if (null == outputStream) {
            throw new IOException("null outputStream");
        }

        byte[] buf = new byte[65535];

        int i = inputStream.read(buf);
        while (i >= 0) {
            if (i > 0) {
                outputStream.write(buf, 0, i);
            }
            i = inputStream.read(buf);
        }

    }

    /**
     * archives par data into par parName under collection colUri
     *
     * @param parName a <code>String</code> value
     * @param colUri  a <code>String</code> value
     * @param data    a <code>byte[]</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    private void archiveData(String parName, String colUri, byte[] data)
            throws DepoException {

        DAVMgr davMgr = DAVFacility.instance();

        logger.debug("archiving pardata to " + parName + " in collection " + colUri);

        if (!davMgr.hasStoredCollection(colUri)) {
            logger.debug("creating collection " + colUri);
            davMgr.addStoredCollection(colUri);
        }

        logger.debug("creating BINARY StoredResource");
        StoredResource storedResource = StoredResource.create(parName,
                                                              colUri,
                                                              "DAVResource",
                                                              "BINARY");
        storedResource.setContents(data);
        logger.debug("writing data");
        davMgr.addStoredResource(storedResource, false);
    }



    /**
     * archives par data into par parName under collection colUri
     *
     * @param parName a <code>String</code> value
     * @param colUri  a <code>String</code> value
     * @param data    a <code>byte[]</code> value
     *
     * @throws org.opendepo.depo.DepoException
     *          if an error occurs
     */
    private void archiveData(String parName, String colUri, InputStream input)
            throws DepoException {

        DAVMgr davMgr = DAVFacility.instance();

        logger.debug("archiving pardata to " + parName + " in collection " + colUri);

        if (!davMgr.hasStoredCollection(DAVMgr.encode(colUri))) {
            logger.debug("creating collection " + colUri);
            davMgr.addStoredCollection(DAVMgr.encode(colUri));
        }

        logger.debug("creating BINARY StoredResource");
        StoredResource storedResource = StoredResource.create(parName,
                colUri,
                "DAVResource",
                "BINARY");
        logger.debug("writing data");
        davMgr.addStoredResource(storedResource, input, false);
    }
}
