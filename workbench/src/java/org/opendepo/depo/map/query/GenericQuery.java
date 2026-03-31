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
 * GenericQuery.java
 * 
 * User: greg
 * Created: Aug 23, 2004 4:20:24 PM
 * $Id: GenericQuery.java 8167 2008-06-03 16:33:07Z gschueler $
 */
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdql.QueryResults;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.Collection;


/**
 * GenericQuery executes a query stored in a QueryBuilder instance, and uses the ResultInterpreter of the QueryBuilder
 * to interpret the results
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8167 $
 */
public class GenericQuery extends DefaultRdfQuery {
    private QueryBuilder query;

    public GenericQuery(ExtMap knowledgeMap, Model model, QueryBuilder query) {
        super(knowledgeMap, model);
        this.query = query;
    }

    // Get the queryString
    public String getQueryString() {
        applyFilters(query, "?instanceUri");
        return query.toString();
    }

    // execute the query and return a result object
    public Collection exec() throws DepoException {

        QueryResults results = performQuery();
        return query.getInterpreter().interpretResults(results);

    }
}
