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
* ReportQuery.java
* 
* User: greg
* Created: Mar 19, 2007 4:45:20 PM
* $Id: ReportQuery.java 6986 2007-03-23 22:19:26Z gschueler $
*/
package com.networkgps.itnav.report;

import org.opendepo.services.correlation.IndexService;
import org.opendepo.services.correlation.QueryParameters;
import org.opendepo.utils.Mapper;

import java.util.Collection;
import java.util.ArrayList;
import java.util.Iterator;


/**
 * ReportQuery queries the IndexService using the form input as query parameters
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6986 $
 */
public class ReportQuery extends Bean {

    /**
     * Execute process bean logic.  Subclasses should override this method.
     *
     * @return Process results
     *
     * @throws Exception
     */
    public Object go() throws  Exception {
        validProject();
        if (getCount() <= 0) {
            setCount(10);
        }
        if (getPage() < 0) {
            setPage(0);
        }
        Access a = new Access(getProject());
        Collection activity2 = IndexService.search((QueryParameters) this, (Mapper) null);
        Collection activity = Access.resultsMapper.apply(activity2);

        setProjectActivityAll(activity);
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

        a.determineLogResultsOrders(page);
        setProjectActivity(page);




        addToRequest("reportForm", this);

        Object projBean = com.networkgps.itnav.projects.Access.deserializeProjectDoc(getProject());
        addToRequest("projectForm", projBean);
        return null;
    }


}
