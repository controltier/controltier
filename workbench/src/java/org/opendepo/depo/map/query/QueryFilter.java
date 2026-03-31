/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* QueryFilter.java
* 
* User: greg
* Created: May 30, 2008 9:35:19 PM
* $Id$
*/
package org.opendepo.depo.map.query;

import org.opendepo.utils.rdql.QueryBuilder;


/**
 * QueryFilter is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface QueryFilter {
    
    /**
     * Add the appropriate WHERE clause to the query
     * @param qb
     * @param key
     */
    public void applyWhereClause(QueryBuilder qb, String key);

    /**
     * Add the appropriate AND clause to the query
     * @param qb
     * @param key
     */
    public void applyAndClause(QueryBuilder qb, String key);
}
