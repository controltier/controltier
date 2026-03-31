<%--
  Created by IntelliJ IDEA.
  User: greg
  Date: Oct 17, 2008
  Time: 11:47:50 AM
  To change this template use File | Settings | File Templates.
--%>

<%@ page contentType="text/html;charset=UTF-8" %>
<g:render template="/common/messages" />

<g:if test="${processviewlist}">
<div class="pflowlist floatl">
    <%
        def lastindent=0;
        def idset=[:];
    %>
<g:each in="${processviewlist}" var="item" status="i">
    <g:set var="isref" value="${false}"/>
    <g:if test="${item.id}">
        <%
            idset[item.id]=item;
        %>
    </g:if>
    <g:if test="${!item.id && item.ref}">
        <%
            def curindent=item.indent;

            item=idset[item.ref];
            item.indent=curindent;
            isref=true;
        %>
    </g:if>
    <div id="pflow_${i}" class="pflow inactive">
        <%
            def indent=(item.indent?item.indent.toInteger():0)
        %>
        <span class="floatl">
        <img src="${resource(dir:'images',file:'blank.gif')}" width="${16 * indent}px" height="16px"/>
        </span>
        <span class="pflow item floatl">
        <span class="cmdname">
            <g:workbenchTypeLink project="${scheduledExecution.project}" type="${item.type}" tab="commands">
                ${item.command}
            </g:workbenchTypeLink>
        </span>
        &rarr;
        <g:workbenchObjectLink project="${scheduledExecution.project}" type="${item.type}" name="${item.object}">${item.object}</g:workbenchObjectLink>
        %{--[<g:workbenchTypeLink project="${scheduledExecution.project}" type="${item.type}">${item.type}</g:workbenchTypeLink>]--}%
            [${item.type}]

            <g:if test="${isref}">
                (&larr; shown previously)
            </g:if>
        </span>
        <span class="floatr nodename">
        <span class="floatl"  style="width:200px;">
            @ ${item.node}
        </span>
        </span>
<div class="clear"></div>
    </div>
</g:each>
<div class="clear"></div>
</div>

<div class="clear"></div>
<script>
loadPflowState = function() {
    return ${processviewlist.encodeAsJSON()} ;
};
if(typeof(_beginpflow)=='function'){
    _beginpflow(loadPflowState());
}
</script>
</g:if>
