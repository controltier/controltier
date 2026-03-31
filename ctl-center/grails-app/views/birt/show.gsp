<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="tabpage" content="list"/>
    <title><g:message code="ctlcenter.app.name"/> - BIRT Reports</title>
</head>
<body>

<div>
  <g:if test="${flash.message}">
     <div class="message">${flash.message}</div>
  </g:if>
    <div class="pageTop">
    <div style="margin-top:5px;margin-bottom:10px;">
      <g:link action="list">&larr; Return to BIRT report list</g:link>      
    </div>
    
    <g:set var="reportDesign" value="${report.rptdesign}"/>

    <div class="birtHead">
      <span class="birtIcon">
        <img src="${resource(dir:'images',file:'icon-large-birt.png')}" alt="birt" style="border:0;"/>
      </span>
      <span class="birtInfoPart">
         <span class="birtName">${reportDesign?.getProperty("displayName")}</span>
         <span class="birtDesc">${reportDesign?.getProperty("description")}</span>
      </span>
      </div>	
      <div class="clear"></div>
    </div>
    <div class="clear"></div>

    <div class="pageBody">

<g:form action="render">
<g:hiddenField name="name" value="${report.name}"/>
	  <table>
	    <g:each var="IParameterDefnBase" in="${report?.parameterDefns}">
	    <tr>
	      <td>${IParameterDefnBase?.promptText}:</td>
	      <td>
		<g:textField name="parameterDefns.${IParameterDefnBase?.name}"
		             value="${IParameterDefnBase?.defaultValue}" />
	      </td>
	    </tr>
	    </g:each>
	  </table> 
<g:submitButton name="render" value="Generate report" />

</g:form>

</div>
</body>
</html>
