<%--
 Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
  
 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at
 
      http://www.apache.org/licenses/LICENSE-2.0
 
 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
 
 More information on this software can be found at: http://controltier.org
 
 --%>
 <%--
    _workflowsMinimal.gsp
    
    Author: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
    Created: Feb 9, 2010 11:16:06 AM
    $Id$
 --%>

<table cellspacing="0" cellpadding="0" width="100%" >
    <tr>

        <td style="text-align:left;vertical-align:top;width:200px;display:none;" id="filter" >

        </td>
        <td style="text-align:left;vertical-align:top;" id="wfcontent">


            <span id="busy" style="display:none"></span>

            <g:if test="${ groupTree}">
                <g:render template="groupTree" model="${[small:true,groupTree:groupTree.subs,currentJobs:groupTree['jobs']?groupTree['jobs']:[],wasfiltered:wasfiltered?true:false,nowrunning:nowrunning,nextExecutions:nextExecutions,authMap:authMap,existsMap:existsMap,nowrunningtotal:nowrunningtotal,max:max,offset:offset,paginateParams:paginateParams,sortEnabled:true]}"/>
            </g:if>
            <g:if test="${unauthorizedcount}">
                <div class="note warn">
                    ${unauthorizedcount} <g:message code="unauthorized.hidden.message" />
                </div>
            </g:if>
        </td>
    </tr>
</table>