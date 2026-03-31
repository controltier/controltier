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
    _wfItemView.gsp
    
    Author: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
    Created: Jul 26, 2010 5:12:38 PM
    $Id$
 --%>
            <span class="${edit?'autohilite autoedit':''}" title="${edit?'Click to edit':''}">
            <g:if test="${item.adhocExecution}">
                <g:img file="icon-small-shell.png" width="16px" height="16px"/>
                <g:if test="${item.adhocRemoteString}">
                    <code><g:truncate max="60" showtitle="true">${item.adhocRemoteString.encodeAsHTML()}</g:truncate></code>
                </g:if>
                <g:elseif test="${item.adhocLocalString}">
                    <g:render template="/execution/scriptDetailDisplay" model="${[script:item.adhocLocalString,label:'Script: ']}"/>
                </g:elseif>
                <g:elseif test="${item.adhocFilepath}">
                    <code><g:truncate max="60"  showtitle="true">${item.adhocFilepath.encodeAsHTML()}</g:truncate></code>
                </g:elseif>
                <g:if test="${item.argString}">
                   <span class="argString"><g:truncate max="45"  showtitle="true">${item.argString.encodeAsHTML()}</g:truncate></span>
                </g:if>
            </g:if>
            <g:elseif test="${item instanceof JobExec || (item instanceof java.util.Map && item.jobName)}">
                <g:img file="icon-small-job.png" width="16px" height="16px"/>
                ${item.jobGroup?item.jobGroup.encodeAsHTML()+'/':''}${item.jobName.encodeAsHTML()}
                <g:if test="${item.argString}">
                   <span class="argString"><g:truncate max="50"  showtitle="true">${item.argString.encodeAsHTML()}</g:truncate></span>
                </g:if>
            </g:elseif>
            <g:else>
                <g:set var="project" value="${item.project?item.project:context?context.project:null}"/>
                <g:set var="type" value="${item.type?item.type:context?context.type:null}"/>
                <g:set var="command" value="${item.command?item.command:context?context.command:null}"/>
                <g:set var="name" value="${item.name?item.name:context?context.name:null}"/>
                <g:img file="icon-small-Command.png" width="16px" height="16px"/>
                <span class="cmdname">${command}</span>
                <g:if test="${name && !edit}">
                    <g:workbenchObjectLink project="${project}" type="${type}" name="${name}">${name}</g:workbenchObjectLink>
                </g:if>
                <g:if test="${name && edit}">
                    ${name}
                </g:if>

                <span class="typename">
                    <g:if test="${edit}">
                        ${type}
                    </g:if>
                    <g:else>
                        <g:workbenchTypeLink project="${project}" type="${type}" tab="commands">${type}</g:workbenchTypeLink>
                    </g:else>
                </span>

                <g:if test="${item?.argString}"><span class="argString"><g:truncate max="30"  showtitle="true">${item?.argString.encodeAsHTML()}</g:truncate></span></g:if>
            </g:else>
            </span>