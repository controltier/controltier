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

package org.opendepo.services.version;


import org.apache.log4j.Logger;
import org.opendepo.services.AbstractFacility;


public class VersionFacility extends AbstractFacility {

    static Logger logger = Logger.getLogger(VersionFacility.class.getName());

    static private VersionMgrFactoryFunctor _factory = null;

    static private NewVersionMgr _instance = null;

    static private NewVersionMgr makeInstance() {
        if (null == _factory) {
            return new NewVersionMgr();
        } else {
            return _factory.makeInstance();
        }
    }

    static public synchronized NewVersionMgr instance() {
        if (null == _instance) {
            logger.debug("Creating new VersionMgr instance");
            _instance = (null == _factory) ? makeInstance() : _factory.makeInstance();
        }
        return _instance;
    }

    static public synchronized void setFactory(VersionMgrFactoryFunctor factory) {
        _factory = factory;
    }

    static public synchronized void setInstance(NewVersionMgr instance) {
        _instance = instance;
    }

}
