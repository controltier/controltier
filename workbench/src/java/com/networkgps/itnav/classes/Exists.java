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
// $Id: Exists.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.classes;

import org.apache.log4j.Logger;

import java.util.Map;
import java.util.Vector;
import java.util.List;
import java.util.ArrayList;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ChainedException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;

import org.apache.struts.action.ActionErrors;



import org.opendepo.depo.DepoConstants;

/**
 * Colony action bean for determining existance of a specific class.
 * @author Greg Schueler
 */

public class Exists extends Bean {



    // the log4j logging object
    static Logger logger = Logger.getLogger(Exists.class.getName());
    
    public Object go() throws Exception {

        String resourceType = getResourceType();
        String project = getFrameworkProject();

        if ( null==project || null==resourceType) {
            throw new ParameterException("project and resourceType params incomplete");
        }
        
        List resultAggregation = new ArrayList();
        if(Access.existsCls(this)){
            addColonyResponse(Boolean.TRUE,resultAggregation);
        }else{
            addColonyResponse(Boolean.FALSE,"Class not found",resultAggregation);
        }
        ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return (Object) results;
        
    }
    
} 

