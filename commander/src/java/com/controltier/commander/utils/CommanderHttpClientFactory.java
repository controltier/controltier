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
 * $Id: CommanderHttpClientFactory.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.controltier.commander.utils;


import com.networkgps.itnav.colony.Marshallable;

import java.io.File;
import java.io.OutputStream;
import java.util.Map;


/**
 * CommanderHttpClientFactory creates instances of {@link CommanderHttpClient}.
 * The default implementation of CommanderHttpClientFactory can be obtained by the {@link #getInstance()} method.
 * A different implementation can be installed at runtime by the {@link #setInstance(CommanderHttpClientFactory)} method,
 * and that instance will be returned by {@link #getInstance()} .
 * <br>
 * Once a factory is obtained, the {@link #getCommanderHttpClient(String, String, String, java.util.Map, com.networkgps.itnav.colony.Marshallable) getCommanderHttpClient}
 * method will return a {@link CommanderHttpClient} instance.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public abstract class CommanderHttpClientFactory {

    private static CommanderHttpClientFactory instance;

    /**
     * Default factory, which creates a ColonyHttpClientChannel and uses the DefaultFormAuthenticator
     */
    private static class Default extends CommanderHttpClientFactory {
        public CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                    String username,
                                                    String password,
                                                    Map query,
                                                    Marshallable bean) {

            return new CommanderHttpClientChannel(urlSpec, new DefaultFormAuthenticator(username, password), query, bean);

        }

        public CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                          Map query,
                                                          Marshallable bean,
                                                          File uploadFile) {

            return new CommanderHttpClientChannel(urlSpec,
                                                  new DefaultFormAuthenticator(username, password),
                                                  query,
                                                  bean, uploadFile);

        }

        public CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                          Map query,
                                                          Marshallable bean,
                                                          File uploadFile,
                                                          OutputStream destination,
                                                          String expectedContentType) {

            return new CommanderHttpClientChannel(urlSpec,
                                                  new DefaultFormAuthenticator(username, password),
                                                  query,
                                                  bean,
                                                  uploadFile,
                                                  destination,
                                                  expectedContentType);

        }
        public CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                          Map query,
                                                          Marshallable bean,
                                                          OutputStream destination,
                                                          String expectedContentType) {

            return new CommanderHttpClientChannel(urlSpec,
                                                  new DefaultFormAuthenticator(username, password),
                                                  query,
                                                  bean,
                                                  destination,
                                                  expectedContentType);

        }

        public WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                          Map query) {

            return new WorkbenchHttpClientChannel(urlSpec,
                                                  new DefaultFormAuthenticator(username, password),
                                                  query);

        }

        public WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                          Map query,
                                                          OutputStream destination) {

            return new WorkbenchHttpClientChannel(urlSpec,
                                                  new DefaultFormAuthenticator(username, password),
                                                  query,
                                                  destination);

        }

        public WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                          String username,
                                                          String password,
                                                          Map query,
                                                          OutputStream destination,
                                                          String expectedContentType) {

            return new WorkbenchHttpClientChannel(urlSpec,
                                                  new DefaultFormAuthenticator(username, password),
                                                  query,
                                                  destination, expectedContentType);

        }
    }

    /**
     * Get the Factory instance.
     *
     * @return
     */
    public synchronized static CommanderHttpClientFactory getInstance() {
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
    public synchronized static void setInstance(CommanderHttpClientFactory factory) {
        instance = factory;
    }

    /**
     * Get a ColonyHttpClient from the parameters.
     *
     * @param urlSpec
     * @param username
     * @param password
     * @param query
     * @param bean
     *
     * @return
     */
    public abstract CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                         String username,
                                                         String password,
                                                         Map query,
                                                         Marshallable bean);

    /**
     * Get a ColonyHttpClient from the parameters.
     *
     * @param urlSpec
     * @param username
     * @param password
     * @param query
     * @param bean
     * @param uploadFile file to upload
     *
     * @return
     */
    public abstract CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                      String username,
                                                      String password,
                                                      Map query,
                                                      Marshallable bean,
                                                      File uploadFile) ;

    /**
     * Get a ColonyHttpClient from the parameters.
     *
     * @param urlSpec
     * @param username
     * @param password
     * @param query
     * @param bean
     * @param uploadFile          file to upload
     * @param destination         an OutputStream to which to write the result data
     * @param expectedContentType the content type expected.  if the type does not match, no data is written to the
     *                            outputstream.  if null, any type is allowed.
     *
     * @return
     */
    public abstract CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                      String username,
                                                      String password,
                                                      Map query,
                                                      Marshallable bean,
                                                      File uploadFile,
                                                      OutputStream destination,
                                                      String expectedContentType) ;
    /**
     * Get a ColonyHttpClient from the parameters.
     *
     * @param urlSpec
     * @param username
     * @param password
     * @param query
     * @param bean
     * @param destination         an OutputStream to which to write the result data
     * @param expectedContentType the content type expected.  if the type does not match, no data is written to the
     *                            outputstream.  if null, any type is allowed.
     *
     * @return
     */
    public abstract CommanderHttpClient getCommanderHttpClient(String urlSpec,
                                                               String username,
                                                               String password,
                                                               Map query,
                                                               Marshallable bean,
                                                               OutputStream destination,
                                                               String expectedContentType);

    /**
     * Get a simple Workbench HTTP client.
     * @param urlSpec
     * @param username
     * @param password
     * @param query
     * @return
     */
    public abstract WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                      String username,
                                                      String password,
                                                      Map query);

    /**
     * Get a simple Workbench HTTP client
     * @param urlSpec
     * @param username
     * @param password
     * @param query
     * @param destination an OutputStream to which to write the result data
     * @return
     */
    public abstract WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                      String username,
                                                      String password,
                                                      Map query,
                                                      OutputStream destination);

    /**
     * Get a simple Workbench HTTP client
     *
     * @param urlSpec
     * @param username
     * @param password
     * @param query
     * @param destination an OutputStream to which to write the result data
     * @param expectedContentType the content type expected.  if the type does not match, no data is
     * written to the outputstream.  if null, any type is allowed.
     *
     * @return
     */
    public abstract WorkbenchHttpClient getWorkbenchHttpClient(String urlSpec,
                                                               String username,
                                                               String password,
                                                               Map query,
                                                               OutputStream destination,
                                                               String expectedContentType);
}
