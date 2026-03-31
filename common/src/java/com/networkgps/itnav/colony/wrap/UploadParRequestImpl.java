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
 * UploadParRequestImpl.java
 * 
 * User: greg
 * Created: Aug 2, 2005 3:41:01 PM
 * $Id: UploadParRequestImpl.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package com.networkgps.itnav.colony.wrap;


import java.util.*;


/**
 * UploadParRequestImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class UploadParRequestImpl implements IUploadParRequest {
    private byte[] parFileData;
    private boolean overwrite;
    private String historyComment;

    public byte[] getParFileData() {
        return parFileData;
    }

    public boolean isOverwrite() {
        return overwrite;
    }
    
    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }

    public void setParFileData(byte[] parFileData) {
        this.parFileData = parFileData;
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }
}
