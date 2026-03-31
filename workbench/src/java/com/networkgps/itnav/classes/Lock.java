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
 * Lock.java
 * Created on Sep 2, 2003
 * 
 * $Id: Lock.java 9711 2010-01-15 21:16:10Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;


/**
 * ActionBean to lock the version history of a Class
 * 
 * @author greg
 */
public class Lock extends Bean {
    // the log4j logging object
    static Logger logger = Logger.getLogger(Lock.class.getName());

    /**
     * Lock the specified class
     */
    public Object go() throws Exception {

        String project = getFrameworkProject();
        String resourceType = getResourceType();
        if (null == project || null == resourceType) {
            throw new ParameterException();
        }
        this.getClassEntity().setResourceType(resourceType);
        this.getClassEntity().setProject(project);
        logger.error("class name:" + resourceType + ", project:" + project + ", mapref:" + getMaprefUri());
        getClassEntity().setAuthor(getContext().getUserName());
        //TODO: check user access ...?
        if (com.networkgps.itnav.version.Access.isTypeVersionHistoryLocked(project, resourceType)) {
            logger.debug("Class already locked, not locking again:" + resourceType);
        } else {
            Access.lockCls(this);
        }

        ArrayList classes = new ArrayList();

        setHistoryLocked(true);

        getContext().refreshType();
        Bean clsForm = Access.getCls(this);

        ProcessResult result = new ProcessResultBase(this);
        result.setName("clsForm");
        result.setData(clsForm);
        result.setScope("request");
        classes.add(result);
        
        //get the VERSIONS for display.
        int numLast = 5;
        String maprefUri = getMaprefUri();
        List versions = com.networkgps.itnav.version.Access.getTypeVersionHistory(project, resourceType, numLast);
        ProcessResult vresult = new ProcessResultBase(versions);
        vresult.setName("VERSIONS");
        vresult.setScope("request");
        classes.add(vresult);
        
        
        // Package it for the web tier
        ProcessResult results = new ProcessResultBase(classes);
        results.setAggregate(true);
        return (Object) results;
    }

}
