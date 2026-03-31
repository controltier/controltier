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
 * BasicAuthenticator.java
 * 
 * User: greg
 * Created: Jan 14, 2005 6:33:22 PM
 * $Id: BasicAuthenticator.java 8473 2008-07-23 17:40:15Z gschueler $
 */
package com.controltier.commander.utils;


import org.apache.commons.httpclient.Credentials;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.HttpState;
import org.apache.commons.httpclient.UsernamePasswordCredentials;
import org.apache.commons.httpclient.auth.AuthScope;

import java.net.URL;


/**
 * BasicAuthenticator uses HTTP Basic authentication to log in to workbench.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8473 $
 */
class BasicAuthenticator implements HttpAuthenticator {

    private String username;
    private String password;

    BasicAuthenticator(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public boolean authenticate(URL reqUrl, HttpClient client) throws HttpClientException {
        AuthScope scope = new AuthScope(reqUrl.getHost(), reqUrl.getPort(), "Workbench");
        Credentials creds = new UsernamePasswordCredentials(getUsername(), getPassword());
        client.getParams().setAuthenticationPreemptive(true);
        if (client.getState().getCredentials(scope) == null) {
            client.getState().setCredentials(scope, creds);
        }
        return true;
    }

    public String getUsername() {
        return username;
    }

    public boolean needsReAuthentication(int resultCode, HttpMethod method) {
        if (resultCode >= 300 && resultCode < 400) {
            HttpState state = ClientState.resetHttpState();
            return true;
        }
        return false;
    }

    private String getPassword() {
        return password;
    }
}
