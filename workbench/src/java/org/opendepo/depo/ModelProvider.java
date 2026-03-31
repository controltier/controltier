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
* ModelProvider.java
* 
* User: greg
* Created: Jun 7, 2007 12:59:59 PM
* $Id: ModelProvider.java 7270 2007-06-11 18:04:03Z gschueler $
*/
package org.opendepo.depo;

import com.hp.hpl.jena.rdf.model.Model;


/**
 * ModelProvider interface provides a Model on demand.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7270 $
 */
public interface ModelProvider {
    public Model getModel();
}
