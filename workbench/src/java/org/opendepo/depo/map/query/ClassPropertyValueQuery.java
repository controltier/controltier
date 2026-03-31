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
// $Id: RegexClassPropertyValueQuery.java 7430 2007-08-22 18:34:24Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Property;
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
import org.opendepo.depo.map.EntityInstance;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.PropertyRef;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * Query the Map for any direct instances of specified class, using exact property value
 *
 * @author Alex Honor
 * @version $Version$
 */

public class ClassPropertyValueQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(ClassPropertyValueQuery.class.getName());
    private ClsMapRef cls;
    private String propUri;
    private String value;
    private Collection clses;

    /**
     * Create new query
     *
     * @param map      project map
     * @param model    project model
     * @param cls      ref to cls
     * @param property ref to property
     * @param value    value to query for
     */
    public ClassPropertyValueQuery(final ExtMap map,
                                   final Model model,
                                   final ClsMapRef cls,
                                   final PropertyRef property,
                                   final String value) {
        super(map, model);
        this.cls = cls;
        this.propUri = property.getMaprefUri();
    }


    /**
     * Create new query, looking for any instances of any of the types specifed by the clses parameter.
     *
     * @param map      project map
     * @param model    project model
     * @param clses    collection of {@link org.opendepo.depo.map.ClsMapRef} instances
     * @param property ref to property
     * @param value    value to query for
     */
    public ClassPropertyValueQuery(final ExtMap map,
                                   final Model model,
                                   final Collection clses,
                                   final Property property,
                                   final String value) {
        super(map, model);
        this.clses = clses;
        this.propUri=property.getURI();
        this.value = value;
    }

    /**
     * Create new query
     *
     * @param map      project map
     * @param model    project model
     * @param cls      ref to cls
     * @param property ref to property
     * @param value    value to query for
     */
    public ClassPropertyValueQuery(final ExtMap map,
                                   final Model model,
                                   final ClsMapRef cls,
                                   final Property property,
                                   final String value) {
        super(map, model);
        this.cls = cls;
        this.propUri = property.getURI();
        this.value = value;
    }

    /**
     * Add the clause to the query for selecting for a certain value.  This is overridden by subtypes {@link
     * org.opendepo.depo.map.query.RegexClassPropertyValueQuery}
     *
     * @param qb      QueryBuilder object
     * @param name    subject name for query clause
     * @param propUri URI of property
     * @param value   value to look for
     */
    protected void addPropertyValueClause(final QueryBuilder qb,
                                          final String name,
                                          final String propUri,
                                          final String value) {
        final String escaped = value.replaceAll("\"", "\\\\\"");
        qb.where(name, propUri, "?literal");
        qb.and("?literal eq \"" + escaped + "\"");
    }


    /**
     * Generate query string, using a collection of types
     *
     * @param clses   collection of {@link org.opendepo.depo.map.ClsMapRef} instances to search for
     * @param propUri URI of property to search for
     * @param value   value to search for
     *
     * @return RDQL query string
     */
    public String getQueryString() {
        final QueryBuilder qb = QueryBuilder.newQuery();
        if (null != clses) {
            qb.select("?instanceUri", "?literal", "?label")
            .where("?instanceUri", RDF.type, "?type")
            .where("?instanceUri", RDFS.label, "?label");

            addPropertyValueClause(qb, "?instanceUri", propUri, value);

            final StringBuffer sb = new StringBuffer();
            for (Iterator i = clses.iterator(); i.hasNext();) {
                final ClsMapRef clsMapRef = (ClsMapRef) i.next();
                if (sb.length() > 0) {
                    sb.append("\n|| ");
                }
                sb.append("?type eq <").append(clsMapRef.getMaprefUri()).append(">");
            }
            qb.and(sb.toString());

        } else if (null != cls) {
            qb.select("?instanceUri", "?literal", "?label")
                .where("?instanceUri", RDF.type, QueryBuilder.uri(cls.getMaprefUri()))
                .where("?instanceUri", RDFS.label, "?label");

            addPropertyValueClause(qb, "?instanceUri", propUri, value);
        }
        applyFilters(qb, "?instanceUri");
        final String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return templateQueryString;
    }


    /**
     * Execute query and return the collection of {@link org.opendepo.depo.map.Instance} objects.
     *
     * @return collection of {@link org.opendepo.depo.map.Instance} objects
     */
    public synchronized Collection exec() {
        final Collection instances = new ArrayList();

        final Query query = new Query(getQueryString());
        query.setSource(getModel());
        final QueryExecution qe = new QueryEngine(query);
        final QueryResults results = qe.exec();
        while (results.hasNext()) {
            final ResultBinding res = (ResultBinding) results.next();
            final Resource instRes = (Resource) res.get("instanceUri");
            final Literal literal = (Literal) res.get("literal");
            final Literal label = (Literal) res.get("label");
            // create a new cls instance
            logger.warn("result: " + instRes + ", " + literal + ", " + label);
            logger.debug("found matching instance: " + literal.toString());
            instances.add(new EntityInstance(getMap(), instRes.toString(), label.toString()));
        }

        return new InstancesSortFilter(instances).getResults();
    }
}