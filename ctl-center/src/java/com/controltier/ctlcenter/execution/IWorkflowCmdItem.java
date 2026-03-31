/*
 * Copyright 2010 ControlTier Software, Inc. (http://controltier.org)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/*
* IWorkflowCmdItem.java
* 
* User: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
* Created: Mar 16, 2010 9:45:38 AM
* $Id$
*/
package com.controltier.ctlcenter.execution;

/**
 * IWorkflowCmdItem is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface IWorkflowCmdItem {

    public String getReturnProperty();
    public String getIfString();
    public String getUnlessString();
    public String getEqualsString();

    /*
    String project
    String type
    String name
    String command
    String argString
    String user

    Boolean nodeKeepgoing=false
    Boolean doNodedispatch=false
    Integer nodeThreadcount=1
    String adhocRemoteString
    String adhocLocalString
    String adhocFilepath
    Boolean adhocExecution=false
     */
    public String getProject();
    public String getType();
    public String getName();
    public String getCommand();
    public String getArgString();
    public String getUser();
    public Boolean getNodeKeepgoing();
//    public Boolean getDoNodedispatch();
    public Integer getNodeThreadcount();
    public String getAdhocRemoteString();
    public String getAdhocLocalString();
    public String getAdhocFilepath();
    public Boolean getAdhocExecution();
}
