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
 * ITaskFilterQuery.java
 * 
 * User: greg
 * Created: Sep 16, 2004 12:20:10 PM
 * $Id: ITaskFilterQuery.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;

/**
 * ITaskFilterQuery adds other query parameters to the ITaskQuery
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public interface ITaskFilterQuery extends ITaskQuery {
    public String getFilterStatus();

    public String getFilterPriority();

    public String getFilterPrioritygt();

    public String getFilterPrioritylt();

    public String getFilterCommand();

    public String getFilterLocked();

    public String getFilterName();
}
