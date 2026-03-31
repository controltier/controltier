/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* GetProcessFlow.java
* 
* User: greg
* Created: Oct 16, 2008 10:29:13 AM
* $Id$
*/
package com.controltier.commander.tasks.resource;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;
import org.apache.log4j.Logger;
import org.apache.tools.ant.Project;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.HashMap;
import java.util.Map;

/**
 * GetProcessView task retrieves the process view xml file for a particular object, and optionally a specific command.
 * If no command is specified, then the process view xml file will contain entries for every command vailable for the
 * object.
 *
 * Usage:
 *
 * &lt;get-process-view commandName="<i>optional name of a command</i>" resourceType="typeName" resourceName="objectName"
 *  nodeName="nodeName" destFile="<i>filepath to destination file</i>" /&gt;
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 * @ant.task name="get-process-view"
 */
public class GetProcessView extends CommanderTaskBase {
    static Category logger = Logger.getLogger(GetProcessView.class);
    private File destFile;
    private String commandName;
    private String resourceType;
    private String resourceName;
    private String nodeName;
    protected void validateAttributes() throws CtlException {
        setResultproperty("getprocessview.result");
        setComment("");
        super.validateAttributes();
        if (null == getDestFile()) {
            throw new CtlException("destFile attribute is required");
        }
        if (getDestFile().getAbsolutePath().indexOf("${") >= 0) {
            throw new CtlException(
                    "The entity properties were not retrieved: output path is malformed: " + getDestFile()
                            .getAbsolutePath());

        }
        if(null==getResourceType() || "".equals(getResourceType().trim())){
            throw new CtlException("resourceType attribute is required");
        }
        if(null==getResourceName() || "".equals(getResourceName().trim())){
            throw new CtlException("resourceName attribute is required");
        }
        if(null==getNodeName() || "".equals(getNodeName().trim())){
            throw new CtlException("nodeName attribute is required");
        }
        if(null==getCommandName() || "".equals(getCommandName().trim()) || (getCommandName().startsWith("${")&& getCommandName().endsWith("}"))){
            setCommandName(null);
        }
    }

    /**
     * Holds value of uselock property. default true
     */
    private boolean uselock = true;

    /**
     * Set flag to use locking
     * @param b true to use lock
     */
    public void setUseLock(final boolean b) {
        uselock = b;
    }

    /**
     * URL path to server action
     */
    public static final String ACTION_PATH = "/instances/ProcessFlowVisXML.do";
    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        final File lockFile = new File(destFile.getAbsolutePath() + ".lock");
        final File newDestFile = new File(destFile.getAbsolutePath() + ".new");

        if(!destFile.getParentFile().exists()){
            if(!destFile.getParentFile().mkdirs()){
                throw new CtlException(
                        "Unable to create required directory hierarchy: " + destFile.getAbsolutePath());
            }
        }
        try {
            if (uselock) {
                log("GetProcessView is running with a lock", Project.MSG_DEBUG);
                final FileChannel channel = new RandomAccessFile(lockFile, "rw").getChannel();

                // Use the file channel to create a lock on the file.
                // This method blocks until it can retrieve the lock.
                final FileLock lock = channel.lock();
                try {
                    synchronized (GetProcessView.class) {
                        //update the file.
                        updateFile(destFile, newDestFile);
                    }
                } finally {
                    // Release the lock
                    lock.release();
                    // Close the file
                    channel.close();
                }
            } else {
                log("GetProcessView is running without a lock", Project.MSG_DEBUG);                
                updateFile(destFile, newDestFile);
            }
        } catch (IOException e) {
            throw new CtlException("Error running Get-Process-Flow: " + e.getMessage(), e);
        }
    }

    private void updateFile(final File destFile, final File newDestFile) throws FileNotFoundException {
        final Map queryParams = new HashMap();
        queryParams.put("project", getFrameworkProject());
        queryParams.put("resourceType", getResourceType());
        queryParams.put("resourceName", getResourceName());
        if(null!=getCommandName()){
                        queryParams.put("commandName", getCommandName());
        }
        queryParams.put("nodeName", getNodeName());
        final FileOutputStream out = new FileOutputStream(newDestFile);
        makeWorkbenchRequest(ACTION_PATH, queryParams, out, "text/xml");
        final String osName = System.getProperty("os.name");
        if (!newDestFile.renameTo(destFile)) {
            if (osName.toLowerCase().indexOf("windows") > -1 && destFile.exists()) {
                //first remove the destFile
                if (!destFile.delete()) {
                    throw new CtlException(
                            "Unable to remove dest file on windows: " + destFile);
                }
                if (!newDestFile.renameTo(destFile)) {
                    throw new CtlException(
                            "Unable to move temp file to dest file on windows: " + newDestFile + ", "
                            + destFile);
                }
            } else {
                throw new CtlException(
                        "Unable to move temp file to dest file: " + newDestFile + ", " + destFile);
            }
        }
        setResponse(RESULT_SUCCESS_CODE);
        log("process flow document written to " + destFile.getAbsolutePath() + ": " + destFile.length()
            + " bytes", Project.MSG_VERBOSE);
    }

    public File getDestFile() {
        return destFile;
    }

    public void setDestFile(File destFile) {
        this.destFile = destFile;
    }

    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    /**
     * @deprecated use {@link #setResourceType}
     * @param type
     */
    public void setEntityClass(String type) {
        setResourceType(type);
    }
    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    /**
     * @deprecated use {@link #setResourceName}
     * @param name
     */
    public void setEntityName(String name) {
        setResourceName(name);
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }
}
