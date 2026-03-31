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
// $Id: MapMgrFactory.java 7989 2008-03-26 23:30:52Z gschueler $
//

package org.opendepo.services.metadata;


import org.apache.log4j.Logger;


/**
 * MapMgrFactory is the ... and configures the MapMgr ...
 *
 * @author	Alex Honor
 * @version	%I%, %G%
 * @since	JDK1.3
 */
public class MapMgrFactory implements MapMgrFactoryFunctor {

    static Logger logger = Logger.getLogger(MapMgrFactory.class.getName());


    public MapMgrFactory() {

    }


    public NewMapMgr makeInstance() {
        return new NewMapMgr();
    }

}
