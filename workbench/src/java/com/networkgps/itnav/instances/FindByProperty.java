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

//
// $Id: FindByProperty.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;
import org.apache.log4j.Logger;

import java.util.Collection;


/**
 * Find a Instance by a property
 *
 * @author Alex Honor
 */
public class FindByProperty extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(FindByProperty.class.getName());

    /**
     * Find a Instance by one of its properties
     */
    public Object go() throws Exception {

        // obtain parameters
        String project = getFrameworkProject();
        String keywordName = getKeywordName();
        String keywordValue = getKeywordValue();

        if (null == project) {
            throw new ParameterException("Project name not specified");
        }
        if (null == keywordName) {
            throw new ParameterException("Find keywordName not specified");
        }
        if (null == keywordValue) {
            throw new ParameterException("Find keywordValue not specified");
        }

        addToRequest("searchType", "srchresult");

        Collection found = Access.findByProperty(this);
        ResultList list = new ResultListBase(found);
        ProcessResult result = new ProcessResultBase(list);
        result.setName("INSTANCES");
        result.setScope("request");
        result.setSingleForm(false);
        return result;
    }
}

