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
// $Id: ExportProjectSynchronous.java 7989 2008-03-26 23:30:52Z gschueler $
//
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;

import java.io.File;

import com.networkgps.itnav.struts.DownloadFileAction;
import com.networkgps.itnav.process.TempFileManager;
import org.opendepo.utils.DepoTime;



/**
* 
* Subclass of ExportProject which is synchronous.
* @author Greg Schueler
* @version $Revision: 7989 $
*/
public class ExportProjectSynchronous extends ExportProject {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ExportProjectSynchronous.class.getName());

    public boolean shouldForkProcess() {
        return false;
    }


} 

