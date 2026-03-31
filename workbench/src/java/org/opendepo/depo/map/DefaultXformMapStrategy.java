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
 * DefaultXformMapStrategy.java
 *
 * Created on February 4, 2004, 2:37 PM
 * $Id: DefaultXformMapStrategy.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.query.DocDetailQuery;
import org.opendepo.depo.map.query.XformAuthorQuery;
import org.opendepo.depo.map.query.XformDetailQuery;
import org.opendepo.depo.map.query.XformNameQuery;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.storedresource.DAVResource;
import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.version.VersionFacility;

import java.util.*;


/**
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9659 $
 */
public class DefaultXformMapStrategy implements XformMapStrategy {
    static Logger logger = Logger.getLogger(DefaultXformMapStrategy.class);

    public static final int MAX_PROXIMITY = 4;

    ExtKnowledgeMap knowledgeMap;

    /**
     * Creates a new instance of DefaultXformMapStrategy
     */
    public DefaultXformMapStrategy() {
    }

    /**
     * Creates a new instance of DefaultXformMapStrategy
     */
    public DefaultXformMapStrategy(ExtKnowledgeMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }

    public ExtKnowledgeMap getKnowledgeMap() {
        return knowledgeMap;
    }

    public void setKnowledgeMap(ExtKnowledgeMap knowledgeMap) {
        this.knowledgeMap = knowledgeMap;
    }


    public Doc createDoc(String filename) throws org.opendepo.depo.DepoException {
        return (Doc) createEntityDoc(filename);
    }

    public EntityDoc createEntityDoc(String filename) throws org.opendepo.depo.DepoException {

        getKnowledgeMap().writelockMap();
        Model m = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            if (docExists(filename)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                        "Document definition already exists: " + filename);
            }
            String encoded = DAVMgr.encode(DepoConstants.DAV_URI + filename);
            String contents=null;
            Date createDate;
            Date modDate;
            if(DAVMgr.isValidURI(encoded) && DAVFacility.instance().hasStoredResource(encoded)){
            DAVResource webres = DAVFacility.instance().getStoredResource(encoded,
                                                                          "TEXT");
                contents = (String) webres.getContents();
                createDate = webres.getCreationDate();
                modDate = webres.getModificationDate();
            }else{
                contents = "";
                createDate = new Date(0);
                modDate = new Date(0);
            }
            Resource dres = m.createResource(KM.Document);
            dres.addProperty(KM.document_file_name, filename);
            dres.addProperty(KM.document_file_contents, contents);
            dres.addProperty(KM.document_file_size, contents.getBytes().length);
            Calendar create = Calendar.getInstance();
            create.setTime(createDate);
            create.set(Calendar.MILLISECOND, 0);
            dres.addProperty(KM.document_file_created, m.createTypedLiteral(create));
            Calendar mod = Calendar.getInstance();
            mod.setTime(modDate);
            mod.set(Calendar.MILLISECOND, 0);
            dres.addProperty(KM.document_file_last_modified, m.createTypedLiteral(mod));

            getKnowledgeMap().createdDoc(dres);
            DocRef orig = Utility.docFromFullpath(filename);
            EntityDoc ed = new EntityDoc(contents,
                                         contents.getBytes().length,
                                         orig.getName(),
                                         orig.getPath(),
                                         modDate ,
                                         createDate,
                                         dres);
            ed.setRevisionNum(RevNum.first());
            commit = true;
            return ed;
        } finally {
            getKnowledgeMap()
                .commitXforms(commit)
                .commitMap(commit);
        }
    }

    public EntityDoc updateEntityDoc(String filename) throws org.opendepo.depo.DepoException {

        getKnowledgeMap().writelockMap();
        Model m = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            if (!docExists(filename)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                        "Document definition doesn't exist: " + filename);
            }
            String encoded = DAVMgr.encode(DepoConstants.DAV_URI + filename);
            String contents = null;
            Date createDate;
            Date modDate;
            if(!DAVMgr.isValidURI(encoded) || !DAVFacility.instance().hasStoredResource(encoded)){
                contents = "";
                createDate = new Date(0);
                modDate = new Date(0);
            }else{
                DAVResource webres = DAVFacility.instance().getStoredResource(encoded,
                                                                              "TEXT");
                contents = (String) webres.getContents();
                createDate = webres.getCreationDate();
                modDate= webres.getModificationDate();
            }
            EntityDoc old = getEntityDoc(filename);
            Resource dres = old.getMapResource();
            if (!contents.equals(old.getContents())) {
                dres.getProperty(KM.document_file_contents).changeObject(contents);
                dres.getProperty(KM.document_file_size).changeObject(new Integer(contents.getBytes().length));
                Calendar create = Calendar.getInstance();
                create.setTime(createDate);
                create.set(Calendar.MILLISECOND, 0);
                dres.getProperty(KM.document_file_created).changeObject(m.createTypedLiteral(create));
                Calendar mod = Calendar.getInstance();
                mod.setTime(modDate);
                mod.set(Calendar.MILLISECOND, 0);
                dres.getProperty(KM.document_file_last_modified).changeObject(m.createTypedLiteral(mod));
                getKnowledgeMap().changedDoc(dres);
                DocRef orig = Utility.docFromFullpath(filename);
                EntityDoc ed = new EntityDoc(contents,
                                             contents.getBytes().length,
                                             orig.getName(),
                                             orig.getPath(),
                                             modDate,
                                             createDate,
                                             dres);
                ed.setRevisionNum(RevNum.first());
                commit = true;
                return ed;
            } else {
                commit = true;
                return old;
            }
        } finally {
            getKnowledgeMap()
                .commitXforms(commit)
                .commitMap(commit);
        }
    }

    /**
     * Copy all Transforms from one instance to another.
     *
     * @param fromInst the instance to transfer from
     * @param target   the instance to transfer to.
     *
     * @throws DepoException If the from or target instances don't exist, or if a transform exists in the target
     *                       instance already with the same name as one about to be copied.
     */
    public void copyXforms(InstanceRef fromInst, InstanceRef target) throws DepoException {
        logger.debug("copyXforms called");
        getKnowledgeMap().writelockMap();
        Model m = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            if (!getKnowledgeMap().instanceExists(target)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                        "The target instance doesn't exist");
            }
            if (!getKnowledgeMap().instanceExists(fromInst)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                        "The copy-from instance doesn't exist");
            }
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), m, fromInst);
            Collection c = xdq.exec();
            for (Iterator iterator = c.iterator(); iterator.hasNext();) {
                Xform xform = (Xform) iterator.next();
                DocRef outdoc = xform.getOutputDoc();
                String output = xform.getOutputDoc().getName();

                int i = 1;
                int x = output.indexOf(".");
                String start = x < 0 ? output : output.substring(0, x);
                String end = x < 0 ? "" : output.substring(x, output.length());
                while (xformExists(Utility.docRef(start + i + end, outdoc.getPath()))) {
                    i++;
                    if (i > 50) {
                        throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                                "Unable to duplicate transform: " + outdoc.getPath() + "/"
                                                + outdoc.getName()
                                                + ": Could not create unique name");
                    }
                }

                outdoc = Utility.docRef(start + i + end, outdoc.getPath());

                Xform newXfrom = createXform(Utility.xformDesc(target,
                                                               xform.getConstraint(),
                                                               xform.getTemplateDoc(),
                                                               xform.getTemplateType(),
                                                               outdoc,
                                                               xform.getOutputType(),
                                                               xform.getDescription(), xform.isManagementView()));
            }
            commit = true;

        } finally {
            getKnowledgeMap().commitXforms(commit)
                .commitMap(commit);
        }
    }

    public Xform createXform(XformDesc desc) throws org.opendepo.depo.DepoException {
        InstanceRef target = desc.getTarget();
        Constraint con = desc.getConstraint();
        DocRef template = desc.getTemplateDoc();
        String templType = desc.getTemplateType();
        DocRef output = desc.getOutputDoc();
        String outputType = desc.getOutputType();
        if (con.getProximity() < 1 || con.getProximity() > MAX_PROXIMITY) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                    "Invalid proximity value: " + con.getProximity());
        }
        if (!"internal".equals(con.getDirection()) && !"external".equals(con.getDirection()) &&
            !"bidirectional".equals(con.getDirection())) {
            throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR,
                                    "Invalid direction constraint: " + con.getDirection());
        }
        if (null == target.getMaprefUri()) {
            throw new NullPointerException("maprefUri");
        }
        if (null == template.getName() || null == template.getPath() || "".equals(template.getName())
            ) {
            throw new NullPointerException("template name or path");
        }
        if (null == templType) {
            throw new NullPointerException("template type");
        }
        if (null == output.getName() || null == output.getPath() || "".equals(output.getName())
            ) {
            throw new NullPointerException("output name or path");
        }
        if (null == outputType) {
            throw new NullPointerException("output type");
        }
        getKnowledgeMap().writelockMap();
        Model m = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            if (xformExists(output, target)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR, "The Transform already exists");
            }
            if (!getKnowledgeMap().instanceExists(target)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_CREATE_ERROR, "The target instance doesn't exist");
            }
            Resource dres = m.createResource(getKnowledgeMap().newXformURI(), KM.Transform);
            Resource tres = m.getResource(target.getMaprefUri());
            dres.addProperty(KM.context_target, tres);
            dres.addProperty(KM.context_proximity, m.createTypedLiteral(con.getProximity()));
            dres.addProperty(KM.context_direction, con.getDirection());
            dres.addProperty(KM.output_filename, Utility.fullpathFromDoc(output));
            dres.addProperty(KM.output_type, outputType);
            dres.addProperty(RDFS.comment, desc.getDescription());
            dres.addProperty(KM.management_view, desc.isManagementView());

            Revis trev = VersionFacility.instance().getObjectRevision(getKnowledgeMap().getProject().getName(),
                                                                      target.getMaprefUri());
            dres.addProperty(KM.context_target_serial,
                             null != trev
                             ? trev.getRevisionNumber().toLiteral(m) : m.createTypedLiteral(new Integer(0)));

            dres.addProperty(KM.template_filename, Utility.fullpathFromDoc(template));
            dres.addProperty(KM.template_type, templType);
            EntityDoc tmplDoc = getTemplateEntityDoc(Utility.fullpathFromDoc(template));
            dres.addProperty(KM.template_serial, tmplDoc.getRevisionNum().toLiteral(m));

            getKnowledgeMap().createdXform(dres);


            EntityXform x = new EntityXform(target, output, outputType, template, templType, con, getKnowledgeMap(),
                                            getKnowledgeMap().getDeltaContext().getAuthor(),
                                            new Date(), desc.getDescription(), desc.isManagementView());
            x.setMaprefUri(dres.getURI());
            x.setTemplateRevNum(tmplDoc.getRevisionNum());
            x.setTargetRevNum(null != trev ? trev.getRevisionNumber() : RevNum.forInt(0));
            commit = true;
            return x;
        } finally {
            getKnowledgeMap().commitXforms(commit)
                .commitMap(commit);
        }
    }

    /**
     * Update the stored Transform definition
     *
     * @param desc      a reference to the Transform, and a description of any changes.  properties that are not from
     *                  {@link XformRef} may be null, which indicates that they should not be changed.
     * @param newOutput a reference to a new output document, or null to indicate no change
     *
     * @return the updated Transform
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Xform updateXform(XformDesc desc, DocRef newOutput) throws org.opendepo.depo.DepoException {
        InstanceRef target = desc.getTarget();
        Constraint con = desc.getConstraint();
        DocRef template = desc.getTemplateDoc();
        String templType = desc.getTemplateType();
        DocRef output = desc.getOutputDoc();
        String outputType = desc.getOutputType();
        if (null != con) {
            if (con.getProximity() < 1 || con.getProximity() > MAX_PROXIMITY) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR,
                                        "Invalid proximity value: " + con.getProximity());
            }
            if (null != con.getDirection() &&
                !"internal".equals(con.getDirection()) &&
                !"external".equals(con.getDirection()) &&
                !"bidirectional".equals(con.getDirection())) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR,
                                        "Invalid direction constraint: " + con.getDirection());
            }
        }
        if (null == target.getMaprefUri()) {
            throw new NullPointerException("maprefUri");
        }
        if (null != template && (null == template.getName() || null == template.getPath())) {
            throw new NullPointerException("template name or path");
        }
        if (null == output.getName() || null == output.getPath()) {
            throw new NullPointerException("output name or path");
        }
        if (null != newOutput && (null == newOutput.getName() || null == newOutput.getPath())) {
            throw new NullPointerException("new output name or path");
        }
        getKnowledgeMap().writelockMap();
        Model m = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            if (!getKnowledgeMap().instanceExists(target)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "The target instance doesn't exist");
            }
            if (!xformExists(output, target)) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "The Transform does not exist");
            }
            if (null != newOutput && xformExists(newOutput, target)) {
                throw new DepoException(DepoErrorCodes.MAP_RESOURCE_UPDATE_ERROR,
                                        "A Transform with the same output file and target already exists: " +
                                        newOutput.getPath() + "/" + newOutput.getName() +
                                        ", target: " + target.getMaprefUri());
            }
            EntityXform x = getEntityXform(output, target);

            Resource dres = m.getResource(x.getMaprefUri());

            if (null != con && con.getProximity() != x.getConstraint().getProximity()) {
                dres.getProperty(KM.context_proximity).changeObject(m.createTypedLiteral(con.getProximity()));
                getKnowledgeMap().changedXform(dres);
            }
            if (null != con && !con.getDirection().equals(x.getConstraint().getDirection())) {
                dres.getProperty(KM.context_direction).changeObject(con.getDirection());
                getKnowledgeMap().changedXform(dres);

            }
            if (null != newOutput && (!newOutput.getName().equals(x.getOutputDoc().getName()) ||
                                      !newOutput.getPath().equals(x.getOutputDoc().getPath()))) {
                dres.getProperty(KM.output_filename).changeObject(Utility.fullpathFromDoc(newOutput));
                getKnowledgeMap().changedXform(dres);
            }
            if (null != outputType && !outputType.equals(x.getOutputType())) {
                dres.getProperty(KM.output_type).changeObject(outputType);
                getKnowledgeMap().changedXform(dres);
            }
            if (null != desc.getDescription() && !desc.getDescription().equals(x.getDescription())) {
                dres.getProperty(RDFS.comment).changeObject(desc.getDescription());
                getKnowledgeMap().changedXform(dres);
            }

            if (desc.isManagementView() != x.isManagementView()) {
                if (dres.hasProperty(KM.management_view)) {
                   dres.getProperty(KM.management_view).changeObject(desc.isManagementView());
                } else {
                   dres.addProperty(KM.management_view,desc.isManagementView());
                }
                getKnowledgeMap().changedXform(dres);
            }
            //dres.addProperty(KM.context_target_serial, trev.getRevisionNumber().toLiteral(m));
            RevNum tmplRev = null;
            if (null != template && (!template.getName().equals(x.getTemplateDoc().getName()) ||
                                     !template.getPath().equals(x.getTemplateDoc().getPath()))) {
                dres.getProperty(KM.template_filename).changeObject(Utility.fullpathFromDoc(template));
                EntityDoc tmplDoc = getTemplateEntityDoc(Utility.fullpathFromDoc(template));
                dres.getProperty(KM.template_serial).changeObject(tmplDoc.getRevisionNum().toLiteral(m));
                tmplRev = tmplDoc.getRevisionNum();
                getKnowledgeMap().changedXform(dres);
            } else {
                tmplRev = x.getTemplateRevNum();
            }
            if (null != templType && !templType.equals(x.getTemplateType())) {
                dres.getProperty(KM.template_type).changeObject(templType);
                getKnowledgeMap().changedXform(dres);
            }


            EntityXform ex = new EntityXform(target,
                                             null != newOutput ? newOutput : output,
                                             null != outputType ? outputType : x.getOutputType(),
                                             null != template ? template : x.getTemplateDoc(),
                                             null != templType ? templType : x.getTemplateType(),
                                             null != con ? con : x.getConstraint(),
                                             getKnowledgeMap(),
                                             getKnowledgeMap().getDeltaContext().getAuthor(),
                                             new Date(),
                                             null != desc.getDescription() ? desc.getDescription() : x.getDescription(),
                                             x.isManagementView());
            ex.setMaprefUri(dres.getURI());
            ex.setTemplateRevNum(tmplRev);
            ex.setTargetRevNum(x.getTargetRevNum());
            commit = true;
            return ex;
        } finally {
            getKnowledgeMap().commitXforms(commit)
                .commitMap(commit);
        }
    }

    public DocRevision getRevisionDoc(final Revis r) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        try {
            Resource rev = m.getResource(r.getURI());
            final Resource origin = m.getResource(r.getMaprefUri());
            Model build = ModelFactory.createDefaultModel();
            build = Workbench.getRevisionModelStrategy().loadResourceFromRevision(origin, rev, m, build);

            Resource vres = build.getResource(r.getMaprefUri());
            String filename = vres.getProperty(KM.document_file_name).getString();
            final String contents = vres.getProperty(KM.document_file_contents).getString();
            DocRef d = Utility.docFromFullpath(filename);
            final String path = d.getPath();
            final String name = d.getName();
            final int filesize = vres.getProperty(KM.document_file_size).getInt();
            final Date creation = ((XSDDateTime) vres.getProperty(KM.document_file_created).getLiteral().getValue()).asCalendar()
                .getTime();
            final Date modification = ((XSDDateTime) vres.getProperty(KM.document_file_last_modified)
                .getLiteral()
                .getValue()).asCalendar()
                .getTime();


            return new DocRevision() {
                public Revis getRevision() {
                    return r;
                }

                public String getPath() {
                    return path;
                }

                public String getName() {
                    return name;
                }

                public Resource getMapResource() {
                    return origin; // this, or the resurrected resource ???
                }

                public Date getModificationDate() {
                    return modification;
                }

                public Date getCreationDate() {
                    return creation;
                }

                public int getFileSize() {
                    return filesize;
                }

                public String getContents() {
                    return contents;
                }

            };
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    public XformRevision getRevisionXform(final Revis r) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        try {
            Resource rev = m.getResource(r.getURI());
            Resource origin = m.getResource(r.getMaprefUri());
            Model build = ModelFactory.createDefaultModel();
            build = Workbench.getRevisionModelStrategy().loadResourceFromRevision(origin, rev, m, build);

            Resource vres = build.getResource(r.getMaprefUri());

            String outFile = vres.getProperty(KM.output_filename).getString();
            final DocRef out = Utility.docFromFullpath(outFile);
            String tmpFile = vres.getProperty(KM.template_filename).getString();
            final DocRef tmp = Utility.docFromFullpath(tmpFile);
            final int tmpSer = vres.getProperty(KM.template_serial).getInt();

            final String outType = vres.getProperty(KM.output_type).getString();
            final String tmpType = vres.getProperty(KM.template_type).getString();
            int tSer = vres.getProperty(KM.context_target_serial).getInt();
            final RevNum tRevNum = RevNum.forInt(tSer);

            final String uri = r.getMaprefUri();
            String tUri = vres.getProperty(KM.context_target).getResource().getURI();
            final InstanceRef tRef = Utility.instanceRef(tUri);
            String cDir = vres.getProperty(KM.context_proximity).getString();
            int cProx = vres.getProperty(KM.context_proximity).getInt();
            final Constraint con = Utility.constraint(cProx, cDir);

            final String desc = vres.getProperty(RDFS.comment).getString();
            final boolean isManagementView = vres.getProperty(KM.management_view).getBoolean();

            final String project = getKnowledgeMap().getProject().getName();
            //TODO: renaming of transforms will break this request
            Revis first = VersionFacility.instance().getXformRevision(project,
                                                                      Utility.xformRef(tUri,
                                                                                       outFile),
                                                                      RevNum.first().toInt());

            final String author = null != first ? first.getRevisionAuthor() : "System";
            final Date create = null != first ? first.getRevisionDate() : new Date(0l);

            final ExtMap theMap = getKnowledgeMap();
            return new XformRevision() {
                public int getTemplateSerial() {
                    return tmpSer;
                }

                public ExtMap getKnowledgeMap() {
                    return theMap;
                }

                public String getDescription() {
                    return desc;
                }

                public Date getCreationDate() {
                    return create;
                }

                public Doc getTemplate() throws DepoException {
                    return (Doc)
                        getKnowledgeMap().getRevisionDoc(VersionFacility.instance().getDocRevision(
                            getKnowledgeMap().getProject().getName(),
                            getTemplateDoc(),
                            getTemplateSerial()));
                }

                public String getAuthor() {
                    return author;
                }

                public Doc getOutput() throws DepoException {
                    return getKnowledgeMap().getDoc(Utility.fullpathFromDoc(getOutputDoc()));
                }

                public DocRef getOutputDoc() {
                    return out;
                }

                public String getOutputType() {
                    return outType;
                }

                public String getTemplateType() {
                    return tmpType;
                }

                public Instance getTargetInstance() throws DepoException {
                    return (Instance)
                        getKnowledgeMap().getRevisionInstance(VersionFacility.instance().getObjectRevision(
                            getKnowledgeMap().getProject().getName(),
                            getTarget()
                            .getMaprefUri(),
                            getTargetRevNum()
                            .toInt()));
                }

                public DocRef getTemplateDoc() {
                    return tmp;
                }

                public RevNum getTargetRevNum() {
                    return tRevNum;
                }

                public Revis getRevision() {
                    return r;
                }

                public InstanceRef getTarget() {
                    return tRef;
                }

                public Constraint getConstraint() {
                    return con;
                }

                public String getMaprefUri() {
                    return uri;
                }

                public boolean isManagementView() {
                    return isManagementView;
                }
            };
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    /**
     * Refresh the stored Transform definition to reflect the latest Template and target Instance revisions.
     *
     * @param xform the Transform reference
     *
     * @return an Xform representing the current Transform definition
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Xform refreshXform(XformRef xform) throws org.opendepo.depo.DepoException {
        getKnowledgeMap().writelockMap();
        Model m = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            EntityXform desc = getEntityXform(xform.getOutputDoc(), xform.getTarget());
            InstanceRef target = desc.getTarget();
            DocRef template = desc.getTemplateDoc();
            Resource dres = m.getResource(desc.getMaprefUri());

            //check the current target Instance revision against the stored value

            Revis trev = VersionFacility.instance().getObjectRevision(getKnowledgeMap().getProject().getName(),
                                                                      target.getMaprefUri());
            int ser = desc.getTargetRevNum().toInt();
            if (ser != (null != trev ? trev.getRevisionNumber().toInt() : 0)) {

                if (trev != null) {
                    Literal literal = trev.getRevisionNumber().toLiteral(m);
                    dres.getProperty(KM.context_target_serial).changeObject(literal);
                }else{
                    dres.getProperty(KM.context_target_serial).changeObject(new Integer(0));
                }
                getKnowledgeMap().changedXform(dres);

            }

            //check the current template doc revision against the stored value

            EntityDoc tmplDoc = getTemplateEntityDoc(Utility.fullpathFromDoc(template));

            int tser = desc.getTemplateRevNum().toInt();
            if (tser != tmplDoc.getRevisionNum().toInt()) {
                dres.getProperty(KM.template_serial).changeObject(tmplDoc.getRevisionNum().toLiteral(m));
                getKnowledgeMap().changedXform(dres);
            }

            desc.setTemplateRevNum(tmplDoc.getRevisionNum());
            desc.setTargetRevNum(trev!=null?trev.getRevisionNumber(): RevNum.first());
            commit = true;
            return desc;
        } finally {
            getKnowledgeMap().commitXforms(commit)
                .commitMap(commit);
        }
    }

    public void deleteDoc(DocRef doc) throws org.opendepo.depo.DepoException {
        throw new UnsupportedOperationException();
    }


    /**
     * Delete the transform.
     * @param xformUri URI of the transform
     * @throws org.opendepo.depo.DepoException
     */
    public void deleteXform(String xformUri) throws org.opendepo.depo.DepoException {
        getKnowledgeMap().writelockMap();
        Model d = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            if(!xformExists(xformUri)){
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "Transform does not exist with uri: " + xformUri);
            }
            Resource xres = d.getResource(xformUri);
            xres.removeProperties();
            getKnowledgeMap().deletedXform(xres);
            commit = true;
        } finally {
            getKnowledgeMap().commitXforms(commit).commitMap(commit);
        }
    }
    public void deleteXform(XformRef xform) throws org.opendepo.depo.DepoException {
        getKnowledgeMap().writelockMap();
        Model d = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), d, xform.getTarget(), xform.getOutputDoc());
            EntityXform x = xdq.getXform();
            Resource xres = d.getResource(x.getMaprefUri());
            xres.removeProperties();
            getKnowledgeMap().deletedXform(xres);
            commit = true;
        } finally {
            getKnowledgeMap().commitXforms(commit).commitMap(commit);
        }
    }

    /**
     * Delete all Xforms for the given target instance
     * @param target the target instance
     * @throws DepoException if an error occurs
     */
    public void deleteAllXforms(final InstanceRef target) throws DepoException {
        getKnowledgeMap().writelockMap();
        final Model d = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            final Resource targetres = d.getResource(target.getMaprefUri());
            for(final ResIterator ri = d.listSubjectsWithProperty(KM.context_target, targetres) ;ri.hasNext();) {
                final Resource xfres = ri.nextResource();
                deleteXform(xfres.getURI());
            }
            commit = true;
        } finally {
            getKnowledgeMap().commitXforms(commit).commitMap(commit);
        }
    }

    public boolean docExists(String filename) {
        Model d = getKnowledgeMap().readlockXforms();
        try {
            DocDetailQuery ddq = new DocDetailQuery(d, Utility.docFromFullpath(filename));
            Collection c = ddq.exec();
            if (null == c || c.isEmpty()) {
                return false;
            } else if (c.size() > 1) {
                assert false: "project: " + getKnowledgeMap().getProject().getName() + ", file: " + filename;
                logger.warn("More than one document found for filename: " + filename);
            }
            return true;
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }


    EntityDoc getEntityDoc(String filename) throws org.opendepo.depo.DepoException {
        Model d = getKnowledgeMap().readlockXforms();
        try {
            DocDetailQuery ddq = new DocDetailQuery(d, Utility.docFromFullpath(filename));
            EntityDoc ed = ddq.getEntityDoc();
            if (null == ed) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "Doc not found: " + filename);
            }
            return ed;
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    public Doc getDoc(String filename) throws org.opendepo.depo.DepoException {
        return (Doc) getEntityDoc(filename);
    }


    /**
     * Return the Doc definition for the template used for a Transform. Create the Doc entity if it doesn't exist, and
     * update the stored contents if the file has changed since the last update.
     *
     * @param filename the filepath for the template file
     *
     * @return the Doc definition
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Doc getTemplateDoc(String filename) throws DepoException {
        return getTemplateEntityDoc(filename);
    }

    /**
     * Return the Doc definition for the template used for a Transform. Create the Doc entity if it doesn't exist.
     *
     * @param filename the filepath for the template file
     *
     * @return the EntityDoc definition
     *
     * @throws DepoException
     */
    public EntityDoc getTemplateEntityDoc(String filename) throws DepoException {

        getKnowledgeMap().writelockMap();
        Model d = getKnowledgeMap().writelockXforms();
        boolean commit = false;
        try {
            EntityDoc doc;
            if (!docExists(filename)) {
                doc = createEntityDoc(filename);
            } else {
                doc = updateEntityDoc(filename);
            }
            commit = true;
            return doc;
        } finally {
            getKnowledgeMap()
                .commitXforms(commit)
                .commitMap(commit);
        }

    }


    public Xform getXform(DocRef output, InstanceRef target) throws org.opendepo.depo.DepoException {
        return getEntityXform(output, target);
    }

    public EntityXform getEntityXform(DocRef output, InstanceRef target) throws org.opendepo.depo.DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), m, target, output);
            EntityXform x = xdq.getXform();
            if (null == x) {
                throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE,
                                        "No such Xform found: " + output.getPath() + "/" + output.getName()
                                        + " for instance: " +
                                        target.getMaprefUri());
            }
            return x;

        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    /**
     * Get a model containing the statements for the given resource
     *
     * @param uri the instance
     * @param input    the model to add statements to
     *
     * @return the model
     *
     * @throws DepoException
     */
    public Model getXformModel(String uri, Model input) throws DepoException {
        Model oMod = getKnowledgeMap().readlockXforms();
        try {
            Resource res = oMod.getResource(uri);
            input.add(new ArrayList(Workbench.getRevisionModelStrategy().getBasicRevisionItemStrategy()
                                    .getStatements(res, null)));
            return input;
        } finally {
            getKnowledgeMap()
                .unlockXforms();
        }
    }

    /**
     * Get a model containing the statements for all instances listed
     *
     * @param uris  URIs of instances
     * @param input the model to add statements to
     *
     * @return the input model
     *
     * @throws DepoException
     */
    public Model getXformModel(Collection uris, Model input) throws DepoException {
        Model oMod = getKnowledgeMap().readlockXforms();
        try {
            for (Iterator i = uris.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                getXformModel(uri, input);
            }
            return input;
        } finally {
            getKnowledgeMap().unlockXforms();
        }

    }
    /**
     * Get the URIs of xforms used by the given instance.
     * @param target
     * @return
     * @throws DepoException
     */
    public Collection getXformUris(InstanceRef target) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), m, target);
            return xdq.execUris();
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    /**
     * Get the URIs of xforms used by the given instances
     * @param targets Collection of URI Strings of instances
     * @return Collection of URI Strings of xform instances
     * @throws DepoException
     */
    public Collection getXformUris(Collection targets) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(),
                                                        m,
                                                        (String[]) targets.toArray(new String[targets.size()]));
            return xdq.execUris();
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }
    public Collection getXforms(InstanceRef target) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), m, target);
            return xdq.exec();
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    public Collection getXforms(ClsRef type) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        Model o = getKnowledgeMap().readlockObjects();
        try {
            Collection ic = getKnowledgeMap().getInstances(type);
            ArrayList al = new ArrayList();
            for (Iterator i = ic.iterator(); i.hasNext();) {
                Instance in = (Instance) i.next();
                al.addAll(getXforms(in));
            }
            return al;
        } finally {
            getKnowledgeMap().unlockObjects()
                .unlockXforms();
        }
    }

    public Collection findXformsByAuthor(String author) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        boolean commit = false;
        try {
            XformAuthorQuery xdq = new XformAuthorQuery(getKnowledgeMap(), m, author);
            return xdq.exec();
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    public Collection findXformsByName(String name) throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        boolean commit = false;
        try {
            XformNameQuery xdq = new XformNameQuery(getKnowledgeMap(), m, name);
            return xdq.exec();
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    public Collection getAllXforms() throws DepoException {
        Model m = getKnowledgeMap().readlockXforms();
        boolean commit = false;
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), m);
            return xdq.exec();
        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    public boolean xformExists(DocRef outputfile, InstanceRef target) throws org.opendepo.depo.DepoException {

        Model m = getKnowledgeMap().readlockXforms();
        boolean commit = false;
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), m, target, outputfile);
            Xform x = xdq.getXform();
            return null != x;

        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    /**
     * Return true if the Transform specified by URI exists
     * @param xformUri
     * @return
     * @throws org.opendepo.depo.DepoException
     */
    public boolean xformExists(String xformUri) throws org.opendepo.depo.DepoException {

        Model m = getKnowledgeMap().readlockXforms();
        boolean commit = false;
        try {
            Resource res = m.getResource(xformUri);

            return res.hasProperty(RDF.type, KM.Transform) && getKnowledgeMap().entityExists(m, res);

        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    /**
     * Return true if an Xform exists with the given output file.
     *
     * @param outputfile
     *
     * @return
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public boolean xformExists(DocRef outputfile) throws org.opendepo.depo.DepoException {

        Model m = getKnowledgeMap().readlockXforms();
        boolean commit = false;
        try {
            XformDetailQuery xdq = new XformDetailQuery(getKnowledgeMap(), m, null, outputfile);
            Xform x = xdq.getXform();
            return null != x;

        } finally {
            getKnowledgeMap().unlockXforms();
        }
    }

    /**
     * Import transform definitions from a Jena model
     * @param input input model
     * @throws DepoException
     */
    public void importXforms(Model input) throws DepoException{

        getKnowledgeMap().writelockMap();
        Model d = getKnowledgeMap().writelockXforms();
        Model histModel = Workbench.archiveAllHistory() ? getKnowledgeMap().getXformsArchiveModel() : d;
        Workbench.writelock(histModel);
        boolean commit = false;
        try {

            for (ResIterator ress = input.listSubjectsWithProperty( RDF.type, KM.Transform);
                 ress.hasNext();) {
                Resource res = ress.nextResource();

                if (histModel.contains(res, KM.version_history)) {
                    logger.debug("Importing object statements that already exist: " + res.getURI());
                    Resource old = d.getResource(res.getURI());

                    RDFNode vh=null;
                    if(!Workbench.archiveAllHistory()){
                        vh = old.getProperty(KM.version_history).getObject();
                    }

                    old.removeProperties();
                    d.add(res.listProperties());

                    if(!Workbench.archiveAllHistory()){
                        d.getResource(res.getURI()).addProperty(KM.version_history, vh);
                    }

                    EntityDoc tmplDoc = getTemplateEntityDoc(res.getProperty(KM.template_filename).getString());
                    getKnowledgeMap().changedXform(d.getResource(res.getURI()));

                } else {
                    logger.debug("Importing new object: " + res.getURI());
                    d.add(res.listProperties());
                    EntityDoc tmplDoc = getTemplateEntityDoc(res.getProperty(KM.template_filename).getString());
                    getKnowledgeMap().createdXform(d.getResource(res.getURI()));

                }
            }
            //TODO import docs as well.
            commit=true;

        }finally{
            Workbench.unlockwrite(histModel, commit);
            getKnowledgeMap().commitXforms(commit);
            getKnowledgeMap().commitMap(commit);
        }
    }

}
