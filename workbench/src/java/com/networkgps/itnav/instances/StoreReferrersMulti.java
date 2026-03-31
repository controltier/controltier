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
// $Id: StoreReferrersMulti.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * Stores the referrers for a set of resources.
 * The attribute "entitySelectedResources" contains all of the referrer mappings to store, in the form
 * "childUri^^parentUri".
 *
 */
public class StoreReferrersMulti extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(StoreReferrersMulti.class.getName());

    /**
     * Add or update an Instance
     */
    public Object go() throws Exception {
        validProject();
        if(null==getEntitySelectedResources()){
            throw new ResourceException("selected resources was empty");
        }
        Map entityMap = parseEntitySelectedResources();
        Access.storeReferrersMulti(getProject(),
                                   getContext().getUserName(),
                                   getResourceEntity().getComment(),
                                   entityMap);
        
        boolean isListing = false;
        Bean resultBean = new Bean();
        resultBean.setFrameworkProject(getFrameworkProject());
        getContext().updateContext(resultBean.getFrameworkProject());

        List resultAggregation = new ArrayList();

        // package it for the web tier
        addToRequest("instanceForm", resultBean);

        return dispatchResultOrNull();
    }

}

