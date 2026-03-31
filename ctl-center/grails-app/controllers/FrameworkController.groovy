import com.controltier.ctl.common.FrameworkProject
import com.controltier.ctl.common.FrameworkType
import com.controltier.ctl.common.FrameworkResourceInstance
import com.controltier.ctl.common.CmdHandler
import com.controltier.ctl.common.Framework
import com.controltier.ctl.common.IContext
import com.controltier.ctl.utils.FakeObjectContext
import com.controltier.ctl.types.Opts
import com.controltier.ctl.CtlException
import com.controltier.ctl.types.Opt
import com.controltier.ctl.common.CmdModule
import grails.converters.*
import com.controltier.ctl.common.Nodes
import com.controltier.ctl.common.INodeEntry
import com.controltier.ctl.tasks.controller.node.NodeSet
import com.controltier.ctl.common.IObject
import java.util.regex.PatternSyntaxException

class FrameworkController  {
    FrameworkService frameworkService
    ExecutionService executionService
    UserService userService

    def index = {
        redirect(action:"nodes")        
    }

    /**
     * This action returns a json object informing about whether the user is authorized
     * to run scripts in the current project context.
     * @param project the project name
     * @return object [authorized:true/false, found:true/false, project:project]
     */
    def testScriptAuth = {
        Framework framework = frameworkService.getFrameworkFromUserSession(session,request)
        def projectexists=true
        def auth=false
        if(!params.project || !frameworkService.existsFrameworkProject(params.project,framework)){
            projectexists=false
        } else {
            auth = frameworkService.userAuthorizedForScript(session.user,params.project,"*",framework)
        }
        render( [authorized:auth,found:projectexists,project:params.project] as JSON)
    }


    
    /**
     * Action used in ScheduledExecution/_edit.gsp - render objects to pick gvien a context
     */
    def listFrameworkResourceInstancesFragment = {
        Framework framework = frameworkService.getFrameworkFromUserSession(session,request)
        def objects = []
        def boolean notfound=false
        if(! frameworkService.existsFrameworkProject(params.project,framework)){
            notfound=true
        }else if (params.project && params.type) {
            objects = frameworkService.projectObjects(params.project, params.type, framework)
        } else if (params.project && ! params.type) {
            objects = frameworkService.projectObjects(params.project, framework)
        }
        def modules=[]
        if(!notfound){
            modules=frameworkService.projectModules(params.project, framework)
            modules = modules.sort{ CmdModule a, CmdModule b -> return a.name.compareTo(b.name)}
            objects = objects.sort { FrameworkResourceInstance a, FrameworkResourceInstance b -> return a.name.compareTo(b.name) }
        }
        render(template:"objects",model: ["project": params.project, "objects": objects,"modules":modules,notfound:notfound,params:params])
    }
    /**
     * Action used in Menu/dashboard.gsp - render all objects for all projects 
     */
    def resources = {
        Framework framework = frameworkService.getFrameworkFromUserSession(session,request)
        def objsbyProj = [:]
        def allobjs = [:]
        def total=0
        def projects=frameworkService.projects(framework)
        projects.each{FrameworkProject project->
            if( frameworkService.existsFrameworkProject(project.name,framework)){
                def modules=project.getModuleLookup().listCmdModules()
                modules = modules.sort{ CmdModule a, CmdModule b -> return a.name.compareTo(b.name)}
                def objects = frameworkService.projectObjects(project, framework)
                objects=objects.grep{it.type.name!='Node'}
                objects.each{FrameworkResourceInstance obj->
                    if(!allobjs[obj.type.name+":"+obj.name]){
                        allobjs[obj.type.name+":"+obj.name]=[object:obj,pobjects:[(project.name):obj],projects:[project],executions:[],nodes:[]]
                    }else{
                        allobjs[obj.type.name+":"+obj.name].pobjects[project.name]=obj
                        allobjs[obj.type.name+":"+obj.name].projects<<project
                    }
                }
                objects = objects.sort { FrameworkResourceInstance a, FrameworkResourceInstance b -> return a.name.compareTo(b.name) }
                objsbyProj[project.name]=[objects:objects,modules:modules]
                total+=objects.size()
            }
        }
        return [allobjects:allobjs,objectsbyproject: objsbyProj,params:params,total:total]
    }
    /**
     * Action used in Menu/dashboard.gsp - render all objects for all projects
     */
    def resourcesFragment = {
        def result = resources(params)
        render(template:"allobjects",model: result)
    }
    /**
     * Nodes action lists nodes in resources view, also called by nodesFragment and nodesData to
     * render a set of nodes via ajax
     */
    def nodes = { ExtNodeFilters query->

        def User u = userService.findOrCreateUser(session.user)
        def usedFilter=null
        if(!params.filterName && u && query.nodeFilterIsEmpty() && params.formInput!='true'){
            Map filterpref = UserController.parseKeyValuePref(u.filterPref)
            if(filterpref['nodes']){
                params.filterName=filterpref['nodes']
            }
        }
        if(params.filterName){
            //load a named filter and create a query from it
            if(u){
                NodeFilter filter = NodeFilter.findByNameAndUser(params.filterName,u)
                if(filter){
                    def query2 = filter.createExtNodeFilters()
                    //XXX: node query doesn't use pagination, as it is not an actual DB query
                    query=query2
                    def props=query.properties
                    params.putAll(props)
                    usedFilter=params.filterName
                }
            }
        }

        if(params['Clear']){
            query=new ExtNodeFilters()
            usedFilter=null
        }
        if(query && !query.project && session.project){
            query.project=session.project
        }
        Framework framework = frameworkService.getFrameworkFromUserSession(session,request)
        def allnodes = [:]
        def nodesbyproject = [:]
        def totalexecs = [:]
        def total=0
        NodeSet nset = ExecutionService.filtersAsNodeSet(query)
        def projects=[]
        def filterErrors=[:]
        projects=frameworkService.projects(framework)
        projects.each{FrameworkProject project->
            if(query.project ){
                try{
                    if(!NodeSet.matchRegexOrEquals(query.project,project.name)){
                        return
                    }
                }catch(PatternSyntaxException e){
                    filterErrors['project']='<pre>'+e.getMessage()+'</pre>'
                    return
                }
            }
            def nodes
            final Nodes nodes1 = project.getNodes()
            if(params.localNodeOnly){
                nodes=[nodes1.getNode(framework.getFrameworkNodeName())]
            }
            else if(nset && !(nset.include.blank && nset.exclude.blank)){
                //match using nodeset unless all filters are blank
                try {
                    nodes= nodes1.filterNodes(nset)
                } catch (PatternSyntaxException e) {
                    request.error='<pre>'+e.getMessage()+'</pre>'
                    filterErrors['filter']='<pre>'+e.getMessage()+'</pre>'
                    nodes=[]
                }
            }else if("true"==params.defaultLocalNode){
                //match only local node if filters are blank
                nodes=[nodes1.getNode(framework.getFrameworkNodeName())]
            }else{
                //match all nodes if filters are all blank
                nodes = nodes1.listNodes()
            }
//            nodes = nodes.sort { INodeEntry a, INodeEntry b -> return a.nodename.compareTo(b.nodename) }
            nodes.each{INodeEntry nd->
                if(null!=nd){
                    if(!allnodes[project.getName()+"/"+nd.nodename]){
                        total++
                        allnodes[project.getName()+"/"+nd.nodename]=[node:nd,projects:[project],project:project,executions:[],resources:[]]
                    }else{
                        allnodes[project.getName()+"/"+nd.nodename].projects<<project
                    }
                }
            }
            nodesbyproject[project.name]=[nodes:nodes,executions:[:]]
        }
        if(filterErrors){
            request.filterErrors=filterErrors
        }

        //get list of running jobs organized by node.
        /*def runningset=executionService.listNowRunning(framework,params.max?Math.max(Integer.parseInt(params.max),30):10)
        runningset.nowrunning.each{ Execution e->
            //determine project/node that the execution is running on
            def proj=e.project
            def dataset=nodesbyproject[proj]
            if(e.adhocExecution || e.doNodedispatch){
                def NodeSet nodeset = executionService.filtersAsNodeSet(e)
                dataset.nodes.each{INodeEntry node->
                    if(!nodeset.shouldExclude(node) || !e.doNodedispatch){
                        if(!dataset.executions[node.getNodename()]){
                            dataset.executions[node.getNodename()]=[e]
                        }else{
                            dataset.executions[node.getNodename()]<<e
                        }
                        allnodes[node.getNodename()].executions<<e
                        if(!totalexecs[node.getNodename()]){
                            totalexecs[node.getNodename()]=1
                        }else{
                            totalexecs[node.getNodename()]++
                        }
                    }
                }
            }else{
                //job is executing locally on the framework server node
                final String nodename = framework.getFrameworkNodeName()
                if(!dataset.executions[nodename]){
                    dataset.executions[nodename]=[e]
                }else{
                    dataset.executions[nodename]<<e
                }
                allnodes[nodename].executions<<e
                if(!totalexecs[nodename]){
                    totalexecs[nodename]=1
                }else{
                    totalexecs[nodename]++
                }
            }
            
        }
*/
        def resources=[:]
      /*  if(!params.noResources){
            //find resources per-node
            projects.each{FrameworkProject project->
                def nodes = nodesbyproject[project.name].nodes
                //get Deployments that match the project & node
                def resfile=project.getResourcesFile()
                nodes.each{INodeEntry nd->
                    def reslist=resfile.lookupObjects(nd)

                    allnodes[nd.nodename].resources.addAll(reslist)
                }

            }

        }*/
        def model=[
            allnodes: allnodes,
            nodesbyproject:nodesbyproject,
            params:params,
            total:total,
//            totalexecs:totalexecs,
//            jobs:runningset.jobs,
            resources:resources,
            query:query
        ]

        if(usedFilter){
            model['filterName']=usedFilter
        }
        return model
    }
    /**
     * nodesFragment renders a set of nodes in HTML snippet, for ajax
     */
    def nodesFragment = {ExtNodeFilters query->
        def result = nodes(query)
        render(template:"allnodes",model: result)
    }
    /**
     * Render JSON data for queried nodes
     */
    def nodesData = {ExtNodeFilters query->
        def result = nodes(query)
        if(params.project){
            render result.allnodes[params.project].nodes as JSON
        }else{
            render result.allnodes as JSON
        }
    }

    def storeNodeFilter={ExtNodeFilters query->
        def User u = userService.findOrCreateUser(session.user)
        if(!u){
            log.error("Couldn't find user: ${session.user}")
            flash.error="Couldn't find user: ${session.user}"
            return render(template:"/common/error")
        }
        def NodeFilter filter
        def boolean saveuser=false
        if(params.newFilterName && !params.existsFilterName){
            filter= new NodeFilter(query.properties)
            filter.name=params.newFilterName
            u.addToNodefilters(filter)
            saveuser=true
        }else if(params.existsFilterName){
            filter = NodeFilter.findByNameAndUser(params.existsFilterName,u)
            if(filter){
                filter.properties=query.properties
            }
        }else if(!params.newFilterName && !params.existsFilterName){
            flash.error="Filter name not specified"
            params.saveFilter=true
            chain(controller:'reports',action:'index',params:params)
        }
        if(!filter.save(flush:true)){
            flash.error=filter.errors.allErrors.collect { g.message(error:it) }.join("\n")
            params.saveFilter=true
            chain(controller:'reports',action:'index',params:params)
        }
        if(saveuser){
            if(!u.save(flush:true)){
//                u.errors.allErrors.each { log.error(g.message(error:it)) }
//                flash.error="Unable to save filter for user"
                flash.error=u.errors.allErrors.collect { g.message(error:it) }.join("\n")
                return render(template:"/common/error")
            }
        }
        redirect(controller:'framework',action:params.fragment?'nodesFragment':'nodes',params:[filterName:filter.name])
    }
    def deleteNodeFilter={
        def User u = userService.findOrCreateUser(session.user)
        if(!u){
            log.error("Couldn't find user: ${session.user}")
            flash.error="Couldn't find user: ${session.user}"
            return render(template:"/common/error")
        }
        def filtername=params.delFilterName
        final def ffilter = NodeFilter.findByNameAndUser(filtername, u)
        if(ffilter){
            ffilter.delete(flush:true)
            flash.message="Filter deleted: ${filtername}"
        }
        redirect(controller:'framework',action:params.fragment?'nodesFragment':'nodes',params:[compact:params.compact?'true':''])
    }


    /**
     * Action used in ScheduledExecution/_edit.gsp - render commands for a context
     */
    def listCommands = {
        Framework framework = frameworkService.getFrameworkFromUserSession(session,request)
        def commands = []
        def FrameworkResourceInstance object
        def boolean notfound=false
        def boolean staticonly = params.staticonly=="true"
        def authmap=[:]
        if (params.project && params.type && ( frameworkService.existsFrameworkType(params.project,params.type,framework)
            || staticonly && frameworkService.existsModule(params.project,params.type,framework))) {
            commands = frameworkService.getCommands(params.project, params.type,framework)
            //filter out unauthorized commands
            commands.each{ CmdHandler c ->
                authmap[c.getName()]=framework.getAuthorizationMgr().authorize(session.user,new FakeObjectContext(params.project,params.type), c)
            }
            commands = commands.sort {CmdHandler a, CmdHandler b -> return a.name.compareTo(b.name)}
            if(staticonly){
                commands = commands.findAll { CmdHandler c->
                    c.isStatic()
                }
            }
        }else{
            notfound=true
        }
        render(template:'commandsList', model:[project:params.project, type:params.type, commands:commands, params:params, notfound:notfound,authMap:authmap])
    }



    /**
     * Used internally by the renderCommandOptions action
     */
    def showCommand = {
        Framework framework = frameworkService.getFrameworkFromUserSession(session,request)
        def FrameworkType type
        def FrameworkResourceInstance object
        def CmdHandler handler
        def properties = [ : ]
        def options = []
        def boolean authorized=true
        if (params.project && params.type  && params.command) {
            if(params.type && params.name){
                type = frameworkService.getFrameworkType(params.project, params.type,framework)
                object = (FrameworkResourceInstance) type.getChild(params.name)
            }
            handler = frameworkService.getCommand(params.project, params.type, params.command,framework)
            options = handler.getOpts()
            authorized=framework.getAuthorizationMgr().authorize(session.user,object?object:null,handler)
        }
        ["object":object, "type":type, "command":handler, "options": options,authorized:authorized]
    }

    /**
     * Action used by ScheduledExecution/_edit.gsp - render options for a selected command
     */
    def renderCommandOptions = {
        def Map model = [:]
        try{
            model = showCommand(params)
        }catch(Exception e){
            log.warn("couldn't find selected command: ${params}",e)
            model['notfound']=true
        }

        if(params.selectedargstring && model.options){
            def mmap = frameworkService.parseSelectedOpts(model.options,params.selectedargstring,true)
            model['selectedoptsmap'] = mmap
        }
        model['selectedargstring']=params.selectedargstring
        model['paramsPrefix']=params.paramsPrefix
        render(template:'commandOptions',model:model)
    }

    def projectSelect={
        Framework framework = frameworkService.getFrameworkFromUserSession(session,request)
        def projects=frameworkService.projects(framework)
        session.projects=projects
        [projects:projects,project:session.project]
    }
    def selectProject={
        if(params.project){
            session.project=params.project
        }else{
            session.removeAttribute('project') 
        }
        render params.project
    }
}

