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
 * Change.java
 * 
 * User: greg
 * Created: Sep 9, 2004 12:08:06 PM
 * $Id: Change.java 8007 2008-03-29 01:06:19Z gschueler $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;


/**
 * Change is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8007 $
 */
public class Change extends SearchBean {
    public Object go() throws Exception {
        validProject();
        validTargetUri();
        validReplacementResources();

        boolean result = Search.performChanges(this, getContext().getUserName());
        addToRequest("changeResult", Boolean.valueOf(result));
        if (!result) {
            addErrorToRequest("Not all changes were performed as requested.");
            ProcessResult res = new ProcessResultBase();
            res.setDispatch("failure");
            res.setScope("request");
            res.setAggregate(false);
            return res;
        }
        return null;
    }
}
