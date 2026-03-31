    <table>
        <tr>
            <td>

    <table width="300px">
        %{--<g:if test="${projects}">
            <tr class="project_group"><td class="key">Projects</td>
                <td class="value">
                    <g:each in="${projects}" var="project" status="i">
                        <g:if test="${i>0}">,</g:if> ${project.name}--}%
                    %{--<g:RCworkbenchObjectLink type="${node.type}" project="${project.name}" name="${node.nodename}" class="project">${project.name}</g:RCworkbenchObjectLink>--}%
                        %{--<g:RCworkbenchObjectLink type="${node.type}" project="${project.name}" name="${node.nodename}" class="project"--}%
                            %{--wbhref="/instances/InputByName.do"--}%
                            %{--title="Edit this node"--}%
                            %{--params="${[dispatchForward:'nuinodes',controller:'framework',action:'nodes']}"--}%
                        %{--><g:img file="icon-tiny-edit.png" width="12px" height="12px"/></g:RCworkbenchObjectLink>--}%
                    %{--</g:each>
                </td>
            </tr>
        </g:if>--}%
        <g:each in="${['hostname','osFamily','osArch','osVersion','osName','type',/*'ctlBase','ctlHome',*/'ctlUsername']}" var="key">
            <tr><td class="key"><g:message code="${'node.metadata.'+key}"/></td>
                <td class="value">${node[key]}</td></tr>
        </g:each>
        <tr><td class="key"><g:message code="node.metadata.tags"/></td>
            <td class="value">${node['tags']?node['tags'].join(','):''}</td></tr>
    </table>

            </td>
            <td style="vertical-align:top">
                <g:if test="${node.settings}">
                    <table width="300px">
                        <tr><th colspan="2" style="font-size:9pt;">Settings</th></tr>
                        <g:each var="setting" in="${node.settings.keySet()}">
                            <tr>
                                <td class="key setting">${setting}:</td>
                                <td class="setting Value">${node.settings[setting]}</td>
                            </tr>
                        </g:each>
                    </table>
                </g:if>
            </td>
        </tr>
    </table>