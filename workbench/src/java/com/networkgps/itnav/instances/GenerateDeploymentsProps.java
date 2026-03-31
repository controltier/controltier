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
 * GenerateDeploymentsProps.java
 * 
 * User: greg
 * Created: Sep 27, 2005 2:36:24 PM
 * $Id: GenerateDeploymentsProps.java 9654 2010-01-08 20:46:10Z ahonor $
 */
package com.networkgps.itnav.instances;





/**
 * GenerateDeploymentsProps process bean merely calls Access.generateDeploymentsProperties
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9654 $
 */
public class GenerateDeploymentsProps extends Bean{
    public Object go() throws Exception {
        validProject();

        Access.fireNodeUpdated(getProject());
        addColonyResponse(Boolean.TRUE, "resources.properties updated");
        
        return null;
    }
}
