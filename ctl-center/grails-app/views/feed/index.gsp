<%@ page contentType="text/xml;charset=UTF-8" %><%--
--%><g:set var="feedTitle" value="Reports Feed ${paginateParams?.size()>0?' (Filtered)':''}"/><%--
--%><g:set var="feedLink" value="${createLink(controller:'reports',action:'index',params:paginateParams)}"/><%--
--%><g:set var="feedDescription" value="Recent Reports ${paginateParams?.size()>0?' (Filtered)':''}"/><%--
--%><g:set var="items" value="${[]}"/><%--
--%><g:each in="${reports}" var="report"><%--
--%><g:set var="item" value="[:]"/><%--
--%><%
        item.title=report.title
        if(report instanceof ExecReport){
            item.title=(report.status=='succeed'?'SUCCESS':'FAILURE')
            if(report.jcExecId || report.jcJobId){
                if(report.jcJobId){
                    item.link=createLink(controller:'reports',action:'jobs',params:paginateParams)
                    item.title+=": "+report.title
                }else if(report.adhocExecution && report.adhocScript){
                    if(report.adhocScript.size()>30){
                        item.title+=": "+report.adhocScript.substring(0,30)
                    }else{
                        item.title+=": "+report.adhocScript
                    }
                }else if(report.adhocExecution){
                    item.title+=": ctl-exec"
                }else if (report.jcExecId){
                    item.link=createLink(controller:'execution', action:'show',params:[id:report.jcExecId])
                    item.title+=": "+report.ctxCommand
                }
            }else{
                item.link=createLink(controller:'reports',action:'commands',id:report.id,params:paginateParams)
                if(report.adhocExecution && report.adhocScript){
                    if(report.adhocScript.size()>30){
                        item.title+=": "+report.adhocScript.substring(0,30)
                    }else{
                        item.title+=": "+report.adhocScript
                    }
                }else if(report.adhocExecution){
                    item.title+=": ctl-exec"
                }else {
                    item.title+=": "+report.ctxCommand
                }
            }
        }else if(report instanceof ModelReport){
            item.title=message(code:"modelReport.action.${report.actionType}.title")
            item.link=createLink(controller:'reports',action:'modelReport',id:report.id,params:paginateParams)
            if(report.rptItemType=='object'){
                item.title+=" "+report.ctxName
            }else if (report.rptItemType=='type'){
                item.title+=" "+report.ctxType
            }else if(report.rptItemType=='project'){
                item.title+=" "+report.ctxProject
            }
        }else{
            item.link=createLink(controller:'reports',action:'index',id:report.id,params:paginateParams)
        }
        item.templateName="/feed/basereportItem"
        item.model=[report:report]
        item.date=report.dateCompleted
        items<<item
%></g:each><g:render template="/common/rssBase" model="[feedTitle:feedTitle,feedLink:feedLink,feedDescription:feedDescription,items:items]"/>