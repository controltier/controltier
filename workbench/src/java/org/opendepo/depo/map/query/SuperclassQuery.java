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
// $Id: SuperclassQuery.java 9673 2010-01-10 18:09:08Z ahonor $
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
 * Query the Map to find the parent class of the specified class
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class SuperclassQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(SuperclassQuery.class.getName());

    private ClsMapRef cls = null;
    private String classUri;

    // Constructor, map and rootCls
    public SuperclassQuery(ExtMap map, Model model, ClsMapRef cls) {
        super(map, model);

        // get query string based on MaprefUri of rootCls
        classUri = cls.getMaprefUri();
    }

    // Query string constructor based on uri of a class
    public String getQueryString() {
        QueryBuilder qb = QueryBuilder.newQuery()

            .select("?classUri", "?label")

            .where(classUri, RDFS.subClassOf, "?classUri")
            .where("?classUri", RDFS.label, "?label");
        applyFilters(qb, "?classUri");
        String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    // return the parent class
    public synchronized Collection exec() {
        Collection superclass = new ArrayList();
        Query query = new Query(getQueryString());
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();

        EntityCls resourceType = null;
        if(results.hasNext()){
            ResultBinding res = (ResultBinding) results.next();
            Resource classUri = (Resource) res.get("classUri");
            Literal className = (Literal) res.get("label");
            resourceType = new EntityCls(getMap(), className.toString(), classUri.toString());
            superclass.add(resourceType);
        }
        return superclass;
    }

}

