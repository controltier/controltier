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
* CtlIntegrationException.java
* 
* User: greg
* Created: Oct 19, 2007 5:46:57 PM
* $Id$
*/
package org.opendepo.services.cmdr;


/**
 * CtlIntegrationException occurs during problems with ctl integration
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class CtlIntegrationException extends Exception{
    public CtlIntegrationException() {
        super();
    }

    public CtlIntegrationException(String s) {
        super(s);
    }

    public CtlIntegrationException(String s, Throwable throwable) {
        super(s, throwable);
    }

    public CtlIntegrationException(Throwable throwable) {
        super(throwable);
    }
}
