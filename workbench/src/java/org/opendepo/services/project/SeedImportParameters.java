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
* SeedImportParameters.java
* 
* User: greg
* Created: Dec 11, 2007 1:04:19 PM
* $Id$
*/
package org.opendepo.services.project;

/**
 * SeedImportParameters extends ImportParameters to add additional options for Seed import
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface SeedImportParameters extends ImportParameters{
    /**
     * If true, restage all submodules of the imported modules in the seed.  If false restage only the imported modules.
     * @return
     */
    public boolean isRestageAllSubmodules();
}
