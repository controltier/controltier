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
 * JobcenterHttpClientFactory.java
 * 
 * User: greg
 * Created: Jan 14, 2005 4:44:58 PM
 * $Id: JobcenterHttpClientFactory.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.controltier.commander.utils;


import java.io.File;
import java.io.OutputStream;
import java.util.Map;


/**
 * JobcenterHttpClientFactory creates instances of {@link com.controltier.commander.utils.JobcenterHttpClient}. The
 * default implementation of JobcenterHttpClientFactory can be obtained by the {@link #getInstance()} method. A
 * different implementation can be installed at runtime by the {@link #setInstance(com.controltier.commander.utils.JobcenterHttpClientFactory)}
 * method, and that instance will be returned by {@link #getInstance()} . <br> Once a factory is obtained, the {@link
 * #getJobcenterHttpClient(String, String, String, String, java.util.Map)}  getJobcenterHttpClient} method will return a
 * {@link com.controltier.commander.utils.JobcenterHttpClient} instance.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 * @see <a href="http://open.controltier.org/JobCenter/index.html">Jobcenter Project Page</a>
 */
public abstract class JobcenterHttpClientFactory {

    private static JobcenterHttpClientFactory instance;

    /**
     * Default factory, which creates a JobcenterHttpClientChannel and uses the JobcenterFormAuthenticator
     */
    private static class Default extends JobcenterHttpClientFactory {
        public JobcenterHttpClient getJobcenterHttpClient(final String urlSpec,
                                                          final String basePath,
                                                          final String username,
                                                          final String password,
                                                          final Map query) {

            return new JobcenterHttpClientChannel(urlSpec,
                                                  new JobcenterFormAuthenticator(basePath, username, password),
                                                  query);

        }

        public JobcenterHttpClient getJobcenterHttpClient(final String urlSpec,
                                                          final String basePath,
                                                          final String username,
                                                          final String password,
                                                          final Map query,
                                                          final File uploadFile,
                                                          final String fileparam) {

            return new JobcenterHttpClientChannel(urlSpec,
                                                  new JobcenterFormAuthenticator(basePath, username, password),
                                                  query,
                                                  uploadFile, fileparam);

        }

        public JobcenterHttpClient getJobcenterHttpClient(final String urlSpec,
                                                          final String basePath,
                                                          final String username,
                                                          final String password,
                                                          final Map query,
                                                          final File uploadFile,
                                                          final String fileparam,
                                                          final OutputStream destination,
                                                          final String expectedContentType) {

            return new JobcenterHttpClientChannel(urlSpec,
                                                  new JobcenterFormAuthenticator(basePath, username, password),
                                                  query,
                                                  uploadFile,
                                                  fileparam,
                                                  destination,
                                                  expectedContentType);

        }

        public JobcenterHttpClient getJobcenterHttpClient(final String urlSpec,
                                                          final String basePath,
                                                          final String username,
                                                          final String password,
                                                          final Map query,
                                                          final OutputStream destination,
                                                          final String expectedContentType) {

            return new JobcenterHttpClientChannel(urlSpec,
                                                  new JobcenterFormAuthenticator(basePath, username, password),
                                                  query,
                                                  destination,
                                                  expectedContentType);

        }

    }

    /**
     * Get the Factory instance.
     *
     * @return instance of the Factory
     */
    public synchronized static JobcenterHttpClientFactory getInstance() {
        if (null == instance) {
            instance = new Default();
        }
        return instance;
    }

    /**
     * Set the factory instance to use.  Default factory is used if not set.
     *
     * @param factory the factory
     */
    public synchronized static void setInstance(final JobcenterHttpClientFactory factory) {
        instance = factory;
    }

    /**
     * Get a JobcenterHttpClient from the parameters.
     *
     * @param urlSpec  URL to request
     * @param basePath base context path on the server for the Jobcenter application
     * @param username username to user
     * @param password password to use
     * @param query    query parameters to add to the request
     *
     * @return JobcenterHttpClient instance
     */
    public abstract JobcenterHttpClient getJobcenterHttpClient(String urlSpec,
                                                               String basePath,
                                                               String username,
                                                               String password,
                                                               Map query
    );


    /**
     * Get a JobcenterHttpClient from the parameters.
     *
     * @param urlSpec    URL to request
     * @param basePath   base context path on the server for the Jobcenter application
     * @param username   username to user
     * @param password   password to use
     * @param query      query parameters to add to the request
     * @param uploadFile file to upload
     * @param fileparam  name of the file upload parameter
     *
     * @return JobcenterHttpClient instance
     */
    public abstract JobcenterHttpClient getJobcenterHttpClient(String urlSpec,
                                                               String basePath,
                                                               String username,
                                                               String password,
                                                               Map query,
                                                               File uploadFile,
                                                               String fileparam);

    /**
     * Get a JobcenterHttpClient from the parameters.
     *
     * @param urlSpec             URL to request
     * @param basePath            base context path on the server for the Jobcenter application
     * @param username            username to user
     * @param password            password to use
     * @param query               query parameters to add to the request
     * @param uploadFile          file to upload
     * @param fileparam           name of the file upload parameter
     * @param destination         an OutputStream to which to write the result data
     * @param expectedContentType the content type expected.  if the type does not match, no data is written to the
     *                            outputstream.  if null, any type is allowed.
     *
     * @return JobcenterHttpClient instance
     */
    public abstract JobcenterHttpClient getJobcenterHttpClient(String urlSpec,
                                                               String basePath,
                                                               String username,
                                                               String password,
                                                               Map query,
                                                               File uploadFile,
                                                               String fileparam,
                                                               OutputStream destination,
                                                               String expectedContentType);

    /**
     * Get a JobcenterHttpClient from the parameters.
     *
     * @param urlSpec             URL to request
     * @param basePath            base context path on the server for the Jobcenter application
     * @param username            username to user
     * @param password            password to use
     * @param query               query parameters to add to the request
     * @param destination         an OutputStream to which to write the result data
     * @param expectedContentType the content type expected.  if the type does not match, no data is written to the
     *                            outputstream.  if null, any type is allowed.
     *
     * @return JobcenterHttpClient instance
     */
    public abstract JobcenterHttpClient getJobcenterHttpClient(String urlSpec,
                                                               String basePath,
                                                               String username,
                                                               String password,
                                                               Map query,
                                                               OutputStream destination,
                                                               String expectedContentType);


}