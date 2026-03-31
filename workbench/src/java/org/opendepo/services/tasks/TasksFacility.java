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
 * TasksFacility.java
 * 
 * User: greg
 * Created: Aug 13, 2004 4:00:59 PM
 * $Id: TasksFacility.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.tasks;


import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.services.metadata.DeltaContext;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;


/**
 * TasksFacility is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public class TasksFacility {
    private TasksFacility() {
    }

    /**
     * Return a {@link TasksMapStrategy} for interacting with the Module model.
     *
     * @param project The project name
     * @param ctx     the change context
     *
     * @return the TasksMapStrategy
     *
     * @throws WorkbenchPluginException if there is a problem with the TasksPlugin
     * @throws DepoException            if there is a problem with the knowledge map
     */
    public static TasksMapStrategy instance(String project) throws WorkbenchPluginException,
                                                                   DepoException {
        return instance(project, new DeltaContext() {
            public String getAuthor() { return "NONE";}

            public String getComment() { return "NONE";}
        });
    }

    /**
     * Return a {@link TasksMapStrategy} for interacting with the Module model.
     *
     * @param project The project name
     * @param ctx     the change context
     *
     * @return the TasksMapStrategy
     *
     * @throws WorkbenchPluginException if there is a problem with the TasksPlugin
     * @throws DepoException            if there is a problem with the knowledge map
     */
    public static TasksMapStrategy instance(String project, DeltaContext ctx) throws WorkbenchPluginException,
                                                                                     DepoException {


        TasksPlugin plugin = (TasksPlugin) Workbench.getPlugin(TasksPlugin.PLUGIN_NAME);
        if (null == plugin) {
            throw new WorkbenchPluginException("The Mbuilder plugin was not registered with Workbench");
        }
        return plugin.getTasksMapStrategy(project, ctx);
    }


    /**
     * Return a {@link TasksMapStrategy} for interacting with the Module model.
     *
     * @param project The project name
     * @param ctx     the change context
     *
     * @return the TasksMapStrategy
     *
     * @throws WorkbenchPluginException if there is a problem with the TasksPlugin
     * @throws DepoException            if there is a problem with the knowledge map
     */
    public static TasksMapStrategy instance(ExtMap knowledgeMap) throws WorkbenchPluginException,
                                                                        DepoException {


        TasksPlugin plugin = (TasksPlugin) Workbench.getPlugin(TasksPlugin.PLUGIN_NAME);
        if (null == plugin) {
            throw new WorkbenchPluginException("The Mbuilder plugin was not registered with Workbench");
        }
        return plugin.getTasksMapStrategy(knowledgeMap);
    }
}
