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
// $Id: EntityAuthorRegexQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.Collection;
import java.util.HashSet;


/**
 * Queries the map for entities which match a given author string.
 * This query is slightly different than other queries in that it doesn't return
 * collections of full-blown Entity wrappers, it only returns the entity URIs
 * and optionally labels.  This is because it can apply to any entity which has
 * a version history.
 */
public class EntityAuthorRegexQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(EntityAuthorRegexQuery.class.getName());
    String auth;
    
    /** Query the given model for entities which have an original author
     *matching the regular expression string.
     * @param map the ExtMap for the project
     * @param model the model to query
     * @param regexp the regular expression string (without any RDQL syntax
     * wrappings.  i.e. no "/" and "/i" prefix and suffix respectively.)
     */
    public EntityAuthorRegexQuery(ExtMap map, Model model, String regexp) {
        super(map, model);
        this.auth=regexp;
    }


    public String getQueryString(){
        String escaped = auth.replaceAll("/", "\\\\/");
        QueryBuilder qb =
                QueryBuilder.newQuery()
                .select("?uri", "?auth")
//                .where("?uri", RDF.type, "?type")
                .where("?uri", KM.version_history, "?vh")
                .where("?vh", KM.head_revision, "?hrev")
                .where("?hrev", KM.revision_author, "?auth")
//                .where("?uri", RDFS.label, "?label")
                .and("?auth =~ /" + escaped +"/i")

                ;
        applyFilters(qb, "?uri");
        String templateQueryString = qb.toString();
        logger.debug("template query string set to:\n" + templateQueryString);
        return qb.toString();
    }

    /** returns a Collection of URI Strings
     */
    public synchronized Collection exec() {
        HashSet m = new HashSet();
        QueryResults results = performQuery();
        while (results.hasNext()) {
            ResultBinding res = (ResultBinding) results.next();
            Resource instRes = (Resource) ((RDFNode) res.get("uri")).as(Resource.class);
            // create a new cls instance
            logger.debug("found matching instance: " + instRes.toString());
            m.add(instRes.getURI());
        }

        return m;
    }
}

