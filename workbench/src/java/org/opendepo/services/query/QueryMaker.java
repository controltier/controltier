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
 * QueryBuilder.java
 * 
 * User: greg
 * Created: Jun 3, 2005 12:55:54 PM
 * $Id: QueryMaker.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import java.util.Collection;


/**
 * QueryBuilder creates a Query instance from a set of Restriction instances.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface QueryMaker {

    /**
     * Create a Query given a collection of Restriction instances.
     * @param col
     */
    Query forRestrictions(Collection col);
}
