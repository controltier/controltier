<%--
  Created by IntelliJ IDEA.
  User: greg
  Date: Aug 7, 2008
  Time: 10:32:26 AM
  To change this template use File | Settings | File Templates.
--%>
<g:set var="rkey" value="${g.rkey()}"/>
<g:if test="${!options}">
    <g:set var="options" value="[title:true,message:true,end:true,job:true,author:true,stat:true,out:true,context:true,duration:true,cmdinf:true,node:true,msgsplitsize:60]"/>
</g:if>
<%
    if(!options.msgsplitsize){
        options.msgsplitsize=60
    }
    def j = 0;
%>
<g:set var="maxmsgsize" value="${options.evtmaxsize?options.evtmaxsize:options.msgsplitsize?options.msgsplitsize:-1}"/>
<table cellpadding="0" cellspacing="0" class="jobsList list" >
        <col style="width:16px;"/>
        <col style="width:16px;"/>
        <col style="width:50px;"/>
        <col style="width:18px;"/>
        <col />
        <col style="width:60px;"/>
        <col style="width:80px;"/>
        <col style="width:10ex;"/>
    <thead>

    <tr>
        <th colspan="4">Event</th>

        <th><g:message code="reportcenter.jobquery.title.messageFilter"/></th>
        <g:if test="${options.tags}">
            <th><g:message code="reportcenter.jobquery.title.tagsFilter"/></th>
        </g:if>
        <th><g:message code="reportcenter.jobquery.title.userFilter"/></th>
        <th><g:message code="reportcenter.jobquery.title.nodeFilter"/></th>
        <th><g:message code="reportcenter.modelquery.title.endFilter"/></th>
    </tr>
    </thead>
    <g:each in="${reports}">
        <g:set var="rpt" value="${it}"/>
        <tr class="  ${it?.status != 'succeed' ? 'fail' : ''}  ${!it.dateCompleted ? 'nowrunning' : ''} hilite expandComponentHolder sectionhead" onclick="Expander.toggle(this,'${rkey}subsect_${it.id}');">
            <td style="width:12px;">
                <g:if test="${it.dateCompleted}">
                    <img
                        src="${resource(dir: 'images', file: 'icon-tiny-' + (it?.status == 'succeed' ? 'ok' : 'warn') + '.png')}"
                        title="${it?.status}: <g:relativeDate atDate='${it.dateCompleted}'/>"
                        alt="" width="12px" height="12px"/>
                </g:if>
            </td>
            <td style="width:12px;">
                <span class="action textbtn expandComponentControl" >
                    <img src="${resource(dir: 'images', file: 'icon-tiny-disclosure.png')}" title="Toggle extra information" alt="" width="12px" height="12px"/>
                </span>
            </td>


            <td style="overflow:hidden;white-space:nowrap;width:50px;">
                <g:if test="${it instanceof ExecReport}">

                <span class="actiontitle ${it?.status != 'succeed' ? 'fail' : ''} ${it.actionType}">
                    <g:if test="${it.jcJobId || it.jcExecId}">

                        <g:if test="${it.jcJobId}">
                            ${it.title.encodeAsHTML()}
                        </g:if>
                        <g:elseif test="${it?.adhocExecution && it.adhocScript}">
                            <span class="info note" title="${it.adhocScript.encodeAsHTML()}">
                                <g:truncate max="${maxmsgsize}">${rpt.adhocScript}</g:truncate>
                            </span>
                        </g:elseif>
                        <g:elseif test="${it?.adhocExecution}">
                            <span class="info note">ctl-exec</span>
                        </g:elseif>
                        <g:else>
                            ${it.ctxCommand}
                        </g:else>
                    </g:if>
                    <g:else>
                        <g:if test="${it?.adhocExecution && it.adhocScript}">
                            <span class="info note"><g:truncate max="${maxmsgsize}">${rpt.adhocScript}</g:truncate></span>
                        </g:if>
                        <g:elseif test="${it?.adhocExecution}">
                            <span class="info note"><g:truncate max="${maxmsgsize}">${rpt.title}</g:truncate></span>
                        </g:elseif>
                        <g:else>
                            <g:truncate max="${maxmsgsize}">${rpt.ctxCommand}</g:truncate>
                        </g:else>
                    </g:else>
                    </span>
                </g:if>
                <g:elseif test="${it instanceof ModelReport}">
                    <span class="actiontitle ${it.actionType}">
                        <g:message code="modelReport.action.${it.actionType}.title"/>
                        <g:if test="${it.rptItemType=='object'}">
                            <g:set var="ctxName" value="${it?.ctxName}"/>
                            ${ctxName.encodeAsHTML()}
                            %{--<g:workbenchObjectLink maprefUri="${it?.maprefUri}" project="${it?.ctxProject}" name="${it?.ctxName}">${ctxName}</g:workbenchObjectLink>--}%
                        </g:if>
                        <g:elseif test="${it.rptItemType=='type'}">
                            <g:set var="ctxType" value="${it?.ctxType}"/>
                            ${ctxType.encodeAsHTML()}
                            %{--<g:workbenchTypeLink project="${it?.ctxProject}" type="${it?.ctxType}"></g:workbenchTypeLink>--}%
                        </g:elseif>
                        <g:elseif test="${it.rptItemType=='project'}">
                            <g:set var="ctxProject" value="${it?.ctxProject}"/>
                            ${ctxProject.encodeAsHTML()}
                            %{--<g:workbenchProjectLink project="${it?.ctxProject}">${ctxProject}</g:workbenchProjectLink>--}%
                        </g:elseif>
                    </span>
                </g:elseif>

                %{--${it.title.encodeAsHTML()}--}%
            </td>

            <td style="width:16px;">
                <g:if test="${it instanceof ExecReport}">
                    <g:if test="${it.jcJobId || it.jcExecId }">
                        <img src="${resource(dir: 'images', file: 'icon-small-job.png')}"
                            title="CTL Center ${g.message(code:'ctlcenter.domain.ScheduledExecution.title')} Execution"
                            alt="" width="16px" height="16px"/>
                    </g:if>
                    <g:else>
                        <img src="${resource(dir: 'images', file: 'icon-small-Command.png')}"
                            title="CTL Command Execution"
                            alt="" width="16px" height="16px"/>
                    </g:else>
                </g:if>
                <g:else>
                    <img src="${resource(dir: 'images', file: 'icon-small-workbench.png')}"
                        title="Workbench Model Change"
                        alt="" width="16px" height="16px"/>
                </g:else>
            </td>

            <td style="overflow:hidden;white-space:nowrap;">
                <g:if test="${it.message}">

                    <%
                        def msgtrunc = it.message
                        def sb = new StringBuffer()
                        if(options.msgmaxsize && it.message.size()> options.msgmaxsize){
                            msgtrunc = it.message.substring(0,options.msgmaxsize)
                        }
                        else if (it.message.size() > options.msgsplitsize) {
                            msgtrunc = it.message.replaceAll('(\\S{' + options.msgsplitsize + '})', '$1\r\n\r')
                            def argssplit = []
                            argsplit = msgtrunc.split('\\r\\n\\r')
                            argsplit.each {
                                if (sb.size() > 0) {
                                    sb << " <br>"
                                }
                                sb << it
                            }
                            msgtrunc = sb.toString()
                        }
                    %>
                    <div class="msgtext msgrow"  title="${it.message.encodeAsHTML()}" style="width:300%">
                        %{--${msgtrunc.encodeAsHTML()}--}%
                        ${it.message.encodeAsHTML()}
                    </div>
                </g:if>
            </td>
            <g:if test="${options.tags}">
            <td>
                <g:if test="${it.tags}">
                    <g:each in="${it.tags.split(/\s*,\s*/)}" var="tag">
                        <span class="tag">${tag.encodeAsHTML()}</span>
                    </g:each>
                </g:if>
            </td>
            </g:if>

            <td class="sepL user">
                ${it?.author.encodeAsHTML()}
            </td>

            <td>
                <g:if test="${it instanceof ExecReport}">
                    ${it?.node.encodeAsHTML()}
                </g:if>
            </td>

            <td style="white-space:nowrap" class="right">
                <g:if test="${it.dateCompleted}">
                    <span title="${it?.actionType ? it.actionType : it.status}: <g:relativeDate atDate='${it?.dateCompleted}'/>">
                        <g:relativeDate elapsed="${it?.dateCompleted}" agoClass="timeuntil"/>
                    </span>
                </g:if>
            </td>
        </tr>
        <g:render template="expandedReportContent" model="[it:it,colspan:9,subkey:rkey+'subsect',index:j]"/>
        <% j++; %>
    </g:each>
</table>