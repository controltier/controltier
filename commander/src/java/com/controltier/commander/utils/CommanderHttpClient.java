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
 * ColonyHttpClient.java
 * 
 * User: greg
 * Created: Jan 14, 2005 4:44:40 PM
 * $Id: CommanderHttpClient.java 5690 2006-01-14 20:22:27Z connary_scott $
 */
package com.controltier.commander.utils;


import com.networkgps.itnav.colony.Marshallable;


/**
 * ColonyHttpClient is the interface for making Colony requests to workbench.
 * Once an instance has been obtained via a {@link CommanderHttpClientFactory} instance, then the {@link #makeRequest()}
 * method can be called, and the response evaluated.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5690 $
 */
public interface CommanderHttpClient extends WorkbenchHttpClient{

    /**
     * true if the response was an error message
     */
    boolean isErrorResponse();

    /**
     * return true if the resultbean was present
     */
    boolean hasResultBean();

    /**
     * return a result bean if it was unmarshalled successfully. return null otherwise or if none was received.
     */
    Marshallable getResultBean();

    /**
     * is the response valid
     */
    boolean isValidResponse();

    /**
     * return a response message
     */
    String getResponseMessage();

}
