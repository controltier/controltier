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
 * IExportPatRequest.java
 * 
 * User: greg
 * Created: Aug 10, 2005 12:11:15 PM
 * $Id: IExportPatRequest.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import com.networkgps.itnav.colony.Marshallable;


/**
 * Interface for commander-based pattern creation request.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public interface IExportPatRequest extends Marshallable{
    public boolean isAutomaticPublicObjects();

    /**
     * URI of the target
     */
    String getTargetUri();

    /**
     * proximity
     */
    int getProximity();

    /**
     * direction: "internal" or "external"
     */
    String getDirection();

    /**
     * name of the pattern
     */
    String getPatternName();

    /**
     * true to include modules
     */
    boolean isIncludeModules();

    /**
     * true to include transforms
     */
    boolean isIncludeTransforms();

    /**
     * true to include tasks
     */
    boolean isIncludeTasks();


    /**
     * name of the project to extract the pattern from
     */
    String getProject();

    /**
     * description of the pattern
     */
    String getPatternDesc();

    String getPatternBizGroup();

    String getPatternTechGroup();

    String getPatternMaintainer();

    String getPatternMaintainerAddress();

    /**
     * Objects that are public
     */
    String[] getPublicObjectUris();
}
