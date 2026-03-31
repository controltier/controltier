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
 * PatternImportParameters.java
 * 
 * User: greg
 * Created: Mar 4, 2005 9:46:59 AM
 * $Id: ImportParameters.java 6113 2006-05-26 19:17:39Z gschueler $
 */
package org.opendepo.services.project;

/**
 * Basic import parameters.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6113 $
 */
public interface ImportParameters {
    /**
     * Project to import the pattern to.
     * @return
     */
    public String getProject();
    /**
     * Name of user doing the import.
     * @return
     */
    public String getAuthorName();
}
