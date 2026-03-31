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
 * RenderCmd.java
 * 
 * User: greg
 * Created: Jun 22, 2004 3:41:28 PM
 * $Id: RenderCmd.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;


/**
 * input: project, resourceType, moduleBean.commandUri
 * Configures the moduleBean to select a certain command.
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9673 $
 */
public class RenderCmd extends Bean {


    public Object go() throws Exception {
        validProject();
        validResourceType();
        if(null==getModuleBean()){
            throw new ResourceException("moduleBean is null");
        }
        getModuleBean().validCommandUri();
        String cmdUri = getModuleBean().getCommandUri();
        Bean res = Access.getCls(this);
        res.getModuleBean().configureCommand(cmdUri);


        addToRequest("clsForm", res);
        addToRequest("moduleForm", res.getModuleBean());
        return null;
    }
}


