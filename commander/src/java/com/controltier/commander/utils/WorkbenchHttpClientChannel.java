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
 * WorkbenchHttpClientChannel.java
 * 
 * User: greg
 * Created: Jan 26, 2005 6:23:02 PM
 * $Id: WorkbenchHttpClientChannel.java 8535 2008-08-02 00:58:50Z ahonor $
 */
package com.controltier.commander.utils;


import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.log4j.Category;

import java.io.OutputStream;
import java.net.URL;
import java.util.Map;


/**
 * WorkbenchHttpClientChannel is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8535 $
 */
class WorkbenchHttpClientChannel extends HttpClientChannel {
    static Category logger = Category.getInstance(WorkbenchHttpClientChannel.class.getName());

    private HttpAuthenticator authenticator;
    /**
     * Creates a new instance of WorkbenchHttpClientChannel.
     *
     * @param urlSpec       The base URL for the request
     * @param authenticator a ColonyHttpAuthenticator instance
     * @param query         a Map of query parameters to be added to the URL
     *
     */
    public WorkbenchHttpClientChannel(String urlSpec,
                                   HttpAuthenticator authenticator,
                                   Map query) {
        super(urlSpec, query);
        this.authenticator = authenticator;

    }
    /**
     * Creates a new instance of WorkbenchHttpClientChannel.
     *
     * @param urlSpec       The base URL for the request
     * @param authenticator a ColonyHttpAuthenticator instance
     * @param query         a Map of query parameters to be added to the URL
     */
    public WorkbenchHttpClientChannel(String urlSpec,
                                      HttpAuthenticator authenticator,
                                      Map query, OutputStream destination) {
        super(urlSpec, query, destination);
        this.authenticator = authenticator;

    }

    /**
     * Creates a new instance of WorkbenchHttpClientChannel.
     *
     * @param urlSpec       The base URL for the request
     * @param authenticator a ColonyHttpAuthenticator instance
     * @param query         a Map of query parameters to be added to the URL
     */
    public WorkbenchHttpClientChannel(String urlSpec,
                                      HttpAuthenticator authenticator,
                                      Map query, OutputStream destination,
                                      String expectedContentType) {
        super(urlSpec, query, destination, expectedContentType);
        this.authenticator = authenticator;

    }
    /**
     * noop implementation, can be overridden.
     */
    protected void postMakeRequest() {
    }

    /**
     *
     * @return
     */
    protected RequestEntity getRequestEntity(PostMethod method) {
        return null;
    }

    protected boolean isPostMethod() {
        return false;
    }

    protected boolean doAuthentication(HttpMethod origMethod) throws HttpClientException {
        logger.debug("doAuthentication called");
        HttpState state = ClientState.getHttpState();
        getHttpClient().setState(state);


        //check that the state has a workbench session
        URL reqUrl = getRequestURL();
        logger.debug("calling authenticator");
        if (!authenticator.authenticate(reqUrl, getHttpClient())) {
            ClientState.resetHttpState();
            throw new AuthorizationFailureException("Unable to authenticate user: " + authenticator.getUsername() );
        }


        return true;
    }

    protected boolean needsReAuthentication(int resultCode, HttpMethod method) {
        return authenticator.needsReAuthentication(resultCode, method);
    }
}
