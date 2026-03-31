import groovy.xml.MarkupBuilder

/*
* Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
* All Rights Reserved.
*
* Licensed under the Open Software License, Version 2.1 (the "License"); you may
* not use this file except in compliance with the License. You may obtain
* a copy of the License at:
*
* http://www.controltier.com/OSL21.html
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES, either express or implied.
* See the License for the specific language governing
* permissions and limitations under the License.
*
* More information on this software can be found at: http://open.controltier.com
*
*/
 
/*
 * ProcessViewXMLCodec.java
 * 
 * User: greg
 * Created: Oct 17, 2008 10:12:18 AM
 * $Id$
 */
class ProcessViewXMLCodec {
    static encode = {list ->
        def writer = new StringWriter()
        def xml = new MarkupBuilder(writer)
        ProcessViewXMLCodec.encodeWithBuilder(list,xml)
        return writer.toString()
    }
    static encodeWithBuilder={ list,xml ->
    }
    static decode = {str ->
        def  doc
        if(str instanceof String){
            def XmlSlurper parser = new XmlSlurper()

            try {
                doc = parser.parse(new StringReader(str))
            } catch (Exception e) {
                throw new JobXMLException( "Unable to parse xml: ${e}")
            }
        }else if(str instanceof File){
            def XmlSlurper parser = new XmlSlurper()
            def File file = str
            try {
                doc = parser.parse(new FileInputStream(file))
            } catch (Exception e) {
                throw new JobXMLException( "Unable to parse xml: ${e}")
            }
        }else {
            doc=str
        }

        if (!doc) {
            throw new JobXMLException( "XML Document could not be parsed.")
        }
        def jobset = []

        if ( !doc.'process-flow'||doc.'process-flow'.size() < 1) {
            throw new JobXMLException("No 'process-flow' element was found")
        }
        def taskqueue=[]
        taskqueue<<doc
        def parenttask
        def subtasksClos;
        subtasksClos= {def task, int indent ->
            def data=[:]
            if(task.@id.text()){
                if(!task.processdef || task.processdef.size()<1){
                    throw new JobXMLException("No 'processdef' element was found")
                }
                def pdef = task.processdef[0]
                data['id']=task.@id.text()
                data['indent']=task.@indent ? task.@indent.text() : Integer.toString(indent)
                if(!pdef.@valid || !pdef.@valid.text()){
                    throw new JobXMLException("No '@valid' attribute was found for processdef")
                }
                if(!pdef.@haschildren || !pdef.@haschildren.text()){
                    throw new JobXMLException("No '@haschildren' attribute was found for processdef")
                }
                if(!pdef.project || 1!=pdef.project.size()){
                    throw new JobXMLException("No single 'project' element was found for processdef")
                }
                if(!pdef.command || 1!=pdef.command.size()){
                    throw new JobXMLException("No single 'command' element was found for processdef")
                }
                if(!pdef.node || 1!=pdef.node.size()){
                    throw new JobXMLException("No single 'node' element was found for processdef")
                }
                if(!pdef.maprefUri || 1!=pdef.maprefUri.size()){
                    throw new JobXMLException("No single 'maprefUri' element was found for processdef")
                }
                if(!pdef.object || 1!=pdef.object.size()){
                    throw new JobXMLException("No single 'object' element was found for processdef")
                }
                if(!pdef.type || 1!=pdef.type.size()){
                    throw new JobXMLException("No single 'type' element was found for processdef")
                }
                data['valid']=pdef.@valid.text()
                data['haschildren']=pdef.@haschildren.text()
                data['project']=pdef.project[0].text()
                data['command']=pdef.command[0].text()
                data['node']=pdef.node[0].text()
                data['maprefUri']=pdef.maprefUri[0].text().trim()
                data['object']=pdef.object[0].text()
                data['type']=pdef.type[0].text()
                jobset<<data
                if(data.haschildren && 1==task.children.size()){
                    if(task.children.task.size()>0){
                        task.children.task.each{
                            subtasksClos.call(it,indent+1)
                        }
                    }
                }
            }else if(task.@ref.text()){
                data['ref']=task.@ref.text()
                data['indent']= task.@indent.text() ? task.@indent.text() : Integer.toString(indent)
                jobset<<data
            }
        }
        def elem=doc
        if(elem.'process-flow'){
            def viewlist=[]
            elem.'process-flow'.each{ pflow->
                jobset=[]
                if(!pflow.task||pflow.task.size()<1){
                    throw new JobXMLException("No 'task' element was found")
                }
                pflow.task.each{
                    subtasksClos.call(it,0)
                }
                viewlist<<jobset
            }
            return viewlist
        }else{
            return null
        }

    }
    private static descend={ Node task ->

    }
}