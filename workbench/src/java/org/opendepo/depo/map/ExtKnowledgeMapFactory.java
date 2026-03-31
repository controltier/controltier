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
 * ExtKnowledgeMapFactory.java
 *
 * Created on January 29, 2004, 11:09 AM
 * $Id: ExtKnowledgeMapFactory.java 8035 2008-04-25 23:58:20Z gschueler $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.Statement;
import com.hp.hpl.jena.rdf.model.StmtIterator;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.query.WorkbenchProjectsQuery;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.metadata.DeltaContext;
import org.opendepo.services.metadata.UpgradeConstants;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.DeltaType;
import org.opendepo.services.metadata.RevisionModelStrategy;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;


/**
 * Abstract base for KnowledgeMapCreator instances which determine their settings from a properties file.
 *
 * @author greg
 */
public class ExtKnowledgeMapFactory {
    private static Logger logger = Logger.getLogger(ExtKnowledgeMapFactory.class);


    private static ExtKnowledgeMapFactory instance = new ExtKnowledgeMapFactory();
    private java.util.Map builders = Collections.synchronizedMap(new HashMap());
    private java.util.Map nsPrefixMap = new HashMap();

    /**
     * Creates a new instance of ExtKnowledgeMapFactory
     */
    private ExtKnowledgeMapFactory() {
        init();
    }

    public static ExtKnowledgeMapFactory getInstance() {
        return instance;
    }

    private void init() {
        nsPrefixMap.put("depo", Types.getURI());
        nsPrefixMap.put("dsys", KM.getURI());
        nsPrefixMap.put("prot", Protege.getURI());
        nsPrefixMap.put("rdf", RDF.getURI());
        nsPrefixMap.put("rdfs", RDFS.getURI());
    }

    private java.util.Map getPrefixMap(String baseUri, String project) {
        java.util.Map lpMap = new HashMap(nsPrefixMap);
        lpMap.put("Map", Workbench.getMapModelUriBase(baseUri, project) + "#");
        lpMap.put("Types", Workbench.getTypesModelUriBase(baseUri, project) + "#");
        lpMap.put("Objects", Workbench.getObjModelUriBase(baseUri, project) + "#");
        lpMap.put("Xforms", Workbench.getXformsModelUriBase(baseUri, project) + "#");
        return lpMap;
    }

    /**
     * Make sure that the name is valid for a project
     *
     * @throws PROJECT_CREATE_ERROR if the name is invalid
     */
    public static void validateProjectName(String project) throws DepoException {
        if (!project.matches(DepoConstants.PROJECT_REGEXP_MATCH)) {
            throw new DepoException(DepoErrorCodes.PROJECT_CREATE_ERROR, "Project name is invalid: " + project);
        }
    }

    /**
     * Create a new Project Map.
     *
     * @param project     Name of the project
     * @param groupName   Group or Organization name
     * @param author      Author of the new Project
     * @param description Description of the new Project
     *
     * @return the ExtMap instance
     *
     * @throws DepoException if there is an error or the project already exists.
     */
    public static ExtMap createMap(String project, String groupName, String description, DeltaContext dct)
        throws DepoException {
        return getInstance().createMapx(project, groupName, description, dct);
    }

    /**
     * Create a new Project Map. Internal non-static method.
     *
     * @param project     Name of the project
     * @param groupName   Group or Organization name
     * @param dct         change context
     * @param description Description of the new Project
     *
     * @return the ExtMap instance
     *
     * @throws DepoException if there is an error or the project already exists.
     */
    ExtMap createMapx(String project, String groupName, String description, DeltaContext dct) throws DepoException {
        validateProjectName(project);
        Model wkb = Workbench.getWorkBenchModel();
//        Workbench.writelock(wkb, "Workbench");
//        try {
        String baseUri = Workbench.getWorkBenchBaseURI();

        Workbench.readlock(wkb, "Workbench");
        try {
            WorkbenchProjectsQuery query = new WorkbenchProjectsQuery(wkb, project, baseUri);
            Collection c = query.exec();

            if (c.size() > 0) {
                throw new DepoException(DepoErrorCodes.INVALID_MAP, "Project already exists: " + project);
            }
        }finally{
            Workbench.unlockread(wkb);

        }

        String namespaceUri = Workbench.getProjectBaseNamespaceURI(baseUri, project);
        String objMName = Workbench.MODEL_NAME_PREFIX_OBJECTS + project;
        String typMName = Workbench.MODEL_NAME_PREFIX_TYPES + project;
        String xfmMName = Workbench.MODEL_NAME_PREFIX_XFORMS + project;
        String mapMName = Workbench.MODEL_NAME_PREFIX_MAP + project;
        String objArchivesName = Workbench.MODEL_NAME_PREFIX_ARCHIVE + objMName;
        String typArchivesName = Workbench.MODEL_NAME_PREFIX_ARCHIVE + typMName;
        String xfmArchivesName = Workbench.MODEL_NAME_PREFIX_ARCHIVE + xfmMName;
        String mapArchivesName = Workbench.MODEL_NAME_PREFIX_ARCHIVE + mapMName;

        Model om = Workbench.createModel(objMName);
        Model tm = Workbench.createModel(typMName);
        Model xm = Workbench.createModel(xfmMName);
        Model mm = Workbench.createModel(mapMName);
        Model oma = Workbench.createModel(objArchivesName);
        Model tma = Workbench.createModel(typArchivesName);
        Model xma = Workbench.createModel(xfmArchivesName);
        Model mma = Workbench.createModel(mapArchivesName);

        java.util.Map lpMap = getPrefixMap(namespaceUri, project);
        om.setNsPrefixes(lpMap); //prettify when serialized
        tm.setNsPrefixes(lpMap);
        xm.setNsPrefixes(lpMap);
        mm.setNsPrefixes(lpMap);
        oma.setNsPrefixes(lpMap); //prettify when serialized
        tma.setNsPrefixes(lpMap);
        xma.setNsPrefixes(lpMap);
        mma.setNsPrefixes(lpMap);


            Resource projRes;
            //lock MAP model & initialize
            Workbench.writelock(mm, mapMName);
            try {
                projRes = initializeMapModel(mm, project, groupName, dct.getAuthor(), description, namespaceUri);
                Resource projRev = projRes.getProperty(KM.version_history).getProperty(KM.head_revision).getResource();
                //lock OBJECTS model & initialize
                Workbench.writelock(om, objMName);
                Workbench.writelock(oma, objArchivesName);
                try {
                    this.initializeObjectModel(om);
                    this.initializeObjectModel(oma);
                } finally {
                    Workbench.unlockwrite(oma, objArchivesName);
                    Workbench.unlockwrite(om, objMName);
                }
                //unlock OBJECTS model

                //lock TYPES model & initialize
                Workbench.writelock(tm, typMName);
                Workbench.writelock(tma, typArchivesName);
                try {
                    initializeTypeModel(tm, tma);
                    initMapModelForTypeModel(mm, tm, projRev);
                } finally {
                    Workbench.unlockwrite(tma, typArchivesName);
                    Workbench.unlockwrite(tm, typMName);
                }
                //unlock TYPES model

                //lock XFORMS model & initialize
                Workbench.writelock(xm, xfmMName);
                Workbench.writelock(xma, xfmArchivesName);
                try {
                    initializeXformsModel(xm, project, namespaceUri);
                    initializeXformsModel(xma, project, namespaceUri);
                } finally {
                    Workbench.unlockwrite(xma, xfmArchivesName);
                    Workbench.unlockwrite(xm, xfmMName);
                }
                //unlock XFORMS model
            } finally {
                Workbench.unlockwrite(mm, mapMName);
            }

            Model newProj = ModelFactory.createDefaultModel();
            Resource r = newProj.createResource(projRes.getURI(), KM.Project);
            newProj.add(KM.WorkbenchInst, KM.project, r);
            newProj.add(r, RDFS.label, project);
            newProj.add(r, KM.group_name, groupName);
            newProj.add(r, KM.project_description, description);
            newProj.add(r, KM.objects_model_name, Workbench.MODEL_NAME_PREFIX_OBJECTS + project);
            newProj.add(r, KM.types_model_name, Workbench.MODEL_NAME_PREFIX_TYPES + project);
            newProj.add(r, KM.xforms_model_name, Workbench.MODEL_NAME_PREFIX_XFORMS + project);
            newProj.add(r, KM.map_model_name, Workbench.MODEL_NAME_PREFIX_MAP + project);
            newProj.add(r, KM.project_patch_version, newProj.createTypedLiteral(UpgradeConstants.SCHEMA_PATCH_VERSION));

        Workbench.writelock(wkb, "Workbench");
        try {
            wkb.add(newProj);

        } finally {
            Workbench.unlockwrite(wkb, "Workbench");
        }
            return getMap(project, dct);
//
//        } finally {
//            Workbench.unlockwrite(wkb, "Workbench");
//        }
    }


    /**
     * initialize the object model
     *
     * @param model   the Object model
     * @param project the project name
     * @param baseUri the base URI for the project namespace
     */
    public void initializeObjectModel(Model model) {
        //initialize brand new object model.
        Resource serialIDAssignor = Workbench.getRevisionModelStrategy().getSerial(model);

    }

    /**
     * initialize the types model
     *
     * @param model   the types model
     * @param archive the archive model
     */
    public void initializeTypeModel(Model model, Model archive) {
        //initialize brand new type model with the schema
        Model schema = Workbench.getSchemaModel();

        model.add(schema);
        RevisionModelStrategy rms = Workbench.getRevisionModelStrategy();
        String nsUriPrefix = KM.getURI().substring(0, KM.getURI().indexOf("#"));

        StmtIterator si = model.listStatements(null, RDF.type, RDFS.Class);
        while (si.hasNext()) {
            Statement st = si.nextStatement();

            Resource r = st.getSubject();
            rms.createNewGenericRevisionIntoModel(nsUriPrefix,
                                                  model,
                                                  archive,
                                                  r,
                                                  Utility.deltaContext("System", "Base type defined"),
                                                  DeltaType.CREATE,
                                                  rms.getTypeRevisionItemStrategy());
        }
    }

    /**
     * init the map model with a Project instance and a version history. return the Project resource for the new
     * project.
     *
     * @param model       the Map history model
     * @param name        the project name
     * @param groupName   the group name
     * @param author      the author of the project
     * @param description the description of the project
     * @param baseUri     the base URI for the project namespace
     *
     * @return the Project resource
     */
    Resource initializeMapModel(Model model, String name, String groupName, String author, String description,
                                String baseUri) {
        String modelBaseUri = Workbench.getMapModelUriBase(baseUri, name);
        Resource r = model.createResource(modelBaseUri + "#Project", KM.Project);
        model.add(r, RDFS.label, name);
        model.add(r, KM.group_name, groupName);
        model.add(r, KM.project_description, description);
        model.add(r, KM.project_base_ns, baseUri);

        Resource versHist = Workbench.getRevisionModelStrategy().createProjectVersionHistory(modelBaseUri,
                                                                                             model,
                                                                                             r,
                                                                                             author);
        return r;
        //initialize brand new map model.
    }

    /**
     * init the map model's version history to point at the initial schema objects
     *
     * @param mapModel     the Map history model
     * @param typeModel    the Types model
     * @param projectRevis the project revision Resource for the newly minted project
     */
    void initMapModelForTypeModel(Model mapModel, Model typeModel, Resource projectRevis) {
        //connect the project vers history to the classes in the schema model
        
        StmtIterator si = typeModel.listStatements(null, KM.head_revision, (RDFNode) null);
        while (si.hasNext()) {
            Statement stmt = si.nextStatement();
            Resource revis = stmt.getResource();
            
            //create a new resource with the same URI in the map model
            Resource newRevis = mapModel.createResource(revis.getURI());//, KM.Revision);
            mapModel.add(projectRevis, KM.type_revision, newRevis);
        }
    }


    /**
     * initialize the Xforms model
     *
     * @param model   the Xform model
     * @param project the project name
     * @param baseUri the base URI for the model
     */
    void initializeXformsModel(Model model, String project, String baseUri) {
        //initialize brand new xforms model.
        Resource serialIDAssignor = Workbench.getRevisionModelStrategy().getSerial(model);
    }


    /**
     * Return an ExtMap for the given project.
     *
     * @param project the project name
     *
     * @return the ExtMap instance, or null if the project is not found.
     *
     * @throws DepoException if there is an error.
     */
    public static void removeMap(String project) throws DepoException {
        getInstance().removeMapx(project);
    }

    /**
     * Return an ExtMap for the given project.
     *
     * @param project the project name
     *
     * @return the ExtMap instance, or null if the project is not found.
     *
     * @throws DepoException if there is an error.
     */
    void removeMapx(String project) throws DepoException {

        Model wkb = Workbench.getWorkBenchModel();
        WorkbenchProjDesc desc = null;
        Workbench.writelock(wkb, "Workbench");
        try {
            String baseUri = Workbench.getWorkBenchBaseURI();
            WorkbenchProjectsQuery query = new WorkbenchProjectsQuery(wkb, project, baseUri);
            Collection c = query.exec();
            if (c.size() < 1) {
                throw new DepoException(DepoErrorCodes.INVALID_MAP, "Project not found: " + project);
            }

            desc = (WorkbenchProjDesc) c.iterator().next();

            Resource wkbProjRes = wkb.getResource(desc.getURI());
            wkb.remove(wkb.listStatements(wkbProjRes, null, (RDFNode) null));
            wkb.remove(wkb.listStatements(KM.WorkbenchInst, KM.project, wkbProjRes));
        } catch (RuntimeException e) {
            if (desc != null) {
                logger.error(
                    "The DB Tables remain for models:"
                    + desc.getMapModel() + ", " + desc.getObjectModel() + ", "
                    + desc.getTypeModel()
                    + ", "
                    + desc.getXformModel(),
                    e);
            } else {
                logger.error("The DB Tables remain for models: (project " + project + ")", e);
            }
            throw e;
        } finally {
            Workbench.unlockwrite(wkb, "Workbench");
        }
        

        try {
            Workbench.removeModel(desc.getMapModel());
            Workbench.removeModel(desc.getObjectModel());
            Workbench.removeModel(desc.getTypeModel());
            Workbench.removeModel(desc.getXformModel());
            Workbench.removeModel(Workbench.MODEL_NAME_PREFIX_ARCHIVE + desc.getMapModel());
            Workbench.removeModel(Workbench.MODEL_NAME_PREFIX_ARCHIVE + desc.getObjectModel());
            Workbench.removeModel(Workbench.MODEL_NAME_PREFIX_ARCHIVE + desc.getTypeModel());
            Workbench.removeModel(Workbench.MODEL_NAME_PREFIX_ARCHIVE + desc.getXformModel());
        } catch (RuntimeException e) {
            logger.error(
                "The DB Tables may remain for models:"
                + desc.getMapModel() + ", " + desc.getObjectModel() + ", "
                + desc.getTypeModel()
                + ", "
                + desc.getXformModel(),
                e);
            throw e;
        }

    }

    /**
     * Return an ExtMap for the given project.
     *
     * @param project the project name
     *
     * @return the ExtMap instance, or null if the project is not found.
     *
     * @throws DepoException if there is an error.
     */
    public static ExtMap getMap(String project, DeltaContext ctx) throws DepoException {
        return getInstance().getMapx(project, (String) null, ctx);
    }

    /**
     * Sets the knowledgeMap property of the given map strategy.
     *
     * @param project project name
     * @param ctx     delta context
     * @param strat   the map strategy
     *
     * @throws DepoException if there is an error getting the map.
     */
    public static void configureMapStrategy(String project, DeltaContext ctx, MapStrategy strat) throws DepoException {
        strat.setKnowledgeMap(getInstance().getMapx(project, (String) null, ctx));

    }

    /**
     * Sets the knowledgeMap property of the given map strategy.
     *
     * @param project project name
     * @param ctx     delta context
     * @param strat   the map strategy
     *
     * @throws DepoException if there is an error getting the map.
     */
    public static void configureMapStrategy(ExtMap extMap, MapStrategy strat) throws DepoException {
        if (extMap instanceof ExtKnowledgeMap) {
            strat.setKnowledgeMap((ExtKnowledgeMap) extMap);
        } else {
            configureMapStrategy(extMap.getProject().getName(), extMap.getDeltaContext(), strat);
        }

    }

    /**
     * Return an ExtMap for the given project.
     *
     * @param project the project name
     *
     * @return the ExtMap instance, or null if the project is not found.
     *
     * @throws DepoException if there is an error.
     */
    ExtKnowledgeMap getMapx(String project, String tag, DeltaContext ctx) throws DepoException {
        if (null == project || "".equals(project)) {
            throw new IllegalArgumentException("project name cannot be blank");
        }
        long time = System.currentTimeMillis();
        //if a builder already exists, use it
        synchronized (builders) {
            if (!builders.containsKey(project)) {
                logger.debug("building map from scratch: " + project + ", " + tag + ", " + ctx.getAuthor() + ", "
                             + ctx.getComment());
                final WorkbenchProjDesc desc = Workbench.getWorkbenchProjectDescription(project);
                Project p = Workbench.getProjectDescription(desc);
                ModelFinder mf = Workbench.getModelFinder(desc);

                //XXX: hack to remove unwanted RDF from schema, should be done via upgrade mechanism
                Model m = mf.getTypesModel();
                boolean needsmodify=false;
                Workbench.readlock(m);
                try{
                    if (m.contains(RDFS.label, RDFS.domain, Types.Resource)) {
                        needsmodify=true;
                    }
                    if (m.contains(RDFS.comment, RDFS.domain, Types.Resource)) {
                        needsmodify = true;
                    }
                    if (m.contains(Types.order, RDFS.domain, Types.Resource)) {
                        needsmodify = true;
                    }
                }finally {
                    Workbench.unlockread(m);
                }
                if(needsmodify){
                    Workbench.writelock(m);
                    try{
                        if(m.contains(RDFS.label,RDFS.domain,Types.Resource)){
                            m.removeAll(RDFS.label, RDFS.domain, Types.Resource);
                        }
                        if (m.contains(RDFS.comment, RDFS.domain, Types.Resource)) {
                            m.removeAll(RDFS.comment, RDFS.domain, Types.Resource);
                        }
                        if (m.contains(Types.order, RDFS.domain, Types.Resource)) {
                            m.removeAll(Types.order, RDFS.domain, Types.Resource);
                        }
                    }finally{
                        Workbench.unlockwrite(m,true);
                    }
                }

                //XXX: end hack

                builder build = new builder(p, mf);

                builders.put(project, build);
            }
        }
        builder bld = (builder) builders.get(project);
        ExtKnowledgeMap m = bld.build(tag, ctx);
        long done = System.currentTimeMillis();
        logger.debug("build time: " + (done - time) + "ms");
        return m;

    }

    /**
     * builder for instances of ExtKnowledgeMap, given a particular tag and/or delta context.
     */
    private static class builder {
        private Project p;
        private ModelFinder mf;

        public builder(Project p, ModelFinder mf) {
            this.p = p;
            this.mf = mf;
        }

        public ExtKnowledgeMap build(String tag, DeltaContext context) {
            return new ExtKnowledgeMap(p,
                                       mf,
                                       createClsMapStrategy(tag),
                                       createObjMapStrategy(tag),
                                       createXformMapStrategy(tag),
                                       createVersMapStrategy(tag),
                                       context);
        }
    }


    private static ClsMapStrategy createClsMapStrategy(String tag) {
        if (null == tag) {
            return new DefaultClsMapStrategy();
        } else {
            //TODO create version history searching strategy
            return new DefaultClsMapStrategy();
        }
    }

    private static ObjMapStrategy createObjMapStrategy(String tag) {
        if (null == tag) {
            return new DefaultObjMapStrategy();
        } else {
            //TODO create version history searching strategy
            return new DefaultObjMapStrategy();
        }
    }

    private static XformMapStrategy createXformMapStrategy(String tag) {
        if (null == tag) {
            return new DefaultXformMapStrategy();
        } else {
            //TODO create version history searching strategy
            return new DefaultXformMapStrategy();
        }
    }

    private static VersMapStrategy createVersMapStrategy(String tag) {
        if (null == tag) {
            return new DefaultVersMapStrategy();
        } else {
            //TODO create version history searching strategy
            return new DefaultVersMapStrategy();
        }
    }


    public static ExtMap getMap(String project, RevNum revis) throws DepoException {
        return new ExtKnowledgeMapFactory().getMapx(project, revis);
    }

    ExtMap getMapx(String project, RevNum revis) throws DepoException {
        //TODO implement getMap using RevNum parameter
        throw new UnsupportedOperationException();
    }
}
