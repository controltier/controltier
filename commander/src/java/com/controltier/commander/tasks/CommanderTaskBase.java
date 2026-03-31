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


import com.controltier.commander.utils.CommanderHttpClient;
import com.controltier.commander.utils.CommanderHttpClientFactory;
import com.controltier.commander.utils.HttpClientException;
import com.controltier.commander.utils.WorkbenchHttpClient;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.common.Framework;
import com.networkgps.itnav.colony.Marshallable;
import org.apache.log4j.Category;
import org.apache.log4j.Logger;
import org.apache.tools.ant.Project;

import java.io.*;
import java.util.Map;


/**
 * Base task for colony tasks making colony request.
 */
public abstract class CommanderTaskBase extends TaskBase {

    private String resultMessage;
    private Marshallable resultBean;
    static Category logger = Logger.getLogger(CommanderTaskBase.class);

    /**
     * Utility method for reading the contents of a file into a byte array.
     */
    public static byte[] readFile(File file) throws IOException {
        BufferedReader read = new BufferedReader(new FileReader(file));
        StringBuffer sb = new StringBuffer();
        String l;
        do {
            l = read.readLine();
            if (l != null) {
                sb.append(l);
            }
        } while (l != null);
        return sb.toString().getBytes();
    }

    /**
     * Write contents of a byte[] to a file.
     */
    public static void writeFile(File file, byte[] data) throws IOException {
        FileOutputStream os = new FileOutputStream(file);
        os.write(data);
        os.close();
    }

    /**
     * Fail the current task, either throwing an exception if {@link #isFailonerror()} returns true, or
     * log an error and set the response to FAILURE otherwise.
     * @param message error message
     */
    protected void fail(String message) {
        fail(message, true);
    }

    /**
     * Fail the current task, either throwing an exception if {@link #isFailonerror()} returns true, or
     * log an error and set the response to FAILURE otherwise.
     * @param message error message
     * @param setProp if true, set the resultProperty property to the failure code.
     */
    protected void fail(String message, boolean setProp) {
        if(isFailonerror()) {
            throw new CtlException(message);
        }else {
            logger.error(message);
            if(setProp){
                setResponse(RESULT_FAILURE_CODE);
            }
        }
    }

    /**
     * Make the request to the ItNav workbench.
     *
     * @param urlPath     the path for the request
     * @param queryParams any query parameters
     */
    public void makeWorkbenchRequest(String urlPath, Map queryParams, OutputStream destination, String expectedContentType)
            throws CtlException {


        Framework framework = Framework.getInstanceOrCreate(getProject());
        String username = framework.getProperty("framework.server.username");
        String password = framework.getProperty("framework.server.password");
        WorkbenchHttpClient hc = CommanderHttpClientFactory.getInstance().getWorkbenchHttpClient(getServerUrl()
                + urlPath,
                username,
                password,
                queryParams,
                destination,
                expectedContentType);

        try {
            hc.makeRequest();
        } catch (IOException exc) {
            throw new CtlException("Error making server request to " + getServerUrl() + ": " + exc.getMessage());
        } catch (HttpClientException e) {
            throw new CtlException("Error making server request to " + getServerUrl() + ": " + e.getMessage());
        }
        String type = hc.getResultContentType();
        if (type.indexOf(";") > 0) {
            type = type.substring(0, type.indexOf(";")).trim();
        }
        if (null != expectedContentType && !expectedContentType.equals(type)) {
            throw new CtlException("Error retrieving file: unexpected content type: " + hc.getResultContentType());
        }
        if (0 == hc.getContentLengthRetrieved()) {
            throw new CtlException("Error retrieving file: no data retrieved");
        }
    }

    /**
     * Make the request to the ItNav workbench.
     *
     * @param urlPath     the path for the request
     * @param queryParams any query parameters
     * @param requestBean a bean to serialize in the request
     */
    public Marshallable makeCommanderRequest(String urlPath, Map queryParams, Marshallable requestBean)
            throws CtlException {
        return makeCommanderRequest(urlPath, queryParams, requestBean, null);
    }

    /**
     * Make the request to the ItNav workbench.
     *
     * @param urlPath     the path for the request
     * @param queryParams any query parameters
     * @param requestBean a bean to serialize in the request
     * @param uploadFile a file to upload with the request.
     */
    public Marshallable makeCommanderRequest(String urlPath, Map queryParams, Marshallable requestBean, File uploadFile)
        throws CtlException {

        this.validateAttributes();//XXX: why do this here?;

        Framework framework = Framework.getInstanceOrCreate(getProject());
        String username = framework.getProperty("framework.server.username");
        String password = framework.getProperty("framework.server.password");
        CommanderHttpClient hc = CommanderHttpClientFactory.getInstance().getCommanderHttpClient(getServerUrl()
                                                                                                 + urlPath,
                                                                                                 username,
                                                                                                 password,
                                                                                                 queryParams,
                                                                                                 requestBean,
                                                                                                 uploadFile);

        try {
            hc.makeRequest();
        } catch (IOException e) {
            throw new CtlException("Error making server request to " + getServerUrl() + ": " + e.getMessage(), e);
        } catch (HttpClientException e) {
            throw new CtlException("Error making server request to " + getServerUrl() + ": " + e.getMessage(), e);
        }
        resultMessage = hc.getResponseMessage();
        if (!hc.isValidResponse() || hc.isErrorResponse()) {
            if (hc.hasResultBean()) {
                getProject().log("error, but bean not null: " + hc.getResultBean().getClass(), Project.MSG_DEBUG);
            }
            if (hc.isValidResponse()) {
                if (hc.getResponseMessage() != null) {
                    getProject().log("ERROR response: " + hc.getResponseMessage(), Project.MSG_DEBUG);
                } else {
                    getProject().log("ERROR (no message)", Project.MSG_DEBUG);
                }

                throw new CtlException("Error performing server request: " + hc.getResponseMessage());
            } else {
                getProject().log("invalid.  type: " + hc.getResultContentType() + ", content: \n" + hc.getResults(),
                        Project.MSG_DEBUG);
                throw new CtlException("Response for server request was invalid."
                        + " response:" + resultMessage);
            }
        } else {
            resultBean = hc.getResultBean();

        }
        return resultBean;
    }


    /**
     * Make the request to the ItNav workbench, and write the result as a file to the outputstream.
     *
     * @param urlPath             the path for the request
     * @param queryParams         any query parameters
     * @param requestBean         a bean to serialize in the request
     * @param destination         outputstream to write the resulting file to
     * @param expectedContentType content-type expected for the file.  if it does not match, no file will be written
     *                            and an exception will be thrown. null means any content type is allowed.
     */
    public void makeCommanderRequestForFile(String urlPath,
                                            Map queryParams,
                                            Marshallable requestBean,
                                            OutputStream destination,
                                            String expectedContentType)

            throws CtlException {

        this.validateAttributes();//XXX: why do this here?;
        Framework framework = Framework.getInstanceOrCreate(getProject());
        String username = framework.getProperty("framework.server.username");
        String password = framework.getProperty("framework.server.password");
        CommanderHttpClient hc = CommanderHttpClientFactory.getInstance().getCommanderHttpClient(getServerUrl() + urlPath,
                username,
                password,
                queryParams,
                requestBean,
                destination,
                expectedContentType);

        try {
            hc.makeRequest();
        } catch (IOException exc) {
            throw new CtlException("Error making server request to " + getServerUrl() + ": " + exc.getMessage());
        } catch (HttpClientException e) {
            throw new CtlException("Error making server request to " + getServerUrl() + ": " + e.getMessage());
        }
        String type = hc.getResultContentType();
        if (type.indexOf(";") > 0) {
            type = type.substring(0, type.indexOf(";")).trim();
        }
        if (null != expectedContentType && !expectedContentType.equals(type)) {
            throw new CtlException("Error retrieving file: unexpected content type: " + hc.getResultContentType());
        }
        if (0 == hc.getContentLengthRetrieved()) {
            throw new CtlException("Error retrieving file: no data retrieved");
        }

    }

    /**
     * Make a request to the ItNav workbench, using a pre-configured TaskBase to provide these values: serverUrl, login,
     * password.
     *
     * @param urlPath       path to the request URL
     * @param queryParams   any query parameters, or null
     * @param requestBean   marshallable bean to send
     * @return marshallable result
     * @throws CtlException
     */
    public static Marshallable makeCommanderRequest(String serverUrl,
                                                    String urlPath,
                                                    Map queryParams,
                                                    Marshallable requestBean,
                                                    Project project)
            throws CtlException {

        final Marshallable resultBean;
        Framework framework = Framework.getInstanceOrCreate(project);
        String username = framework.getProperty("framework.server.username");
        String password = framework.getProperty("framework.server.password");
        final CommanderHttpClient hc = CommanderHttpClientFactory.getInstance().getCommanderHttpClient(serverUrl + urlPath,
                username,
                password,
                queryParams,
                requestBean);
        try {
            hc.makeRequest();
        } catch (IOException exc) {
            throw new CtlException("Error making server request to " + serverUrl + ": " + exc.getMessage());
        } catch (HttpClientException e) {
            throw new CtlException("Error making server request to " + serverUrl + ": " + e.getMessage());
        }
        String resultMessage = hc.getResponseMessage();
        if (!hc.isValidResponse() || hc.isErrorResponse()) {
            if (hc.hasResultBean()) {
                logger.debug("error, but bean not null: " + hc.getResultBean().getClass());
            }
            if (hc.isValidResponse()) {
                if (hc.getResponseMessage() != null) {
                    logger.debug("ERROR response: " + hc.getResponseMessage());
                } else {
                    logger.debug("ERROR (no message)");
                }

                throw new CtlException("Error performing server request: " + hc.getResponseMessage());
            } else {
                throw new CtlException("Response for server request was invalid."
                        + " response: " + resultMessage);
            }
        } else {
            resultBean = hc.getResultBean();

        }
        return resultBean;
    }

    /**
     * Reset the results from a previous colony request.
     */
    public void resetCommanderRequest() {
        resultBean = null;
        resultMessage = null;
    }


    // The method executing the task, implemented in concrete class
    public abstract void executeTask() throws CtlException;

    /**
     * get the message from the response
     */
    public String getResponseMessage() {
        return resultMessage;
    }

    /**
     * get the bean from the response
     */
    public Marshallable getResultBean() {
        return resultBean;
    }

}
