<%--
 Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
  
 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at
 
      http://www.apache.org/licenses/LICENSE-2.0
 
 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
 
 More information on this software can be found at: http://controltier.org
 
 --%>
 <%--
    workflowsFull.gsp
    
    Author: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
    Created: Feb 9, 2010 11:14:07 AM
    $Id$
 --%>


<%-- define form display conditions --%>
<g:set var="isAdhocFilterTrue" value="${null!=params.adhocExecutionFilter && params.adhocExecutionFilter && !'false'.equals(params.adhocExecutionFilter)}"/>
<g:set var="isAdhocFilterFalse" value="${null!=params.adhocExecutionFilter && 'false'.equals(params.adhocExecutionFilter)}"/>
<g:set var="isAdhocFilterEither" value="${null==params.adhocExecutionFilter || ''.equals(params.adhocExecutionFilter)}"/>
<g:set var="isCompact" value="${params.compact?true:false}"/>

<g:set var="rkey" value="${g.rkey()}"/>

<g:if test="${session.user && User.findByLogin(session.user)?.jobfilters}">
    <g:set var="filterset" value="${User.findByLogin(session.user)?.jobfilters}"/>
</g:if>

<div id="${rkey}wffilterform">
        <g:if test="${flash.message}">
            ${flash.message}
        </g:if>
        <g:if test="${flash.error}">
            <span class="error note">${flash.error}</span>
        </g:if>
    <g:if test="${!params.compact}">
        <auth:allowed job="[jobName:'create',groupPath:'ui']" name="${UserAuth.WF_CREATE}">
        <div class=" buttonholder floatr" >
            <g:link controller="scheduledExecution" action="create" class=" button textaction"><g:img file="icon-small-add.png" width="14px" height="14px"/>
                New <g:message code="ctlcenter.domain.ScheduledExecution.title"/>&hellip;</g:link>
        </div>
        </auth:allowed>
    </g:if>
    <g:set var="wasfiltered" value="${paginateParams.keySet().grep(~/(?!proj).*Filter|groupPath|idlist$/)}"/>
    <g:if test="${params.createFilters}">
        <span class="note help">
            Enter filter parameters below and click "save this filter" to set a name and save it.
        </span>
    </g:if>
    <g:set var="filtersOpen" value="${params.createFilters||params.editFilters||params.saveFilter?true:false}"/>
    <table cellspacing="0" cellpadding="0" width="100%">
        <tr>

            <td style="text-align:left;vertical-align:top;width:200px; ${wdgt.styleVisible(if:filtersOpen)}" id="${rkey}filter" >
            <g:form action="jobs" method="get">
                <g:if test="${params.compact}">
                    <g:hiddenField name="compact" value="${params.compact}"/>
                </g:if>
                <span class="prompt action" onclick="['${rkey}filter','${rkey}filter-toggle'].each(Element.toggle);if(${isCompact}){$('${rkey}wfcontent').toggle();}">
                    Filter
                    <img src="${resource(dir:'images',file:'icon-tiny-disclosure-open.png')}" width="12px" height="12px"/>
                </span>
                <g:render template="/common/queryFilterManager" model="${[rkey:rkey,filterName:filterName,filterset:filterset,update:rkey+'wffilterform',deleteActionSubmitRemote:[controller:'menu',action:'deleteJobfilter',params:[fragment:true]],storeActionSubmitRemote:[controller:'menu',action:'storeJobfilter',params:[fragment:true]]]}"/>
                
                <div class="filter">

                            <g:hiddenField name="max" value="${max}"/>
                            <g:hiddenField name="offset" value="${offset}"/>
                        <table class="simpleForm">
                            <g:if test="${params.idlist}">
                                <tr>
                                    <td><label for="${rkey}idlist"><g:message code="jobcenter.jobquery.title.idlist"/></label>:</td>
                                    <td><g:textField name="idlist" id="${rkey}idlist" value="${params.idlist}" /></td>
                                </tr>
                            </g:if>
                            <tr>
                                <td><label for="${rkey}jobFilter"><g:message code="jobcenter.jobquery.title.jobFilter"/></label>:</td>
                                <td><g:textField name="jobFilter" id="${rkey}jobFilter" value="${params.jobFilter}" /></td>
                            </tr>
                            <%--<tr>
                                <td><label for="${rkey}projFilter"><g:message code="jobcenter.jobquery.title.projFilter"/></label>:</td>
                                <td><g:textField name="projFilter" id="${rkey}projFilter" value="${params.projFilter}"/></td>
                            </tr>--%>
                            <tr>
                                <td><label for="${rkey}groupPath"><g:message code="jobcenter.jobquery.title.groupPath"/></label>:</td>
                                <td><g:textField name="groupPath" id="${rkey}groupPath" value="${params.groupPath}"/></td>
                            </tr>
                            <tr>
                                <td><label for="${rkey}descFilter"><g:message code="jobcenter.jobquery.title.descFilter"/></label>:</td>
                                <td><g:textField name="descFilter" id="${rkey}descFilter" value="${params.descFilter}"/></td>
                            </tr>
                            <tr>
                                <td><label for="${rkey}additionalFilter"><g:message code="jobcenter.jobquery.title.additionalFilter"/></label>:</td>
                                <td><g:textField name="additionalFilter" id="${rkey}additionalFilter" value="${params.additionalFilter}"/></td>
                            </tr>
                            <tr>
                                <td><label for="${rkey}loglevelFilter"><g:message code="jobcenter.jobquery.title.loglevelFilter"/></label>:</td>
                                <td><g:select name="loglevelFilter" id="${rkey}loglevelFilter" value="${params.loglevelFilter}"
                                    from="${['1. Debug','2. Verbose','3. Information','4. Warning','5. Error']}"
                                    keys="${['DEBUG','VERBOSE','INFO','WARN','ERR']}"
                                    noSelection="${['':'-any-']}"
                                  /></td>
                            </tr>
                            <tr>
                                <td><g:message code="jobcenter.jobquery.title.adhocExecutionFilter"/>:</td>
                                <td id="adhocFilterPick_${rkey}">
                                    <div>
                                        <g:radio name="adhocExecutionFilter" value="" checked="${isAdhocFilterEither}" id="${rkey}adhocAny" onclick="_set_adhoc_filters"/>
                                        <label class="action" for="${rkey}adhocAny">Either</label>
                                    </div>
                                    <div>
                                        <g:radio name="adhocExecutionFilter" value="false" checked="${isAdhocFilterFalse}" id="${rkey}adhocFalse" onclick="_set_adhoc_filters"/>
                                        <label class="action" for="${rkey}adhocFalse">Defined Command</label>
                                    </div>
                                    <div>
                                        <g:radio name="adhocExecutionFilter" value="true" checked="${isAdhocFilterTrue}" id="${rkey}adhocTrue" onclick="_set_adhoc_filters"/>
                                        <label class="action" for="${rkey}adhocTrue">Adhoc</label>
                                    </div>
                                </td>
                            </tr>
                            %{--<tbody class="filtergroup" id="${rkey}adhocFilters" style="${isAdhocFilterTrue ? '':'display:none;'}">--}%
                            <tbody class="filtergroup" id="${rkey}adhocFilters" style="${wdgt.styleVisible('if':isAdhocFilterTrue)}">
                                <tr>
                                    <td colspan="2" class="grouplabel">
                                        Adhoc <g:message code="ctlcenter.domain.ScheduledExecution.title"/> Filters
                                    </td>
                                </tr>
                                <tr>
                                    <td><label for="${rkey}adhocRemoteStringFilter"><g:message code="jobcenter.jobquery.title.adhocRemoteStringFilter"/></label>:</td>
                                    <td><g:textField name="adhocRemoteStringFilter" id="${rkey}adhocRemoteStringFilter" value="${params.adhocRemoteStringFilter}"/></td>
                                </tr>
                                <tr>
                                    <td><label for="${rkey}adhocLocalStringFilter"><g:message code="jobcenter.jobquery.title.adhocLocalStringFilter"/></label>:</td>
                                    <td><g:textField name="adhocLocalStringFilter" id="${rkey}adhocLocalStringFilter" value="${params.adhocLocalStringFilter}"/></td>
                                </tr>
                                <tr>
                                    <td><label for="${rkey}adhocFilepathFilter"><g:message code="jobcenter.jobquery.title.adhocFilepathFilter"/></label>:</td>
                                    <td><g:textField name="adhocFilepathFilter" id="${rkey}adhocFilepathFilter" value="${params.adhocFilepathFilter}"/></td>
                                </tr>
                                <tr>
                                    <td><label for="${rkey}argStringFilter"><g:message code="jobcenter.jobquery.title.argStringFilter"/></label>:</td>
                                    <td><g:textField name="argStringFilter" id="${rkey}argStringFilter" value="${params.argStringFilter}"/></td>
                                </tr>
                            </tbody>
                            %{--<tbody class="filtergroup" id="${rkey}definedFilters"  style="${isAdhocFilterFalse? '':'display:none;'}">--}%
                            <tbody class="filtergroup" id="${rkey}definedFilters"  style="${wdgt.styleVisible('if':isAdhocFilterFalse)}">
                                <tr>
                                    <td colspan="2" class="grouplabel">
                                        Defined Command Filters
                                    </td>
                                </tr>
                                <tr>
                                    <td><label for="${rkey}objFilter"><g:message code="jobcenter.jobquery.title.objFilter"/></label>:</td>
                                    <td><g:textField name="objFilter" id="${rkey}objFilter" value="${params.objFilter}"/></td>
                                </tr>
                                <tr>
                                    <td><label for="${rkey}typeFilter"><g:message code="jobcenter.jobquery.title.typeFilter"/></label>:</td>
                                    <td><g:textField name="typeFilter" id="${rkey}typeFilter" value="${params.typeFilter}"/></td>
                                </tr>
                                <tr>
                                    <td><label for="${rkey}cmdFilter"><g:message code="jobcenter.jobquery.title.cmdFilter"/></label>:</td>
                                    <td><g:textField name="cmdFilter" id="${rkey}cmdFilter" value="${params.cmdFilter}"/></td>
                                </tr>
                            </tbody>

                            <tr>
                                <td colspan="2">
                                    <g:submitToRemote  value="Filter" name="filterAll" url="[controller:'menu',action:'workflowsFragment']" update="${rkey}wffilterform" />
                                    %{--<g:submitButton name="Filter" value="Filter"/>--}%
                                    %{--<g:submitButton name="Clear" value="Clear" />--}%
                                    <g:submitToRemote  value="Clear" name="clearFilter" url="[controller:'menu',action:'workflowsFragment',params:[Clear:'Clear']]" update="${rkey}wffilterform" />
                                </td>
                            </tr>
                            </table>
                </div>
            </g:form>

            </td>
            <td style="text-align:left;vertical-align:top;" id="${rkey}wfcontent">

                <div style="margin-bottom: 5px;">

                <g:if test="${wasfiltered}">

                    <g:if test="${!params.compact}">
                    <span class="prompt">${total} <g:message code="ctlcenter.domain.ScheduledExecution.title"/>s</span>
                        matching filter:
                    </g:if>

                        <g:if test="${filterset}">
                            <g:render template="/common/selectFilter" model="[noSelection:'-All-',filterset:filterset,filterName:filterName,prefName:'workflows']"/>
                            <!--<span class="info note">Filter:</span>-->
                        </g:if>
                    <g:if test="${!filterName}">
                        <span class="prompt action " onclick="['${rkey}filter','${rkey}filter-toggle','${rkey}fsave','${rkey}fsavebtn'].each(Element.toggle);if(${isCompact}){$('${rkey}wfcontent').toggle();}" id="${rkey}fsavebtn" title="Click to save this filter with a name">
                            save this filter&hellip;
                        </span>
                    </g:if>
                    <div style="padding:5px 0;margin:5px 0;" id='${rkey}filter-toggle'>
                            <span title="Click to modify filter" class="info textbtn query action" onclick="['${rkey}filter','${rkey}filter-toggle'].each(Element.toggle);if(${isCompact}){$('${rkey}wfcontent').toggle();}" >
                                <g:each in="${wasfiltered.sort()}" var="qparam">
                                    <span class="querykey"><g:message code="jobcenter.jobquery.title.${qparam}"/></span>:

                                    <g:if test="${paginateParams[qparam] instanceof java.util.Date}">
                                        <span class="queryvalue date" title="${paginateParams[qparam].toString().encodeAsHTML()}">
                                            <g:relativeDate atDate="${paginateParams[qparam]}"/>
                                        </span>
                                    </g:if>
                                    <g:else>
                                        <span class="queryvalue text">
                                            ${g.message(code:'jobcenter.jobquery.title.'+qparam+'.label.'+paginateParams[qparam].toString(),default:paginateParams[qparam].toString())}
                                        </span>
                                    </g:else>

                                </g:each>
                                <img src="${resource(dir:'images',file:'icon-tiny-disclosure.png')}" width="12px" height="12px"/>
                            </span>
                        </div>
                </g:if>
                <g:else>
                    <g:if test="${!params.compact}">
                    <span class="prompt"><g:message code="ctlcenter.domain.ScheduledExecution.title"/>s (${total})</span>
                    </g:if>

                    <span class="prompt action" onclick="['${rkey}filter','${rkey}filter-toggle'].each(Element.toggle);if(${isCompact}){$('${rkey}wfcontent').toggle();}" id="${rkey}filter-toggle">
                        Filter
                        <img src="${resource(dir:'images',file:'icon-tiny-disclosure'+(wasfiltered?'-open':'')+'.png')}"  width="12px" height="12px"/></span>
                    <g:if test="${filterset}">
                        <span style="margin-left:10px;">
                            <span class="info note">Choose a Filter:</span>
                            <g:render template="/common/selectFilter" model="[noSelection:'-All-',filterset:filterset,filterName:filterName,prefName:'workflows']"/>
                        </span>
                    </g:if>
                </g:else>
                </div>


                <span id="busy" style="display:none"></span>

                <g:if test="${ groupTree}">
                    <g:render template="groupTree" model="${[small:params.compact?true:false,groupTree:groupTree.subs,currentJobs:groupTree['jobs']?groupTree['jobs']:[],wasfiltered:wasfiltered?true:false,nowrunning:nowrunning,nextExecutions:nextExecutions,authMap:authMap,pviewexistsMap:pviewexistsMap,existsMap:existsMap,nowrunningtotal:nowrunningtotal,max:max,offset:offset,paginateParams:paginateParams,sortEnabled:true]}"/>
                </g:if>
                <g:if test="${unauthorizedcount && !g.isUserInRoleTest(role:'admin') && !g.isUserInRoleTest(role:'job_view_unauthorized')}">
                    <div class="note info">
                        ${unauthorizedcount} <g:message code="unauthorized.hidden.message" />
                    </div>
                </g:if>
            </td>
        </tr>
    </table>
</div>

<%-- template load script, adds behavior to radio buttons to hide appropriate form elements when selected --%>
<g:javascript>
    function _set_adhoc_filters(e){
        if($F(e.target)=='true'){
            $('${rkey}adhocFilters').show();
            $('${rkey}definedFilters').hide();
        }else if($F(e.target)=='false'){
            $('${rkey}adhocFilters').hide();
            $('${rkey}definedFilters').show();
        }else{
            $('${rkey}adhocFilters').hide();
            $('${rkey}definedFilters').hide();
        }
    }
    $$('#adhocFilterPick_${rkey} input').each(function(elem){
        Event.observe(elem,'click',function(e){_set_adhoc_filters(e)});
    });
    $$('#${rkey}wffilterform input').each(function(elem){
        if(elem.type=='text'){
            elem.observe('keypress',noenter);
        }
    });

</g:javascript>