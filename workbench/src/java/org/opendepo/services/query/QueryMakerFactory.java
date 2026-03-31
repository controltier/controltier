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
 * QueryMakerFactory.java
 * 
 * User: greg
 * Created: Jun 6, 2005 12:27:56 PM
 * $Id: QueryMakerFactory.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.Resource;


/**
 * QueryMakerFactory creates a QueryMaker instance.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface QueryMakerFactory {
    /** produce a QueryMaker instance which searches for instances of a default type */
    public QueryMaker instance();

    /** produce a QueryMaker which searches for instances of a specific type */
    public QueryMaker instance(Resource queryType);
}
