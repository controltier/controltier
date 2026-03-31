import java.util.*
import java.text.SimpleDateFormat
import com.controltier.ctl.common.FrameworkResourceInstance
import com.controltier.ctl.common.CmdModule;

class UtilityTagLib{
    def static  daysofweekkey = [Calendar.MONDAY,Calendar.TUESDAY,Calendar.WEDNESDAY,Calendar.THURSDAY,Calendar.FRIDAY,Calendar.SATURDAY,Calendar.SUNDAY];
    def public static daysofweekord = ScheduledExecution.daysofweeklist;
    def public static monthsofyearord = ScheduledExecution.monthsofyearlist;
	static returnObjectForTags = ['rkey','isUserInRoleTest']
    def frameworkService
    def roleService

    /**
     * Render an enclosed body if user role membership matches the assertion.  Attributes:
     *  'role'= name of role to check, 'member'= true/false [optional], 'altText'=failed assertion message [optional]
     *
     * if member is 'true' then the body is rendered if the user has the specified role.
     * if member is 'false' then the body is rendered if the user DOES NOT have the specified role.
     *
     * otherwise if altText is set, it is rendered.
     */
    def ifUserInRole={attrs,body->

        if(!attrs.role){
            throw new Exception("role attribute required: "+attrs.role)
        }
        def hasrole=roleService.isUserInRole(request,attrs.role)
        boolean has=(!attrs.member || attrs.member == "true")
        if(has && hasrole){
            out<<body()
        }else if(!has && !hasrole){
            out<<body()
        }else if(attrs.altText){
            out<<attrs.altText
        }
    }

    /**
     * Render an enclosed body if user role membership matches any of the roles.  Attributes:
     *  'roles'= list of roles to check, 'member'= true/false [optional], 'altText'=failed assertion message [optional]
     *
     * if member is 'true' then the body is rendered if the user has the specified role.
     * if member is 'false' then the body is rendered if the user DOES NOT have the specified role.
     *
     * otherwise if altText is set, it is rendered.
     */
    def ifUserInAnyRoles={attrs,body->
        def roles=attrs.roles
        if(!attrs.roles){
            throw new Exception("roles attribute required: "+attrs.roles)
        }
        if(roles instanceof String ){
            roles = roles.split(",") 
        }
        def hasrole=roleService.isUserInAnyRoles(request,roles)
        boolean has=(!attrs.member || attrs.member == "true")
        if(has && hasrole){
            out<<body()
        }else if(!has && !hasrole){
            out<<body()
        }else if(attrs.altText){
            out<<attrs.altText
        }
    }
    
    /**
     * Returns true if the user is in the specified role.
     * Attributes:
     *  'role'= name of role to check, 'member'= true/false [optional],
     *
     * if member is 'true' then true is returned if the user has the specified role.
     * if member is 'false' then true is returned if the user DOES NOT have the specified role.
     * otherwise false is returned
     */
    def isUserInRoleTest={attrs,body->
        if(!attrs.role){
            throw new Exception("role attribute required: "+attrs.role)
        }
        def hasrole=roleService.isUserInRole(request,attrs.role)
        boolean has=(null==attrs.member || attrs.member == "true")
        if(has && hasrole){
            return true
        }else if(!has && !hasrole){
            return true
        }
        return false
    }
    private static Random rand=new java.util.Random()
    /**
     * Return a new random string every time it is called.  Attrs are:
     * len: number of random bytes to use
     * format: printf format for the byte array, default is a hex string "%x"
     */
    def rkey={attrs,body->
        def len=4;
        if(attrs.len){
            len=attrs.len
        }
        def b = new byte[len]
        rand.nextBytes(b)
        return sprintf(attrs.format?attrs.format:'%x',b)
    }



    /**
    * Render expander component
     */
    def expander={attrs,body->
        if(body && !attrs.text){
            attrs.text=body()
        }
        out<<render(template:"/common/expander",model:attrs)
    }
    
    def dayOfWeek = { attrs, body ->

        def java.text.DateFormatSymbols DFS = new java.text.DateFormatSymbols(request.getLocale());
        def monthsArray = DFS.getMonths();
        def daysArray = DFS.getWeekdays();
        def daysofweek = [:];
        (0..<daysofweekord.size()).each{ i ->
            daysofweek[daysofweekord[i]]=daysArray[daysofweekkey[i]];
        }
        if(attrs.name){
            out << daysofweek[attrs.name]
        }else if(attrs.index){
            out << daysofweek[daysofweekord[attrs.index]]
        }else{
            throw new Exception("name or index attribute required")
        }
    }

    def eachDay = { attrs, body ->
        daysofweekord.each{ n ->
            body(n)
        }
    }

    def month = { attrs, body ->

        def java.text.DateFormatSymbols DFS = new java.text.DateFormatSymbols(request.getLocale());
        def monthsArray = DFS.getMonths();
        def monthsofyear = [:];
        (0..<12).each{ i ->
            monthsofyear[monthsofyearord[i]]=monthsArray[i];
        }
        if(attrs.name){
            out << monthsofyear[attrs.name]
        }else if(attrs.index){
            out << monthsofyear[attrs.index]
        }else{
            throw new Exception("name or index attribute required")
        }
    }

    def eachMonth = { attrs,body ->
        monthsofyearord.each{ n ->
            body(n)
        }
    }

    def daysOfWeekList = {
        return daysofweekord
    }

    def monthsOfYearList = {
        return monthsofyearord
    }

    def timeDuration = { attrs, body ->

        if (!attrs.start && !attrs.end && !attrs.time){
            return;
        }

        def long dms
        if(attrs.time){
            dms= (long)Math.floor(attrs.time / 1000.0)
        }else{
            def Date start = attrs.start
            def Date end = attrs.end
            if(null==start && null==end && null==time){
                return;
            }else if(null!=start && null==end){
                end = new Date()
            }
    //        def dms = (end.getTime() - start.getTime()).intdiv(1000)
            dms = (long)Math.floor((end.getTime()-start.getTime()) / 1000.0)
        }

            def s = dms % 60
            def md = (dms - s ).intdiv( 60 )
            def hd = md.intdiv(60)
            def m = md % 60
            def d =  hd.intdiv( 24 )
            def h = hd % 24
        def duration
        if (dms < 60)  {
            duration = "${s}s"
        } else if (dms < (5 * 60) ) {
//            duration = String.valueOf( dms.intdiv( 60) ) + "m"
            def val =  "${m}m"
            if(s > 0){
                val += "${s}s"
            }
            duration=val
        }else if(dms < (60 * 60) ){
            duration=  "${m}m"

        }else if (dms < (24 * 60 * 60)){
            def val = "${h}h"
            if(m > 0 ){
                val += "${m}m"
            }
            duration=val
        }else{
            def val = "${d}d"
            if(h > 0 ){
                val += "${h}h"
            }
            duration=val
        }

        out << duration 
    }

    def relativeDate = { attrs, body ->
        if(attrs.atDate){
            def Date date = attrs.atDate
            def Date nowdate = new Date()
            def Calendar cal = Calendar.getInstance()
            cal.setTime(date)
            def Calendar now = Calendar.getInstance()
            now.setTime(nowdate)
            def StringBuffer val = new StringBuffer()
            if(nowdate.getTime()-date.getTime() < 1000 * 60 * 60 * 24){
                if(cal.get(Calendar.DAY_OF_MONTH) != now.get(Calendar.DAY_OF_MONTH)){
                    val << new SimpleDateFormat("MMM d ha").format(date)
                }else{
                    //same date
                    val << new SimpleDateFormat("h:mm a").format(date)
                }
            }else if(nowdate.getTime()-date.getTime() < 1000 * 60 * 60 * 24 * 7){
                //within a week
                    val << new SimpleDateFormat("E ha").format(date)
            }else if(cal.get(Calendar.YEAR)!=now.get(Calendar.YEAR)){
                    val << new SimpleDateFormat("MMM d yyyy").format(date)
            }else{
                val << new SimpleDateFormat("M/d ha").format(date)
            }
            out << val
        }else if(attrs.elapsed || attrs.start && attrs.end){
            def Date date = attrs.elapsed
            def Date enddate = new Date()
            if(attrs.start && attrs.end){
                date = attrs.start
                enddate = attrs.end
            }
            def Calendar cal = Calendar.getInstance()
            cal.setTime(date)
            def Calendar now = Calendar.getInstance()
            now.setTime(enddate)
            def StringBuffer val = new StringBuffer()
            def long diff = (long)Math.floor((date.getTime()-enddate.getTime()) / 1000.0)
            def long test = Math.abs(diff)
//            val << " (diff:${date.getTime()-enddate.getTime()}) "


            def s = test % 60
            def md = (test - s ).intdiv( 60 )
            def hd = md.intdiv(60)
            def m = md % 60
            def d =  hd.intdiv( 24 )
            def h = hd % 24


            if(test < 60 ){
                val << "${s}s"
            }else if(test <  (5 * 60) ){
                val <<  "${m}m"
                if(s > 0){
                    val << "${s}s"
                }
            }else if(test < (60 * 60) ){
                val <<  "${m}m"

            }else if (test < (24 * 60 * 60)){
                val << "${h}h"
                if(m > 0 ){
                    val << "${m}m"
                }
            }else{
                val << "${d}d"
                if(h > 0 ){
                    val << "${h}h"
                }
            }

            if(diff > 0 && !attrs.end){
                out << "in "
            }
            out << "<span class=\"${diff > 0 ? (attrs.untilClass?attrs.untilClass:'until') : (attrs.agoClass?attrs.agoClass:'ago')}\" >"
            out << val.toString()
            out << "</span>"
            if(diff < 0 && !attrs.end){
                out << " ago"
            }
        } else {
            //do nothing.
            out << "?"
        }

    }

    def recentDescription = { attrs, body ->
        if(attrs.value){
            def matcher = attrs.value =~ /^(\d+)([hdwmy])$/
            if(matcher.matches()){
                def i = matcher.group(1).toInteger()
                def period
                switch(matcher.group(2)){
                    case 'h':
                        period="hour"
                        break
                    case 'd':
                        period="day"
                        break
                    case 'w':
                        period="week"
                    break
                    case 'm':
                        period="month"
                    break
                    case 'y':
                        period="year"
                    break
                }
                out << "${i} "
                if(i>1){
                    out << g.message(code:"time.unit.${period}.plural")
                }else{
                    out << g.message(code:"time.unit.${period}")
                }
            }
        }
    }

    /**
     * Render crontab item description.
     * attrs:
     * value: string value
     * unit: name of unit
     */
    def cronItem={attrs,body->
        def unit = attrs.unit
        def val=attrs.value
        def desc=''
        if(null==val){
            throw new Exception("value attribute required")
        }
        if('*'==val){
            out<<"every ${unit}"
        }else if(val=~/^[*0]\/\d+$/ && unit!='month'){
            def x=val.substring(2)
            def ch='th'
            if(x=='2'){
                ch='nd'
            }else if (x == '3') {
                ch='rd'
            }
            out<<"every ${x}${ch} ${unit}"
        }else{
            out<<"${unit} ${val}"
        }
    }

    /**
     * Generate an html anchor link.  map contains all the attributes of the "<A" tag,
     * and content will be the content of the tag.
     * if map contains both "href" and "params" then the params will be used to generate
     * query params for the href, and that will be used as the link URL.
     */
    def makeLink(map,content){
        def StringBuffer out = new StringBuffer()
        def href=map.href;
        if(map.params){
            def hrefc=href
            map.params.each{k,v->
                if(hrefc.lastIndexOf("?")>0){
                    hrefc+="&"
                }else{
                    hrefc+="?"
                }
                hrefc+="${k}=${v.encodeAsURL()}"
            }
            map.href=hrefc
            map.remove('params')
        }
        out<<"<a"
            map.each{k,v->
                out<<" ${k}=\"${v.encodeAsHTML()}\""
            }
        out<<">"
        if(content){
            out << content
        }
        out<<"</a>"
    }

    /**
     * Generate an html tag
     */
    def makeTag(name,map,content=null){
        def StringBuffer out = new StringBuffer()
        out<<"<${name}"
            map.attrs.each{k,v->
                if(v){
                    out<<" ${k}=\"${v.encodeAsHTML()}\""
                }
            }
        if(content){
            out<<">"
            out << content
            out<<"</${name}>"
        }else if(map.nocontent){
            out<<"/>"
        }

    }


    /**
    * Utility tag for declaring an <img> tag
     */
    def img={attrs,body->
        def myattrs=attrs.subMap(['title','class','width','height'])
        myattrs.src=resource(dir:'images',file:attrs.file)
        out<<makeTag("img",[nocontent:true,attrs:myattrs])
    }

    def workbenchLink = { attrs, body ->
        def wbUrl =servletContext.getAttribute("WORKBENCH_BASE_URL")
        if(wbUrl ){
            def title="Go To Workbench"
            if(attrs.title){
                title=attrs.title
            }
            if(attrs.path){
                wbUrl=wbUrl+attrs.path
            }
            out<<"<a title=\"${title.encodeAsHTML()}\" href=\"${wbUrl}\""
            if(attrs.style){
                out<<" style=\"${attrs.style}\""
            }
            if(attrs.class){
                out<<" class=\"${attrs.class}\""
            }
            out<<">"
            if(body){
                out << body()
            }else{
                out <<attrs.text?attrs.text:'Workbench'
            }
            out<<"</a>"
        }
    }

    def RCworkbenchLink = { attrs, body ->
        def wbUrl =grailsApplication.config.workbench.baseUrl
        if(wbUrl ){

            def title="Go To Workbench"
            def linkAttrs=[
                href:wbUrl,
                title:title
            ]
            attrs.each{k,v->
                switch(k){
                    case ['controller','action','text']:
                    break;
                    default:
                    linkAttrs[k]=v
                }
            }
            out << makeLink(linkAttrs,body?body():(attrs.text?attrs.text:'Workbench'))
        }
    }

    def workbenchObjectLink = { attrs,body ->
        def wbUrl =servletContext.getAttribute("WORKBENCH_BASE_URL")
        def FrameworkResourceInstance obj
        def framework = session.Framework
        if(wbUrl && attrs.project && attrs.type && attrs.name && framework && frameworkService.existsFrameworkResourceInstance(attrs.project,attrs.type,attrs.name,framework)){
            obj = frameworkService.getFrameworkResourceInstance(attrs.project,attrs.type,attrs.name,framework)
        }
        if(obj && obj.getProperties() && obj.getProperties().getProperty("entity.mapref-uri") && obj.getProperties().getProperty("entity.order")){
                def Properties props = obj.getProperties()
                def String uri = props.getProperty("entity.mapref-uri")
                def String ord = props.getProperty("entity.order")

                def title="View ${attrs.name} In Workbench"
                if(attrs.title){
                    title=attrs.title
                }
                def content=''
                if(body){
                    content=body()
                }
                else if(attrs.text){
                    content=attrs.text
                }else {
                    content=attrs.name
                }
                if(ord && attrs.noIcon!='true'){
                    content="<img src=\"${resource(dir:'images',file:'icon-small-'+ord+'Object.png')}\" alt=\"${ord}\" width=\"16px\" height=\"16px\"/> "+content
                }

                final Map params = [project: attrs.project, maprefUri: uri]
                out<< makeLink([title:title, href:"${wbUrl}/instances/View.do",params:params],content)

        }else if(body){
            out << body()
        }else{
            out <<attrs.name?attrs.name:'Invalid Name'
        }
    }

    def RCworkbenchObjectLink = { attrs,body ->
        def wbUrl =grailsApplication.config.workbench.baseUrl

        if(wbUrl && (attrs.maprefUri || attrs.name && attrs.type ) && attrs.project) {
            def String uri = attrs.maprefUri
            def String ord = attrs.order
            def String name = attrs.name

            def title="View ${name} In Workbench"
            def content=''
            if(body){
                content=body()
            }
            else if(attrs.text){
                content=attrs.text
            }else {
                content=attrs.name
            }
            if(ord && attrs.noIcon!='true'){
                content="<img src=\"${resource(dir:'images',file:'icon-small-'+ord+'Object.png')}\" alt=\"${ord}\" width=\"16px\" height=\"16px\"/> "+content
            }
            def wbhref="/instances/View.do"

            final Map params = [project: attrs.project]
            if(uri){
                params.maprefUri=uri;
            }else if(attrs.name && attrs.type){
                params.resourceName=attrs.name;
                params.resourceType=attrs.type;
                wbhref="/instances/ViewByName.do"
            }
            if(attrs.params){
                params.putAll(attrs.params)
            }

            if(attrs.wbhref){
                wbhref=attrs.wbhref
            }

            final Map linkAttrs = [title: title, href: "${wbUrl}${wbhref}", params: params]
            ['class','title','href'].each{attr->
                if(attrs[attr]){
                    linkAttrs[attr]=attrs[attr]
                }
            }

            out<< makeLink(linkAttrs,content)

        }else if(body){
            out << body()
        }else{
            out <<attrs.name?attrs.name:'(Object)'
        }
    }

    def workbenchTypeLink = { attrs,body ->
        def wbUrl =servletContext.getAttribute("WORKBENCH_BASE_URL")
        def CmdModule typ
        def framework = session.Framework
        if(wbUrl && attrs.project && attrs.type && framework && frameworkService.existsModule(attrs.project,attrs.type,framework)){
            typ = frameworkService.getFrameworkProject(attrs.project,framework).getModuleLookup().getCmdModule(attrs.type);
        }
        if(typ){
            def additional=''
            if(attrs.tab){
                additional="&t=${attrs.tab.encodeAsURL()}"
            }
            def title="View ${attrs.type} In Workbench"
            if(attrs.title){
                title=attrs.title
            }
            out<<"<a title=\"${title.encodeAsHTML()}\" href=\"${wbUrl}/classes/View.do?project=${attrs.project.encodeAsURL()}&resourceType=${attrs.type.encodeAsURL()}${additional}\">"
            if(attrs.icon=='true'){
                def ord = typ.getProperties().getProperty('type.order')
                if(ord){
                    out<<"<img src=\"${resource(dir:'images',file:'icon-small-'+ord+'.png')}\" alt=\"${ord}\" width=\"16px\" height=\"16px\"/>"
                }
            }
            if(body){
                out<<body()
            }
            else if(attrs.text){
                out<<attrs.text
            }else{
                out<<attrs.type
            }
            out<<"</a>"

        }else if(body){
            out << body()
        }else{
            out <<attrs.type?attrs.type:'Invalid Name'
        }
    }
    def RCworkbenchTypeLink = { attrs,body ->
            def wbUrl =grailsApplication.config.workbench.baseUrl
            if(wbUrl && attrs.project && attrs.type ){
                def additional=''
                if(attrs.tab){
                    additional="&t=${attrs.tab.encodeAsURL()}"
                }
                def title="View ${attrs.type} In Workbench"
                if(attrs.title){
                    title=attrs.title
                }
                out<<"<a title=\"${title.encodeAsHTML()}\" href=\"${wbUrl}/classes/View.do?project=${attrs.project.encodeAsURL()}&resourceType=${attrs.type.encodeAsURL()}${additional}\">"
                if(attrs.icon=='true'){
                    def ord = attrs.order
                    if(ord){
                        out<<"<img src=\"${resource(dir:'images',file:'icon-small-'+ord+'.png')}\" alt=\"${ord}\" width=\"16px\" height=\"16px\"/>"
                    }
                }
                if(body){
                    out<<body()
                }
                else if(attrs.text){
                    out<<attrs.text
                }else{
                    out<<attrs.type
                }
                out<<"</a>"

            }else if(body){
                out << body()
            }else{
                out <<attrs.type?attrs.type:'(Type)'
            }
        }

    def workbenchObjectLinkURL = { attrs,body ->
        def wbUrl =grailsApplication.config.workbench.baseUrl

        if(wbUrl && attrs.maprefUri && attrs.project) {
            def String uri = attrs.maprefUri
            def href="${wbUrl}/instances/View.do?project=${attrs.project.encodeAsURL()}&maprefUri=${uri.encodeAsURL()}"
            out<<href
        }
    }


    def workbenchTypeLinkURL = { attrs,body ->
        def wbUrl =grailsApplication.config.workbench.baseUrl
        if(wbUrl && attrs.project && attrs.type ){
            def additional=''
            if(attrs.tab){
                additional="&t=${attrs.tab.encodeAsURL()}"
            }
            def href="${wbUrl}/classes/View.do?project=${attrs.project.encodeAsURL()}&resourceType=${attrs.type.encodeAsURL()}${additional}"

            out<<href
        }
    }


    def workbenchProjectLink = { attrs,body ->
        def wbUrl =grailsApplication.config.workbench.baseUrl
        if(wbUrl && attrs.project ){
            def title="View project ${attrs.project} In Workbench"
            if(attrs.title){
                title=attrs.title
            }
            out<<"<a title=\"${title.encodeAsHTML()}\" href=\"${wbUrl}/menu/EntryPage.do?project=${attrs.project.encodeAsURL()}\">"
            if(body){
                out<<body()
            }
            else if(attrs.text){
                out<<attrs.text
            }else{
                out<<attrs.project
            }
            out<<"</a>"

        }else if(body){
            out << body()
        }else{
            out <<attrs.project?attrs.project:'(Project)'
        }
    }
    def workbenchProjectLinkURL = { attrs,body ->
        def wbUrl =grailsApplication.config.workbench.baseUrl
        if(wbUrl && attrs.project ){

            def href="${wbUrl}/menu/EntryPage.do?project=${attrs.project.encodeAsURL()}"

            out<<href

        }
    }
    
    /**
     * renders a java Date as the rfc 822 date used by RSS
     */
    def rfc822Date = {attrs,body ->
        if(attrs.date){
            SimpleDateFormat dateFormater = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'",Locale.US);
            dateFormater.setTimeZone(TimeZone.getTimeZone("GMT"));
            out<< dateFormater.format(attrs.date);
        }
    }

    /**
     * renders a java date as the W3C format used by dc:date in RSS feed
     */
    def w3cDate = {attrs,body ->
        if(attrs.date){
            SimpleDateFormat dateFormater = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'",Locale.US);
            dateFormater.setTimeZone(TimeZone.getTimeZone("GMT"));
            out<< dateFormater.format(attrs.date);
        }
    }

    def truncate={attrs,body ->
        def max=30
        if(attrs.max){
            if(attrs.max instanceof String){
                max=Integer.parseInt(attrs.max)
            }else if(attrs.max instanceof Number){
                max=attrs.max
            }
        }
        def String otext=attrs.text?.trim()
        def bstring=body()
        if(bstring){
            otext=bstring?.trim()
        }
        def String text=otext
        if(text && text.size()>max && max>=0){
            text=text.substring(0,max)+"&hellip;"
        }else if(text){
            text=text
        }
        if(text){
            if(attrs.showtitle=='true' && text!=otext){
                out<<'<span title="'+otext+'" class="truncatedtext">'
            }
            out<<text

            if(attrs.showtitle=='true' && text!=otext){
                out<<'</span>'
            }
        }
    }


    /**
     * Escapes the HTML rendered within the tag body
     */
    def escapeHTML = { attrs, body ->
        def sw = new StringWriter()
		def saveOut = body.delegate.out
		def x = new PrintWriter(sw)
		try {
			body.delegate.out = x
            x << body()
		}
		finally {
			body.delegate.out = saveOut
		}
		out << sw.toString().encodeAsHTML()
    }

    /**
     * Conditionally renders the body content if a servletContext attribute has a specified value.
     *  Attributes: 'attribute' (name of servletcontext attribute), 'value' (value of attribute)
     */
    def ifServletContextAttribute = {attrs,body ->
        if(attrs.attribute && attrs.value){
            if(servletContext.getAttribute(attrs.attribute)==attrs.value){
                out << body()
            }
        }
    }
    /**
     * Conditionally renders the body content if a servletContext attribute exists at all.
     *  Attributes: 'attribute' (name of servletcontext attribute)
     */
    def ifServletContextAttributeExists = {attrs,body ->
        if(attrs.attribute  && servletContext.getAttribute(attrs.attribute)){
            out << body()
        }
    }

    /**
     * Output the value of a servlet context attribute.
     */
    def servletContextAttribute = {attrs,body ->
        if(attrs.attribute ){
            out << servletContext.getAttribute(attrs.attribute)
        }
    }
}
