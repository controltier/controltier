<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8"/>
    <meta name="layout" content="base"/>
    <meta name="selectedMenu" content="Dashboard"/>
    <script type="text/javascript">

        function loadExec(id){
            $('busy').innerHTML='<img src="'+ appLinks.iconSpinner+'" alt=""/> Loading...';
            $('busy').show();
            new Ajax.Updater(
                'execDivContent',
                '${createLink(controller:"scheduledExecution",action:"executeInline")}',{
                parameters: "id="+id,
                 onSuccess: function(transport) {

                     if($('execFormCancelButton')){
                         $('execFormCancelButton').onclick=function(){unloadExec();return false;};
                     }else{
                         showError('Couldnt set cancel');
                     }
                     $('indexMain').hide();
                     $('execDiv').show();
                     $('busy').hide();
                 },
                 onFailure: function(response) {
                     $('busy').hide();
                     $('indexMain').show();
                     $('execDiv').hide();
                     showError("Error performing request: execute for ["+id+"]: "+response.statusText);
                 }
                });

        }
        function unloadExec(){
            $('execDiv').hide();
            $('indexMain').show();
            $('execDivContent').innerHTML='';
            $('busy').hide();
        }

        function showError(message){
             $("error").innerHTML+=message;
             $("error").show();
        }

        var dpref=[${params.dpref?params.dpref:dashboard}];
        var bfilters=${boxfilters.encodeAsJSON()};

        //set box filterselections
        function setFilter(name,value){
            if(!value){
                value="!"
            }
            var str=name+"="+value;
            new Ajax.Request("${createLink(controller:'user',action:'addFilterPref')}",{parameters:{filterpref:str}, evalJSON:true,onSuccess:function(response){
                _setFilterSuccess(response,name);
            }});
        }
        function _setFilterSuccess(response,name){
            var data=eval("("+response.responseText+")") // evaluate the JSON;
            if(data){
                bfilters=data['filterpref'];
                var tab=boxctl.updateDataForTab(name,{params:{filterName:bfilters[name]?bfilters[name]:'',compact:true}});
                boxctl.reloadTabForName(name);
            }
        }
        var links={
            queue:'${createLink(controller:"menu",action:"queueFragment")}',
            nodes:'${createLink(controller:"framework",action:"nodesFragment")}',
            workflows:'${createLink(controller:"menu",action:"workflowsFragment")}',
            events:'${createLink(controller:"reports",action:"eventsFragment")}',
            %{--timeline:'${createLink(controller:"reports",action:"timelineFragment")}',--}%
            resources:'${createLink(controller:"framework",action:"resourcesFragment")}'
        };
        var tLinks={
            queue:'${createLink(controller:"menu",action:"nowrunning")}',
            nodes:'${createLink(controller:"framework",action:"nodes")}',
            workflows:'${createLink(controller:"menu",action:"workflows")}',
            events:'${createLink(controller:"reports",action:"index")}',
            resources:'${createLink(controller:"framework",action:"resources")}'
        };
        function _updateBoxInfo(name,data){
            boxctl.updateDataForTab(name,data);
        }
        var boxctl ;
        function _pageInit(){
            boxctl=new WBoxController({views:{db1:'db1', /*db2:'db2',*/db3:'db3',db4:'db4',obox:'obox'},container:'dboxes',maxview:'obox',key:'dashboard'});
            boxctl.addBox('db1',new WBox('box1',{
                selectedTab:1,
                tabs:[
                    {name:'workflows',url:links['workflows'],title:'Workflows',linkUrl:tLinks['workflows'],params:{filterName:bfilters['workflows'],compact:true},
                        maximize:{
                            addParams:{vstyle:'full'},
                            removeParams:['compact']
                        }
                    },
                    {name:'queue',url:links['queue'],title:'Queue',linkUrl:tLinks['queue'],params:{}},
                    {name:'nodes',url:links['nodes'],title:'Nodes',linkUrl:tLinks['nodes'],params:{simple:true}}
                    ]
            }));
//            boxctl.addBox('db2',new WBox('box2',{tabs:[
//                {name:'workflows',url:links['workflows'],title:'Workflows',linkUrl:tLinks['workflows'],params:{}},
//            ]}));
            boxctl.addBox('db3',new WBox('box3',{tabs:[
                {name:'events',url:links['events'],title:'Events',linkUrl:tLinks['events'],params:{filterName:bfilters['events'],compact:true},
                    maximize:{ removeParams:['compact'] }
                },
            ]}));
            boxctl.addBox('db4',new WBox('box4',{tabs:[
                {name:'resources',url:links['resources'],title:'Resources',params:{simple:true}},
            ]}));
            boxctl._pageInit();
        }


        Event.observe(window,'load', _pageInit);

    </script>
</head>
<body>


<div class="pageBody solo" id="indexMain">
    <div >
        <g:render template="/common/messages"/>

        <!--content table-->
        <div class="error" id="errmsg"></div>
    <div id="error" class="error note" style="display:none;">
    </div>

        <div id="dboxes">
        <table cellspacing="0" cellpadding="0"  class="dashboxes">

            <tr>
                <td class="dashbox wide" colspan="2">
                    <div id="db1">
                        <span class="loading">Loading</span>
                    </div>
                </td>
                <!--<td class="dashbox small"  >-->
                    <!--<div id="db2">-->
                        <!--<span class="loading">Loading</span>-->
                    <!--</div>-->
                <!--</td>-->
            </tr>

            <tr>
                <td class="dashbox" >
                    <div id="db3">
                        <span class="loading">Loading</span>
                    </div>
                </td>
                <td class="dashbox small"  >
                    <div id="db4">
                        <span class="loading">Loading</span>
                    </div>
                </td>
            </tr>
        </table>
        </div>
        <div class="obox" id="obox" style="display:none"></div>

    </div>
</div>

<div id="execDiv" style="display:none">

    <div id="execDivContent" >

    </div>
</div>

</body>
</html>
