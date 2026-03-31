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
// $Id: EntityPropertyRegexQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Literal;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;


/**
 * Queries the map for entities which match a given string for a given property.
 * This query is slightly different than other queries in that it doesn't return
 * collections of full-blown Entity wrappers, it only returns the entity URIs
 * and optionally labels.  This is because it can apply to any entity which has
 * a version history.
 */
public class EntityPropertyRegexQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(EntityPropertyRegexQuery.class.getName());
    String auth;
    String propUri;
    
    /** Query the given model for entities which have an original author
     *matching the regular expression string.
     * @param map the ExtMap for the project
     * @param model the model to query
     * @param regexp the regular expression string (without any RDQL syntax
     * wrappings.  i.e. no "/" and "/i" prefix and suffix respectively.)
     */
    public EntityPropertyRegexQuery(ExtMap map, Model model, String propUri, String regexp) {
        super(map, model);
        this.auth=regexp;
        this.propUri = propUri;
    }


    public String getQueryString(){
        String escaped = auth.replaceAll("/", "\\\\/");
        QueryBuilder qb =
                QueryBuilder.newQuery()
                .select("?uri", "?literal", "?label")
                .where("?uri", RDFS.label, "?label")
                .where("?uri", propUri, "?literal")
                .and("?literal =~ /" + escaped +"/i")

                ;
        applyFilters(qb, "?uri");
        String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return qb.toString();
    }

    /** returns a Collection of URI Strings
     */
    public synchronized Collection exec() {
        return new ArrayList(execMap().keySet());
    }
    /** returns a Map of URI Strings to entity labels
     */
    public java.util.Map execMap(){
        HashMap m = new HashMap();
        QueryResults results = performQuery();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource instRes = (Resource) ((RDFNode) res.get("uri")).as(Resource.class);
            Literal label = (Literal) ((RDFNode) res.get("label")).as(Literal.class);

            //filter out the Reference and Command types, which are not valid type results.
            if(instRes.equals(Types.Reference) || instRes.equals(Types.Command)){
                continue;
            }
            // create a new cls instance
            logger.debug("found matching instance: " + instRes.toString());
            m.put(instRes.getURI(), label.toString());
        }

        return m;
    }
}

