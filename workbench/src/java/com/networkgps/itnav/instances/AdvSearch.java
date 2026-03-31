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
 * TargetSearch.java
 * 
 * User: greg
 * Created: Aug 23, 2004 6:01:39 PM
 * $Id: AdvSearch.java 7989 2008-03-26 23:30:52Z gschueler $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.Map;


/**
 * TargetSearch is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class AdvSearch extends SearchBean {
    public static Logger logger = Logger.getLogger(AdvSearch.class);

    public Object go() throws Exception {
        validProject();
        if (null != getTargetType() && ("".equals(getTargetType().trim())
                                        || "*".equals(getTargetType()))) {
            setTargetType(null);
        }
        if (null != getReplacementResources() && "".equals(getReplacementResources())) {
            setReplacementResources(null);
        }
        validQueryInput();

        //Access a = new Access(getD());
        Map results = Search.targetSearch(this);

        logger.debug("SEARCH_RESULT has " + results.size() + " results");

        addToRequest("SEARCH_RESULT", results);
        if (results.size() == 0) {
            addToRequest("NONE_FOUND", "No matches found for these parameters");
            addToRequest("searchType", "advsearch");
            ProcessResult p = new ProcessResultBase();
            p.setDispatch("emptyResult");
            p.setScope("request");
            return p;
        } else {
            addToRequest("searchType", "srchresult");
            addToRequest("searchForm", this);
        }

        return null;
    }
}
