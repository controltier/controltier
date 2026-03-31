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

package com.controltier.commander.types.controller;

import com.controltier.ctl.CtlException;
import com.controltier.ctl.types.Context;

import java.io.File;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Jul 21, 2004
 * Time: 1:12:15 PM
 */
public class InstallProperties {

    /**
     * Default constructor
     */
    public InstallProperties() {
    }

    /**
     * References boolean flag signifying if the resource.properties.file
     * should be updated by an installProperties action. Defaults to true.
     */
    private boolean updateEntityPropertiesFile = true;

    /**
     * getter to updateEntityPropertiesFile
     *
     * @return
     */
    public boolean isUpdateEntityPropertiesFile() {
        return updateEntityPropertiesFile;
    }

    /**
     * setter to updateEntityPropertiesFile
     *
     * @param b
     */
    public void setUpdateEntityPropertiesFile(final boolean b) {
        updateEntityPropertiesFile = b;
    }

    /**
     * Boolean flag signifying that the installProperties action should perform
     * only if the current metadata is known to be the latest, as determined by a check from the
     * {@link com.controltier.commander.tasks.resource.LatestVersionCheck} task.  Defaults to true.
     */
    private boolean doCheckForLatestRevision = true;

    /**
     * Getter for unlessRevisionCheckLatest property.
     *
     * @return
     */
    public boolean isDoCheckForLatestRevision() {
        return doCheckForLatestRevision;
    }

    /**
     * setter for unlessRevisionCheckLatest property.
     *
     * @param doCheckForLatestRevision
     */
    public void setDoCheckForLatestRevision(boolean doCheckForLatestRevision) {
        this.doCheckForLatestRevision = doCheckForLatestRevision;
    }

    /**
     * holds property, basedir
     */
    private File basedir;

    /**
     * getter for basedir property. If basedir is null and destFile is not, calls {@link File#getParent()} on destFile.
     *
     * @return
     */
    public File getBasedir() {
        if (null == basedir && null != destFile) {
            return new File(destFile.getParent());
        } else {
            return basedir;
        }
    }

    /**
     * setter for basedir property
     *
     * @param basedir
     */
    public void setBasedir(final File basedir) {
        this.basedir = basedir;
    }

    /**
     * reference to the entities.properties file. This supercedes the basedir
     * member.
     */
    private File destFile;

    public void setDestFile(final File file) {
        destFile = file;
    }

    public File getDestFile() {
        return destFile;
    }

    /**
     * holds context object
     */
    private Context context;


    /**
     * getter for context object
     *
     * @return
     */
    public Context getContext() {
        return context;
    }

    /**
     * setter for context object
     *
     * @param context
     */
    public void setContext(final Context context) {
        this.context = context;
    }

    /**
     * Creates a context element
     *
     * @return
     */
    public Context createContext() {
        if (null == getContext()) {
            setContext(new Context());
        } else {
            throw new CtlException("only one context element allowed.");
        }
        return getContext();
    }

    /**
     * Contains a property name to use as ccnditional data
     */
    private String ifFlag;

    public String getIf() {
        return ifFlag;
    }

    public void setIf(final String propName) {
        ifFlag = propName;
    }

    /**
     * Holds value of uselock property. default false
     */
    private boolean uselock = false;

    /**
     * Set flag to use locking
     * @param b true to use lock
     */
    public void setUseLock(final boolean b) {
        uselock = b;
    }

    /**
     * Getter to the uselock proprety
     * @return returns current value of uselock
     */
    public boolean getUseLock() {
        return uselock;
    }

    /**
     * validates properties
     */
    public void validateAttributes() {
        if (null == basedir && null == destFile)
            throw new CtlException("basedir or propertesFile attribute not set");
        if (null == context) throw new CtlException("context element not present");
        /**
         * Check that project attrib is set
         */
        if (null == context.getFrameworkProject()) {
            throw new CtlException("project attribute not set in context element.");
        }
    }

    public String toString() {
        return "InstallProperties{" +
                "basedir=" + basedir +
                ", context=" + context +
                ", ifFlag='" + ifFlag + "'" +
                "}";
    }


}
