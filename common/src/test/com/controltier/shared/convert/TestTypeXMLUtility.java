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
* TestTypeXMLUtility.java
* 
* User: greg
* Created: Feb 20, 2007 1:22:54 PM
* $Id: TestTypeXMLUtility.java 9667 2010-01-10 17:14:29Z ahonor $
*/


import junit.framework.Assert;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import org.apache.tools.ant.filters.StringInputStream;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.io.SAXReader;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.services.mbuilder.vocabulary.Modules;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.controltier.shared.SharedConstants;
import com.controltier.shared.core.IDispatchCommandCore;


/**
 * Test class for TypeXMLUtility.
 * <p/>
 * status: 47% complete
 * <p/>
 * complete tests: <ol> <li>constructor - test constructors
 * <p/>
 * <li>XML-to-RDF: <ol> <li>documentNamespaces - extract namespaces from document <li>multipleBasic - basic document
 * with multiple types <li>singleBasic - basic document with single type <li>singleBasicRdf - rdf from single type
 * <li>basicCommandRdf - rdf for basic command <li>workflowCommandRdf - rdf from workflow command
 * <li>workflowCommandWorkflowRdf - workflow elements in workflow command <li>shellcommandRdf - rdf from shell command
 * <li>commandRequiredElements - required xml elements for commands <li>basicRequiredElements - required xml elements
 * for type <li>commandOptionsRdf - cli options <li>basicAttributesRequiredElements - required attributes for
 * "attributes" element <li>attributesRdf - rdf output for "attributes" elements
 * <li>dependency-constraints
 * <li>allowedvalue-constraints
 * </ol> </ol>
 * <p/>
 * missing tests:
 * <p/>
 *  RDF-to-XML: ALL
 */
public class TestTypeXMLUtility extends TestCase {
    TypeXMLUtility test1;
    TypeXMLUtility test2;
    private static final String testTypeNS = "http://test/type/#";
    private static final String testModuleNS = "http://test/module/#";
    private static final String testCommandNS = "http://test/command/#";
    private static final String BASIC_DOC_START
        = "<type name=\"Test\" role=\"concrete\" uniqueInstances=\"true\">";
    private static final String BASIC_DOC_CONTENT
        = "   <supertype>"
          + "       <typereference name=\"Service\"/>"
          + "   </supertype>"
          + "   <command-settings>"
          + "       <dependency-view children=\"true\" proximity=\"1\"/>"
          + "       <logger name=\"Logger\"/>"
          + "       <template-directory/>"
          + "       <notification notify=\"true\"/>"
          + "   </command-settings>"
          + "   <description>blah</description>";
    private static final String BASIC_DOC_END = "</type>";
    private static final String BASIC_DOC =
        BASIC_DOC_START
        + BASIC_DOC_CONTENT
        + BASIC_DOC_END;
    private static final String BASIC_SHELL_COMMAND = "<command name=\"bob\">"
                                                      + " <execution-string>a</execution-string>"
                                                      + " <argument-string>b</argument-string>"
                                                      + "</command>";
    private static final String BASIC_ANT_COMMAND = "<command name=\"bob\" command-type=\"AntCommand\">"
                                                    + "</command>";
    private static final String BASIC_WF_COMMAND = "<command name=\"bob\" command-type=\"WorkflowCommand\">"
                                                   + "<workflow/>"
                                                   + "</command>";


    public TestTypeXMLUtility(String name) {
        super(name);
    }

    public static Test suite() {
        return new TestSuite(TestTypeXMLUtility.class);
    }

    /**
     * test constructor forms
     */
    public void testConstructor() {
        TypeXMLUtility test = new TypeXMLUtility();
        assertNull(test.getModuleNS());
        assertNull(test.getTypeNS());
        assertNull(test.getCommandNS());

        TypeXMLUtility testc2 = new TypeXMLUtility(testModuleNS, testTypeNS, testCommandNS);
        Assert.assertEquals(testc2.getModuleNS(), testModuleNS);
        Assert.assertEquals(testc2.getTypeNS(), testTypeNS);
        Assert.assertEquals(testc2.getCommandNS(), testCommandNS);
    }

    /**
     * test extracting namespaces from document
     *
     * @throws DocumentException
     */
    public void testXmlToRdfDocumentNamespaces() throws DocumentException {
        try {
            Document d1 = getDoc("<blah />");
            test1.convertDocument(d1, null, null);

        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage().startsWith("XML Namepsaces not defined for these prefixes:"));
        }
        try {
            Document d1 = getDoc("<blah xmlns:type=\"a\" xmlns:module=\"b\" xmlns:cmd=\"c\"/>");
            test1.convertDocument(d1, null, null);
            assertEquals(test1.getTypeNS(), "a");
            assertEquals(test1.getModuleNS(), "b");
            assertEquals(test1.getCommandNS(), "c");

        } catch (TypeXMLProcessorException e) {
            fail("Caught TypeXMLProcessorException: " + e.getMessage());
        }

    }

    public void testXmlToRdfMultipleBasic() throws DocumentException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //try basic document with all required elements.
        try {
            Document d1 = getDoc("<types>" + BASIC_DOC + "</types>");
            test2.convertDocument(d1, tm, mm);

        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }
        //try basic document with all required elements.
        try {
            Document d1 = getDoc("<types>" + BASIC_DOC + BASIC_DOC + "</types>");
            test2.convertDocument(d1, tm, mm);

        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }
        //try basic document with all required elements.
        try {
            Document d1 = getDoc("<types>" + BASIC_DOC + BASIC_DOC + BASIC_DOC + "</types>");
            test2.convertDocument(d1, tm, mm);

        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }
    }

    public void testXmlToRdfSingleBasic() throws DocumentException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //try basic document with all required elements.
        try {
            Document d1 = getDoc(BASIC_DOC);
            test2.convertDocument(d1, tm, mm);

        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }


    }

    public void testXmlToRdfSingleBasicRdf() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //try basic document with all required elements.
        Document d1 = getDoc(BASIC_DOC);
        test2.convertDocument(d1, tm, mm);
        Resource tres = resource(testTypeNS + "Test");
        Resource servicetyperes = resource(testTypeNS + "Service");

//        tm.write(System.out, "N3");
        assertStatement(tm, tres, RDF.type, RDFS.Class);
        assertStatement(tm, tres, RDFS.subClassOf, servicetyperes);
        assertFalse(tm.contains(tres, Types.order));
        assertStatement(tm, tres, Protege.role, "concrete");
        assertStatement(tm, tres, Types.uniqueInstanceNames, "true");
        assertStatement(tm, tres, RDFS.comment, "blah");
        assertStatement(tm, tres, RDFS.label, "Test");
        assertEquals("Model has incorrect number of statements: " + tm.size(), tm.size(), 6);

//        mm.write(System.out, "N3");
        Resource mres = resource(testModuleNS + "Test");
        Resource mserviceres = resource(testModuleNS + "Service");
        assertStatement(mm, mres, RDF.type, RDFS.Class);
        assertStatement(mm, mres, RDFS.subClassOf, mserviceres);
        assertStatement(mm, mres, Types.order, Modules.Module);
        assertStatement(mm, mres, Modules.module_direction_constraint, SharedConstants.INTERNAL);
        assertStatement(mm, mres, Modules.module_proximity_constraint, "1");
        assertStatement(mm, mres, Modules.module_logger_name, "Logger");
        assertStatement(mm, mres, Modules.moduleXformsDir, "");
        assertStatement(mm, mres, Modules.moduleNotify, "true");
        assertStatement(mm, mres, RDFS.label, "Test");
        assertStatement(mm, mres, RDFS.comment, "blah");
        assertEquals("Module has incorrect number of statements: " + mm.size(), mm.size(), 10);

    }

    /**
     * test required attributes of the "attributes" element and "attribute" and "attribute-default" sub-elements.
     *
     * @throws TypeXMLProcessorException
     * @throws DocumentException
     */
    public void testXmlToRdfBasicAttributesRequiredElements() throws TypeXMLProcessorException, DocumentException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //empty attributes element is ok
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "</attributes>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        Resource tres = resource(testTypeNS + "Test");
        assertFalse(tm.contains(tres, KM.attribute));
        assertFalse(tm.contains(tres, KM.attribute_default));

        //test required attributes of "attribute" element
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute/>"
            + "</attributes>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: blank attribute element");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("attribute name is required"));
        }

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute name=\"testattr\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: missing type-property element");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("attribute type-property is required"));
        }


        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute name=\"testattr\" type-property=\"package-version\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertTrue(tm.contains(tres, KM.attribute));
        assertFalse(tm.contains(tres, KM.attribute_default));

        //test required attributes of "attribute-default" element
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute-default/>"
            + "</attributes>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: blank attribute-default element");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("attribute name is required"));
        }

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute-default name=\"testdefaultattr\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: missing value attribute");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("attribute value is required"));
        }

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute-default name=\"testdefaultattr\" value=\"attrvalue\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertTrue(tm.contains(tres, KM.attribute_default));
        assertFalse(tm.contains(tres, KM.attribute));

    }

    /**
     * test the RDF generated from "attributes" elements and the "attribute" and "attribute-default" subelements.
     *
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfAttributesRdf() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //basic attribute
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute name=\"testattr\" type-property=\"package-version\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        Resource tres = tm.getResource(testTypeNS + "Test");
        assertTrue("attribute property was not a resource object",
                   tres.getProperty(KM.attribute).getObject().isResource());
        Resource atres = tres.getProperty(KM.attribute).getResource();

        assertStatement(tm, atres, RDF.type, KM.Attribute);
        assertStatement(tm, atres, RDFS.label, "testattr");
        assertStatement(tm, atres, KM.attribute_property, Types.package_version);

        //multiple attributes
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute name=\"testattr\" type-property=\"package-version\"/>"
            + "<attribute name=\"testattr2\" type-property=\"deployment-basedir\"/>"
            + "<attribute name=\"testattr3\" type-property=\"os-family\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        tres = tm.getResource(testTypeNS + "Test");
        StmtIterator stmi = tres.listProperties(KM.attribute);
        assertTrue("expected attribute statement", stmi.hasNext());
        stmi.nextStatement();
        assertTrue("expected attribute statement", stmi.hasNext());
        stmi.nextStatement();
        assertTrue("expected attribute statement", stmi.hasNext());
        stmi.nextStatement();
        assertFalse("expected no more attribute statements", stmi.hasNext());

        boolean seen1 = false;
        boolean seen2 = false;
        boolean seen3 = false;
        for (StmtIterator stmi2 = tres.listProperties(KM.attribute); stmi2.hasNext();) {
            Statement s = stmi2.nextStatement();
            assertTrue(s.getObject().isResource());
            Resource ares = s.getResource();

            assertStatement(tm, ares, RDF.type, KM.Attribute);
            if (!seen1 && ares.hasProperty(RDFS.label, "testattr")) {
                seen1 = true;
                assertStatement(tm, ares, KM.attribute_property, Types.package_version);
            } else if (!seen2 && ares.hasProperty(RDFS.label, "testattr2")) {
                seen2 = true;
                assertStatement(tm, ares, KM.attribute_property, Types.deployment_basedir);
            } else if (!seen3 && ares.hasProperty(RDFS.label, "testattr3")) {
                seen3 = true;
                assertStatement(tm, ares, KM.attribute_property, Types.os_family);
            } else {
                fail("attribute resources had unexpected label: " + ares);
            }
        }
        assertTrue("an expected attribute was not generated", seen1 && seen2 && seen3);

        //attribute-default values
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute-default name=\"testattrdef\" value=\"value1\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        tres = tm.getResource(testTypeNS + "Test");
        assertTrue("attribute property was not a resource object",
                   tres.getProperty(KM.attribute_default).getObject().isResource());
        Resource adres = tres.getProperty(KM.attribute_default).getResource();

        assertStatement(tm, adres, RDF.type, KM.AttributeDefault);
        assertStatement(tm, adres, RDFS.label, "testattrdef");
        assertStatement(tm, adres, KM.attribute_default_value, "value1");

        //multiple attribute-defaults
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<attributes>"
            + "<attribute-default name=\"testattrdef\" value=\"value1\"/>"
            + "<attribute-default name=\"testattrdef2\" value=\"value2\"/>"
            + "<attribute-default name=\"testattrdef3\" value=\"value3\"/>"
            + "</attributes>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        tres = tm.getResource(testTypeNS + "Test");
        stmi = tres.listProperties(KM.attribute_default);
        assertTrue("expected attribute_default statement", stmi.hasNext());
        stmi.nextStatement();
        assertTrue("expected attribute_default statement", stmi.hasNext());
        stmi.nextStatement();
        assertTrue("expected attribute_default statement", stmi.hasNext());
        stmi.nextStatement();
        assertFalse("expected no more attribute_default statements", stmi.hasNext());

        seen1 = false;
        seen2 = false;
        seen3 = false;
        for (StmtIterator stmi2 = tres.listProperties(KM.attribute_default); stmi2.hasNext();) {
            Statement s = stmi2.nextStatement();
            assertTrue(s.getObject().isResource());
            Resource ares = s.getResource();

            assertStatement(tm, ares, RDF.type, KM.AttributeDefault);
            if (!seen1 && ares.hasProperty(RDFS.label, "testattrdef")) {
                seen1 = true;
                assertStatement(tm, ares, KM.attribute_default_value, "value1");
            } else if (!seen2 && ares.hasProperty(RDFS.label, "testattrdef2")) {
                seen2 = true;
                assertStatement(tm, ares, KM.attribute_default_value, "value2");
            } else if (!seen3 && ares.hasProperty(RDFS.label, "testattrdef3")) {
                seen3 = true;
                assertStatement(tm, ares, KM.attribute_default_value, "value3");
            } else {
                fail("attribute-default resources had unexpected label: " + ares);
            }
        }
        assertTrue("an expected attribute-default was not generated", seen1 && seen2 && seen3);
    }

    public void testXmlToRdfBasicCommandRdf() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //try basic document with all required elements.
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        String cmdUri = testCommandNS + "bob";
        Resource mres = resource(testModuleNS + "Test");

        assertStatement(mm, mres, Modules.commands, resource(cmdUri));

        NodeIterator ni = mm.listObjectsOfProperty(mres, Modules.commands);
        assertTrue(ni.hasNext());
        RDFNode node = ni.nextNode();
        assertFalse(ni.hasNext());
        assertTrue(node.isResource());
        Resource cres = (Resource) node.as(Resource.class);
        assertEquals("Command has unexpected URI: " + cres.getURI(), cres.getURI(), cmdUri);
        assertStatement(mm, cres, RDFS.label, "bob");
        assertStatement(mm, cres, RDFS.comment, "");
        assertFalse(mm.contains(cres, Modules.is_static, true));
        assertFalse(mm.contains(cres, Modules.access_level, "private"));

        //add description
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\" description=\"a test command\">"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        cres = resource(testCommandNS + "bob");
        assertStatement(mm, cres, RDFS.comment, "a test command");
        assertFalse(mm.contains(cres,Modules.is_static, true));
        assertFalse(mm.contains(cres, Modules.access_level, "private"));

        //add is-static
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\" description=\"a test command\" is-static=\"true\">"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        cres = resource(testCommandNS + "bob");
        assertStatement(mm, cres, Modules.is_static, true);
        assertFalse(mm.contains(cres,Modules.access_level, "private"));

        //add is-private
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\" description=\"a test command\" is-static=\"true\" is-private=\"true\">"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        cres = resource(testCommandNS + "bob");
        assertStatement(mm, cres, Modules.is_static, true);
        assertStatement(mm, cres, Modules.access_level, "private");
    }

    public void testXmlToRdfCommandOptionsRdf() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //no options specified
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        String cmdUri = testCommandNS + "bob";
        Resource mres = resource(testModuleNS + "Test");
        Resource cres = resource(cmdUri);
        assertStatement(mm, cres, Modules.uses_options, "false");

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //opts element specified
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts></opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertStatement(mm, cres, Modules.uses_options, "true");

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //opt element without required attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt />"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed, parameter attribute was missing");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("parameter attribute is required"));
        }

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //basic opt element with just a parameter name
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt parameter=\"blah\"/>"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        assertTrue("command doesn't have cli_opts", mm.contains(cres, Modules.cli_options));
        assertTrue("cli_opts is not resource", mm.getProperty(cres, Modules.cli_options).getObject().isResource());
        assertTrue("cli_opts is not Seq resource",
                   mm.getProperty(cres, Modules.cli_options).getResource().canAs(Seq.class));
        Seq copts = mm.getProperty(cres, Modules.cli_options).getSeq();
        assertEquals("cli_Opts seq is wrong size: " + copts.size(), copts.size(), 1);
        assertTrue("cli_opts seq element is not resource", copts.getObject(1).isResource());
        Resource opt = copts.getResource(1);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "blah");
        assertStatement(mm, opt, RDFS.comment, "");
        assertStatement(mm, opt, Modules.option_type, "boolean");
        assertStatement(mm, opt, Modules.option_required, "false");
        assertFalse("option has default_value property", mm.contains(opt, Modules.option_default_value));
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //opt element with description attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt parameter=\"blah\" description=\"a description\"/>"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        copts = mm.getProperty(cres, Modules.cli_options).getSeq();
        opt = copts.getResource(1);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "blah");
        assertStatement(mm, opt, RDFS.comment, "a description");
        assertStatement(mm, opt, Modules.option_type, "boolean");
        assertStatement(mm, opt, Modules.option_required, "false");
        assertFalse("option has default_value property", mm.contains(opt, Modules.option_default_value));
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //opt element with required attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt parameter=\"blah\" description=\"a description\" required=\"true\"/>"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        copts = mm.getProperty(cres, Modules.cli_options).getSeq();
        opt = copts.getResource(1);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "blah");
        assertStatement(mm, opt, RDFS.comment, "a description");
        assertStatement(mm, opt, Modules.option_type, "boolean");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertFalse("option has default_value property", mm.contains(opt, Modules.option_default_value));
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //opt element with type attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt parameter=\"blah\" description=\"a description\" required=\"true\" type=\"string\"/>"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        copts = mm.getProperty(cres, Modules.cli_options).getSeq();
        opt = copts.getResource(1);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "blah");
        assertStatement(mm, opt, RDFS.comment, "a description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertFalse("option has default_value property", mm.contains(opt, Modules.option_default_value));
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //opt element with default attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt parameter=\"blah\" description=\"a description\" required=\"true\" type=\"string\" default=\"some value\"/>"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        copts = mm.getProperty(cres, Modules.cli_options).getSeq();
        opt = copts.getResource(1);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "blah");
        assertStatement(mm, opt, RDFS.comment, "a description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertStatement(mm, opt, Modules.option_default_value, "some value");
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        //opt element with defaultproperty attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt parameter=\"blah\" description=\"a description\" required=\"true\" type=\"string\" default=\"some value\" defaultproperty=\"some.property\"/>"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        copts = mm.getProperty(cres, Modules.cli_options).getSeq();
        opt = copts.getResource(1);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "blah");
        assertStatement(mm, opt, RDFS.comment, "a description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertStatement(mm, opt, Modules.option_default_value, "some value");
        assertStatement(mm, opt, Modules.option_default_property, "some.property");

        //multiple options
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"AntCommand\">"
            + "<opts>"
            + "<opt parameter=\"A\" description=\"A description\" required=\"true\" type=\"string\" default=\"A default value\"/>"
            + "<opt parameter=\"B\" description=\"B description\" required=\"false\" type=\"string\" default=\"B default value\"/>"
            + "<opt parameter=\"C\" description=\"C description\" required=\"true\" type=\"boolean\"/>"
            + "<opt parameter=\"D\" description=\"D description\" required=\"true\" type=\"string\" />"
            + "<opt parameter=\"E\" description=\"E description\" required=\"true\" type=\"string\" defaultproperty=\"E.property\"/>"
            + "<opt parameter=\"F\" description=\"F description\" required=\"true\" type=\"string\" defaultproperty=\"F.property\" default=\"F default value\"/>"
            + "</opts>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        copts = mm.getProperty(cres, Modules.cli_options).getSeq();
        assertEquals("cli_options seq is wrong size: " + copts.size(), copts.size(), 6);

        opt = copts.getResource(1);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "A");
        assertStatement(mm, opt, RDFS.comment, "A description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertStatement(mm, opt, Modules.option_default_value, "A default value");
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        opt = copts.getResource(2);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "B");
        assertStatement(mm, opt, RDFS.comment, "B description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "false");
        assertStatement(mm, opt, Modules.option_default_value, "B default value");
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        opt = copts.getResource(3);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "C");
        assertStatement(mm, opt, RDFS.comment, "C description");
        assertStatement(mm, opt, Modules.option_type, "boolean");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertFalse("opt has default value", mm.contains(opt, Modules.option_default_value));
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        opt = copts.getResource(4);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "D");
        assertStatement(mm, opt, RDFS.comment, "D description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertFalse("opt has default value", mm.contains(opt, Modules.option_default_value));
        assertFalse("option has default_property property", mm.contains(opt, Modules.option_default_property));

        opt = copts.getResource(5);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "E");
        assertStatement(mm, opt, RDFS.comment, "E description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertFalse("opt has default value", mm.contains(opt, Modules.option_default_value));
        assertStatement(mm, opt, Modules.option_default_property, "E.property");

        opt = copts.getResource(6);
        assertStatement(mm, opt, RDF.type, Modules.CLIOption);
        assertStatement(mm, opt, RDFS.label, "F");
        assertStatement(mm, opt, RDFS.comment, "F description");
        assertStatement(mm, opt, Modules.option_type, "string");
        assertStatement(mm, opt, Modules.option_required, "true");
        assertStatement(mm, opt, Modules.option_default_value, "F default value");
        assertStatement(mm, opt, Modules.option_default_property, "F.property");

    }

    public void testXmlToRdfDispatchCommandValidation() throws DocumentException, TypeXMLProcessorException {
        /**
         * Missing dispatch-command element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + ""
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try{
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception", e.getMessage().startsWith("dispatch-command element required"));
            }
        }

        /**
         * blank dispatch-command element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command/>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertEquals("incorrect exception: " + e.getMessage(), "strategy must be specified", e.getMessage());
            }
        }

        /**
         * blank strategy attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"\"/>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "strategy must be either \"localdispatch\" or \"nodedispatch\""));
            }
        }
        /**
         * missing dispatch-command/command element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\"/>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "command element required"));
            }
        }
        /**
         * missing dispatch-command/command/@name attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command/>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "command element required"));
            }
        }
        /**
         * blank dispatch-command/command/@name attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"\"/>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "command element required"));
            }
        }
        /**
         * missing dispatch-command/arg element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "arg element must be specified"));
            }
        }
        /**
         * missing dispatch-command/arg/@line attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg/>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "arg element must be specified"));
            }
        }
        /**
         * missing dispatch-command/contexts element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "contexts element required"));
            }
        }
        /**
         * empty dispatch-command/contexts element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts/>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "contexts element must contain exactly one of: select-deployments, select-dependencies, or select-objects"));
            }
        }
        /**
         * select-deployments.  missing dispatch-command/contexts/select-deployments/@sortkey attribute 
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments/>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "sortkey attribute required"));
            }
        }
        /**
         * select-deployments.  blank dispatch-command/contexts/select-deployments/@sortkey attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"\"/>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "sortkey attribute required"));
            }
        }
        /**
         * select-deployments.  missing dispatch-command/contexts/select-deployments/@sortorder attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\"/>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "sortorder attribute required"));
            }
        }
        /**
         * select-deployments.  blank dispatch-command/contexts/select-deployments/@sortorder attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"\"/>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "sortorder attribute must be a property reference or 'ascending' or 'descending'"));
            }
        }
        /**
         * select-deployments.  invalid dispatch-command/contexts/select-deployments/@sortorder attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"blah\"/>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "sortorder attribute must be a property reference or 'ascending' or 'descending'"));
            }
        }
        /**
         * select-deployments.  missing dispatch-command/contexts/select-deployments/include element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"ascending\"/>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "include element required"));
            }
        }
        /**
         * select-deployments.  empty dispatch-command/contexts/select-deployments/include element
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include/>"
                    + "</select-deployments>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "type attribute required"));
            }
        }
        /**
         * select-deployments.  blank dispatch-command/contexts/select-deployments/include/@type attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"\"/>"
                    + "</select-deployments>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "type attribute required"));
            }
        }
        /**
         * select-deployments.  missing dispatch-command/contexts/select-deployments/include/@name attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"Blee\"/>"
                    + "</select-deployments>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "name attribute required"));
            }
        }
        /**
         * select-deployments.  blank dispatch-command/contexts/select-deployments/include/@name attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"Blee\" name=\"\"/>"
                    + "</select-deployments>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "name attribute required"));
            }
        }
        /**
         * select-deployments.  valid definition
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"Blee\" name=\"zig\"/>"
                    + "</select-deployments>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                assertTrue(tm.size()>0);
                assertTrue(mm.size()>0);
            } catch (TypeXMLProcessorException e) {
                fail("unexpected exception: " + e.getMessage());
            }
        }

        /**
         * select-dependencies. missing dispatch-command/contexts/select-deployments/include/@relationtype attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"Blee\" name=\"zig\"/>"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "relationtype attribute required"));
            }
        }
        /**
         * select-dependencies. blank dispatch-command/contexts/select-deployments/include/@relationtype attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"name\" sortorder=\"ascending\" relationtype=\"\">"
                    + "<include type=\"Blee\" name=\"zig\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "relationtype attribute required"));
            }
        }
        /**
         * select-dependencies.  valid definition
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"name\" sortorder=\"ascending\" relationtype=\"service\">"
                    + "<include type=\"Blee\" name=\"zig\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                assertTrue(tm.size() > 0);
                assertTrue(mm.size() > 0);
            } catch (TypeXMLProcessorException e) {
                fail("unexpected exception: " + e.getMessage());
            }
        }
        /**
         * select-objects.  valid definition
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-objects sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"Blee\" name=\"zig\" />"
                    + "</select-objects>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                assertTrue(tm.size() > 0);
                assertTrue(mm.size() > 0);
            } catch (TypeXMLProcessorException e) {
                fail("unexpected exception: " + e.getMessage());
            }
        }
        /**
         * invalid command/@error-handler-type attribute
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\" error-handler-type=\"wrongful\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"name\" sortorder=\"ascending\" relationtype=\"service\">"
                    + "<include type=\"Blee\" name=\"zig\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            try {
                test2.convertDocument(d1, tm, mm);
                fail("should not succeed");
            } catch (TypeXMLProcessorException e) {
                assertTrue("incorrect exception: " + e.getMessage(), e.getMessage().startsWith(
                        "error-handler-type attribute must be either ignore, handler, or fail"));
            }
        }

    }



    /**
     * test the dispatch-command rdf
     *
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfDispatchCommandRdf() throws DocumentException, TypeXMLProcessorException {

        /**
         * select-deployments.  valid definition
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-deployments sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"Blee\" name=\"zig\" />"
                    + "</select-deployments>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = resource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, new Integer(1)));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, false));
            assertFalse("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute));
            assertTrue("dispatch_strategy is not correct",
                    mm.contains(cres, Modules.dispatch_strategy, "localdispatch"));
            assertFalse("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jump"));
            assertTrue("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options, ""));
            assertFalse("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPLOYMENTS));

            //sortkey
            assertTrue("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey, "name"));
            assertFalse("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute));
            
            //sortorder
            assertTrue("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder, "ascending"));
            assertFalse("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute));

            //resourcename
            assertTrue("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name, "zig"));
            assertFalse("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute));

            //resourcetype
            assertTrue("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type, "Blee"));
            assertFalse("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute));

            //resourceorder
            assertFalse("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order));
            assertFalse("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute));

        }
        /**
         * select-objects. valid definition
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-objects sortkey=\"name\" sortorder=\"ascending\">"
                    + "<include type=\"Blee\" name=\"zig\" />"
                    + "</select-objects>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = resource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, new Integer(1)));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, false));
            assertFalse("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute));
            assertTrue("dispatch_strategy is not correct",
                    mm.contains(cres, Modules.dispatch_strategy, "localdispatch"));
            assertFalse("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jump"));
            assertTrue("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options, ""));
            assertFalse("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_OBJECT));

            //sortkey
            assertTrue("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey, "name"));
            assertFalse("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute));

            //sortorder
            assertTrue("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder, "ascending"));
            assertFalse("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute));

            //resourcename
            assertTrue("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name, "zig"));
            assertFalse("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute));

            //resourcetype
            assertTrue("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type, "Blee"));
            assertFalse("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute));

            //resourceorder
            assertFalse("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order));
            assertFalse("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute));

        }
        /**
         * select-dependencies
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"localdispatch\">"
                    + "<command name=\"jump\"/>"
                    + "<arg line=\"\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"name\" sortorder=\"ascending\" relationtype=\"service\">"
                    + "<include type=\"Blee\" name=\"zig\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = resource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, new Integer(1)));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, false));
            assertFalse("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute));
            assertTrue("dispatch_strategy is not correct",
                    mm.contains(cres, Modules.dispatch_strategy, "localdispatch"));
            assertFalse("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jump"));
            assertTrue("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options, ""));
            assertFalse("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPENDENCIES));

            //sortkey
            assertTrue("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey, "name"));
            assertFalse("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute));

            //sortorder
            assertTrue("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder, "ascending"));
            assertFalse("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute));

            //resourcename
            assertTrue("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name, "zig"));
            assertFalse("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute));

            //resourcetype
            assertTrue("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type, "Blee"));
            assertFalse("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute));

            //resourceorder
            assertTrue("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order, "service"));
            assertFalse("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute));

        }

        /**
         * select-dependencies.  change values
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"nodedispatch\" requirematch=\"true\" threadcount=\"3\">"
                    + "<command name=\"jounce\"/>"
                    + "<arg line=\"a b c d\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"startup-rank\" sortorder=\"descending\" relationtype=\"package\">"
                    + "<include type=\"Couch\" name=\"rambo\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = resource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, new Integer(3)));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, true));
            assertFalse("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute));
            assertTrue("dispatch_strategy is not correct",
                    mm.contains(cres, Modules.dispatch_strategy, "nodedispatch"));
            assertFalse("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jounce"));
            assertTrue("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options, "a b c d"));
            assertFalse("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPENDENCIES));

            //sortkey
            assertTrue("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey, "startup-rank"));
            assertFalse("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute));

            //sortorder
            assertTrue("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder, "descending"));
            assertFalse("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute));

            //resourcename
            assertTrue("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name, "rambo"));
            assertFalse("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute));

            //resourcetype
            assertTrue("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type, "Couch"));
            assertFalse("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute));

            //resourceorder
            assertTrue("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order, "package"));
            assertFalse("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute));

        }

        /**
         * select-dependencies. use attributes
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"${resource.attribute.attr_strategy}\" requirematch=\"${resource.attribute.attr_require_match}\" threadcount=\"${resource.attribute.attr_threadcount}\">"
                    + "<command name=\"jounce\"/>"
                    + "<arg line=\"${resource.attribute.attr_args}\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"${resource.attribute.attr_sortkey}\" sortorder=\"${resource.attribute.attr_sortorder}\" relationtype=\"${resource.attribute.attr_relationtype}\">"
                    + "<include type=\"${resource.attribute.attr_type}\" name=\"${resource.attribute.attr_name}\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = resource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, new Integer(1)));
            assertTrue("dispatch_thread_count_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_thread_count_attribute, "attr_threadcount"));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, false));
            assertTrue("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute,"attr_require_match"));
            assertFalse("dispatch_strategy is not correct",
                    mm.contains(cres, Modules.dispatch_strategy));
            assertTrue("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute,"attr_strategy"));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jounce"));
            assertFalse("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options));
            assertTrue("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute,"attr_args"));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPENDENCIES));

            //sortkey
            assertFalse("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey));
            assertTrue("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute,"attr_sortkey"));

            //sortorder
            assertFalse("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder));
            assertTrue("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute,"attr_sortorder"));

            //resourcename
            assertFalse("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name));
            assertTrue("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute,"attr_name"));

            //resourcetype
            assertFalse("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type));
            assertTrue("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute, "attr_type"));

            //resourceorder
            assertFalse("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order));
            assertTrue("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute, "attr_relationtype"));

        }

        /**
         * select-dependencies. use property-default elements to default options with attributes
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<property-default property=\"opts.threadcount\" from=\"resource.attribute.attr_threadcount\"/>"
                    + "<property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\"/>"
                    + "<property-default property=\"opts.requirematch\" from=\"resource.attribute.attr_require_match\"/>"
                    + "<property-default property=\"opts.sortkey\" from=\"resource.attribute.attr_sortkey\"/>"
                    + "<property-default property=\"opts.sortorder\" from=\"resource.attribute.attr_sortorder\"/>"
                    + "<property-default property=\"opts.relationtype\" from=\"resource.attribute.attr_relationtype\"/>"
                    + "<property-default property=\"opts.name\" from=\"resource.attribute.attr_name\"/>"
                    + "<property-default property=\"opts.type\" from=\"resource.attribute.attr_type\"/>"
                    + "<property-default property=\"opts.args\" from=\"resource.attribute.attr_args\"/>"
                    + "<dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requirematch}\" threadcount=\"${opts.threadcount}\">"
                    + "<command name=\"jounce\"/>"
                    + "<arg line=\"${opts.args}\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"${opts.sortkey}\" sortorder=\"${opts.sortorder}\" relationtype=\"${opts.relationtype}\">"
                    + "<include type=\"${opts.type}\" name=\"${opts.name}\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = mm.getResource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, new Integer(1)));
            assertTrue("dispatch_thread_count_attribute should exist",
                    mm.contains(cres, Modules.dispatch_thread_count_attribute, "attr_threadcount"));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, false));
            assertTrue("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute, "attr_require_match"));
            assertFalse("dispatch_strategy is not correct: ",
                    mm.contains(cres, Modules.dispatch_strategy));
            assertTrue("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute, "attr_strategy"));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jounce"));
            assertFalse("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options));
            assertTrue("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute, "attr_args"));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPENDENCIES));

            //sortkey
            assertFalse("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey));
            assertTrue("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute, "attr_sortkey"));

            //sortorder
            assertFalse("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder));
            assertTrue("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute, "attr_sortorder"));

            //resourcename
            assertFalse("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name));
            assertTrue("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute, "attr_name"));

            //resourcetype
            assertFalse("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type));
            assertTrue("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute, "attr_type"));

            //resourceorder
            assertFalse("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order));
            assertTrue("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute, "attr_relationtype"));

        }

        /**
         * select-dependencies. use property-default elements to default options with attributes and values
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<property-default property=\"opts.threadcount\" from=\"resource.attribute.attr_threadcount\" default=\"3\"/>"
                    + "<property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\" default=\"nodedispatch\"/>"
                    + "<property-default property=\"opts.requirematch\" from=\"resource.attribute.attr_require_match\" default=\"true\"/>"
                    + "<property-default property=\"opts.sortkey\" from=\"resource.attribute.attr_sortkey\" default=\"startup-rank\"/>"
                    + "<property-default property=\"opts.sortorder\" from=\"resource.attribute.attr_sortorder\" default=\"descending\"/>"
                    + "<property-default property=\"opts.relationtype\" from=\"resource.attribute.attr_relationtype\" default=\"service\"/>"
                    + "<property-default property=\"opts.name\" from=\"resource.attribute.attr_name\" default=\"zig\"/>"
                    + "<property-default property=\"opts.type\" from=\"resource.attribute.attr_type\" default=\"Blee\"/>"
                    + "<property-default property=\"opts.args\" from=\"resource.attribute.attr_args\" default=\"x y z\"/>"
                    + "<dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requirematch}\" threadcount=\"${opts.threadcount}\">"
                    + "<command name=\"jounce\"/>"
                    + "<arg line=\"${opts.args}\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"${opts.sortkey}\" sortorder=\"${opts.sortorder}\" relationtype=\"${opts.relationtype}\">"
                    + "<include type=\"${opts.type}\" name=\"${opts.name}\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = mm.getResource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, new Integer(3)));
            assertTrue("dispatch_thread_count_attribute should exist",
                    mm.contains(cres, Modules.dispatch_thread_count_attribute, "attr_threadcount"));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, true));
            assertTrue("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute, "attr_require_match"));
            assertTrue("dispatch_strategy is not correct: ",
                    mm.contains(cres, Modules.dispatch_strategy,"nodedispatch"));
            assertTrue("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute, "attr_strategy"));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jounce"));
            assertTrue("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options,"x y z"));
            assertTrue("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute, "attr_args"));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPENDENCIES));

            //sortkey
            assertTrue("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey,"startup-rank"));
            assertTrue("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute, "attr_sortkey"));

            //sortorder
            assertTrue("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder,"descending"));
            assertTrue("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute, "attr_sortorder"));

            //resourcename
            assertTrue("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name,"zig"));
            assertTrue("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute, "attr_name"));

            //resourcetype
            assertTrue("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type,"Blee"));
            assertTrue("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute, "attr_type"));

            //resourceorder
            assertTrue("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order,"service"));
            assertTrue("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute, "attr_relationtype"));
        }
        /**
         * select-dependencies. use  command-level option properties for the value of options
         */
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //basic workflow command
            Document d1 = getDoc(
                    BASIC_DOC_START
                    + BASIC_DOC_CONTENT
                    + "<commands>"
                    + "<command name=\"bob\" command-type=\"DispatchCommand\" description=\"a test command\">"
                    + "<dispatch-command strategy=\"${opts.param1}\" requirematch=\"true\" threadcount=\"3\">"
                    + "<command name=\"jounce\"/>"
                    + "<arg line=\"${opts.param4}\"/>"
                    + "<contexts>"
                    + "<select-dependencies sortkey=\"${opts.param5}\" sortorder=\"${opts.param6}\" relationtype=\"${opts.param7}\">"
                    + "<include type=\"${opts.param8}\" name=\"${opts.param9}\" />"
                    + "</select-dependencies>"
                    + "</contexts>"
                    + "</dispatch-command>"
                    + "<opts>"
                    + "  <opt parameter=\"param2\" description=\"the installation root\" required=\"true\" property=\"opts.param2\" type=\"string\" default=\"some default\"/>" 
                    + "</opts>"
                    + "</command>"
                    + "</commands>"
                    + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            assertTrue(tm.size() > 0);
            assertTrue(mm.size() > 0);
            String cmdUri = testCommandNS + "bob";

            Resource cres = mm.getResource(cmdUri);
            Resource mres = resource(testModuleNS + "Test");
            assertStatement(mm, mres, Modules.commands, cres);

            //threadcount default=1
            assertTrue("thread_count is not correct",
                    mm.contains(cres, Modules.thread_count, "3"));
            assertFalse("dispatch_thread_count_attribute should exist",
                    mm.contains(cres, Modules.dispatch_thread_count_attribute));
            assertTrue("dispatch_require_match is not correct",
                    mm.contains(cres, Modules.dispatch_require_match, Boolean.TRUE));
            assertFalse("dispatch_require_match_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_require_match_attribute ));
            assertTrue("dispatch_strategy is not correct: ",
                    mm.contains(cres, Modules.dispatch_strategy,"${opts.param1}"));
            assertFalse("dispatch_strategy_attribute should not exist",
                    mm.contains(cres, Modules.dispatch_strategy_attribute));
            assertTrue("dispatch_command is not correct",
                    mm.contains(cres, Modules.dispatch_command, "jounce"));
            assertTrue("dispatch_options is not correct",
                    mm.contains(cres, Modules.dispatch_options,"${opts.param4}"));
            assertFalse("dispatch_options_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_options_attribute));

            //select-deployments
            assertTrue("dispatch_target_type is not correct",
                    mm.contains(cres, Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPENDENCIES));

            //sortkey
            assertTrue("dispatch_sortkey is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey,"${opts.param5}"));
            assertFalse("dispatch_sortkey_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortkey_attribute));

            //sortorder
            assertTrue("dispatch_sortorder is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder,"${opts.param6}"));
            assertFalse("dispatch_sortorder_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_sortorder_attribute));

            //resourcename
            assertTrue("dispatch_resource_name is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name,"${opts.param9}"));
            assertFalse("dispatch_resource_name_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_name_attribute));

            //resourcetype
            assertTrue("dispatch_resource_type is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type,"${opts.param8}"));
            assertFalse("dispatch_resource_type_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_type_attribute));

            //resourceorder
            assertTrue("dispatch_resource_order is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order,"${opts.param7}"));
            assertFalse("dispatch_resource_order_attribute is not correct",
                    mm.contains(cres, Modules.dispatch_resource_order_attribute));
        }
    }
    
    /**
     * test the workflow subelement of a workflow command
     *
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfWorkflowCommandWorkflowRdf() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //basic workflow command
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\">"
            + "<workflow>"
            + " <command name=\"A\"/>"
            + "</workflow>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        String cmdUri = testCommandNS + "bob";

        Resource cres = resource(cmdUri);
        Resource mres = resource(testModuleNS + "Test");
        RDFNode wfnode = mm.getResource(cmdUri).getRequiredProperty(Modules.workflow_commands).getObject();
        Resource wfcmds = (Resource) wfnode.as(Resource.class);
        Seq wfseq = (Seq) wfcmds.as(Seq.class);
        assertEquals("workflow_commands Seq is wrong size: " + wfseq.size(), wfseq.size(), 1);
        RDFNode subcmd = wfseq.getObject(1);
        assertNotNull(subcmd);
        assertTrue("workflow subcommand entry is not a literal", subcmd.isLiteral());
        Literal l = (Literal) subcmd.as(Literal.class);
        assertEquals("Literal is not correct value in workflow subcommand: " + l, l.getString(), "A");

        //URI workflow command
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"fail\">"
            + "<workflow>"
            + " <command uri=\"A\"/>"
            + "</workflow>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        wfseq = mm.getResource(cmdUri).getRequiredProperty(Modules.workflow_commands).getSeq();
        subcmd = wfseq.getObject(1);
        assertTrue("sub command is not resource", subcmd.isResource());
        Resource subres = (Resource) subcmd.as(Resource.class);
        assertEquals("sub command has incorrect URI: " + subres.getURI(), subres.getURI(), "A");

        //Workflow sequence order is correct.
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"fail\">"
            + "<workflow>"
            + " <command name=\"A\"/>"
            + " <command uri=\"B\"/>"
            + " <command name=\"C\"/>"
            + " <command uri=\"D\"/>"
            + " <command name=\"E\"/>"
            + " <command uri=\"F\"/>"
            + " <command name=\"G\"/>"
            + " <command uri=\"H\"/>"
            + "</workflow>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        wfseq = mm.getResource(cmdUri).getRequiredProperty(Modules.workflow_commands).getSeq();
        int c = 1;
        assertEquals("Incorrect command in workflow sequence", wfseq.getLiteral(c++).getString(), "A");
        assertEquals("Incorrect command in workflow sequence", wfseq.getResource(c++).getURI(), "B");
        assertEquals("Incorrect command in workflow sequence", wfseq.getLiteral(c++).getString(), "C");
        assertEquals("Incorrect command in workflow sequence", wfseq.getResource(c++).getURI(), "D");
        assertEquals("Incorrect command in workflow sequence", wfseq.getLiteral(c++).getString(), "E");
        assertEquals("Incorrect command in workflow sequence", wfseq.getResource(c++).getURI(), "F");
        assertEquals("Incorrect command in workflow sequence", wfseq.getLiteral(c++).getString(), "G");
        assertEquals("Incorrect command in workflow sequence", wfseq.getResource(c++).getURI(), "H");

    }

    public void testXmlToRdfWorkflowCommandRdf() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //basic workflow command
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\">"
            + "<workflow/>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        String cmdUri = testCommandNS + "bob";

        Resource cres = resource(cmdUri);
        Resource mres = resource(testModuleNS + "Test");
        assertStatement(mm, mres, Modules.commands, cres);

        assertTrue(mm.contains(cres, Modules.workflow_commands));
        RDFNode wfnode = mm.getResource(cmdUri).getRequiredProperty(Modules.workflow_commands).getObject();
        assertTrue("Workflow_comands object is not a resource", wfnode.isResource());
        Resource wfcmds = (Resource) wfnode.as(Resource.class);
        assertStatement(mm, wfcmds, RDF.type, RDF.Seq);
        assertTrue(wfcmds.canAs(Seq.class));
        Seq wfseq = (Seq) wfcmds.as(Seq.class);
        assertEquals("Workflow Seq is wrong size: " + wfseq.size(), wfseq.size(), 0);

        //error-handler-type attribute
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"fail\">"
            + "<workflow/>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertStatement(mm, cres, Modules.error_handler_type, "FAIL");

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"ignore\">"
            + "<workflow/>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertStatement(mm, cres, Modules.error_handler_type, "IGNORE");

        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"handler\">"
            + "<workflow/>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertStatement(mm, cres, Modules.error_handler_type, "HANDLER");

        //invalid error-handler-type attribute
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"monkey\">"
            + "<workflow/>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("Document parsing should have failed.");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith(
                           "error-handler-type attribute must be either ignore, handler, or fail"));
        }

        //error handler content
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"handler\">"
            + "<error-handler>"
            + "<prompt>prompt text</prompt>"
            + "<command name=\"hello\"/>"
            + "<report>report text</report>"
            + "<notify email=\"email@notify\">"
            + "<message-file>messagefilepath</message-file>"
            + "<subject>notify subject</subject>"
            + "</notify>"
            + "</error-handler>"
            + "<workflow/>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertStatement(mm, cres, Modules.error_handler_type, "HANDLER");
        assertStatement(mm, cres, Modules.error_handler_prompt_message, "prompt text");
        assertStatement(mm, cres, Modules.error_handler_command, "hello");
        assertStatement(mm, cres, Modules.error_handler_report_message, "report text");
        assertStatement(mm, cres, Modules.error_handler_notify_email, "email@notify");
        assertStatement(mm, cres, Modules.error_handler_notify_messagefile, "messagefilepath");
        assertStatement(mm, cres, Modules.error_handler_notify_subject, "notify subject");

        //success handler
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" command-type=\"WorkflowCommand\" description=\"a test command\" error-handler-type=\"handler\">"
            + "<success-handler notify-email=\"email@success\">"
            + "<notify-message-file>success messagefilepath</notify-message-file>"
            + "<notify-subject>success notify subject</notify-subject>"
            + "</success-handler>"
            + "<workflow/>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);
        assertStatement(mm, cres, Modules.success_handler_notify_email, "email@success");
        assertStatement(mm, cres, Modules.success_handler_notify_messagefile, "success messagefilepath");
        assertStatement(mm, cres, Modules.success_handler_notify_subject, "success notify subject");

    }

    public void testXmlToRdfShellCommandRdf() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //Shell command
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\">"
            + " <execution-string>a</execution-string>"
            + " <argument-string>b</argument-string>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        String cmdUri = testCommandNS + "bob";

        Resource cres = resource(cmdUri);
        Resource mres = resource(testModuleNS + "Test");
        assertStatement(mm, mres, Modules.commands, cres);

        assertStatement(mm, cres, RDFS.label, "bob");
        assertStatement(mm, cres, RDF.type, Modules.Command);
        assertStatement(mm, cres, Types.executionString, "a");
        assertStatement(mm, cres, Types.argumentString, "b");
        assertStatement(mm, cres, RDFS.comment, "");
        assertStatement(mm, cres, Modules.daemonize_execution, "false");

        //modify attributes
        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" daemonized=\"true\">"
            + " <execution-string>a</execution-string>"
            + " <argument-string>b</argument-string>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        assertStatement(mm, cres, Modules.daemonize_execution, "true");


        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<commands>"
            + "<command name=\"bob\" daemonized=\"true\" description=\"a test command\">"
            + " <execution-string>a</execution-string>"
            + " <argument-string>b</argument-string>"
            + "</command>"
            + "</commands>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        assertStatement(mm, cres, RDFS.comment, "a test command");

    }

    public void testXmlToRdfCommandRequiredElements() throws DocumentException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //try empty commands element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands/>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //try basic shell command element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + BASIC_SHELL_COMMAND
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }
        //shell command: remove name attribute
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + "<command XXXnameXXX=\"bob\">"
                + " <execution-string>a</execution-string>"
                + " <argument-string>b</argument-string>"
                + "</command>"
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("name attribute required"));
        }
        //shell command: remove execution-string attribute
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + "<command name=\"bob\">"
                + " <XXXXexecution-string>a</XXXXexecution-string>"
                + " <argument-string>b</argument-string>"
                + "</command>"
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("child element execution-string is required"));
        }
        //shell command: remove argument-string attribute
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + "<command name=\"bob\">"
                + " <execution-string>a</execution-string>"
                + " <XXXXargument-string>b</XXXXargument-string>"
                + "</command>"
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("child element argument-string is required"));
        }

        //try basic ant command element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + BASIC_ANT_COMMAND
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //try basic workflow command element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + BASIC_WF_COMMAND
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //remove workflow element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + "<command name=\"bob\" command-type=\"WorkflowCommand\">"
                + "<XXXXworkflow/>"
                + "</command>"
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("workflow element required"));
        }

        //try command-type violations
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<commands>"
                + "<command name=\"bob\" command-type=\"XXXWorkflowCommand\">"
                + "<workflow/>"
                + "</command>"
                + "</commands>"
                + BASIC_DOC_END);

            test2.convertDocument(d1, tm, mm);
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Unexpected command-type: XXXWorkflowCommand"));
        }
    }

    public void testXmlToRdfBasicRequiredElements() throws DocumentException {
        //remove each required element and assert that the exception is thrown

        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();
        //remove name attribute
        try {
            Document d1 = getDoc(
                "<type XXXXnameXXXX=\"Test\" role=\"concrete\" uniqueInstances=\"true\" >"
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage().startsWith("Attribute name required for type element."));
        }

        //remove role attribute
        try {
            Document d1 = getDoc(
                "<type name=\"Test\" XXXXroleXXXX=\"concrete\" uniqueInstances=\"true\" >"
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("Could not find xpath: @role"));
        }
        //remove uniqueInstances attribute
        try {
            Document d1 = getDoc(
                "<type name=\"Test\" role=\"concrete\" XXXXuniqueInstancesXXXX=\"true\" >"
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("Could not find xpath: @uniqueInstances"));
        }
       
        //remove description element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<XXXXdescriptionXXXX>blah</XXXXdescriptionXXXX>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("Could not find xpath: description"));
        }
        //remove supertype element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<XXXXsupertypeXXXX>"
                + "<typereference name=\"Service\"/>"
                + "</XXXXsupertypeXXXX>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertEquals("Supertype declaration required for type element: supertype/typereference/@name",
                    e.getMessage());
        }
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<XXXXtypereferenceXXXX name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertEquals("Supertype declaration required for type element: supertype/typereference/@name",
                    e.getMessage());
        }
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference XXXXnameXXXX=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertEquals("Supertype declaration required for type element: supertype/typereference/@name",
                    e.getMessage());
        }
        //remove command-settings element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<XXXXcommand-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</XXXXcommand-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings"));
        }
        //remove command-settings/dependency-view element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<XXXXdependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings/dependency-view"));
        }
        //remove command-settings/dependency-view/@children element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view XXXXchildren=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parse completed");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("dependency-view must have children or parents equal to \"true\""));
        }
        //remove command-settings/dependency-view/@proxmity element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" XXXXproximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parsing succeeded");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings/dependency-view/@proximity"));
        }
        //remove command-settings/logger element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<XXXXlogger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parsing succeeded");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings/logger/@name"));
        }
        //remove command-settings/logger/@name element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger XXXXname=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parsing succeeded");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings/logger/@name"));
        }
        //remove command-settings/template-directory element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<XXXXtemplate-directory/>"
                + "<notification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parsing succeeded");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings/template-directory"));
        }
        //remove command-settings/notification element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<XXXXnotification notify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parsing succeeded");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings/notification/@notify"));
        }
        //remove command-settings/notification/@notify element
        try {
            Document d1 = getDoc(
                BASIC_DOC_START
                + "<supertype>"
                + "<typereference name=\"Service\"/>"
                + "</supertype>"
                + "<command-settings>"
                + "<dependency-view children=\"true\" proximity=\"1\"/>"
                + "<logger name=\"Logger\"/>"
                + "<template-directory/>"
                + "<notification XXXXnotify=\"true\"/>"
                + "</command-settings>"
                + "<description>blah</description>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            fail("parsing succeeded");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("Could not find xpath: command-settings/notification/@notify"));
        }
    }

    /**
     * Test the syntax of the &lt;constraints&gt; element.
     *
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfConstraintsSyntax() throws DocumentException, TypeXMLProcessorException {
        Model tm = ModelFactory.createDefaultModel();
        Model mm = ModelFactory.createDefaultModel();

        //empty constraints element is ok
        Document d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "</constraints>"
            + BASIC_DOC_END);
        test2.convertDocument(d1, tm, mm);

        Resource tres = resource(testTypeNS + "Test");


        tm = ModelFactory.createDefaultModel();
        mm = ModelFactory.createDefaultModel();

        //empty dependency-constraint element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint />"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: dependency-constraint is empty");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("kind attribute must be either child or parent"));
        }

        //dependency-constraint element with kind attribute should parse
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint kind=\"child\"/>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //empty dependency-constraint/allowedtypes/typereference element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint  kind=\"child\">"
            + "<allowedtypes>"
            + "<typereference/>"
            + "</allowedtypes>"
            + "</dependency-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: dependency-constraint/allowedtypes/typereference is empty");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("attribute name is required for typereference element"));
        }

        //valid dependency-constraint/allowedtypes/typereference element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint  kind=\"child\">"
            + "<allowedtypes>"
            + "<typereference name=\"A\"/>"
            + "</allowedtypes>"
            + "</dependency-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //valid multiple dependency-constraint/allowedtypes/typereference element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint  kind=\"child\">"
            + "<allowedtypes>"
            + "<typereference name=\"A\"/>"
            + "<typereference name=\"B\"/>"
            + "<typereference name=\"C\"/>"
            + "</allowedtypes>"
            + "</dependency-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //empty dependency-constraint/singletontypes/typereference element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint  kind=\"child\">"
            + "<singletontypes>"
            + "<typereference/>"
            + "</singletontypes>"
            + "</dependency-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: dependency-constraint/singletontypes/typereference is empty");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("attribute name is required for typereference element"));
        }

        //valid dependency-constraint/singletontypes/typereference element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint  kind=\"child\">"
            + "<singletontypes>"
            + "<typereference name=\"A\"/>"
            + "</singletontypes>"
            + "</dependency-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //valid dependency-constraint/singletontypes/typereference element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<dependency-constraint  kind=\"child\">"
            + "<singletontypes>"
            + "<typereference name=\"A\"/>"
            + "<typereference name=\"B\"/>"
            + "<typereference name=\"C\"/>"
            + "</singletontypes>"
            + "</dependency-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        //empty allowedvalue-constraint element
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<allowedvalue-constraint />"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail("parsing should have failed: allowedvalue-constraint is empty");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(),
                       e.getMessage().startsWith("type-property attribute is required"));
        }
        // allowedvalue-constraint element with type-property attribute should parse
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<allowedvalue-constraint type-property=\"package-version\"/>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        // allowedvalue-constraint/allowedvalue element missing value attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<allowedvalue-constraint type-property=\"package-version\">"
            + "<allowedvalue/>" 
            + "</allowedvalue-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            fail(
                "parsing should have failed, value attribute was missing from constraints/allowedvalue-constraint/allowedvalue");
        } catch (TypeXMLProcessorException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith("value attribute is required"));
        }

        // allowedvalue-constraint/allowedvalue element with value attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<allowedvalue-constraint type-property=\"package-version\">"
            + "<allowedvalue value=\"something\"/>"
            + "</allowedvalue-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }

        // allowedvalue-constraint/allowedvalue element with default attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<allowedvalue-constraint type-property=\"package-version\">"
            + "<allowedvalue value=\"something\" default=\"true\"/>"
            + "</allowedvalue-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }
        // allowedvalue-constraint/allowedvalue element with default=false attribute
        d1 = getDoc(
            BASIC_DOC_START
            + BASIC_DOC_CONTENT
            + "<constraints>"
            + "<allowedvalue-constraint type-property=\"package-version\">"
            + "<allowedvalue value=\"something\" default=\"false\"/>"
            + "</allowedvalue-constraint>"
            + "</constraints>"
            + BASIC_DOC_END);
        try {
            test2.convertDocument(d1, tm, mm);
            assertTrue(true);
        } catch (TypeXMLProcessorException e) {
            fail(e.getMessage());
        }
    }

    /**
     * test RDF of child constraints
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfConstraintsChildDependenciesRdf() throws DocumentException, TypeXMLProcessorException {
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //child dependency constraint, single
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"child\">"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "</allowedtypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ores = resource(Protege.getURI() + "Test_resources");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertStatement(tm, ores, Protege.overriddenProperty, Types.resources);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //child dependency constraint, multiple
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"child\">"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "<typereference name=\"CTest\"/>"
                + "<typereference name=\"DTest\"/>"
                + "</allowedtypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ctres = resource(testTypeNS + "CTest");
            Resource dtres = resource(testTypeNS + "DTest");
            Resource ores = resource(Protege.getURI() + "Test_resources");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertStatement(tm, ores, Protege.allowedClasses, ctres);
            assertStatement(tm, ores, Protege.allowedClasses, dtres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, ctres));
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, dtres));
            assertStatement(tm, ores, Protege.overriddenProperty, Types.resources);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //child dependency constraint, enforced
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"child\" enforced=\"true\">"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "</allowedtypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ores = resource(Protege.getURI() + "Test_resources");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertStatement(tm, ores, Protege.overriddenProperty, Types.resources);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "true");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //child dependency constraint, singleton
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"child\" >"
                + "<singletontypes>"
                + "<typereference name=\"BTest\"/>"
                + "</singletontypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ores = resource(Protege.getURI() + "Test_resources");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertStatement(tm, ores, KM.singletonAllowedClasses, btres);
            assertStatement(tm, ores, Protege.overriddenProperty, Types.resources);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //child dependency constraint, singleton and allowed
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"child\" >"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "</allowedtypes>"
                + "<singletontypes>"
                + "<typereference name=\"CTest\"/>"
                + "</singletontypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ctres = resource(testTypeNS + "CTest");
            Resource ores = resource(Protege.getURI() + "Test_resources");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertStatement(tm, ores, Protege.allowedClasses, ctres);
            assertStatement(tm, ores, KM.singletonAllowedClasses, ctres);
            assertStatement(tm, ores, Protege.overriddenProperty, Types.resources);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }

    }

    /**
     * test RDF of parent constraints
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfConstraintsParentDependenciesRdf() throws DocumentException, TypeXMLProcessorException {
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //parent dependency constraint, single
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"parent\">"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "</allowedtypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ores = resource(Protege.getURI() + "Test_referrers");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertStatement(tm, ores, Protege.overriddenProperty, Types.referrers);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //parent dependency constraint, multiple
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"parent\">"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "<typereference name=\"CTest\"/>"
                + "<typereference name=\"DTest\"/>"
                + "</allowedtypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ctres = resource(testTypeNS + "CTest");
            Resource dtres = resource(testTypeNS + "DTest");
            Resource ores = resource(Protege.getURI() + "Test_referrers");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertStatement(tm, ores, Protege.allowedClasses, ctres);
            assertStatement(tm, ores, Protege.allowedClasses, dtres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, ctres));
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, dtres));
            assertStatement(tm, ores, Protege.overriddenProperty, Types.referrers);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //parent dependency constraint, enforced
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"parent\" enforced=\"true\">"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "</allowedtypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ores = resource(Protege.getURI() + "Test_referrers");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertStatement(tm, ores, Protege.overriddenProperty, Types.referrers);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "true");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //parent dependency constraint, singleton
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"parent\" >"
                + "<singletontypes>"
                + "<typereference name=\"BTest\"/>"
                + "</singletontypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ores = resource(Protege.getURI() + "Test_referrers");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertStatement(tm, ores, KM.singletonAllowedClasses, btres);
            assertStatement(tm, ores, Protege.overriddenProperty, Types.referrers);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //parent dependency constraint, singleton and allowed
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"parent\" >"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "</allowedtypes>"
                + "<singletontypes>"
                + "<typereference name=\"CTest\"/>"
                + "</singletontypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ctres = resource(testTypeNS + "CTest");
            Resource ores = resource(Protege.getURI() + "Test_referrers");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.allowedClasses, btres);
            assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
            assertStatement(tm, ores, Protege.allowedClasses, ctres);
            assertStatement(tm, ores, KM.singletonAllowedClasses, ctres);
            assertStatement(tm, ores, Protege.overriddenProperty, Types.referrers);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
        }

    }

    /**
     * test RDF of both child and parent constraints
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfConstraintsBothDependenciesRdf() throws DocumentException, TypeXMLProcessorException {
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //parent dependency constraint, single
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<dependency-constraint kind=\"parent\">"
                + "<allowedtypes>"
                + "<typereference name=\"BTest\"/>"
                + "<typereference name=\"CTest\"/>"
                + "</allowedtypes>"
                + "<singletontypes>"
                + "<typereference name=\"DTest\"/>"
                + "<typereference name=\"ETest\"/>"
                + "</singletontypes>"
                + "</dependency-constraint>"
                + "<dependency-constraint kind=\"child\">"
                + "<allowedtypes>"
                + "<typereference name=\"FTest\"/>"
                + "<typereference name=\"GTest\"/>"
                + "</allowedtypes>"
                + "<singletontypes>"
                + "<typereference name=\"HTest\"/>"
                + "<typereference name=\"ITest\"/>"
                + "</singletontypes>"
                + "</dependency-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource btres = resource(testTypeNS + "BTest");
            Resource ctres = resource(testTypeNS + "CTest");
            Resource dtres = resource(testTypeNS + "DTest");
            Resource etres = resource(testTypeNS + "ETest");
            Resource ftres = resource(testTypeNS + "FTest");
            Resource gtres = resource(testTypeNS + "GTest");
            Resource htres = resource(testTypeNS + "HTest");
            Resource itres = resource(testTypeNS + "ITest");
            {
                Resource ores = resource(Protege.getURI() + "Test_referrers");
                assertStatement(tm, tres, Types.propertyOverride, ores);
                assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
                assertStatement(tm, ores, Protege.domain, tres);
                assertStatement(tm, ores, Protege.overriddenProperty, Types.referrers);
                assertStatement(tm, ores, Types.enforceConstrainedValues, "false");

                //BTest
                assertStatement(tm, ores, Protege.allowedClasses, btres);
                assertFalse(tm.contains(ores, KM.singletonAllowedClasses, btres));
                //CTest
                assertStatement(tm, ores, Protege.allowedClasses, ctres);
                assertFalse(tm.contains(ores, KM.singletonAllowedClasses, ctres));
                //DTest
                assertStatement(tm, ores, Protege.allowedClasses, dtres);
                assertStatement(tm, ores, KM.singletonAllowedClasses, dtres);
                //ETest
                assertStatement(tm, ores, Protege.allowedClasses, etres);
                assertStatement(tm, ores, KM.singletonAllowedClasses, etres);

            }
            {
                Resource ores = resource(Protege.getURI() + "Test_resources");
                assertStatement(tm, tres, Types.propertyOverride, ores);
                assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
                assertStatement(tm, ores, Protege.domain, tres);
                assertStatement(tm, ores, Protege.overriddenProperty, Types.resources);
                assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
                //FTest
                assertStatement(tm, ores, Protege.allowedClasses, ftres);
                assertFalse(tm.contains(ores, KM.singletonAllowedClasses, ftres));
                //GTest
                assertStatement(tm, ores, Protege.allowedClasses, gtres);
                assertFalse(tm.contains(ores, KM.singletonAllowedClasses, gtres));
                //HTest
                assertStatement(tm, ores, Protege.allowedClasses, htres);
                assertStatement(tm, ores, KM.singletonAllowedClasses, htres);
                //ITest
                assertStatement(tm, ores, Protege.allowedClasses, itres);
                assertStatement(tm, ores, KM.singletonAllowedClasses, itres);
            }
        }
    }

    /**
     * test RDF of allowedvalue-constraint elements
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     */
    public void testXmlToRdfConstraintsAllowedValuesRDF() throws DocumentException, TypeXMLProcessorException {
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //allowed value, not enforced, not default
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\">"
                + "<allowedvalue value=\"testvalue1\"/>"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource pres = resource(Types.getURI() + "deployment-basedir");
            Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.overriddenProperty, pres);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
            assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue1"));
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //allowed value,  enforced, not default
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\" enforced=\"true\">"
                + "<allowedvalue value=\"testvalue1\"/>"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource pres = resource(Types.getURI() + "deployment-basedir");
            Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.overriddenProperty, pres);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "true");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
            assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue1"));
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //allowed value, not enforced,  default
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\">"
                + "<allowedvalue value=\"testvalue1\" default=\"true\"/>"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource pres = resource(Types.getURI() + "deployment-basedir");
            Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.overriddenProperty, pres);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
            assertStatement(tm, ores, Protege.defaultValues, "testvalue1");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //allowed value, enforced, default
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\" enforced=\"true\">"
                + "<allowedvalue value=\"testvalue1\" default=\"true\"/>"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource pres = resource(Types.getURI() + "deployment-basedir");
            Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.overriddenProperty, pres);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "true");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
            assertStatement(tm, ores, Protege.defaultValues, "testvalue1");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //allowed value, enforced=false, default
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\" enforced=\"false\">"
                + "<allowedvalue value=\"testvalue1\" default=\"true\"/>"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource pres = resource(Types.getURI() + "deployment-basedir");
            Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.overriddenProperty, pres);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "false");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
            assertStatement(tm, ores, Protege.defaultValues, "testvalue1");
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //allowed value, enforced, default=false
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\" enforced=\"true\">"
                + "<allowedvalue value=\"testvalue1\" default=\"false\"/>"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource pres = resource(Types.getURI() + "deployment-basedir");
            Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.overriddenProperty, pres);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "true");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
            assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue1"));
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //multiple allowedvalues for single property
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\" enforced=\"true\">"
                + "<allowedvalue value=\"testvalue1\" default=\"true\"/>"
                + "<allowedvalue value=\"testvalue2\" default=\"false\"/>"
                + "<allowedvalue value=\"testvalue3\" />"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            Resource pres = resource(Types.getURI() + "deployment-basedir");
            Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
            assertStatement(tm, tres, Types.propertyOverride, ores);
            assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
            assertStatement(tm, ores, Protege.domain, tres);
            assertStatement(tm, ores, Protege.overriddenProperty, pres);
            assertStatement(tm, ores, Types.enforceConstrainedValues, "true");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
            assertStatement(tm, ores, Protege.defaultValues, "testvalue1");
            assertStatement(tm, ores, Protege.allowedValues, "testvalue2");
            assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue2"));
            assertStatement(tm, ores, Protege.allowedValues, "testvalue3");
            assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue3"));
        }
        {
            Model tm = ModelFactory.createDefaultModel();
            Model mm = ModelFactory.createDefaultModel();

            //multiple properties
            Document d1 = getDoc(
                BASIC_DOC_START
                + BASIC_DOC_CONTENT
                + "<constraints>"
                + "<allowedvalue-constraint type-property=\"deployment-basedir\" enforced=\"true\">"
                + "<allowedvalue value=\"testvalue1\" default=\"true\"/>"
                + "<allowedvalue value=\"testvalue2\" default=\"false\"/>"
                + "<allowedvalue value=\"testvalue3\" />"
                + "</allowedvalue-constraint>"
                + "<allowedvalue-constraint type-property=\"os-family\" enforced=\"false\">"
                + "<allowedvalue value=\"testvalue4\" default=\"true\"/>"
                + "<allowedvalue value=\"testvalue5\" default=\"false\"/>"
                + "<allowedvalue value=\"testvalue6\" />"
                + "</allowedvalue-constraint>"
                + "<allowedvalue-constraint type-property=\"test-prop\" >"
                + "<allowedvalue value=\"testvalue7\" default=\"true\"/>"
                + "<allowedvalue value=\"testvalue8\" default=\"false\"/>"
                + "<allowedvalue value=\"testvalue9\" />"
                + "</allowedvalue-constraint>"
                + "</constraints>"
                + BASIC_DOC_END);
            test2.convertDocument(d1, tm, mm);
            Resource tres = resource(testTypeNS + "Test");
            {
                Resource pres = resource(Types.getURI() + "deployment-basedir");
                Resource ores = resource(Protege.getURI() + "Test_deployment-basedir");
                assertStatement(tm, tres, Types.propertyOverride, ores);
                assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
                assertStatement(tm, ores, Protege.domain, tres);
                assertStatement(tm, ores, Protege.overriddenProperty, pres);
                assertStatement(tm, ores, Types.enforceConstrainedValues, "true");

                assertStatement(tm, ores, Protege.allowedValues, "testvalue1");
                assertStatement(tm, ores, Protege.defaultValues, "testvalue1");
                assertStatement(tm, ores, Protege.allowedValues, "testvalue2");
                assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue2"));
                assertStatement(tm, ores, Protege.allowedValues, "testvalue3");
                assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue3"));
            }
            {
                Resource pres = resource(Types.getURI() + "os-family");
                Resource ores = resource(Protege.getURI() + "Test_os-family");
                assertStatement(tm, tres, Types.propertyOverride, ores);
                assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
                assertStatement(tm, ores, Protege.domain, tres);
                assertStatement(tm, ores, Protege.overriddenProperty, pres);
                assertStatement(tm, ores, Types.enforceConstrainedValues, "false");

                assertStatement(tm, ores, Protege.allowedValues, "testvalue4");
                assertStatement(tm, ores, Protege.defaultValues, "testvalue4");
                assertStatement(tm, ores, Protege.allowedValues, "testvalue5");
                assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue5"));
                assertStatement(tm, ores, Protege.allowedValues, "testvalue6");
                assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue6"));
            }
            {
                Resource pres = resource(Types.getURI() + "test-prop");
                Resource ores = resource(Protege.getURI() + "Test_test-prop");
                assertStatement(tm, tres, Types.propertyOverride, ores);
                assertStatement(tm, ores, RDF.type, Protege.OverridingProperty);
                assertStatement(tm, ores, Protege.domain, tres);
                assertStatement(tm, ores, Protege.overriddenProperty, pres);
                assertStatement(tm, ores, Types.enforceConstrainedValues, "false");

                assertStatement(tm, ores, Protege.allowedValues, "testvalue7");
                assertStatement(tm, ores, Protege.defaultValues, "testvalue7");
                assertStatement(tm, ores, Protege.allowedValues, "testvalue8");
                assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue8"));
                assertStatement(tm, ores, Protege.allowedValues, "testvalue9");
                assertFalse(tm.contains(ores, Protege.defaultValues, "testvalue9"));
            }
        }
    }
    public static Document getDoc(String input) throws DocumentException {

        SAXReader reader = new SAXReader();
        Document doc = reader.read(new StringInputStream(input));
        return doc;
    }

    private static Resource resource(String uri) {
        return ResourceFactory.createResource(uri);
    }

    public static void assertStatement(Model m, Resource subject, Property predicate, String node) {
        assertStatement(m, subject, predicate, ResourceFactory.createPlainLiteral(node));
    }
    public static void assertStatement(Model m, Resource subject, Property predicate, boolean bool) {
        Statement stm = ResourceFactory.createStatement(subject, predicate, m.createTypedLiteral(bool));

        assertTrue("Model does not contain statement: " + stm, m.contains(subject,predicate,bool));
    }

    public static void assertStatement(Model m, Resource subject, Property predicate, RDFNode node) {
        Statement stm = ResourceFactory.createStatement(subject, predicate, node);
        assertTrue("Model does not contain statement: " + stm, m.contains(stm));
    }

    protected void setUp() throws Exception {
        test1 = new TypeXMLUtility();
        test2 = new TypeXMLUtility(testModuleNS, testTypeNS, testCommandNS);
    }

    protected void tearDown() throws Exception {
    }

    public static void main(String args[]) {
        junit.textui.TestRunner.run(suite());
    }


}