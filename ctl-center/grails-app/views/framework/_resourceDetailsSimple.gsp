<table >
    <g:if test="${projects}">
        <tr class="project_group"><td class="key">Projects</td>
            <td class="value">
                <g:each in="${projects}" var="project">
                    <g:RCworkbenchObjectLink type="${resource.type}" project="${project.name}" name="${resource.name}" class="project">${project.name}</g:RCworkbenchObjectLink>
                    <g:RCworkbenchObjectLink type="${resource.type}" project="${project.name}" name="${resource.name}" class="project"
                        wbhref="/instances/Input.do"
                        title="Edit this resource"
                        params="${[dispatchForward:'nuiresources']}"
                    ><g:img file="icon-tiny-edit.png" width="12px" height="12px"/></g:RCworkbenchObjectLink>
                </g:each>
            </td>
        </tr>
    </g:if>
    <g:each in="${['entity.deployment-basedir','entity.deployment-install-root','entity.deployment-startup-rank','entity.tags']}" var="key">
        <g:if test="${null!=resource.properties[key]}">
        <tr><td class="key"><g:message code="${'resource.metadata.'+key}"/></td>
            <td class="value">${resource.properties[key]}</td></tr>
        </g:if>
    </g:each>
</table>
