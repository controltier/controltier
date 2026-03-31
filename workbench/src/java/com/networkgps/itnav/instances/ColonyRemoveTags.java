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
 * ColonyAddTags.java
 * 
 * User: greg
 * Created: Apr 28, 2005 11:49:12 AM
 * $Id: ColonyRemoveTags.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;

import java.util.*;


/**
 * ColonyRemoveTags removes the selectedResourceTags and selectedReferrerTags from the given instance.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class ColonyRemoveTags extends Bean{
    /**
     * Execute process bean logic.  Subclasses should override this method.
     *
     * @return Process results
     *
     * @throws Exception
     */
    public Object go() throws Exception {
        validProject();
        if ((null == getMaprefUri() || "".equals(getMaprefUri()))) {
            if ((null == getResourceType() || "".equals(getResourceType())) && (null == getResourceName() || "".equals(
                getResourceName()))) {
                throw new ResourceException("resourceType and resourceName, or maprefUri are required.");
            }
        }
        Access.removeEntityTags(this);
        addColonyResponse(Boolean.TRUE, "Tags removed from object");
        return null;
    }
}
