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
* PakcagesForSite.java
* 
* User: greg
* Created: Feb 16, 2007 5:26:05 PM
* $Id: PackagesForSite.java 9659 2010-01-09 23:24:18Z ahonor $
*/
package com.networkgps.itnav.ops;

import org.apache.log4j.Logger;

import java.util.*;


/**
 * Retrieves package summary data for a particular instance of type Site.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9659 $
 */
public class PackagesForSite extends Bean{
    public static final Logger logger = Logger.getLogger(PackagesForSite.class);
    private String ukey;
    public Object go() throws Exception {
        validProject();
        validMaprefUri();
        logger.debug("maprefUri: " + getMaprefUri() + ", ukey: " + getUkey());

        //note: don't update the context
        Access access = new Access(getProject());

        //get Site instances
        com.networkgps.itnav.instances.Bean bean = new com.networkgps.itnav.instances.Bean();
        bean = com.networkgps.itnav.instances.Access.getInstance(getMaprefUri(), getProject(), bean, true);

        addToRequest("RESOURCE", bean);

        long start = System.currentTimeMillis();
        //perform query for Site summary information
        Map nodeRefMap = access.getSitePackageSummaryForInstance(bean);
        logger.debug("getSiteNodeSummaryForEntities: " + (System.currentTimeMillis() - start));
        addToRequest("SITE_SUMMARY", nodeRefMap);


        addToRequest("ukey", getUkey());

        return null;
    }


    public String getUkey() {
        return ukey;
    }

    public void setUkey(String ukey) {
        this.ukey = ukey;
    }
}
