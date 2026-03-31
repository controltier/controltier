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
 * IContextSpec.java
 * 
 * User: greg
 * Created: Sep 16, 2004 12:04:30 PM
 * $Id: ITaskQuery.java 9667 2010-01-10 17:14:29Z ahonor $
 */
package com.networkgps.itnav.colony.wrap;


import com.networkgps.itnav.colony.Marshallable;

import java.util.List;


/**
 * ITaskQuery is a simple contextual query, and is reused for the result list.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9667 $
 */
public interface ITaskQuery extends Marshallable {
    /**
     * project context
     *
     * @return
     */
    public String getProject();

    /**
     * class name context
     *
     * @return
     */
    public String getResourceType();

    /**
     * resource name context
     *
     * @return
     */
    public String getResourceName();

    /**
     * list of task URIs
     *
     * @return
     */
    public List getResults();
}
