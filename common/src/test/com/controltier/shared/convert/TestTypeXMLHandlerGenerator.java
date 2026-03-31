package com.controltier.shared.convert;
/*
 * Copyright 2003-2006 ControlTier Software, Inc. (http://www.controltier.com)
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
* TestTypeXMLHandlerGenerator.java
* 
* User: greg
* Created: Feb 5, 2008 5:04:45 PM
* $Id$
*/


import com.controltier.shared.core.ICLIOptionCore;
import com.controltier.shared.core.ICommandCore;
import com.controltier.shared.core.IDispatchCommandCore;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import org.apache.tools.ant.filters.StringInputStream;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.DocumentFactory;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.io.FileInputStream;
import java.util.*;


public class TestTypeXMLHandlerGenerator extends TestCase {
    TypeXMLHandlerGenerator test;
    File testTypeXml1;
    File testTypeXml2;
    File cmdsDir;

    File modProps;
    File cmdProps;
    File attProps;
    File handler1;
    File handler2;
    File handler3;
    File handler4;
    File handler5;
    File handler6;
    File wfhandler1;
    File wfhandler2;
    File wfhandler3;
    File wfhandler4;
    File wfhandler5;
    File wfhandler6;
    File bsfcommand1;
    File dcommand1;
    File dcommand2;
    File dcommand3;
    File dcommand4;
    File dcommand5;
    File[] handlers = new File[]{
            handler1,
            handler2,
            handler3,
            handler4,
            handler5,
            handler6,
            wfhandler1,
            wfhandler2,
            wfhandler3,
            wfhandler4,
            wfhandler5,
            wfhandler6,
            bsfcommand1,
            dcommand1,
            dcommand2,
            dcommand3,
            dcommand4,
            dcommand5,
    };
    /** Generated handlers which should be deleted prior to running tests. */
    String[] generatedHandlers = new String[]{
            "antcommand1.xml",
            "antcommand2.xml",
//        "antcommand3.xml",
            "execCommand1.xml",
//        "testcommand4.xml",
            "execCommand2.xml",
            "wfcommand1.xml",
            "wfcommand2.xml",
            "wfcommand3.xml",
            "wfcommand4.xml",
            "wfcommand5.xml",
            "wfcommand6.xml",
            "bsfcommand1.xml",
            "dcommand1.xml",
            "dcommand2.xml",
            "dcommand3.xml",
            "dcommand4.xml",
            "dcommand5.xml",
    };

    public TestTypeXMLHandlerGenerator(String name) {
        super(name);
    }

    public static Test suite() {
        return new TestSuite(TestTypeXMLHandlerGenerator.class);
    }

    protected void setUp() throws Exception {
        System.err.println("setUp running...");

        cmdsDir = new File("target/test-classes/com/controltier/shared/convert/commands");
        cmdsDir.mkdirs();
        test = new TypeXMLHandlerGenerator(cmdsDir);
        testTypeXml1 = new File("src/test/com/controltier/shared/convert/test-type1.xml");
        handler1 = new File(cmdsDir, "antcommand1.xml");
        handler2 = new File(cmdsDir, "antcommand2.xml");
        handler3 = new File(cmdsDir, "antcommand3.xml");
        handler4 = new File(cmdsDir, "execCommand1.xml");
        handler5 = new File(cmdsDir, "testcommand4.xml");
        handler6 = new File(cmdsDir, "execCommand2.xml");
        wfhandler1 = new File(cmdsDir, "wfcommand1.xml");
        wfhandler2 = new File(cmdsDir, "wfcommand2.xml");
        wfhandler3 = new File(cmdsDir, "wfcommand3.xml");
        wfhandler4 = new File(cmdsDir, "wfcommand4.xml");
        wfhandler5 = new File(cmdsDir, "wfcommand5.xml");
        wfhandler6 = new File(cmdsDir, "wfcommand6.xml");
        bsfcommand1 = new File(cmdsDir, "bsfcommand1.xml");
        dcommand1 = new File(cmdsDir, "dcommand1.xml");
        dcommand2 = new File(cmdsDir, "dcommand2.xml");
        dcommand3 = new File(cmdsDir, "dcommand3.xml");
        dcommand4 = new File(cmdsDir, "dcommand4.xml");
        dcommand5 = new File(cmdsDir, "dcommand5.xml");
        modProps = new File(cmdsDir.getParent(), "module.properties");
        cmdProps = new File(cmdsDir.getParent(), "commands.properties");
        attProps = new File(cmdsDir.getParent(), "type.properties");

        for (int i = 0; i < generatedHandlers.length ; i++) {
            String handler = generatedHandlers[i];
            File hndl = new File(cmdsDir, handler);
            if (null != hndl && hndl.exists()) {
                hndl.delete();
            }
        }
    }

    protected void tearDown() throws Exception {
//        for (int i = 0; i < handlerStr.length; i++) {
//            String handler = handlerStr[i];
//            File hndl = new File(cmdsDir, handler);
//            if (null != hndl && hndl.exists()) {
//                hndl.delete();
//            }
//        }
//        if (cmdsDir.exists()) {
//            cmdsDir.delete();
//        }
        test = null;
    }

    public static void main(String args[]) {
        junit.textui.TestRunner.run(suite());
    }

    public void testGenerator() throws Exception {
        //parse doc and generate
        DocumentFactory documentFactory = new DocumentFactory();

        assertFalse("handler file should not be generated yet: " + handler1, handler1.exists());

        assertFalse("handler file should not be generated yet: " + handler2, handler2.exists());

        assertTrue("handler file should exist already: " + handler3, handler3.exists());

        assertFalse("handler file should not have been generated: " + handler4, handler4.exists());

        assertTrue("handler file should exist already: " + handler5, handler5.exists());

        assertFalse("handler file should not have been generated: " + handler6, handler6.exists());

        assertFalse("handler file should not have been generated: " + wfhandler1, wfhandler1.exists());
        assertFalse("handler file should not have been generated: " + wfhandler2, wfhandler2.exists());
        assertFalse("handler file should not have been generated: " + wfhandler3, wfhandler3.exists());
        assertFalse("handler file should not have been generated: " + wfhandler4, wfhandler4.exists());
        assertFalse("handler file should not have been generated: " + wfhandler5, wfhandler5.exists());
        assertFalse("handler file should not have been generated: " + wfhandler6, wfhandler6.exists());
        assertFalse("handler file should not have been generated: " + bsfcommand1, bsfcommand1.exists());
        assertFalse("handler file should not have been generated: " + dcommand1, dcommand1.exists());
        assertFalse("handler file should not have been generated: " + dcommand2, dcommand2.exists());
        assertFalse("handler file should not have been generated: " + dcommand3, dcommand3.exists());
        assertFalse("handler file should not have been generated: " + dcommand4, dcommand4.exists());
        assertFalse("handler file should not have been generated: " + dcommand5, dcommand5.exists());

        try {
            SAXReader reader = new SAXReader(documentFactory);
            Document doc = reader.read(testTypeXml1);
            test.generateHandlers(doc);

        } catch (DocumentException e) {
            e.printStackTrace();
            fail("Unable to parse xml document: " + e.getMessage());
        } catch (TypeXMLHandlerGeneratorException e) {
            e.printStackTrace();
            fail("Unable to generate handlers from type XML: " + e.getMessage());
        }

        //should be only 1 new file exists

        assertTrue("handler file was not generated: " + handler1, handler1.exists());

        assertTrue("handler file was not generated: " + handler2, handler2.exists());

        assertTrue("handler file should exist already: " + handler3, handler3.exists());

        assertTrue("handler file was not generated: " + handler4, handler4.exists());

        assertTrue("handler file should exist already: " + handler5, handler5.exists());

        assertTrue("handler file was not generated: " + handler6, handler6.exists());

        assertTrue("handler file was not generated: " + wfhandler1, wfhandler1.exists());
        assertTrue("handler file was not generated: " + wfhandler2, wfhandler2.exists());
        assertTrue("handler file was not generated: " + wfhandler3, wfhandler3.exists());
        assertTrue("handler file was not generated: " + wfhandler4, wfhandler4.exists());
        assertTrue("handler file was not generated: " + wfhandler5, wfhandler5.exists());
        assertTrue("handler file was not generated: " + wfhandler6, wfhandler6.exists());
        assertTrue("handler file was not generated: " + bsfcommand1, bsfcommand1.exists());
        assertTrue("handler file was not generated: " + dcommand1, dcommand1.exists());
        assertTrue("handler file was not generated: " + dcommand2, dcommand2.exists());
        assertTrue("handler file was not generated: " + dcommand3, dcommand3.exists());
        assertTrue("handler file was not generated: " + dcommand4, dcommand4.exists());
        assertTrue("handler file was not generated: " + dcommand5, dcommand5.exists());

        // check the prop files
        {
            assertTrue("module.properties file was not generated: " + modProps, modProps.exists());
            assertTrue("commands.properties file was not generated" + cmdProps, cmdProps.exists());
            // examine the module.properties data
            final Properties mp = new Properties();
            mp.load(new FileInputStream(modProps));
            assertTrue("module.name property not found", mp.containsKey("module.name"));
            assertTrue("wrong module.name value", mp.getProperty("module.name").equals("Test1"));
            assertTrue("module.description property not found", mp.containsKey("module.description"));
            assertTrue("wrong module.description value", mp.getProperty("module.description").equals("Test1"));
            assertTrue("module.supermodules property not found", mp.containsKey("module.supermodules"));
            assertTrue("wrong module.supermodules value", mp.getProperty("module.supermodules").equals("Package"));
            assertTrue("module.commands property not found", mp.containsKey("module.commands"));
            assertTrue("wrong module.commands value",
                    mp.getProperty("module.commands").equals(
                            "execCommand1,execCommand2,antcommand1,wfcommand1,wfcommand2,wfcommand3,wfcommand4,wfcommand5,wfcommand6,antcommand2,antcommand3,testcommand4,bsfcommand1,dcommand1,dcommand2,dcommand3,dcommand4,dcommand5"));

            // examine the commands.properties data. Check: testcommand4
            final Properties cp = new Properties();
            cp.load(new FileInputStream(cmdProps));
            assertTrue("command.testcommand4.command-type property not found", cp.containsKey(
                    "command.testcommand4.command-type"));
            assertTrue("wrong command.testcommand4.command-type value", cp.getProperty(
                    "command.testcommand4.command-type").equals("shell"));
            assertTrue("command.testcommand4.controller property not found", cp.containsKey(
                    "command.testcommand4.controller"));
            assertTrue("wrong command.testcommand4.controller value", cp.getProperty(
                    "command.testcommand4.controller").equals("Test1"));
            assertTrue("command.testcommand4.doc property not found", cp.containsKey("command.testcommand4.doc"));
            assertTrue("wrong command.testcommand4.doc value", cp.getProperty("command.testcommand4.doc").equals(
                    "test shell command with existing handler and opts definition"));
            // is-static
            assertTrue("command.antcommand2.is-static property not found", cp.containsKey(
                    "command.antcommand2.is-static"));
            assertTrue("wrong command.antcommand2.is-static value", cp.getProperty(
                    "command.antcommand2.is-static").equals("true"));
            assertTrue("command.wfcommand5.is-static property not found",
                    cp.containsKey("command.wfcommand5.is-static"));
            assertTrue("wrong command.wfcommand5.is-static value",
                    cp.getProperty("command.wfcommand5.is-static").equals("false"));

            assertTrue("command.wfcommand1.workflow property not found", cp.containsKey("command.wfcommand1.workflow"));
            assertEquals("wrong command.wfcommand1.workflow property", "antcommand2,antcommand3,testcommand4",
                    cp.getProperty("command.wfcommand1.workflow"));


            assertTrue("command.wfcommand2.workflow property not found", cp.containsKey("command.wfcommand2.workflow"));
            assertEquals("wrong command.wfcommand2.workflow property", "antcommand2,antcommand3,testcommand4",
                    cp.getProperty("command.wfcommand2.workflow"));


            assertTrue("command.wfcommand3.workflow property not found", cp.containsKey("command.wfcommand3.workflow"));
            assertEquals("wrong command.wfcommand3.workflow property", "antcommand2,antcommand3,testcommand4",
                    cp.getProperty("command.wfcommand3.workflow"));


            assertTrue("command.wfcommand4.workflow property not found", cp.containsKey("command.wfcommand4.workflow"));
            assertEquals("wrong command.wfcommand4.workflow property", "antcommand2,antcommand3,testcommand4",
                    cp.getProperty("command.wfcommand4.workflow"));

            assertTrue("command.wfcommand5.workflow property not found", cp.containsKey("command.wfcommand5.workflow"));
            assertEquals("wrong command.wfcommand5.workflow property", "antcommand2,antcommand3,testcommand4",
                    cp.getProperty("command.wfcommand5.workflow"));

            //assert .workflow property not present for non-workflow commands
            String[] nonWorkflowCmds = new String[]{
                    "execCommand1", "execCommand2", "antcommand1", "antcommand2", "antcommand3", "testcommand4",
                    "bsfcommand1", "dcommand1", "dcommand2", "dcommand3", "dcommand4", "dcommand5"
            };
            ArrayList list = new ArrayList(Arrays.asList(nonWorkflowCmds));
            for (Iterator i = list.iterator(); i.hasNext() ;) {
                String cmdname = (String) i.next();
                assertFalse("command." + cmdname + ".workflow property should not exist",
                        cp.containsKey("command." + cmdname + ".workflow"));
            }

            // check the param1 option data for testcommand4 ...
            // default attribute is not specified, should not be present
            assertFalse("command.testcommand4.opts.param1.default property not found", cp.containsKey(
                    "command.testcommand4.opts.param1.default"));
            // description
            assertTrue("command.testcommand4.opts.param1.description property not found", cp.containsKey(
                    "command.testcommand4.opts.param1.description"));
            assertTrue("wrong command.testcommand4.opts.param1.description value", cp.getProperty(
                    "command.testcommand4.opts.param1.description").equals("the file name"));
            // parameter
            assertTrue("command.testcommand4.opts.param1.parameter property not found", cp.containsKey(
                    "command.testcommand4.opts.param1.parameter"));
            assertTrue("wrong command.testcommand4.opts.param1.parameter value", cp.getProperty(
                    "command.testcommand4.opts.param1.parameter").equals("param1"));
            // required
            assertTrue("command.testcommand4.opts.param1.required property not found", cp.containsKey(
                    "command.testcommand4.opts.param1.required"));
            assertTrue("wrong command.testcommand4.opts.param1.required value", cp.getProperty(
                    "command.testcommand4.opts.param1.required").equals("false"));
            // type attribute is not specified, should default to "string"
            assertTrue("command.testcommand4.opts.param1.type property not found", cp.containsKey(
                    "command.testcommand4.opts.param1.type"));
            assertTrue("wrong command.testcommand4.opts.param1.type value", cp.getProperty(
                    "command.testcommand4.opts.param1.type").equals("string"));
            // arguments
            assertTrue("command.testcommand4.opts.param1.arguments property not found", cp.containsKey(
                    "command.testcommand4.opts.param1.arguments"));
            assertTrue("wrong command.testcommand4.opts.param1.arguments value", cp.getProperty(
                    "command.testcommand4.opts.param1.arguments").equals("true"));

            // check the param2 option data for testcommand4 ...
            // default
            assertTrue("command.testcommand4.opts.param2.default property not found", cp.containsKey(
                    "command.testcommand4.opts.param2.default"));
            assertTrue("wrong command.testcommand4.opts.param2.default value", cp.getProperty(
                    "command.testcommand4.opts.param2.default").equals("some default"));
            // description
            assertTrue("command.testcommand4.opts.param2.description property not found", cp.containsKey(
                    "command.testcommand4.opts.param2.description"));
            assertTrue("wrong command.testcommand4.opts.param2.description value", cp.getProperty(
                    "command.testcommand4.opts.param2.description").equals("the installation root"));
            // parameter
            assertTrue("command.testcommand4.opts.param2.parameter property not found", cp.containsKey(
                    "command.testcommand4.opts.param2.parameter"));
            assertTrue("wrong command.testcommand4.opts.param2.parameter value", cp.getProperty(
                    "command.testcommand4.opts.param2.parameter").equals("param2"));
            // required
            assertTrue("command.testcommand4.opts.param2.required property not found", cp.containsKey(
                    "command.testcommand4.opts.param2.required"));
            assertTrue("wrong command.testcommand4.opts.param2.required value", cp.getProperty(
                    "command.testcommand4.opts.param2.required").equals("true"));
            // type
            assertTrue("command.testcommand4.opts.param2.type property not found", cp.containsKey(
                    "command.testcommand4.opts.param2.type"));
            assertTrue("wrong command.testcommand4.opts.param2.type value", cp.getProperty(
                    "command.testcommand4.opts.param2.type").equals("string"));
            // arguments
            assertTrue("command.testcommand4.opts.param2.arguments property not found", cp.containsKey(
                    "command.testcommand4.opts.param2.arguments"));
            assertTrue("wrong command.testcommand4.opts.param2.arguments value", cp.getProperty(
                    "command.testcommand4.opts.param2.arguments").equals("true"));

            // check the param3 option data for testcommand4 ...
            // default
            assertFalse("command.testcommand4.opts.param3.default property should not be found", cp.containsKey(
                    "command.testcommand4.opts.param3.default"));
            // description
            assertTrue("command.testcommand4.opts.param3.description property not found", cp.containsKey(
                    "command.testcommand4.opts.param3.description"));
            assertTrue("wrong command.testcommand4.opts.param3.description value", cp.getProperty(
                    "command.testcommand4.opts.param3.description").equals("the other opt root"));
            // parameter
            assertTrue("command.testcommand4.opts.param3.parameter property not found", cp.containsKey(
                    "command.testcommand4.opts.param3.parameter"));
            assertTrue("wrong command.testcommand4.opts.param3.parameter value", cp.getProperty(
                    "command.testcommand4.opts.param3.parameter").equals("param3"));
            // required
            assertTrue("command.testcommand4.opts.param3.required property not found", cp.containsKey(
                    "command.testcommand4.opts.param3.required"));
            assertTrue("wrong command.testcommand4.opts.param3.required value", cp.getProperty(
                    "command.testcommand4.opts.param3.required").equals("false"));
            // type
            assertTrue("command.testcommand4.opts.param3.type property not found", cp.containsKey(
                    "command.testcommand4.opts.param3.type"));
            assertTrue("wrong command.testcommand4.opts.param3.type value", cp.getProperty(
                    "command.testcommand4.opts.param3.type").equals("boolean"));
            // arguments
            assertTrue("command.testcommand4.opts.param3.arguments property not found", cp.containsKey(
                    "command.testcommand4.opts.param3.arguments"));
            assertTrue("wrong command.testcommand4.opts.param3.arguments value", cp.getProperty(
                    "command.testcommand4.opts.param3.arguments").equals("false"));

            // check the param3 option data for dcommand1 ...
            // default
            assertFalse("command.dcommand1.opts.param3.default property not found",
                    cp.containsKey("command.dcommand1.opts.param3.default"));
            // description
            assertTrue("command.dcommand1.opts.param3.description property not found",
                    cp.containsKey("command.dcommand1.opts.param3.description"));
            assertTrue("wrong command.dcommand1.opts.param3.description value",
                    cp.getProperty("command.dcommand1.opts.param3.description").equals("the other opt root"));
            // parameter
            assertTrue("command.dcommand1.opts.param3.parameter property not found",
                    cp.containsKey("command.dcommand1.opts.param3.parameter"));
            assertTrue("wrong command.dcommand1.opts.param3.parameter value",
                    cp.getProperty("command.dcommand1.opts.param3.parameter").equals("param3"));
            // required
            assertTrue("command.dcommand1.opts.param3.required property not found",
                    cp.containsKey("command.dcommand1.opts.param3.required"));
            assertTrue("wrong command.dcommand1.opts.param3.required value",
                    cp.getProperty("command.dcommand1.opts.param3.required").equals("false"));
            // type
            assertTrue("command.dcommand1.opts.param3.type property not found",
                    cp.containsKey("command.dcommand1.opts.param3.type"));
            assertTrue("wrong command.dcommand1.opts.param3.type value",
                    cp.getProperty("command.dcommand1.opts.param3.type").equals("boolean"));
            // arguments
            assertTrue("command.dcommand1.opts.param3.arguments property not found",
                    cp.containsKey("command.dcommand1.opts.param3.arguments"));
            assertTrue("wrong command.dcommand1.opts.param3.arguments value",
                    cp.getProperty("command.dcommand1.opts.param3.arguments").equals("false"));

            final Properties tp = new Properties();
            tp.load(new FileInputStream(attProps));
            assertTrue("resource.attribute.attribute1 property not found", tp.containsKey("resource.attribute.attribute1"));
            assertTrue("wrong resource.attribute.attribute1 value", tp.getProperty("resource.attribute.attribute1").equals(
                    "value1"));
            assertTrue("resource.attribute.attribute2 property not found", tp.containsKey("resource.attribute.attribute2"));
            assertTrue("wrong resource.attribute.attribute2 value", tp.getProperty("resource.attribute.attribute2").equals(
                    "value2"));
            assertTrue("resource.attribute.attribute3 property not found", tp.containsKey("resource.attribute.attribute3"));
            assertTrue("wrong resource.attribute.attribute3 value", tp.getProperty("resource.attribute.attribute3").equals(
                    "value3"));

            assertTrue("type.name property not found", tp.containsKey("type.name"));
            assertTrue("wrong type.name value", tp.getProperty("type.name").equals("Test1"));
            assertTrue("type.description property not found", tp.containsKey("type.description"));
            assertTrue("wrong type.description value", tp.getProperty("type.description").equals("Test1"));
            assertTrue("type.supertype property not found", tp.containsKey("type.supertype"));
            assertTrue("wrong type.supertype value", tp.getProperty("type.supertype").equals("Package"));
            assertTrue("type.role property not found", tp.containsKey("type.role"));
            assertTrue("wrong type.role value", tp.getProperty("type.role").equals("concrete"));
            assertTrue("type.mapref-uri property not found", tp.containsKey("type.mapref-uri"));
            assertTrue("wrong type.mapref-uri value", tp.getProperty("type.mapref-uri").equals(
                    "http://open.controltier.com/base/Types#"));
        }

        //test antcommand1.xml
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(handler1);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }
            assertAntHandler(handlerdoc, "antcommand1");
        }

        //test antcommand3.xml should have been overwritten correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(handler3);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }
            assertAntHandler(handlerdoc, "antcommand3");

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("extra target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='elf']");
            assertXpathTextEquals("extra target content in document was not found",
                    "This target should exist",
                    handlerdoc.getRootElement(),
                    "target[@name='elf']/echo");

        }
        //test execCommand1.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(handler4);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            assertExecCommand(handlerdoc,
                    "cmd.exe",
                    "cd ${opts.installroot} && sh ${opts.filename} > output < input",
                    false);

        }

        //test testcommand4.xml should have been overwritten correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(handler5);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("extra target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='elf']");
            assertXpathTextEquals("extra target content in document was not found",
                    "This target should exist",
                    handlerdoc.getRootElement(),
                    "target[@name='elf']/echo");
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            assertXpathNull("extra target content in document should not exist",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']/echo");
            assertExecCommand(handlerdoc, "bash", "cd ${opts.installroot} && sh ${opts.filename}", false);

        }
        //test execCommand2.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(handler6);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            assertExecCommand(handlerdoc,
                    "bash",
                    "cd ${opts.installroot} && sh ${opts.filename} > output < input",
                    true);

        }
        //test wfcommand1.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(wfhandler1);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            ArrayList list = new ArrayList();
            list.add("antcommand2");
            list.add("antcommand3");
            list.add("testcommand4");

            assertWorkflowCommand(handlerdoc,
                    "false",
                    1,
                    "error@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "success@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "[${context.type}:${context.name} @ ${framework.node.hostname}] ${command.name} - SUCCESS",
                    "Workflow failed.", "HANDLER", list, "wfcommand1", null, false);
            assertXpathTextEquals("The module attribute was not found in the command element",
                    "Amodule",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']/controller/execute/workflow/tasksequence/" +
                    "controller/execute/command[@name='antcommand2']/@module");

        }
        //test wfcommand2.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(wfhandler2);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            ArrayList list = new ArrayList();
            list.add("antcommand2");
            list.add("antcommand3");
            list.add("testcommand4");

            assertWorkflowCommand(handlerdoc,
                    "false",
                    2,
                    "error@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "success@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "[${context.type}:${context.name} @ ${framework.node.hostname}] ${command.name} - SUCCESS",
                    "Workflow failed.", "IGNORE", list, "wfcommand2", null, false);

        }
        //test wfcommand3.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(wfhandler3);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            ArrayList list = new ArrayList();
            list.add("antcommand2");
            list.add("antcommand3");
            list.add("testcommand4");

            assertWorkflowCommand(handlerdoc,
                    "false",
                    3,
                    "error@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "success@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "[${context.type}:${context.name} @ ${framework.node.hostname}] ${command.name} - SUCCESS",
                    "Workflow failed.", "FAIL", list, "wfcommand3", null, false);

        }
        //test wfcommand4.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(wfhandler4);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            ArrayList list = new ArrayList();
            list.add("antcommand2");
            list.add("antcommand3");
            list.add("testcommand4");

            assertWorkflowCommand(handlerdoc,
                    "false",
                    -1,
                    "error@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "${modules.dir}/Deployment/templates/notice.html",
                    null,
                    null,
                    null,
                    "Workflow failed.", "FAIL", list, "wfcommand4", null, false);

        }
        //test wfcommand5.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(wfhandler5);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            ArrayList list = new ArrayList();
            list.add("antcommand2");
            list.add("antcommand3");
            list.add("testcommand4");

            assertWorkflowCommand(handlerdoc,
                    "true",
                    -1,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null, "HANDLER", list, "wfcommand5", "wfcommand4", false);

        }
        //test wfcommand6.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(wfhandler6);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");
            ArrayList list = new ArrayList();
            list.add("antcommand2");
            list.add("antcommand3");
            list.add("testcommand4");

            assertWorkflowCommand(handlerdoc,
                    "true",
                    -1,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null, "HANDLER", list, "wfcommand6", "antcommand2", true);

        }

        // examine the commands.properties data. Check: testcommand4
        final Properties cprops = new Properties();
        cprops.load(new FileInputStream(cmdProps));
        //test dcommand1.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(dcommand1);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");

            assertDispatchCommand(handlerdoc,
                    "2",
                    "false",
                    "nodedispatch",
                    "aCommand",
                    "some,dispatched,options",
                    "object",
                    "type",
                    "ascending",
                    "SomeObject",
                    "SomeType",
                    null,
                    "FAIL", true);
            HashMap props = new HashMap();
            props.put("dispatch-command", "aCommand");
            props.put("dispatch-options", "some,dispatched,options");
            props.put("dispatch-strategy", "nodedispatch");
            props.put("dispatch-target-type", "object");
            props.put("dispatch-resource-name", "SomeObject");
            props.put("dispatch-resource-type", "SomeType");
            props.put("dispatch-require-match", "false");
            props.put("dispatch-sortkey", "type");
            props.put("dispatch-sortorder", "ascending");
            props.put("dispatch.threadCount", "2");
            props.put("command-type", "dispatch");

            assertProperties(cprops, props, "command.dcommand1.");

        }
        //test dcommand2.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(dcommand2);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");

            assertDispatchCommand(handlerdoc,
                    "1",
                    "true",
                    "localdispatch",
                    "anotherCommand",
                    "nada",
                    "dependencies",
                    "startup-rank",
                    "descending",
                    "SomeObject2",
                    "SomeType2",
                    "Site",
                    "HANDLER",
                    "true",
                    "error@example.com",
                    "${modules.dir}/Deployment/templates/notice.html",
                    "${modules.dir}/Deployment/templates/notice.html",
                    null,
                    null,
                    null,
                    "Workflow failed.", null, null, null, null, null, null, null, null, null, null, true);
            HashMap props = new HashMap();
            props.put("dispatch-command", "anotherCommand");
            props.put("dispatch-options", "nada");
            props.put("dispatch-strategy", "localdispatch");
            props.put("dispatch-target-type", "dependencies");
            props.put("dispatch-resource-name", "SomeObject2");
            props.put("dispatch-resource-type", "SomeType2");
            props.put("dispatch-resource-order", "Site");
            props.put("dispatch-require-match", "true");
            props.put("dispatch-sortkey", "startup-rank");
            props.put("dispatch-sortorder", "descending");
            props.put("command-type", "dispatch");

            assertProperties(cprops, props, "command.dcommand2.");

        }
        //test dcommand3.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(dcommand3);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");

            assertDispatchCommand(handlerdoc,
                    "4",
                    "true",
                    "nodedispatch",
                    "anotherElf",
                    "",
                    "deployments",
                    "name",
                    "ascending",
                    "SomeObject3",
                    "SomeType3",
                    null,
                    "IGNORE", true);
            HashMap props = new HashMap();
            props.put("dispatch-command", "anotherElf");
            props.put("dispatch-options", "");
            props.put("dispatch-strategy", "nodedispatch");
            props.put("dispatch-target-type", "deployments");
            props.put("dispatch-resource-name", "SomeObject3");
            props.put("dispatch-resource-type", "SomeType3");
            props.put("dispatch-require-match", "true");
            props.put("dispatch-sortkey", "name");
            props.put("dispatch-sortorder", "ascending");
            props.put("dispatch.threadCount", "4");
            props.put("command-type", "dispatch");

            assertProperties(cprops, props, "command.dcommand3.");

        }//test dcommand4.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(dcommand4);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                    handlerdoc.getRootElement(),
                    "target[@name='-execute']");

            assertDispatchCommand(handlerdoc,
                    "2",
                    "false",
                    "nodedispatch",
                    "anotherElf",
                    "monkey",
                    "dependencies",
                    "name",
                    "descending",
                    "blah.*",
                    "${opts.param2}",
                    "base.*",
                    "IGNORE", null, null, null, null, null, null, null, null, null, "threadCount", "requireMatch",
                    "dispatchStrategy", "dispatchOptions", "sortKey", "sortOrder", "resourceName", null,
                    "resourceBaseType", true);
            HashMap props = new HashMap();
            props.put("dispatch-command", "anotherElf");
            props.put("dispatch-options-attribute", "dispatchOptions");
            props.put("dispatch-options", "monkey");
            props.put("dispatch-strategy-attribute", "dispatchStrategy");
            props.put("dispatch-strategy", "nodedispatch");
            props.put("dispatch-target-type", "dependencies");
            props.put("dispatch-resource-name-attribute", "resourceName");
            props.put("dispatch-resource-name", "blah.*");

            props.put("dispatch-resource-type", "${opts.param2}");
            props.put("dispatch-resource-order-attribute", "resourceBaseType");
            props.put("dispatch-resource-order", "base.*");
            props.put("dispatch-require-match-attribute", "requireMatch");
            props.put("dispatch-require-match", "false");
            props.put("dispatch-sortkey-attribute", "sortKey");
            props.put("dispatch-sortkey", "name");
            props.put("dispatch-sortorder-attribute", "sortOrder");
            props.put("dispatch-sortorder", "descending");
            props.put("dispatch.threadCount-attribute", "threadCount");
            props.put("dispatch.threadCount", "2");
            props.put("command-type", "dispatch");

            assertProperties(cprops, props, "command.dcommand4.");

            HashSet nullprops = new HashSet();
            nullprops.add("dispatch-resource-type-attribute");
            assertNullProperties(cprops, nullprops, "command.dcommand4.");
        }//test dcommand5.xml should have been written correctly
        {
            Document handlerdoc = null;
            try {
                SAXReader reader = new SAXReader(documentFactory);
                handlerdoc = reader.read(dcommand5);
                assertNotNull("document was null", handlerdoc);
            } catch (DocumentException e) {
                fail("Unable to parse xml document: " + e.getMessage());
            }

            //test that extra targets in the handler have not been erased
            assertXpathNotNull("execute target in document was not found",
                handlerdoc.getRootElement(),
                "target[@name='-execute']");

            assertDispatchCommand(handlerdoc,
                "4",
                "true",
                "nodedispatch",
                "anotherElf",
                "",
                "deployments",
                "name",
                "ascending",
                "SomeObject5",
                "SomeType5",
                null,
                "IGNORE", null, null, null, null, "success@example.com",
                "${modules.dir}/Deployment/templates/notice.html",
                "[${context.type}:${context.name} @ ${framework.node.hostname}] ${command.name} - SUCCESS", null, null,
                null, null, null, null, null, null, null, null, null, true);
            HashMap props = new HashMap();
            props.put("dispatch-command", "anotherElf");
            props.put("dispatch-options", "");
            props.put("dispatch-strategy", "nodedispatch");
            props.put("dispatch-target-type", "deployments");
            props.put("dispatch-resource-name", "SomeObject5");
            props.put("dispatch-resource-type", "SomeType5");
            props.put("dispatch-require-match", "true");
            props.put("dispatch-sortkey", "name");
            props.put("dispatch-sortorder", "ascending");
            props.put("dispatch.threadCount", "4");
            props.put("command-type", "dispatch");

            assertProperties(cprops, props, "command.dcommand5.");
        }
    }

    private void assertProperties(Properties props, java.util.Map expected, String prefix) {
        for (Iterator i = expected.keySet().iterator(); i.hasNext() ;) {
            String key = (String) i.next();
            assertNotNull("expected value was actually null for key: " + prefix + key, props.getProperty(prefix + key));
            assertEquals("property does not match: " + prefix + key,
                    (String) expected.get(key),
                    props.getProperty(prefix + key));
        }
    }

    private void assertNullProperties(Properties props, java.util.Set expected, String prefix) {
        for (Iterator i = expected.iterator(); i.hasNext() ;) {
            String key = (String) i.next();
            assertNull("expected null for key: " + prefix + key, props.getProperty(prefix + key));
        }
    }

    private void assertDispatchCommand(Document handlerdoc,
                                       String threadcount,
                                       String requireMatch,
                                       String strategy,
                                       String command,
                                       String argline,
                                       String targetType,
                                       String sortkey,
                                       String sortorder,
                                       String resourceName,
                                       String resourceType,
                                       String resourceOrder,
                                       String errHandlerType,
                                       boolean hasOptions) {
        assertDispatchCommand(handlerdoc,
                threadcount,
                requireMatch,
                strategy,
                command,
                argline,
                targetType,
                sortkey,
                sortorder,
                resourceName,
                resourceType,
                resourceOrder,
                errHandlerType,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null, null, null, null, null, null, null, null, null, null, hasOptions);

    }

    private void assertDispatchCommand(Document handlerdoc,
                                       String threadcount,
                                       String requireMatch,
                                       String strategy,
                                       String command,
                                       String argline,
                                       String targetType,
                                       String sortkey,
                                       String sortorder,
                                       String resourceName,
                                       String resourceType,
                                       String resourceOrder,
                                       String errHandlerType,
                                       String quietStr,
                                       String errEmail,
                                       String errEmailMessagefile,
                                       String errEmailSubject,
                                       String succEmail,
                                       String succEmailMessagefile,
                                       String succEmailSubject,
                                       String errReport,
                                       String errCmdName,
                                       String threadcountAttr,
                                       String requireMatchAttr,
                                       String strategyAttr,
                                       String arglineAttr,
                                       String sortkeyAttr,
                                       String sortorderAttr,
                                       String resourceNameAttr,
                                       String resourceTypeAttr,
                                       String resourceOrderAttr,
                                       boolean hasOptions) {
        //-execute target
        assertXpathNotNull("document does not have -execute target definition",
                handlerdoc.getRootElement(),
                "target[@name='-execute']");
        Element execElem = (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-execute']");


        assertDispatchPropertyDefault(threadcount, threadcountAttr, execElem, "threadCount");
        assertDispatchPropertyDefault(strategy, strategyAttr, execElem, "strategy");
        assertDispatchPropertyDefault(requireMatch, requireMatchAttr, execElem, "requireMatch");
        assertDispatchPropertyDefault(argline, arglineAttr, execElem, "options");
        assertDispatchPropertyDefault(sortkey, sortkeyAttr, execElem, "sortKey");
        assertDispatchPropertyDefault(sortorder, sortorderAttr, execElem, "sortorder");
        assertDispatchPropertyDefault(resourceName, resourceNameAttr, execElem, "resourcename");
        assertDispatchPropertyDefault(resourceType, resourceTypeAttr, execElem, "resourcetype");
        assertDispatchPropertyDefault(resourceOrder, resourceOrderAttr, execElem, "resourceorder");
        String threadcountTest = threadcount;
        if (null != threadcountAttr) {
            threadcountTest = "${opts.threadCount}";
        }
        String requireMatchTest = requireMatch;
        if (null != requireMatchAttr) {
            requireMatchTest = "${opts.requireMatch}";
        }
        String strategyTest = strategy;
        if (null != strategyAttr) {
            strategyTest = "${opts.strategy}";
        }
        String arglineTest = null;
        if (hasOptions) {
            arglineTest = "${passed.argline}";
        } else {
            arglineTest = argline;
        }
        if (null != arglineAttr) {
            arglineTest = "${passed.argline}";
        }
        String sortkeyTest = sortkey;
        if (null != sortkeyAttr) {
            sortkeyTest = "${opts.sortKey}";
        }
        String sortorderTest = sortorder;
        if (null != sortorderAttr) {
            sortorderTest = "${opts.sortorder}";
        }
        String resourceNameTest = resourceName;
        if (null != resourceNameAttr) {
            resourceNameTest = "${opts.resourcename}";
        }
        String resourceTypeTest = resourceType;
        if (null != resourceTypeAttr) {
            resourceTypeTest = "${opts.resourcetype}";
        }
        String resourceOrderTest = resourceOrder;
        if (null != resourceOrderAttr) {
            resourceOrderTest = "${opts.resourceorder}";
        }


        assertXpathNotNull("missing xpath: dispatch-command", execElem, "dispatch-command");
        assertXpathNotNull("missing xpath: dispatch-command/contexts", execElem, "dispatch-command/contexts");
        if (hasOptions) {
            //look for copy-opts element
            //    <copy-opts resultproperty="passed.argline" override="true" opts="${opts.options}"/>

            assertXpathNotNull("missing xpath: copy-opts", execElem, "copy-opts");
            assertXpathTextEquals("missing xpath: copy-opts/@resultproperty",
                    "passed.argline",
                    execElem,
                    "copy-opts/@resultproperty");
            assertXpathTextEquals("missing xpath: copy-opts/@override",
                    "true",
                    execElem,
                    "copy-opts/@override");
            if (null != arglineAttr) {
                assertXpathTextEquals("missing xpath: copy-opts/@opts",
                        "${opts.options}",
                        execElem,
                        "copy-opts/@opts");
            } else if (null != argline) {
                assertXpathTextEquals("missing xpath: copy-opts/@opts",
                        argline,
                        execElem,
                        "copy-opts/@opts");

            }

        }

        if ("HANDLER".equals(errHandlerType)) {

            //assert errorhandler contents
            assertXpathNotNull("missing xpath: dispatch-command/errorhandler",
                    execElem,
                    "dispatch-command/errorhandler");

            Element errHandlerElem = (Element) execElem.selectSingleNode("dispatch-command/errorhandler");

            assertXpathTextEquals("missing xpath: dispatch-command/errorhandler/@quiet",
                    quietStr,
                    execElem,
                    "dispatch-command/errorhandler/@quiet");
            if (null != errEmail) {
                assertMailTag(handlerdoc,
                        errEmail,
                        errEmailMessagefile,
                        errEmailSubject,
                        errHandlerElem,
                        "${workflow.exception.message}");
            } else {
                assertXpathNull("errorhandler incorrectly had mail tag", errHandlerElem, "mail");
            }

            if (null != errReport) {
                assertReport(handlerdoc, errHandlerElem, errReport, true);
                assertXpathTextEquals("fail element not correct", errReport, errHandlerElem, "fail");
            } else {
                assertXpathNull("errorhandler incorrectly had report tag", errHandlerElem, "report");
                assertXpathNull("errorhandler incorrectly had fail tag", errHandlerElem, "fail");
            }
            if (null != errCmdName) {
                assertXpathNotNull("command element was missing", errHandlerElem, "command");
                assertXpathTextEquals("command name was wrong", errCmdName, errHandlerElem, "command/@name");
            }
        } else if ("FAIL".equals(errHandlerType)) {
            //assert errorhandler contents
            assertXpathNotNull("missing xpath: dispatch-command/errorhandler",
                    execElem,
                    "dispatch-command/errorhandler");

            Element errHandlerElem = (Element) execElem.selectSingleNode("dispatch-command/errorhandler");
            assertEquals("incorrect number of attributes", 0, errHandlerElem.attributes().size());
            assertXpathNotNull("fail element not correct", errHandlerElem, "fail");
        } else if ("IGNORE".equals(errHandlerType)) {
            //assert errorhandler contents
            assertXpathNotNull("missing xpath: dispatch-command/errorhandler",
                    execElem,
                    "dispatch-command/errorhandler");

            Element errHandlerElem = (Element) execElem.selectSingleNode("dispatch-command/errorhandler");
            assertEquals("errorhandler should be empty", 0, errHandlerElem.content().size());
        }

        if (null != succEmail) {
            assertMailTag(handlerdoc,
                    succEmail,
                    succEmailMessagefile,
                    succEmailSubject,
                    (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-post-execute']"),
                    succEmailSubject);

        } else {
            assertXpathNull("-post-execute incorrectly had mail tag",
                    (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-post-execute']"),
                    "mail");
        }


        if ((threadcountTest != null && !"1".equals(threadcountTest)) || null != execElem.selectSingleNode(
                "dispatch-command/@threadcount")) {

            assertXpathTextEquals("missing/incorrect tag: dispatch-command/@threadcount",
                    threadcountTest,
                    execElem,
                    "dispatch-command/@threadcount");
        }

        assertXpathTextEquals("missing/incorrect tag: dispatch-command/@requirematch",
                requireMatchTest,
                execElem,
                "dispatch-command/@requirematch");
        assertXpathTextEquals("missing/incorrect tag: dispatch-command/@strategy",
                strategyTest,
                execElem,
                "dispatch-command/@strategy");

        assertXpathNotNull("missing xpath: dispatch-command/command/@name", execElem, "dispatch-command/command/@name");

        assertXpathTextEquals("missing/incorrect tag: dispatch-command/command/@name",
                command,
                execElem,
                "dispatch-command/command/@name");
        assertXpathNotNull("missing xpath: dispatch-command/arg/@line", execElem, "dispatch-command/arg/@line");

        assertXpathTextEquals("missing/incorrect tag: dispatch-command/arg/@line",
                arglineTest,
                execElem,
                "dispatch-command/arg/@line");
        Element ctxElem = (Element) execElem.selectSingleNode("dispatch-command/contexts");
        Element selElem;
        if (null != ctxElem.selectSingleNode("select-objects")) {
            assertEquals("targetType did not match output: " + targetType, IDispatchCommandCore.DISPATCH_OBJECT,
                    targetType);
            selElem = ctxElem.element("select-objects");
        } else if (null != ctxElem.selectSingleNode("select-dependencies")) {
            assertEquals("targetType did not match output: " + targetType,
                    IDispatchCommandCore.DISPATCH_DEPENDENCIES, targetType);
            selElem = ctxElem.element("select-dependencies");


            assertXpathNotNull("missing xpath: @relationtype", selElem, "@relationtype");
            assertXpathTextEquals("missing/incorrect tag: @line",
                    resourceOrderTest,
                    selElem,
                    "@relationtype");

        } else if (null != ctxElem.selectSingleNode("select-deployments")) {
            assertEquals("targetType did not match output: " + targetType,
                    IDispatchCommandCore.DISPATCH_DEPLOYMENTS, targetType);
            selElem = ctxElem.element("select-deployments");
        } else {
            fail(
                    "requires one of select-objects/select-dependencies/select-deployments at xpath: dispatch-command/context");
            return;
        }
        assertXpathNotNull("missing xpath: @sortkey", selElem, "@sortkey");
        assertXpathTextEquals("missing/incorrect tag: @sortkey",
                sortkeyTest,
                selElem,
                "@sortkey");
        assertXpathNotNull("missing xpath: @sortorder", selElem, "@sortorder");
        assertXpathTextEquals("missing/incorrect tag: @sortorder",
                sortorderTest,
                selElem,
                "@sortorder");

        assertXpathNotNull("missing xpath: include", selElem, "include");

        assertXpathNotNull("missing xpath: include/@name", selElem, "include/@name");
        assertXpathTextEquals("missing/incorrect tag: include/@name",
                resourceNameTest,
                selElem,
                "include/@name");
        assertXpathNotNull("missing xpath: include/@type", selElem, "include/@type");
        assertXpathTextEquals("missing/incorrect tag: include/@type",
                resourceTypeTest,
                selElem,
                "include/@type");
        assertPrePostExecuteSuccessHandler(handlerdoc, succEmail);


    }

    /**
     * Assert the -pre-execute and -post-execute targets for the handler contain correct values if there is or is not a
     * success email set
     *
     * @param handlerdoc
     * @param succEmail  email address for success email, or null if no success handler configured
     */
    private void assertPrePostExecuteSuccessHandler(Document handlerdoc, String succEmail) {
        //test -pre-execute content
        assertXpathNotNull("-pre-execute target was missing", handlerdoc.getRootElement(),
            "target[@name='-pre-execute']");
        Element preExecElem = (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-pre-execute']");
        if (null != succEmail) {

            HashMap tempfileAttrs = new HashMap();
            tempfileAttrs.put("property", "command.log.file");
            tempfileAttrs.put("destDir", "${framework.logs.dir}");
            tempfileAttrs.put("prefix", "${command.name}-");
            tempfileAttrs.put("suffix", "tmplog.txt");
            tempfileAttrs.put("deleteonexit", "true");
            assertXpathNotNull("tempfile not found", preExecElem, "tempfile");
            Element tempfileElem = preExecElem.element("tempfile");
            assertElementAttributeValues(tempfileElem, tempfileAttrs, true);
            assertXpathNotNull("-pre-exec record not found: " + handlerdoc.getRootElement().attributeValue("name"),
                preExecElem,
                "record");
            Element recordElem = preExecElem.element("record");
            HashMap recordAttrs = new HashMap();
            recordAttrs.put("name", "${command.log.file}");
            recordAttrs.put("action", "start");
            assertElementAttributeValues(recordElem, recordAttrs, true);
        } else {
            assertXpathNull("tempfile should not be found", preExecElem, "tempfile");
            assertXpathNull("-pre-exec record should not found: " + handlerdoc.getRootElement().attributeValue("name"),
                preExecElem,
                "record");
        }

        //test -post-execute content

        assertXpathNotNull("-post-execute target was missing", handlerdoc.getRootElement(),
            "target[@name='-post-execute']");
        Element postExecElem = (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-post-execute']");
        if (null != succEmail) {
            assertXpathNotNull("-post-exec record not found: " + handlerdoc.getRootElement().attributeValue("name"),
                postExecElem, "record");
            Element recordElem = postExecElem.element("record");
            HashMap recordAttrs = new HashMap();
            recordAttrs.put("name", "${command.log.file}");
            recordAttrs.put("action", "stop");
            assertElementAttributeValues(recordElem, recordAttrs, true);
        } else {
            assertXpathNull("-post-exec record should not be found: " + handlerdoc.getRootElement().attributeValue(
                "name"),
                postExecElem, "record");
        }
    }

    private void assertDispatchPropertyDefault(String value, String attributeName, Element execElem,
                                               final String propname) {
        if (null != attributeName) {
            assertXpathNotNull("missing property-default: '" + propname + "'",
                    execElem, "property-default[@property='opts." + propname + "']");
            Element pd = (Element) execElem.selectSingleNode("property-default[@property='opts." + propname + "']");
            assertEquals("resource.attribute." + attributeName, pd.attributeValue("from"));
            if (null != value) {
                assertXpathNotNull(
                        "default should exist: " + propname + ", default: " + value + ", attr: " + attributeName, pd,
                        "@default");
                assertEquals(value, pd.attributeValue("default"));
            } else {
                assertXpathNull("default should not exist " + propname + ", default: " + value + ", attr: "
                                + attributeName, pd, "@default");
            }

        } else {
            assertXpathNull("property-default should not exist " + propname + ", default: " + value + ", attr: "
                            + attributeName, execElem,
                    "property-default[@property='opts." + propname + "']");
        }
    }

    private void assertWorkflowCommand(Document handlerdoc,
                                       String quietStr,
                                       int threadcount,
                                       String errEmail,
                                       String errEmailMessagefile,
                                       String errEmailSubject,
                                       String succEmail,
                                       String succEmailMessagefile,
                                       String succEmailSubject,
                                       String errReport, String errHandlerType, ArrayList wfCommands, String cmdName,
                                       String errCmdName, final boolean isStatic) {

        //-execute target
        assertXpathNotNull("document does not have -execute target definition",
                handlerdoc.getRootElement(),
                "target[@name='-execute']");
        assertXpathNull("document was not correctly overwritten",
                handlerdoc.getRootElement(),
                "target[@name='-execute']/echo");
        Element execElem = (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-execute']");

        assertXpathNotNull("missing xpath: controller", execElem, "controller");
        assertXpathNotNull("missing xpath: controller/execute", execElem, "controller/execute");
        assertXpathNotNull("missing xpath: controller/execute/context", execElem, "controller/execute/context");
        assertXpathTextEquals("missing/incorrect tag: controller/execute/context/@project",
                "${context.project}",
                execElem,
                "controller/execute/context/@project");
        assertXpathTextEquals("missing/incorrect tag: controller/execute/context/@resourceType",
                "${context.type}",
                execElem,
                "controller/execute/context/@resourceType");
        assertXpathTextEquals("missing/incorrect tag: controller/execute/context/@resourceName",
                "${context.name}",
                execElem,
                "controller/execute/context/@resourceName");
        assertXpathNotNull("missing xpath: controller/execute/workflow", execElem, "controller/execute/workflow");
        Element wfElem = (Element) execElem.selectSingleNode("controller/execute/workflow");
        assertXpathTextEquals("missing/incorrect xpath: controller/execute/workflow/@name",
                cmdName,
                execElem,
                "controller/execute/workflow/@name");

        //assert errorhandler contents
        assertXpathNotNull("missing xpath: controller/execute/workflow/errorhandler",
                execElem,
                "controller/execute/workflow/errorhandler");

        Element errHandlerElem = (Element) execElem.selectSingleNode("controller/execute/workflow/errorhandler");

        if ("HANDLER".equals(errHandlerType)) {
            assertXpathTextEquals("missing xpath: controller/execute/workflow/errorhandler/@quiet",
                    quietStr,
                    execElem,
                    "controller/execute/workflow/errorhandler/@quiet");
            if (null != errEmail) {
                assertMailTag(handlerdoc,
                        errEmail,
                        errEmailMessagefile,
                        errEmailSubject,
                        errHandlerElem,
                        "${workflow.exception.message}");
            } else {
                assertXpathNull("errorhandler incorrectly had mail tag", errHandlerElem, "mail");
            }

            if (null != errReport) {
                assertReport(handlerdoc, errHandlerElem, errReport, true);
                assertXpathTextEquals("fail element not correct", errReport, errHandlerElem, "fail");
            } else {
                assertXpathNull("errorhandler incorrectly had report tag", errHandlerElem, "report");
                assertXpathNull("errorhandler incorrectly had fail tag", errHandlerElem, "fail");
            }
            if (null != errCmdName) {
                assertXpathNotNull("command element was missing", errHandlerElem, "command");
                assertXpathTextEquals("command name was wrong", errCmdName, errHandlerElem, "command/@name");
                if(isStatic){
                    assertXpathTextEquals("command name was wrong", "${context.module}", errHandlerElem, "command/@module");
                }
            }
        } else if ("FAIL".equals(errHandlerType)) {
            assertEquals("incorrect number of attributes", 0, errHandlerElem.attributes().size());
            assertXpathNotNull("fail element not correct", errHandlerElem, "fail");
        } else if ("IGNORE".equals(errHandlerType)) {
            assertEquals("errorhandler should be empty", 0, errHandlerElem.content().size());
        }

        if (null != succEmail) {
            assertMailTag(handlerdoc,
                    succEmail,
                    succEmailMessagefile,
                    succEmailSubject,
                    (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-post-execute']"),
                    succEmailSubject);

        } else {
            assertXpathNull("-post-execute incorrectly had mail tag",
                    (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-post-execute']"),
                    "mail");
        }

        //test threadcount
        if (threadcount > 1) {
            assertXpathTextEquals("threadcount value is inccorrect", String.valueOf(threadcount), wfElem,
                    "@threadcount");
        } else {
            assertXpathNull("threadcount should not exist", wfElem, "@threadcount");
        }

        //test workflow contents
        if (null != wfCommands) {
            assertXpathNotNull("missing xpath: controller/execute/workflow/tasksequence",
                    execElem,
                    "controller/execute/workflow/tasksequence");
            assertXpathNotNull("workflow missing correct structure",
                    execElem,
                    "controller/execute/workflow/tasksequence/controller/execute");
            List controllers = execElem.selectNodes("controller/execute/workflow/tasksequence/controller/execute");
            assertEquals("workflow contained incorrect number of executions: " + controllers.size(),
                    wfCommands.size(),
                    controllers.size());
            HashMap ctxAttrs = new HashMap();
            if(!isStatic){
                ctxAttrs.put("project", "${context.project}");
                ctxAttrs.put("resourceType", "${context.type}");
                ctxAttrs.put("resourceName", "${context.name}");
                ctxAttrs.put("ignoremalformed","true");
            }
            for (int i = 0; i < controllers.size() ; i++) {
                final String wfCommandName = (String) wfCommands.get(i);
                Element wfexec = (Element) controllers.get(i);
                assertXpathNotNull("context element missing", wfexec, "context");
                Element ctx = wfexec.element("context");
                assertElementAttributeValues(ctx, ctxAttrs, true);
                assertXpathNotNull("command element missing", wfexec, "command");
                assertXpathTextEquals("command element incorrect in command '" + cmdName + "'",
                        wfCommandName, wfexec, "command/@name");
                assertXpathNotNull("arg element missing", wfexec, "arg");
                // Do some deeeper structure testing
                // test for passed.argline setup
                assertXpathNotNull("defaulted property, passed argline, missing. xpath: "
                        +"tasksequence/property[@name='"+wfCommandName+".argline']",
                        wfElem, 
                        "tasksequence/property[@name='"+wfCommandName+".argline']");
                assertXpathNotNull("workflow missing copy-opts task attribute: resultproperty",
                         wfElem,
                        "tasksequence/copy-opts[@resultproperty='"+wfCommandName+".argline']");
                // test for the correct parameter names being copied over
                assertXpathTextEquals("Incorrect option parameter names",
                        "param1,param2,param3", wfElem,
                        "tasksequence/copy-opts[@resultproperty='"+wfCommandName+".argline']/@opts");

                 // Check the override attribute
                assertXpathTextEquals("Expected a true value for override attribute",
                         "true", wfElem,
                        "tasksequence/copy-opts[@resultproperty='"+wfCommandName+".argline']/@override");

                assertXpathTextEquals("arg element incorrect",
                        //"-param1 ${opts.param1} -param2 ${opts.param2} -param3 ",
                        "${"+wfCommandName+".argline}",
                        wfexec,
                        "arg/@line");
                System.out.println("TEST: INFO: Workflow copy-opts checks succeeded.");
            }
        }

        //test -pre-execute content
        assertPrePostExecuteSuccessHandler(handlerdoc, succEmail);
    }

    private void assertReport(Document handlerdoc, Element containerElem, String report, boolean isError) {

        assertXpathNotNull("report tag missing", containerElem, "report");
        Element reportElem = (Element) containerElem.selectSingleNode("report");
        HashMap reportAttrs = new HashMap();
        reportAttrs.put("success", "false");
        reportAttrs.put("resourcetype", "${context.type}");
        reportAttrs.put("resourcename", "${context.name}");
        reportAttrs.put("module", "${module.name}");
        reportAttrs.put("maprefuri", "${resource.mapref-uri}");
        reportAttrs.put("author", "${context.user}");
        reportAttrs.put("projectname", "${context.project}");
        reportAttrs.put("command", "${command.name}");
        assertElementAttributeValues(reportElem, reportAttrs, true);
        assertXpathTextEquals("report had incorrect content", report, containerElem, "report");

    }

    private void assertElementAttributeValues(Element containerElem, HashMap reportAttrs, boolean isStrict) {
        if (isStrict) {
            assertEquals("invalid number of attributes: " + containerElem.attributeCount(),
                    reportAttrs.size(),
                    containerElem.attributeCount());
        }
        for (Iterator i = reportAttrs.keySet().iterator(); i.hasNext() ;) {
            String attr = (String) i.next();
            String value = (String) reportAttrs.get(attr);
            assertXpathTextEquals("attribute had incorrect value: " + attr, value, containerElem, "@" + attr);
        }
    }

    private void assertMailTag(Document handlerdoc,
                               String emailAddr,
                               String messagefile,
                               String subject, Element containerElem, String notifyMessageValue) {
        assertXpathNotNull("missing -post-execute target",
                handlerdoc.getRootElement(),
                "target[@name='-post-execute']");
        assertXpathNotNull("missing xpath: mail", containerElem, "mail");
        Element mailelem = (Element) containerElem.selectSingleNode("mail");
        HashMap mailAttrs = new HashMap();
        mailAttrs.put("from", "${framework.email.from}");
        mailAttrs.put("replyto", "${framework.email.replyto}");
        mailAttrs.put("mailhost", "${framework.email.mailhost}");
        mailAttrs.put("mailport", "${framework.email.mailport}");
        mailAttrs.put("replyto", "${framework.email.replyto}");
        mailAttrs.put("user", "${framework.email.user}");
        mailAttrs.put("password", "${framework.email.password}");
        mailAttrs.put("ssl", "${framework.email.ssl}");
        mailAttrs.put("tolist", emailAddr);
        mailAttrs.put("subject", subject);
        mailAttrs.put("messagefile", messagefile);
        mailAttrs.put("messagemimetype", messagefile.endsWith("html") ? "text/html" : "text/plain");
        mailAttrs.put("files", "${command.log.file}");
        mailAttrs.put("failonerror", "${framework.email.failonerror}");
        assertElementAttributeValues(mailelem, mailAttrs, true);
        assertXpathNotNull("missing xpath: property", containerElem, "property[@name='notify.message']");
        assertXpathTextEquals("invalid attribute: property/@value",
                notifyMessageValue,
                containerElem,
                "property[@name='notify.message']/@value");
    }

    private void assertExecCommand(final Document handlerdoc,
                                   final String execString,
                                   final String argString,
                                   final boolean isDaemon) {

        //-execute target
        assertXpathNotNull("document does not have -execute target definition",
                handlerdoc.getRootElement(),
                "target[@name='-execute']");
        assertXpathNull("document was not correctly overwritten",
                handlerdoc.getRootElement(),
                "target[@name='-execute']/echo");
        Element execElem = (Element) handlerdoc.getRootElement().selectSingleNode("target[@name='-execute']");

        if (!"cmd.exe".equals(execString) && isDaemon) {
            //check daemon content
            assertXpathNotNull("does not contain shell-exec tag", execElem, "shell-exec");
            Element execTag = (Element) execElem.selectSingleNode("shell-exec");
            assertXpathTextEquals("shell-exec @spawn is not 'true'",
                    "true",
                    execElem,
                    "shell-exec/@spawn");
            assertXpathTextEquals("shell-exec @executable is not '" + execString + "'",
                    execString,
                    execElem,
                    "shell-exec/@executable");
            assertPropertyset(execElem);

            assertXpathNotNull("arg tag was not present", execTag, "arg");
            assertXpathTextEquals("arg tag did not have correct value", argString, execTag, "arg/@line");
        } else if ("cmd.exe".equals(execString)) {
            //check cmd.exe content
            assertXpathNotNull("does not contain shell-exec tag", execElem, "shell-exec");
            Element shellelem = (Element) execElem.selectSingleNode("shell-exec");
            assertXpathTextEquals("shell-exec @failonerror is not 'true'",
                    "true",
                    shellelem,
                    "@failonerror");
            assertXpathTextEquals("shell-exec @executable is not '" + execString + "'",
                    execString,
                    shellelem,
                    "@executable");

            assertPropertyset(execElem);

            assertXpathNotNull("arg tag was not present", shellelem, "arg");
            assertXpathTextEquals("arg tag did not have correct value", "/c", shellelem, "arg/@value");

            Element scriptelem = (Element) execElem.selectSingleNode("shell-exec/script");
            assertEquals("shell-exec text content was not correct: " + scriptelem.getTextTrim(), argString,
                         scriptelem.getTextTrim());

        } else {
            //check regular content.
            assertXpathNotNull("does not contain shell-exec tag", execElem, "shell-exec");
            Element shellelem = (Element) execElem.selectSingleNode("shell-exec");
            assertXpathTextEquals("shell-exec @failonerror is not 'true'", "true", shellelem, "@failonerror");
            assertXpathTextEquals("shell-exec @executable is not '" + execString + "'",
                    execString,
                    shellelem,
                    "@executable");

            assertPropertyset(execElem);
            Element scriptelem = (Element) execElem.selectSingleNode("shell-exec/script");
            assertEquals("shell-exec text content was not correct: " + scriptelem.getTextTrim(), argString,
                         scriptelem.getTextTrim());

            /*
            <shell-exec executable="${@command.execution-string.property@}"
		          failonerror="true">
                <propertyset>
	              <propertyref regex="^(?:opts|resource|context|entity|framework|setting).*"/>
	              <chainedmapper>
	                <filtermapper>
	                  <replacestring from="." to="_"/>
	                </filtermapper>
	                <mapper classname="com.controltier.ctl.types.CapitalizeMapper" />
	              </chainedmapper>
                </propertyset>
                <script>${@command.argument-string.property@}</script>
            </shell-exec>
             */
        }

        assertHandlerOpts(handlerdoc);


    }

    private void assertPropertyset(Element execElem) {
        assertXpathTextEquals("does not contain property task for propertyref regex value",
                "^(?:opts|resource|context|entity|framework|setting).*",
                execElem,
                "shell-exec/propertyset/propertyref/@regex");
        assertXpathTextEquals("does not contain chained chainedmapper/filtermapper/replacestring/@from",
                ".",
                execElem,
                "shell-exec/propertyset/chainedmapper/filtermapper/replacestring/@from");
        assertXpathTextEquals("does not contain chained chainedmapper/filtermapper/replacestring/@to",
                "_",
                execElem,
                "shell-exec/propertyset/chainedmapper/filtermapper/replacestring/@to");
        assertXpathTextEquals("does not contain chained chainedmapper/mapper/@classname",
                "com.controltier.ctl.types.CapitalizeMapper",
                execElem,
                "shell-exec/propertyset/chainedmapper/mapper/@classname");
        assertXpathTextEquals("does not contain chained chainedmapper/mapper/@classname",
                "com.controltier.ctl.types.CapitalizeMapper",
                execElem,
                "shell-exec/propertyset/chainedmapper/mapper/@classname");
    }

    private void assertAntHandler(Document handlerdoc, String name) {
        //project element
        assertEquals("document does not contain project root element",
                "project",
                handlerdoc.getRootElement().getName());

        assertNotNull("document does not contain project name attribute",
                handlerdoc.getRootElement().attribute("name"));
        assertEquals("document does not have correct project name attribute",
                name,
                handlerdoc.getRootElement().attribute("name").getText());

        assertNotNull("document does not contain default attribute",
                handlerdoc.getRootElement().attribute("default"));
        assertEquals("document does not have correct default attribute",
                "execute",
                handlerdoc.getRootElement().attribute("default").getText());

        //description
        assertNotNull("document does not contain description",
                handlerdoc.getRootElement().element("description"));
        assertEquals("document does not have correct description",
                "test ant command with embedded implementation",
                handlerdoc.getRootElement().element("description").getText());

        //property command.name
        assertNotNull("document does not have command.name property definition",
                handlerdoc.getRootElement().selectSingleNode("property[@name='command.name']/@value"));
        assertEquals("document does not have correct command.name property definition",
                name,
                handlerdoc.getRootElement().selectSingleNode("property[@name='command.name']/@value").getText());

        //-execute target
        assertXpathNotNull("document does not have -execute target definition",
                handlerdoc.getRootElement(),
                "target[@name='-execute']");
        assertXpathTextEquals("document does not have correct -execute echo implementation definition",
                "This is embedded ant code.",
                handlerdoc.getRootElement(), "target[@name='-execute']/echo");
        assertHandlerOpts(handlerdoc);


    }

    private void assertHandlerOpts(Document handlerdoc) {//-getopts target
        assertXpathNotNull("document does not have -getopts target definition",
                handlerdoc.getRootElement(),
                "target[@name='-getopts']");
        assertXpathTextEquals("document does not have correct -getopts depends attribute",
                "-pre-opts",
                handlerdoc.getRootElement(),
                "target[@name='-getopts']/@depends");


        assertXpathNotNull("document does not have -getopts target definition",
                handlerdoc.getRootElement(),
                "target[@name='-getopts']/get-opts");
        Element getoptsElem = (Element) handlerdoc.getRootElement()
                .selectSingleNode("target[@name='-getopts']/get-opts");
        assertXpathTextEquals("document does not have correct get-opts failonerror attribute",
                "true",
                getoptsElem,
                "@failonerror");
        assertXpathTextEquals("document does not have correct get-opts usageProperty attribute",
                "getopts.usage",
                getoptsElem,
                "@usageProperty");
        assertXpathTextEquals("document does not have correct get-opts errorProperty attribute",
                "getopts.error",
                getoptsElem,
                "@errorProperty");
        assertXpathTextEquals("document does not have correct get-opts optsValue attribute",
                "${cmd.line}",
                getoptsElem,
                "@optsValue");
        assertXpathNotNull("document does not have opts element in get-opts",
                getoptsElem,
                "opts");
        Element optsElem = getoptsElem.element("opts");

        List optsList = optsElem.selectNodes("opt");
        assertNotNull("get-opts has no embedded opts", optsList);
        assertEquals("get-opts had inccorrect number of opts: " + optsList.size(), 3, optsList.size());
        {
            Element curOpt = (Element) optsList.get(0);
            assertXpathTextEquals("opt had incorrect value for parameter",
                    "param1",
                    curOpt,
                    "@parameter");
            assertXpathTextEquals("opt had incorrect value for description",
                    "the file name",
                    curOpt,
                    "@description");
            assertXpathTextEquals("opt had incorrect value for required",
                    "false",
                    curOpt,
                    "@required");
            assertXpathTextEquals("opt had incorrect value for property",
                    "opts.param1",
                    curOpt,
                    "@property");
            assertXpathTextEquals("opt had incorrect value for type",
                    "string",
                    curOpt,
                    "@type");
            assertXpathNull("opt should have no default value",
                    curOpt,
                    "@default");
            assertXpathNull("opt had incorrect value for defaultproperty",
                    curOpt,
                    "@defaultproperty");
            assertEquals("opt had element content", 0, curOpt.elements().size());
        }
        {
            Element curOpt = (Element) optsList.get(1);
            assertXpathTextEquals("opt2 had incorrect value for parameter",
                    "param2",
                    curOpt,
                    "@parameter");
            assertXpathTextEquals("opt had incorrect value for description",
                    "the installation root",
                    curOpt,
                    "@description");
            assertXpathTextEquals("opt had incorrect value for required",
                    "true",
                    curOpt,
                    "@required");
            assertXpathTextEquals("opt had incorrect value for property",
                    "opts.param2",
                    curOpt,
                    "@property");
            assertXpathTextEquals("opt had incorrect value for type",
                    "string",
                    curOpt,
                    "@type");
            assertXpathTextEquals("opt had incorrect value for default",
                    "some default",
                    curOpt,
                    "@default");
            assertXpathTextEquals("opt had incorrect value for defaultproperty",
                    "lemmings",
                    curOpt,
                    "@defaultproperty");
            assertEquals("opt had element content", 0, curOpt.elements().size());
        }
        {
            Element curOpt = (Element) optsList.get(2);
            assertXpathTextEquals("opt had incorrect value for parameter",
                    "param3",
                    curOpt,
                    "@parameter");
            assertXpathTextEquals("opt had incorrect value for description",
                    "the other opt root",
                    curOpt,
                    "@description");
            assertXpathTextEquals("opt had incorrect value for required",
                    "false",
                    curOpt,
                    "@required");
            assertXpathTextEquals("opt had incorrect value for property",
                    "opts.param3",
                    curOpt,
                    "@property");
            assertXpathTextEquals("opt had incorrect value for type",
                    "boolean",
                    curOpt,
                    "@type");
            assertXpathNull("opt had incorrect value for default",
                    curOpt,
                    "@default");
            assertXpathNull("opt had incorrect value for defaultproperty",
                    curOpt,
                    "@defaultproperty");
            assertEquals("opt had element content", 0, curOpt.elements().size());
        }
    }

    public void assertXpathNotNull(String message, Element element, String xpath) {
        assertNotNull(message + ": is not present", element.selectSingleNode(xpath));
    }

    public void assertXpathNull(String message, Element element, String xpath) {
        assertNull(message + ": is present", element.selectSingleNode(xpath));
    }

    public void assertXpathTextEquals(String message, String expected, Element element, String xpath) {
        assertXpathNotNull(message, element, xpath);
        assertEquals(message + " expected='" + expected + "'"
                     + ", got='" + element.selectSingleNode(xpath).getText() + "'",
                expected, element.selectSingleNode(xpath).getText());
    }

    public void testGetCmdHandlerTemplateXml() throws Exception {
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("Command");
            assertNotNull(xml);
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            fail("unexpected error:" + ex.getMessage());
        }
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("AntCommand");
            assertNotNull(xml);
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            fail("unexpected error:" + ex.getMessage());
        }
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("BatCommand");
            assertNotNull(xml);
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            fail("unexpected error:" + ex.getMessage());
        }
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("BsfCommand");
            assertNotNull(xml);
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            fail("unexpected error:" + ex.getMessage());
        }
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("DaemonCommand");
            assertNotNull(xml);
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            fail("unexpected error:" + ex.getMessage());
        }
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("DispatchCommand");
            assertNotNull(xml);
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            fail("unexpected error:" + ex.getMessage());
        }
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("libcommand");
            assertNotNull(xml);
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            fail("unexpected error:" + ex.getMessage());
        }
        //test failure with missing handler
        try {
            String xml = TypeXMLHandlerGenerator.getCmdHandlerTemplateXml("BOGUS");
            fail("Should throw an exception");
        }
        catch (TypeXMLHandlerGeneratorException ex) {
            assertNotNull(ex);

        }
    }

    public void testUpdateCommandHandlerName() throws Exception {

        //load handler and parse dom
        final SAXReader reader = new SAXReader();
        Document doc = null;
        String xml = "<project name=\"something\">\n"
                     + "  <description>old description</description>\n"
                     + "  <property name=\"command.name\" value=\"something\"/>\n"
                     + "</project>";
        try {
            doc = reader.read(new StringInputStream(xml));
        } catch (DocumentException e) {
            fail("error parsing xml: " + e.getMessage());
        }
        ICommandCore cmd = new testCmdImpl();
        TypeXMLHandlerGenerator.updateCommandHandlerName(cmd, doc);
        assertXpathTextEquals("wrong value", "testName", doc.getRootElement(), "/project/@name");
        assertXpathTextEquals("wrong value", "testName", doc.getRootElement(),
                "/project/property[@name='command.name']/@value");
        assertXpathTextEquals("wrong value", "test Description", doc.getRootElement(), "/project/description");
    }

    public void testRemoveCommandlineOptions() throws Exception {

        //load handler and parse dom
        final SAXReader reader = new SAXReader();
        Document doc = null;
        try {
            doc = reader.read(new StringInputStream("<project name=\"something\">\n"
                                                    + "  <description>old description</description>\n"
                                                    + "  <property name=\"command.name\" value=\"something\"/>\n"
                                                    + "  <target name=\"execute\" depends=\"-getopts\">\n"
                                                    + "  </target>\n"
                                                    + "  <target name=\"-getopts\">\n"
                                                    + "    <!-- test -getopts target -->\n"
                                                    + "  </target>\n"
                                                    + "</project>"));
        } catch (DocumentException e) {
            fail("error parsing xml: " + e.getMessage());
        }
        ICommandCore cmd = new testCmdImpl();
        TypeXMLHandlerGenerator.removeCommandlineOptions(doc);
        assertXpathNull("should be missing", doc.getRootElement(), "/project/target[@name='-getopts']");
        String depsstring = doc.getRootElement().selectSingleNode("/project/target[@name='execute']/@depends")
                .getText();
        assertNotNull(depsstring);
        assertFalse(depsstring.contains("-getopts"));

        //alter depends attribute of execute target to test removal code
        try {
            doc = reader.read(new StringInputStream("<project name=\"something\">\n"
                                                    + "  <description>old description</description>\n"
                                                    + "  <property name=\"command.name\" value=\"something\"/>\n"
                                                    + "  <target name=\"execute\" depends=\"monkey,-getopts\">\n"
                                                    + "  </target>\n"
                                                    + "  <target name=\"-getopts\">\n"
                                                    + "    <!-- test -getopts target -->\n"
                                                    + "  </target>\n"
                                                    + "</project>"));
        } catch (DocumentException e) {
            fail("error parsing xml: " + e.getMessage());
        }
        TypeXMLHandlerGenerator.removeCommandlineOptions(doc);
        assertXpathNull("should be missing", doc.getRootElement(), "/project/target[@name='-getopts']");
        depsstring = doc.getRootElement().selectSingleNode("/project/target[@name='execute']/@depends").getText();
        assertNotNull(depsstring);
        assertFalse(depsstring.contains("-getopts"));

        try {
            doc = reader.read(new StringInputStream("<project name=\"something\">\n"
                                                    + "  <description>old description</description>\n"
                                                    + "  <property name=\"command.name\" value=\"something\"/>\n"
                                                    + "  <target name=\"execute\" depends=\"-getopts,blah\">\n"
                                                    + "  </target>\n"
                                                    + "  <target name=\"-getopts\">\n"
                                                    + "    <!-- test -getopts target -->\n"
                                                    + "  </target>\n"
                                                    + "</project>"));
        } catch (DocumentException e) {
            fail("error parsing xml: " + e.getMessage());
        }
        TypeXMLHandlerGenerator.removeCommandlineOptions(doc);
        assertXpathNull("should be missing", doc.getRootElement(), "/project/target[@name='-getopts']");
        depsstring = doc.getRootElement().selectSingleNode("/project/target[@name='execute']/@depends").getText();
        assertNotNull(depsstring);
        assertFalse(depsstring.contains("-getopts"));

    }

    static class testCmdImpl implements ICommandCore {
        public String getName() {
            return "testName";
        }

        public String getDescription() {
            return "test Description";
        }

        public String getMaprefUri() {
            return null;
        }

        public int getThreadCount() {
            return 0;
        }

        public Collection<String> getWorkflowCommands() {
            return null;
        }

        public String getErrorHandlerType() {
            return null;
        }

        public String getErrorHandlerNotifyEmail() {
            return null;
        }

        public String getErrorHandlerNotifySubject() {
            return null;
        }

        public String getErrorHandlerNotifyMessagefile() {
            return null;
        }

        public String getErrorHandlerPrompt() {
            return null;
        }

        public String getErrorHandlerCommandURI() {
            return null;
        }

        public String getErrorHandlerReportMessage() {
            return null;
        }

        public boolean isErrorHandlerQuiet() {
            return false;
        }

        public String getSuccessHandlerNotifyEmail() {
            return null;
        }

        public String getSuccessHandlerNotifySubject() {
            return null;
        }

        public String getSuccessHandlerNotifyMessagefile() {
            return null;
        }

        public boolean isCommandlineOptionsEnabled() {
            return false;
        }

        public Collection<ICLIOptionCore> getCommandlineOptions() {
            return null;
        }

        public boolean isStaticAccess() {
            return false;
        }

        public String getCommandType() {
            return null;
        }

        public String getExecutionString() {
            return null;
        }

        public String getArgumentString() {
            return null;
        }

        public boolean isExecutionDaemonized() {
            return false;
        }

        public boolean isPrivateAccess() {
            return false;
        }
    }
}
