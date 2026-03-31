import com.controltier.ctlcenter.execution.IWorkflowJobItem

/*
* Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
*     http://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*
* More information on this software can be found at: http://controltier.org
*
*/

/*
* JobExec.java
*
* User: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
* Created: Feb 26, 2010 4:49:19 PM
* $Id$
*/

public class JobExec extends CommandExec implements IWorkflowJobItem{

    String jobName
    String jobGroup
    String jobIdentifier
    static transients=['jobIdentifier']

    static constraints = {
        jobName(nullable: false, blank: false)
        jobGroup(nullable: true, blank: true)
    }

    public String toString() {
        return "jobref(name=\"${jobName}\" group=\"${jobGroup}\" argString=\"${argString}\")"
    }

    public String getJobIdentifier() {
        return (null==jobGroup?'':jobGroup+"/")+jobName;
    }
    public void setJobIdentifier(){
        //noop
    }

    public CommandExec createClone(){
        JobExec ce = new JobExec(this.properties)
        return ce
    }
}