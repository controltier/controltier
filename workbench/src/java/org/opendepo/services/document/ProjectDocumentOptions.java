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
* ProjectDocumentOptions.java
* 
* User: greg
* Created: Sep 21, 2009 11:30:33 AM
* $Id$
*/
package org.opendepo.services.document;

import org.opendepo.services.context.ContextView;

/**
 * ProjectDocumentOptions interface declares options to the Project Document generator. {@link org.opendepo.services.document.ProjectDocumentGenerator}.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface ProjectDocumentOptions extends ContextView {
    /**
     * Return true to include Node referrers for deployables
     * @return true to include Node referrer entries for deployable resources 
     */
    public boolean isIncludeDeploymentNodeReferrers();
}
