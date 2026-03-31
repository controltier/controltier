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

package com.networkgps.itnav.colony.wrap;


import java.util.List;


/**
 * ControlTier Software Inc. User: alexh Date: Jul 15, 2004 Time: 4:14:45 PM
 */
public interface IModuleEnt extends IResourceEnt {

    /**
     * Getter for property commands.
     *
     * @return Value of property commands.
     */
    public List getCommands();

    /**
     * Setter for property commands.
     *
     * @param resources New value of property commands.
     */
    public void setCommands(List resources);

    public String getBasedir();

    public void setBasedir(String dir);

    public boolean useCommandsAsDefaults();

    public void setUseCommandsAsDefaults(boolean b);

    public String getLoggerName();

    public int getProximityConstraint();

    public String getDirectionConstraint();


}
