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
// $Id: DefaultRdfQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdql.Query;
import com.hp.hpl.jena.rdql.QueryEngine;
import com.hp.hpl.jena.rdql.QueryExecution;
import com.hp.hpl.jena.rdql.QueryResults;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.Collection;
import java.util.ArrayList;
import java.util.Iterator;


/**
 * Common query super class
 *
 * @author Alex Honor
 * @version $Version$
 */

public abstract class DefaultRdfQuery implements RdfQuery {
    private String queryString = null;
    // the only method needed from Map is its getModel() procedure
    private ExtMap map = null;
    private Model model = null;
    private ArrayList filters;

    /**
     * Create a new DefaultRdfQuery with a Map ref, and a specific Model to use.
     *
     * @param map   the ExtMap
     * @param model the model
     */
    public DefaultRdfQuery(final ExtMap map, final Model model) {
        setMap(map);
        setModel(model);
        filters = new ArrayList();
    }

    /**
     * Set the model to use
     *
     * @param model model to use
     */
    public void setModel(final Model model) {
        this.model = model;
    }

    /**
     * Return the model
     *
     * @return the model
     */
    public Model getModel() {
        return model;
    }

    /**
     * Set the ExtMap to use
     *
     * @param map the ExtMap
     */
    public void setMap(final ExtMap map) {
        this.map = map;
    }

    /**
     * Return the ExtMap to use
     *
     * @return the ExtMap to use
     */
    public ExtMap getMap() {
        return this.map;
    }

    /**
     * Return the RDQL query string.
     *
     * @return the RDQL query string
     */
    public String getQueryString() {
        return this.queryString;
    }

    /**
     * Set a stored queryString
     *
     * @param queryString query string to use
     */
    public void setQueryString(final String queryString) {
        this.queryString = queryString;
    }

    /**
     * Perform the query and return the QueryResults. Uses the string provided by getQueryString, and the model.
     *
     * @return QueryResults
     */
    protected QueryResults performQuery() {
        final String qstring = getQueryString();
        Logger.getLogger(this.getClass()).debug("template query string set to:\n" + qstring);
        final Query query = new Query(qstring);
        query.setSource(getModel());
        final QueryExecution qe = new QueryEngine(query);
        return qe.exec();
    }

    /**
     * Execute query and return the collection of {@link org.opendepo.depo.map.Instance} objects.
     *
     * @return collection of {@link org.opendepo.depo.map.Instance} objects
     *
     * @throws DepoException
     */
    public abstract Collection exec() throws DepoException;

    /**
     * Add a filter
     * @param filter
     */
    public void addFilter(QueryFilter filter) {
        if(null!=filter){
            filters.add(filter);
        }
    }

    /**
     * Add a collection of filters
     * @param filters
     */
    public void addFilters(Collection filters) {
        if(null!=filters && filters.size()>0){
            for (Iterator iterator = filters.iterator(); iterator.hasNext();) {
                Object o = iterator.next();
                if(o instanceof QueryFilter) {
                    addFilter((QueryFilter) o);
                }
            }
        }
    }

    public void applyFilters(QueryBuilder builder, String key) {
        if(null!=filters && filters.size()>0){
            for (Iterator iterator = filters.iterator(); iterator.hasNext();) {
                QueryFilter filter = (QueryFilter) iterator.next();
                filter.applyWhereClause(builder, key);
                filter.applyAndClause(builder, key);
            }
        }
    }
}
