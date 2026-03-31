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

package com.controltier.commander.tasks.controller;

import com.controltier.commander.tasks.document.GetProperties;
import com.controltier.commander.tasks.resource.ResourceExists;
import com.controltier.commander.types.Resource;
import com.controltier.commander.types.controller.InstallProperties;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.Constants;
import com.controltier.ctl.types.controller.InstallDirectories;
import org.apache.log4j.Category;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.Task;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;

/**
 * Task to prepare object workspace via {@link InstallDirectories} tag
 * and and properties via {@link InstallProperties} tag.
 *
 * @version $Revision: 9681 $
 * @ant.task name="handler-controller"
 */
public class HandlerController extends Task {

    static final Category logger = Category.getInstance(HandlerController.class.getName());

    /**
     * Holds the InstallProperies element value object
     */
    private InstallProperties installProperties;

    /**
     * Creates and returns an InstallProperties elelment value object
     *
     * @return
     */
    public InstallProperties createInstallProperties() {
        if (null == installProperties) {
            installProperties = new InstallProperties();
            return installProperties;
        } else {
            throw new CtlException("only one install-properties element allowed.");
        }
    }

    /**
     * Getter for propery, resultProperty
     *
     * @return
     */
    public String getResultProperty() {
        return resultProperty;
    }

    /**
     * Setter for property, resultProperty
     *
     * @param resultProperty Name of property to set
     */
    public void setResultProperty(final String resultProperty) {
        this.resultProperty = resultProperty;
    }

    /**
     * The failonerror predicate
     *
     * @return
     */
    public boolean isFailonerror() {
        return failonerror;
    }

    /**
     * Setter for failonerror property
     *
     * @param failonerror
     */
    public void setFailonerror(final boolean failonerror) {
        this.failonerror = failonerror;
    }

    /**
     * holds the resultProperty name. Defaults to property named "result"
     */
    private String resultProperty = "result";

    /**
     * holds the failonerror boolean
     */
    private boolean failonerror = true;

    /**
     * Holsd the InstallDirectories value object
     */
    private InstallDirectories installDirectories;


    /**
     * Creates and returns a InstallDirectories entity value object
     *
     * @return
     */
    public InstallDirectories createInstallDirectories() {
        if (null == installDirectories) {
            installDirectories = new InstallDirectories();
            return installDirectories;
        } else {
            throw new CtlException("only one install-directories element allowed.");
        }
    }

    /**
     * executes the HandlerController task
     */
    public void execute() {
        validateAttributes();
        boolean dirInstallSucess = false;
        boolean propsInstallSuccess = false;
        try {
            if (existsObject()) {
                /**
                 * If an install-directories element was specified execute the dir install.
                 */
                if (null != installDirectories) {
                    if (installInstanceDirectories()) {
                        log("entity instance directories installed", Project.MSG_DEBUG);
                        dirInstallSucess = true;
                    } else {
                        if (failonerror) {
                            throw new CtlException("Failed creating instance directories");
                        }
                    }
                }
                /**
                 * if the install-properties element was specified get the properties
                 */
                if (null != installProperties) {
                    installInstanceProperties();
                    log(installProperties.toString(), Project.MSG_DEBUG);
                    log("entity properties file installed.", Project.MSG_DEBUG);
                    propsInstallSuccess = true;
                }
            } else {
                throw new CtlException("Object was not registered to project, "
                        + getProject().getProperty("context.project") + ": "
                        + getProject().getProperty("context.name")
                        + " [" + getProject().getProperty("context.type") + "]. "
                        + "Register the object at server: " + getProject().getProperty("framework.server.url")
                        );
            }
        } catch (Exception e) {
            if (failonerror) {
                throw new CtlException(e);
            } else {
                getProject().log(e.getMessage(), Project.MSG_WARN);
            }
        }

        if (dirInstallSucess && propsInstallSuccess) {
            getProject().setProperty(getResultProperty(), "true");
        } else {
            getProject().setProperty(getResultProperty(), "false");
        }
    }

    /**
     * Carries out the work to create the directory structure for an object
     * <p/>
     * TODO: A Framework object should manage the creation of the directories
     *
     * @return Returns true if operation succceeded
     */
    private boolean installInstanceDirectories() {
        log("installing instance directories: " + installDirectories, Project.MSG_VERBOSE);
        final Collection dirs = installDirectories.getDirlistAsCollection();
        for (Iterator iter = dirs.iterator(); iter.hasNext();) {
            final String f = (String) iter.next();
            final File dir = new File(installDirectories.getBasedir().getAbsolutePath()
                    + File.separator + f);
            if (dir.exists()) {
                log("Directory exists", Project.MSG_DEBUG);
            } else {
                dir.mkdirs();
                log("Created directory " + dir.getAbsolutePath(), Project.MSG_VERBOSE);
            }
        }
        return true;
    }

    /**
     * Carries out the work to get and install resource.properties file for an object
     */
    private void installInstanceProperties() throws CtlException, IOException {
        /**
         * destination of properties file
         */
        final File destFile;
        if (null == installProperties.getDestFile()) {
            destFile = new File(installProperties.getBasedir().getAbsolutePath()
                    + File.separator + "resource.properties");
        } else {
            destFile = installProperties.getDestFile();
        }
        /**
         * Check the updateproperties conditional property
         */
        final String updateProperties = getProject().getProperty(Constants.UPDATEPROPERTIES_FLAG);
        /**
         * Check for the user defined conditional property
         */
        final String boolVal = getProject().getProperty(installProperties.getIf());
        if (destFile.exists()
                && null != boolVal && (boolVal.matches("no|false"))) {
            log(installProperties.getIf() + " property was set false. Skipping update of properties",
                    Project.MSG_DEBUG);
        }
        if (destFile.exists()
                && null != updateProperties && updateProperties.equals("false")) {
            log(Constants.UPDATEPROPERTIES_FLAG
                    + " property was set false. Skipping update of properties", Project.MSG_DEBUG);
        }

        /**
         * Instantiate the GetProperties task in this process
         */
        final GetProperties gp = new GetProperties(getProject());

        /**
         * Configure and execute the GetProperties task object
         */
        gp.setFrameworkProject(installProperties.getContext().getFrameworkProject());
        gp.setDestdir(destFile.getParent());  // Write the properties
        gp.setDestfile(destFile.getName());   // to a temp file.
        gp.setResultproperty("get-properties.result");
        gp.setComment("");
        gp.setContext(installProperties.getContext());
        gp.setDoCheckForLatestRevision(installProperties.isDoCheckForLatestRevision());
        gp.setUseLock(installProperties.getUseLock());
        gp.execute();
        log("Updated file: " + destFile, Project.MSG_DEBUG);

    }

    private boolean existsObject() {
        boolean exists = false;
        /**
         * Instantiate the ObjectExists task in this process
         */
        final ResourceExists oe = new ResourceExists(getProject());
        final Resource a = oe.createAssembly();
        a.setName(getProject().getProperty("context.name"));
        a.setType(getProject().getProperty("context.type"));
        oe.setFrameworkProject(getProject().getProperty("context.project"));
        oe.setResultproperty("object-exists.result");
        oe.setComment("");
        oe.execute();
        final Integer resultVal = new Integer(getProject().getProperty("object-exists.result"));
        if (resultVal.intValue() == 0) {
            log("object-exists true", Project.MSG_DEBUG);
            exists = true;
        } else {
            log("object-exists false", Project.MSG_ERR);
        }

        return exists;
    }


    /**
     * validate task attributes
     */
    private void validateAttributes() {
        if (null != installDirectories) {
            installDirectories.validateAttributes();
        }
        if (null != installProperties) {
            installProperties.validateAttributes();
        }
    }
}
