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
 * $Id: SiteSummary.java 6875 2007-02-17 02:43:00Z gschueler $
 */
package com.networkgps.itnav.ops;



import org.apache.log4j.Logger;
import org.opendepo.utils.Mapper;

import java.util.Collection;
import java.util.HashMap;


/**
 * Retrieves summary data for a particular type. (Site)
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6875 $
 */
public class SiteSummary extends Bean{
    public static final Logger logger = Logger.getLogger(SiteSummary.class);
    public Object go() throws Exception {
        validProject();

        //note: don't update the context
        Access access = new Access(getProject());

        //get Site instances
        Collection instances = com.networkgps.itnav.instances.Access.getInstances("Site", getProject(), true);
        com.networkgps.itnav.instances.Access.prepReferrersForEntities(getProject(), instances);
        addToRequest("RESOURCES", instances);


        com.networkgps.itnav.report.Access a = new com.networkgps.itnav.report.Access(getProject());
        HashMap logsMap = a.getSummaryLogsMap(Mapper.beanMap("maprefUri", instances), 5);
        Bean bean = new Bean();
        bean.setSummaryLogsMap(logsMap);

        addToRequest("opsForm", bean);



        return null;
    }


}
