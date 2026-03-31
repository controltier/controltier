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
 * $Id: ServiceManager.java 8177 2008-06-03 17:05:18Z gschueler $
 */
package com.networkgps.itnav.ops;

import org.opendepo.utils.Mapper;
import org.apache.log4j.Logger;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;

import java.util.Collection;
import java.util.HashMap;

import com.networkgps.itnav.ops.Bean;
import com.networkgps.itnav.ops.ServiceSummary;


/**
 * Retrieves summary data for a particular type. (Service)
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8177 $
 */
public class ServiceManager extends Bean{
    public static final Logger logger = Logger.getLogger(ServiceSummary.class);
    public Object go() throws Exception {
        validProject();
        Access a = new Access(getProject());

        if (null == getSummaryMode()) {

        } else if ("summary".equals(getSummaryMode())) {
            a.getSummaryDataForType(this, "Service");
        } else if ("sitesummary".equals(getSummaryMode())) {
            a.getSummaryDataForType(this, "Site");
        } else if ("sitelist".equals(getSummaryMode())) {
            a.getSitesSummary(this);
        } else if ("list".equals(getSummaryMode())) {
            a.getServicesSummary(this);
        }
        addToRequest("opsForm", this);

        return null;
    }
}