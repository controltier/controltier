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
 * ModuleList.java
 * 
 * User: greg
 * Created: Jul 19, 2004 3:23:40 PM
 * $Id: ModuleList.java 9659 2010-01-09 23:24:18Z ahonor $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;

import java.util.Collection;


/**
 * ModuleList creates a list of the modules for the current project in the workbench context.
 * 
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9659 $
 */
public class ModuleList extends Bean {
    public Object go() throws Exception {
        if (null == getFrameworkProject()) {
            throw new ParameterException("FrameworkProject not set");
        }
        Collection c = new com.networkgps.mbuilder.Access(getFrameworkProject()).listModules();

        ProcessResult p = new ProcessResultBase();
        p.setData(c);
        p.setName("MODULE_LIST");
        p.setAggregate(false);
        p.setScope("request");
        return p;
    }
}
