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
 * ListProjects.java
 * 
 * User: greg
 * Created: Aug 4, 2005 6:32:24 PM
 * $Id: ListProjects.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.utils;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.Wrapper;

import java.util.*;

import com.controltier.ctl.CtlException;
import org.apache.log4j.Logger;


/**
 * ListProjects gets the list of Projects available from Workbench.
 * Attributes: resultproperty=name of the ant property that will contain the list string.
 * separator=string used to separate components of the list (default is ",").
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 * @ant.task name="list-projects"
 */
public class ListProjects extends CommanderTaskBase{

    private static final String ITNAV_ACTION_PATH = "/menu/Welcome.do";
    public static final Logger logger = Logger.getLogger(ListProjects.class);

    private String separator = ",";

    protected void validateAttributes() throws CtlException {
        setFrameworkProject("");
        setComment("");
        super.validateAttributes();
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, null);
        if (null != getResponseMessage()) {
            logger.info("Response: " + getResponseMessage());
        }
        if (null == result) {
            throw new CtlException("Server response was empty");
        } else if (result instanceof Wrapper) {
            setResponse(RESULT_SUCCESS_CODE);
            logger.info("Result: " + result);
            if (null==((Wrapper)result).getListValue()) {
                throw new CtlException("Response was unexpected data type: " + result);
            }
            List projects =  ((Wrapper) result).getListValue();
            logger.info("projects list is size :" + projects.size() + ", " + projects);
            if (null != getResultproperty()) {
                StringBuffer sb = new StringBuffer();
                for (Iterator i = projects.iterator(); i.hasNext();) {
                    String o = (String) i.next();
                    if(sb.length()>0){
                        sb.append(separator);
                    }
                    sb.append(o);

                }
                getProject().setProperty(getResultproperty(), sb.toString());
            }
        } else {
            throw new CtlException("Server response was unexpected type: " + result);
        }
    }

    public String getSeparator() {
        return separator;
    }

    public void setSeparator(String separator) {
        this.separator = separator;
    }
}
