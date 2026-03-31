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
// $Id: XformAuthorQuery.java 8009 2008-03-31 21:19:40Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.services.metadata.DeltaType;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;


/**
 * Find transforms by a search on the Author
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8009 $
 */
public class XformAuthorQuery extends XformDetailQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(WorkbenchProjectsQuery.class.getName());

    private String authorName;


    /**
     * Create the query for any Transforms with original author matching authorName
     * @param knowledgeMap the ExtMap
     * @param model the transforms Model
     * @param authorName a regular expression for the author name.
     */
    public XformAuthorQuery(ExtMap knowledgeMap, Model model, String authorName) {
        super(knowledgeMap, model);
        this.authorName=authorName;
    }

    /**
     * Returns the XformDetailQuery, with an added regular expression match on the author field.
     * @return the QueryBuilder for this query
     */
    public QueryBuilder getQueryBuilder(){

        QueryBuilder qb = super.getQueryBuilder();
        String auth = authorName.replaceAll("/", "\\\\/");
        qb.and("?auth =~ /" + auth + "/i");

        return qb;
    }

    /**
     *
     * @throws UnsupportedOperationException
     */
    public EntityXform getXform(){
        //override and throw unsupported op for this query
        throw new UnsupportedOperationException();
    }
}

