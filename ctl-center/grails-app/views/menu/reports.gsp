<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="layout" content="base"/>
    <meta name="tabpage" content="reports"/>
    <title>Completed Jobs</title>
    <g:ifServletContextAttribute attribute="RSS_ENABLED" value="true">
    <link rel="alternate" type="application/rss+xml" title="SourceForge.net Project News" title="RSS 2.0" href="${createLink(controller:'feed',action:'reports',params:paginateParams)}"/>
    </g:ifServletContextAttribute>
</head>
<body>
    <g:set var="reportOptions" value="${session.menu_reports_options?session.menu_reports_options:[job:true,user:true,stat:true,out:true,duration:true,cmdinf:true]}"/>
    <%--
<div class="pageTop">
    <div class="floatl">
        <span class="welcomeMessage">Completed Jobs (${total})</span>
    </div>
    <div class="floatr">
        <g:link controller="scheduledExecution" action="create" class="action button textbtn">Create a new Job&hellip;</g:link>
    </div>
    <div class="clear"></div>
</div>
    --%>

<%
def gcal=new java.util.GregorianCalendar()
gcal.setTime(new Date())
def CUR_YEAR=gcal.get(java.util.GregorianCalendar.YEAR)
%>
<div class="pageBody solo">
    <g:set var="wasfiltered" value="${paginateParams}"/>
    <g:form action="reports">
    <table cellspacing="10" cellpadding="0" class="queryTable">
        <tr>
        <td style="text-align:left;vertical-align:top; display:none;" id="filter" >

                        <span class="prompt action" onclick="Element.toggle('filter');if($('filter-toggle')){$('filter-toggle').toggle();}if($('filterdispbtn')){Element.toggle('filterdispbtn');}">
                            Filter
                            <img src="${createLinkTo(dir:'images',file:'icon-tiny-disclosure-open.png')}" width="12px" height="12px"/>
                        </span>
                <div class="presentation filter">
                            <g:hiddenField name="max" value="${max}"/>
                            <g:hiddenField name="offset" value="${offset}"/>
                    <table class="simpleForm">
                            <tr>
                                <td><label for="jobFilter"><g:message code="jobcenter.jobquery.title.jobFilter"/></label>:</td>
                                <td><g:textField name="jobFilter" value="${params.jobFilter}"/></td>
                            </tr>
                        <tr>
                        <td><label for="projFilter"><g:message code="jobcenter.jobquery.title.projFilter"/></label>:</td>
                        <td><g:textField name="projFilter" value="${params.projFilter}"/></td>
                        </tr>
                            <tr>
                        <td><label for="objFilter"><g:message code="jobcenter.jobquery.title.objFilter"/></label>:</td>
                        <td><g:textField name="objFilter" value="${params.objFilter}"/></td>
                            </tr>
                            <tr>
                        <td><label for="typeFilter"><g:message code="jobcenter.jobquery.title.typeFilter"/></label>:</td>
                        <td><g:textField name="typeFilter" value="${params.typeFilter}"/></td>
                            </tr>
                            <tr>
                        <td><label for="cmdFilter"><g:message code="jobcenter.jobquery.title.cmdFilter"/></label>:</td>
                        <td><g:textField name="cmdFilter" value="${params.cmdFilter}"/></td>
                            </tr>
                            <tr>
                        <td><label for="userFilter"><g:message code="jobcenter.jobquery.title.userFilter"/></label>:</td>
                        <td><g:textField name="userFilter" value="${params.userFilter}"/></td>
                            </tr>
                        <tr>
                            <td> <g:message code="jobcenter.jobquery.title.statFilter"/>:</td>
                            <td>
                                <g:radio name="statFilter" value="Succeeded" checked="${params.statFilter=='Succeeded'}" id="statFilterTrue"/> <label for="statFilterTrue">Succeeded</label>

                                <g:radio name="statFilter" value="Failed" checked="${params.statFilter=='Failed'}" id="statFilterFalse"/> <label for="statFilterFalse">Failed</label>

                                <g:radio name="statFilter" value="" checked="${!params.statFilter}"  id="statFilter"/> <label for="statFilter">Either</label>
                            </td>
                        </tr>
                    </table>
                            <div>
                                <span class="prompt">

                                    <g:checkBox name="dostartafterFilter"
                                                value="${query?.dostartafterFilter}"
                                                id="dostartafterFilter"
                                                onclick="if(this.checked){\$('startafterfilterCtrls').show()}else{\$('startafterfilterCtrls').hide()}"/>
                                    <label for="dostartafterFilter">Started After:</label>
                                </span>
                                <div class="presentation" id="startafterfilterCtrls" style="white-space:nowrap; ${query?.dostartafterFilter?'':'display:none;'}">
                                    <g:datePicker name="startafterFilter"
                                                  years="${CUR_YEAR==2007?2007:CUR_YEAR..2007}"
                                                  value="${query?.startafterFilter}"
                                                  id="startafterFilter"/>
                                </div>
                            </div>
                            <div>
                                <span class="prompt">
                                    <g:checkBox name="dostartbeforeFilter"
                                                value="${query?.dostartbeforeFilter}"
                                                id="dostartbeforeFilter"
                                                onclick="if(this.checked){\$('startbeforefilterCtrls').show()}else{\$('startbeforefilterCtrls').hide()}"/>
                                    <label for="dostartbeforeFilter">Started Before:</label>
                                </span>
                                <div class="presentation" id="startbeforefilterCtrls" style="white-space:nowrap; ${query?.dostartbeforeFilter?'':'display:none'}">
                                    <g:datePicker name="startbeforeFilter"
                                                  years="${CUR_YEAR==2007?2007:CUR_YEAR..2007}"
                                                  value="${query?.startbeforeFilter}"
                                                  id="startbeforeFilter"/>
                                </div>
                            </div>
                            <div>
                                <span class="prompt">
                                    <g:checkBox name="doendafterFilter"
                                                value="${query?.doendafterFilter}"
                                                id="doendafterFilter"
                                                onclick="if(this.checked){\$('endafterfilterCtrls').show()}else{\$('endafterfilterCtrls').hide()}"/>
                                    <label for="doendafterFilter">Ended After:</label>
                                </span>
                                <div class="presentation" id="endafterfilterCtrls" style="white-space:nowrap; ${query?.doendafterFilter?'':'display:none'}">

                                    <g:datePicker name="endafterFilter"
                                                  years="${CUR_YEAR==2007?2007:CUR_YEAR..2007}"
                                                  value="${query?.endafterFilter}"
                                                  id="endafterFilter"/>
                                </div>
                            </div>
                            <div>
                                <span class="prompt">
                                    <g:checkBox name="doendbeforeFilter"
                                                value="${query?.doendbeforeFilter}"
                                                id="doendbeforeFilter"
                                                onclick="if(this.checked){\$('endbeforefilterCtrls').show()}else{\$('endbeforefilterCtrls').hide()}"/>
                                    <label for="doendbeforeFilter">Ended Before:</label>
                                </span>
                                <div class="presentation" id="endbeforefilterCtrls" style="white-space:nowrap; ${query?.doendbeforeFilter?'':'display:none'}">

                                    <g:datePicker name="endbeforeFilter"
                                                  years="${CUR_YEAR==2007?2007:CUR_YEAR..2007}"
                                                  value="${query?.endbeforeFilter}"
                                                  id="endbeforeFilter"/>
                                </div>

                            </div>
                            <div>
                                <g:submitButton name="Filter" value="Filter"/>
                                <g:submitButton name="Clear" value="Clear"/>
                            </div>

                </div>
            </td>
            <td style="text-align:left;vertical-align:top;">
                <div>
                    <span class="prompt action floatr" onclick="['customizer','customizer-toggle'].each(Element.toggle);" id="customizer-toggle"  style="">
                        Customize Report
                        <img src="${createLinkTo(dir:'images',file:'icon-tiny-disclosure.png')}" width="12px" height="12px"/>
                    </span>
                    <g:if test="${displayParams}">
                        <span class="prompt">${total} Completed Job<g:if test="${total!=1}">s</g:if></span>
                        matching filter

                        <div style="padding:5px 0;margin:5px 0;" id='filterdispbtn'>
                            <span title="Click to modify filter" class="info textbtn query action" onclick="['filter','filterdispbtn'].each(Element.toggle);" >
                                <g:each in="${displayParams.keySet().sort()}" var="qparam">
                                    <span class="querykey"><g:message code="jobcenter.jobquery.title.${qparam}"/></span>:

                                    <g:if test="${displayParams[qparam] instanceof java.util.Date}">
                                        <span class="queryvalue date" title="${displayParams[qparam].toString().encodeAsHTML()}">
                                            <g:relativeDate atDate="${displayParams[qparam]}"/>
                                        </span>
                                    </g:if>
                                    <g:else>
                                        <span class="queryvalue text">
                                            ${displayParams[qparam]}
                                        </span>
                                    </g:else>

                                </g:each>
                                <img src="${createLinkTo(dir:'images',file:'icon-tiny-disclosure.png')}" width="12px" height="12px"/>
                            </span>
                        </div>
                    </g:if>
                    <g:else>
                        <span class="prompt">Completed Jobs (${total})</span>
                        <span class="prompt action" onclick="['filter','filter-toggle'].each(Element.toggle);" id="filter-toggle"  style="">
                            Filter
                            <img src="${createLinkTo(dir:'images',file:'icon-tiny-disclosure.png')}" width="12px" height="12px"/>
                        </span>
                    </g:else>
                </div>

                <div class="jobsReport clear">
                    <g:render template="executionsReport" model="[executions:executions,jobs:jobs,options:reportOptions]"/>
                </div>

                <g:if test="${total && max && total.toInteger() > max.toInteger()}">
                    <span class="info note">Showing ${executions.size()} of ${total}</span>
                </g:if>
                <span class="paginate"><g:paginate total="${total}" max="${max}" params="${paginateParams}"/></span>

                <g:ifServletContextAttribute attribute="RSS_ENABLED" value="true">
                <div>
                    <g:link controller="feed" action="reports" params="${paginateParams}" title="Completed Jobs Feed"><img src="${createLinkTo(dir:'images',file:'feed.png')}" width="14px" height="14px" alt=""/> RSS Feed</g:link>
                    <g:if test="${paginateParams}">
                        for the current filter
                    </g:if>
                </div>
                </g:ifServletContextAttribute>
             </td>
            <td style="text-align:left;vertical-align:top;width:200px; display:none" id="customizer" >
                <span class="prompt action" onclick="['customizer','customizer-toggle'].each(Element.toggle);">
                    Customize Report
                    <img src="${createLinkTo(dir:'images',file:'icon-tiny-disclosure-open.png')}" width="12px" height="12px"/>
                </span>
                <div class="presentation">
                    <table>
                        <tr>
                            <td><g:checkBox name="jobShow" value="${reportOptions?.job}" id="jobShow"/></td>
                            <td><label for="jobShow"><g:message code="jobcenter.jobquery.title.jobFilter"/></label></td>
                            <td><g:checkBox name="descShow" value="${reportOptions?.desc}" id="descShow"/></td>
                            <td><label for="descShow"><g:message code="jobcenter.jobquery.title.descFilter"/></label></td>
                        </tr>
                        <tr>
                            <td><g:checkBox name="userShow" value="${reportOptions?.user}" id="userShow"/></td>
                            <td><label for="userShow"><g:message code="jobcenter.jobquery.title.userFilter"/></label></td>
                            <td><g:checkBox name="statShow" value="${reportOptions?.stat}" id="statShow"/></td>
                            <td><label for="statShow"><g:message code="jobcenter.jobquery.title.statFilter"/></label></td>
                        </tr>
                        <tr>
                            <td><g:checkBox name="startShow" value="${reportOptions?.start}" id="startShow"/></td>
                            <td><label for="startShow"><g:message code="jobcenter.jobquery.title.startFilter"/></label></td>
                            <td><g:checkBox name="endShow" value="${reportOptions?.end}" id="endShow"/></td>
                            <td><label for="endShow"><g:message code="jobcenter.jobquery.title.endFilter"/></label></td>
                        </tr>
                        <tr>
                            <td><g:checkBox name="outShow" value="${reportOptions?.out}" id="outShow"/></td>
                            <td><label for="outShow"><g:message code="jobcenter.jobquery.title.outFilter"/></label></td>
                            <td><g:checkBox name="durationShow" value="${reportOptions?.duration}"  id="durationShow"/></td>
                            <td><label for="durationShow"><g:message
                                code="jobcenter.jobquery.title.durationFilter"/></label></td>
                        </tr>
                        <tr>
                            <td><g:checkBox name="objinfShow" value="${reportOptions?.objinf}" id="objinfShow"/></td>
                            <td><label for="objinfShow"><g:message code="jobcenter.jobquery.title.objinfFilter"/></label>
                            </td>
                            <td><g:checkBox name="cmdinfShow" value="${reportOptions?.cmdinf}" id="cmdinfShow"/></td>
                            <td><label for="cmdinfShow"><g:message code="jobcenter.jobquery.title.cmdinfFilter"/></label>
                            </td>
                        </tr>
                        <tr>
                            <td colspan="4">
                                <g:hiddenField name="customView" value="" id="customViewField"/>
                                <g:submitButton name="Filter" value="Update" onclick="\$('customViewField').value='true';return true;"/>
                            </td>
                        </tr>
                    </table>
                </div>
            </td>
        </tr>
    </table>
    </g:form>

</div>
</body>
</html>