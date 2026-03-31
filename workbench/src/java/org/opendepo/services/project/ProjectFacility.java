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

//
// $Id: ProjectFacility.java 7989 2008-03-26 23:30:52Z gschueler $
//

package org.opendepo.services.project;


import org.apache.log4j.Logger;
import org.opendepo.services.AbstractFacility;


/**
 * 
 */
final public class ProjectFacility extends AbstractFacility {

    static Logger logger = Logger.getLogger(ProjectFacility.class.getName());

    /**
     * A reference to a possibly alternate factory.
     */
    static private ProjectMgrFactoryFunctor _factory = null;

    /**
     * A reference to the current instance.
     */
    static private NewProjectMgr _instance = null;


    /**
     * This is the default factory method. It is called to create a new ProjectMgr when a new instance is needed and
     * _factory is null.
     */
    static private NewProjectMgr makeInstance() {
        return new NewProjectMgr();
    }

    /**
     * This is the accessor for the ProjectMgr.
     */
    static public synchronized NewProjectMgr instance() {
        if (null == _instance) {
            logger.debug("Creating new ProjectMgr instance");
            _instance = (null == _factory) ? makeInstance() : _factory.makeInstance();
        }
        return _instance;
    }

    /**
     * Sets the factory method used to create new instances. You can set the factory method to null to use the default
     * method.
     *
     * @param factory The ProjectMgr factory
     */
    static public synchronized void setFactory(ProjectMgrFactoryFunctor factory) {
        _factory = factory;
    }

    /**
     * Sets the current ProjectMgr instance. You can set this to null to force a new instance to be created the next
     * time instance() is called.
     *
     * @param instance The ProjectMgr instance to use.
     */
    static public synchronized void setInstance(NewProjectMgr instance) {
        _instance = instance;
    }
}
