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

package com.networkgps.itnav.instances;


import com.networkgps.itnav.context.Context;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;


/**
 * FindByContext.java Find instances by session context
 * <p/>
 * Created: Wed Oct 29 09:40:33 2003
 *
 * @author <a href="mailto:alexh@hoho-Ti.local">Alex Honor</a>
 * @version 1.0
 */
public class FindByContext extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(FindByContext.class.getName());

    /**
     *
     */
    public Object go() throws Exception {

        // obtain parameters
        Context ctx = getContext();
        if (!ctx.isProjectContext()) {
            throw new ParameterException("Project not set in context");
        }
        String project = ctx.getProject();

        ArrayList instances = new ArrayList();

        if (!ctx.isTypeContext()) {
            // list all instances in project
            saveResult("INSTANCES", getAllInstances(project), instances);
        } else if (ctx.isTypeContext()) {
            // list all instances for class
            String resourceType = ctx.getClassName();
            saveResult("INSTANCES", getInstances(resourceType, project),
                       instances);
        }


        addToRequest("searchType", "srchresult");

        ProcessResult results = new ProcessResultBase(instances);
        results.setAggregate(true);
        return (Object) results;

    } // execute


    private void saveResult(String name, java.util.List items,
                            java.util.List classes) {
        ProcessResult result = new ProcessResultBase(items);
        logger.debug("adding " + name + " to result");
        result.setName(name);
        result.setScope("request");
        classes.add(result);
    } // saveResult

    private java.util.List getAllInstances(String project) throws ResourceException {
        Collection found = Access.list(project);
        return new ArrayList(found);
    } // getAllInstances


    private java.util.List getInstances(String resourceType,
                                        String project)
        throws ResourceException {
        Collection found = Access.getInstances(resourceType, project);
        return new ArrayList(found);
    } // getInstances

} // FindByContext
