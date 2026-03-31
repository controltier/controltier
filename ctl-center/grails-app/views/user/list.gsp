e<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="layout" content="base"/>
    <meta name="selectedMenu" content="Admin"/>
    <title><g:message code="ctlcenter.app.name"/> - User List</title>
</head>

<body>

<div class="pageTop">
    <div class="floatl">
        <span class="welcomeMessage">Users</span>

        <span class="buttons">
    <g:link action="create" class="button textaction">
        <g:img file="icon-small-add.png" width="14px" height="14px"/>
    Add New Profile</g:link>
        </span>

    </div>
    <div class="clear"></div>
</div>

<div class="pageBody" id="userListPage">
    <g:render template="/common/messages"/>


    <table cellpadding="0" cellspacing="0" width="100%" class="userlist">
        <g:each in="${users}" var="user" status="index">
            <tmpl:userListItem user="${user}" index="${index}"/>
        </g:each>
    </table>

</div>
</body>
</html>


