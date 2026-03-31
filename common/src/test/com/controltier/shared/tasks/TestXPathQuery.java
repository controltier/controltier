package com.controltier.shared.tasks;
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
* TestXPathQuery.java
* 
* User: greg
* Created: Jul 3, 2009 1:47:47 PM
* $Id$
*/

import junit.framework.*;
import com.controltier.shared.tasks.XPathQuery;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;

import java.io.*;

public class TestXPathQuery extends TestCase {

    private static final String xml1 = "<a>\n"
                                       + "    <b>\n"
                                       + "        <c>c content</c>\n"
                                       + "        <d v=\"vcontent1\">d content1</d>\n"
                                       + "        <d v=\"vcontent2\">d content2</d>\n"
                                       + "        <d v=\"vcontent3\">d content3</d>\n"
                                       + "    </b>\n"
                                       + "    <e f=\"f attribute content\"/>\n"
                                       + "</a>";
    private File testxmlfile;
    public TestXPathQuery(String name) {
        super(name);
    }

    public static Test suite() {
        return new TestSuite(TestXPathQuery.class);
    }

    protected void setUp() throws Exception {
        testxmlfile = File.createTempFile(TestXPathQuery.class.getName(), "test.xml");
        try {
            OutputStreamWriter ow = new OutputStreamWriter(new FileOutputStream(testxmlfile));
            ow.write(xml1);
            ow.close();
        } catch (IOException e) {
            throw new Exception("failed to write temp xml file: " + testxmlfile.getAbsolutePath());
        }

    }

    protected void tearDown() throws Exception {
        testxmlfile.delete();
    }

    public static void main(String args[]) {
        junit.textui.TestRunner.run(suite());
    }


    public void testExecuteFailure() throws Exception {
        XPathQuery xPathQuery=new XPathQuery();

        try {
            //missing properties
            xPathQuery.execute();
            fail("Should have thrown an Exception");
        }
        catch (BuildException ex) {
            assertTrue(ex.getMessage().indexOf("xmldocument is missing or the file") >= 0);
        }
        try {
            xPathQuery.setXmldocument(new File("bogus.xml"));
            //missing file
            xPathQuery.execute();
            fail("Should have thrown an Exception");
        }
        catch (BuildException ex) {
            assertTrue(ex.getMessage().indexOf("xmldocument is missing or the file") >= 0);
        }
        try {
            xPathQuery.setXmldocument(testxmlfile);
            //missing xpath
            xPathQuery.execute();
            fail("Should have thrown an Exception");
        }
        catch (BuildException ex) {
            assertTrue(ex.getMessage().indexOf("xpath is missing") >= 0);
        }
        try {
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setXpath("a");
            //missing resultproperty
            xPathQuery.execute();
            fail("Should have thrown an Exception");
        }
        catch (BuildException ex) {
            assertTrue(ex.getMessage().indexOf("resultproperty is missing") >= 0);
        }

    }
    public void testExecute() throws Exception{

        //test unmatched result
        {
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);

            try {
                xPathQuery.setXmldocument(testxmlfile);
                xPathQuery.setXpath("z");
                xPathQuery.setResultproperty("TestXPathQuery.out");
                xPathQuery.execute();
                fail("Should have thrown an Exception");
            }
            catch (BuildException ex) {
                assertTrue(ex.getMessage().indexOf("Xpath query had no matches") >= 0);
            }
        }
        //test unmatched result, failIfUnmatched=false
        {
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);

            try {
                xPathQuery.setXmldocument(testxmlfile);
                xPathQuery.setXpath("z");
                xPathQuery.setResultproperty("TestXPathQuery.out");
                xPathQuery.setFailIfUnmatched(false);
                xPathQuery.execute();
                assertNull("resultproperty should be unset if unmatched", p.getProperty("TestXPathQuery.out"));
            }
            catch (BuildException ex) {
                fail("Should not have thrown an Exception");

            }
        }
        {
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");

            //basic pass test
            xPathQuery.setXpath("a");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
        }
        //element node tests
        {
            // node context selection with single match
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setXpath("a/b/c");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("c content",p.getProperty("TestXPathQuery.out"));
        }

        {
            // node context selection with multiple match, failIfMultiple=false, listMultiple=false
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setXpath("a/b/d");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("d content1", p.getProperty("TestXPathQuery.out"));
        }
        {
            // node context selection with multiple match, failIfMultiple=true, listMultiple=false
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setFailIfMultipleMatches(true);
            xPathQuery.setXpath("a/b/d");
            try{
                xPathQuery.execute();
                fail("Should have thrown an exception");
            } catch (BuildException e) {
                assertTrue(e.getMessage().indexOf("Xpath query matched multiple nodes") >= 0);
            }
        }
        {
            // node context selection with multiple match, failIfMultiple=false, listMultiple=true
            //default delimiter=,
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setFailIfMultipleMatches(false);
            xPathQuery.setListMultipleMatches(true);
            xPathQuery.setXpath("a/b/d");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("d content1,d content2,d content3", p.getProperty("TestXPathQuery.out"));
        }
        {
            // node context selection with multiple match, failIfMultiple=false, listMultiple=true
            //set delimiter=;
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setFailIfMultipleMatches(false);
            xPathQuery.setListMultipleMatches(true);
            xPathQuery.setDelimiter(";");
            xPathQuery.setXpath("a/b/d");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("d content1;d content2;d content3", p.getProperty("TestXPathQuery.out"));
        }

        // attribute node tests

        {
            // attribute context selection with single match
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setXpath("a/e/@f");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("f attribute content", p.getProperty("TestXPathQuery.out"));
        }

        {
            // attribute context selection with multiple match, failIfMultiple=false, listMultiple=false
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setXpath("a/b/d/@v");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("vcontent1", p.getProperty("TestXPathQuery.out"));
        }
        {
            // attribute context selection with multiple match, failIfMultiple=true, listMultiple=false
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setFailIfMultipleMatches(true);
            xPathQuery.setXpath("a/b/d/@v");
            try {
                xPathQuery.execute();
                fail("Should have thrown an exception");
            } catch (BuildException e) {
                assertTrue(e.getMessage().indexOf("Xpath query matched multiple nodes") >= 0);
            }
        }
        {
            // attribute context selection with multiple match, failIfMultiple=false, listMultiple=true
            //default delimiter=,
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setFailIfMultipleMatches(false);
            xPathQuery.setListMultipleMatches(true);
            xPathQuery.setXpath("a/b/d/@v");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("vcontent1,vcontent2,vcontent3", p.getProperty("TestXPathQuery.out"));
        }
        {
            // attribute context selection with multiple match, failIfMultiple=false, listMultiple=true
            //set delimiter=;
            Project p = new Project();
            XPathQuery xPathQuery = new XPathQuery();
            xPathQuery.setProject(p);
            xPathQuery.setXmldocument(testxmlfile);
            xPathQuery.setResultproperty("TestXPathQuery.out");
            xPathQuery.setFailIfMultipleMatches(false);
            xPathQuery.setListMultipleMatches(true);
            xPathQuery.setDelimiter(";");
            xPathQuery.setXpath("a/b/d/@v");
            xPathQuery.execute();
            assertNotNull(p.getProperty("TestXPathQuery.out"));
            assertEquals("vcontent1;vcontent2;vcontent3", p.getProperty("TestXPathQuery.out"));
        }
    }
}