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
 * $Id: Log4j.java 7796 2008-02-12 22:15:33Z ahonor $
 *
 */
package com.controltier.commander.tasks.log;

import org.apache.tools.ant.Task;
import org.apache.tools.ant.types.EnumeratedAttribute;

import org.apache.log4j.Logger;
import org.apache.log4j.MDC;

import com.controltier.ctl.CtlException;
import com.controltier.ctl.Constants;
import com.controltier.ctl.Constants;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.CtlException;


/**
 * Log4j colony task providing a client interface to the Log4J logging system.
 * @ant.task name="log"
 */
public class Log4j extends Task {

    private String message = "";

    public void addText(String message) {
        this.message = message;
    }

    protected String priority = Constants.MSG_INFO;

    public void setPrio(LogPrioLevel prio) {
        this.priority = prio.getValue();
    }

    // name corresponds directly to a ItNav command
    protected String name = null;

    public void setName(String cmd) {
        this.name = cmd;
    }

    protected String category = null;

    public void setCategory(String cat) {
        this.category = cat;
    }

    /**
     * Validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == category) {
            category = getProject().getProperty(Constants.MOD_CAT_NAME);
        }
        if (null == name) {
            setName(getProject().getName());
        }
        category = category + "." + name;
    }


    /**
     * let Ant process this task
     */
    public void execute() throws CtlException {
        validateAttributes();
        Logger logger = Logger.getLogger(category);
        String expandedText = getProject().replaceProperties(this.message);

        String ciid = getProject().getProperty(Constants.FWK_CMD_INV_ID);
        if (null != ciid) {
            MDC.put("ciid", ciid);
        }


        if (this.priority.equals(Constants.MSG_DEBUG)) {
            logger.debug(expandedText);
        } else if (this.priority.equals(Constants.MSG_INFO)) {
            logger.info(expandedText);
        } else if (this.priority.equals(Constants.MSG_WARN)) {
            logger.warn(expandedText);
        } else if (this.priority.equals(Constants.MSG_ERR)) {
            logger.error(expandedText);
        } else {
            logger.info(expandedText); //default to MSG_INFO
        }
    }


    /**
     * Enumerated attribute for the log priorty attribute
     */
    public static class LogPrioLevel extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{Constants.MSG_DEBUG,
                                Constants.MSG_INFO,
                                Constants.MSG_WARN,
                                Constants.MSG_ERR};
        }
    }
}
