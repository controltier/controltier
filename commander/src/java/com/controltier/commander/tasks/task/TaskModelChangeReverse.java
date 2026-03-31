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
 * ExecuteTask.java
 * 
 * User: greg
 * Created: Sep 17, 2004 2:23:23 PM
 * $Id: TaskModelChangeReverse.java 9654 2010-01-08 20:46:10Z ahonor $
 */
package com.controltier.commander.tasks.task;


import org.apache.log4j.Category;


/**
 * TaskModelChangeReverse executes a task via the /tasks/cmdr/Execute workbench action. Additional Required attributes:
 * <br> <li> refid - reference id to a previously retrieved task via TaskGet <li> alternately, include the maprefuri and
 * project.properties
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9654 $
 * @ant.task name="task-model-change-reverse"
 */
public class TaskModelChangeReverse extends TaskModelChange {
    static Category logger = Category.getInstance(TaskModelChangeReverse.class.getName());

    protected boolean shouldExecuteInReverse() {
        return true;
    }

}
