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
* FakeObjectContext.java
* 
* User: greg
* Created: Jun 28, 2007 3:57:49 PM
* $Id: FakeObjectContext.java 452 2008-02-13 01:02:24Z ahonor $
*/
package com.controltier.ctl.utils;

import com.controltier.ctl.common.IContext;


/**
 * FakeObjectContext is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 452 $
 */
public class FakeObjectContext implements IContext {
    private String project;
    private String resourceType;

    public FakeObjectContext(String project, String type) {
        this.project = project;
        this.resourceType = type;
    }

    public String getFrameworkProject() {
        return project;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getResourceName() {
        return "*";
    }

    public boolean isObjectContext() {
        return true;
    }

    public boolean equals(IContext context) {
        return project.equals(context.getFrameworkProject()) && resourceType.equals(context.getResourceType()) && getResourceName().equals(
            context.getResourceName());
    }
}
