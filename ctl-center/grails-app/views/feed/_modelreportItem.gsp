<g:if test="${report}">
    <p> Workbench Model was Changed.
        <g:if test="${report.dateCompleted}">
            ( <g:formatDate date="${report.dateCompleted}" formatName="jobslist.date.format"/> )
        </g:if>
    </p>
    <p>
        <g:if test="${report.title}">
            ${report.title.encodeAsHTML()}
        </g:if>

        <g:if test="${report.rptItemType=='object'}">
            <g:RCworkbenchObjectLink maprefUri="${report?.maprefUri}" project="${report?.ctxProject}" name="${report?.ctxName}">${report?.ctxName}</g:RCworkbenchObjectLink>
            
            <g:if test="${report.ctxProject}">
                (${report.ctxProject})
            </g:if>
        </g:if>
        <g:if test="${report.rptItemType=='type'}">
            <g:RCworkbenchTypeLink project="${report?.ctxProject}" type="${report?.ctxType}">${report?.ctxType}</g:RCworkbenchTypeLink>

            <g:if test="${report.ctxProject}">
                (${report.ctxProject})
            </g:if>
        </g:if>
        <g:elseif test="${report.rptItemType=='project'}">
            <g:workbenchProjectLink project="${report?.ctxProject}" >${report?.ctxProject}</g:workbenchProjectLink>
        </g:elseif>
    </p>
    <p>by ${report.author} @ <g:relativeDate atDate="${report.dateCompleted}"/></p>

    <blockquote>
        ${report.message.encodeAsHTML()}
    </blockquote>
</g:if>
