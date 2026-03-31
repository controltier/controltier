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
 * NodesSummary.java
 * 
 * User: greg
 * Created: Oct 7, 2005 6:05:44 PM
 * $Id: ProcessManager.java 8204 2008-06-04 00:02:43Z gschueler $
 */
package com.networkgps.itnav.ops;


/**
 * Retrieves summary data for a particular type. (Node)
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8204 $
 */
public class ProcessManager extends Bean{
    public Object go() throws Exception {
        validProject();
        Access a = new Access(getProject());

        if(null == getSummaryMode()) {
            setSummaryMode("list");
        }
        if("summary".equals(getSummaryMode())){
            setSummaryMode("summary");
            a.getSummaryDataForType(this,"Updater");
        }else if("list".equals(getSummaryMode())){
            a.getUpdatersSummary(this);
        }
        addToRequest("opsForm", this);
        return null;
    }
}