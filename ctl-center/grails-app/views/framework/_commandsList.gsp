<%--
Template used by FrameworkController/listCommands action.
--%>
<g:if test="${commands}">
<table cellpadding="0" cellspacing="0">
        <% def i =0 %>
        <g:each in="${commands}" var="command">
            <tr onclick="commandSelected('${command.name}','commandSelect${i}',this.parent); return false;"
                class="hilite action ${i%2==1?'alternateRow':''} command_entry ${params.selectedcommand==command.name.toString()?'selected':''} ${authMap[command.name]?'':'unauthorized'}" id="commandSelect${i}"
                commandName="${command.name}"
                >
                <td>
                    <g:if test="${command.type=='dispatch' || command.type=='workflow'}">
                        <img src="${resource(dir:'images',file:'badge-'+command.type+'.png')}" alt="${command.type}"  width="16px" height="16px"/>
                    </g:if>
                    <g:elseif test="${command.type=='ant'}">
                        <img src="${resource(dir:'images',file:'badge-ant.png')}" alt="cmd"  width="24px" height="11px"/>
                    </g:elseif>
                    <g:else>
                        <img src="${resource(dir:'images',file:'badge-shell.png')}" alt="cmd" width="24px" height="11px"/>
                    </g:else>
                </td>
                <td class="cmdname">${command.name.encodeAsHTML()}</td>
                <td class="cmddescription">${command.description.encodeAsHTML()}</td>
                <td>
                <g:if test="${!authMap[command.name]}">
                    <img src="${resource( dir:'images',file:'icon-small-warn.png' )}" alt="${message(code:'unauthorized.command')}"  title="${message(code:'unauthorized.command')}" width="16px" height="16px"/>
                </g:if>
                </td>
            </tr>
            <% i++ %>
        </g:each>
</table>
</g:if>
<g:elseif test="${notfound}">
    <div class="info note" style="padding:5px;" >Choose a valid object.</div>
    %{--<div>Old value: ${params.selectedcommand}</div>--}%
</g:elseif>
<g:else>
    <div class="info note" style="padding:5px;" >None for this context. Select an object, or a Module with module-context commands.</div>
</g:else>

<%--
<g:select name="command" from="${commands*.name}" value="${params.selectedcommand}" onchange="commandSelected(this.value,'',null); " noSelection="['':'-Choose a Command-']"/>

--%>
