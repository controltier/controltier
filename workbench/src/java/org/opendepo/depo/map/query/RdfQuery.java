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
// $Id: RdfQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;

import java.util.Collection;

import org.opendepo.depo.map.Map;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.DepoException;
import org.opendepo.utils.rdql.QueryBuilder;


/**
* Standard interface for querying the RDF layer
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 */

public interface RdfQuery {

    // Set the data source for the query
    void setMap(ExtMap map);
    
    // Get the map
    ExtMap getMap();
    
    // Get the queryString
    String getQueryString();

    // Set the queryString
    void setQueryString(String queryString);
    
    // execute the query and return a result object
    Collection exec() throws DepoException;

    /**
     * Add a filter to the query which will be appended to the normal query implementation.
     * @param filter
     */
    void addFilter(QueryFilter filter);

    /**
     * Add a collection of QueryFilter instances.
     * @param filters
     */
    void addFilters(Collection filters);

    /**
     * Apply any filters to the query, for the given search key.
     * @param builder
     * @param key
     */
    void applyFilters(QueryBuilder builder, String key);
}
