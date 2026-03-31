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
 * RevisionItemStrategy.java
 * 
 * User: greg
 * Created: Jun 25, 2004 4:33:35 PM
 * $Id: RevisionItemStrategy.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.metadata;


import com.hp.hpl.jena.rdf.model.Resource;

import java.util.Collection;


/**
 * RevisionItemStrategy is an interface to allow Strategy classes to define how certain items in a Model should be
 * stored for each revision.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface RevisionItemStrategy {
    /**
     * Return a collection of Statements which should be stored for a particular revision of the given resource and the
     * given type of revision.
     *
     * @param resource The resource
     * @param type     the type of revision
     *
     * @return Collection of {@link com.hp.hpl.jena.rdf.model.Statement}
     */
    public Collection getStatements(Resource resource, DeltaType type);
}
