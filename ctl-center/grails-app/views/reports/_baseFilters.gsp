<%--
  Created by IntelliJ IDEA.
  User: greg
  Date: Aug 8, 2008
  Time: 5:23:27 PM
  To change this template use File | Settings | File Templates.
--%>
<g:if test="${isJobsPage}">
    <tr>
        <td><label for="jobFilter"><g:message code="reportcenter.jobquery.title.jobFilter"/></label>:</td>
        <td><g:textField name="jobFilter" value="${query.jobFilter}"/></td>
    </tr>
</g:if>
<g:elseif test="${!isCommandsPage && !isWorkbenchPage}">
    <tr>
        <td><label for="titleFilter"><g:message code="reportcenter.jobquery.title.titleFilter"/></label>:</td>
        <td><g:textField name="titleFilter" value="${query.titleFilter}"/></td>
    </tr>
</g:elseif>
<g:if test="${query.jobIdFilter}">
    <tr>
    <td><label for="jobIdFilter"><g:message code="reportcenter.jobquery.title.jobIdFilter"/></label>:</td>
    <td><g:textField name="jobIdFilter" value="${query.jobIdFilter}"/></td>
    </tr>
</g:if>

<tr>
<td><label for="projFilter"><g:message code="reportcenter.jobquery.title.projFilter"/></label>:</td>
<td><g:textField name="projFilter" value="${query.projFilter}"/></td>
</tr>
    <tr>
<td><label for="objFilter"><g:message code="reportcenter.jobquery.title.objFilter"/></label>:</td>
<td><g:textField name="objFilter" value="${query.objFilter}"/></td>
    </tr>
<g:if test="${!isCommandsPage && !isJobsPage}">
        <tr>
    <td><label for="maprefUriFilter"><g:message code="reportcenter.modelquery.title.maprefUriFilter"/></label>:</td>
    <td><g:textField name="maprefUriFilter" value="${query.maprefUriFilter}"/></td>
        </tr>
</g:if>
    <tr>
<td><label for="typeFilter"><g:message code="reportcenter.jobquery.title.typeFilter"/></label>:</td>
<td><g:textField name="typeFilter" value="${query.typeFilter}"/></td>
    </tr>
<g:if test="${!isWorkbenchPage}">
        <tr>
    <td><label for="controllerFilter"><g:message code="reportcenter.jobquery.title.controllerFilter"/></label>:</td>
    <td><g:textField name="controllerFilter" value="${query.hasProperty('controllerFilter')?query.controllerFilter:''}"/></td>
        </tr>
        <tr>
    <td><label for="cmdFilter"><g:message code="reportcenter.jobquery.title.cmdFilter"/></label>:</td>
    <td><g:textField name="cmdFilter" value="${query.cmdFilter}"/></td>
        </tr>
</g:if>
    <tr>
<td><label for="userFilter"><g:message code="reportcenter.jobquery.title.userFilter"/></label>:</td>
<td><g:textField name="userFilter" value="${query.userFilter}"/></td>
    </tr>
    <tr>
<td><label for="nodeFilter"><g:message code="reportcenter.jobquery.title.nodeFilter"/></label>:</td>
<td><g:textField name="nodeFilter" value="${query.nodeFilter}"/></td>
    </tr>
    <tr>
<td><label for="tagsFilter"><g:message code="reportcenter.jobquery.title.tagsFilter"/></label>:</td>
<td><g:textField name="tagsFilter" value="${query.tagsFilter}"/></td>
    </tr>
<tr>
    <tr>
<td><label for="reportIdFilter"><g:message code="reportcenter.jobquery.title.reportIdFilter"/></label>:</td>
<td><g:textField name="reportIdFilter" value="${query.reportIdFilter}"/></td>
    </tr>
<tr>
<td><label for="messageFilter"><g:message code="reportcenter.jobquery.title.messageFilter"/></label>:</td>
<td><g:textField name="messageFilter" value="${query.messageFilter}"/></td>
    </tr>
<g:if test="${!isWorkbenchPage}">
<tr>
    <td> <g:message code="reportcenter.jobquery.title.statFilter"/>:</td>
    <td>
        %{--<g:radio name="statFilter" value="succeed" checked="${query.statFilter=='succeed'}" id="statFilterTrue"/> <label for="statFilterTrue">Succeeded</label>--}%
        %{--<g:radio name="statFilter" value="fail" checked="${query.statFilter=='fail'}" id="statFilterFalse"/> <label for="statFilterFalse">Failed</label>--}%
        %{--<g:radio name="statFilter" value="" checked="${!query.statFilter}"  id="statFilter"/> <label for="statFilter">Either</label>--}%
        <g:select name="statFilter" from="${['succeed','fail']}" value="${query.statFilter}" noSelection="['':'Any']" valueMessagePrefix="status.label"/>
    </td>
</tr>
</g:if>
<g:elseif test="${!isCommandsPage && !isJobsPage}">
 <tr>
        <td> <g:message code="reportcenter.modelquery.title.itemTypeFilter"/>:</td>
        <td>
            <div>

            <g:radio name="itemTypeFilter" value="object" checked="${query.itemTypeFilter=='object'}" id="itemTypeFilterCreate"/> <label for="itemTypeFilterCreate">Resource</label>
            <g:radio name="itemTypeFilter" value="type" checked="${query.itemTypeFilter=='type'}" id="itemTypeFilterDelete"/> <label for="itemTypeFilterDelete">Type</label>
            </div>
            <div>
            <g:radio name="itemTypeFilter" value="project" checked="${query.itemTypeFilter=='project'}" id="itemTypeFilterUpdate"/> <label for="itemTypeFilterUpdate">Project</label>
            <g:radio name="itemTypeFilter" value="" checked="${!query.itemTypeFilter}"  id="itemTypeFilter"/> <label for="itemTypeFilter">Any</label>
            </div>
        </td>
    </tr>
    <tr>
        <td> <g:message code="reportcenter.modelquery.title.actionTypeFilter"/>:</td>
        <td>
            <div>

            <g:radio name="actionTypeFilter" value="create" checked="${query.actionTypeFilter=='create'}" id="actionTypeFilterCreate"/> <label for="actionTypeFilterCreate">Create</label>
            <g:radio name="actionTypeFilter" value="delete" checked="${query.actionTypeFilter=='delete'}" id="actionTypeFilterDelete"/> <label for="actionTypeFilterDelete">Delete</label>
            </div>
            <div>
            <g:radio name="actionTypeFilter" value="update" checked="${query.actionTypeFilter=='update'}" id="actionTypeFilterUpdate"/> <label for="actionTypeFilterUpdate">Update</label>
            <g:radio name="actionTypeFilter" value="" checked="${!query.actionTypeFilter}"  id="actionTypeFilter"/> <label for="actionTypeFilter">Any</label>
            </div>
        </td>
    </tr>
</g:elseif>
