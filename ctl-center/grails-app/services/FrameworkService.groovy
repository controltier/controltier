import com.controltier.ctl.common.*
import com.controltier.ctl.authorization.*
import com.controltier.ctl.utils.*

import org.springframework.beans.BeansException
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import com.controltier.ctl.types.Opts
import com.controltier.ctl.types.Opt
import com.controltier.ctl.CtlException
import org.apache.tools.ant.Project

/**
 * Interfaces with the AntDepo Framework object
 */
class FrameworkService implements ApplicationContextAware {

    boolean transactional = false

    boolean initialized = false
    def File varDir
    String ctlbase
    String moddir
    String depsdir

    def ApplicationContext applicationContext

    // implement ApplicationContextAware interface
    def void setApplicationContext(ApplicationContext ac) throws BeansException {
        applicationContext = ac;
    }

    def getCtlBase(){
        if (!initialized) {
            initialize()
        }
        return ctlbase;
    }


    // Initailize the AntDepo Framework
    def initialize() {
        if (!applicationContext){
            throw new IllegalStateException("ApplicationContext instance not found!")
        }
        def props = applicationContext.getServletContext().getAttribute("CTL_FRAMEWORK_PROPERTIES")
        if (!props){
            throw new IllegalStateException("Could not obtain CTL_FRAMEWORK_PROPERTIES from servlet context")
        }
        def propkeys = ["ctl.base", "framework.modules.dir", "framework.projects.dir", "framework.var.dir"]
        propkeys.each {
            if (!props.containsKey(it)) throw new RuntimeException("CTL framework property not found: "+ it)
        }
        
        ctlbase = props.getProperty("ctl.base")
        moddir= props.getProperty("framework.modules.dir")
        depsdir= props.getProperty("framework.projects.dir")
        log.warn("ctl.base is: "+ctlbase)

        initialized = true 
    }
   
    def getVarDir() {
        return varDir
    }

    /**
     * Return a list of FrameworkProject objects
     */
    def projects (Framework framework) {
        return new ArrayList(framework.getFrameworkProjectMgr().listFrameworkProjects())
    }

    def existsFrameworkProject(String project, Framework framework) {
        return framework.getFrameworkProjectMgr().existsFrameworkProject(project)
    }
    
    def getFrameworkProject(String project, Framework framework) {
        return framework.getFrameworkProjectMgr().getFrameworkProject(project)
    }

    /**
     * Return the list of modules for the project
     */
    def projectModules (String project, Framework framework) {
        def result = []
        def types = []
        def FrameworkProject d = getFrameworkProject(project,framework)
        types = d.getModuleLookup().listCmdModules()
        types.each { t ->
                result << (CmdModule) t
        }
        return result
    }
    def projectTypes (String project, Framework framework) {
        def result = []
        def types = []
        def FrameworkProject d = getFrameworkProject(project,framework)
        types = d.listChildren()
        types.each { t ->
                result << (FrameworkType) t
        }
        return result
    }

    def existsFrameworkType(String project, String type, Framework framework){

        if(framework.getFrameworkProjectMgr().existsFrameworkProject(project)){
            def FrameworkProject dep = framework.getFrameworkProjectMgr().getFrameworkProject(project)
            if(dep.existsChild(type)){
                return true
            }
        }
        return false;
    }
    /**
     * return true if the specified module exists
     */
    def existsModule(String project, String type, Framework framework){
        if(framework.getFrameworkProjectMgr().existsFrameworkProject(project)){
            def FrameworkProject dep = framework.getFrameworkProjectMgr().getFrameworkProject(project)
            if(dep.getModuleLookup().existsCmdModule(type)){
                return true
            }
        }
        return false;
    }

    def getFrameworkType(String project, String type, Framework framework) {
        return framework.getFrameworkProjectMgr().getFrameworkProject(project).getFrameworkType(type)
    }

    def projectObjects (String project, String type, Framework framework) {
        def result = []
        def objs = []
        def FrameworkType t = getFrameworkType(project, type,framework)
        return new ArrayList(t.listChildren())
    }

    def projectObjects (String project, Framework framework) {
        def result = []
        def objs = []
        def FrameworkProject d = framework.getFrameworkProjectMgr().getFrameworkProject(project)
        d.listChildren().each { FrameworkType t ->
            objs = t.listChildren()
            for (o in objs) {
                result << (FrameworkResourceInstance) o
            }
        }
        return result
    }


    /**
    * Return a list of FrameworkResourceInstances for the project
     */
    def projectObjects (FrameworkProject project, Framework framework) {
        def result = []
        def objs = []
        project.listChildren().each { FrameworkType t ->
            objs = t.listChildren()
            for (o in objs) {
                result << (FrameworkResourceInstance) o
            }
        }
        return result
    }
    def existsFrameworkResourceInstance(project, type, name, Framework framework) {
        if(project && framework.getFrameworkProjectMgr().existsFrameworkProject(project)){

            def FrameworkProject d = framework.getFrameworkProjectMgr().getFrameworkProject(project)
            if(type && d.existsChild(type)){
                def FrameworkType t = d.getFrameworkType(type)
                if(name && t.existsChild(name)){
                    return true;
                }
            }
        }
        return false;

    }

    def getFrameworkResourceInstance(project, type, name, Framework framework) {
        def FrameworkProject d = framework.getFrameworkProjectMgr().getFrameworkProject(project)
        def FrameworkType t = d.getFrameworkType(type)
        def FrameworkResourceInstance o = (FrameworkResourceInstance) t.getChild(name)
        return o
    }
    /**
     *  return true if the process view xml file exists.
     */
    def existsObjectProcessViewFile(project, type, name, Framework framework){
        if(!existsFrameworkResourceInstance(project,type,name,framework)){
            return false
        }
        def FrameworkResourceInstance obj =getFrameworkResourceInstance(project,type,name,framework)
        def processviewfilepath =new File(obj.getBaseDir(),"var/pview.xml").getAbsolutePath()
        if(!processviewfilepath || !new File(processviewfilepath).exists()){
            return false
        }else{
            return true
        }
    }
    /**
     *  Return a File object for the process view xml file for the specified object
     */
    def getObjectProcessViewFile(project,type,name,Framework framework){
        if(existsObjectProcessViewFile(project,type,name,framework)){
            def FrameworkResourceInstance obj =getFrameworkResourceInstance(project,type,name,framework)
            return new File(obj.getBaseDir(),"var/pview.xml")
        }else{
            return null;
        }
    }

    def userAuthorizedForCommand(user,project,type,name, command,Framework framework){
        def object
        if(!existsFrameworkProject(project,framework)){
            return false;
        }
        if(name && existsFrameworkResourceInstance(project,type,name,framework)){
            object= getFrameworkResourceInstance(project, type, name, framework)
        }
        if(!existsCommand(project,type,command,framework)){
            return false
        }
        def CmdHandler cmdhandler = getCommand(project, type, command, framework)

        return framework.getAuthorizationMgr().authorize(user,object?object:null,cmdhandler)
    }
    /**
     *  return true if the user is authorized to execute a script in the given project
     *
     * @param user username
     * @param project project name
     * @param script string of script
     * @param framework framework
     */
    def userAuthorizedForScript(user,project,script,Framework framework){

        return framework.getAuthorizationMgr().authorizeScript(user,project,script)
    }
    def getCommands(String project, String type, Framework framework) {
        def result = []
        def FrameworkProject d = framework.getFrameworkProjectMgr().getFrameworkProject(project)
        def IModuleLookup mlookup = d.getModuleLookup()
        def CmdModule module = mlookup.getCmdModule(type)       
        def names = []
        names = module.getAllCommandNames()
        names.each { name ->
                CmdHandler hdler = module.getCmdHandler(name)
            result << hdler
        }
        return result
    }
    def getCommandsFromModule(IModuleLookup mlookup, String type) {
        def result = []
        def CmdModule module = mlookup.getCmdModule(type)       
        def names = []
        names = module.getAllCommandNames()
        names.each { name ->
                CmdHandler hdler = module.getCmdHandler(name)
            result << hdler
        }
        return result
    }

    def existsCommand(project, type, command, Framework framework) {
        if(framework.getFrameworkProjectMgr().existsFrameworkProject(project)){
            def FrameworkProject d = framework.getFrameworkProjectMgr().getFrameworkProject(project)
            def IModuleLookup mlookup = d.getModuleLookup()
            if(mlookup.existsCmdHandler(type,command)){
                return true
            }
        }
        return false
    }
    def getCommand(project, type, command, Framework framework) {
        def FrameworkProject d = framework.getFrameworkProjectMgr().getFrameworkProject(project)
        def IModuleLookup mlookup = d.getModuleLookup()
        def CmdModule module = mlookup.getCmdModule(type)    
        def CmdHandler hdler = module.getCmdHandler(command)
        return hdler
    }
    def getCommandFromModule(IModuleLookup mlookup, type, command) {
        def CmdModule module = mlookup.getCmdModule(type)
        def CmdHandler hdler = module.getCmdHandler(command)
        return hdler
    }

    def getCommandOptions(project,type,command, Framework framework) {
        def result = []
        def opts = []
        def FrameworkProject d = framework.getFrameworkProjectMgr().getFrameworkProject(project)
        def IModuleLookup mlookup = d.getModuleLookup()
        def CmdModule module = mlookup.getCmdModule(type)    
        def CmdHandler hdler = module.getCmdHandler(command)
        opts = hdler.getOpts()
        return opts
    }
    def getFrameworkFromUserSession( session, request){
        if (!initialized) {
            initialize()
        }
        if(!session.Framework){
            String ctlbase=getCtlBase()
            log.warn("ctl.base is: ${ctlbase}")

            //determine list of possible acl roles
            List l = BaseAclsAuthorization.listRoles(new File(ctlbase, "etc"))
            
            List rolelist = getUserRoleList(request,l)
            session.roles=rolelist
            session.Framework = getFrameworkForUserAndRoles(session.user, rolelist, ctlbase)
        }
        return session.Framework;
    }
    def getFramework(){
        return getFrameworkForUserAndRoles(null,null)
    }
    def getFrameworkForUserAndRoles(String user, List rolelist){
        return getFrameworkForUserAndRoles(user, rolelist, getCtlBase())
    }
    public static Framework getFrameworkForUserAndRoles(String user, List rolelist, String ctlbase){
        def Framework fw = Framework.getInstance(ctlbase)
        if(null!=user && null != rolelist){
            def authen = new SingleUserAuthentication(user,"")
            def author = new SingleUserAclsAuthorization(fw,new File(ctlbase, "etc"), user, rolelist.toArray(new String[0]))
            fw.setAuthenticationMgr(authen)
            fw.setAuthorizationMgr(author)
        }
        fw.setAllowUserInput(false)
        return fw
    }

    def List getUserRoleList(request, List availableRoles){
        List rolelist = availableRoles.findAll {request.isUserInRole(it)}
        return rolelist
    }

    /**
     * Create a map of option name to value given an input argline.
     * Supports the form "-option value", and boolean "-option", which is given
     * the value of "true".  Other options are ignored. if a double-dash
     * is seen it is not interpreted, and --option is parsed as option name "-option".
     */
    def Map<String,String> parseOptsFromString(String argstring){
        if(!argstring){
            return null;
        }
        def String[] tokens=Opts.burst(argstring)
        return parseOptsFromArray(tokens)
    }
    def Map<String,String> parseOptsFromArray(String[] tokens){
        def Map<String,String> optsmap = new HashMap<String,String>()
        def String key=null
        for(int i=0;i<tokens.length;i++){
            if(tokens[i].startsWith("-") && tokens[i].length()>1){
                if(key){
                    //previous key was boolean flag, set to true
                    optsmap[key]="true"
                    key=null
                }
                key=tokens[i].substring(1)
            }else if(key){
                optsmap[key]=tokens[i]
                key=null
            }
        }
        if(key){
            optsmap[key]="true"
            key=null
        }
        return optsmap
    }
    /**
     * Parse an argstring for a collection off Opt instances.
     * @return a Map containing keys as argument names, and values as arguments, where the value is not
     * already the default for that argument.  Boolean arguments will have a value of "true" if they are present.
     */
    def Map parseSelectedOpts(Collection options, String selectedargstring, boolean ignoreRequired=false){
        def Opts opts = new Opts()
        def Project proj = new Project()
        opts.setProject(proj)
        def defs=[:]
        def optscol=[]
        if(ignoreRequired){
            //recreate each option with required=false
            options.each{Opt o ->
                Opt x = new Opt()
                x.setDefault (o.getDefault())
                x.setDefaultproperty(o.getDefaultproperty())
                x.setDescription(o.getDescription())
                x.setIgnoreBlank(o.getIgnoreblank())
                x.setIgnoremalformed(o.getIgnoremalformed())
                if(null!=o.getMaxargs()){
                    x.setMaxargs(o.getMaxargs())
                }
                x.setParameter(o.getParameter())
                x.setProperty(o.getProperty())
                x.setRequired(false)
                x.setType(o.getType())
                optscol<<x
            }
            options=optscol
        }
        options.each{Opt o ->
            o.setProperty(o.getParameter())
            opts.addConfiguredOpt(o)
            if(o.getDefault()!=null){
                defs[o.getParameter()]=o.getDefault()
            }
        }
        try {
            opts.parse(selectedargstring)

            def pmap = opts.getPropertyMap()
            def mmap = [:]
            pmap.each{key,value ->
                if(null==value){
                    mmap[key]="true"
                }else {
                    String[] ar = (String[])value

                    if(defs[key]!=ar[0]){
                        mmap[key]=ar[0]
                    }
                }
            }
            log.info("parsed argstring: "+selectedargstring+", opts: "+mmap)
            return mmap
        } catch (CtlException e) {
            log.error("error parsing selectedargstring: "+e.getMessage(),e)
            return null
        }
    }
}
