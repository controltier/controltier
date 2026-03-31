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
 * ColonyHttpClientChannel.java
 * 
 * User: greg
 * Created: Jan 14, 2005 11:57:17 AM
 * $Id: CommanderHttpClientChannel.java 9000 2009-01-22 19:51:27Z gschueler $
 */
package com.controltier.commander.utils;


import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.ColonyConstants;
import com.networkgps.itnav.colony.MarshallException;
import com.networkgps.itnav.colony.MarshallFacility;
import com.networkgps.itnav.colony.Marshallable;
import org.apache.commons.httpclient.methods.ByteArrayRequestEntity;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.httpclient.methods.multipart.FilePart;
import org.apache.commons.httpclient.methods.multipart.MultipartRequestEntity;
import org.apache.commons.httpclient.methods.multipart.Part;
import org.apache.commons.httpclient.methods.multipart.StringPart;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.OutputStream;
import java.util.Map;


/**
 * ColonyHttpClientChannel is a ColonyHttpClient implementation.  Used to make Colony requests via HTTP.
 * Instances should be obtained via {@link CommanderHttpClientFactory}.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9000 $
 */
class CommanderHttpClientChannel extends WorkbenchHttpClientChannel implements CommanderHttpClient {

    public static org.apache.log4j.Category logger = org.apache.log4j.Category.getInstance(CommanderHttpClientChannel.class);

    public static final String ITNAV_CTX_PATH = "/itnav";
    public static final String ITNAV_WELCOME_PATH = "/do/menu/Welcome";
    public static final String ITNAV_LOGIN_REGEX = ITNAV_CTX_PATH + "/Logon\\.do";
    public static final String ITNAV_AUTH_PATH = "/j_security_check";
    public static final String ITNAV_AUTH_USER_PARAM = "j_username";
    public static final String ITNAV_AUTH_PASS_PARAM = "j_password";
    public static final String COLONY_REQ_CONTENT_TYPE = "text/xml";
    public static final String HTTP_SECURE_PROTOCOL = "https";

    private Marshallable outputBean;
    byte[] data;
    boolean errorResponse = false;
    boolean validResponse = false;
    boolean hasBean = false;
    String responseMessage = null;
    Marshallable resultBean = null;
    private File uploadFile = null;

    /**
     * Creates a new instance of ColonyHttpChannel.
     *
     * @param urlSpec       The base URL for the request
     * @param authenticator a ColonyHttpAuthenticator instance
     * @param query         a Map of query parameters to be added to the URL
     * @param bean          a Marshallable bean to send in the request
     * @throws com.controltier.ctl.CtlException if the Bean cannot be correctly marshalled via the {@link com.networkgps.itnav.colony.MarshallFacility}.
     */
    public CommanderHttpClientChannel(String urlSpec,
                                      HttpAuthenticator authenticator,
                                      Map query,
                                      Marshallable bean)
            throws CtlException {
        super(urlSpec, authenticator, query);
        outputBean = bean;

        setRequestHeader(ColonyConstants.COLONY_REQ_HEADER, "YES");
    }

    /**
     * Creates a new instance of ColonyHttpChannel.
     *
     * @param urlSpec       The base URL for the request
     * @param authenticator a ColonyHttpAuthenticator instance
     * @param query         a Map of query parameters to be added to the URL
     * @param bean          a Marshallable bean to send in the request
     * @param uploadFile    a file to upload as part of a multipart request
     * @throws com.controltier.ctl.CtlException if the Bean cannot be correctly marshalled via the {@link com.networkgps.itnav.colony.MarshallFacility}.
     */
    public CommanderHttpClientChannel(String urlSpec,
                                      HttpAuthenticator authenticator,
                                      Map query,
                                      Marshallable bean,
                                      File uploadFile)
        throws CtlException {
        this(urlSpec, authenticator, query, bean);
        setUploadFile(uploadFile);


    }
    
    /**
     * Creates a new instance of ColonyHttpChannel.
     *
     * @param urlSpec       The base URL for the request
     * @param authenticator a ColonyHttpAuthenticator instance
     * @param query         a Map of query parameters to be added to the URL
     * @param bean          a Marshallable bean to send in the request
     *
     * @throws com.controltier.ctl.CtlException if the Bean cannot be correctly marshalled via the {@link
     *                                      com.networkgps.itnav.colony.MarshallFacility}.
     */
    public CommanderHttpClientChannel(String urlSpec,
                                      HttpAuthenticator authenticator,
                                      Map query,
                                      Marshallable bean,
                                      OutputStream destination,
                                      String expectedContentType){
        super(urlSpec, authenticator, query, destination, expectedContentType);
        outputBean = bean;

        setRequestHeader(ColonyConstants.COLONY_REQ_HEADER, "YES");

    }

    /**
     * Creates a new instance of ColonyHttpChannel.
     *
     * @param urlSpec       The base URL for the request
     * @param authenticator a ColonyHttpAuthenticator instance
     * @param query         a Map of query parameters to be added to the URL
     * @param bean          a Marshallable bean to send in the request
     *
     * @throws com.controltier.ctl.CtlException if the Bean cannot be correctly marshalled via the {@link
     *                                      com.networkgps.itnav.colony.MarshallFacility}.
     */
    public CommanderHttpClientChannel(String urlSpec,
                                      HttpAuthenticator authenticator,
                                      Map query,
                                      Marshallable bean,
                                      File uploadFile,
                                      OutputStream destination,
                                      String expectedContentType) {
        this(urlSpec, authenticator, query, bean, destination, expectedContentType);


    }

    /**
     * Return an xml string of the serialized bean.
     * @return
     */
    private String serializeBeanToString(){
        if (outputBean != null) {
            try {
                return  MarshallFacility.marshall(outputBean);
            } catch (MarshallException exc) {
                throw new CtlException("Unable to serialize request object: " + exc.getMessage());
            }
        }else{
            return null;
        }
    }

    /**
     * Return a byte[] of the xml serialized bean.
     * @return
     */
    private byte[] serializeBean(){
        if (outputBean != null) {
            String res = serializeBeanToString();
            logger.debug("upload data: " + res);
            return res.getBytes();
        }else{
            return null;
        }
    }

    /**
     * Returns the RequestEntity for the Post method request.  If a file upload is included, it will
     * return a MultipartRequestEntity with the file as one part.  If a Marshallable bean was included, the serialized
     * bean will be returned either as a part in the MultipartRequestEntity, or as its own request entity.
     */
    protected RequestEntity getRequestEntity(PostMethod method) {
        if(uploadFile!=null) {
            logger.debug("attempting to upload file with colony request");
            try {
                Part[] parts = null;
                if (outputBean != null) {
                    logger.debug("including serialized bean in multipart request");

                    parts = new Part[]{
                        new StringPart("colonyRequestXML", serializeBeanToString()),
                        new FilePart("uploadFile", uploadFile.getName(), uploadFile)
                    };
                } else {
                    parts = new Part[]{
                        new FilePart("uploadFile", uploadFile.getName(), uploadFile)
                    };
                }
                MultipartRequestEntity multipartRequestEntity = new MultipartRequestEntity(parts, method.getParams());
                return multipartRequestEntity;
            } catch (FileNotFoundException e) {
                throw new CtlException(
                    "Could not upload file in request to server: " + uploadFile.getAbsolutePath(), e);
            }
        }else if (outputBean != null) {
            return new ByteArrayRequestEntity(serializeBean(), COLONY_REQ_CONTENT_TYPE);
        } else {
            return null;
        }
    }

    protected boolean isPostMethod() {
        return null != uploadFile || null != outputBean;
    }

    /**
     * return a response message
     */
    public String getResponseMessage() {
        return responseMessage;
    }

    /**
     * true if the response was an error message
     */
    public boolean isErrorResponse() {
        return errorResponse;
    }

    /**
     * return true if the resultbean was present
     */
    public boolean hasResultBean() {
        if (null == getResultBean()) {
            hasBean = false;
        }
        return hasBean;
    }

    /**
     * return a result bean if it was unmarshalled successfully. return null otherwise or if none was received.
     */
    public Marshallable getResultBean() {
        return resultBean;
    }

    /**
     * is the response valid
     */
    public boolean isValidResponse() {
        return validResponse;
    }


    /**
     * called by makeRequest.  Evaluates the response to determine the state of the response and deserialize the content
     * (bean).
     */
    protected void postMakeRequest() {
        responseMessage = getResponseHeader(ColonyConstants.COLONY_MSG_HEADER) != null ?
                getResponseHeader(ColonyConstants.COLONY_MSG_HEADER).getValue() : getReasonCode();
        String stat = getResponseHeader(ColonyConstants.COLONY_STATUS_HEADER) != null ?
                getResponseHeader(ColonyConstants.COLONY_STATUS_HEADER).getValue() : null;
        String isbean = getResponseHeader(ColonyConstants.COLONY_BEAN_HEADER) != null ?
                getResponseHeader(ColonyConstants.COLONY_BEAN_HEADER).getValue() : null;
        hasBean = "yes".equalsIgnoreCase(isbean);
        validResponse = ("OK".equalsIgnoreCase(stat) || "ERROR".equalsIgnoreCase(stat));
        errorResponse = !validResponse || !("OK".equalsIgnoreCase(stat));
        String type = getResultContentType();
        if(type.indexOf(";")>0) {
            type = type.substring(0, type.indexOf(";")).trim();
        }
        if (!errorResponse && COLONY_REQ_CONTENT_TYPE.equals(type) && hasBean) {
            try {
                resultBean = MarshallFacility.unmarshall(getResults());
            } catch (MarshallException exc) {
                logger.error("Unable to unmarshall response: " + exc.getMessage(), exc);
                validResponse = false;
            }
        }
    }

    private File getUploadFile() {
        return uploadFile;
    }

    private void setUploadFile(File uploadFile) {
        this.uploadFile = uploadFile;
        if (null != uploadFile) {
            logger.debug("uploading file: " + uploadFile.getAbsolutePath());
        }
    }
}
