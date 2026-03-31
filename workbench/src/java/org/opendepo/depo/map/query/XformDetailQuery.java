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
// $Id: XformDetailQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.DocRef;
import org.opendepo.depo.map.EntityXform;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.InstanceRef;
import org.opendepo.depo.map.RevNum;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;


/**
 * Retrieve a Transform definition from the model.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8167 $
 */
public class XformDetailQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(WorkbenchProjectsQuery.class.getName());

    private InstanceRef inst;
    private DocRef outputDoc;
    private ExtMap knowledgeMap;
    private String[] targetUris;

    /**
     * Create the query for the HEAD revision.
     *
     * @param model the model to query
     * @param knowledgeMap  the source model
     */
    public XformDetailQuery(ExtMap knowledgeMap, Model model) {
        super(knowledgeMap, model);
        this.knowledgeMap=knowledgeMap;
        this.inst = null;
        this.outputDoc = null;
    }


    /**
     * Create the query for the HEAD revision.
     *
     * @param model the model to query
     * @param knowledgeMap  the source model
     */
    public XformDetailQuery(ExtMap knowledgeMap, Model model, InstanceRef inst) {
        this( knowledgeMap, model);
        this.inst = inst;
    }

    /**
     * Create the query for the HEAD revision.
     *
     * @param model the model to query
     * @param knowledgeMap  the source model
     */
    public XformDetailQuery(ExtMap knowledgeMap, Model model, String[] targets) {
        this(knowledgeMap, model);
        this.targetUris=targets;
    }


    /**
     * Create the query for the HEAD revision.
     *
     * @param model the model to query
     * @param knowledgeMap  the source model
     */
    public XformDetailQuery(ExtMap knowledgeMap, Model model, InstanceRef inst, DocRef outputDoc) {
        this(knowledgeMap, model, inst);
        this.outputDoc = outputDoc;
    }

    // Query string constructor
    public String getQueryString() {
        return getQueryBuilder().toString();
    }

    public QueryBuilder getQueryBuilder() {
        QueryBuilder qb = new QueryBuilder();
        qb.select(new String[]{
            "?uri",
            "?auth",
            "?date",

        });
        qb
                .where("?uri", RDF.type, KM.Transform)
//                .where("?uri", KM.version_history, "?vh")

                //find author and creation date from first revision
//                .where("?vh", KM.head_revision, "?frev")
//                .where("?frev", KM.revision_author, "?auth")
//                .where("?frev", KM.revision_date, "?date")
            ;

        if(null !=inst){
                qb.where("?uri", KM.context_target, QueryBuilder.uri(inst.getMaprefUri()));
        }else if(null!=targetUris){
            qb.where("?uri", KM.context_target, "?turi");
        }
        if(null != outputDoc){
                qb.where("?uri", KM.output_filename, Utility.fullpathFromDoc(outputDoc));
        }

        if(null==inst&&null!=targetUris){
            StringBuffer sb = new StringBuffer();
            for(int i=0;i<targetUris.length;i++){
                if(i!=0){
                    sb.append("\n|| ");
                }
                sb.append("?turi eq <").append(targetUris[i]).append(">");
            }
            qb.and(sb.toString());
        }
        applyFilters(qb, "?uri");
        return qb;
    }

    /**
     * Returns a collection of the URIs of the xforms.
     */
    public synchronized Collection execUris() {
        QueryResults results = performQuery();
        Collection c = new ArrayList();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource revRes = ((Resource) ((RDFNode) res.get("uri")).as(Resource.class));
            String uri = revRes.getURI();

            c.add(uri);
        }
        return c;
    }
    /**
     * Returns a collection of EntityXform instances.
     */
    public synchronized Collection exec() {
        QueryResults results = performQuery();
        Collection c = new ArrayList();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource revRes = ((Resource) ((RDFNode) res.get("uri")).as(Resource.class));
            String uri = revRes.getURI();
            String turi = revRes.getProperty(KM.context_target).getResource().getURI();
            String dir = revRes.getProperty(KM.context_direction).getString();
            int prox = revRes.getProperty(KM.context_proximity).getInt();
            String outfn = revRes.getProperty(KM.output_filename).getString();
            String outbase = outfn.substring(outfn.lastIndexOf("/") + 1);
            String outpath = outfn.substring(0, outfn.lastIndexOf("/"));
            String outty = revRes.getProperty(KM.output_type).getString();
            String tmpfile = revRes.getProperty(KM.template_filename).getString();
            String tmpbase = tmpfile.substring(tmpfile.lastIndexOf("/") + 1);
            String tmppath = tmpfile.substring(0, tmpfile.lastIndexOf("/"));
            String tmptype = revRes.getProperty(KM.template_type).getString();
            int tempser = revRes.getProperty(KM.template_serial).getInt();
            int tser = revRes.getProperty(KM.context_target_serial).getInt();
//            String author = ((Literal) ((RDFNode) res.get("auth")).as(Literal.class)).getString();
//            Date d = ((XSDDateTime) ((Literal) ((RDFNode) res.get("date")).as(Literal.class)).getValue()).asCalendar().getTime();
            String comment = revRes.getProperty(RDFS.comment).getString();
            boolean isManagementView = false;
            if (revRes.hasProperty(KM.management_view)) {
                isManagementView = revRes.getProperty(KM.management_view).getBoolean();
            }

            EntityXform x = new EntityXform(Utility.instanceRef(turi),
                                      Utility.docRef(outbase, outpath),
                                      outty,
                                      Utility.docRef(tmpbase, tmppath),
                                      tmptype,
                                      Utility.constraint(prox, dir),
                                      knowledgeMap,
                                      "System",
                                      new Date(),
                                      comment, isManagementView);

            x.setTemplateRevNum(RevNum.forInt(tempser));
            x.setTargetRevNum(RevNum.forInt(tser));
            x.setMaprefUri(uri);
            c.add(x);
        }
        return c;
    }

    /**
     *
     * @return the Xform definition found.
     */
    public synchronized EntityXform getXform(){
        Collection c = exec();
        if (c.size() > 1 && null!=outputDoc) {
            logger.warn("Found multiple Transform definitions for filename: " + outputDoc.getName() +
                        " and instance: " +
                        inst.getMaprefUri());
        }
        if(c.size() >= 1){
            return (EntityXform)c.iterator().next();
        }else{
            return null;
        }
    }

}

