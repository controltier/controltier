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
    _execDetailsDefinedCommand.gsp
    
    Author: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
    Created: Apr 20, 2010 2:42:06 PM
    $Id$
 --%>
<tr>
<g:if test="${execdata?.name}">
    <td>Resource:</td>
    <td><g:workbenchObjectLink project="${execdata?.project}" type="${execdata?.type}"
        name="${execdata?.name}">${execdata?.name}</g:workbenchObjectLink>
        [<g:workbenchTypeLink project="${execdata?.project}" type="${execdata?.type}">${execdata?.type}</g:workbenchTypeLink>]</td>
</g:if>
<g:else>
    <td>Module:</td>
    <td><g:workbenchTypeLink project="${execdata?.project}" type="${execdata?.type}">${execdata?.type}</g:workbenchTypeLink></td>
</g:else>
</tr>
    <tr>
        <td>Command:</td>
        <td>
            <span class="cmdname"><g:workbenchTypeLink project="${execdata?.project}" type="${execdata?.type}" tab="commands"><img src="${resource(dir:'images',file:'icon-small-Command.png ')}" alt=""  width="16px" height="16px"/> ${execdata?.command}</g:workbenchTypeLink></span>
            <g:if test="${execdata?.argString}"><span class="argString">${execdata?.argString.encodeAsHTML()}</span></g:if>
        </td>

    </tr>