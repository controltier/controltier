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
 * CnetTasksFacility.java
 * 
 * User: greg
 * Created: Aug 18, 2004 12:39:13 PM
 * $Id: C1TasksFacility.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.tasks.client1;


import org.opendepo.depo.DepoException;
import org.opendepo.services.metadata.DeltaContext;
import org.opendepo.services.metadata.WorkbenchPluginException;
import org.opendepo.services.tasks.TasksFacility;


/**
 * CnetTasksFacility is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class C1TasksFacility {
    /**
     * Retrieve a read-only instance of CnetTasksService
     *
     * @param project
     *
     * @return
     *
     * @throws DepoException
     * @throws WorkbenchPluginException
     */
    public static C1TasksService instance(String project) throws DepoException, WorkbenchPluginException {
        return new DefaultC1TasksService(TasksFacility.instance(project));
    }

    /**
     * Retrieve an instance of CnetTasksService
     *
     * @param project
     * @param ctx
     *
     * @return
     *
     * @throws DepoException
     * @throws WorkbenchPluginException
     */
    public static C1TasksService instance(String project, DeltaContext ctx) throws DepoException,
                                                                                   WorkbenchPluginException {
        return new DefaultC1TasksService(TasksFacility.instance(project, ctx));
    }
}
