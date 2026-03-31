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

package org.opendepo.services.servlet.struts;
import java.io.InputStream;
import org.apache.struts.action.PlugIn;
import org.apache.struts.action.ActionServlet;
//import org.apache.struts.config.ApplicationConfig;
import org.apache.struts.config.ModuleConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletContext;

import org.opendepo.services.property.PropertyFacility;

import org.apache.log4j.*;

//set DepoHome to the root of actionservlet context via the PropertyFacility 
// to ensure that the resources files can be read there.
// this depends on PlugIn definition in struts-config.xml

public class PropertyPlugin implements PlugIn {

   static Logger logger = Logger.getLogger(PropertyPlugin.class.getName());


   public void destroy() {
   }
   public void init(ActionServlet servlet, ModuleConfig config) 
   throws ServletException {

      logger.debug("PropertyPlugin.init(), entering");

      logger.debug("PropertyPlugin.init(), getting servletContext");

      // get the servletContext for this servlet to obtain path info
      ServletContext servletContext = servlet.getServletContext();

      // obtain the document root (root of servletContext) of this app
      String documentRoot = servletContext.getRealPath("");

      // set depoHome to the classes dir of webapp
      String depoHome = servletContext.getRealPath("/WEB-INF/classes");

      logger.debug("PropertyPlugin.init(), setting propFac depoHome to " + depoHome);

      // set PropertyFacility synchronized data members which will be accessed by its derived by concrete object 
      // returned from the PropertyFacility instance() method.
      // to obtain and set
      PropertyFacility.setDepoHome(depoHome);
      PropertyFacility.setDocumentRoot(documentRoot);

      logger.debug("PropertyPlugin.init(), leaving");
      
   }
}

