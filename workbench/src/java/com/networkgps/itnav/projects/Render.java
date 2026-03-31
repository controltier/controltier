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
// $Id: Render.java 7989 2008-03-26 23:30:52Z gschueler $
//
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import java.util.Map;
import java.util.ArrayList;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ChainedException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;
import org.apache.commons.scaffold.util.LabelValueBean;

import org.apache.struts.action.ActionErrors;

import org.opendepo.depo.DepoConstants;



/**
 * @author Alex Honor
 */

public class Render extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Render.class.getName());
    
    /**
     *  
     */
    public Object go() throws Exception {

       ActionErrors errors = new ActionErrors();

           // obtain parameters
        String name = getName();
        if ( null==name ) {
            throw new ParameterException("Project name not specified");
        }

	//update the context as necessary
        getContext().updateContext(name);

        Bean docbean = Access.deserializeProjectDoc(name);
        Integer nAutoDocs = new Integer( Access.countAutoDocs(name) );
        LabelValueBean autodocCountBean = new LabelValueBean("Transforms",
							     nAutoDocs.toString());

        ArrayList resultList = new ArrayList();
        saveResult("autodocCount", autodocCountBean, resultList);

        ProcessResult result = new ProcessResultBase(docbean);
        result.setName("projectForm");
        result.setData( docbean );
        result.setScope("request");
        resultList.add( result );

        ProcessResult bldNumLvb =
	    new ProcessResultBase(new LabelValueBean("Build",
						      DepoConstants.DEPO_BUILDNUMBER));
        bldNumLvb.setName("BUILD_NUMBER");
        bldNumLvb.setScope("session");
	resultList.add(bldNumLvb);

	ProcessResult bldVerLvb =
	    new ProcessResultBase(new LabelValueBean("Version",
						     DepoConstants.DEPO_VERSION));
	bldVerLvb.setName("BUILD_VERSION");
	bldVerLvb.setScope("session");
	resultList.add(bldVerLvb);

        ProcessResult results = new ProcessResultBase(resultList);
        results.setAggregate(true);

        return results;
    }     

    private void saveResult(String name, LabelValueBean bean, java.util.List classes) {
        ProcessResult result = new ProcessResultBase(bean);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.APPLICATION);
        classes.add(result);
    }
} 

