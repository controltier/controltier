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
 * ProcessViewXMLCodecTests.java
 * 
 * User: greg
 * Created: Oct 17, 2008 10:35:24 AM
 * $Id$
 */
class ProcessViewXMLCodecTests  extends GroovyTestCase{
    /**
     * xml decl is not correct
     */
    def badxml1="""
<?xml version="1.0"?>
<process-flow-set>
<process-flow>
  <task id="default:Deployment:tomcat1:Deploy:localhost"
  indent="0">
    <processdef valid="true" haschildren="true">
      <project>default</project>
      <command>Deploy</command>
      <node>localhost</node>
      <maprefUri>
      http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
      <object>tomcat1</object>
      <type>Deployment</type>
    </processdef>
    </task>
</process-flow>
</process-flow-set>
"""
    /**
     * no task element
     */
    def badxml2="""<?xml version="1.0"?>
<process-flow-set> <process-flow> <taskbbb id="default:Deployment:tomcat1:Deploy:localhost" indent="0"> </taskbbb> </process-flow></process-flow-set>
"""
    /**
     * no processdef element
     */
    def badxml3="""<?xml version="1.0"?>
<process-flow-set><process-flow> <task id="default:Deployment:tomcat1:Deploy:localhost" indent="0">
</task> </process-flow></process-flow-set>
"""
    /**
     * missing processdef elements
     */
    def badxml4="""<?xml version="1.0"?>
<process-flow-set><process-flow> <task id="default:Deployment:tomcat1:Deploy:localhost" indent="0">
<processdef></processdef> 
</task> </process-flow></process-flow-set>
"""
    def testxml1="""<?xml version="1.0"?>
<process-flow-set>
<process-flow>
  <task id="default:Deployment:tomcat1:Deploy:localhost"
  indent="0">
    <processdef valid="true" haschildren="true">
      <project>default</project>
      <command>Deploy</command>
      <node>localhost</node>
      <maprefUri>
      http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
      <object>tomcat1</object>
      <type>Deployment</type>
    </processdef>
    </task>
</process-flow>
</process-flow-set>
"""
    def testxml2="""<?xml version="1.0"?>
<process-flow-set>
<process-flow>
  <task id="default:Deployment:tomcat1:Deploy:localhost"
  indent="0">
    <processdef valid="true" haschildren="true">
      <project>default</project>
      <command>Deploy</command>
      <node>localhost</node>
      <maprefUri>
      http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
      <object>tomcat1</object>
      <type>Deployment</type>
    </processdef>
    <children>
      <task id="default:Deployment:tomcat1:Packages-Install:localhost"
      indent="1">
        <processdef valid="true" haschildren="false">
          <project>default</project>
          <command>Packages-Install</command>
          <node>localhost</node>
          <maprefUri>
          http://www.opendepo.org/ct/default/Objects#obj_2f</maprefUri>
          <object>tomcats</object>
          <type>Site</type>
        </processdef>
        </task>
    </children>
    </task>
</process-flow>
</process-flow-set>
"""
    void testFailure(){
        try{
            ProcessViewXMLCodec.decode(badxml1)
            fail "Parsing shouldn't complete"
        }catch(Exception e){
            assertNotNull e
        }

        try{
            ProcessViewXMLCodec.decode(badxml2)
            fail "Parsing shouldn't complete"
        }catch(Exception e){
            assertNotNull e
        }
        try{
            ProcessViewXMLCodec.decode(badxml3)
            fail "Parsing shouldn't complete"
        }catch(Exception e){
            assertNotNull e
        }
        try{
            ProcessViewXMLCodec.decode(badxml4)
            fail "Parsing shouldn't complete"
        }catch(Exception e){
            assertNotNull e
        }
    }
    void testDecode(){
        def pflows = ProcessViewXMLCodec.decode(testxml1)
        assertNotNull pflows
        assertTrue pflows instanceof List
        assertEquals "incorrect size", 1, pflows.size()
        def a= pflows[0]
        assertNotNull a
        assertTrue a instanceof List
        assertEquals "incorrect size", 1, a.size()
        def am = a[0]
        assertTrue am instanceof Map
        assertNotNull am.id
        assertTrue am.id instanceof String
        assertEquals "wrong value","default:Deployment:tomcat1:Deploy:localhost",am.id
        assertNotNull am.indent
        assertTrue am.indent instanceof String
        assertEquals "wrong value", "0",am.indent
        assertNotNull am.valid
        assertTrue am.valid instanceof String
        assertEquals "wrong value","true",am.valid
        assertNotNull am.haschildren
        assertTrue am.haschildren  instanceof String
        assertEquals "wrong value","true",am.haschildren
        assertNotNull am.project
        assertTrue am.project instanceof String
        assertEquals "wrong value","default",am.project
        assertNotNull am.command
        assertTrue am.command instanceof String
        assertEquals "wrong value","Deploy",am.command
        assertNotNull am.node
        assertTrue am.node instanceof String
        assertEquals "wrong value","localhost",am.node
        assertNotNull am.maprefUri
        assertTrue am.maprefUri instanceof String
        assertEquals "wrong value","http://www.opendepo.org/ct/default/Objects#obj_2d",am.maprefUri
        assertNotNull am.object
        assertTrue am.object instanceof String
        assertEquals "wrong value","tomcat1",am.object
        assertNotNull am.type
        assertTrue am.type instanceof String
        assertEquals "wrong value","Deployment",am.type

    }
    void testDecodeChildren(){
        def pflows = ProcessViewXMLCodec.decode(testxml2)
        assertNotNull pflows
        assertTrue pflows instanceof List
        assertEquals "incorrect size", 1, pflows.size()
        def a= pflows[0]
        assertNotNull a
        assertTrue a instanceof List
        assertEquals "incorrect size", 2, a.size()
        def am = a[0]
        assertTrue am instanceof Map
        assertNotNull am.id
        assertTrue am.id instanceof String
        assertEquals "wrong value","default:Deployment:tomcat1:Deploy:localhost",am.id
        assertNotNull am.indent
        assertTrue am.indent instanceof String
        assertEquals "wrong value", "0",am.indent
        assertNotNull am.valid
        assertTrue am.valid instanceof String
        assertEquals "wrong value","true",am.valid
        assertNotNull am.haschildren
        assertTrue am.haschildren  instanceof String
        assertEquals "wrong value","true",am.haschildren
        assertNotNull am.project
        assertTrue am.project instanceof String
        assertEquals "wrong value","default",am.project
        assertNotNull am.command
        assertTrue am.command instanceof String
        assertEquals "wrong value","Deploy",am.command
        assertNotNull am.node
        assertTrue am.node instanceof String
        assertEquals "wrong value","localhost",am.node
        assertNotNull am.maprefUri
        assertTrue am.maprefUri instanceof String
        assertEquals "wrong value","http://www.opendepo.org/ct/default/Objects#obj_2d",am.maprefUri
        assertNotNull am.object
        assertTrue am.object instanceof String
        assertEquals "wrong value","tomcat1",am.object
        assertNotNull am.type
        assertTrue am.type instanceof String
        assertEquals "wrong value","Deployment",am.type
        def ac = a[1]
        assertTrue ac instanceof Map
        assertNotNull ac.id
        assertTrue ac.id instanceof String
        assertEquals "wrong value","default:Deployment:tomcat1:Packages-Install:localhost",ac.id
        assertNotNull ac.indent
        assertTrue ac.indent instanceof String
        assertEquals "wrong value", "1",ac.indent
        assertNotNull ac.valid
        assertTrue ac.valid instanceof String
        assertEquals "wrong value","true",ac.valid
        assertNotNull ac.haschildren
        assertTrue ac.haschildren  instanceof String
        assertEquals "wrong value","false",ac.haschildren
        assertNotNull ac.project
        assertTrue ac.project instanceof String
        assertEquals "wrong value","default",ac.project
        assertNotNull ac.command
        assertTrue ac.command instanceof String
        assertEquals "wrong value","Packages-Install",ac.command
        assertNotNull ac.node
        assertTrue ac.node instanceof String
        assertEquals "wrong value","localhost",ac.node
        assertNotNull ac.maprefUri
        assertTrue ac.maprefUri instanceof String
        assertEquals "wrong value","http://www.opendepo.org/ct/default/Objects#obj_2f",ac.maprefUri
        assertNotNull ac.object
        assertTrue ac.object instanceof String
        assertEquals "wrong value","tomcats",ac.object
        assertNotNull ac.type
        assertTrue ac.type instanceof String
        assertEquals "wrong value","Site",ac.type

    }
    void testDecodeFile(){
        def file = new File("test/unit/pviewxml-test1.xml")
        def pflows = ProcessViewXMLCodec.decode(file)
        assertNotNull pflows
        assertTrue pflows instanceof List
        assertEquals "incorrect size", 1, pflows.size()
        def a= pflows[0]
        assertNotNull a
        assertTrue a instanceof List
        assertEquals "incorrect size", 2, a.size()
        def am = a[0]
        assertTrue am instanceof Map
        assertNotNull am.id
        assertTrue am.id instanceof String
        assertEquals "wrong value","default:Deployment:tomcat1:Deploy:localhost",am.id
        assertNotNull am.indent
        assertTrue am.indent instanceof String
        assertEquals "wrong value", "0",am.indent
        assertNotNull am.valid
        assertTrue am.valid instanceof String
        assertEquals "wrong value","true",am.valid
        assertNotNull am.haschildren
        assertTrue am.haschildren  instanceof String
        assertEquals "wrong value","true",am.haschildren
        assertNotNull am.project
        assertTrue am.project instanceof String
        assertEquals "wrong value","default",am.project
        assertNotNull am.command
        assertTrue am.command instanceof String
        assertEquals "wrong value","Deploy",am.command
        assertNotNull am.node
        assertTrue am.node instanceof String
        assertEquals "wrong value","localhost",am.node
        assertNotNull am.maprefUri
        assertTrue am.maprefUri instanceof String
        assertEquals "wrong value","http://www.opendepo.org/ct/default/Objects#obj_2d",am.maprefUri
        assertNotNull am.object
        assertTrue am.object instanceof String
        assertEquals "wrong value","tomcat1",am.object
        assertNotNull am.type
        assertTrue am.type instanceof String
        assertEquals "wrong value","Deployment",am.type
        def ac = a[1]
        assertTrue ac instanceof Map
        assertNotNull ac.id
        assertTrue ac.id instanceof String
        assertEquals "wrong value","default:Deployment:tomcat1:Packages-Install:localhost",ac.id
        assertNotNull ac.indent
        assertTrue ac.indent instanceof String
        assertEquals "wrong value", "1",ac.indent
        assertNotNull ac.valid
        assertTrue ac.valid instanceof String
        assertEquals "wrong value","true",ac.valid
        assertNotNull ac.haschildren
        assertTrue ac.haschildren  instanceof String
        assertEquals "wrong value","false",ac.haschildren
        assertNotNull ac.project
        assertTrue ac.project instanceof String
        assertEquals "wrong value","default",ac.project
        assertNotNull ac.command
        assertTrue ac.command instanceof String
        assertEquals "wrong value","Packages-Install",ac.command
        assertNotNull ac.node
        assertTrue ac.node instanceof String
        assertEquals "wrong value","localhost",ac.node
        assertNotNull ac.maprefUri
        assertTrue ac.maprefUri instanceof String
        assertEquals "wrong value","http://www.opendepo.org/ct/default/Objects#obj_2f",ac.maprefUri
        assertNotNull ac.object
        assertTrue ac.object instanceof String
        assertEquals "wrong value","tomcats",ac.object
        assertNotNull ac.type
        assertTrue ac.type instanceof String
        assertEquals "wrong value","Site",ac.type

    }
    void testDecodeChildren2(){
        def pflows = ProcessViewXMLCodec.decode("""<?xml version="1.0"?>
<process-flow-set>
<process-flow>
  <task id="default:Deployment:tomcat1:Deploy:localhost"
  indent="0">
    <processdef valid="true" haschildren="true">
      <project>default</project>
      <command>Deploy</command>
      <node>localhost</node>
      <maprefUri>
      http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
      <object>tomcat1</object>
      <type>Deployment</type>
    </processdef>
    <children>
      <task id="default:Deployment:tomcat1:Packages-Install:localhost"
      indent="1">
        <processdef valid="true" haschildren="true">
          <project>default</project>
          <command>Packages-Install</command>
          <node>localhost</node>
          <maprefUri>
          http://www.opendepo.org/ct/default/Objects#obj_2f</maprefUri>
          <object>tomcats</object>
          <type>Site</type>
        </processdef>
        <children>
            <task id="default:Deployment:tomcat1:Deployddd:localhost"
              indent="2">
                <processdef valid="true" haschildren="true">
                  <project>default</project>
                  <command>Deployddd</command>
                  <node>localhost</node>
                  <maprefUri>
                  http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
                  <object>tomcat1</object>
                  <type>Deployment</type>
                </processdef>
            </task>
        </children>
      </task>

      <task id="default:Deployment:tomcat1:Packages-Installxx:localhost"
      indent="1">
        <processdef valid="true" haschildren="true">
          <project>default</project>
          <command>Packages-Installxx</command>
          <node>localhost</node>
          <maprefUri>
          http://www.opendepo.org/ct/default/Objects#obj_2f</maprefUri>
          <object>tomcats</object>
          <type>Site</type>
        </processdef>
        <children>
            <task id="default:Deployment:tomcat1:Deployyy:localhost"
              indent="2">
                <processdef valid="true" haschildren="true">
                  <project>default</project>
                  <command>Deployyyy</command>
                  <node>localhost</node>
                  <maprefUri>
                  http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
                  <object>tomcat1</object>
                  <type>Deployment</type>
                </processdef>
            </task>
        </children>
      </task>
    </children>
    </task>
</process-flow>
</process-flow-set>
"""
)
        assertNotNull pflows
        assertTrue pflows instanceof List
        assertEquals "incorrect size", 1, pflows.size()
        def a = pflows[0]
        assertEquals "incorrect size", 5, a.size()
        assertEquals "wrong value","default:Deployment:tomcat1:Deploy:localhost",a[0].id
        assertEquals "wrong value","default:Deployment:tomcat1:Packages-Install:localhost",a[1].id
        assertEquals "wrong value","default:Deployment:tomcat1:Deployddd:localhost",a[2].id
        assertEquals "wrong value","default:Deployment:tomcat1:Packages-Installxx:localhost",a[3].id
        assertEquals "wrong value","default:Deployment:tomcat1:Deployyy:localhost",a[4].id
    }
    void testDecodeReference(){
        def pflows = ProcessViewXMLCodec.decode("""<?xml version="1.0"?>
<process-flow-set>
<process-flow>
  <task id="default:Deployment:tomcat1:Deploy:localhost"
  indent="0">
    <processdef valid="true" haschildren="true">
      <project>default</project>
      <command>Deploy</command>
      <node>localhost</node>
      <maprefUri>
      http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
      <object>tomcat1</object>
      <type>Deployment</type>
    </processdef>
    <children>
      <task ref="default:Deployment:tomcat1:Deploy:localhost"></task>
    </children>
    </task>
</process-flow>
</process-flow-set>
""")
        assertNotNull pflows
        assertTrue pflows instanceof List
        assertEquals "incorrect size", 1, pflows.size()
        def a= pflows[0]
                
        assertNotNull a
        assertTrue a instanceof List
        assertEquals "incorrect size", 2, a.size()
        def am = a[0]
        assertTrue am instanceof Map
        assertNotNull am.id
        assertTrue am.id instanceof String
        assertEquals "wrong value","default:Deployment:tomcat1:Deploy:localhost",am.id
        assertNotNull am.indent
        assertTrue am.indent instanceof String
        assertEquals "wrong value", "0",am.indent
        assertNotNull am.valid
        assertTrue am.valid instanceof String
        assertEquals "wrong value","true",am.valid
        assertNotNull am.haschildren
        assertTrue am.haschildren  instanceof String
        assertEquals "wrong value","true",am.haschildren
        assertNotNull am.project
        assertTrue am.project instanceof String
        assertEquals "wrong value","default",am.project
        assertNotNull am.command
        assertTrue am.command instanceof String
        assertEquals "wrong value","Deploy",am.command
        assertNotNull am.node
        assertTrue am.node instanceof String
        assertEquals "wrong value","localhost",am.node
        assertNotNull am.maprefUri
        assertTrue am.maprefUri instanceof String
        assertEquals "wrong value","http://www.opendepo.org/ct/default/Objects#obj_2d",am.maprefUri
        assertNotNull am.object
        assertTrue am.object instanceof String
        assertEquals "wrong value","tomcat1",am.object
        assertNotNull am.type
        assertTrue am.type instanceof String
        assertEquals "wrong value","Deployment",am.type
        def ac = a[1]
        assertTrue ac instanceof Map
        assertNotNull ac.ref
        assertTrue ac.ref instanceof String
        assertEquals "wrong value","default:Deployment:tomcat1:Deploy:localhost",ac.ref
        assertNull ac.id
        assertNotNull "wrong value", ac.indent
        assertEquals "wrong value", "1",ac.indent
        assertNull ac.valid
        assertNull ac.haschildren
        assertNull ac.project
        assertNull ac.command
        assertNull ac.node
        assertNull ac.maprefUri
        assertNull ac.object
        assertNull ac.type

    }

    void testDecodeMultiple(){
        def pflows = ProcessViewXMLCodec.decode("""<?xml version="1.0"?>
<process-flow-set>
<process-flow>
  <task id="default:Deployment:tomcat1:Deploy:localhost"
  indent="0">
    <processdef valid="true" haschildren="true">
      <project>default</project>
      <command>Deploy</command>
      <node>localhost</node>
      <maprefUri>
      http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
      <object>tomcat1</object>
      <type>Deployment</type>
    </processdef>
    <children>
      <task id="default:Deployment:tomcat1:Packages-Install:localhost"
      indent="1">
        <processdef valid="true" haschildren="true">
          <project>default</project>
          <command>Packages-Install</command>
          <node>localhost</node>
          <maprefUri>
          http://www.opendepo.org/ct/default/Objects#obj_2f</maprefUri>
          <object>tomcats</object>
          <type>Site</type>
        </processdef>
        <children>
            <task id="default:Deployment:tomcat1:Deployddd:localhost"
              indent="2">
                <processdef valid="true" haschildren="true">
                  <project>default</project>
                  <command>Deployddd</command>
                  <node>localhost</node>
                  <maprefUri>
                  http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
                  <object>tomcat1</object>
                  <type>Deployment</type>
                </processdef>
            </task>
        </children>
      </task>

      <task id="default:Deployment:tomcat1:Packages-Installxx:localhost"
      indent="1">
        <processdef valid="true" haschildren="true">
          <project>default</project>
          <command>Packages-Installxx</command>
          <node>localhost</node>
          <maprefUri>
          http://www.opendepo.org/ct/default/Objects#obj_2f</maprefUri>
          <object>tomcats</object>
          <type>Site</type>
        </processdef>
        <children>
            <task id="default:Deployment:tomcat1:Deployyy:localhost"
              indent="2">
                <processdef valid="true" haschildren="true">
                  <project>default</project>
                  <command>Deployyyy</command>
                  <node>localhost</node>
                  <maprefUri>
                  http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
                  <object>tomcat1</object>
                  <type>Deployment</type>
                </processdef>
            </task>
        </children>
      </task>
    </children>
    </task>
</process-flow>
<process-flow>
  <task id="default:Deployment:tomcat1:Packages-Installxx:localhost"
      indent="0">
        <processdef valid="true" haschildren="true">
          <project>default</project>
          <command>Packages-Installxx</command>
          <node>localhost</node>
          <maprefUri>
          http://www.opendepo.org/ct/default/Objects#obj_2f</maprefUri>
          <object>tomcats</object>
          <type>Site</type>
        </processdef>
        <children>
            <task id="default:Deployment:tomcat1:Deployyy:localhost"
              indent="1">
                <processdef valid="true" haschildren="true">
                  <project>default</project>
                  <command>Deployyyy</command>
                  <node>localhost</node>
                  <maprefUri>
                  http://www.opendepo.org/ct/default/Objects#obj_2d</maprefUri>
                  <object>tomcat1</object>
                  <type>Deployment</type>
                </processdef>
            </task>
        </children>
      </task>
</process-flow>
</process-flow-set>
"""
)
        assertNotNull pflows
        assertTrue pflows instanceof List
        assertEquals "incorrect size", 2, pflows.size()
        def a = pflows[0]
        assertEquals "incorrect size", 5, a.size()
        assertEquals "wrong value","default:Deployment:tomcat1:Deploy:localhost",a[0].id
        assertEquals "wrong value","default:Deployment:tomcat1:Packages-Install:localhost",a[1].id
        assertEquals "wrong value","default:Deployment:tomcat1:Deployddd:localhost",a[2].id
        assertEquals "wrong value","default:Deployment:tomcat1:Packages-Installxx:localhost",a[3].id
        assertEquals "wrong value","default:Deployment:tomcat1:Deployyy:localhost",a[4].id

        def b = pflows[1]
        assertEquals "incorrect size", 2, b.size()
        assertEquals "wrong value","default:Deployment:tomcat1:Packages-Installxx:localhost",b[0].id
        assertEquals "wrong value","default:Deployment:tomcat1:Deployyy:localhost",b[1].id
    }

}