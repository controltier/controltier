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
 * ColonyClientState.java
 * 
 * User: greg
 * Created: Jan 13, 2005 3:50:32 PM
 * $Id: ClientState.java 5690 2006-01-14 20:22:27Z connary_scott $
 */
package com.controltier.commander.utils;


import org.apache.commons.httpclient.HttpState;

import java.util.HashMap;


/**
 * ClientState manages a map of HttpStates, allowing CommanderHttpClientChannel to re-use
 * an existing client session without logging in again.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5690 $
 */
public class ClientState {
    private ClientState() {

    }

    private static HashMap httpStates = new HashMap();

    /**
     * Get the HTTP State object for the current thread
     */
    public synchronized static HttpState getHttpState() {
        return getState(Thread.currentThread());
    }

    /**
     * Reset the HTTP State object for the current thread
     */
    public synchronized static HttpState resetHttpState() {
        httpStates.remove(Thread.currentThread());
        return getHttpState();
    }

    private static HttpState getState(Thread t) {
        if (httpStates.containsKey(t)) {
            return (HttpState) httpStates.get(t);
        } else {
            HttpState hs = new HttpState();
            setState(t, hs);
            return hs;
        }
    }

    private static void setState(Thread t, HttpState state) {
        httpStates.put(t, state);
    }
}
