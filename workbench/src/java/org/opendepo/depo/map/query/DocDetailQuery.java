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
// $Id: DocDetailQuery.java 7989 2008-03-26 23:30:52Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.DocRef;
import org.opendepo.depo.map.EntityDoc;
import org.opendepo.depo.map.RevNum;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;


/**
 * Find a particular revision of a resource
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 7989 $
 */
public class DocDetailQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(WorkbenchProjectsQuery.class.getName());

    private DocRef thedoc;

    /**
     * Create the query for the HEAD revision.
     *
     * @param model the model to query
     * @param subj  the resource to look for the revision of
     */
    public DocDetailQuery(Model model, DocRef thedoc) {
        super(null, model);
        this.thedoc = thedoc;
    }


    // Query string constructor
    public QueryBuilder getQueryBuilder() {
        QueryBuilder qb = new QueryBuilder();
        qb.select(new String[]{
            "?doc",
//            "?vh",
//            "?rev",
//            "?ser",
            "?size",
            "?content",
            "?created",
            "?modified"

        });
        qb
                .where("?doc", RDF.type, KM.Document)
//                .where("?doc", KM.version_history, "?vh")
//                .where("?vh", RDF.type, KM.Document_Version_History)
//                .where("?vh", KM.head_revision, "?rev")
//                .where("?rev", KM.revision_serial, "?ser")
                .where("?doc", KM.document_file_name, Utility.fullpathFromDoc(thedoc))
                .where("?doc", KM.document_file_size, "?size")
                .where("?doc", KM.document_file_contents, "?content")
                .where("?doc", KM.document_file_created, "?created")
                .where("?doc", KM.document_file_last_modified, "?modified")
                ;


        return qb;
    }
    
    public String getQueryString() {
        return getQueryBuilder().toString();
    }

    /**
     * Returns a collection of Revis instances.
     */
    public synchronized Collection exec() {
        QueryResults results = performQuery();
        Collection c = new ArrayList();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            int size = ((Literal)((RDFNode)res.get("size")).as(Literal.class)).getInt();
            String contents = ((Literal) ((RDFNode) res.get("content")).as(Literal.class)).getString();
            Date modified = ((XSDDateTime) ((Literal) ((RDFNode) res.get("modified")).as(Literal.class)).getValue()).asCalendar().getTime();
            Date created= ((XSDDateTime) ((Literal) ((RDFNode) res.get("created")).as(Literal.class)).getValue()).asCalendar().getTime();
            Resource dres = (Resource) ((RDFNode) res.get("doc")).as(Resource.class);
//            int revnum = ((Literal) ((RDFNode) res.get("ser")).as(Literal.class)).getInt();

            EntityDoc doc = new EntityDoc(contents, size, thedoc.getName(), thedoc.getPath(), modified, created, dres);
            doc.setRevisionNum(RevNum.forInt(1));

            c.add(doc);
        }
        return c;
    }

    public synchronized EntityDoc getEntityDoc(){
        Collection c = exec();
        if (null == c || c.isEmpty()) {
            return null;

        } else if (c.size() > 1) {
            logger.warn("More than one document found for filename: " + thedoc.getName());
        }
        return (EntityDoc)c.iterator().next();
    }

}

