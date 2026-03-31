package com.controltier.commander.services;
/*
 * Copyright 2008-2010 ControlTier Software, Inc. (http://controltier.org)
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * More information on this software can be found at: http://controltier.org
 *
 */

/*
* JobDefinitionSerializerTest.java
* 
* User: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
* Created: Feb 18, 2010 4:24:37 PM
* $Id$
*/

import com.controltier.ctl.common.context.*;
import com.controltier.ctl.dispatcher.IDispatchedScript;
import com.controltier.ctl.tasks.controller.node.NodeSet;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import org.dom4j.Document;
import org.dom4j.Node;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class JobDefinitionSerializerTest extends TestCase {
    JobDefinitionSerializer jobDefinitionSerializer;
    private static final String TEST_PROJECT = "Depot";
    private static final String TEST_OBJ = "name";
    private static final String TEST_TYPE = "Type";
    private static final String TEST_COMMAND = "command";
    private static final String TEST_USERNAME = "username";

    public JobDefinitionSerializerTest(String name) {
        super(name);
    }

    public static Test suite() {
        return new TestSuite(JobDefinitionSerializerTest.class);
    }

    protected void setUp() throws Exception {
    }

    protected void tearDown() throws Exception {
    }

    public static void main(String args[]) {
        junit.textui.TestRunner.run(suite());
    }
    class testScript implements IDispatchedScript{
        public Map<String, String> getOptions() {
            return null;
        }

        public NodeSet getNodeSet() {
            return null;
        }

        public String getFrameworkProject() {
            return null;
        }

        public boolean hasScript() {
            return false;
        }

        public String getScript() {
            return null;
        }

        public InputStream getScriptAsStream() {
            return null;
        }

        public String getServerScriptFilePath() {
            return null;
        }

        public String[] getArgs() {
            return null;
        }

        public int getLoglevel() {
            return 0;
        }

        public Map<String, Map<String, String>> getDataContext() {
            return null;
        }

    }
    public void testSerializeScript() throws Exception{
        /**
         * project property is null
         */
        final IDispatchedScript simpleCommand_invalid1 = new testScript() {
            public String[] getArgs() {
                return new String[]{"some","shell","command"};
            }
        };

        {
            //test invalid input: no project
            try {
                final Document document = JobDefinitionSerializer.serialize(simpleCommand_invalid1);
                fail("should not have succeeded");
            } catch (IllegalArgumentException e) {
                assertNotNull(e);
                assertEquals("No project is specified", e.getMessage());
            }

        }
        /**
         * Has no script/command/scriptpath
         */
        final IDispatchedScript simpleCommand_invalid2 = new testScript() {
            public String getFrameworkProject() {
                return TEST_PROJECT;
            }

            public String[] getArgs() {
                return new String[0];
            }
        };

        {
            //test invalid input: no command/script/scriptpath
            try {
                final Document document = JobDefinitionSerializer.serialize(simpleCommand_invalid2);
                fail("should not have succeeded");
            } catch (IllegalArgumentException e) {
                assertNotNull(e);
                assertEquals("Dispatched script did not specify a command, script or filepath", e.getMessage());
            }

        }
        /**
         * Basic shell command 
         */
        final IDispatchedScript simpleCommand1 = new testScript() {

            public String getFrameworkProject() {
                return TEST_PROJECT;
            }

            public String[] getArgs() {
                return new String[]{"some","shell","command"};
            }

        };

        {
            //test basic components

            final Document document = JobDefinitionSerializer.serialize(simpleCommand1);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull("expected /joblist/job/name", document.selectSingleNode("/joblist/job/name"));
            assertEquals("ctl-exec commandline job", document.selectSingleNode("/joblist/job/name").getStringValue());
            assertNotNull("expected /joblist/job/description", document.selectSingleNode("/joblist/job/description"));
            assertEquals("ctl-exec commandline job", document.selectSingleNode("/joblist/job/description").getStringValue());
            assertNotNull("expected /joblist/job/loglevel", document.selectSingleNode("/joblist/job/loglevel"));
            assertEquals("ERROR", document.selectSingleNode("/joblist/job/loglevel").getStringValue());

            assertEquals(1, document.selectNodes("/joblist/job/context").size());
            assertNotNull(document.selectSingleNode("/joblist/job/context"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/project"));
            assertEquals(TEST_PROJECT, document.selectSingleNode("/joblist/job/context/project").getStringValue());
            assertNull(document.selectSingleNode("/joblist/job/context/type"));
            assertNull(document.selectSingleNode("/joblist/job/context/object"));
            assertNull(document.selectSingleNode("/joblist/job/context/command"));
            assertNotNull(document.selectSingleNode("/joblist/job/dispatch"));
            assertNotNull(document.selectSingleNode("/joblist/job/dispatch/threadcount"));
            assertEquals("1",document.selectSingleNode("/joblist/job/dispatch/threadcount").getText());
            assertNotNull(document.selectSingleNode("/joblist/job/dispatch/keepgoing"));
            assertEquals("false", document.selectSingleNode("/joblist/job/dispatch/keepgoing").getText());
        }
        /**
         * Basic shell command, set threadcount=3, keepgoing=true
         */
        final IDispatchedScript simpleCommand2 = new testScript() {
            private NodeSet nset;
            public NodeSet getNodeSet() {
                if(null==nset){
                    nset=new NodeSet();
                    nset.setKeepgoing(true);
                    nset.setThreadCount(3);
                }
                return nset;
            }

            public String getFrameworkProject() {
                return TEST_PROJECT;
            }
            public String[] getArgs() {
                return new String[]{"some","shell","command"};
            }
        };

        {
            //test threadcount/keepgoing change

            final Document document = JobDefinitionSerializer.serialize(simpleCommand2);
            assertNotNull(document.selectSingleNode("/joblist/job/dispatch"));
            assertNotNull(document.selectSingleNode("/joblist/job/dispatch/threadcount"));
            assertEquals("3", document.selectSingleNode("/joblist/job/dispatch/threadcount").getText());
            assertNotNull(document.selectSingleNode("/joblist/job/dispatch/keepgoing"));
            assertEquals("true", document.selectSingleNode("/joblist/job/dispatch/keepgoing").getText());
        }

        
        {
            //test simple shell command

            final Document document = JobDefinitionSerializer.serialize(simpleCommand1);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull(document.selectSingleNode("/joblist/job/exec"));
            assertEquals("some shell command", document.selectSingleNode("/joblist/job/exec").getText());
            assertNull(document.selectSingleNode("/joblist/job/script"));
            assertNull(document.selectSingleNode("/joblist/job/scriptfile"));
            assertNull(document.selectSingleNode("/joblist/job/scriptargs"));
        }

        {
            IDispatchedScript script = new testScript() {

                public String getFrameworkProject() {
                    return TEST_PROJECT;
                }

                public String getScript() {
                    return "#!/bin/bash\n"
                           + "\n"
                           + "echo this is a test\n"
                           + "uptime\n";
                }

                public String[] getArgs() {
                    return new String[0];
                }
            };

            //test simple script with no args

            final Document document = JobDefinitionSerializer.serialize(script);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNull(document.selectSingleNode("/joblist/job/exec"));
            assertNotNull(document.selectSingleNode("/joblist/job/script"));
            assertEquals("#!/bin/bash\n"
                         + "\n"
                         + "echo this is a test\n"
                         + "uptime\n", document.selectSingleNode("/joblist/job/script").getText());
            assertNull(document.selectSingleNode("/joblist/job/scriptfile"));
            assertNull(document.selectSingleNode("/joblist/job/scriptargs"));
        }
        {
            IDispatchedScript script = new testScript() {
                public String getFrameworkProject() {
                    return TEST_PROJECT;
                }

                public String getScript() {
                    return "#!/bin/bash\n"
                           + "\n"
                           + "echo this is a test\n"
                           + "uptime\n";
                }

                public String[] getArgs() {
                    return new String[]{"this","is","args"};
                }
            };

            //test simple script with args

            final Document document = JobDefinitionSerializer.serialize(script);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNull(document.selectSingleNode("/joblist/job/exec"));
            assertNotNull(document.selectSingleNode("/joblist/job/script"));
            assertEquals("#!/bin/bash\n"
                         + "\n"
                         + "echo this is a test\n"
                         + "uptime\n", document.selectSingleNode("/joblist/job/script").getText());
            assertNull(document.selectSingleNode("/joblist/job/scriptfile"));
            assertEquals("this is args", document.selectSingleNode("/joblist/job/scriptargs").getText());
        }
        {
            IDispatchedScript script = new testScript() {

                public String getFrameworkProject() {
                    return TEST_PROJECT;
                }

                public String getServerScriptFilePath() {
                    return "/usr/local/scripts/test1.sh";
                }

                public String[] getArgs() {
                    return new String[0];
                }
            };
            //test simple script file with no Args

            final Document document = JobDefinitionSerializer.serialize(script);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNull(document.selectSingleNode("/joblist/job/exec"));
            assertNull(document.selectSingleNode("/joblist/job/script"));
            assertNotNull(document.selectSingleNode("/joblist/job/scriptfile"));
            assertEquals("/usr/local/scripts/test1.sh", document.selectSingleNode("/joblist/job/scriptfile").getText());
            assertNull(document.selectSingleNode("/joblist/job/scriptargs"));
        }
        {
            IDispatchedScript script = new testScript() {

                public String getFrameworkProject() {
                    return TEST_PROJECT;
                }

                public String getServerScriptFilePath() {
                    return "/usr/local/scripts/test1.sh";
                }

                public String[] getArgs() {
                    return new String[]{"-this","arg","-is","here"};
                }

            };
            //test \ script file with Args

            final Document document = JobDefinitionSerializer.serialize(script);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNull(document.selectSingleNode("/joblist/job/exec"));
            assertNull(document.selectSingleNode("/joblist/job/script"));
            assertNotNull(document.selectSingleNode("/joblist/job/scriptfile"));
            assertEquals("/usr/local/scripts/test1.sh", document.selectSingleNode("/joblist/job/scriptfile").getText());
            assertNotNull("expected not null scriptargs",document.selectSingleNode("/joblist/job/scriptargs"));
            assertEquals("-this arg -is here", document.selectSingleNode("/joblist/job/scriptargs").getText());
        }
    }

    public void testSerialize() throws Exception {
        try {
            JobDefinitionSerializer.serialize((IExecutionContext)null);
            fail("should fail null input");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
        try {
            JobDefinitionSerializer.serialize((IDispatchedScript)null);
            fail("should fail null input");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }

        final FrameworkProjectContext projContext = ObjectContext.create(TEST_PROJECT);
        final ExecutionContext context = ExecutionContext.create(
            ObjectContext.create(TEST_OBJ, TEST_TYPE, projContext),
            CommandContext.create(TEST_COMMAND, TEST_TYPE, projContext),
            UserContext.create(TEST_USERNAME));
        {
            //test without args or nodefilters

            final Document document = JobDefinitionSerializer.serialize(context);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull("expected /joblist/job/name", document.selectSingleNode("/joblist/job/name"));
            assertEquals("ctl commandline job", document.selectSingleNode("/joblist/job/name").getStringValue());
            assertNotNull("expected /joblist/job/description", document.selectSingleNode("/joblist/job/description"));
            assertEquals("ctl commandline job", document.selectSingleNode("/joblist/job/description").getStringValue());
            assertNotNull("expected /joblist/job/loglevel", document.selectSingleNode("/joblist/job/loglevel"));
            assertEquals("ERROR", document.selectSingleNode("/joblist/job/loglevel").getStringValue());

            assertEquals(1,document.selectNodes("/joblist/job/context").size());
            assertNotNull(document.selectSingleNode("/joblist/job/context"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/project"));
            assertEquals(TEST_PROJECT,document.selectSingleNode("/joblist/job/context/project").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/type"));
            assertEquals(TEST_TYPE ,document.selectSingleNode("/joblist/job/context/type").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/object"));
            assertEquals(TEST_OBJ,document.selectSingleNode("/joblist/job/context/object").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/command"));
            assertEquals(TEST_COMMAND,document.selectSingleNode("/joblist/job/context/command").getStringValue());
        }
        {
            //change loglevel
            context.setLoglevel(1);

            final Document document = JobDefinitionSerializer.serialize(context);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull("expected /joblist/job/loglevel", document.selectSingleNode("/joblist/job/loglevel"));
            assertEquals("WARN", document.selectSingleNode("/joblist/job/loglevel").getStringValue());

        }
        {
            //change loglevel
            context.setLoglevel(2);

            final Document document = JobDefinitionSerializer.serialize(context);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull("expected /joblist/job/loglevel", document.selectSingleNode("/joblist/job/loglevel"));
            assertEquals("INFO", document.selectSingleNode("/joblist/job/loglevel").getStringValue());

        }
        {
            //change loglevel
            context.setLoglevel(3);

            final Document document = JobDefinitionSerializer.serialize(context);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull("expected /joblist/job/loglevel", document.selectSingleNode("/joblist/job/loglevel"));
            assertEquals("VERBOSE", document.selectSingleNode("/joblist/job/loglevel").getStringValue());

        }
        {
            //change loglevel
            context.setLoglevel(4);

            final Document document = JobDefinitionSerializer.serialize(context);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull("expected /joblist/job/loglevel", document.selectSingleNode("/joblist/job/loglevel"));
            assertEquals("DEBUG", document.selectSingleNode("/joblist/job/loglevel").getStringValue());

        }

        {//add Arg to context, test options serialization
            context.setArgs(new String[]{"-aboolean","-btest","1","-ctest2","philately"});
            final Document document = JobDefinitionSerializer.serialize(context);
            assertNotNull(document);
//            p(document);
            assertNotNull("expected xpath: /joblist/job/context/options",document.selectSingleNode("/joblist/job/context/options"));
            assertNotNull("expected xpath: /joblist/job/context/options/option",document.selectSingleNode("/joblist/job/context/options/option"));
            final List list = document.selectNodes("/joblist/job/context/options/option");
            assertEquals(3, list.size());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[1]/@name"));
            assertEquals("aboolean",document.selectSingleNode("/joblist/job/context/options/option[1]/@name").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[1]/@value"));
            assertEquals("true",document.selectSingleNode("/joblist/job/context/options/option[1]/@value").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[2]"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[2]/@name"));
            assertEquals("btest", document.selectSingleNode("/joblist/job/context/options/option[2]/@name").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[2]/@value"));
            assertEquals("1", document.selectSingleNode("/joblist/job/context/options/option[2]/@value").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[3]"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[3]/@name"));
            assertEquals("ctest2", document.selectSingleNode(
                "/joblist/job/context/options/option[3]/@name").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[3]/@value"));
            assertEquals("philately", document.selectSingleNode(
                "/joblist/job/context/options/option[3]/@value").getStringValue());

        }
        {
            //test module context
            final FrameworkProjectContext projContext2 = ObjectContext.create(TEST_PROJECT);
            final ExecutionContext context2 = ExecutionContext.create(
                null,
                CommandContext.create(TEST_COMMAND, TEST_TYPE, projContext2),
                UserContext.create(TEST_USERNAME));

            final Document document = JobDefinitionSerializer.serialize(context2);
//            p(document);

            assertNotNull(document);
            assertEquals("incorrect root element", "joblist", document.getRootElement().getName());
            final List jobs = document.selectNodes("/joblist/job");
            assertNotNull("missing /joblist/job element", jobs);
            assertEquals("wrong size for /joblist/job", 1, jobs.size());

            assertNotNull("expected /joblist/job/name", document.selectSingleNode("/joblist/job/name"));
            assertEquals("ctl commandline job", document.selectSingleNode("/joblist/job/name").getStringValue());
            assertNotNull("expected /joblist/job/description", document.selectSingleNode("/joblist/job/description"));
            assertEquals("ctl commandline job", document.selectSingleNode("/joblist/job/description").getStringValue());
            assertNotNull("expected /joblist/job/loglevel", document.selectSingleNode("/joblist/job/loglevel"));
            assertEquals("ERROR", document.selectSingleNode("/joblist/job/loglevel").getStringValue());

            assertEquals(1, document.selectNodes("/joblist/job/context").size());
            assertNotNull(document.selectSingleNode("/joblist/job/context"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/project"));
            assertEquals(TEST_PROJECT, document.selectSingleNode("/joblist/job/context/project").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/type"));
            assertEquals(TEST_TYPE, document.selectSingleNode("/joblist/job/context/type").getStringValue());
            assertNull(document.selectSingleNode("/joblist/job/context/object"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/command"));
            assertEquals(TEST_COMMAND, document.selectSingleNode("/joblist/job/context/command").getStringValue());
        }

        {//add Arg to context, test options serialization
            final FrameworkProjectContext projContext2 = ObjectContext.create(TEST_PROJECT);
            final ExecutionContext context2 = ExecutionContext.create(
                null,
                CommandContext.create(TEST_COMMAND, TEST_TYPE, projContext2),
                UserContext.create(TEST_USERNAME));

            context2.setArgs(new String[]{"-aboolean", "-btest", "1", "-ctest2", "philately"});
            final Document document = JobDefinitionSerializer.serialize(context2);
            assertNotNull(document);
//            p(document);
            assertNotNull("expected xpath: /joblist/job/context/options", document.selectSingleNode(
                "/joblist/job/context/options"));
            assertNotNull("expected xpath: /joblist/job/context/options/option", document.selectSingleNode(
                "/joblist/job/context/options/option"));
            final List list = document.selectNodes("/joblist/job/context/options/option");
            assertEquals(3, list.size());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[1]/@name"));
            assertEquals("aboolean", document.selectSingleNode(
                "/joblist/job/context/options/option[1]/@name").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[1]/@value"));
            assertEquals("true", document.selectSingleNode(
                "/joblist/job/context/options/option[1]/@value").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[2]"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[2]/@name"));
            assertEquals("btest", document.selectSingleNode(
                "/joblist/job/context/options/option[2]/@name").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[2]/@value"));
            assertEquals("1", document.selectSingleNode(
                "/joblist/job/context/options/option[2]/@value").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[3]"));
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[3]/@name"));
            assertEquals("ctest2", document.selectSingleNode(
                "/joblist/job/context/options/option[3]/@name").getStringValue());
            assertNotNull(document.selectSingleNode("/joblist/job/context/options/option[3]/@value"));
            assertEquals("philately", document.selectSingleNode(
                "/joblist/job/context/options/option[3]/@value").getStringValue());

        }
        {
            NodeSet nodeset = new NodeSet();
            //add empty NodeSet to context
            final NodeSet.Include include = nodeset.createInclude();
            final NodeSet.Exclude exclude = nodeset.createExclude();
            context.setNodeSet(nodeset);
            final Document document = JobDefinitionSerializer.serialize(context);
            assertNotNull(document);
//            p(document);
            final Node filters = document.selectSingleNode("/joblist/job/nodefilters");
            assertNull("unexpected xpath: /joblist/job/nodefilters", filters);
        }
        {
            NodeSet nodeset = new NodeSet();
            //add include filters
            final NodeSet.Exclude exclude = nodeset.createExclude();
            final NodeSet.Include include = nodeset.createInclude();
            include.setHostname("testhostname");
            include.setName("testname");
            include.setType("testtype");
            include.setTags("testtags");
            include.setOsarch("testosarch");
            include.setOsfamily("testosfamily");
            include.setOsname("testosname");
            include.setOsversion("testosversion");
            context.setNodeSet(nodeset);
            final Document document = JobDefinitionSerializer.serialize(context);
            assertNotNull(document);
//            p(document);
            final Node filters = document.selectSingleNode("/joblist/job/nodefilters");
            assertNotNull("expected xpath: /joblist/job/nodefilters", filters);
            assertEquals("true", filters.selectSingleNode("@excludeprecedence").getStringValue());
            assertNull(filters.selectSingleNode("exclude"));
            assertNotNull(filters.selectSingleNode("include"));
            assertNotNull(filters.selectSingleNode("include/hostname"));
            assertEquals("testhostname",filters.selectSingleNode("include/hostname").getStringValue());
            assertNotNull(filters.selectSingleNode("include/name"));
            assertEquals("testname",filters.selectSingleNode("include/name").getStringValue());
            assertNotNull(filters.selectSingleNode("include/type"));
            assertEquals("testtype",filters.selectSingleNode("include/type").getStringValue());
            assertNotNull(filters.selectSingleNode("include/tags"));
            assertEquals("testtags",filters.selectSingleNode("include/tags").getStringValue());
            assertNotNull(filters.selectSingleNode("include/os-arch"));
            assertEquals("testosarch",filters.selectSingleNode("include/os-arch").getStringValue());
            assertNotNull(filters.selectSingleNode("include/os-family"));
            assertEquals("testosfamily",filters.selectSingleNode("include/os-family").getStringValue());
            assertNotNull(filters.selectSingleNode("include/os-name"));
            assertEquals("testosname",filters.selectSingleNode("include/os-name").getStringValue());
            assertNotNull(filters.selectSingleNode("include/os-version"));
            assertEquals("testosversion",filters.selectSingleNode("include/os-version").getStringValue());
        }
        {
            NodeSet nodeset = new NodeSet();
            //add include filters
            final NodeSet.Exclude exclude = nodeset.createExclude();
            final NodeSet.Include include = nodeset.createInclude();
            exclude.setHostname("testhostname");
            exclude.setName("testname");
            exclude.setType("testtype");
            exclude.setTags("testtags");
            exclude.setOsarch("testosarch");
            exclude.setOsfamily("testosfamily");
            exclude.setOsname("testosname");
            exclude.setOsversion("testosversion");
            context.setNodeSet(nodeset);
            final Document document = JobDefinitionSerializer.serialize(context);
            assertNotNull(document);
//            p(document);
            final Node filters = document.selectSingleNode("/joblist/job/nodefilters");
            assertNotNull("expected xpath: /joblist/job/nodefilters", filters);
            assertEquals("true", filters.selectSingleNode("@excludeprecedence").getStringValue());
            assertNull(filters.selectSingleNode("include"));
            assertNotNull(filters.selectSingleNode("exclude"));
            assertNotNull(filters.selectSingleNode("exclude/hostname"));
            assertEquals("testhostname",filters.selectSingleNode("exclude/hostname").getStringValue());
            assertNotNull(filters.selectSingleNode("exclude/name"));
            assertEquals("testname",filters.selectSingleNode("exclude/name").getStringValue());
            assertNotNull(filters.selectSingleNode("exclude/type"));
            assertEquals("testtype",filters.selectSingleNode("exclude/type").getStringValue());
            assertNotNull(filters.selectSingleNode("exclude/tags"));
            assertEquals("testtags",filters.selectSingleNode("exclude/tags").getStringValue());
            assertNotNull(filters.selectSingleNode("exclude/os-arch"));
            assertEquals("testosarch",filters.selectSingleNode("exclude/os-arch").getStringValue());
            assertNotNull(filters.selectSingleNode("exclude/os-family"));
            assertEquals("testosfamily",filters.selectSingleNode("exclude/os-family").getStringValue());
            assertNotNull(filters.selectSingleNode("exclude/os-name"));
            assertEquals("testosname",filters.selectSingleNode("exclude/os-name").getStringValue());
            assertNotNull(filters.selectSingleNode("exclude/os-version"));
            assertEquals("testosversion",filters.selectSingleNode("exclude/os-version").getStringValue());
        }
    }

    private static void p(Document document) throws IOException {
        OutputFormat format = OutputFormat.createPrettyPrint();
        XMLWriter writer = new XMLWriter(System.err, format);
        writer.write(document);
        writer.flush();
    }
}