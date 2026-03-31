/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* DispatchCommandDesc.java
* 
* User: greg
* Created: Sep 15, 2008 2:42:40 PM
* $Id$
*/
package org.opendepo.services.mbuilder;

import com.controltier.shared.core.IDispatchCommandCore;

/**
 * DispatchCommandDesc is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface DispatchCommandDesc extends CommandDesc, IDispatchCommandCore {
    /**
     * Return the command being dispatched
     *
     * @return
     */
    public String getDispatchCommand();

    /**
     * return true to indicate a match is required or a failure will occur
     *
     * @return
     */
    public boolean isRequireMatch();

    public final String SORTORDER_ASCENDING = "ascending";
    public final String SORTORDER_DESCENDING = "descending";

    /**
     * Return the sort order: "ascending" or "descending"
     *
     * @return
     */
    public String getSortOrder();

    /**
     * Return the property name to sort by
     *
     * @return
     */
    public String getSortKey();

    public final String DISPATCH_STRATEGY_NODEDISPATCH = "nodedispatch";
    public final String DISPATCH_STRATEGY_LOCALDISPATCH = "localdispatch";

    /**
     * Return the dispatch strategy to use: "nodedispatch" or "localdispatch"
     *
     * @return
     */
    public String getDispatchStrategy();

    /**
     * Return the string of options to dispatch
     *
     * @return
     */
    public String getDispatchOptions();

    public final String DISPATCH_DEPENDENCIES = "dependencies";
    public final String DISPATCH_DEPLOYMENTS = "deployments";
    public final String DISPATCH_OBJECT = "object";

    /**
     * Return the type of dispatch to perform: "dependencies","deployments", or "object"
     *
     * @return
     */
    public String getDispatchTargetType();

    /**
     * Exact or regex string to match resource name
     *
     * @return
     */
    public String getResourceName();

    /**
     * Exact or regex string to match resource type
     *
     * @return
     */
    public String getResourceType();

    /**
     * Regex string to match resource order for dependencies dispatch
     *
     * @return
     */
    public String getResourceOrder();
}
