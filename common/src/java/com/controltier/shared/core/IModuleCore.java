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
* IModuleCore.java
* 
* User: greg
* Created: Sep 17, 2008 3:12:28 PM
* $Id$
*/
package com.controltier.shared.core;

import java.util.Collection;


/**
 * IModuleCore is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface IModuleCore {
    Collection getCommands();

    String getName();

    String getDescription();


    /** return the module transforms directory. */
    public String getXformsDir();

    /** return true if the module will notify on failure. */
    public boolean isNotifyOnFailure();

    /** return the email address to send notifications */
    public String getNotifyEmail();

    /** return the direction constraint value */
    public String getDirectionConstraint();

    /** return the proximity constraint */
    public int getProximityConstraint();

    /** return a string for the logger name */
    public String getLoggerName();

    /**
     * Return a command name for the given URI
     * @param cmdUri
     * @return
     */
    public String getCommandNameForUri(String cmdUri);
}
