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
// $Id: RegexPropertyValueQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.Query;
import com.hp.hpl.jena.rdql.QueryEngine;
import com.hp.hpl.jena.rdql.QueryExecution;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.EntityInstance;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.PropertyRef;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * Query the Map for any matching instances for specified pattern of property value
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class RegexPropertyValueQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(RegexPropertyValueQuery.class.getName());
    private String regexp;
    private String propertyUri;
    // Constructor
    public RegexPropertyValueQuery(ExtMap map, Model model, String regexp) {
        super(map, model);
        this.regexp = regexp;
    }

    // Constructor
    public RegexPropertyValueQuery(ExtMap map, Model model, PropertyRef property, String regexp) {
        super(map, model);
        this.regexp = regexp;
        this.propertyUri = property.getMaprefUri();
    }

    // Constructor
    public RegexPropertyValueQuery(ExtMap map, Model model, Property property, String regexp) {
        super(map, model);
        this.propertyUri = property.getURI();
        this.regexp = regexp;
    }

    // Query string constructor
    public String getQueryString() {
        String escaped = regexp.replaceAll("/", "\\\\/");
        QueryBuilder qb = 
                QueryBuilder.newQuery()
                .select("?instanceUri", "?literal", "?label");
        if(null == propertyUri){
            qb.where("?instanceUri", "?propUri", "?literal");
        }else{
            qb.where("?instanceUri", propertyUri, "?literal");
        }
        qb
            .where("?instanceUri", RDFS.label, "?label")
            .where("?instanceUri", RDF.type, "?type")
//            .where("?instanceUri", KM.version_history, "?vh")

            .and("?literal =~ /" + escaped + "/i")

            ;
        applyFilters(qb, "?instanceUri");
        String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }

    // returns a Collection of EntityCls objects 
    public synchronized Collection exec() {
        Collection instances = new ArrayList();

        Query query = new Query(getQueryString());
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource instRes = (Resource) ((RDFNode) res.get("instanceUri")).as(Resource.class);
            Literal label = (Literal) ((RDFNode) res.get("label")).as(Literal.class);
            // create a new cls instance
            logger.debug("found matching instance: " + instRes.toString());
            instances.add(new EntityInstance(getMap(), instRes.getURI(), label.toString()));
        }

        return new InstancesSortFilter(instances).getResults();

        //return instances;
    }
}

