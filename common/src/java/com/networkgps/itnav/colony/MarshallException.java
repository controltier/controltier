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
 * MarshallException.java
 *
 * Created on December 16, 2003, 3:13 PM
 * $Id: MarshallException.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony;

/**
 * An exception during marshall/unmarshall process.
 * @author  greg
 */
public class MarshallException extends java.lang.Exception {
    
    /**
     * Creates a new instance of <code>MarshallException</code> without detail message.
     */
    public MarshallException() {
    }
    
    
    /**
     * Constructs an instance of <code>MarshallException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public MarshallException(String msg) {
        super(msg);
    }

    public MarshallException(Throwable throwable) {
        super(throwable);
    }

    public MarshallException(String s, Throwable throwable) {
        super(s, throwable);
    }
}
