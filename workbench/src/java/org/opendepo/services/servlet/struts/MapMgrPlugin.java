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
// $Id: MapMgrPlugin.java 7989 2008-03-26 23:30:52Z gschueler $
//
package org.opendepo.services.servlet.struts;


import java.io.InputStream;
import javax.servlet.ServletException;
import javax.servlet.ServletContext;

import org.apache.log4j.Logger;

import org.apache.struts.action.PlugIn;
import org.apache.struts.action.ActionServlet;
//import org.apache.struts.config.ApplicationConfig;
import org.apache.struts.config.ModuleConfig;

import org.opendepo.services.metadata.MetadataFacility;

import org.opendepo.depo.DepoException;


//set DepoHome to the root of actionservlet context via the PropertyFacility
// to ensure that the resources files can be read there.
// this depends on PlugIn definition in struts-config.xml

public class MapMgrPlugin implements PlugIn {

    static Logger logger = Logger.getLogger(MapMgrPlugin.class.getName());

    ActionServlet servlet;
    //ApplicationConfig config;
    ModuleConfig config;

    public void destroy() {
        logger.debug("MapMgrPlugin.destroy(), entering");
        //MapMgrPlugin still pertinent???
        /*
        try {
           //MetadataFacility.instance().flushMaps();
        } catch (DepoException e) {
           logger.error("MapMgrPlugin.destroy(), Caught DepoException:  " +
                         e.getMessage());
        }
        */
        logger.debug("MapMgrPlugin.destroy(), leaving");
    }

    
    public void init(ActionServlet servlet, ModuleConfig config)
        throws ServletException {
            logger.debug("MapMgrPlugin.init(), entering");
            this.servlet = servlet;
            this.config = config;
            logger.debug("MapMgrPlugin.init(), leaving");
        }
}

