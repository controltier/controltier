<g:if test="${report}">
    <g:if test="${report instanceof ExecReport}">
        <g:if test="${report.jcExecId || report.jcJobId}">
            <g:render template="jobreportItem" model="[report:report]"/>
        </g:if>
        <g:else>
            <g:render template="commandreportItem" model="[report:report]"/>
        </g:else>
    </g:if>
    <g:if test="${report instanceof ModelReport}">
        <g:render template="modelreportItem" model="[report:report]"/>
    </g:if>
</g:if>
