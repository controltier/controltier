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
* TypeXMLHandlerGeneratorException.java
* 
* User: greg
* Created: Feb 7, 2008 1:15:58 PM
* $Id$
*/
package com.controltier.shared.convert;

/**
 * TypeXMLHandlerGeneratorException is thrown by TypeXMLHandlerGenerator
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class TypeXMLHandlerGeneratorException extends Exception {
    public TypeXMLHandlerGeneratorException() {
        super();
    }

    public TypeXMLHandlerGeneratorException(String msg) {
        super(msg);
    }

    public TypeXMLHandlerGeneratorException(Exception cause) {
        super(cause);
    }

    public TypeXMLHandlerGeneratorException(String msg, Exception cause) {
        super(msg, cause);
    }
}
