<html>
  <head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="selectedMenu" content="Dashboard"/>
    <meta name="layout" content="base" />
    <title><g:message code="ctlcenter.app.name"/> - ${scheduledExecution?.jobName.encodeAsHTML()} : ${scheduledExecution?.description.encodeAsHTML()} : Execute <g:message code="ctlcenter.domain.ScheduledExecution.title"/>  &hellip;</title>
    <g:render template="/framework/remoteOptionValuesJS"/>
  </head>

  <body>

<div class="pageBody solo frame">
    <tmpl:execOptionsForm model="[scheduledExecution:scheduledExecution,crontab:crontab]"/>
</div>
  </body>
</html>


