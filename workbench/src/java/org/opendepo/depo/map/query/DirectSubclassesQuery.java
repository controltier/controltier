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
// $Id: DirectSubclassesQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.Query;
import com.hp.hpl.jena.rdql.QueryEngine;
import com.hp.hpl.jena.rdql.QueryExecution;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.EntityCls;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * Query the Map for any direct child classes of specified class
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class DirectSubclassesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(DirectSubclassesQuery.class.getName());

    // Class object we'll use to use as point of reference for query
    private ClsMapRef cls = null;
    private String classUri;

    // Constructor
    public DirectSubclassesQuery(ExtMap map, Model model, ClsMapRef cls) {
        super(map, model);
        this.cls = cls;
        classUri = cls.getMaprefUri();
    }

    // Query string constructor
    public String getQueryString() {
        QueryBuilder qb = QueryBuilder.newQuery()
            .select("?classUri", "?label", "?comment")

            .where("?classUri", RDF.type, RDFS.Class)
            .where("?classUri", RDFS.label, "?label")
            .where("?classUri", RDFS.subClassOf, QueryBuilder.uri(classUri))
            .where("?classUri", RDFS.comment, "?comment");
        applyFilters(qb, "?classUri");
        String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    /**
     * returns a Collection of ClsMapRef instances
     *
     * @return
     */
    public synchronized Collection exec() {
        Collection subclasses = new ArrayList();
        String classUri = this.cls.getMaprefUri();

        Query query = new Query(getQueryString());
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();
        while(results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource classRes = (Resource) res.get("classUri");
            Literal label = (Literal) res.get("label");
            Literal comment = (Literal) res.get("comment");
            // create a new cls instance
            //subclasses.add( Utility.clsMapRef(label.toString(), classRes.getURI()));
            EntityCls ecls = new EntityCls(getMap(), label.toString(), classRes.getURI());
            ecls.setComment(comment.getString());
            ecls.setSuperclassName(this.cls.getName());
            subclasses.add(ecls);
            logger.debug("adding found subclass: " + label.toString());
        }
        return InstancesSortFilter.sort(subclasses, new ClsRefComparator());

        //return subclasses;
    }
}

