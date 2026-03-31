
<g:if test="${execution}">
  <g:link controller="framework" action="showObject" 
	  params="[project:execution?.project, type:execution?.type, name:execution?.name]"
	  >${execution}</g:link>
</g:if>
 
