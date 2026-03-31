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
 * UploadModuleJarImpl.java
 * 
 * User: greg
 * Created: Feb 21, 2005 12:35:04 PM
 * $Id: UploadModuleJarImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.mbuilder.colony;


import java.util.*;


/**
 * UploadModuleJarImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class UploadModuleJarImpl implements IUploadModuleJar{
    private String project;
    private byte[] moduleJarData;

    private String historyComment;
    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public byte[] getModuleJarData() {
        return moduleJarData;
    }

    public void setModuleJarData(byte[] moduleJarData) {
        this.moduleJarData = moduleJarData;
    }

    public String toString() {
        return "UploadModuleJarImpl{project='" + project + "', moduleJarData={"
               + (null == moduleJarData ? "null" : (moduleJarData.length + " bytes"))
               + "}, historyComment='"+historyComment+"'}";
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }
}
