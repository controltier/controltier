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
* JobcenterBaseTask.java
* 
* User: greg
* Created: Jul 24, 2008 2:38:36 PM
* $Id$
*/
package com.controltier.commander.tasks.jobcenter;

import com.controltier.commander.services.ServerService;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.utils.WebserviceResponse;
import com.controltier.ctl.CtlException;
import org.apache.tools.ant.Project;
import org.dom4j.Document;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;


/**
 * JobcenterBaseTask is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public abstract class JobcenterTaskBase extends CommanderTaskBase {
    private URL ctlcenterUrl;
    private String username;
    private String password;

    public void validateAttributes() {
        if (null == this.getResultproperty()) {
            throw new CtlException("resultproperty attribute not set");
        }
        if (null == getCtlcenterUrl()) {
            throw new CtlException("ctlcenterUrl attribute is required");
        }
        if (null == username || "".equals(getUsername().trim())) {
            throw new CtlException("username is required");
        }
        if (null == password || "".equals(getPassword())) {
            throw new CtlException("password is required");
        }
    }
    /**
     * Make the request to the ItNav workbench.
     *
     * @param urlPath     the path for the request
     * @param queryParams any query parameters
     * @param uploadFile  a file to upload with the request.
     *
     * @return parsed XML document, or null
     *
     * @throws com.controltier.ctl.CtlException
     *          if an error occurs
     */
    public Document makeJobcenterRequest(final String urlPath, final Map queryParams, final File uploadFile)
        throws CtlException {
        return makeJobcenterRequest(urlPath, queryParams, uploadFile, null);
    }

    /**
     * Make the request to the ItNav workbench.
     *
     * @param urlPath     the path for the request
     * @param queryParams any query parameters
     * @param uploadFile  a file to upload with the request.
     *
     * @return parsed XML document, or null
     *
     * @throws com.controltier.ctl.CtlException
     *          if an error occurs
     */
    public Document makeJobcenterRequest(final String urlPath, final Map queryParams, final File uploadFile, final String method)
        throws CtlException {
//        final Framework framework = Framework.getInstanceOrCreate(getProject());
//        String username = framework.getProperty("framework.server.username");
//        String password = framework.getProperty("framework.server.password");

        final String pass = this.getPassword();
        final String user = this.getUsername();
        final String serverurl = this.getCtlcenterUrl().toExternalForm();
        final Document resultDoc;
        WebserviceResponse hc = null;
        try {
            hc = new ServerService(new ServerService.WebConnectionParameters(){
                public String getPassword() {
                    return pass;
                }

                public String getUsername() {
                    return user;
                }

                public String getServerUrl() {
                    return serverurl;
                }
            }).makeJobcenterRequest(urlPath, queryParams, uploadFile, method);
        } catch (MalformedURLException e) {
            throw new CtlException("Error making server request to " + getCtlcenterUrl() + ": " + e.getMessage(), e);
        }
        final String resultMessage = hc.getResponseMessage();
        if (!hc.isValidResponse() || hc.isErrorResponse()) {
            if (hc.hasResultDoc()) {
                getProject().log("error, but doc not null: " + hc.getResultDoc().getClass(), Project.MSG_DEBUG);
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
                throw new CtlException("Response for server request was invalid. Response message: " + resultMessage);
            }
        } else {
            resultDoc = hc.getResultDoc();

        }
        return resultDoc;
    }

    public URL getCtlcenterUrl() {
        return ctlcenterUrl;
    }

    public void setCtlcenterUrl(URL ctlcenterUrl) {
        this.ctlcenterUrl = ctlcenterUrl;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
