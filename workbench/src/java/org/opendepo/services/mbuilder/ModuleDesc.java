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
 * ModuleDesc.java
 * 
 * User: greg
 * Created: Jun 24, 2004 2:43:36 PM
 * $Id: ModuleDesc.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.mbuilder;

/**
 * ModuleDesc is a descriptor of a Module.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface ModuleDesc {
    /**
     * return the module name.
     */
    public String getName();

    /**
     * return the module description.
     */
    public String getDescription();

    /**
     * return the module transforms directory.
     */
    public String getXformsDir();

    /**
     * return true if the module will notify on failure.
     */
    public boolean isNotifyOnFailure();
    
    /**
     * return the email address to send notifications
     */
    public String getNotifyEmail();

    /**
     * return the direction constraint value
     */
    public String getDirectionConstraint();

    /**
     * return the proximity constraint
     */
    public int getProximityConstraint();

    /**
     * return a string for the logger name
     */
    public String getLoggerName();
}
