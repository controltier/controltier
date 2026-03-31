<%--
  Created by IntelliJ IDEA.
  User: greg
  Date: Jan 15, 2010
  Time: 4:54:53 PM
  To change this template use File | Settings | File Templates.
--%>

<g:render template="objectsList" model="${[objects:allobjects,params:params]}"/>
<g:render template="/common/boxinfo" model="${[name:'resources',model:[title:'Resources',total:total]]}"/>