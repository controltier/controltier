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
 * VersionSystemStrategy.java
 * 
 * User: greg
 * Created: Feb 23, 2004 6:04:32 PM
 * $Id: RevisionModelStrategyImpl.java 10197 2010-07-26 20:14:35Z gschueler $
 */
package org.opendepo.services.metadata;


import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.RevNum;
import org.opendepo.depo.map.Revis;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.VersHist;
import org.opendepo.depo.map.query.RevisionNumberQuery;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.*;


/**
 * RevisionModelStrategyImpl is an implementation of RevisionModelStrategy.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 10197 $
 */
public class RevisionModelStrategyImpl implements RevisionModelStrategy {
    static Logger logger = Logger.getLogger(RevisionModelStrategyImpl.class);
    public static final String DELETED_RETAIN_ALL = "all";
    public static final String DELETED_RETAIN_NONE = "none";
    public static final String DELETED_RETAIN_SINGLE = "single";
    private String deletedRetainType;
    private int revisionRetainType;
    public RevisionModelStrategyImpl() {
        deletedRetainType = DELETED_RETAIN_ALL;
        revisionRetainType = -1;
    }
    public RevisionModelStrategyImpl(String deletedRetainType, final String revisionRetainType) {
        this.deletedRetainType = deletedRetainType;
        this.revisionRetainType = -1;
        if (null != deletedRetainType &&  !DELETED_RETAIN_ALL.equals(deletedRetainType)
            && !DELETED_RETAIN_NONE.equals(deletedRetainType) && !DELETED_RETAIN_SINGLE.equals(deletedRetainType)) {
            throw new IllegalArgumentException("Invalid parameter: " + deletedRetainType);
        }
        if (null != revisionRetainType){
            if(DELETED_RETAIN_ALL.equals(revisionRetainType)){
                this.revisionRetainType=-1;
            }else {
                try {
                    this.revisionRetainType = Integer.parseInt(revisionRetainType);
                } catch (NumberFormatException e){
                    throw new IllegalArgumentException("Invalid value: " + revisionRetainType);
                }
            }
        }
    }

    /**
     * Return true if the deleted version history retainment option is "all" (default).
     *
     * @return true if all deleted revisions should be retained
     */
    private boolean isRetainDeletedRevisionsAll() {
        return !DELETED_RETAIN_NONE.equals(deletedRetainType) && !DELETED_RETAIN_SINGLE.equals(deletedRetainType);
    }

    /**
     * Return true if the deleted version history retainment option is "all" (default).
     *
     * @return true if all deleted revisions should be retained
     */
    private boolean isRetainRevisionsAll() {
        return -1==revisionRetainType ;
    }

    /**
     * Return true if the deleted version history retainment option is "none".
     *
     * @return true if no deleted revisions should be retained
     */
    private  boolean isRetainDeletedRevisionsNone() {
        return DELETED_RETAIN_NONE.equals(deletedRetainType);
    }

    /**
     * Return true if the deleted version history retainment option is "single".
     *
     * @return true if no deleted revisions should be retained
     */
    private  boolean isRetainDeletedRevisionsSingle() {
        return DELETED_RETAIN_SINGLE.equals(deletedRetainType);
    }
    /**
     * Return true if the deleted version history retainment option is "single".
     *
     * @return true if no deleted revisions should be retained
     */
    private  boolean isRetainRevisionsSingle() {
        return 1==revisionRetainType;
    }
    
    Resource createRevision(Model model,
                            Resource history,
                            String nsUri,
                            DeltaContext dct,
                            DeltaType type,
                            RevNum ser,
                            Resource prev) {
        return createRevision(model, history, nsUri, dct, type, ser, prev, KM.Revision);
    }

    Resource createRevision(Model model,
                            Resource history,
                            String nsUri,
                            DeltaContext dct,
                            DeltaType type,
                            RevNum ser,
                            Resource prev, Resource revClass) {
        Resource revis = model.createResource(generateUri(nsUri + "rev_", model), null == revClass
                                                                                  ? KM.Revision : revClass);
        model.add(history, KM.head_revision, revis);
        model.add(history, KM.revision, revis);
        model.add(revis, KM.revision_author, dct.getAuthor() == null ? "unknown" : dct.getAuthor());
        model.add(revis, KM.revision_comment, dct.getComment() == null ? "" : dct.getComment());
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        model.add(revis,
                  KM.revision_date,
                  model.createTypedLiteral(cal));
        model.add(revis, KM.revision_timestamp, cal.getTimeInMillis());

        model.add(revis, KM.revision_type, type.literal());
        model.add(revis, KM.revision_serial, ser.toLiteral(model));
        model.add(revis, KM.previous_revision, prev);
        return revis;
    }

    /**
     * connect object revision instances to a Project revision
     *
     * @param model the model
     * @param revis the Revision of the project
     * @param objs  Collection of Resources which are revisions of instances
     */
    public void addObjectsToProjectRevision(Model model, Resource revis, Collection objs) {
        for (Iterator i = objs.iterator(); i.hasNext();) {
            Resource objRevis = (Resource) i.next();
            model.add(revis, KM.object_revision, objRevis);
        }
    }


    /**
     * create a new revision of a object
     *
     * @param baseUri the base URI for this model
     * @param model   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    public Resource createNewDocRevision(String baseUri, Model model, Resource r, DeltaContext dct,
                                         DeltaType type) {
        return createNewGenericRevision(baseUri,
                                        model,
                                        r,
                                        dct,
                                        type,
                                        getBasicRevisionItemStrategy(),
                                        KM.Document_Revision);
    }

    /**
     * create version history for an document resource
     *
     * @param stemUri the stem of the URI for this model
     * @param model   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    public Resource createXformVersionHistory(String stemUri, Model model, Resource r, DeltaContext dct) {
        return createGenericVersionHistory(stemUri,
                                           model,
                                           r,
                                           dct,
                                           getBasicRevisionItemStrategy(),
                                           KM.Transform_Revision);
    }

    /**
     * create a new revision of a object
     *
     * @param baseUri the base URI for this model
     * @param model   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    public Resource createNewXformRevision(String baseUri, Model model, Resource r, DeltaContext dct,
                                           DeltaType type) {
        return createNewGenericRevision(baseUri,
                                        model,
                                        r,
                                        dct,
                                        type,
                                        getBasicRevisionItemStrategy(),
                                        KM.Transform_Revision);
    }

    /**
     * Copies a Revision resource and all associated statements to a new model.
     * @param source
     * @param revis
     * @param target
     */
    public Resource copyRevision(Model source, Resource revis, Model target){
        StmtIterator stmi = source.listStatements(revis, null, (RDFNode) null);
        target.add(stmi);
        NodeIterator ni2 = source.listObjectsOfProperty(revis, KM.revision_statement);
        while (ni2.hasNext()) {
            RDFNode stm = ni2.nextNode();
            if (stm.canAs(ReifiedStatement.class)) {
                ReifiedStatement rs = (ReifiedStatement) stm.as(ReifiedStatement.class);
                Statement rst = rs.getStatement();

                Resource newrs = target.getAnyReifiedStatement(rst);
                revis.addProperty(KM.revision_statement, newrs);
            } else if (stm.canAs(Resource.class)) {
                Resource rs = (Resource) stm.as(Resource.class);
                if (rs.hasProperty(RDF.type, RDF.Statement)) {
                    Resource sub = rs.getProperty(RDF.subject).getResource();
                    Property prop = target.getProperty(rs.getProperty(RDF.predicate).getResource().getURI());
                    RDFNode obj = rs.getProperty(RDF.object).getObject();
                    Statement rst = ResourceFactory.createStatement(sub, prop, obj);

                    Resource newrs = target.getAnyReifiedStatement(rst);
                    revis.addProperty(KM.revision_statement, newrs);
                }
            }
        }
        return target.getResource(revis.getURI());
    }

    /**
     * Copies a version history for the resource from an input model into the current model.
     * @param stemUri
     * @param model
     * @param r
     * @param input
     * @return
     */
    public void importVersionHistory(String stemUri, Model model, Resource r, Model input) {
        Resource res = input.getResource(r.getURI());
        if(res.hasProperty(KM.version_history)){
            Resource vh = res.getProperty(KM.version_history).getResource();
            String nsUri = stemUri + "#";
            Resource versHist = model.createResource(generateUri(nsUri + "hst_", model), KM.Version_History);
            model.add(r, KM.version_history, versHist);

            int newest = vh.getProperty(KM.head_revision).getResource().getProperty(KM.revision_serial).getInt();
            NodeIterator ni = input.listObjectsOfProperty(vh,KM.revision);
            HashMap revs = new HashMap();
            HashSet tofix=new HashSet();
            while(ni.hasNext()){
                RDFNode rev = ni.nextNode();
                if(rev.canAs(Resource.class)){
                    Resource revr = (Resource) rev.as(Resource.class);
                    Resource revCls = KM.Revision;
                    if(!revCls.equals(revr.getProperty(RDF.type).getObject())){
                        revCls = revr.getProperty(RDF.type).getResource();
                    }
                    DeltaType dt = DeltaType.forString(revr.getProperty(KM.revision_type).getString());
                    RevNum num = RevNum.forInt(revr.getProperty(KM.revision_serial).getInt());

                    DeltaContext ctx = Utility.deltaContext(revr.getProperty(KM.revision_author).getString(),
                                                            revr.getProperty(KM.revision_comment).getString());
                    Resource prevRev=KM.Null_Revision;
                    if(num.toInt()!=1){
                        if(null!=revs.get(num.prevRevNum().toString())){
                            prevRev = (Resource) revs.get(num.prevRevNum().toString());

                        }
                    }
                    Resource revis = createRevision(model,
                                                    versHist,
                                                    nsUri,
                                                    ctx,
                                                    dt,
                                                    num,
                                                    prevRev,
                                                    revCls);
                    if(newest!=num.toInt()){
                        model.remove(ResourceFactory.createStatement(versHist, KM.head_revision, revis));
                    }

                    revs.put(num.toString(), revis);
                    if(num.toInt()!=1 && prevRev.equals(KM.Null_Revision)){
                        tofix.add(revis);
                    }
                    if(revr.hasProperty(KM.revision_tag)  ){
                        revis.removeAll(KM.revision_tag);
                        revis.addProperty(KM.revision_tag, revr.getProperty(KM.revision_tag).getObject());
                    }
                    revis.removeAll(KM.revision_date);
                    revis.removeAll(KM.revision_timestamp);
                    Literal dtl=revr.getProperty(KM.revision_date).getLiteral();
                    revis.addProperty(KM.revision_date, revr.getProperty(KM.revision_date).getObject());
                    revis.addProperty(KM.revision_timestamp,
                                      ((XSDDateTime) dtl.getValue()).asCalendar().getTimeInMillis());

                    NodeIterator ni2 = input.listObjectsOfProperty(revr,KM.revision_statement);
                    while(ni2.hasNext()){
                        RDFNode stm = ni2.nextNode();
                        if(stm.canAs(ReifiedStatement.class)){
                            ReifiedStatement rs = (ReifiedStatement) stm.as(ReifiedStatement.class);
                            Statement rst = rs.getStatement();

                            Resource newrs = model.getAnyReifiedStatement(rst);
                            revis.addProperty(KM.revision_statement, newrs);
                        }else if(stm.canAs(Resource.class)){
                            Resource rs = (Resource) stm.as(Resource.class);
                            if(rs.hasProperty(RDF.type,RDF.Statement)){
                                Resource sub = rs.getProperty(RDF.subject).getResource();
                                Property prop = model.getProperty(rs.getProperty(RDF.predicate).getResource().getURI());
                                RDFNode obj = rs.getProperty(RDF.object).getObject();
                                Statement rst = ResourceFactory.createStatement(sub, prop, obj);

                                Resource newrs = model.getAnyReifiedStatement(rst);
                                revis.addProperty(KM.revision_statement, newrs);
                            }
                        }
                    }

                }

            }
            for (Iterator i = tofix.iterator(); i.hasNext();) {
                Resource resource = (Resource) i.next();
                int prevs = resource.getProperty(KM.revision_serial).getInt() - 1;
                if(prevs<=0)
                    continue;
                Resource prev = (Resource) revs.get(Integer.toString(prevs));
                if(null!=prev && resource.hasProperty(KM.previous_revision)){
                    resource.getProperty(KM.previous_revision).changeObject(prev);
                }else if(null==prev){
                    resource.removeAll(KM.previous_revision);
                    resource.addProperty(KM.previous_revision, KM.Null_Revision);
                }
            }

        }
    }

    /**
     * create version history for a generic item resource
     *
     * @param stemUri  the stem of the URI for this model
     * @param model    the model
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat strategy for determining statements to store, or null to act as the Object strategy
     */
    public Resource createGenericVersionHistory(String stemUri,
                                                Model model,
                                                Resource r,
                                                DeltaContext dct,
                                                RevisionItemStrategy revStrat) {
        return createGenericVersionHistory(stemUri, model, r, dct, revStrat, null);
    }
    
    /**
     * create version history for a generic item resource
     *
     * @param stemUri  the stem of the URI for this model
     * @param model    the model
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat strategy for determining statements to store, or null to act as the Object strategy
     * @param revisionClass The rdfs class Resource for the revision rdf type.
     */
    public Resource createGenericVersionHistory(String stemUri,
                                                Model model,
                                                Resource r,
                                                DeltaContext dct,
                                                RevisionItemStrategy revStrat,
                                                Resource revisionClass) {
        if (null == revStrat) {
            return createObjectVersionHistory(stemUri, model, r, dct);
        }

        String nsUri = stemUri + "#";
        Resource versHist = model.createResource(generateUri(nsUri + "hst_", model), KM.Version_History);
        model.add(r, KM.version_history, versHist);
        Resource revis = createRevision(model,
                                        versHist,
                                        nsUri,
                                        dct,
                                        DeltaType.CREATE,
                                        RevNum.first(),
                                        KM.Null_Revision,
                                        null == revisionClass ? KM.Revision : revisionClass);
        Collection stmts = revStrat.getStatements(r, DeltaType.CREATE);
        if (null != stmts) {
            createRevisionReifications(model, revis, stmts);
        }
        return revis;
    }

    /**
     * create version history for a generic item resource
     *
     * @param stemUri  the stem of the URI for this model
     * @param source    the model
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat strategy for determining statements to store, or null to act as the Object strategy
     */
    public Resource createGenericVersionHistoryIntoModel(String stemUri,
                                                Model source,
                                                Model history,
                                                Resource r,
                                                DeltaContext dct,
                                                RevisionItemStrategy revStrat) {
        if (null == revStrat) {
            return createObjectVersionHistoryIntoModel(stemUri, source, history, r, dct);
        }

        String nsUri = stemUri + "#";
        Resource versHist = history.createResource(generateUri(nsUri + "hst_", history), KM.Version_History);
        history.add(r, KM.version_history, versHist);
        Resource revis = createRevision(history,
                                        versHist,
                                        nsUri,
                                        dct,
                                        DeltaType.CREATE,
                                        RevNum.first(),
                                        KM.Null_Revision);
        Collection stmts = revStrat.getStatements(source.getResource(r.getURI()), DeltaType.CREATE);

        if (null != stmts) {
            createRevisionReifications(history, revis, stmts);
        }
        return revis;
    }


    /**
     * create version history for an object resource
     *
     * @param stemUri the stem of the URI for this model
     * @param model   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    public Resource createObjectVersionHistory(String stemUri, Model model, Resource r, DeltaContext dct) {
        return createGenericVersionHistory(stemUri, model, r, dct, getObjectRevisionItemStrategy());
    }

    /**
     * create a new revision of a generic item given a strategy
     *
     * @param baseUri  the base URI for this model
     * @param model    the model
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat Strategy for determining the changed statements, if null then the normal Object revision strategy
     *                 will be used
     */
    public Resource createNewGenericRevision(String baseUri, Model model, Resource r, DeltaContext dct,
                                             DeltaType type, RevisionItemStrategy revStrat) {
        return createNewGenericRevision(baseUri, model, r, dct, type, revStrat, null);
    }

    /**
     * create a new revision of a generic item given a strategy
     *
     * @param baseUri  the base URI for this model
     * @param model    the model
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat Strategy for determining the changed statements, if null then the normal Object revision strategy
     *                 will be used
     */
    public Resource createNewGenericRevision(String baseUri, Model model, Resource r, DeltaContext dct,
                                             DeltaType type, RevisionItemStrategy revStrat, Resource revisionClass) {
        if (null == revStrat) {
            revStrat = getObjectRevisionItemStrategy();
        }
        String nsUri = baseUri + "#";
        Statement stmt = model.getProperty(r, KM.version_history);
        if (null == stmt) {
            return createGenericVersionHistory(baseUri, model, r, dct, revStrat);
        }
        Resource versionHistory = stmt.getResource();
        if (!versionHistory.hasProperty(KM.head_revision)) {
            logger.debug("Version history has no head revision: " + versionHistory.getURI());
            return null;
        }
        final Resource headr = model.getProperty(versionHistory, KM.head_revision).getResource();
        final int revnum = model.getRequiredProperty(headr, KM.revision_serial).getInt();
        //actual last rev = either last remaining revision, or Null_Revision if all revs are deleted.
        Resource actualLastRev=headr;
        
        if (type.equals(DeltaType.DELETE) && isRetainDeletedRevisionsNone()) {
                //delete all version history now
                Collection stms = getVersionHistoryRevisionItemStrategy().getStatements(versionHistory, type);
                model.remove(new ArrayList(stms));

                WorkbenchUtil.removeUnreferencedReifiedStatements(model);
                //no need to create a new revision, so return null.
                return null;
        } else if ((type.equals(DeltaType.DELETE) && isRetainDeletedRevisionsSingle())
                   || (!type.equals(DeltaType.CREATE) && revisionRetainType > -1)) {

            //retain only the previous X revisions. For DELETE action, retain only last 1 
            ArrayList toremove = new ArrayList();
            RevisionEntryRevisionItemStrat revstrat = new RevisionEntryRevisionItemStrat();
            int retainNum = 1;
            if (!type.equals(DeltaType.DELETE)) {
                retainNum = revisionRetainType;
            }

            int droprev = revnum - retainNum;
            Resource lastrev=null;
            //now remove any other revisions where serial <= droprev
            for (StmtIterator stmi = versionHistory.listProperties(KM.revision); stmi.hasNext() ;) {
                Statement revstatment = stmi.nextStatement();
                if (revstatment.getObject().canAs(Resource.class)) {
                    Resource revres = (Resource) revstatment.getResource();
                    int currevnum = revres.getRequiredProperty(KM.revision_serial).getInt();
                    if (currevnum <= droprev) {
                        toremove.addAll(revstrat.getStatements(revres, DeltaType.DELETE));
                        toremove.add(revstatment);
                    }else if (currevnum == droprev+1){
                        lastrev=revres;
                    }
                }
            }
            model.remove(toremove);
            if(null==lastrev) {
                actualLastRev = KM.Null_Revision;
            }else if (lastrev.hasProperty(KM.previous_revision)) {
                lastrev.getProperty(KM.previous_revision).changeObject(KM.Null_Revision);
            } else {
                lastrev.addProperty(KM.previous_revision, KM.Null_Revision);
            }
            //now passthrough to the code to create the next revision.

        }
        model.remove(ResourceFactory.createStatement(versionHistory, KM.head_revision, headr));
        Resource revis = createRevision(model,
                                        versionHistory,
                                        nsUri,
                                        dct,
                                        type,
                                        RevNum.forInt(revnum + 1),
                                        actualLastRev,
                                        revisionClass);

        Collection stmts = revStrat.getStatements(r, type);
        if (null != stmts) {
            createRevisionReifications(model, revis, stmts);
        }

        WorkbenchUtil.removeUnreferencedReifiedStatements(model);
        return revis;
    }

    /**
     * create a new revision of a generic item given a strategy, storing the revision in a given model.
     *
     * @param baseUri  the base URI for this model
     * @param source   the model
     * @param history  the model to store the history into.
     * @param r        the resource of the object instance
     * @param dct      context of the change
     * @param revStrat Strategy for determining the changed statements, if null then the normal Object revision strategy
     *                 will be used
     */
    public Resource createNewGenericRevisionIntoModel(String baseUri, Model source, Model history, Resource r, DeltaContext dct,
                                             DeltaType type, RevisionItemStrategy revStrat) {
        if (null == revStrat) {
            return createNewObjectRevisionIntoModel(baseUri, source, history, r, dct, type);
        }
        String nsUri = baseUri + "#";
        Statement stmt = history.getProperty(r, KM.version_history);
        if (null == stmt) {
            return createGenericVersionHistoryIntoModel(baseUri, source, history, r, dct, revStrat);
        }
        Resource versionHistory = stmt.getResource();
        if (!versionHistory.hasProperty(KM.head_revision)) {
            logger.debug("Version history has no head revision: " + versionHistory.getURI());
            return null;
        }
        final Resource headr = history.getProperty(versionHistory, KM.head_revision).getResource();
        final int revnum = history.getRequiredProperty(headr, KM.revision_serial).getInt();
        //actual last rev = either last remaining revision, or Null_Revision if all revs are deleted.
        Resource actualLastRev = headr;

        if(type.equals(DeltaType.DELETE) &&isRetainDeletedRevisionsNone()) {
                //delete all version history now
                Collection stms = getHistoryRevisionItemStrategy().getStatements(history.getResource(r.getURI()), type);
                history.remove(new ArrayList(stms));

                WorkbenchUtil.removeUnreferencedReifiedStatements(history);
                //no need to create a new revision, so return null.
                return null;
        }else if ((type.equals(DeltaType.DELETE) && isRetainDeletedRevisionsSingle())
                  || (!type.equals(DeltaType.CREATE) && revisionRetainType > -1)) {

            //delete all but the last X revisions.  if a DELETE action, retain only 1 revision
            ArrayList toremove = new ArrayList();
            RevisionEntryRevisionItemStrat reventrystrat = new RevisionEntryRevisionItemStrat();
            int retainNum = 1;
            if (!type.equals(DeltaType.DELETE)) {
                retainNum = revisionRetainType;
            }

            int droprev = revnum - retainNum;
            Resource lastrev = null;
            //now remove any other revisions where serial <= droprev
            for (StmtIterator stmi = versionHistory.listProperties(KM.revision); stmi.hasNext() ;) {
                Statement revstatment = stmi.nextStatement();
                if (revstatment.getObject().canAs(Resource.class)) {
                    Resource revres = (Resource) revstatment.getResource();
                    int currevnum = revres.getRequiredProperty(KM.revision_serial).getInt();
                    if (currevnum <= droprev) {
                        toremove.addAll(reventrystrat.getStatements(revres, DeltaType.DELETE));
                        toremove.add(revstatment);
                    } else if (currevnum == droprev + 1) {
                        lastrev = revres;
                    }
                }
            }
            history.remove(toremove);
            if(null==lastrev) {
                actualLastRev = KM.Null_Revision;
            }else if (lastrev.hasProperty(KM.previous_revision)) {
                lastrev.getProperty(KM.previous_revision).changeObject(KM.Null_Revision);
            } else {
                lastrev.addProperty(KM.previous_revision, KM.Null_Revision);
            }
            //now passthrough to the code to create the next revision.

        }
        history.remove(ResourceFactory.createStatement(versionHistory, KM.head_revision, headr));
        Resource revis = createRevision(history, versionHistory, nsUri, dct, type, RevNum.forInt(revnum + 1), actualLastRev);

        Collection stmts = revStrat.getStatements(source.getResource(r.getURI()), type);
        if (null != stmts) {
            createRevisionReifications(history, revis, stmts);
        }
        WorkbenchUtil.removeUnreferencedReifiedStatements(history);
        return revis;
    }

    /**
     * create a new revision of a object
     *
     * @param baseUri the base URI for this model
     * @param model   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    public Resource createNewObjectRevision(String baseUri, Model model, Resource r, DeltaContext dct,
                                            DeltaType type) {
        return createNewGenericRevision(baseUri, model, r, dct, type, getObjectRevisionItemStrategy());
    }

    /**
     * create a new revision of a object
     *
     * @param baseUri the base URI for this model
     * @param source   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    public Resource createNewObjectRevisionIntoModel(String baseUri, Model source, Model history, Resource r, DeltaContext dct,
                                            DeltaType type) {
        return createNewGenericRevisionIntoModel(baseUri,
                                                 source,
                                                 history,
                                                 r,
                                                 dct,
                                                 type,
                                                 getObjectRevisionItemStrategy());
    }

    private Resource createObjectVersionHistoryIntoModel(String stemUri,
                                                         Model source,
                                                         Model history,
                                                         Resource r,
                                                         DeltaContext dct) {
        return createGenericVersionHistoryIntoModel(stemUri, source, history, r, dct, getObjectRevisionItemStrategy());
    }

    private Resource createRevisionReifications(Model model, Resource revis, Collection statements) {

        for (Iterator i = statements.iterator(); i.hasNext();) {
            Statement astmt = (Statement) i.next();
            createRevisionReification(model, revis, astmt);
        }
        return revis;
    }

    private String getDeletedRetainType() {
        return deletedRetainType;
    }

    /**
     * Basic strategy: all statements of the resource, excluding the special workbench statements
     */
    private static class BasicRevisionItemStrat implements RevisionItemStrategy {
        public Collection getStatements(Resource resource, DeltaType type) {
            Model model = resource.getModel();
            ArrayList stmts = new ArrayList();
            StmtIterator si = model.listStatements(ModelHelper.safeSelector(resource, null, (RDFNode) null));
            while (si.hasNext()) {
                Statement astmt = si.nextStatement();
                stmts.add(astmt);
            }
            return stmts;
        }
    }

    private BasicRevisionItemStrat basicRevisionItemStrat = new BasicRevisionItemStrat();

    /**
     * Return the basic revision item strategy
     *
     * @return
     */
    public RevisionItemStrategy getBasicRevisionItemStrategy() {
        return basicRevisionItemStrat;
    }
    /**
     * history strategy: Includes all statements that belong to the version history of a target resource.
     */
    private static class HistoryRevisionItemStrat implements RevisionItemStrategy {
        public Collection getStatements(Resource resource, DeltaType type) {
            ArrayList stmts = new ArrayList();
            if(resource.hasProperty(KM.version_history)){

                stmts.add(resource.getProperty(KM.version_history));
                Resource vers = resource.getProperty(KM.version_history).getResource();
                stmts.addAll(versionHistoryRevisionItemStrat.getStatements(vers, type));
            }
            return stmts;
        }
    }

    private static HistoryRevisionItemStrat historyRevisionItemStrat = new HistoryRevisionItemStrat();
    /**
     * Return a special revision item strategy that lists all statements of
     * the Version History for any item.
     * @return
     */
    public RevisionItemStrategy getHistoryRevisionItemStrategy(){
        return historyRevisionItemStrat;
    }

    /**
     * revision entry strategy: includes all statements of a Revision.
     */
    private static class RevisionEntryRevisionItemStrat implements RevisionItemStrategy{

        public Collection getStatements(Resource resource, DeltaType type) {
            ArrayList stmts = new ArrayList();
            StmtIterator si2 = resource.listProperties();
            while (si2.hasNext()) {
                Statement stm2 = si2.nextStatement();
                stmts.add(stm2);
                if (stm2.getPredicate().equals(KM.revision_statement)) {
                    Resource p = stm2.getResource();
                    if(null==type || !type.equals(DeltaType.DELETE)){
                        //when deleting a revision resource, the reified statements should be
                        //retained in case they are shared with other revisions.
                        //model cleanup will remove unreferenced reified statements later.
                        if (p.canAs(ReifiedStatement.class)) {
                            ReifiedStatement rs = (ReifiedStatement) p.as(ReifiedStatement.class);
                            Statement rst = rs.getStatement();
                            stmts.add(ResourceFactory.createStatement(p, RDF.type, RDF.Statement));
                            stmts.add(ResourceFactory.createStatement(p, RDF.subject, rst.getSubject()));
                            stmts.add(ResourceFactory.createStatement(p,
                                                                      RDF.predicate,
                                                                      rst.getPredicate()));
                            stmts.add(ResourceFactory.createStatement(p, RDF.object, rst.getObject()));
                        } else {
                            StmtIterator s = p.listProperties();
                            while (s.hasNext()) {
                                stmts.add(s.nextStatement());
                            }
                        }
                    }
                }

            }
            return stmts;
        }
    }
    /**
     * version history strategy: Includes all statements that belong to a version history resource
     */
    private static class VersionHistoryRevisionItemStrat implements RevisionItemStrategy {
        public Collection getStatements(Resource resource, DeltaType type) {
            Model model = resource.getModel();
            ArrayList stmts = new ArrayList();
            RevisionItemStrategy revisStrat = new RevisionEntryRevisionItemStrat();
            if (resource.hasProperty(RDF.type, KM.Version_History)) {

                StmtIterator si = resource.listProperties();
                while (si.hasNext()) {
                    Statement stm = si.nextStatement();
                    stmts.add(stm);
                    RDFNode n = stm.getObject();
                    if (stm.getPredicate().equals(KM.revision) || stm.getPredicate().equals(KM.head_revision)) {
                        if (n.canAs(Resource.class)) {
                            stmts.addAll(revisStrat.getStatements((Resource) n.as(Resource.class), type));
                        }
                    }
                }

            }
            return stmts;
        }
    }


    private static VersionHistoryRevisionItemStrat versionHistoryRevisionItemStrat = new VersionHistoryRevisionItemStrat();

    /**
     * Return a special revision item strategy that lists all statements of a Version History
     *
     * @return
     */
    public RevisionItemStrategy getVersionHistoryRevisionItemStrategy() {
        return versionHistoryRevisionItemStrat;
    }


    /**
     * Object strategy: include basic statements.  also include any statements of nodes
     * pointed to by depo:references property.
     */
    private static class ObjectRevisionItemStrat extends BasicRevisionItemStrat{
        public Collection getStatements(Resource resource, DeltaType type) {
            Model model = resource.getModel();
            ArrayList stmts = new ArrayList(super.getStatements(resource, type));
            NodeIterator ni = model.listObjectsOfProperty(resource, Types.references);
            while (ni.hasNext()) {
                RDFNode n = ni.nextNode();
                if (n.canAs(Resource.class)) {
                    Resource refRes = (Resource) n.as(Resource.class);
                    for (StmtIterator si2 = model.listStatements(refRes, null, (RDFNode) null); si2.hasNext();) {
                        stmts.add(si2.nextStatement());
                    }
                }
            }
            return stmts;
        }
    }

    private ObjectRevisionItemStrat objectRevisionItemStrat = new ObjectRevisionItemStrat();

    /**
     * Return the revision item strategy used for Objects
     *
     * @return
     */
    public RevisionItemStrategy getObjectRevisionItemStrategy() {
        return objectRevisionItemStrat;
    }

    /**
     * Types strategy: include basic statements.  also include any statements of nodes pointed to by depo:propertyOverride
     * property.
     */
    private static class TypeRevisionItemStrat extends BasicRevisionItemStrat {
        public Collection getStatements(Resource resource, DeltaType type) {
            Model model = resource.getModel();
            ArrayList stmts = new ArrayList(super.getStatements(resource, type));
            NodeIterator ni = model.listObjectsOfProperty(resource, Types.propertyOverride);
            while (ni.hasNext()) {
                RDFNode n = ni.nextNode();
                if (n.canAs(Resource.class)) {
                    Resource refRes = (Resource) n.as(Resource.class);
                    for (StmtIterator si2 = model.listStatements(refRes, null, (RDFNode) null); si2.hasNext();) {
                        stmts.add(si2.nextStatement());
                    }
                }
            }
            NodeIterator ni2 = model.listObjectsOfProperty(resource, KM.attribute);
            while (ni2.hasNext()) {
                RDFNode n = ni2.nextNode();
                if (n.canAs(Resource.class)) {
                    Resource refRes = (Resource) n.as(Resource.class);
                    for (StmtIterator si2 = model.listStatements(refRes, null, (RDFNode) null); si2.hasNext();) {
                        stmts.add(si2.nextStatement());
                    }
                }
            }
            NodeIterator ni3 = model.listObjectsOfProperty(resource, KM.attribute_default);
            while (ni3.hasNext()) {
                RDFNode n = ni3.nextNode();
                if (n.canAs(Resource.class)) {
                    Resource refRes = (Resource) n.as(Resource.class);
                    for (StmtIterator si2 = model.listStatements(refRes, null, (RDFNode) null); si2.hasNext();) {
                        stmts.add(si2.nextStatement());
                    }
                }
            }
            return stmts;

        }
    }

    private TypeRevisionItemStrat typeRevisionItemStrat = new TypeRevisionItemStrat();

    /**
     * Return the revision item strategy used for Types
     * @return
     */
    public RevisionItemStrategy getTypeRevisionItemStrategy(){
        return typeRevisionItemStrat;
    }




    /**
     * create a new revision of a object
     *
     * @param baseUri the base URI for this model
     * @param model   the model
     * @param r       the resource of the object instance
     * @param dct     context of the change
     */
    public Resource createNewTypeRevision(String baseUri, Model model, Resource r, DeltaContext dct,
                                          DeltaType type) {
        return createNewGenericRevision(baseUri, model, r, dct, type, typeRevisionItemStrat);
    }


    /**
     * return the SerialIDAssignor for this model.  Create it if none exists
     *
     * @param model the Model
     *
     * @return the SerialIDAssignor Resource
     */
    public Resource getSerial(Model model) {
        Resource serialIDAssignor;
        int serialInt;
        if (model.contains(null, RDF.type, KM.SerialIDAssignor)) {
            StmtIterator stm = model.listStatements(null, RDF.type, KM.SerialIDAssignor);
            serialIDAssignor = (Resource) stm.nextStatement().getSubject();
            serialInt = model.getProperty(serialIDAssignor, KM.next_serial_id).getInt();
        } else {
            serialInt = 0;
            serialIDAssignor = model.createResource(KM.SerialIDAssignor);
            model.add(serialIDAssignor, KM.next_serial_id, model.createTypedLiteral(new Integer(serialInt)));
        }
        return serialIDAssignor;
    }

    public String generateUri(String start, Model model) {
        String next = start + nextSerial(model);
        Resource res = model.getResource(next);
        boolean taken = model.contains(res, null);
        while (taken) {
            next = start + nextSerial(model);
            res = model.getResource(next);
            taken = model.contains(res, null);
        }

        return next;
    }

    /**
     * return the next serial id for this model.  updates the model for the next id.
     *
     * @param model the model
     *
     * @return a string usable as an ID
     */
    public String nextSerial(Model model) {
        Resource serialIDAssignor = getSerial(model);
        int serialInt = model.getProperty(serialIDAssignor, KM.next_serial_id).getInt();
        String nextSer = Integer.toHexString(serialInt);
        serialInt++;

        Statement stm = model.getProperty(serialIDAssignor, KM.next_serial_id);
        stm.changeObject(model.createTypedLiteral(new Integer(serialInt)));
        return nextSer;
    }

    /**
     * create a new revision of a project
     *
     * @param baseUri the base URI for this model
     * @param model   the model
     * @param r       the resource of the project instance
     * @param types   types model
     * @param tUris   A collection of URIs for modified types
     * @param objs    the objects model
     * @param oUris   A collection of URIs for modified objects
     * @param docs    the documents model
     * @param xUris   A collection of URIs for modified transforms
     * @param dct     the delta context
     *
     * @return the Revision resource
     */
    public Resource createNewProjectRevision(String baseUri, Model model, Resource r,
                                             Model types, Collection tUris,
                                             Model objs, Collection oUris,
                                             Model docs, Collection xUris,
                                             DeltaContext dct) {
        if (null == baseUri) {
            throw new NullPointerException("baseURI parameter is null");
        }
        if (null == model) {
            throw new NullPointerException("model parameter is null");
        }
        if (null == r) {
            throw new NullPointerException("r parameter is null");
        }
        if (null == types) {
            throw new NullPointerException("types is null");
        }
        if (objs == null) {
            throw new NullPointerException("objs is null");
        }
        if (docs == null) {
            throw new NullPointerException("docs is null");
        }
        if (dct == null) {
            throw new NullPointerException("dct is null");
        }


        String nsUri = baseUri + "#";
        if (!model.contains(r, KM.version_history)) {
            throw new NullPointerException("Model doesn't contain version-history for project resource: " + r);
        }
        Statement vhStmt = model.getProperty(r, KM.version_history);
        if (null == vhStmt) {
            throw new NullPointerException("couldn't find version_history property of project resource");
        }
        Resource versionHistory = vhStmt.getResource();
        Resource headr = model.getProperty(versionHistory, KM.head_revision).getResource();
        int revnum = model.getRequiredProperty(headr, KM.revision_serial).getInt();
        model.remove(ResourceFactory.createStatement(versionHistory, KM.head_revision, headr));
        Resource revis = createRevision(model,
                                        versionHistory,
                                        nsUri,
                                        dct,
                                        DeltaType.MODIFY,
                                        RevNum.forInt(revnum + 1),
                                        headr,
                                        KM.Project_Revision);
        return attachProjectInstances(revis, model, types, tUris, objs, oUris, docs, xUris);
    }


    /**
     * attach resources of modified items (objects,types, xforms) to a new revision resource of a Project.
     *
     * @param revis the project revision resource
     * @param model the project (map) model
     * @param types the types model
     * @param tUris collection of URIs of modified types
     * @param objs  the objects model
     * @param oUris collection of URIs of modified objects
     * @param docs  the transforms model
     * @param xUris collection of URIs of modified transforms
     *
     * @impl This method is used to record only those resources that have changed for the current project revision. The
     * project revision will point to the current revision for each of the changed resources.
     */
    private Resource attachProjectInstances(Resource revis, Model model, Model types, Collection tUris, Model objs, Collection oUris,
                                            Model docs, Collection xUris) {
        //connect the project vers history to the classes in the type model

        for (Iterator i = tUris.iterator(); i.hasNext();) {
            String uri = (String) i.next();
            Resource inst = types.getResource(uri);
            Statement stm = inst.getProperty(KM.version_history);
            if (null == stm) {
                logger.debug("Types model: Modified URI had no version_history: " + uri);
                continue;
            }

            Statement stmt2 = stm.getResource().getProperty(KM.head_revision);
            if (null == stmt2) {
                logger.debug("Types model: version history had no head revision: " + stm.getResource().getURI() +
                            ", for resource " +
                            uri);
                continue;
            }
            Resource instrevis = stmt2.getResource();

            //create a new resource with the same URI in the map model
            Resource newRevis = model.createResource(instrevis.getURI());
            model.add(revis, KM.type_revision, newRevis);
        }

        //connect the project vers history to the classes in the objects model
        for (Iterator i = oUris.iterator(); i.hasNext();) {
            String uri = (String) i.next();
            Resource inst = objs.getResource(uri);
            Statement stm = inst.getProperty(KM.version_history);
            if (null == stm) {
                logger.debug("Objects model: Modified URI had no version_history: " + uri);
                continue;
            }

            Statement stmt2 = stm.getResource().getProperty(KM.head_revision);
            if (null == stmt2) {
                logger.debug("Objects model: version history had no head revision: " + stm.getResource().getURI() +
                            ", for resource " +
                            uri);
                continue;
            }
            Resource instrevis = stmt2.getResource();

            //create a new resource with the same URI in the map model
            Resource newRevis = model.createResource(instrevis.getURI());
            model.add(revis, KM.object_revision, newRevis);
        }

        //connect the project vers history to the classes in the docs model
        for (Iterator i = xUris.iterator(); i.hasNext();) {
            String uri = (String) i.next();
            Resource inst = docs.getResource(uri);
            Statement stm = inst.getProperty(KM.version_history);
            if (null == stm) {
                logger.debug("Xforms model: Modified URI had no version_history: " + uri);
                continue;
            }

            Statement stmt2 = stm.getResource().getProperty(KM.head_revision);
            if (null == stmt2) {
                logger.debug("Xforms model: version history had no head revision: " + stm.getResource().getURI() +
                            ", for resource " +
                            uri);
                continue;
            }
            Resource instrevis = stmt2.getResource();

            //create a new resource with the same URI in the map model
            Resource newRevis = model.createResource(instrevis.getURI());
            model.add(revis, KM.transform_revision, newRevis);
        }

        return revis;
    }

    /**
     * create version history for a project resource.  Does not add any reification/model links for the new revision
     * instance.
     *
     * @param baseUri base URI for this model
     * @param model   the model
     * @param r       the resource of the project instance
     * @param author  the author of the project
     *
     * @return The new Revision resource
     */
    public Resource createProjectVersionHistory(String baseUri, Model model, Resource r, String author) {
        String nsUri = baseUri + "#";
        Resource versHist = model.createResource(generateUri(nsUri + "hst_", model), KM.Version_History);
        model.add(r, KM.version_history, versHist);
        return createRevision(model,
                                        versHist,
                                        nsUri,
                                        Utility.deltaContext(author, "Creation of project"),
                                        DeltaType.CREATE,
                                        RevNum.first(),
                                        KM.Null_Revision,
                                        KM.Project_Revision);

    }

    /**
     * get the HEAD Revis instance for the head revision of a resource.
     *
     * @param model model to search
     * @param res   the resource
     *
     * @return a Revis instance
     *
     * @throws org.opendepo.depo.DepoException
     *          if there is an error making the query
     */
    public Revis getResourceRevision(Model model, Resource res) throws DepoException {
        return getResourceRevision(model, res, null);
    }

    /**
     * get a Revis instance for a certain revision of a resource.
     *
     * @param model  model to search
     * @param res    the resource
     * @param revnum the revision number
     *
     * @return a Revis instance
     *
     * @throws DepoException if there is an error making the query
     */
    public Revis getResourceRevision(Model model, Resource res, RevNum revnum) throws DepoException {
        ModelHelper.readlock(model);
        try {
            logger.debug("getResourceRevision for resource: " + res.getURI() + " number: " + revnum);
            RevisionNumberQuery query = new RevisionNumberQuery(model, res, revnum, false);
            return query.getRevision();

        } finally {
            ModelHelper.unlockread(model);
        }
    }


    /**
     * return a VersHist instance.
     *
     * @param model the model
     * @param res   the resource
     *
     * @return a VersHist instance.
     *
     * @throws DepoException if there is an error making the query.
     */
    public VersHist getResourceVersionHistory(Model model, Resource res) throws DepoException {
        ModelHelper.readlock(model);
        try {
            Statement vhstm = model.getProperty(res, KM.version_history);
            if (null == vhstm) {
                return new versHist(res, null, new ArrayList(), null);
//                throw new DepoException(DepoErrorCodes.MAP_QUERY_ERROR,
//                                        "Instance has no version history: " + res.getURI());
            }
            Resource versHistres = vhstm.getResource();
            RevisionNumberQuery query = new RevisionNumberQuery(model, res, true);
            Collection c = query.exec();
            return new versHist(res, versHistres, c, model);
        } finally {
            ModelHelper.unlockread(model);
        }
    }

    private static class versHist implements VersHist {

        private Collection revs;
        private Revis headRevis = null;
        private Map numMap = null;
        private Map tagMap = null;
        private Model model = null;
        boolean locked;

        public versHist(Resource target, Resource versHist, Collection revs, Model model) {
            this.revs = revs;
            this.model = model;
            getHeadRevision();
            numMap = new HashMap();
            tagMap = new HashMap();
            for (Iterator i = revs.iterator(); i.hasNext();) {
                Revis r = (Revis) i.next();
                numMap.put(r.getRevisionNumber(), r);
                if (null != r.getRevisionTag()) {
                    tagMap.put(r.getRevisionTag(), r);
                }
            }
        }

        public Revis getHeadRevision() {
            if (null != headRevis) {
                return headRevis;
            }
            for (Iterator i = revs.iterator(); i.hasNext();) {
                Revis r = (Revis) i.next();
                if (r.isHead()) {
                    headRevis = r;
                    return headRevis;
                }
            }
            return null;
        }

        public Revis getRevision(RevNum revnum) {
            return (Revis) numMap.get(revnum);
        }

        public Revis getRevision(String tag) {
            return (Revis) numMap.get(tag);
        }

        public boolean revisionExists(RevNum revnum) {
            return numMap.containsKey(revnum);
        }


        public boolean tagExists(String tag) {
            return tagMap.containsKey(tag);
        }

        public boolean isLocked() {
            return null != getHeadRevision() && getHeadRevision().getType() == DeltaType.LOCK;
        }

        public Collection getRevisions() {
            return revs;
        }

        public Model getModel() {
            return model;
        }
    }

    /**
     * Add reification of a Statment for a certain revision
     *
     * @param model the model
     * @param revis the revision resource
     * @param stmt  the statement to reify
     */
    Resource createRevisionReification(Model model, Resource revis, Statement stmt) {

        ReifiedStatement rst = (ReifiedStatement) model.getAnyReifiedStatement(stmt);
        model.add(revis, KM.revision_statement, rst);
        return rst;
    }


    public Model loadResourceFromRevision(Resource origin, Resource revision, Model read, Model build) {

        StmtIterator st = read.listStatements(revision, KM.revision_statement, (RDFNode) null);
        while (st.hasNext()) {
            Statement n = st.nextStatement();
            Resource rst = n.getResource();
            //logger.debug("checking for reif statement: " + n);
            if (rst.canAs(ReifiedStatement.class)) {
                ReifiedStatement sm = (ReifiedStatement) rst.as(ReifiedStatement.class);
                Statement smt = sm.getStatement();
                //logger.debug("can as reified: " + n + " == " + smt);
                build.add(smt);
            } else {

                logger.debug("can't as reified: " + n);
                if (rst.hasProperty(RDF.type, RDF.Statement)
                    && rst.hasProperty(RDF.subject)
                    && rst.hasProperty(RDF.predicate)
                    && rst.hasProperty(RDF.object)) {
                    Resource subj = rst.getProperty(RDF.subject).getResource();
                    Resource prop = rst.getProperty(RDF.predicate).getResource();
                    RDFNode obj = rst.getProperty(RDF.object).getObject();
                    Statement stm = ResourceFactory.createStatement(subj, ResourceFactory.createProperty(prop.getURI()),
                                                                    obj);
                    build.add(stm);

                }
            }
        }
        return build;
    }

    public Model loadProjectFromRevision(Resource project,
                                         Resource revision,
                                         Model map,
                                         Model build,
                                         Collection models) {
        //TODO: this method is no longer correct
        throw new UnsupportedOperationException();
    }


}
