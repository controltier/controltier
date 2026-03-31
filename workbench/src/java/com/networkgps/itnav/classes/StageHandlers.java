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
 * StageHandlers.java
 * 
 * User: greg
 * Created: Aug 2, 2004 11:43:57 AM
 * $Id: StageHandlers.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;


/**
 * input: project, resourceType
 * StageHandlers stages handlers to the DAV share.  If not all submodules are staged, then the
 * process bean returns the "submodules" forward.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class StageHandlers extends Bean {
    public Object go() throws Exception {
        validProject();
        validResourceType();
        com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(getProject(),
                                                                              getContext().getUserName(),
                                                                              "Staging Handlers");
        com.networkgps.mbuilder.Bean bean = a.getModule(getResourceType());
        if(bean.isAllCleanSubmodules()){
            a.generateAndStageHandlers(bean);
            a.redeployIntegrationModule(bean.getModuleName());
            a.forgetModule(bean);
            
        }else{
            ProcessResult res = new ProcessResultBase("submodules");
            res.setDispatch("submodules");
            res.setScope("request");
            return res;
        }


        com.networkgps.mbuilder.Bean res = a.getModule(bean);
        addToRequest("moduleForm", res);
        return null;
    }
}
