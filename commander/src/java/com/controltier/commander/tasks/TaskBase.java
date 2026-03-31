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

package com.controltier.commander.tasks;

import com.controltier.commander.CommanderConstants;
import com.controltier.commander.ExtensionLookup;
import com.controltier.commander.utils.PropertyMap;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.authentication.IUserInfo;
import com.controltier.ctl.authentication.PromptCancelledException;
import com.controltier.ctl.common.Framework;
import org.apache.tools.ant.Task;

import java.io.IOException;
import java.util.Map;


public abstract class TaskBase extends Task {

    public static String FRAMEWORK_SERVER_URI_PROPERTY = CommanderConstants.FRAMEWORK_SERVER_URI_PROPERTY;
    public static String EXTENSION_NAME = CommanderConstants.EXTENSION_NAME;

    public static final int RESULT_SUCCESS_CODE = 0;
    public static final int RESULT_FAILURE_CODE = 1;

    protected IUserInfo getUserInfo() {
        final Framework f = Framework.getInstanceOrCreate(getProject());
        return f.getAuthenticationMgr().getUserInfoWithoutPrompt();
    }

    /**
     * These data members correspond to Common Ant Task attributes
     */
    // java property file containing login/password
    protected String passfile;

    /**
     * @deprecated
     */
    public void setPassfile(String passfile) {
        this.passfile = passfile;
    }

    /**
     * @deprecated
     */
    public String getPassfile() {
        return this.passfile;
    }

    // url to the ItNav server action
    protected String serverUrl;

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getServerUrl() {
        return this.serverUrl;
    }

    // project corresponds directly to a ItNav project
    protected String frameworkProject;


    /**
     * @deprecated Use setFrameworkProject
     * @param depot project name
     */
    public void setDepot(String depot) {
        setFrameworkProject(depot);
    }

    public String getFrameworkProject() {
        return frameworkProject;
    }
    public void setFrameworkProject(String projectName) {
        this.frameworkProject = projectName;
    }

    // data file in java property format, that is serialized from xml and deserialized to xml, and used
    // as message layer between colony and ItNav
    protected String xmlpropertyfile;

    public void setXmlpropertyfile(String xmlpropertyfile) {
        this.xmlpropertyfile = xmlpropertyfile;
    }

    public String getXmlpropertyfile() {
        return this.xmlpropertyfile;
    }

    // status result of request to ItNav
    protected String resultproperty = "result";

    public void setResultproperty(String resultproperty) {
        this.resultproperty = resultproperty;
    }

    public String getResultproperty() {
        return this.resultproperty;
    }

    // comment related to request
    protected String comment ="";

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getComment() {
        return this.comment;
    }

    // comment related to request
    protected String author;

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthor() {
        return this.author;
    }

    // the action (Command) being performed
    protected String action;

    public void setAction(String action) {
        this.action = action;
    }

    public String getAction() {
        return this.action;
    }

    /* *** */

    /**
     * derived private data members
     */
    // login derived from passfile
    private String login;

    protected String getLogin() {
        return this.login;
    }

    private void setLogin(String login) {
        this.login = login;
    }

    // password derived from passfile
    private String password;

    protected String getPassword() {
        return this.password;
    }

    private void setPassword(String password) {
        this.password = password;
    }

    // Map representation of the Xmlpropertyfile 
    private Map xmlPropertyMap;

    /**
     * Holds value of property failonerror.
     */
    private boolean failonerror = true;

    private Map getXmlPropertyMap() {
        return this.xmlPropertyMap;
    }

    private void setXmlPropertyMap(Map xmlPropertyMap) {
        this.xmlPropertyMap = xmlPropertyMap;
    }

    private String outputProperty = "output";

    public String getOutputProperty() {
        return outputProperty;
    }

    public void setOutputProperty(final String propname) {
        outputProperty = propname;
    }

    /**
     * Looks up the server url from the extension properties
     *
     * @return url string
     */
    protected String lookupServerUrl() {
        return getProject().replaceProperties(ExtensionLookup.lookupServerUrl(getFramework()));
    }

    /**
     * Method to lookup the Framework instance
     *
     * @return
     */
    protected Framework getFramework() {
        return Framework.getInstanceOrCreate(getProject());
    }

    /**
     * checks if the required properties/attributes are set
     */
    protected void validateAttributes() throws CtlException {


        if (null == this.getFrameworkProject()) {
            //default to context.project
            if(null!=getProject() && null!=getProject().getProperty("context.project")){
                setFrameworkProject(getProject().getProperty("context.project"));
            }else{
                throw new CtlException("frameworkProject attribute not set");
            }
        }
        try {
            IUserInfo userInfo = getUserInfo();
            setLogin(userInfo.getUsername());
            setPassword(userInfo.getPassword());
        } catch (PromptCancelledException e) {
            throw new CtlException("Login cancelled");
        }

        if (null == getServerUrl()) {
            setServerUrl(lookupServerUrl());
        }
        if (null == this.getServerUrl()) {
            throw new CtlException("server attribute not set");
        }

        if (null == this.getResultproperty()) {
            throw new CtlException("resultproperty attribute not set");
        }

        if (null == this.getComment()) {
            throw new CtlException("comment attribute not set");
        }

        setAuthor(getLogin());
    }


    /**
     * gets login/password props from file, and resolved from resulting Map object
     *
     * @deprecated all user info is handled by UserInfoMgr now.
     */
    public void setUserInfo(String passFile) throws CtlException {
//        Map userInfo = null;
//        try {
//            userInfo = new PropertyMap(this.getPassfile()).toMap();
//        } catch (IOException e) {
//            logger.error("unable to load properties from "
//                    + new java.io.File(this.getPassfile()).getAbsolutePath());
//            throw new ColonyException(e.getMessage());
//        }
//        logger.debug("setting user info...");
//
//        String login = (String) userInfo.get("framework.server.username");
//        if (null == login || "".equals(login)) {
//            logger.error("unable to obtain ngps.login property from " + this.getPassfile());
//            throw new ColonyException("login not defined");
//        }
//        this.setLogin(login);
//
//        String password = (String) userInfo.get("framework.server.password");
//        if (null == password || "".equals(password)) {
//            logger.error("unable to obtain ngps.password property from " + this.getPassfile());
//            throw new ColonyException("password not defined");
//        }
//        this.setPassword(password);

//        String svrUrl = (String) userInfo.get("framework.server.url");
//        if (null == svrUrl) {
//            logger.error("unable to obtain framework.server.url property from " + this.getPassfile());
//            throw new ColonyException("framework.server.url not defined");
//        }
//        logger.debug("svrUrl: " + svrUrl);
//        this.setServerUrl(svrUrl);
    }

    /**
     * loads all properties from file, stores them as a map, then sets xmlPropertyMap datamember
     */
    private void setXmlProperties(String propertyFile) throws CtlException {

        final Map map;
        try {
            map = new PropertyMap(propertyFile).toMap();
        } catch (IOException e) {
            throw new CtlException("unable to obtain Map object from file " + propertyFile, e);
        }

        this.setXmlPropertyMap(map);

    }

    // The method executing the task, implemented in concrete class
    public void execute() throws CtlException {
        try {
            executeTask();
        } catch (CtlException exc) {
            setResponse(RESULT_FAILURE_CODE);
            if (isFailonerror())
                throw exc;
            else
                getProject().log("CtlException caught, build continuing. " + exc.getMessage());
        }
    }

    // The method executing the task, implemented in concrete class
    public abstract void executeTask() throws CtlException;


    /**
     * Getter for property failonerror.
     *
     * @return Value of property failonerror.
     */
    public boolean isFailonerror() {
        return this.failonerror;
    }

    /**
     * Setter for property failonerror.
     *
     * @param failonerror New value of property failonerror.
     */
    public void setFailonerror(boolean failonerror) {
        this.failonerror = failonerror;
    }


    /**
     * Set the property named by the ResultProperty to the given
     * int value.
     *
     * @param value the value for the property.
     * @see {@link #RESULT_SUCCESS_CODE}, {@link #RESULT_FAILURE_CODE}
     */
    protected void setResponse(int value) {
        getProject().setProperty(getResultproperty(), new Integer(value).toString());
    }

}
