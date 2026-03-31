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
 * Restriction.java
 * 
 * User: greg
 * Created: Jun 3, 2005 5:19:18 PM
 * $Id: Restriction.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import org.opendepo.utils.rdql.QueryBuilder;

import java.util.*;


/**
 * The Restriction interface has a single method to return a collection of query components that should be
 * added to the query, given the BuilderContext as input. 
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
interface Restriction extends Keyed{
    /**
     * Apply this restriction to the builder context, and return a collection of
     * query parts.  Query parts must come from the <b>*Part</b> methods of
     * {@link QueryBuilder}, such as {@link QueryBuilder#wherePart(String, String, String)}
     *
     * @param ctx the context information for applying the restriction to the query
     * @return Collection of query parts.
     */
    public Collection apply(BuilderContext ctx);
}
