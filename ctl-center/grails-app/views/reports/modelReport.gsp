<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="layout" content="base"/>
        <meta name="tabpage" content="modelReports"/>
        <meta name="selectedMenu" content="Events"/>
        <meta name="rssfeed" content="${createLink(controller:"feed",action:"modelReport",params:paginateParams)}"/>
        <title><g:message code="ctlcenter.app.name"/> - Workbench Activity</title>
    </head>
<body>
    <g:set var="reportOptions" value="${session.model_reports_options?session.model_reports_options:[end:true,author:true,context:true,title:true,reportId:true,message:true]}"/>
<div class="pageTop">
    <g:render template="menusPageTop" model="[menu:'events',submenu:'modelReport']"/>

    <div class="floatr">
        <a title="RSS 2.0" href="${createLink(controller:"feed",action:"modelReport",params:paginateParams)}"><img src="${resource(dir:'images',file:'feed.png')}" width="14px" height="14px" alt=""/> RSS</a>
    </div>
</div>
<div class="pageBody">
    <g:set var="wasfiltered" value="${paginateParams}"/>
    <g:form action="modelReport">
    <table cellspacing="10" cellpadding="0" class="queryTable">
        <tr>
        <td style="text-align:left;vertical-align:top; display:none;" id="filter" >

                        <span class="prompt action" onclick="Element.toggle('filter');if($('filterdispbtn')){Element.toggle('filterdispbtn');}">
                            Filter
                            <img src="${resource(dir:'images',file:'icon-tiny-disclosure-open.png')}" width="12px" height="12px"/>
                        </span>
                <div class="presentation filter">
                    <g:hiddenField name="max" value="${max}"/>
                    <g:hiddenField name="offset" value="${offset}"/>
                    <table class="simpleForm">
                       <g:render template="recentDateFilters" model="${[params:params]}"/>
                       <g:render template="advDateFilters" model="${[params:params,query:query,hideStart:true]}"/>
                       <g:render template="baseFilters" model="${[params:params,isWorkbenchPage:true]}"/>
                </table>

                        <div style="text-align:right;">
                            <g:actionSubmit value="Filter" action="ModelReport"/>
                        </div>
                        <span class="prompt">Restrict to:</span>
                        <div class="presentation">

                            <div>
                                <g:actionSubmit value="${g.message(code:'ctlcenter.domain.ScheduledExecution.title')+'s'}" action="Jobs"/>
                            </div>
                            <div>
                                <g:actionSubmit value="Commands" action="Commands"/>
                            </div>
                            <div>
                                <g:actionSubmit value="Filter All Events" action="index"/>
                            </div>

                        </div>
                        <div class="presentation">
                            <g:submitButton name="Clear" value="Reset Filter"/>
                        </div>

                </div>
            </td>
            <td style="text-align:left;vertical-align:top;">
                <div>
                    <g:if test="${displayParams}">
                        <g:link action="modelReport" params="${paginateParams}" title="Link to this query">
                        <span class="prompt">${total} Completed Event<g:if test="${total!=1}">s</g:if></span>
                        matching filter
                        </g:link>

                        <div style="padding:5px 0;margin:5px 0;" id='filterdispbtn'>
                            <span title="Click to modify filter" class="info textbtn query action" onclick="Element.toggle('filter');if($('filterdispbtn')){Element.toggle('filterdispbtn');}" >
                                <g:render template="displayFilters" model="${[displayParams:displayParams]}"/>
                                <img src="${resource(dir:'images',file:'icon-tiny-disclosure.png')}" width="12px" height="12px"/>
                            </span>
                        </div>
                    </g:if>
                    <g:else>
                        <g:link action="modelReport" params="${paginateParams}" title="Link to this query">
                        <span class="prompt">Completed Events (${total})</span>
                        </g:link>
                        <span class="prompt action" onclick="Element.toggle('filter');if($('filterdispbtn')){Element.toggle('filterdispbtn');}" id="filterdispbtn"  style="">
                            Filter
                            <img src="${resource(dir:'images',file:'icon-tiny-disclosure.png')}" width="12px" height="12px"/>
                        </span>
                    </g:else>
                </div>

                <div class="jobsReport clear">
                    <g:render template="baseReport" model="[reports:reports,options:reportOptions]"/>
                </div>

                <g:if test="${total && max && total.toInteger() > max.toInteger()}">
                    <span class="info note">Showing ${reports.size()} of ${total}</span>
                </g:if>
                <span class="paginate"><g:paginate total="${total}" max="${max}" params="${paginateParams}"/></span>

                %{--<g:ifServletContextAttribute attribute="RSS_ENABLED" value="true">--}%
                %{--<div>--}%
                    %{--<g:link controller="feed" action="reports" params="${paginateParams}" title="Completed Jobs Feed"><img src="${resource(dir:'images',file:'feed.png')}" width="14px" height="14px" alt=""/> RSS Feed</g:link>--}%
                    %{--<g:if test="${paginateParams}">--}%
                        %{--for the current filter--}%
                    %{--</g:if>--}%
                %{--</div>--}%
                %{--</g:ifServletContextAttribute>--}%
             </td>
            
        </tr>
    </table>
    </g:form>

</div>
</body>
</html>
