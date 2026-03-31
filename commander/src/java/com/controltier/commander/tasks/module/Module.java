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

package com.controltier.commander.tasks.module;

import com.controltier.ctl.CtlException;
import com.controltier.ctl.Constants;
import com.controltier.ctl.common.CmdModule;
import com.controltier.ctl.common.Framework;
import com.controltier.ctl.common.IModuleLookup;
import org.apache.tools.ant.Task;
import org.apache.tools.ant.types.EnumeratedAttribute;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Sep 27, 2004
 * Time: 3:14:44 PM
 *
 * @version $Revision: 9657 $
 * @ant.task name="module"
 */
public class Module extends Task {


   
    private String action;

    public void setAction(final Action action) {
        this.action = action.getValue();
    }


    private String name;

    public void setName(final String name) {
        this.name = name;
    }
    private String project;
    public void setFrameworkProject(final String project) {
        this.project = project;
    }


    private String resultproperty = "result";

    public void setResultproperty(final String propname) {
        resultproperty = propname;
    }

    protected void validateAttributes() throws CtlException {
        if (null == name) {
            throw new CtlException("name attribute not set.");
        }

        if (null == action) {
            throw new CtlException("action attribute not set.");
        }

    }

    public void execute() {
        validateAttributes();
        if (action.equals(Constants.MODTASK_ACTION_UPTODATE)) {
            final Framework framework = Framework.getInstanceOrCreate(getProject());
            final IModuleLookup lookup;
            if (project != null) {
                lookup = framework.getFrameworkProjectMgr().getFrameworkProject(project).getModuleLookup();
            } else {
                lookup = framework.getFrameworkProjectMgr().getModuleLookup();
            }
            if (lookup.existsCmdModule(name)) {
                final CmdModule module = lookup.getCmdModule(name);
                final Integer headrevis;
                if (getProject().getProperties().containsKey(Constants.PROPERTY_RESOURCE_CTRLMODHEADREV)) {
                    headrevis = Integer.valueOf(getProject().getProperty(Constants.PROPERTY_RESOURCE_CTRLMODHEADREV));
                } else {
                    headrevis = new Integer(0);
                }
                final Integer currentrevis = Integer.valueOf(module.getVersion());
                final Boolean b = new Boolean(currentrevis.intValue() >= headrevis.intValue());
                getProject().setProperty(resultproperty, b.toString());
            } else {
                /**
                 * Module not installed so return with false value
                 */
                getProject().setProperty(resultproperty, new Boolean(false).toString());
            }
        }
    }


    public static class Action extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{Constants.MODTASK_ACTION_UPTODATE};

        }
    }
}
