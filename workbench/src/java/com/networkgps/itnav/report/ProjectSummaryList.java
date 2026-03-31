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
 * ActivityReport.java
 * 
 * User: greg
 * Created: Jun 29, 2005 1:19:01 PM
 * $Id: ProjectSummaryList.java 6733 2006-12-06 19:28:39Z ahonor $
 */
package com.networkgps.itnav.report;


import org.opendepo.depo.DepoConstants;
import org.opendepo.services.correlation.IndexService;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * ProjectSummaryList bean fills the bean with activity report information and stores it as "reportForm".
 * It also includes "projectForm" bean for project information.  Limits the report to only 10 entries.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6733 $
 */
public class ProjectSummaryList extends Bean {


    public Object go() throws Exception {

        if (null != getProject() && !"".equals(getProject())) {
            if (getTimeRange() <= 0) {
                setTimeRange(7);
            }
            if (getCount() <= 0) {
                setCount(10);
            }
            if (getPage() < 0) {
                setPage(0);
            }
            getContext().updateContext(getProject());
            Access a = new Access(getProject());
            Collection data = IndexService.list(getProject(), null, null, getCount(), null);
            Collection activity = Access.resultsMapper.apply(data);
            a.determineLogResultsOrders(activity);
            int tot = (int) Math.floor(activity.size() / getCount());
            if (activity.size() % getCount() > 0) {
                tot++;
            }
            setTotalPages(tot);
            if (getPage() >= tot) {
                setPage(tot - 1);
            }
            ArrayList page = new ArrayList();
            Iterator it = activity.iterator();
            int i = 0;
            while (i < getPage() * getCount() && it.hasNext()) {
                it.next();
                i++;
            }
            for (; it.hasNext() && i < (getPage() + 1) * getCount(); i++) {
                page.add(it.next());
            }

            setProjectActivity(page);
            setProjectActivityAll(activity);


            addToRequest("reportForm", this);

            Object projBean = com.networkgps.itnav.projects.Access.deserializeProjectDoc(getProject());
            addToRequest("projectForm", projBean);
            addToApplication("APP_BUILDNUMBER", DepoConstants.DEPO_BUILDNUMBER);
            addToApplication("APP_VERSION", DepoConstants.DEPO_VERSION);
        }
        return null;
    }


}
