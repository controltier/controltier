<html>
<head>
    <title><g:message code="ctlcenter.app.name"/> - Login Error</title>
    <link rel="stylesheet" href="${resource(dir:'css',file:'main.css')}"/>
    <g:render template="/common/css"/>
    <g:javascript library="prototype"/>

</head>
<body>
<div class="topbar">
    <g:link controller="menu" title="Return to menu"><img src="${resource(dir:'images',file:'logo-sm-controltier.png')}" alt="ControlTier"/> <g:message code="jobcenter.app.name"/></g:link>
    <span class="logininfo">Not logged in</span>
</div>
<div class="login">
    <div class="row head actiontitle">
        <img src="${resource(dir:'images',file:'icon-small-error.png')}" alt="Error."/>
        Login Error
    </div>

    <div class="message">
        <span class="error">Invalid username and password.</span>

        <p>
            <g:link action="index" controller="menu">Return to login page.</g:link>
        </p>
    </div>
</div>
<g:render template="/common/footer"/>
</body>
</html>
