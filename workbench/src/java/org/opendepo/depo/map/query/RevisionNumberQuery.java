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
// $Id: RevisionNumberQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.RevNum;
import org.opendepo.depo.map.Revis;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.services.metadata.DeltaType;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;


/**
 * Find a particular revision of a resource
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8167 $
 */
public class RevisionNumberQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(WorkbenchProjectsQuery.class.getName());

    private Resource subject;
    private RevNum revision;
    private boolean all;

    /**
     * Create the query for the HEAD revision.
     *
     * @param model the model to query
     * @param subj  the resource to look for the revision of
     */
    public RevisionNumberQuery(Model model, Resource subj) {
        this(model, subj, null, false);
    }

    /**
     * Create the query for the all revisions.
     *
     * @param model the model to query
     * @param subj  the resource to look for the revision of
     * @param all   true to find all revisions, false to find only the head revision
     */
    public RevisionNumberQuery(Model model, Resource subj, boolean all) {
        this(model, subj, null, all);
    }

    /**
     * Create the query.
     *
     * @param model    the model to query
     * @param subj     the resource to look for the revision of
     * @param revision the revision number to look for
     * @param all      true to find all revisions, false to find only the specified revision
     */
    public RevisionNumberQuery(Model model, Resource subj, RevNum revision, boolean all) {
        super(null, model);
        this.subject = subj;
        this.revision = revision;
        this.all = all;
    }

    // Query string constructor
    public String getQueryString() {
        QueryBuilder qb = new QueryBuilder();
        qb.select(new String[]{
            "?revUri",
            "?versHistUri",
            "?revAuthor",
            "?revComment",
            "?revDate",
            "?headRevUri",
            "?revType",
            "?revTag",
            "?revSerial"
        });
        qb
                .where(subject, KM.version_history, "?versHistUri")
                .where("?versHistUri", KM.revision, "?revUri")
                .where("?versHistUri", KM.head_revision, "?headRevUri")
                ;

        if (!all && null != revision) {
            qb.where("?revUri", KM.revision_serial, revision.toLiteral(getModel()));
        }

        qb
                .where("?revUri", KM.revision_author, "?revAuthor")
                .where("?revUri", KM.revision_comment, "?revComment")
                .where("?revUri", KM.revision_date, "?revDate")
                .where("?revUri", KM.revision_type, "?revType")
                .where("?revUri", KM.revision_serial, "?revSerial")
                //.where("?revUri", KM.revision_tag, "?revTag")
                ;

        if (!all && null == revision) {
            qb.and("?revUri eq ?headRevUri");
        }

        qb
                .using("d", KM.getURI())
                .using("rdf", RDF.getURI())
                .using("rdfs", RDFS.getURI())
                .using("a", "http://protege.stanford.edu/system#")
                ;

        logger.debug("template query string set to:\n" + qb.toString());
        applyFilters(qb, "?revUri");
        return qb.toString();
    }

    /**
     * Return the single revision instance corresponding to the query request. (the head or a particular revision).
     */
    public synchronized Revis getRevision() {
        Collection c = exec();
        if (c.size() < 1) {
            return null;
        } else {
            return (Revis) c.iterator().next();
        }
    }

    /**
     * Returns a collection of Revis instances.
     */
    public synchronized Collection exec() {
        Query query = new Query(getQueryString());
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();
        Collection c = new ArrayList();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource revRes = (Resource) ((RDFNode) res.get("revUri")).as(Resource.class);
            String revUri = revRes.getURI();
            String revAuthor = ((Literal) ((RDFNode) res.get("revAuthor")).as(Literal.class)).getString();
            String revComment = ((Literal) ((RDFNode) res.get("revComment")).as(Literal.class)).getString();
            String versHistUri = ((Resource) ((RDFNode) res.get("versHistUri")).as(Resource.class)).getURI();
            String headRevUri = ((Resource) ((RDFNode) res.get("headRevUri")).as(Resource.class)).getURI();
            String revType = ((Literal) ((RDFNode) res.get("revType")).as(Literal.class)).getString();
            int revSerial = ((Literal) ((RDFNode) res.get("revSerial")).as(Literal.class)).getInt();
            Literal l = ((Literal) ((RDFNode) res.get("revDate")).as(Literal.class));
            XSDDateTime dt = (XSDDateTime) l.getValue();
            Calendar revDate = dt.asCalendar();
            Date d = revDate.getTime();
            String tag = null;
            if (getModel().contains(revRes, KM.revision_tag)) {
                tag = getModel().getProperty(revRes, KM.revision_tag).getString();
            }
            c.add(new RevisImpl(subject.getURI(), versHistUri, RevNum.forInt(revSerial), revUri, revAuthor, revComment,
                                d, DeltaType.forString(revType), tag, revUri.equals(headRevUri)));
        }
        return c;
    }

}

