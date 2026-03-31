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
 * Report.java
 * 
 * User: greg
 * Created: Jun 28, 2005 3:38:38 PM
 * $Id: Report.java 9980 2010-05-14 01:39:54Z gschueler $
 */
package com.controltier.commander.tasks.log;


import com.controltier.shared.reports.Constants;
import com.controltier.shared.reports.ReportAgent;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.Task;
import org.apache.tools.ant.types.EnumeratedAttribute;


/**
 * Report is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9980 $
 * @ant.task name="report"
 */
public class Report extends Task {

    /**
     * constant defining regex pattern for unexpanded properties. ".*\\$\\{.*\\}.*"
     */
    protected static final String MALFORMED_REGEX = ".*\\$\\{.*\\}.*";
    
    private boolean success;
    private String message;
    private String maprefuri;
    private String projectname;
    private String author;
    private String resourcename;
    private String resourcetype;
    private String command;
    private String reportId;
    private String module;
    private boolean echo = true;
    private boolean ignoremalformed = true;
    private int echoLevel = Project.MSG_WARN;

    public Report() {
        super();
        setSuccess(true);
    }


    public void reconfigure() {
        super.reconfigure();
        setSuccess(true);
        message=null;
        setMaprefuri(null);
        setProjectname(null);
        setAuthor(null);
        setResourcename(null);
        setResourcetype(null);
        setCommand(null);
        setReportId(null);
        setModule(null);
    }

    public void addText(String text) {
        if (null == message) {
            message = "";
        }
        message += text;
    }

    public void execute() throws BuildException {
        final String expandedMsg =  getProject().replaceProperties(message);
        nullifyMalformed();
        if (!isResolveableContext()) {
            throw new BuildException("insufficent context info. " +
                    "ensure resourcename/resourcetype or module is set");
        }
        ReportAgent.logCommandInfo(getMaprefuri(),
                getProjectname(),
                getAuthor(),
                getResourcename(),
                getResourcetype(),
                getCommand(),
                getModule(),
                "Command Execution",
                isSuccess() ? Constants.ActionType.SUCCEED : Constants.ActionType.FAIL,
                getNodename(),
                getReportId(), 
                expandedMsg);
        log("ReportAgent.logCommandInfo logged message: " + expandedMsg, Project.MSG_VERBOSE);
        if (echo) {
            echoMessage(expandedMsg);
        }
    }

    private boolean isResolveableContext() {
        return ((null != getResourcename() && null != getResourcetype()) || null != getModule());
    }
    
    /**
     * Checks resourcename, resourcetype and maprefuri to see
     * if they contain unresolved properties (ie, those with ${.*})
     * and if so reset them to null.
     */
    private void nullifyMalformed() {
        if (null != getResourcename() && isMalformed(getResourcename())) {
            setResourcename(null);
        }
        if (null != getResourcetype() && isMalformed(getResourcetype())) {
            setResourcetype(null);
        }
        if (null != getMaprefuri() && isMalformed(getMaprefuri())) {
            setMaprefuri(null);
        }
        if (null != getModule() && isMalformed(getModule())) {
            setModule(null);
        }
    }

    /**
     * Checks if specified string contains unexpanded property name(s)
     *
     * @param input String value
     * @return true if string contains ${.*} chars
     */
    protected boolean isMalformed(final String input) {
        return input.matches(MALFORMED_REGEX);
    }

    private void echoMessage(String message) {
        log(message, echoLevel);
    }

    public String getMaprefuri() {
        return maprefuri;
    }

    public void setMaprefuri(String maprefuri) {
        this.maprefuri = maprefuri;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getResourcename() {
        return resourcename;
    }

    public void setResourcename(String resourcename) {
        this.resourcename = resourcename;
    }

    /**
     * @deprecated use {@link #setResourcename}
     * @param name
     */
    public void setEntityname(String name) {
        setResourcename(name);
    }

    public String getResourcetype() {
        return resourcetype;
    }

    public void setResourcetype(String resourcetype) {
        this.resourcetype = resourcetype;
    }

    /**
     * @deprecated use {@link #setResourcetype}
     * @param type
     */
    public void setEntitytype(String type) {
        setResourcetype(type);
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    /**
     * Getter to modulename. returns user specified value or
     * lookups up module.name from project properties.
     *
     * @return
     */
    public String getModule() {
        if (null == module && getProject().getProperties().containsKey("module.name")) {
            return getProject().getProperty("module.name");
        } else {
            return module;
        }

    }

    public void setModule(String modulename) {
        this.module = modulename;
    }


    public String getProjectname() {
        return projectname;
    }

    public void setProjectname(String projectname) {
        this.projectname = projectname;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    private String nodename;

    public void setNodename(final String nodename) {
        this.nodename = nodename;
    }

    private String getNodename() {
        if (null != nodename) {
            return nodename;
        } else {
            return getProject().getProperty("framework.node.hostname");
        }
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public void setEcho(final boolean b) {
        this.echo = b;
    }

    public void setEchoLevel(final LogLevel p) {
        if ("verbose".equals(p.getValue())) {
            echoLevel = Project.MSG_VERBOSE;
        } else if ("info".equals(p.getValue())) {
            echoLevel = Project.MSG_VERBOSE;
        } else if ("warn".equals(p.getValue())) {
            echoLevel = Project.MSG_WARN;
        } else if ("error".equals(p.getValue())) {
            echoLevel = Project.MSG_ERR;
        }
    }

    public void setIgnoremalformed(final boolean b) {
        this.ignoremalformed = b;
    }

    /**
     * enumeration of log levels
     */
       public static class LogLevel extends EnumeratedAttribute {
           public String[] getValues() {
               return new String[]{"verbose",
                       "info",
                       "warn",
                       "error"

               };
           }
       }
}
