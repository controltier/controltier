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
 * ColonyHttpAuthenticator.java
 * 
 * User: greg
 * Created: Jan 14, 2005 5:05:47 PM
 * $Id: HttpAuthenticator.java 8473 2008-07-23 17:40:15Z gschueler $
 */
package com.controltier.commander.utils;


import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethod;

import java.net.URL;


/**
 * ColonyHttpAuthenticator is the interface for an authentication module for use by a {@link CommanderHttpClient} instance.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8473 $
 */
public interface HttpAuthenticator {
    /**
     * Authenticate the client http state so that the colony requests can be made.
     *
     * @param reqUrl URL requested for colony
     * @param client HttpClient instance
     *
     * @return true if authentication succeeded.
     *
     * @throws HttpClientException
     */
    boolean authenticate(URL reqUrl, HttpClient client) throws HttpClientException;

    /**
     * Gets the user login name used when instantiating the authenticator
     * @return Login name
     */
    String getUsername();

    /**
     * Return true if the result from the get method indicates re-authentication is needed
     * @param resultCode result code
     * @param method request
     * @return true if re-authentication is needed
     */
    boolean needsReAuthentication(int resultCode, HttpMethod method);
}
