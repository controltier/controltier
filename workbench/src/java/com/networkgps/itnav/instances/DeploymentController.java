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
 * DeploymentController.java
 * 
 * User: greg
 * Created: Jul 19, 2004 2:29:09 PM
 * $Id: DeploymentController.java 9659 2010-01-09 23:24:18Z ahonor $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;


/**
 * DeploymentController sets the DeploymentController for a particular deployment
 * 
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9659 $
 */
public class DeploymentController extends Bean {

    public Object go() throws Exception {
        if (null == getMaprefUri()) {
            throw new ParameterException("MaprefUri not set");
        }
        if (null == getFrameworkProject()) {
            throw new ParameterException("FrameworkProject not set");
        }
        Bean form = Access.setDeploymentController(this,
                                                   getContext().getUserName(),
                                                   getDeploymentEntity().getComment());

        ProcessResult res = new ProcessResultBase(form);
        res.setName("instanceForm");
        res.setScope("request");
        return res;
    }
}
