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
 * RevisionInstance.java
 * 
 * User: greg
 * Created: Feb 19, 2004 4:21:46 PM
 * $Id: InstanceRevision.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;

import com.hp.hpl.jena.rdf.model.Model;
/**
 * RevisionInstance represents some revision of an Instance
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface InstanceRevision extends InstanceDesc, ARevision {
    /**
     * Return a Model containing the statements for the revision instance.
     */
    public Model getRevisionModel();
}
