<%
    response.setStatus(403,"Unauthorized") 
%>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="layout" content="base"/>
    <title>Unauthorized Execution</title>

</head>
<body>

<div id="nowRunningContent">
    <div class="pageTop">
    <div class="floatl">
        <span class="welcomeMessage error">Unauthorized Execution</span>
    </div>
    <div class="clear"></div>
    </div>
</div>
<div class="pageBody" id="execUnauthorized">
    <g:if test="${scheduledExecution}">
        <div id="error" class="error note" >
            <g:if test="${scheduledExecution.id}">
                <g:link controller="scheduledExecution" action="show" id="${scheduledExecution.id}">${scheduledExecution.jobName}</g:link> cannot be executed:
            </g:if>
            <g:else>
                ${scheduledExecution.jobName} cannot be executed:
            </g:else>
            User ${session.user} is not authorized to execute
            <g:if test="${scheduledExecution.adhocExecution}">
                scripts in the context: project ${scheduledExecution.project}
            </g:if>
            <g:else>
                the command in the context: ${scheduledExecution.project}:${scheduledExecution.type}:${scheduledExecution.name}:${scheduledExecution.command}
            </g:else>
        </div>
    </g:if>
    <g:elseif test="${context}">
        <div id="error" class="error note" >
            User ${session.user} is not authorized to execute the command in the context: ${context.project}:${context.type}:${context.name}:${context.command}
        </div>
    </g:elseif>
    <g:elseif test="${flash.error}">
        <div id="error" class="error note" >
            ${flash.error}
        </div>
    </g:elseif>

</div>
</body>
</html>
