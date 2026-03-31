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
 * IRevisionQueryResult.java
 * 
 * User: greg
 * Created: Nov 11, 2004 4:02:28 PM
 * $Id: IRevisionQueryResult.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import java.util.Map;
import java.util.List;


/**
 * IRevisionQueryResult is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public interface IRevisionQueryResult {
    /**
     * Return true if the comparison query result is true.
     * @return
     */
    public boolean isQueryLatest();

    /**
     * The list of URIs that are the target of the query.
     *
     * @return
     */
    public List getMaprefUriList();

    /**
     * The list of the revision numbers for the corresponding URIs.  If the URI could not be found, the entry Integer is -1.
     *
     * @return
     */
    public List getRevisionList();
}
