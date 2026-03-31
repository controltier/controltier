<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="layout" content="base"/>
    <meta name="selectedMenu" content="Resources"/>
    <title>Resources</title>
    <script type="text/javascript">
        function showError(message) {
            $("error").innerHTML += message;
            $("error").show();
        }
    </script>
</head>
<body>

<body>
<div id="nowRunningContent">
    <div class="pageTop">
        <div class="floatl">
            <span class="welcomeMessage">Resources (${total})</span>
        </div>
        <div class="clear"></div>
    </div>
    <div class="pageBody">

        <g:set var="wasfiltered" value="${paginateParams?.keySet().grep(~/.*Filter|groupPath$/)}"/>

        <g:render template="objectsList" model="${[objects:allobjects,params:params,expanddetail:true]}"/>

        <g:if test="${total && max && total.toInteger() > max.toInteger()}">
            <span class="info note">Showing ${nowrunning?.size()} of ${total}</span>
        </g:if>
        <span class="paginate"><g:paginate action="resources" total="${total}" max="${max}"/></span>
    </div>
</div>
<div id="loaderror"></div>
</body>
</html>