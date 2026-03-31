<%--
used by FramworkController/listFrameworkResourceInstances action
--%>
<g:set var="rkey" value="${g.rkey()}"/>

    <g:if test="${objects}">
    <table cellpadding="0" cellspacing="0" width="100%">

            <% def seen=false %>
            <% def i =0 %>
            <g:each in="${objects.grep{it.value.object.type.name!='Node'}}" var="item">
                <g:set var="objid" value="${item.key}"/>
                <g:set var="objdata" value="${item.value}"/>
                <g:set var="object" value="${objdata.object}"/>
                <g:set var="module" value="${object.cmdModule}"/>
                <g:set var="typeName" value="${module.name}"/>
                
                <tr class=" ${i % 2 == 1 ? 'alternateRow':''} object_entry" id="objectSelect${i}">
                    <g:set var="resName" value="${object.name}"/>
                    <g:set var="resType" value="${object.type.name}"/>
                    <g:set var="resDesc" value="${object.description}"/>
                    <g:set var="resBase" value="${ object.properties.'entity.order' ? object.properties.'entity.order' : 'Resource'}"/>
                    <td class="objIdent" style="width:16px">
                        <g:if test="${expanddetail}">
                            <g:expander key="${rkey+'rdet_'+resName}"/>
                        </g:if>
                    </td>
                    <td >
                        <span class="object_ident" id="${rkey}${object.name}_key">
                            <img src="${resource(dir:'images',file:'icon-small-'+resBase+'Object.png')}"
                                 alt="${resBase}"  width="16px" height="16px"/>&nbsp;${resName}
                            [${resType}]

                            <g:link controller="reports" action="index" params="${[objFilter:resName,typeFilter:resType]}" title="Events for ${resName}[${resType}]">
                                <g:img file='icon-tiny-Reportcenter.png' width="12px" height="12px"/>
                            </g:link>

                            <span  class="objdesc">
                                ${resDesc}
                            </span>
                        </span>

                        <g:if test="${expanddetail}">
                            <div id="${rkey}rdet_${resName}" class="detail_content nodedetail" style="display:none">
                                <g:render template="resourceDetailsSimple" model="[resource:object,key:rkey+object.name+'_key']"/>
                            </div>
                        </g:if>
                        <g:else>
                            <g:render template="resourceTooltipView" model="[resource:object,key:rkey+object.name+'_key']"/>
                        </g:else>
                    </td>
                    <g:if test="${!params.simple}">
                    <td>
                        <g:expander key="${rkey+'proj_list_'+resName}">Projects (${objdata.projects?objdata.projects.size():0})</g:expander>
                        
                        <div class="project_list entry_list" id="${rkey}proj_list_${resName}" style="display:none">
                        <g:each in="${objdata.projects}" var="project">
                            <div>
                            <g:RCworkbenchObjectLink type="${resType}" project="${project.name}" name="${resName}" class="project"
                                title="View ${resName} in project ${project.name}"
                            >${project.name}</g:RCworkbenchObjectLink>
                            <g:RCworkbenchObjectLink type="${resType}" project="${project.name}" name="${resName}" class="project"
                                wbhref="/instances/Input.do"
                                title="Edit this resource in project ${project.name}"
                                params="${[dispatchForward:'nui',nuiController:'framework',nuiAction:'resources']}"
                            ><g:img file="icon-tiny-edit.png" width="12px" height="12px"/></g:RCworkbenchObjectLink>
                            </div>
                        </g:each>
                        </div>
                    </td>
                    </g:if>
                </tr>
                <% i++ %>
            </g:each>
    </table>
</g:if>
<g:else>
    <span class="info note">None</span>
</g:else>

<g:javascript>
    if(typeof(initTooltipForElements)=='function'){
        initTooltipForElements('tr.object_entry span.object_ident');
    }
</g:javascript>