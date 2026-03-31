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
 * NodeCreateInput.java
 * 
 * User: greg
 * Created: Oct 13, 2005 1:08:08 PM
 * $Id: ResAddInput.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.ops;


/**
 * NodeAddInput retrieves the list of all nodes and fills the info for the selectedMaprefUris.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class ResAddInput extends Bean{
    public Object go() throws Exception {
        validProject();
        validSelectedMaprefUris();

        Access a = new Access(getProject());
        a.fillObjectList(this,getResourceType());
        a.fillSelectedMaprefUris(this);

        addToRequest("opsForm", this);
        if(null!=getDispatchForward()){
            addToRequest("MULTI_ADD_DISPATCH", getDispatchForward());
        }
        return null;
    }
}