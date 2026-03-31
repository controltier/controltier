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
 * UploadPatRequestImpl.java
 * 
 * User: greg
 * Created: Aug 3, 2005 3:27:49 PM
 * $Id: UploadPatRequestImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import java.util.*;


/**
 * UploadPatRequestImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class UploadPatRequestImpl implements IUploadPatRequest{
    private String project;
    private String historyComment;
    private boolean automaticResourceMatch;
    private boolean automaticReferrerMatch;
    private byte[] patFileData;

    public String getProject() {
        return project;
    }

    public void setProject(String project) {
        this.project = project;
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }

    public boolean isAutomaticResourceMatch() {
        return automaticResourceMatch;
    }

    public void setAutomaticResourceMatch(boolean automaticResourceMatch) {
        this.automaticResourceMatch = automaticResourceMatch;
    }

    public boolean isAutomaticReferrerMatch() {
        return automaticReferrerMatch;
    }

    public void setAutomaticReferrerMatch(boolean automaticReferrerMatch) {
        this.automaticReferrerMatch = automaticReferrerMatch;
    }

    public byte[] getPatFileData() {
        return patFileData;
    }

    public void setPatFileData(byte[] patFileData) {
        this.patFileData = patFileData;
    }
}
