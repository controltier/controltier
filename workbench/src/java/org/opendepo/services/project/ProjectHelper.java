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

package org.opendepo.services.project;


import com.controltier.shared.reports.Constants;
import com.controltier.shared.reports.ReportAgent;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.shared.JenaException;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.networkgps.itnav.ItNavConstants;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.depo.par.*;
import org.opendepo.depo.storedresource.DAVCollection;
import org.opendepo.depo.storedresource.DAVResource;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.storedresource.StoredResourceIterator;
import org.opendepo.services.crypto.CryptoFacility;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.MbuilderPlugin;
import org.opendepo.services.mbuilder.Module;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.tasks.TasksPlugin;
import org.opendepo.utils.ModelHelper;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarInputStream;
import java.util.regex.Matcher;


public class ProjectHelper {

    public static Logger logger = Logger.getLogger(ProjectHelper.class.getName());

    public static String PROJECT_NAME = "PROJECT"; //XXX: use DepoConstants ...?
    public static String PATTERN_MODEL_NAME = "PATTERN"; //XXX: use DepoConstants ...?
    public static String OBJECTS_MODEL_NAME = "Objects"; //XXX: use DepoConstants ...?
    public static String TYPES_MODEL_NAME = "Types"; //XXX: use DepoConstants ...?
    public static String TRANSFORMS_MODEL_NAME = "Transforms"; //XXX: use DepoConstants ...?
    public static String MODULES_MODEL_NAME = "Modules"; //XXX: use DepoConstants ...?

    public static String MODEL_SERIAL_LANG = "RDF/XML"; //XXX: use DepoConstants ...?

    public static String DAV_URI = DepoConstants.DAV_URI;
    public static String PAR_DAV_ROOT = DepoConstants.PAR_DAV_ROOT;
    public static String PAR_MODELS_ROOT = "models"; //XXX: use DepoConstants.PAR_MODELS_ROOT ...?
    public static String PAT_MODULE_JARS_ROOT = "modules"; //XXX: use DepoConstants.PAR_MODELS_ROOT ...?
    public static String PAT_RESOURCES_ROOT = "resources"; //XXX: use DepoConstants.PAR_MODELS_ROOT ...?

    public static String STAGING_PATH = ItNavConstants.MODULE_STAGING_COLLECTION +"/";

    /**
     * takes an inputStream containing PAR data and will import into xmldb/dav
     */
    public static void importParFromInputStream(InputStream inputStream, ProjectImportParameters params)
        throws DepoException {
        ParInputStream parInputStream = null;
        try {
            parInputStream = new ParInputStream(inputStream);
        } catch (IOException exc) {
            String msg = "Caught IOException, error: " + exc.getMessage();
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }
        Manifest mf = parInputStream.getParManifest();
        importParFromInputStream(mf, parInputStream, params);
    }

    /**
     * takes an inputStream containing PAR data and will import into xmldb/dav
     *
     * @param mf             the Manifest from the PAR file
     * @param parInputStream the PAR input data
     * @param params         specification of what to import (null implies all available data)
     */
    public static void importParFromInputStream(Manifest mf,
                                                ParInputStream parInputStream,
                                                ProjectImportParameters params)
        throws DepoException {

        try {
            logger.debug("creating aParInputStream");

            if (mf.getFloatParVersion() < 0.1f) {
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, "This file is not a valid PAR file.");
            } else if (mf.getFloatParVersion() >= 0.2f && mf.getFloatParVersion() < 1.0f) {
                //version <1 has metadata, but only project Name is used
                logger.debug("processing " + mf.getProjectName() + "'s parInputStream");

                //version 0.3 has Modules information
                if (mf.getFloatParVersion() >= 0.3f) {
                    ProjectHelper.importPar_0_3(mf, parInputStream, params);
                } else {
                    ProjectHelper.importPar(mf, parInputStream, params);
                }

            } else {
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                        "Unsupported PAR file format version: " + mf.getFloatParVersion());
            }

            logger.debug("closing aParInputStream");
            parInputStream.close();
        } catch (IOException e) {
            String msg = "Caught IOException, error: " + e.getMessage();
            logger.error(msg, e);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

    }


    /**
     * takes an inputStream containing PAR data and will import into xmldb/dav
     */
    public static String importPatternFromInputStream(InputStream inputStream, PatternImportParameters params)
        throws DepoException {
        ParInputStream parInputStream = null;
        try {
            parInputStream = new ParInputStream(inputStream);
            java.util.jar.Manifest man = parInputStream.getManifest();
            if (!PatManifestImpl.ARCHIVE_TYPE_VALUE.equals(man.getMainAttributes().getValue(PatManifestImpl.ARCH_TYPE))) {
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, "Input archive was not a Pattern archive");
            }
        } catch (IOException exc) {
            String msg = "Caught IOException, error: " + exc.getMessage();
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }
        PatManifestImpl mf = PatManifestImpl.fromInputStream(parInputStream);
        String name = mf.getPatternName();
        importPatternFromInputStream(mf, parInputStream, params);
        return name;
    }

    /**
     * takes an inputStream containing PAR data and will import into xmldb/dav
     *
     * @param mf             the Manifest from the PAR file
     * @param parInputStream the PAR input data
     * @param params         specification of what to import (null implies all available data)
     */
    public static void importPatternFromInputStream(PatManifest mf,
                                                    ParInputStream parInputStream,
                                                    PatternImportParameters params)
        throws DepoException {

        try {
            logger.debug("creating aParInputStream");

            if (mf.getFloatPatVersion() < 0.1f) {
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, "This file is not a valid PAT file.");
            } else if (mf.getFloatPatVersion() >= 0.1f && mf.getFloatPatVersion() < 1.0f) {
                //version <1 has metadata, but only project Name is used
                logger.debug("processing " + mf.getPatternName() + "'s parInputStream");

                ProjectHelper.importPattern(mf, parInputStream, params);


            } else {
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                        "Unsupported PAT file format version: " + mf.getFloatPatVersion());
            }

            logger.debug("closing aParInputStream");
            parInputStream.close();
        } catch (IOException e) {
            String msg = "Caught IOException, error: " + e.getMessage();
            logger.error(msg, e);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

    }

    /**
     * Read the data from the input stream and convert it into a string using the given encoding.
     *
     * @param in
     * @param out
     *
     * @return
     *
     * @throws IOException
     */
    public static void writeInputStreamToOutputStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[10240];
        int c = -1;
        c = in.read(buffer);
        while (c >= 0) {
            if (c > 0) {
                out.write(buffer, 0, c);
            }
            c = in.read(buffer);
        }
    }
    /**
     * A FilterInputStream subclass that does not close the underlying stream when {@link #close()} is called.
     */
    public static class noCloseFilterInputStream extends FilterInputStream{
        public noCloseFilterInputStream(InputStream in){
            super(in);
        }
        public void close() throws IOException {
            //honk.  prevent dav code which reads the stream from closing it.  we need to re-use the stream
            // for each file in the jar.  therefore we override the calls to close on the underlying stream
            //and do nothing.  we close it manually at the end.
        }
    }
    /**
     * Import a Seed jar from an InputStream
     *
     * @param mf    The jar manifest
     * @param jis   The jar input stream
     * @param params The input parameters
     * @param listener        listener to receive callback info about the progress
     * @param mappingListener listener for the mapping of module/type URIs that were imported
     *
     *
     * @throws MbuilderException
     * @throws ResourceException
     */
    public static void importSeedFromInputStream(java.util.jar.Manifest mf,
                                                       JarInputStream jis,
                                      SeedImportParameters params,
                                        final ImportEntityListener listener,
                                        final ImportTypeMappingListener mappingListener)
        throws DepoException, WorkbenchPluginException {

        ExtMap map = MetadataFacility.instance().getProject(params.getProject(),
                                                            params.getAuthorName(),
                                                            "Imported Seed");
        ModuleMapStrategy modmap = MbuilderPlugin.get().getModuleMapStrategy(map);
        com.networkgps.mbuilder.Access modaccess = new com.networkgps.mbuilder.Access(map);
        HashSet modulesToStage = new HashSet();
        map.beginWriteType();
        modmap.beginWriteModel();
        long endTime;
        boolean commit=true;
        try {
            logger.debug("loading seed jar, attributes.");
            if (!"Seed".equals(mf.getMainAttributes().getValue("Archive-Type"))) {
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                        "Uploaded jar file does not appear to contain a Seed.  Manifest did not contain expected values. (attribute 'Archive-Type' was not 'Seed')");
            }

            String seedName = mf.getMainAttributes().getValue("Seed-Name");
            String seedDescription = mf.getMainAttributes().getValue("Seed-Description");
            String seedVersion = mf.getMainAttributes().getValue("Seed-Archive-Version");
            String seedModCount = mf.getMainAttributes().getValue("Seed-Module-Count");

            if (null == seedName) {
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                        "Uploaded jar file does not appear to contain a Seed.  Manifest did not contain the expected 'Seed-Name' value.");

            }
            HashMap superTypesMap = new HashMap();
            HashMap typemap = new HashMap();
            HashMap modfiles = new HashMap();

            long exStart = System.currentTimeMillis();
            //go through the jar files under "modules/" and try to import them
            for (JarEntry entry = jis.getNextJarEntry();entry != null;entry=jis.getNextJarEntry()) {
                if (entry.getName().startsWith("modules/") && entry.getName().endsWith(".jar")) {
                    File tempf = File.createTempFile("seed", "jar");
                    FileOutputStream out = new FileOutputStream(tempf);
                    writeInputStreamToOutputStream(jis, out);
                    out.close();
                    FileInputStream filein = new FileInputStream(tempf);
                    JarInputStream jis2 = new JarInputStream(new noCloseFilterInputStream(filein));
                    java.util.jar.Manifest jmf = jis2.getManifest();
                    if (!"Module".equals(jmf.getMainAttributes().getValue("Archive-Type"))) {
                        logger.warn(
                            "Skipping module during seed import: " + entry.getName()
                            + ", it has incorrect Archive-Type: "
                            + jmf.getMainAttributes().getValue("Archive-Type"));
                        tempf.delete();
                        continue;
                    }
                    if (!"true".equals(jmf.getMainAttributes().getValue("Module-type"))) {

                        logger.warn(
                            "Skipping module during seed import: " + entry.getName() + ", it is not a Module-type.");
                        tempf.delete();
                        continue;
                    }
                    String mname = jmf.getMainAttributes().getValue("Module-Name");
                    String stype = jmf.getMainAttributes().getValue("Module-Supertype-Name");
                    if(modfiles.containsKey(mname)){
                        logger.warn(
                            "Skipping module during seed import: " + entry.getName() + ", a module with name " + mname
                            + " was already seen.");
                        tempf.delete();
                        continue;
                    }
                    logger.debug("Checking module jar: " + entry.getName() + ", name: " + mname + ", stype: " + stype);
                    tempf.deleteOnExit();
                    jis2.close();
                    modfiles.put(mname, tempf);
                    if (null == superTypesMap.get(stype)) {
                        superTypesMap.put(stype, new HashSet());
                    }
                    typemap.put(mname, stype);
                    HashSet subs = (HashSet) superTypesMap.get(stype);
                    subs.add(mname);
                    String supuri = map.getTypeURI(stype);
                }

            }
            long exEnd = System.currentTimeMillis();
            logger.debug("TIME: extract modules to install: " + (exEnd - exStart));
            if(0==modfiles.size()){
                throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR, "No module jars were found to import");
            }
            HashSet unsatisfied = new HashSet();
            //verify that all supertypes found are either builtin, or modules seen (i.e. an entry in modfiles)
            for (Iterator i = superTypesMap.keySet().iterator(); i.hasNext();) {
                String stypename = (String) i.next();

                String supuri = map.getTypeURI(stypename);
                if (map.clsExists(supuri)){
                    continue;
                }
                if (!modfiles.containsKey(stypename)) {
                    unsatisfied.add(stypename);
                }

            }
            if(unsatisfied.size()>0){
                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                        "Cannot Install Seed: Type dependencies are not satisfied.  Missing types: "
                                        + unsatisfied);
            }
            //determine correct order for installing modules.


            HashSet mods = new HashSet(typemap.keySet());
            HashSet supmods = new HashSet(superTypesMap.keySet());
            supmods.removeAll(mods);

            //supmods contains all supertypes that aren't being imported.
            ArrayList installlist=new ArrayList();
            for (Iterator i = supmods.iterator(); i.hasNext();) {
                String s = (String) i.next();
                HashSet hs = (HashSet) superTypesMap.get(s);
                installlist.addAll(hs);
            }

            final HashMap newmapping=new HashMap();
            ImportTypeMappingListener newmappinglistener = new ImportTypeMappingListener(){

                public void importedTypeMap(Map map) {
                    newmapping.putAll(map);
                    if(null!=mappingListener){
                        mappingListener.importedTypeMap(map);
                    }
                }
            };
            logger.debug("Initial module install list: " + installlist);

            if(params.isRestageAllSubmodules()){
                //these are the highest level imported modules with no direct relationship
                modulesToStage.addAll(installlist);
            }
            HashSet installed=new HashSet();
            long startTime = System.currentTimeMillis();
            for (int i =0;i<installlist.size();i++) {
                String typename = (String) installlist.get(i);
                if(installed.contains(typename)){
                    continue;
                }
                File modfile = (File) modfiles.get(typename);
                FileInputStream filein = new FileInputStream(modfile);
                modaccess.importModuleJar(filein, listener, newmappinglistener,false, newmapping);
                if(!params.isRestageAllSubmodules()) {
                    modulesToStage.add(typename);
                }
                filein.close();
                modfile.delete();
                installed.add(typename);
                if(null!=superTypesMap.get(typename)){
                    installlist.addAll((Collection) superTypesMap.get(typename));
                }
            }
            endTime = System.currentTimeMillis();
            logger.debug("TIME: import modules: " + (endTime - startTime));
            commit=true;
        } catch (IOException e) {
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                    "Could not install Seed: IO exception: " + e.getMessage(),
                                    e);
        } catch (ResourceException e) {
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, "Could not install Seed: " + e.getMessage(), e);
        } catch (MbuilderException e) {
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, "Could not install Seed: " + e.getMessage(), e);
        }finally{
            modmap.endWriteModel(commit);
            map.endWriteType(commit);
        }
        long beginStageTime = System.currentTimeMillis();
        logger.debug("TIME: commit models: " + (beginStageTime - endTime));
        beginStageTime = System.currentTimeMillis();

        ArrayList moduleNamesForRedeploy = new ArrayList();
        //create a transaction on the Modules model, because generateAndStageHandlers writes to the model (sets dirty
        //flag on Modules to false)
        map.beginWriteMap();
        modmap.beginWriteModel();
        boolean modcommit=false;
        try{
            //Now stage the modules after committing the changes, so that newly staged modules have correct version number.

            for (Iterator i = modulesToStage.iterator(); i.hasNext();) {
                String typename = (String) i.next();
                try {
                    if(params.isRestageAllSubmodules()){
                        logger.info("Generating and staging jar for module and submodules of: " + typename);
                        Collection modnames=modaccess.generateAndStageHandlersForTree(typename);
                        moduleNamesForRedeploy.addAll(modnames);
                    }else {
                        logger.info("Generating and staging jar for module: " + typename);
                        String modUri = modmap.getModuleUri(typename);
                        modaccess.generateAndStageHandlers(org.opendepo.services.mbuilder.utils.Utility.moduleRef(modUri));
                        moduleNamesForRedeploy.add(typename);
                    }
                } catch (MbuilderException e) {
                    logger.warn("Couldn't re-stage newly imported module", e);
                }

            }
            modcommit=true;
        } finally {
            modmap.endWriteModel(modcommit);
            map.endWriteMap(modcommit);
        }
        long endStageTime = System.currentTimeMillis();
        logger.debug("TIME: stage modules: " + (endStageTime - beginStageTime));
        if(!Workbench.isProjectBeingCreatedOrRemoved(params.getProject())){
            //redeploy modules to local node, only if this is not during the project creation step
            modaccess.redeployIntegrationModules(moduleNamesForRedeploy);
            long endIntegrationTime = System.currentTimeMillis();
            logger.debug("TIME: integration redeploy: " + (endIntegrationTime - endStageTime));
        }
    }
    
    /**
     * takes an inputStream containing PAR data and will import into xmldb/dav
     */
    public static Manifest getParManifestFromInputStream(InputStream inputStream)
        throws DepoException {


        ParInputStream parInputStream = null;
        try {
            logger.debug("creating aParInputStream");
            parInputStream = new ParInputStream(inputStream);
            return parInputStream.getParManifest();
        } catch (IOException e) {
            String msg = "Caught IOException, error: " + e.getMessage();
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

    }

    public static InputStream createPatternArchiveInputStream(String projectName,
                                                              String author,
                                                              PatternExportParameters params)
        throws DepoException, WorkbenchPluginException {
        logger.debug("createPatternArchiveInputStream begin: "+params);

        HashMap nsPrefixMap = new HashMap();
        nsPrefixMap.put("depo", Types.getURI());
        nsPrefixMap.put("dsys", KM.getURI());
        nsPrefixMap.put("prot", Protege.getURI());
        nsPrefixMap.put("rdf", RDF.getURI());
        nsPrefixMap.put("rdfs", RDFS.getURI());
        boolean includeModules = false;

        // use ByteArrayOutputStream to store Par Data for this project
        ByteArrayOutputStream baos = new ByteArrayOutputStream(1024);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd G, HH:mm:ss z");

        ExtMap map = MetadataFacility.instance().getProject(params.getProject());

        if(!map.instanceExists(Utility.instanceRef(params.getTargetUri()))){
            throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                    "Target instance does not exist: " + params.getTargetUri());
        }
        //determine the set of things to be exported

        //instances
        Collection instanceUris = map.getViewInstances(params.getTargetUri(),
                                                       params.getProximity(),
                                                       params.getDirection(),
                                                       Types.Node.getURI() //exclude all nodes and their resources
        );
        String[] publicUris = params.getPublicObjectUris();

        //types
        Collection typeUris = map.getClassesForInstances(instanceUris);


        Model objModel = ModelFactory.createDefaultModel();
        objModel.setNsPrefixes(nsPrefixMap);
        map.getInstanceModel(instanceUris, objModel);

        //rewrite any References which point to this project to have $PROJECT$ as the project name.
        for(StmtIterator smi = objModel.listStatements(null,Types.resource_project,(RDFNode)null);smi.hasNext();){
            Statement stm = smi.nextStatement();
            if (stm.getSubject().hasProperty(RDF.type, Types.Reference)
                && params.getProject().equals(stm.getString())) {
                stm.changeObject("$PROJECT$");
            }
        }

        Model typModel = ModelFactory.createDefaultModel();
        typModel.setNsPrefixes(nsPrefixMap);
        map.getTypeModel(typeUris, typModel);

        //find affected xforms
        Model xfmModel = null;
        Collection xfmUris = null;
        HashSet xfmResources = new HashSet(); //each resource added only once
        if (params.isIncludeTransforms()) {
            xfmUris = map.getXformUris(instanceUris);
            xfmModel = ModelFactory.createDefaultModel();
            xfmModel.setNsPrefixes(nsPrefixMap);
            map.getXformModel(xfmUris, xfmModel);
            for (Iterator i = xfmUris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                Resource xres = xfmModel.getResource(uri);
                if (xres.hasProperty(KM.template_filename)) {
                    xfmResources.add(xres.getProperty(KM.template_filename).getString());
                }
                if (xres.hasProperty(KM.output_filename)) {
                    xfmResources.add(xres.getProperty(KM.output_filename).getString());
                }
            }
        }
        //Model modModel=null;
        Collection modUris = null;
        HashMap modJars = null;
        if (params.isIncludeModules()) {
            MbuilderPlugin mods = MbuilderPlugin.get();
            if (null != mods) {
                ModuleMapStrategy modMap = mods.getModuleMapStrategy(map);
                modUris = map.getResourceProperties(instanceUris, Types.controller_module);
                modJars = new HashMap();
                com.networkgps.mbuilder.Access maccess = new com.networkgps.mbuilder.Access(params.getProject());
                try {
                    //find module jars for those modules
                    for (Iterator i = modUris.iterator(); i.hasNext();) {
                        String moduri = (String) i.next();

                        Module m = modMap.getModule(moduri);
                        Revis mHeadRev = m.getHeadRevision();
                        int vers = null != mHeadRev ? mHeadRev.getRevisionNumber().toInt() : 0;
                        String mname = m.getName();
                        String davuri = maccess.uriForModuleJar(mname, vers);
                        if (DAVFacility.instance().hasStoredResource(davuri)) {
                            modJars.put(davuri, maccess.filenameForModuleJar(mname, vers));
                        } else {
                            //XXX: generate needed module jar? or throw exception?
                            logger.debug("Generating and staging module jar for module: " + mname);
                            maccess.generateAndStageHandlers(
                                org.opendepo.services.mbuilder.utils.Utility.moduleRef(moduri));

                            if (DAVFacility.instance().hasStoredResource(davuri)) {
                                modJars.put(davuri, maccess.filenameForModuleJar(mname, vers));
                            } else {
                                throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                                        "Unable to generate needed module jar: " + mname);
                            }

                        }

                    }
//
//                    modModel = ModelFactory.createDefaultModel();
//                    modModel.setNsPrefixes(nsPrefixMap);

                    //modMap.getModuleModel(modUris, modModel);
                } catch (MbuilderException e) {
                    logger.debug("error: " + e.getMessage(), e);
                    throw new DepoException(DepoErrorCodes.WORKBENCH_PLUGIN_ERROR,
                                            "Error getting module or generating jars: " + e.getMessage());
                }
            }
        }
        //TODO: handle option for Tasks

        //create manifest detailing parameters
        PatManifestImpl mf = new PatManifestImpl(params, sdf.format(new Date()), author, MODEL_SERIAL_LANG);

        logger.debug("writing manifest as first output to output stream: " + mf);
        try {
            File tempFile = File.createTempFile("sys", "arch");
            tempFile.deleteOnExit();
            FileOutputStream fos = new FileOutputStream(tempFile);

            // the parOutputStream that will be wrapped inside a ByteArrayOutputStream
            ParOutputStream parOutputStream = new ParOutputStream(fos, mf);

//add the directory entry
            ParEntry pe = new ParEntry(PAR_MODELS_ROOT + "/");
            parOutputStream.putNextEntry(pe);

//            WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(projectName);
//            ModelFinder find = Workbench.getModelFinder(desc);


            Model pattModel = ModelFactory.createDefaultModel();
            pattModel.setNsPrefixes(nsPrefixMap);
            Resource patRes = pattModel.createResource();
            patRes.addProperty(RDF.type, KM.Pattern);
            patRes.addProperty(RDFS.label, params.getPatternName());
            patRes.addProperty(RDFS.comment, params.getPatternDesc());
            patRes.addProperty(KM.pattern_business_group, params.getPatternBizGroup());
            patRes.addProperty(KM.pattern_technical_group, params.getPatternTechGroup());
            patRes.addProperty(KM.pattern_maintainer_name, params.getPatternMaintainer());
            patRes.addProperty(KM.pattern_maintainer_address, params.getPatternMaintainerAddress());
            patRes.addProperty(KM.pattern_proximity, params.getProximity());
            patRes.addProperty(KM.pattern_direction, params.getDirection());
            patRes.addProperty(KM.pattern_target, pattModel.getResource(params.getTargetUri()));
            for (Iterator i = instanceUris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                patRes.addProperty(KM.pattern_resources, pattModel.getResource(uri));
            }
            if(null != publicUris){
                for(int i=0;i<publicUris.length;i++){
                    String uri = publicUris[i];
                    patRes.addProperty(KM.pattern_resources_public, pattModel.getResource(uri));
                }
            }
            for (Iterator i = typeUris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                patRes.addProperty(KM.pattern_types, pattModel.getResource(uri));
            }
            if (params.isIncludeTransforms()) {
                for (Iterator i = xfmUris.iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    patRes.addProperty(KM.pattern_xforms, pattModel.getResource(uri));
                }
            }
            if (params.isIncludeModules()) {
                for (Iterator i = modUris.iterator(); i.hasNext();) {
                    String uri = (String) i.next();
                    patRes.addProperty(KM.pattern_modules, pattModel.getResource(uri));
                }
            }
            //TODO: tasks



            logger.debug("writing pattern model for: " + params.getPatternName());
            addModelParResources(PATTERN_MODEL_NAME, pattModel, parOutputStream);

            logger.debug("writing objects model: " + OBJECTS_MODEL_NAME);
            addModelParResources(OBJECTS_MODEL_NAME, objModel, parOutputStream);

            logger.debug("writing types model: " + TYPES_MODEL_NAME);
            addModelParResources(TYPES_MODEL_NAME, typModel, parOutputStream);

            if (params.isIncludeTransforms()) {
                logger.debug("writing Xforms model: " + TRANSFORMS_MODEL_NAME);
                DAVMgr dav = DAVFacility.instance();

                //rewrite the output and template filenames to replace any reference to the old Project name
                //with a placeholder.
                ArrayList changes = new ArrayList();
                for (StmtIterator sti = xfmModel.listStatements(null, KM.output_filename, (String) null); sti.hasNext();) {
                    changes.add(sti.nextStatement());
                }
                for (StmtIterator sti = xfmModel.listStatements(null, KM.template_filename, (String) null);
                     sti.hasNext();) {
                    changes.add(sti.nextStatement());
                }
                for (Iterator i = changes.iterator(); i.hasNext();) {
                    Statement stm = (Statement) i.next();
                    String path = stm.getString();
                    String outpath = path.replaceAll("/" + params.getProject() + "/", "/\\$PROJECT\\$/");
                    if (!path.equals(outpath)) {
                        stm.changeObject(outpath);
                    }
                }
                addModelParResources(TRANSFORMS_MODEL_NAME, xfmModel, parOutputStream);
                for (Iterator i = xfmResources.iterator(); i.hasNext();) {
                    String path = (String) i.next();
                    String outpath = path;
                    if (path.startsWith("/" + params.getProject())) {
                        outpath = path.replaceAll("/" + params.getProject() + "/", "/\\$PROJECT\\$/");
                    }
                    if(dav.hasStoredResource(DepoConstants.DAV_URI + path)){
                        dav.addDAVResource(DepoConstants.DAV_URI + path, parOutputStream, PAT_RESOURCES_ROOT + outpath);
                    }
                }
            }

            if (params.isIncludeModules()) {
                MbuilderPlugin mods = MbuilderPlugin.get();
                if (null != mods) {
                    DAVMgr dav = DAVFacility.instance();
                    logger.debug("writing modules jars: ");
                    //addModelParResources(MODULES_MODEL_NAME, modModel, parOutputStream);
                    for (Iterator i = modJars.keySet().iterator(); i.hasNext();) {
                        String davUri = (String) i.next();
                        String name = (String) modJars.get(davUri);
                        dav.addDAVResource(davUri, parOutputStream, PAT_MODULE_JARS_ROOT + "/" + name);
                    }
                }

            }

//                if (includeTasks) {
//                    final TasksPlugin taskPlug = TasksPlugin.get();
//                    final Model tasksModel = Workbench.getModel(taskPlug.getPluginModelName(projectName));
//                    Workbench.readlock(tasksModel);
//                    try {
//                        logger.debug("writing tasks model: " + projectName);
//                        addModelParResources(taskPlug.getPluginModelName(projectName), tasksModel, parOutputStream);
//                    } finally {
//                        Workbench.unlockread(tasksModel);
//                    }
//
//                }


            // TODO: include stuff from dav?
            // addDAVParResources(DAV_URI + "/" + projectName, parOutputStream);

            // done adding to stream
            parOutputStream.close();
            if (CryptoFacility.instance().isEnabledJarSigning()) {
                File tempFile2 = File.createTempFile("temp", "par");
                tempFile2.deleteOnExit();
                CryptoFacility.instance().signJarFile(new JarFile(tempFile), new FileOutputStream(tempFile2));
                logger.debug("PAR archive signed: " + tempFile2.getName());
                if (tempFile.exists()) {
                    tempFile.delete();
                }
                tempFile = tempFile2;
            }

            return new FileInputStream(tempFile);
        } catch (IOException e) {
            String msg = "Caught IOException writing to ParOutputStream, error: " +
                         e.getMessage();
            logger.error(msg, e);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        } catch (CryptoFacility.CryptoException e) {
            logger.error("Crypto error creating PAR file: " + e.getMessage(), e);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, e.getMessage());
        }
    }


    /**
     * Creates an InputStream that will contain Par data compatible with Jar, optionally pars up the doc templates from
     * dav.
     */
    public static InputStream createInputStream(String projectName,
                                                String author, ProjectExportParameters params)
        throws DepoException {

        logger.debug("getting instance of DocumentMgr");

        boolean includeModules = false;

        // use ByteArrayOutputStream to store Par Data for this project
        ByteArrayOutputStream baos = new ByteArrayOutputStream(1024);

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd G, HH:mm:ss z");

        //TODO for new PAR format: output contents based on export parameters, and
        //create manifest detailing parameters
        Manifest mf = new Manifest(projectName, sdf.format(new java.util.Date()), author, MODEL_SERIAL_LANG);
        if (Workbench.getPlugin("Modules") != null && MbuilderPlugin.get() != null) {
            MbuilderPlugin mods = MbuilderPlugin.get();
            Model modmod = Workbench.getModel(mods.getPluginModelName(projectName));
            includeModules = modmod != null;
            mf.setIncludesModules(includeModules);
        }
        boolean includeTasks = false;
        if (Workbench.getPlugin("Tasks") != null && TasksPlugin.get() != null) {
            final TasksPlugin tasks = TasksPlugin.get();
            final Model taskmod = Workbench.getModel(tasks.getPluginModelName(projectName));
            includeTasks = taskmod != null;
            mf.setIncludesTasks(includeTasks);
        }

        logger.debug("writing manifest as first output to output stream: " + mf);
        try {
            File tempFile = File.createTempFile("sys", "arch");
            tempFile.deleteOnExit();
            FileOutputStream fos = new FileOutputStream(tempFile);

            // the parOutputStream that will be wrapped inside a ByteArrayOutputStream
            ParOutputStream parOutputStream = new ParOutputStream(fos, mf);

//add the directory entry
            ParEntry pe = new ParEntry(PAR_MODELS_ROOT + "/");
            parOutputStream.putNextEntry(pe);

            WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(projectName);
            ModelFinder find = Workbench.getModelFinder(desc);

            Model wb = find.getWorkbenchModel();
            Workbench.readlock(wb);
            Workbench.readlock(find.getMapModel());
            Workbench.readlock(find.getTypesModel());
            Workbench.readlock(find.getTypesArchiveModel());
            Workbench.readlock(find.getObjectsModel());
            Workbench.readlock(find.getObjectsArchiveModel());
            Workbench.readlock(find.getXformsModel());
            Workbench.readlock(find.getXformsArchiveModel());
            //TODO: export Archive models as well...also do the import
            try {
                Model projModel = wb.query(new SimpleSelector(wb.getResource(desc.getURI()), null, (RDFNode) null));
                projModel.add(KM.WorkbenchInst, KM.project, projModel.getResource(desc.getURI()));
                Resource projRes = projModel.getResource(desc.getURI());
                if (!projRes.hasProperty(KM.project_base_ns)) {
                    projRes.addProperty(KM.project_base_ns, desc.getBaseNamespaceURI());
                }

                logger.debug("writing proj model: " + projectName);
                addModelParResources(PROJECT_NAME, projModel, parOutputStream);

                logger.debug("writing map model: " + desc.getMapModel());
                addModelParResources(desc.getMapModel(), find.getMapModel(), parOutputStream);

                logger.debug("writing types model: " + desc.getTypeModel());
                addModelParResources(desc.getTypeModel(), find.getTypesModel(), parOutputStream);

                logger.debug("writing objects model: " + desc.getObjectModel());
                addModelParResources(desc.getObjectModel(), find.getObjectsModel(), parOutputStream);

                logger.debug("writing Xforms model: " + desc.getXformModel());
                addModelParResources(desc.getXformModel(), find.getXformsModel(), parOutputStream);

                logger.debug("writing types archive model: " + desc.getTypeModel());
                addModelParResources(Workbench.MODEL_NAME_PREFIX_ARCHIVE+desc.getTypeModel(), find.getTypesArchiveModel(), parOutputStream);

                logger.debug("writing objects archive model: " + desc.getObjectModel());
                addModelParResources(Workbench.MODEL_NAME_PREFIX_ARCHIVE + desc.getObjectModel(), find.getObjectsArchiveModel(), parOutputStream);

                logger.debug("writing Xforms archive model: " + desc.getXformModel());
                addModelParResources(Workbench.MODEL_NAME_PREFIX_ARCHIVE + desc.getXformModel(), find.getXformsArchiveModel(), parOutputStream);

                if (includeModules) {
                    MbuilderPlugin mods = MbuilderPlugin.get();

                    try {
                        Model modmod = mods.getPluginModel(projectName);
                        Model modmodarc = mods.getPluginArchiveModel(projectName);


                        Workbench.readlock(modmod);
                        Workbench.readlock(modmodarc);
                        try {
                            logger.debug("writing modules model: " + projectName);
                            addModelParResources(mods.getPluginModelName(projectName), modmod, parOutputStream);
                            addModelParResources(mods.getPluginArchiveModelName(projectName), modmodarc, parOutputStream);
                        } finally {
                            Workbench.unlockread(modmodarc);
                            Workbench.unlockread(modmod);
                        }
                    } catch (WorkbenchPluginException e) {
                        logger.error("Error reading Module Models: " + e.getMessage(), e);
                        throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                                "Error reading Module models: " + e.getMessage());
                    }


                }

                if (includeTasks) {
                    final TasksPlugin taskPlug = TasksPlugin.get();
                    try {
                        final Model tasksModel = taskPlug.getPluginModel(projectName);
                        final Model tasksModelArch = taskPlug.getPluginArchiveModel(projectName);

                        Workbench.readlock(tasksModel);
                        Workbench.readlock(tasksModelArch);
                        try {
                            logger.debug("writing tasks model: " + projectName);
                            addModelParResources(taskPlug.getPluginModelName(projectName), tasksModel, parOutputStream);
                            addModelParResources(taskPlug.getPluginArchiveModelName(projectName), tasksModelArch, parOutputStream);
                        } finally {
                            Workbench.unlockread(tasksModelArch);
                            Workbench.unlockread(tasksModel);
                        }
                    } catch (WorkbenchPluginException e) {
                        logger.error("Error reading Tasks Models: " + e.getMessage(), e);
                        throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR,
                                                "Error reading Tasks Models: " + e.getMessage());
                    }

                }
            } finally {
                Workbench.unlockread(find.getXformsArchiveModel());
                Workbench.unlockread(find.getXformsModel());
                Workbench.unlockread(find.getObjectsArchiveModel());
                Workbench.unlockread(find.getObjectsModel());
                Workbench.unlockread(find.getTypesArchiveModel());
                Workbench.unlockread(find.getTypesModel());
                Workbench.unlockread(find.getMapModel());
                Workbench.unlockread(wb);
            }

            HashMap renameMap=null;
            if(!params.isIncludeAllModuleJars()){
                //only include the latest version of the module jars found
                String modulesUri = DAV_URI + "/projects/" + projectName + STAGING_PATH;
                DAVMgr dav = DAVFacility.instance();
                ArrayList excludeList = new ArrayList(); //list of dav resources to exclude from par
                HashSet headset = new HashSet();
                if(dav.hasStoredCollection(modulesUri)){
                    DAVCollection mods = dav.getStoredCollection(modulesUri);
                    HashMap found = new HashMap(); //map from module name to largest version number found among jars
                    java.util.regex.Pattern p = java.util.regex.Pattern.compile("^(.*?)-(\\d+|head)\\.jar$");
                    for(StoredResourceIterator sti = mods.getIterator();sti.hasNext();){
                        DAVResource sr = (DAVResource) sti.next();
                        String name = sr.getDocKey();
                        Matcher m = p.matcher(name);
                        if (!sr.isActuallyCollection() && m.matches()) {
                            String mname = m.group(1);
                            String num = m.group(2);
                            if(headset.contains(mname)){
                                //already saw head jar, so exclude this jar
                                excludeList.add("/" + projectName + STAGING_PATH + name);
                                continue;
                            }
                            if("head".equals(num)){
                                headset.add(mname);
                                if(found.containsKey(mname)){
                                    //exclude what we thought was the highest version number jar.
                                    int i = ((Integer) found.get(mname)).intValue();
                                    excludeList.add("/" + projectName + STAGING_PATH + mname + "-" + i + ".jar");
                                    found.remove(mname);
                                }
                                continue;
                            }
                            int n;
                            try {
                                n = Integer.parseInt(num);
                            } catch (NumberFormatException e) {
                                excludeList.add("/" + projectName + STAGING_PATH + name);
                                continue;
                            }
                            if (!found.containsKey(mname)) {
                                found.put(mname, new Integer(n));
                            } else {
                                int i = ((Integer) found.get(mname)).intValue();
                                if (n > i) {
                                    found.put(mname, new Integer(n));
                                    excludeList.add("/" + projectName + STAGING_PATH + mname + "-" + i + ".jar");
                                } else {

                                    excludeList.add("/" + projectName + STAGING_PATH + name);
                                }
                            }
                        } else {
                            excludeList.add("/" + projectName + STAGING_PATH + name);
                        }

                    }

                    //now determine which modules that don't have -head.jar files get turned into one.
                    //i.e. the latest version number jar file is copied as -head.jar
                    if(found.size()>0){
                        renameMap=new HashMap();
                        for(Iterator j = found.keySet().iterator();j.hasNext();){

                            String mname = (String) j.next();
                            Integer v = (Integer) found.get(mname);
                            renameMap.put("/projects/" + projectName + STAGING_PATH + mname + "-" + v + ".jar",
                                          "/projects/" + projectName + STAGING_PATH + mname + "-head.jar");
                        }

                    }
                }
                //logger.debug("!include all module jars, exclude: " + excludeList);
                addDAVParResources(DAV_URI + "/projects/" + projectName, parOutputStream, excludeList, renameMap);
            }else{
                addDAVParResources(DAV_URI + "/projects/" + projectName, parOutputStream);
            }

            // done adding to stream
            parOutputStream.close();
            if (CryptoFacility.instance().isEnabledJarSigning()) {
                File tempFile2 = File.createTempFile("temp", "par");
                tempFile2.deleteOnExit();
                CryptoFacility.instance().signJarFile(new JarFile(tempFile), new FileOutputStream(tempFile2));
                logger.debug("PAR archive signed: " + tempFile2.getName());
                if (tempFile.exists()) {
                    tempFile.delete();
                }
                tempFile = tempFile2;
            }

            return new FileInputStream(tempFile);
        } catch (IOException e) {
            String msg = "Caught IOException writing to ParOutputStream, error: " +
                         e.getMessage();
            logger.error(msg, e);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        } catch (CryptoFacility.CryptoException e) {
            logger.error("Crypto error creating PAR file: " + e.getMessage(), e);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, e.getMessage());
        }

        //logger.debug("converting parOutputStream to byteArray");

        // Convert ByteArrayOutputStream to a ByteArrayInputStream and return
//				ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
//				return (InputStream) bais;
    }


    /**
     * Writes a Jena Model into the par outputstream using the given name for the file name.
     *
     */
    private static void addModelParResources(String name, Model jenaModel, ParOutputStream pos)
        throws IOException {
        logger.debug("placing StoredResourceCollection onto parOutputStream");
        pos.putNextEntry(PAR_MODELS_ROOT + "/" + name, jenaModel, null, MODEL_SERIAL_LANG);

    }

    /**
     * walks the dav tree from collection referenced by colUri and places directories and documents it encounters onto
     * the provided ParOutputStream
     */
    private static void addDAVParResources(String colUri, ParOutputStream pos)
        throws DepoException, IOException {

        DAVMgr davMgr = DAVFacility.instance();

        if (!davMgr.hasStoredCollection(colUri)) {
            return;
        }
        if (!colUri.endsWith("/")) {
            colUri += "/";
        }
        davMgr.parWalk(colUri, pos);
    }

    /**
     * walks the dav tree from collection referenced by colUri and places directories and documents it encounters onto
     * the provided ParOutputStream
     */
    private static void addDAVParResources(String colUri, ParOutputStream pos, Collection exclude)
        throws DepoException, IOException {
        addDAVParResources(colUri, pos, exclude, null);
    }

    /**
     * walks the dav tree from collection referenced by colUri and places directories and documents it encounters onto
     * the provided ParOutputStream
     */
    private static void addDAVParResources(String colUri, ParOutputStream pos, Collection exclude, Map rename)
        throws DepoException, IOException {

        DAVMgr davMgr = DAVFacility.instance();

        if (!davMgr.hasStoredCollection(colUri)) {
            return;
        }
        if (!colUri.endsWith("/")) {
            colUri += "/";
        }
        davMgr.parWalk(colUri, pos, exclude, rename);
    }
    

    /**
     * imports par data to a project from manifest file version 0.2
     */
    private static void importPar(ParManifest mf, ParInputStream parInputStream, ProjectImportParameters params)
        throws DepoException, IOException {
        importPar(mf.getProjectName(), mf.getModelLanguage(), parInputStream, params, false, false, false, false);
    }

    /**
     * imports par data to a project from manifest file version 0.3
     */
    private static void importPar_0_3(ParManifest_0_3 mf,
                                      ParInputStream parInputStream,
                                      ProjectImportParameters params)
        throws DepoException, IOException {
        importPar(mf.getProjectName(),
                  mf.getModelLanguage(),
                  parInputStream,
                  params,
                  true,
                  mf.getBooleanIncludesModules(),
                  true, mf.getBooleanIncludesTasks());
    }


    /**
     * imports par data to a project
     */
    private static void importPar(String projectName,
                                  String language,
                                  ParInputStream parInputStream,
                                  ProjectImportParameters params,
                                  boolean supportsModules,
                                  boolean hasModules,
                                  boolean supportsTasks, boolean hasTasks)
        throws DepoException, IOException {
        boolean isData = false;

        if (parInputStream.available() > 0) {
            isData = true;
        }
        FilterInputStream fis = new FilterInputStream(parInputStream) {
            public void close() throws IOException {
                logger.debug("close called on filterinputstream, doing nothing");
            }
        };

        logger.debug("reading parInputStream");

        Model proj, map, typ, obj, xfm;
        proj = null;
        boolean commit = false;
        boolean createdMap = false;
        boolean createdXforms = false;
        boolean createdTypes = false;
        boolean createdObjects = false;
        boolean createdModules = false;
        boolean createdTasks = false;
            if (Workbench.projectExists(projectName)) {
                throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                        "The project already exists: " + projectName);
            }
            Workbench.beginProjectInitialization(projectName);
            while (isData) {
                logger.debug("getting parEntry");

                ParEntry parEntry = parInputStream.getNextParEntry();

                if (parInputStream.available() == 0) {
                    break;
                }
                if (parEntry == null) {
                    break;
                }

                String parPath = parEntry.getName();
                if (parPath.equals("META-INF") || parPath.startsWith("META-INF/")) {
                    continue;
                }
                if (!ProjectHelper.parPathConforms(parPath, projectName)) {
                    String msg = "project archive contains path " + parPath + " and does not match project " +
                                 projectName;
                    //question: maybe just skip this file, and not throw an exception? - gws 12/15/04
                    throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR, msg);
                }

                if (parEntry.isDirectory()) {
                    logger.debug("ParEntry path " + parPath + " is a directory, creating/continuing");
                    String shavedParPath = null;
                    if (parPath.endsWith("/")) {
                        shavedParPath = parPath;
                        while (shavedParPath.endsWith("/")) {
                            shavedParPath = shavedParPath.substring(0, shavedParPath.length() - 1);
                        }
                    } else {
                        shavedParPath = parPath;
                    }
                    if (shavedParPath.equals(PAR_MODELS_ROOT) || shavedParPath.startsWith(PAR_MODELS_ROOT + "/")) {
                        continue;
                    }
                    try {
                        createCollectionFromParPath(shavedParPath);
                    } catch (DepoException e) {
                        logger.warn("Error creating DAV collection during PAR import: " + e.getMessage(), e);
                    } catch (IOException e) {
                        logger.warn("Error creating DAV collection during PAR import: " + e.getMessage(), e);
                    }
                    continue;
                }
                logger.debug("ParEntry path " + parPath + " is a file, processing");
                //Model tempModel=null;
                if (parPath.startsWith(PAR_MODELS_ROOT + "/")) {
                    if (supportsModules
                        && parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_MODULES + projectName)) {
                        if (hasModules && Workbench.getPlugin("Modules") != null) {
                            MbuilderPlugin mbp = MbuilderPlugin.get();
                            if (null != mbp) {
                                String mname = mbp.getPluginModelName(projectName);
                                if (Workbench.hasModel(mname)) {
                                    logger.warn("Removing existing model: " + mname
                                                + ", replacing with imported model file");
                                    Workbench.removeModel(mname);
                                }
                                Model modmod = Workbench.createModel(mname);
                                Workbench.writelock(modmod);
                                try {
                                    modmod.read(fis, null, language);
                                    createdModules = true;
                                    logger.debug("Imported Module model data for project " + projectName);
                                } finally {

                                    if (createdModules) {
                                        Workbench.unlockwrite(modmod);
                                    } else {
                                        Workbench.unwrite(modmod);
                                        Workbench.removeModel(mname);
                                    }
                                }
                            }

                        }
                    } else  if (supportsModules
                                && parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_ARCHIVE
                                                  + Workbench.MODEL_NAME_PREFIX_MODULES
                                                  + projectName)) {

                        if (hasModules && Workbench.getPlugin("Modules") != null) {
                            MbuilderPlugin mbp = MbuilderPlugin.get();
                            if (null != mbp) {
                                String mname = mbp.getPluginArchiveModelName(projectName);
                                if (Workbench.hasModel(mname)) {
                                    logger.warn("Removing existing model: " + mname
                                                + ", replacing with imported model file");
                                    Workbench.removeModel(mname);
                                }
                                Model modmod = Workbench.createModel(mname);
                                Workbench.writelock(modmod);
                                try {
                                    modmod.read(fis, null, language);
                                    createdModules = true;
                                    logger.debug("Imported Module archive model data for project " + projectName);
                                } finally {

                                    if (createdModules) {
                                        Workbench.unlockwrite(modmod);
                                    } else {
                                        Workbench.unwrite(modmod);
                                        Workbench.removeModel(mname);
                                    }
                                }
                            }

                        }
                    } else if (supportsTasks
                               && parPath.equals(
                                   PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_TASKS + projectName)) {
                        if (hasTasks && Workbench.getPlugin("Tasks") != null) {
                            final TasksPlugin taskPlugin = TasksPlugin.get();
                            if (null != taskPlugin) {
                                String mname = taskPlugin.getPluginModelName(projectName);
                                if (Workbench.hasModel(mname)) {
                                    logger.warn(
                                        "Removing existing model: " + mname + ", replacing with imported model file");
                                    Workbench.removeModel(mname);
                                }
                                final Model taskmod = Workbench.createModel(mname);
                                Workbench.writelock(taskmod);
                                try {
                                    taskmod.read(fis, null, language);
                                    createdTasks = true;
                                    logger.debug("Imported Tasks model data for project " + projectName);
                                } finally {

                                    if (createdTasks) {
                                        Workbench.unlockwrite(taskmod);
                                    } else {
                                        Workbench.unwrite(taskmod);
                                        Workbench.removeModel(mname);
                                    }
                                }
                            }
                        }
                    } else if (supportsTasks
                               && parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_ARCHIVE
                                                 + Workbench.MODEL_NAME_PREFIX_TASKS
                                                 + projectName)) {

                        if (hasTasks && Workbench.getPlugin("Tasks") != null) {
                            final TasksPlugin taskPlugin = TasksPlugin.get();
                            if (null != taskPlugin) {
                                String mname = taskPlugin.getPluginArchiveModelName(projectName);
                                if (Workbench.hasModel(mname)) {
                                    logger.warn("Removing existing model: " + mname
                                                + ", replacing with imported model file");
                                    Workbench.removeModel(mname);
                                }
                                final Model taskmod = Workbench.createModel(mname);
                                Workbench.writelock(taskmod);
                                try {
                                    taskmod.read(fis, null, language);
                                    createdTasks = true;
                                    logger.debug("Imported Tasks archive model data for project " + projectName);
                                } finally {

                                    if (createdTasks) {
                                        Workbench.unlockwrite(taskmod);
                                    } else {
                                        Workbench.unwrite(taskmod);
                                        Workbench.removeModel(mname);
                                    }
                                }
                            }
                        }
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/" + PROJECT_NAME)) {
                        logger.debug("load project model");
                        proj = ModelFactory.createDefaultModel();
                        proj.read(fis, null, language);
                        logger.debug("loaded project model");
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_MAP + projectName)) {
                        logger.debug("Import Map model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();
                        String mname = Workbench.MODEL_NAME_PREFIX_MAP + projectName;
                        if (Workbench.hasModel(mname)) {
                            logger.warn("Removing existing model: " + mname + ", replacing with imported model file");
                            Workbench.removeModel(mname);
                        }
                        map = Workbench.createModel(mname);
                        Workbench.writelock(map);
                        try {
                            // map.add(tempModel);
                            map.read(fis, null, language);
                            createdMap = true;
                            logger.debug("Imported Map model data for project " + projectName);
                        } finally {
                            if (createdMap) {
                                Workbench.unlockwrite(map);
                            } else {
                                Workbench.unwrite(map);
                                Workbench.removeModel(mname);
                            }
                        }
                        //tempModel=null;

                    } else if (parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_TYPES + projectName)) {
                        logger.debug("Import Types model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();
                        String mname = Workbench.MODEL_NAME_PREFIX_TYPES + projectName;
                        if (Workbench.hasModel(mname)) {
                            logger.warn("Removing existing model: " + mname + ", replacing with imported model file");
                            Workbench.removeModel(mname);
                        }
                        typ = Workbench.createModel(mname);
                        Workbench.writelock(typ);
                        try {
                            typ.read(fis, null, language);
                            //typ.add(tempModel);
                            createdTypes = true;
                            logger.debug("Imported Types model data for project " + projectName);
                        } finally {
                            if (createdTypes) {
                                Workbench.unlockwrite(typ);
                            } else {
                                Workbench.unwrite(typ);
                                Workbench.removeModel(mname);
                            }
                        }
                        //tempModel=null;
                    } else if (parPath.equals(
                        PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_ARCHIVE
                        + Workbench.MODEL_NAME_PREFIX_TYPES
                        + projectName)) {

                        logger.debug("Import Types Archive archive model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();
                        String mname = Workbench.MODEL_NAME_PREFIX_ARCHIVE + Workbench.MODEL_NAME_PREFIX_TYPES
                                       + projectName;
                        if (Workbench.hasModel(mname)) {
                            logger.warn("Removing existing model: " + mname + ", replacing with imported model file");
                            Workbench.removeModel(mname);
                        }
                        typ = Workbench.createModel(mname);
                        Workbench.writelock(typ);
                        try {
                            typ.read(fis, null, language);
                            //typ.add(tempModel);
                            createdTypes = true;
                            logger.debug("Imported Types Archive model data for project " + projectName);
                        } finally {
                            if (createdTypes) {
                                Workbench.unlockwrite(typ);
                            } else {
                                Workbench.unwrite(typ);
                                Workbench.removeModel(mname);
                            }
                        }
                        //tempModel=null;
                    } else if (parPath.equals(
                        PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_OBJECTS + projectName)) {
                        logger.debug("Import Objects model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();
                        String mname = Workbench.MODEL_NAME_PREFIX_OBJECTS + projectName;
                        if (Workbench.hasModel(mname)) {
                            logger.warn("Removing existing model: " + mname + ", replacing with imported model file");
                            Workbench.removeModel(mname);
                        }
                        obj = Workbench.createModel(mname);
                        Workbench.writelock(obj);
                        try {
                            obj.read(fis, null, language);
                            //obj.add(tempModel);
                            createdObjects = true;
                            logger.debug("Imported Objects model data for project " + projectName);
                        } finally {
                            if (createdObjects) {
                                Workbench.unlockwrite(obj);
                            } else {
                                Workbench.unwrite(obj);
                                Workbench.removeModel(mname);
                            }
                        }
                        //tempModel=null;
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_ARCHIVE
                                              + Workbench.MODEL_NAME_PREFIX_OBJECTS
                                              + projectName)) {

                        logger.debug("Import Objects Archive model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();
                        String mname = Workbench.MODEL_NAME_PREFIX_ARCHIVE + Workbench.MODEL_NAME_PREFIX_OBJECTS
                                       + projectName;
                        if (Workbench.hasModel(mname)) {
                            logger.warn("Removing existing model: " + mname + ", replacing with imported model file");
                            Workbench.removeModel(mname);
                        }
                        obj = Workbench.createModel(mname);
                        Workbench.writelock(obj);
                        try {
                            obj.read(fis, null, language);
                            //obj.add(tempModel);
                            createdObjects = true;
                            logger.debug("Imported Objects Archive model data for project " + projectName);
                        } finally {
                            if (createdObjects) {
                                Workbench.unlockwrite(obj);
                            } else {
                                Workbench.unwrite(obj);
                                Workbench.removeModel(mname);
                            }
                        }
                        //tempModel=null;
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_XFORMS + projectName)) {
                        logger.debug("Import Xforms model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();
                        String mname = Workbench.MODEL_NAME_PREFIX_XFORMS + projectName;
                        if (Workbench.hasModel(mname)) {
                            logger.warn("Removing existing model: " + mname + ", replacing with imported model file");
                            Workbench.removeModel(mname);
                        }
                        xfm = Workbench.createModel(mname);
                        Workbench.writelock(xfm);
                        try {
                            xfm.read(fis, null, language);
                            //xfm.add(tempModel);
                            createdXforms = true;
                            logger.debug("Imported Xforms model data for project " + projectName);
                        } finally {
                            if (createdXforms) {
                                Workbench.unlockwrite(xfm);
                            } else {
                                Workbench.unwrite(xfm);
                                Workbench.removeModel(mname);
                            }
                        }
                        //tempModel=null;
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/" + Workbench.MODEL_NAME_PREFIX_ARCHIVE
                                              + Workbench.MODEL_NAME_PREFIX_XFORMS
                                              + projectName)) {

                        logger.debug("Import Xforms Archive model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();
                        String mname = Workbench.MODEL_NAME_PREFIX_ARCHIVE + Workbench.MODEL_NAME_PREFIX_XFORMS
                                       + projectName;
                        if (Workbench.hasModel(mname)) {
                            logger.warn("Removing existing model: " + mname + ", replacing with imported model file");
                            Workbench.removeModel(mname);
                        }
                        xfm = Workbench.createModel(mname);
                        Workbench.writelock(xfm);
                        try {
                            xfm.read(fis, null, language);
                            //xfm.add(tempModel);
                            createdXforms = true;
                            logger.debug("Imported Xforms Archive model data for project " + projectName);
                        } finally {
                            if (createdXforms) {
                                Workbench.unlockwrite(xfm);
                            } else {
                                Workbench.unwrite(xfm);
                                Workbench.removeModel(mname);
                            }
                        }
                        //tempModel=null;
                    } else {
                        throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                                "Unexpected model exists in PAR: " + parPath);
                    }

                } else {
                    try {
                        createResourceFromParPath(parPath, parInputStream);
                    } catch (DepoException e) {
                        logger.warn("Error un-par'ing file to DAV share:" + e.getMessage(), e);
                    } catch (IOException e) {
                        logger.warn("Error un-par'ing file to DAV share:" + e.getMessage(), e);
                    }
                }
            }

        Workbench.writelock(Workbench.getWorkBenchModel());
        try {
            if (null != proj) {
                Model wb = Workbench.getWorkBenchModel();
                wb.add(proj);
                commit = createdTypes && createdObjects && createdMap && createdXforms;
                if(commit){
                    ReportAgent.logProjectInfo(projectName, params.getAuthor(), "Import Project", Constants.ActionType.CREATE, null);
                }
            } else {
                throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                        "No project definition model found in PAR file");
            }

        } catch (JenaException e) {
            logger.error("Error during import", e);
            throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                    "Could not import the project: " + e.getMessage());
        } finally {
            if (commit) {
                Workbench.unlockwrite(Workbench.getWorkBenchModel());
            } else {
                Workbench.unwrite(Workbench.getWorkBenchModel());
            }
        }
        //register the new project...
        Workbench.registerImportedProject(projectName);
    }


    /**
     * imports par data to a project from manifest file version 0.3
     */
    private static void importPattern(PatManifest mf,
                                      ParInputStream parInputStream,
                                      PatternImportParameters params)
        throws DepoException, IOException {
        boolean isData = false;
        boolean hasModules = mf.getBooleanIncludesModules();
        boolean hasTasks = mf.getBooleanIncludesTasks();
        boolean hasTransforms = mf.getBooleanIncludesTransforms();
        boolean hasObjects = mf.getBooleanIncludesObjects();
        boolean hasTypes = mf.getBooleanIncludesTypes();
        boolean hasFiles = mf.getBooleanIncludesFiles();
        String patternName = mf.getPatternName();
        String projectName = params.getProject();
        String language = mf.getModelLanguage();

        if (parInputStream.available() > 0) {
            isData = true;
        }
        FilterInputStream fis = new FilterInputStream(parInputStream) {
            public void close() throws IOException {
                logger.debug("close called on filterinputstream, doing nothing");
            }
        };

        ExtMap map = MetadataFacility.instance().getProject(projectName, params.getAuthorName(),
                                                            "Pattern import: " + patternName);
//        if (map.isPatternInstalled(patternName)) {
//            throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
//                                    "Pattern named " + patternName + " is already installed.");
//        }
        logger.debug("reading parInputStream");

        Model patt = null;
        Model typ = null;
        Model obj = null;
        Model xfm = null;
        Model mod = null;
        patt = null;

        ModelHelper pattHelper = null;
        ModuleMapStrategy modMap = null;
        HashMap moduleMapping = new HashMap();
        try {

            if (hasModules && Workbench.getPlugin("Modules") != null) {
                MbuilderPlugin mbp = MbuilderPlugin.get();
                if (null != mbp) {
                    modMap = mbp.getModuleMapStrategy(map);

                }
            }
            while (isData) {
                //if(true)                    throw new RuntimeException("This is a test");
                logger.debug("getting parEntry");

                ParEntry parEntry = parInputStream.getNextParEntry();

                if (parInputStream.available() == 0) {
                    break;
                }
                if (parEntry == null) {
                    break;
                }

                String parPath = parEntry.getName();
                if (parPath.equals("META-INF") || parPath.startsWith("META-INF/")) {
                    continue;
                }

                if (parEntry.isDirectory()) {
                    logger.debug("ParEntry path " + parPath + " is a directory, creating/continuing");
                    String shavedParPath = null;
                    if (parPath.endsWith("/")) {
                        shavedParPath = parPath;
                        while (shavedParPath.endsWith("/")) {
                            shavedParPath = shavedParPath.substring(0, shavedParPath.length() - 1);
                        }
                    } else {
                        shavedParPath = parPath;
                    }
                    if (shavedParPath.equals(PAR_MODELS_ROOT) || shavedParPath.startsWith(PAR_MODELS_ROOT + "/")) {
                        continue;
                    }
//                    try {
//                        createCollectionFromParPath(shavedParPath);
//                    } catch (DepoException e) {
//                        logger.warn("Error creating DAV collection during PAR import: " + e.getMessage(), e);
//                    } catch (IOException e) {
//                        logger.warn("Error creating DAV collection during PAR import: " + e.getMessage(), e);
//                    }
                    continue;
                }
                logger.debug("ParEntry path " + parPath + " is a file, processing");
                //Model tempModel=null;
                if (parPath.startsWith(PAT_MODULE_JARS_ROOT + "/") && parPath.endsWith(".jar")) {
                    if (hasTypes && hasObjects && hasModules && Workbench.getPlugin("Modules") != null) {
                        MbuilderPlugin mbp = MbuilderPlugin.get();
                        if (null != mbp) {
                            com.networkgps.mbuilder.Access maccess = new com.networkgps.mbuilder.Access(modMap);
                            final Map[] t = new Map[1];
                            ImportTypeMappingListener list = new ImportTypeMappingListener() {
                                /**
                                 * Reports on a mapping of URIs from those in the input to those used in the importing
                                 * target.
                                 *
                                 * @param map of String URI to String URI.
                                 */
                                public void importedTypeMap(Map map) {
                                    t[0] = map;
                                }
                            };
                            try {
                                maccess.importModuleJar(fis, null, list);
                                //include the new mapping for the imported module.
                                moduleMapping.putAll(t[0]);
                            } catch (ResourceException e) {
                                e.printStackTrace();
                            }
                            pattHelper.remapObjectResources(KM.pattern_modules, moduleMapping);
                        }
                    }
                }
                if (parPath.startsWith(PAT_RESOURCES_ROOT + "/")) {
                    String realPath = parPath.replaceAll("\\$PROJECT\\$", params.getProject());
                    realPath = realPath.substring(PAT_RESOURCES_ROOT.length());//remove "/resources" prefix
                    if(ItNavConstants.COLONY_XFORM_TEMPLATE_PATH.equals(realPath)){
                        //don't overwrite the ad-entity-properties template.
                        continue;
                    }
                    try {
                        createDAVResourceAtPath(realPath, parInputStream);
                    } catch (DepoException e) {
                        logger.warn("Error un-par'ing file to DAV share:" + e.getMessage(), e);
                    } catch (IOException e) {
                        logger.warn("Error un-par'ing file to DAV share:" + e.getMessage(), e);
                    }
                }
                if (parPath.startsWith(PAR_MODELS_ROOT + "/")) {
//                    if (parPath.equals(PAR_MODELS_ROOT + "/Modules" )) {
//                        if (hasModules && Workbench.getPlugin("Modules") != null) {
//                            MbuilderPlugin mbp = MbuilderPlugin.get();
//                            if (null != mbp) {
//                                logger.debug("load module model");
//                                mod = ModelFactory.createDefaultModel();
//                                mod.read(fis, null, language);
//                                logger.debug("loaded module model");
//
//                            }
//
//                        }
//                    } else
                    if (parPath.equals(PAR_MODELS_ROOT + "/Tasks")) {
                        if (hasTasks && Workbench.getPlugin("Tasks") != null) {
                            final TasksPlugin taskPlugin = TasksPlugin.get();
                            if (null != taskPlugin) {

                            }
                        }
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/PATTERN")) {
                        logger.debug("load project model");
                        patt = ModelFactory.createDefaultModel();
                        patt.read(fis, null, language);
                        pattHelper = new ModelHelper(patt);
                        logger.debug("loaded project model");
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/Types")) {
                        logger.debug("Import Types model data for project " + projectName);
                        //tempModel = ModelFactory.createDefaultModel();

                        typ = ModelFactory.createDefaultModel();
                        typ.read(fis, null, language);
                        //tempModel=null;
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/Objects")) {
                        logger.debug("Import Objects model data for project " + projectName);

                        obj = ModelFactory.createDefaultModel();
                        obj.read(fis, null, language);
                    } else if (parPath.equals(PAR_MODELS_ROOT + "/Transforms")) {
                        logger.debug("Import Xforms model data for project " + projectName);

                        xfm = ModelFactory.createDefaultModel();
                        xfm.read(fis, null, language);

                    } else {
                        throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                                "Unexpected model exists in PAR: " + parPath);
                    }

                }
            }
            if (null != patt) {
                //map.importPattern(patt,typ,obj,xfm);
                if (null != typ && hasTypes) {
                    final Map[] t = new Map[1];
                    ImportTypeMappingListener list = new ImportTypeMappingListener() {
                        /**
                         * Reports on a mapping of URIs from those in the input to those used in the importing target.
                         *
                         * @param map of String URI to String URI.
                         */
                        public void importedTypeMap(Map map) {
                            t[0] = map;
                        }
                    };
                    map.importTypes(typ, false, null, list);
                    Map typeMap = t[0];


                    //import modules before objects
                    if (null != mod && hasModules) {
                        if (hasModules && Workbench.getPlugin("Modules") != null) {
//                            MbuilderPlugin mbp = MbuilderPlugin.get();
//                            if (null != mbp) {
//                                modMap.importModules(mod, null, list);
//                                modMapping=t[0];
//
//                            }

                        }
                    }
                    pattHelper.remapObjectResources(KM.pattern_types, typeMap);

                    if (null != obj && hasObjects) {
                        ModelHelper objHelper = new ModelHelper(obj);

                        //map all type statements to point to the new Type URIs used in the model
                        objHelper.remapObjectResources(RDF.type, typeMap);


                        //do the same for modules being used for deployments
                        if (hasModules && Workbench.getPlugin("Modules") != null
                            && moduleMapping.size() > 0) {
                            objHelper.remapObjectResources(Types.controller_module, moduleMapping);
                        }

                        //import the objects
                        map.importObjects(obj, false);

                        if (null != xfm && hasTransforms) {

                            //rewrite the output and template filenames to replace any reference to the old Project name
                            //with a placeholder.
                            ArrayList changes = new ArrayList();
                            for (StmtIterator sti = xfm.listStatements(null, KM.output_filename, (String) null);
                                 sti.hasNext();) {
                                changes.add(sti.nextStatement());
                            }
                            for (StmtIterator sti = xfm.listStatements(null, KM.template_filename, (String) null);
                                 sti.hasNext();) {
                                changes.add(sti.nextStatement());
                            }
                            for (Iterator i = changes.iterator(); i.hasNext();) {
                                Statement stm = (Statement) i.next();
                                String path = stm.getString();
                                String outpath = path.replaceAll("\\$PROJECT\\$", params.getProject());
                                if (!path.equals(outpath)) {
                                    stm.changeObject(outpath);
                                }
                            }

                            map.importXforms(xfm);


                        }


                    }
                }
                //import the pattern definition.
                map.installPattern(patt);
            } else {
                throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                        "No project definition model found in PAR file");
            }
        } catch (JenaException e) {
            logger.error("Error during import", e);
            throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                    "Could not import the project: " + e.getMessage());
        } catch (WorkbenchPluginException e) {
            e.printStackTrace();
        } catch (MbuilderException e) {
            logger.error("Error during import", e);
            throw new DepoException(DepoErrorCodes.PROJECT_IMPORT_ERROR,
                                    "Could not import the project: " + e.getMessage());
        }
    }

    /**
     * check if parPath conforms w/projectName. For PAR_XMLDB_ROOT/<Collection>/<project>, <project> must equal
     * projectName For PAR_DAV_ROOT/<project>, <project> must equal projectName
     */
    static private boolean parPathConforms(String parPath, String projectName) {

        String[] pathTokens = parPath.split("/");


        logger.debug("pathTokens array is " + pathTokens.length);

        boolean davMode = false;
        if (pathTokens.length > 0) {
            logger.debug("pathToken0 is " + pathTokens[0]);
            if (pathTokens[0].equals(PAR_DAV_ROOT)) {
                davMode = true;
            }
            if (pathTokens[0].equals(PAR_MODELS_ROOT)) {
                return true;
            }
        }

        String topCol = null;

        if (davMode) {

// get <project> from PAR_DAV_ROOT/<project>
            if (pathTokens.length > 1) {
                topCol = pathTokens[1];
            } else {
                return true;
            }

            if (!topCol.equals(projectName)) {
                return false;
            }
        }
        return true;
    }

    static private void createCollectionFromParPath(String parPath)
        throws DepoException, IOException {
        String parRoot = null;
        String uriPrefix = null;
        String path = null;
        String colUri = null;


// ensure that the par path starts with proper top directory for xmldb or dav
        if (parPath.startsWith(PAR_DAV_ROOT + "/")) {
            parRoot = PAR_DAV_ROOT;
            uriPrefix = DAV_URI;
            path = parPath.substring(PAR_DAV_ROOT.length());
        } else if (parPath.equals(PAR_DAV_ROOT)) {
            return;
        } else {
            String msg = "parPath " + parPath +
                         " does not start w/ " +
                         PAR_DAV_ROOT + ", cannot import";
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }
// if path is nothing but the par root, return successful
        if (null == path || "".equals(path)) {
            return;
        }
        colUri = uriPrefix + path;
        String encodedColUri = DAVMgr.encode(colUri);
        logger.debug("createCollectionFromParPath(" + parPath + "): creating for: '" + uriPrefix + "' '" + path + "'");

        boolean storageSuccess = false;
        if (PAR_DAV_ROOT.equals(parRoot)) {
            storageSuccess = DAVFacility.instance().addStoredCollection(encodedColUri);
        } else {
            String msg = "parPath " + parPath +
                         " does not start w/ " +
                         PAR_DAV_ROOT + ", cannot import";
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

        if (!storageSuccess) {
            String msg = "could not create collection " + encodedColUri;
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

    }

    /**
     * wraps xmldb/dav stored resource creation by mapping xmldb or dav resources from a par path
     */
    static private void createResourceFromParPath(String parPath, String contents)
        throws DepoException, IOException {


        String parRoot = null;
        String uriPrefix = null;
        String path = null;
        String docKey = null;
        String colUri = null;
        String colPath = null;

// ensure that the par path starts with proper top directory for xmldb or dav
        if (parPath.startsWith(PAR_DAV_ROOT + "/")) {
            parRoot = PAR_DAV_ROOT;
            uriPrefix = DAV_URI;
            path = parPath.substring(PAR_DAV_ROOT.length());
        } else {
            String msg = "parPath " + parPath +
                         " does not start w/ " +
                         PAR_DAV_ROOT + ", cannot import";
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

// if path is nothing but the par root, return successful
        if (null == path || "".equals(path)) {
            return;
        }

// get docKey, colPath, and combine for the uri
        int lastSlash = path.lastIndexOf('/');
        docKey = path.substring(lastSlash + 1);
        colPath = path.substring(0, lastSlash);
        colUri = uriPrefix + colPath;

        String encodedColUri = DAVMgr.encode(colUri);
        String encodedDocKey = DAVMgr.encode(docKey);

// create a StoredResource on appropiate dav or xmldb volume
        if (PAR_DAV_ROOT.equals(parRoot)) {
            logger.debug(
                "creating storedResource with encodedDocKey " + encodedDocKey + " encodedColUri " + encodedColUri);
            StoredResource storedResource = StoredResource.create(encodedDocKey, encodedColUri, "DAVResource", "TEXT");
            storedResource.setContents((Object) contents);
            logger.debug("adding StoredCollection " + encodedColUri + " to dav");
            boolean storageSuccess = DAVFacility.instance().addStoredCollection(encodedColUri);
            if (!storageSuccess) {
                String msg = "failed adding collection " + encodedColUri;
                logger.error(msg);
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, msg);
            }
            logger.debug("adding storedResource " + encodedDocKey + " to dav encodedColUri " + encodedColUri);
            storageSuccess = DAVFacility.instance().addStoredResource(storedResource, true);
            if (!storageSuccess) {
                String msg = "failed adding StoredResource " + encodedColUri + "/" + encodedDocKey;
                logger.error(msg);
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, msg);
            }
        }

    }

    /**
     * wraps xmldb/dav stored resource creation by mapping xmldb or dav resources from a par path
     */
    static private void createResourceFromParPath(String parPath, InputStream input)
        throws DepoException, IOException {


        String parRoot = null;
        String uriPrefix = null;
        String path = null;
        String docKey = null;
        String colUri = null;
        String colPath = null;

// ensure that the par path starts with proper top directory for xmldb or dav
        if (parPath.startsWith(PAR_DAV_ROOT + "/")) {
            parRoot = PAR_DAV_ROOT;
            uriPrefix = DAV_URI;
            path = parPath.substring(PAR_DAV_ROOT.length());
        } else {
            String msg = "parPath " + parPath +
                         " does not start w/ " +
                         PAR_DAV_ROOT + ", cannot import";
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.PROJECT_PAR_ERROR, msg);
        }

// if path is nothing but the par root, return successful
        if (null == path || "".equals(path)) {
            return;
        }

// get docKey, colPath, and combine for the uri
        int lastSlash = path.lastIndexOf('/');
        docKey = path.substring(lastSlash + 1);
        colPath = path.substring(0, lastSlash);
        colUri = uriPrefix + colPath;

        String encodedDocKey = DAVMgr.encode(docKey);
        String encodedColUri = DAVMgr.encode(colUri);

// create a StoredResource on appropiate dav or xmldb volume
        if (PAR_DAV_ROOT.equals(parRoot)) {
            logger.debug(
                "creating storedResource with encodedDocKey " + encodedDocKey + " encodedColUri " + encodedColUri);
            StoredResource storedResource = StoredResource.create(encodedDocKey,
                                                                  encodedColUri,
                                                                  "DAVResource",
                                                                  "BINARY");
            logger.debug("adding StoredCollection " + encodedColUri + " to dav");
            boolean storageSuccess = DAVFacility.instance().addStoredCollection(encodedColUri);
            if (!storageSuccess) {
                String msg = "failed adding collection " + encodedColUri;
                logger.error(msg);
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, msg);
            }
            logger.debug("adding storedResource " + encodedDocKey + " to dav encodedColUri " + encodedColUri);
            storageSuccess = DAVFacility.instance().addStoredResource(storedResource, input, true);
            if (!storageSuccess) {
                String msg = "failed adding StoredResource " + encodedColUri + "/" + encodedDocKey;
                logger.error(msg);
                throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, msg);
            }
        }

    }

    /**
     * convenience method to create the DAV resource at the given path, using the input stream as the content.
     */
    static private void createDAVResourceAtPath(String path, InputStream input)
        throws DepoException, IOException {


        String docKey = null;
        String colUri = null;
        String colPath = null;


        // if path is nothing but the par root, return successful
        if (null == path || "".equals(path)) {
            return;
        }

        // get docKey, colPath, and combine for the uri
        int lastSlash = path.lastIndexOf('/');
        docKey = path.substring(lastSlash + 1);
        colPath = path.substring(0, lastSlash);
        colUri = DAV_URI + colPath;

        String encodedDocKey = DAVMgr.encode(docKey);
        String encodedColUri = DAVMgr.encode(colUri);

        // create a StoredResource on appropiate dav or xmldb volume
        logger.debug("creating storedResource with encodedDocKey " + encodedDocKey + " encodedColUri "
                     + encodedColUri);
        StoredResource storedResource = StoredResource.create(encodedDocKey,
                                                              encodedColUri,
                                                              "DAVResource",
                                                              "BINARY");
        logger.debug("adding StoredCollection " + encodedColUri + " to dav");
        boolean storageSuccess = DAVFacility.instance().addStoredCollection(encodedColUri);
        if (!storageSuccess) {
            String msg = "failed adding collection " + encodedColUri;
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, msg);
        }
        logger.debug("adding storedResource " + encodedDocKey + " to dav encodedColUri " + encodedColUri);
        storageSuccess = DAVFacility.instance().addStoredResource(storedResource, input, true);
        if (!storageSuccess) {
            String msg = "failed adding StoredResource " + encodedColUri + "/" + encodedDocKey;
            logger.error(msg);
            throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, msg);
        }

    }

    /**
     * gets parent path of a path entry
     */
    private static String parentPath(String path) {
        int lastSlash = path.lastIndexOf('/');
        return path.substring(0, lastSlash);
    }

    /**
     * gets base name of a path entry
     */
    private static String childPathEntry(String path) {
        int lastSlash = path.lastIndexOf('/');
        return path.substring(lastSlash + 1);
    }

}
