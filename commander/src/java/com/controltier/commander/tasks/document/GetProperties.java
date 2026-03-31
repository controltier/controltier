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
 * $Id: GetProperties.java 9986 2010-05-16 21:32:58Z ahonor $
 *
 */
package com.controltier.commander.tasks.document;

import com.controltier.commander.CommanderException;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.tasks.resource.CheckLatestVersions;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.common.FrameworkResourceInstance;
import com.controltier.ctl.common.Framework;
import com.controltier.ctl.types.Context;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.DocumentDefImpl;
import org.apache.log4j.Category;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * This is a specialized transform task to get the antdepo entity properties data.
 *
 * @ant.task name="get-properties"
 */
public class GetProperties extends CommanderTaskBase {

    static Category logger = Category.getInstance(GetProperties.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/autodoc/ColonyProperties";

    private Context context;

    /**
     * Holds value of property destdir.
     */
    private String destdir;

    /**
     * Holds value of property destfile.
     */
    private String destfile;

    private boolean doCheckForLatestRevision;

    /**
     * Holds value of failOnServerError. default true
     */
    private boolean failOnServerError = true;

    /**
     * Set flag to fail upon server error. If set true, then the task will
     * throw an exception if the server cannot be reached or cannot service request.
     * @param b true to fail on error
     */
    public void setFailOnServerError(final boolean b) {
        failOnServerError = b;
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

    public GetProperties() {
        super();
    }

    public GetProperties(final Project project) {
        super();
        setProject(project);

    }


    /**
     * Create a Context instance for Ant.
     */
    public Context createContext() throws CtlException {
        if (null != this.context) {
            logger.error("only one context allowed");
            throw new CtlException("only one context allowed");
        }
        this.context = new Context();
        return this.context;
    }

    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        context.validAttributes();
        if (null == getDestdir()) {
            throw new CtlException("destdir attribute not set");
        }
        if (null == getDestfile()) {
            throw new CtlException("destfile attribute not set");
        }
    }

    /**
     * Test whether the entity has the latest metadata.  Sends a query to the workbench using the revisions
     * and URIs found in the entities properties file.
     *
     * @param context
     * @param project
     * @return
     */
    public static boolean propertiesAreLatestForEntity(final Context context,
                                                       final Project project) {
        logger.debug("entering propertiesAreLatestForEntity: (" + context.getResourceName() + ", " + context.getResourceType() + ", " + context.getFrameworkProject());
        final Framework framework = Framework.getInstanceOrCreate(project);
        if (framework == null) {
            throw new CommanderException("framework object is null");
        }
        final File propFile;

        if (FrameworkResourceInstance.exists(context, framework.getFrameworkProjectMgr())) {
            project.log("Object exists in framework, getting properties ("
                    + context.getFrameworkProject() + "," + context.getResourceName() + ", " + context.getResourceType() + ")", Project.MSG_VERBOSE);
            final FrameworkResourceInstance depob = (FrameworkResourceInstance) framework.getFrameworkProjectMgr().getFrameworkType(context.getFrameworkProject(), context.getResourceType()).getChild(context.getResourceName());
            propFile = depob.getPropertyFile();

        } else {
            project.log("Object does not exist in framework: (" + context.getFrameworkProject() + "," + context.getResourceName() + ", " + context.getResourceType() + ")", Project.MSG_WARN);
            return false;
        }
        return propertiesAreLatestForEntity(propFile, context.getFrameworkProject(), project);
    }


    /**
     * Test whether the entity has the latest metadata.  Sends a query to the workbench using the revisions
     * and URIs found in the entities proprties file.
     *
     * @param propfile properties file for the object
     * @param project  the Ant project
     * @return true if the latest properties are already installed.
     */
    public static boolean propertiesAreLatestForEntity(final File propfile,
                                                       final String projectName,
                                                       final Project project) {
        final Properties props = new Properties();
        try {
            FileInputStream fis = new FileInputStream(propfile);
            try {
                props.load(fis);
            } finally {
                if (null != fis) {
                    fis.close();
                }
            }
        } catch (IOException e) {
            project.log("propertiesAreLatestForEntity returning false: " + e.getMessage(), Project.MSG_VERBOSE);
            return false;
        }

        final List uris = new ArrayList();
        final List revs = new ArrayList();
        final HashMap crevmap = new HashMap();
        Pattern p = Pattern.compile(
            "^(node|deployment|assembly|package|service|mediator|statistic|command|setting)\\.([^\\.]+)\\..*\\.mapref-uri$");
        for (Iterator i = props.keySet().iterator(); i.hasNext();) {
            final String prop = (String) i.next();
            Matcher m = p.matcher(prop);
            if (prop.equals("resource.mapref-uri") || m.matches()) {
                final String turi = props.getProperty(prop);
                final String revProp = prop.substring(0, prop.lastIndexOf(".")) + ".revision";
                final String crevProp = prop.substring(0, prop.lastIndexOf(".")) + ".class-revision";
                String cname = null;
                if(prop.equals("resource.mapref-uri")) {
                    cname = props.getProperty("resource.classname");
                }else {
                    cname = m.group(2);
                }
                String crev = props.getProperty(crevProp);
                if(null==crev || "".equals(crev)){
                    project.log("A class-revision property is missing or blank in resource.properties, forcing update.");
                    return false;
                }
                if(!crevmap.containsKey(cname)) {
                    crevmap.put(cname, crev);
                }

                final String rev = props.getProperty(revProp);
                if (rev != null && !"".equals(rev.trim())) {
                    uris.add(turi);
                    revs.add(rev);
                }else if (rev!=null && "".equals(rev.trim())) {
                    project.log("some entity revision is blank in resource.properties, forcing update.",
                                Project.MSG_VERBOSE);
                    return false;
                }
            }
        }
        project.log("uris are: " + uris + "(" + uris.size() + "), revs are: " + revs + "(" + revs.size() + "), typemap: "+crevmap, Project.MSG_VERBOSE);
        if (uris.size() == 0 || revs.size() == 0 || uris.size() != revs.size()) {
            return false;
        }
        if (CheckLatestVersions.isLatest(uris, revs, crevmap, projectName, project)) {
            //server says that all referenced uris are up to date, so no need to update properties
            return true;
        } else {
            project.log("latest version check returned false", Project.MSG_VERBOSE);
        }


        return false;
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        log("GetProperties executing... isDoCheckForLatestRevision returned: " + isDoCheckForLatestRevision(), Project.MSG_VERBOSE);
        validateAttributes();
        if (isDoCheckForLatestRevision()) {
            log("is doCheckForLatestRevision.  Context: " + context, Project.MSG_VERBOSE);
            boolean latest = false;
            try {
                latest = GetProperties.propertiesAreLatestForEntity(new File(getDestdir(), getDestfile()), getFrameworkProject(), getProject());
            } catch (BuildException e) {
                if (failOnServerError) {
                    throw e;
                } else {
                    log("error while checking if properties were latest for entity: " + e.getMessage(), Project.MSG_ERR);
                }
            }
            if (latest) {
                log("GetProperties: Entity has latest properties according to server.", Project.MSG_VERBOSE);
                return;
            } else {
                log("GetProperties: Entity properties are out of date.  Continuing...", Project.MSG_VERBOSE);
            }
        }

        File varDir = new File(getDestdir());
        File destFile = new File(getDestdir(), getDestfile());       
        if(destFile.getAbsolutePath().indexOf("${")>=0) {
            log("The entity properties were not retrieved: output path is malformed: " + destFile.getAbsolutePath(),
                Project.MSG_WARN);
            return;
        }
        File lockFile = new File(destFile.getAbsolutePath() + ".lock");
        File newDestFile = new File(destFile.getAbsolutePath() + ".new");
        if(!varDir.exists()) {
            if(!varDir.mkdirs()) {
                throw new CtlException(
                    "Unable to create required directory hierarchy: " + varDir.getAbsolutePath());
            }
        }

        try {
            if (uselock) {
                log("GetProperties is running with a lock", Project.MSG_DEBUG);
                FileChannel channel = new RandomAccessFile(lockFile, "rw").getChannel();

                // Use the file channel to create a lock on the file.
                // This method blocks until it can retrieve the lock.
                FileLock lock = channel.lock();
                try {
                    synchronized (GetProperties.class) {
                        updateFile(destFile, newDestFile);
                    }
                } finally {
                    // Release the lock
                    lock.release();
                    // Close the file
                    channel.close();

                }
            } else {
                log("GetProperties is running without a lock", Project.MSG_DEBUG);
                updateFile(destFile, newDestFile);
            }
        } catch (IOException e) {
            throw new CtlException("Error executing Get-Properties: " + e.getMessage(), e);
        }
    }

    private void updateFile(File destFile, File newDestFile) {
        //logger.debug(System.currentTimeMillis() + " GetProperties [+LOCK] " + destFile.getAbsolutePath());

        //create bean to send in request
        DocumentDefImpl ddi = new DocumentDefImpl();
        ddi.setAuthor(getLogin());
        ddi.setFrameworkProject(getFrameworkProject());
        if (context.getMaprefUri() != null) {
            ddi.setMaprefUri(context.getMaprefUri());
        } else {
            ddi.setResourceType(context.getResourceType());
            ddi.setResourceName(context.getResourceName());
        }

        ddi.setDirectionConstraint(context.getDirection().getValue());
        ddi.setProximityConstraint(context.getProximity().intValue());

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, ddi);
        if (result != null) {
            log("got bean result: " + result.getClass() + ":\n" + result.toString(), Project.MSG_VERBOSE);
            if (result instanceof DocumentDefImpl) {
                DocumentDefImpl gen = (DocumentDefImpl) result;
                if (gen.getContent() != null) {
                    try {
                        writeFile(newDestFile, gen.getContent());
                        String osName = System.getProperty("os.name");

                        if(!newDestFile.renameTo(destFile)) {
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
                            }else{
                                throw new CtlException(
                                    "Unable to move temp file to dest file: " + newDestFile + ", " + destFile);
                            }
                        }
                        setResponse(RESULT_SUCCESS_CODE);
                        log("properties written to " + destFile.getAbsolutePath()
                                + ": " + gen.getContent().length + " bytes", Project.MSG_VERBOSE);
                    } catch (IOException e) {
                        logger.error("Couldn't write to file :" + destFile.getAbsolutePath(), e);
                        throw new CtlException("Error writing to file "
                                + destFile.getAbsolutePath() + ": " + e.getMessage());
                    }
                } else {
                    if (failOnServerError) {
                        throw new CtlException("No file content was received. "
                                + getResponseMessage());
                    }
                }
            } else {
                if (failOnServerError) {
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
                }
            }
        } else {
            if (failOnServerError) {
                throw new CtlException("Server response was empty");
            }
        }
        //logger.debug(System.currentTimeMillis() + " GetProperties [-LOCK] " + destFile.getAbsolutePath());
    }

    /**
     * Getter for property destdir.
     *
     * @return Value of property destdir.
     */
    public String getDestdir() {
        return this.destdir;
    }

    /**
     * Setter for property destdir.
     *
     * @param destdir New value of property destdir.
     */
    public void setDestdir(String destdir) {
        this.destdir = destdir;
    }

    /**
     * Getter for property destfile.
     *
     * @return Value of property destfile.
     */
    public String getDestfile() {
        return this.destfile;
    }

    /**
     * Setter for property destfile.
     *
     * @param destfile New value of property destfile.
     */
    public void setDestfile(String destfile) {
        this.destfile = destfile;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public boolean isDoCheckForLatestRevision() {
        return doCheckForLatestRevision;
    }

    public void setDoCheckForLatestRevision(boolean doCheckForLatestRevision) {
        this.doCheckForLatestRevision = doCheckForLatestRevision;
    }
}
