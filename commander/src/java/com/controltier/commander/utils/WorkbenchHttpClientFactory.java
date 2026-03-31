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
 * ColonyHttpClientFactory.java
 * 
 * User: greg
 * Created: Jan 14, 2005 4:44:58 PM
 * $Id: WorkbenchHttpClientFactory.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.controltier.commander.utils;


import org.apache.commons.httpclient.methods.ByteArrayRequestEntity;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.RequestEntity;

import java.util.Map;


/**
 * WorkbenchHttpClientFactory creates instances of {@link WorkbenchHttpClient}.
 * The default implementation of WorkbenchHttpClientFactory can be obtained by the {@link #getInstance()} method.
 * A different implementation can be installed at runtime by the {@link #setInstance(WorkbenchHttpClientFactory)} method,
 * and that instance will be returned by {@link #getInstance()} .
 * <br>
 * Once a factory is obtained, the {@link #getColonyHttpClient(String, String, String, java.util.Map, com.networkgps.itnav.colony.Marshallable) getCommanderHttpClient}
 * method will return a {@link CommanderHttpClient} instance.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public abstract class WorkbenchHttpClientFactory {

    private static WorkbenchHttpClientFactory instance;

    /**
     * Default factory, which creates a ColonyHttpClientChannel and uses the DefaultFormAuthenticator
     */
    private static class Default extends WorkbenchHttpClientFactory {
        public WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                    String username,
                                                    String password,
                                                    Map query) {

            return new WorkbenchHttpClientChannel(urlSpec, new DefaultFormAuthenticator(username, password), query);

        }

        public WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                        Map query,
                                                        final byte[] postData) {

            return getWorkbenchHttpClient(urlSpec, username, password, query, new ByteArrayRequestEntity(postData));
        }

        public WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                        Map query,
                                                        final RequestEntity postData) {

            return new WorkbenchHttpClientChannel(urlSpec, new DefaultFormAuthenticator(username, password), query) {
                protected RequestEntity getRequestEntity(PostMethod method) {
                    return postData;
                }

                protected boolean isPostMethod() {
                    return true;
                }
            };
        }

    }

    /**
     * Get the Factory instance.
     *
     * @return
     */
    public synchronized static WorkbenchHttpClientFactory getInstance() {
        if (null == instance) {
            instance = new Default();
        }
        return instance;
    }

    /**
     * Set the factory instance to use.  Default factory is used if not set.
     *
     * @param factory
     */
    public synchronized static void setInstance(WorkbenchHttpClientFactory factory) {
        instance = factory;
    }

    /**
     * Get a WorkbenchHttpClient from the parameters for a GET request.
     *
     * @param urlSpec
     * @param username username
     * @param password password
     * @param query map of query (url) parameters (for GET)
     *
     * @return
     */
    public abstract WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                         String username,
                                                         String password,
                                                         Map query);

    /**
     * Get a WorkbenchHttpClientChannel which uses a POST request.
     * @param urlSpec       url
     * @param username username
     * @param password password
     * @param query         query params
     * @param postData      data for the body of the POST request.
     *
     * @return a WorkbenchHttpClientChannel instance
     */
    public abstract WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                               String username,
                                                               String password,
                                                             Map query,
                                                             final byte[] postData);

    /**
     * Get a WorkbenchHttpClientChannel which uses a POST request.
     *
     * @param urlSpec       url
     * @param username username
     * @param password password
     * @param query         query params
     * @param postData      a RequestEntity for the body of the POST request.
     *
     * @return a WorkbenchHttpClientChannel instance
     */
    public abstract WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                               String username,
                                                               String password,
                                                                      Map query,
                                                                      RequestEntity postData);



}
