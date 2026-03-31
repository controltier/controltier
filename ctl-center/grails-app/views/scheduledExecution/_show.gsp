<style type="text/css">
div.pflow.inactive{
    color:inherit;
}
div.pflow.inactive a{
    color:#666666;
}
div.pflow.inactive span.item span.cmdname a{
    color:#666666;
}
div.pflow.missing span.item span.cmdname a{
    color:#666666;
}
div.pflow.missingfail span.item span.cmdname a{
    color:#666666;
}

</style>
<g:set var="NODE_FILTERS" value="${['','Name','Type','Tags','OsName','OsFamily','OsArch','OsVersion']}"/>
<g:javascript>
  function loadPflowView(id,offset){
      var url='${createLink(controller:"scheduledExecution",action:"renderProcessViewPreviewFragment")}';

      if(null==$('pflowContent')){
          var div = document.createElement('div');
          div.setAttribute('id','pflowContent');
          $('commandPerform').appendChild(div);
      }

      $('pflowContent').loading();
      new Ajax.Updater( $('pflowContent'),url,{
         evalScripts:true,
         parameters: "id="+id ,
         onSuccess: function(transport) {

         },
         onFailure: function() {
             appendCmdOutputError("Error performing request: "+url);
             finishedExecution();
         }
     });
  }
    /** node filter preview code */

    var node_filter_keys=${NODE_FILTERS.encodeAsJSON()};
    var mnodetimer=null;
    var localnodeonly=false;
    function _updateMatchedNodes(data){
        var project="${scheduledExecution.project}";
        if(!project){
            return;
        }
        var params ={project:project,embedded:true,declarenone:true};
        if(localnodeonly){
            params['localNodeOnly']='true';
        }
        for(var i in node_filter_keys){
            var key=node_filter_keys[i];
            if(data['nodeInclude'+key]){
                params['nodeInclude'+key]=data['nodeInclude'+key];
            }
            if(data['nodeExclude'+key]){
                params['nodeExclude'+key]=data['nodeExclude'+key];
            }
        }
        if(data['nodeExcludePrecedence']=="true"){
            params['nodeExcludePrecedence']="true";
        }else{
            params['nodeExcludePrecedence']="false";
        }
        $('matchednodes').loading();
        new Ajax.Updater('matchednodes',"${createLink(controller:'framework',action:'nodesFragment')}",{parameters:params,evalScripts:true});
    }
  
</g:javascript>
<div class="pageTop">
    <div class="jobHead">
        <tmpl:showHead scheduledExecution="${scheduledExecution}"/>
        <g:if test="${!state || state!='saved'}">
        <div class="floatr">
            <g:form controller="scheduledExecution">
                <input type="hidden" name="id" value="${scheduledExecution?.id}"/>
                <input type="hidden" name="project" value="${params.project}"/>
                <input type="hidden" name="type" value="${params.type}"/>
                <input type="hidden" name="name" value="${params.name}"/>

                <div id="schedShowButtons">
                    <input type="submit" value="Delete" onclick="$('schedShowButtons').hide();$('scheduledExecDeleteConfirm').show();return false;"/>
                    <g:actionSubmit value="Copy"></g:actionSubmit>
                    <g:actionSubmit value="Edit"></g:actionSubmit>
                </div>
                <div id="scheduledExecDeleteConfirm" style="display:none;" class="confirmMessage">
                    Are you sure you want to delete this Job?
                    <input type="submit" value="No" onclick="$('schedShowButtons').show();$('scheduledExecDeleteConfirm').hide();return false;"/>
                    <g:actionSubmit action="delete" value="Yes"></g:actionSubmit>
                </div>


            </g:form>
        </div>

    </g:if>
        <div class="clear"></div>
    </div>
</div>
<div class="pageBody" id="schedExecPage">
<g:if test="${flash.message}">
    <div class="message">${flash.message}</div>
</g:if>
<g:if test="${message}">
    <div class="message">${message}</div>
</g:if>
<div class="pageMessage" id="showPageMessage" style="display: none;"></div>
<g:render template="/common/messages" />

<table class="simpleForm">
    <g:if test="${scheduledExecution!=null && scheduledExecution.id && scheduledExecution.scheduled}">
        <tr>
        <td class="label">Schedule:</td>
        <td>
            <tmpl:showCrontab scheduledExecution="${scheduledExecution}" crontab="${crontab}"/>
        </td>
        </tr>
        <tr>
        <td></td>
        <td>
        <g:if test="${nextExecution}">
                  <div >      Next execution
                        <g:relativeDate elapsed="${nextExecution}" untilClass="timeuntil"/>
                        at <span class="timeabs">${nextExecution}</span>
                  </div>
            </g:if>
        </td>
        </tr>
    </g:if>
    <tr>
        <td></td>
        <td>

<g:if test="${scheduledExecution!=null && scheduledExecution.id &&  (scheduledExecution.adhocExecution || ( objexists || !scheduledExecution.name)) && authorized  }">
        <g:link action="executeNow" class="action button textbtn" id="${scheduledExecution.id}">Run Job Now</g:link>
        <g:link action="execute" class="action button textbtn" id="${scheduledExecution.id}">Choose Options and Run Job&hellip;</g:link>
</g:if>
<g:elseif test="${scheduledExecution!=null && scheduledExecution.id &&  !scheduledExecution.adhocExecution && scheduledExecution.name && !objexists}">
    <span class="error info note"><g:message  code="notexist.job.run"/></span>
</g:elseif>
<g:elseif test="${scheduledExecution!=null && scheduledExecution.id &&  !authorized}">
    <span class="error info note"><g:message  code="unauthorized.job.run"/></span>
</g:elseif>
        </td>
    </tr>
    <g:if test="${pviewexists}">
        <tr>
            <td></td>
            <td>
                <div id="pflowContent">
                    <g:if test="${processviewlist}">
                        <g:render template="/execution/processView" model="[processviewlist:processviewlist,valid:true,scheduledExecution:scheduledExecution]"/>
                    </g:if>
                    <g:else>
                        <span class="action button textbtn" onmousedown="loadPflowView('${scheduledExecution.id}',0)">Preview Workflow</span>
                    </g:else>
                </div>
            </td>
        </tr>
    </g:if>
</table>
    <div class="schedExecPagePart">
        <g:expander key="schedExDetails${scheduledExecution?.id}">Details</g:expander>
        <div class="presentation" style="display:none" id="schedExDetails${scheduledExecution?.id}">
            <g:render template="/execution/execDetails" model="[execdata:scheduledExecution,pviewexists:pviewexists]"/>
        </div>
    </div>
<g:if test="${scheduledExecution?.extraInfo}">
<div class="schedExecPagePart">
    <g:expander key="schedExExtra${scheduledExecution?.id}">Additional Info</g:expander>
    <div class="presentation"  id="schedExExtra${scheduledExecution?.id}">
        <g:if test="${scheduledExecution?.extraInfo}">
        <div class="extraInfo">
            ${scheduledExecution?.extraInfo.decodeMarkdown()}
        </div>
        </g:if>
        <g:else>
            <div class="note empty">None</div>
        </g:else>

    </div>
</div>
</g:if>

    <div class="schedExecPagePart">
        <g:set var="showExecs" value="${params.offset!=null}"/>
        <g:expander key="schedExPrev${scheduledExecution?.id}">Executions (${total})</g:expander>
        <div id="schedExPrev${scheduledExecution?.id}" class="presentation" style="${showExecs?'':'display: none;'} padding-top: 5px;">
     <table class="executionList" cellspacing="0" cellpadding="0" border="0">
        <% def exn=0; %>
        <g:each in="${executions}" var="execution">
            <g:set var="execLink" value="${createLink(controller:'execution',action:'follow',id:execution.id)}"/>
            <tr class=" ${exn%2==1 ? 'alternateRow':'normalRow'} hilite action">

                <td style="width:16px;" onclick="document.location='${execLink}';" id="exec-${execution.id}-spinner">
                    <g:if test="${null==execution.dateCompleted}">
                        <img src="${createLinkTo(dir:'images',file:'icon-tiny-disclosure-waiting.gif')}" alt=""/>
                    </g:if>
                    <g:else>
                    <img
                        src="${createLinkTo(dir:'images',file:'icon-tiny-'+(execution?.status=='true'?'ok':'warn')+'.png')}"
                        alt="" width="12px" height="12px"/>
                    </g:else>
                </td>
                <td class="user" onclick="document.location='${execLink}';">
                    ${execution.user}
                </td>

                <td class="dateStarted" title="started: ${execution.dateStarted}" onclick="document.location='${execLink}';">
                    <span class="timelabel">started:</span> <g:relativeDate atDate="${execution.dateStarted}" />
                </td>
                <g:if test="${execution.dateCompleted}" onclick="document.location='${execLink}';">
                    <td class="dateCompletedlabel" title="completed: ${execution.dateCompleted}">
                         <span class="timelabel">
                             <g:if test="${execution.status=='true'}">
                                 completed:
                             </g:if>
                             <g:elseif test="${execution.cancelled}">
                                 killed:
                             </g:elseif>
                             <g:else>
                                 failed:
                             </g:else>
                         </span>
                        </td>
                    <td  title="completed: ${execution.dateCompleted}" onclick="document.location='${execLink}';">
                        <g:relativeDate atDate="${execution.dateCompleted}"/>

                    </td>
                    <td class="sepL duration" onclick="document.location='${execLink}';">
                        <span class="timelabel">duration:</span> ${execution.durationAsString()}
                    </td>
                    <td style="padding:0px" class="sepL outputlink hilite action  ${execution.dateCompleted && execution?.status!='true'?'fail':''} ${!execution.dateCompleted?'nowrunning':''}"  >
                        <g:link title="Download execution output" controller="execution" style="display:block;padding:5px" action="downloadOutput" id="${execution.id}"><img src="${createLinkTo(dir:'images',file:'icon-small-file.png')}" alt="Download" title="Download output" width="13px" height="16px"/></g:link>
                    </td>
                </g:if>
                <g:else>
                    <td class="dateCompleted" colspan="2" onclick="document.location='${execLink}';" id="exec-${execution.id}-dateCompleted">
                    <span class="timenow">
                        now running
                    </span>
                    </td>
                    <td id="cancelcol-${execution.id}" colspan="2">
                        <%--
                        <g:link  class="action button small textbtn" controller="execution" action="follow" id="${execution.id}">Kill Job Now <img src="${createLinkTo(dir:'images',file:'icon-tiny-removex.png')}" alt="" width="12px" height="12px"/></g:link>
                        --%>

                        <span  class="action button small textbtn" id="cancellink-${execution.id}" onclick="['cancelconf-${execution.id}','cancellink-${execution.id}'].each(Element.toggle)">Kill Job Now <img src="${createLinkTo(dir:'images',file:'icon-tiny-removex.png')}" alt="" width="12px" height="12px"/></span>
                        <span id="cancelconf-${execution.id}" style="display:none" class="confirmMessage">
                            Really kill this job?

                            <span  class="action button small textbtn" onclick="['cancelconf-${execution.id}','cancellink-${execution.id}'].each(Element.toggle);">No</span>
                            <span  class="action button small textbtn" onclick="canceljob('${execution.id}','cancelcol-${execution.id}');">Yes</span>
                        </span>


                    </td>
                </g:else>

            </tr>
            <% exn++ %>
        </g:each>
    </table>
            <g:if test="${total && max && total.toInteger() > max.toInteger()}">
                <span class="info note">Showing ${max} of ${total}</span>
            </g:if>
            <span class="paginate"><g:paginate total="${total}" action="show" max="${max}" id="${scheduledExecution.id}"/></span>
        </div>
    </div>

</div>
