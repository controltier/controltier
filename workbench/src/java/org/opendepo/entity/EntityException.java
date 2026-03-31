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
 * EntityException.java
 *
 * Created on September 12, 2003, 3:47 PM
 * $Id: EntityException.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.entity;

/**
 * Exception with Entity classes
 * @author  greg
 */
public class EntityException extends java.lang.Exception {
    
    /**
     * Creates a new instance of <code>EntityException</code> without detail message.
     */
    public EntityException() {
    }
    
    
    /**
     * Constructs an instance of <code>EntityException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public EntityException(String msg) {
        super(msg);
    }
    
    
    /**
     * Constructs an instance of <code>EntityException</code> with the specified detail message.
     * @param msg the detail message.
     */
    public EntityException(String msg, Exception exc) {
        super(msg + ": "+exc.toString());
    }
    
    public EntityException(Exception exc){
        super(exc.toString());
    }
}
