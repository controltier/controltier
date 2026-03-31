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
* ReportsQueryException.java
* 
* User: greg
* Created: Mar 21, 2007 4:25:59 PM
* $Id: ReportsQueryException.java 6975 2007-03-23 21:31:17Z gschueler $
*/
package org.opendepo.services.correlation;

/**
 * ReportsQueryException is an exception in the Reports Query API
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6975 $
 */
public class ReportsQueryException extends Exception {

    public ReportsQueryException() {
        super();
    }

    public ReportsQueryException(String string, Throwable throwable) {
        super(string, throwable);
    }

    public ReportsQueryException(Throwable throwable) {
        super(throwable);
    }

    public ReportsQueryException(String s) {
        super(s);
    }
}
