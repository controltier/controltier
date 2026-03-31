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
* GenerateYAWL.java
* 
* User: greg
* Created: Sep 23, 2008 10:56:23 AM
* $Id$
*/
package com.networkgps.itnav.instances;

import org.apache.commons.scaffold.lang.ResourceException;

import java.util.*;


/**
 * GenerateYAWL is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class GenerateYAWL extends Bean{
    private String commandName;
    public Object go() throws Exception {
        validProject();
        validMaprefUri();
        if(null==getCommandName() || "".equals(getCommandName())) {
            throw new ResourceException("commandName is required");
        }
        Access.generateYAWL(this);
        return null;
    }

    public String getCommandName() {
        return commandName;
    }

    public void setCommandName(String commandName) {
        this.commandName = commandName;
    }
}
