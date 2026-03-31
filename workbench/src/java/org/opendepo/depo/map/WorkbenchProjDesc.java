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
 * ProjectDesc.java
 *
 * Created on February 3, 2004, 4:44 PM
 * $Id: WorkbenchProjDesc.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;

/**
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface WorkbenchProjDesc{
    /**
     * Return the project name
     */
    public String getName();
    /**
     * Return the project organizational group
     */
    public String getGroup();
    /**
     * Return the project description
     */
    public String getDesc();
    /**
     * Return the URI of the project instance in the Map model
     */
    public String getURI();
    /**
     * Return the base for all generated URIs in this project.
     */
    public String getBaseNamespaceURI();
    /**
     * Return the name of the Object model for this project
     */
    public String getObjectModel();
    /**
     * Return the name of the Type model for this project
     */
    public String getTypeModel();
    /**
     * Return the name of the Xform model for this project
     */
    public String getXformModel();
    /**
     * Return the name of the Map model for this project
     */
    public String getMapModel();

    /**
     * Return the patch version for the project.
     */
    public float getPatchVersion();
}
