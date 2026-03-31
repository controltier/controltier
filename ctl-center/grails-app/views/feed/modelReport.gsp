<%@ page contentType="text/xml;charset=UTF-8" %><%--
--%><g:set var="feedTitle" value="Workbench Model Reports Feed ${paginateParams?.size()>0?' (Filtered)':''}"/><%--
--%><g:set var="feedLink" value="${createLink(controller:'reports',action:'modelReport',params:paginateParams)}"/><%--
--%><g:set var="feedDescription" value="Recent Model Changes ${paginateParams?.size()>0?' (Filtered)':''}"/><%--
--%><g:set var="items" value="${[]}"/><%--
--%><g:each in="${reports}" var="report"><%--
--%><g:set var="item" value="[:]"/><%--
--%><%
        item.title=message(code:"modelReport.action.${report.actionType}.title")
        item.link=createLink(controller:'reports',action:'modelReport',id:report.id,params:paginateParams)
        if(report.rptItemType=='object'){
            item.title+=" "+report.ctxName
//            item.link=workbenchObjectLinkURL(maprefUri:report.maprefUri,project:report.ctxProject)
        }else if (report.rptItemType=='type'){
            item.title+=" "+report.ctxType
//            item.link=workbenchTypeLinkURL(project:report.ctxProject,type:report.ctxType)
        }else if(report.rptItemType=='project'){
            item.title+=" "+report.ctxProject
//            item.link=workbenchProjectLinkURL(project:report.ctxProject)
        }
        
        item.templateName="/feed/modelreportItem"
        item.model=[report:report]
        item.date=report.dateCompleted
        items<<item
    %><%--
--%></g:each><%--
--%><g:render template="/common/rssBase" model="[feedTitle:feedTitle,feedLink:feedLink,feedDescription:feedDescription,items:items]"/>