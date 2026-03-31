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
 * WorkbenchPlugIn.java
 *
 * Created on February 9, 2004, 4:28 PM
 * $Id: WorkbenchPlugIn.java 9631 2010-01-05 03:11:01Z gschueler $
 */

package org.opendepo.services.metadata;

import org.apache.log4j.Logger;
import org.apache.log4j.LogManager;
import org.apache.log4j.Level;
import org.apache.log4j.Appender;
import org.apache.log4j.net.SocketAppender;
import org.apache.struts.action.PlugIn;
import org.opendepo.services.correlation.CorrelationServer;
import org.opendepo.depo.DepoConstants;



/**
 * Struts plugin to tell Workbench to shut down.
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9631 $
 */
public class WorkbenchPlugIn implements PlugIn{
    static Logger logger = Logger.getLogger(WorkbenchPlugIn.class);
    /** Creates a new instance of WorkbenchPlugIn */
    public WorkbenchPlugIn() {
    }
    /** close workbench models when struts shuts down
     */
    public void destroy() {
        Workbench.flushAndClose();
        CorrelationServer.finish();
    }
    
    public void init(org.apache.struts.action.ActionServlet actionServlet,
                     org.apache.struts.config.ModuleConfig moduleConfig) throws javax.servlet.ServletException {
        try {
            Workbench.init();
        } catch (Throwable e) {
            logger.error("init caught exception: " + e.getMessage(), e);
        }

        
        int portNum = -1;
        String portStr = DepoConstants.REPORTSERVICE_PORT;
        if (null != portStr) {
            portNum = Integer.parseInt(portStr);
        }
        if (portNum<0) {
           portNum = 1055;
           logger.warn("app.reportservice.port property not set. using default: " + portNum);
        }
        String reportHost = DepoConstants.REPORTSERVICE_HOST;
        if(null==reportHost){
            logger.error("Reportservice host was not set in runtime.properties: app.reportservice.host");
        }

        if(null!=reportHost){
            Logger commonLogger = LogManager.getLoggerRepository().getLogger("com.controltier.log.common");
            commonLogger.setLevel(Level.INFO);
            Appender appender = new SocketAppender(reportHost, portNum);
            commonLogger.addAppender(appender);
            logger.error("configured log4j common log for: " + reportHost + ":" + portNum);
        }else{
            logger.error("Warning! Reportcenter not configured!");

        }
    }
    
}
