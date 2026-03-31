<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="tabpage" content="list"/>
    <title><g:message code="ctlcenter.app.name"/> - BIRT Reports</title>
</head>
<body>
<g:if test="${flash.message}">
    <div class="message">${flash.message}</div>
</g:if>
<div>
<div class="pageTop">
    <g:render template="/reports/menusPageTop" model="[menu:'birt',submenu:'all']"/>

<!--</div>-->
    <!--<div class="pageTop">-->
        <!--<div class="floatl">-->
           <!--<span class="welcomeMessage">Available BIRT reports</span>-->
        <!--</div>-->
	 
        <div class="clear"></div>
    </div>

    <div style="margin-left: 10px;">
    <span class="desc">
      The following BIRT report templates were found in: '${reportspath}'
      </span>
    </div>
    <div class="pageBody">
   

      <table>
	<g:each in="${reports}">
	<g:set var="reportDesign" value="${it.rptdesign}"/>
	<tr>
	  <td>
	    <g:set var="reportName" value="${it.name}"/>
	    <g:link action="show" params="[name: it.name]">${reportDesign.getProperty("displayName")}</g:link>
	  </td>
	  <td>
	    ${reportDesign.getProperty("description")}
	  </td>
	   <td>
	    ${reportDesign.getProperty("author")}
	  </td>
	</tr>
	</g:each>
      </table>
    </div>
</body>
</html>
