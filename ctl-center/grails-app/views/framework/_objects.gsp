<%--
used by FramworkController/listFrameworkResourceInstances action
--%>
<g:set var="rkey" value="${g.rkey()}"/>
<g:set var="isObjectContext" value="${params.selectedname}"/>
<g:if test="${modules }">
    <g:if test="${!nomodules}">
    <div style="margin-bottom:10px;margin-top:5px;" class="tabbar">
        <span class="action tab ${isObjectContext?'':'selected'} objlist_showModules_link" style="padding:5px;" onclick="_objlist_showModules(this.parentNode);">Modules</span>
        <span class="action tab ${isObjectContext?'selected':''} objlist_showObjects_link" style="padding:5px;" onclick="_objlist_showObjects(this.parentNode);">Resources</span>
    </div>
    </g:if>
    <table cellpadding="0" cellspacing="0" width="100%">

            <% def seen=false %>
            <% def i =0 %>
            <g:each in="${modules}" var="module">
                <g:set var="typeName" value="${module.name}"/>
                    <%
                    if(!params.selectedname && params.selectedtype && params.selectedtype==module.name.toString()){
                        seen=true
                    }
                    %>
                <g:set var="moduleObjects" value="${objects.findAll{ it.type.name==module.name}}"/>

                <g:if test="${!nomodules}">
                <tr onclick="moduleSelected('${module.name}','moduleSelect${i}',this.parent); return false;"
                    class="hilite action ${i%2==1?'alternateRow':''} module_entry ${!params.selectedname && params.selectedtype && params.selectedtype==module.name.toString() ? 'selected':''} no_object" id="moduleSelect${i}"
                    style="${isObjectContext?'display:none':''}"
                    title="Click to see commands for Module: ${module.name}"
                    moduleName="${module.name}"
                    >
                    <g:set var="resName" value="${module.name}"/>
                    <g:set var="resBase"
                           value="${ (module.properties.getProperty('type.order')) ? module.properties.getProperty('type.order') : 'module'}"/>
                    <g:set var="resDesc"
                           value="${ (module.properties.getProperty('module.description')) ? module.properties.getProperty('module.description') : ''}"/>

                    <td colspan="2"  class="objIdent">
                        <img src="${resource(dir:'images',file:'icon-small-'+resBase+'.png')}"
                             alt="${resBase}"  width="16px" height="16px"/>&nbsp;<span class="objType">${resName}</span>
                    </td>
                    <td  class="objdesc">
                        ${resDesc}
                    </td>
                </tr>
                </g:if>
                <g:if test="${moduleObjects}">
                 <tr class="${i%2==1?'alternateRow':''} module_entry has_object"
                        style="${!isObjectContext?'display:none':''}"
                        title="Click to see commands for Module: ${module.name}"
                        >
                        <g:set var="resName" value="${module.name}"/>
                        <g:set var="resBase"
                               value="${ (module.properties.getProperty('type.order')) ? module.properties.getProperty('type.order') : 'module'}"/>
                        <g:set var="resDesc"
                               value="${ (module.properties.getProperty('module.description')) ? module.properties.getProperty('module.description') : ''}"/>

                        <td colspan="2"  class="objIdent">
                            <img src="${resource(dir:'images',file:'icon-small-'+resBase+'.png')}"
                                 alt="${resBase}"  width="16px" height="16px"/>&nbsp;<span class="objType">${resName}</span>
                        </td>
                        <td  class="objdesc">
                            ${resDesc}
                        </td>
                    </tr>
                </g:if>
                <% i++ %>
                <g:each in="${moduleObjects}">
                    <%
                    if(params.selectedname && params.selectedname==it.name.toString() && params.selectedtype && params.selectedtype==it.type.name.toString()){
                        seen=true
                    }
                    %>
                    <tr onclick="objectSelected('${it.name}','${it.type.name}','objectSelect${i}',this.parent); return false;"
                        class="hilite action ${i%2==1?'alternateRow':''} object_entry ${params.selectedname && params.selectedname==it.name.toString() && params.selectedtype && params.selectedtype==it.type.name.toString() ? 'selected':''}" id="objectSelect${i}"
                        style="${!isObjectContext?'display:none':''}"
                        title="Click to see commands for Resource: ${it.name} [${it.type.name}]"
                        typeName="${it.type.name}"
                        objectName="${it.name}"
                    >
                        <g:set var="resName" value="${it.name}"/>
                        <g:set var="resType" value="${it.type.name}"/>
                        <g:set var="resBase"
                               value="${ (it.getProperty('entity.order')) ? it.getProperty('entity.order') : 'Resource'}"/>
                        <g:set var="resDesc"
                               value="${ (it.getProperty('entity.description')) ? it.getProperty('entity.description') : ''}"/>
                        <td width="20px">

                        </td>
                        <td class="objIdent">
                            <img src="${resource(dir:'images',file:'icon-small-'+resBase+'Object.png')}"
                                 alt="${resBase}"  width="16px" height="16px"/>&nbsp;${resName}
                        </td>
                        <td  class="objdesc">
                            ${resDesc}
                        </td>
                    </tr>
                    <% i++ %>
                </g:each>
            </g:each>
    </table>

        <%
            if(!seen && params.selectedname && params.selectedtype){
        %>
    <div class="info note">Old resource was not found.</div>
    <div>name: ${params.selectedname}</div>
    <div>type: ${params.selectedtype}</div>
        <%
            }
        %>
</g:if>
<g:elseif test="${notfound}">
    <div class="info note"  style="padding:5px;" >Choose a valid project.</div>
    %{--<div>Old name: ${params.selectedname}</div>--}%
    %{--<div>Old type: ${params.selectedtype}</div>--}%
</g:elseif>
<g:elseif test="${!objects && params.selectedname && params.selectedtype}">
    <div class="info note">No resources available.</div>
    <div>Old name: ${params.selectedname}</div>
    <div>Old type: ${params.selectedtype}</div>
</g:elseif>
<g:else>
    <span class="note empty">No resources available</span>
</g:else>

