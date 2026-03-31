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
 * RdfQuery.java
 * 
 * User: greg
 * Created: Jun 28, 2004 4:30:50 PM
 * $Id: RdfQuery.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.mbuilder.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdql.Query;
import com.hp.hpl.jena.rdql.QueryEngine;
import com.hp.hpl.jena.rdql.QueryExecution;
import com.hp.hpl.jena.rdql.QueryResults;
import org.apache.log4j.Logger;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.ModuleMapStrategy;

import java.util.Collection;


/**
 * RdfQuery is simple query base class.
 * 
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public abstract class RdfQuery {
    private String queryString = null;
    // the only method needed from Map is its getModel() procedure
    private ModuleMapStrategy moduleMapStrategy;
    private Model model = null;

    /**
     * Create a new DefaultRdfQuery with a Map ref
     */
    public RdfQuery(ModuleMapStrategy strat) {
        setModuleMapStrategy(strat);
    }

    /**
     * Create a new DefaultRdfQuery with a Map ref, and a specific Model to use.
     */
    public RdfQuery(ModuleMapStrategy strat, Model model) {
        setModuleMapStrategy(strat);
        setModel(model);
    }


    public void setModel(Model model) {
        this.model = model;
    }

    public Model getModel() {
        return model;
    }

    // Get the queryString
    public String getQueryString() {
        return this.queryString;
    }

    // Set the queryString
    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

    /**
     * Perform the query using the query string returned by {@link #getQueryString()} and return the results.
     *
     * @return the QueryResults
     */
    protected QueryResults performQuery() {
        String qstring = getQueryString();
        Logger.getLogger(this.getClass()).debug("template query string set to:\n" + qstring);
        Query query = new Query(qstring);
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        return qe.exec();
    }

    /**
     * execute the query and return a results collection
     */
    public abstract Collection exec() throws MbuilderException;

    public ModuleMapStrategy getModuleMapStrategy() {
        return moduleMapStrategy;
    }

    public void setModuleMapStrategy(ModuleMapStrategy moduleMapStrategy) {
        this.moduleMapStrategy = moduleMapStrategy;
    }
}
