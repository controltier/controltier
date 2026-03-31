/*
 * Copyright 2010 ControlTier Software, Inc. (http://controltier.org)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.controltier.ctlcenter.execution;
/*
* WorkflowActionTests.java
* 
* User: Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
* Created: Mar 19, 2010 11:24:30 AM
* $Id$
*/

import com.controltier.ctl.common.Framework;
import com.controltier.ctl.common.FrameworkProject;
import com.controltier.ctl.common.Nodes;
import com.controltier.ctl.execution.*;
import com.controltier.ctl.tasks.controller.node.NodeSet;
import com.controltier.ctl.utils.FileUtils;
import com.controltier.ctl.CtlException;
import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import org.apache.tools.ant.BuildListener;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class WorkflowActionTests extends TestCase {
    WorkflowAction workflowAction;
    Framework testFramework;
    private static final String TEST_PROJECT = "TestProject";

    public WorkflowActionTests(String name) {
        super(name);
    }

    public static Test suite() {
        return new TestSuite(WorkflowActionTests.class);
    }

    protected void setUp() throws Exception {
        File ctlbase = new File("target/test-ctl-base");
        ctlbase.mkdirs();
        new File(ctlbase, "modules").mkdir();
        new File(ctlbase, "projects").mkdir();
        new File(ctlbase, "etc").mkdir();
        File props = new File(ctlbase, "etc/framework.properties");
        Properties fwkprops=new Properties();
        final File ctlhome = new File("target/test-ctl-home");
        ctlhome.mkdir();
        new File(ctlhome, "lib/extensions").mkdirs();
        fwkprops.setProperty("ctl.home", ctlhome.getAbsolutePath());
        fwkprops.setProperty("ant.home", new File(ctlhome, "ant-home").getAbsolutePath());
        fwkprops.setProperty("framework.authentication.class", "com.controltier.ctl.authentication.NoAuthentication");
        fwkprops.setProperty("framework.authorization.class", "com.controltier.ctl.authorization.NoAuthorization");
        fwkprops.setProperty("framework.centraldispatcher.classname", "com.controltier.ctl.dispatcher.NoCentralDispatcher");
        fwkprops.setProperty("framework.node.name", "testnode1");
        fwkprops.setProperty("framework.resources.file.name", "resources.xml");
        fwkprops.setProperty("framework.nodes.file.name", "resources.xml");
        final FileOutputStream fileOutputStream = new FileOutputStream(props);
        fwkprops.store(fileOutputStream, "test");
        fileOutputStream.flush();
        fileOutputStream.close();

        testFramework = Framework.getInstance("target/test-ctl-base");

        //create test depot
        File projprops = new File(ctlbase, "etc/project.properties");
        projprops.createNewFile();
        new File(ctlbase, "projects/" + TEST_PROJECT + "/etc").mkdirs();
        File projectNodes = new File(ctlbase, "projects/" + TEST_PROJECT + "/etc/resources.xml");
        final File testnodes = new File("test/unit/com/controltier/ctlcenter/execution/test-nodes.xml");
        FileUtils.copyFileStreams(testnodes, projectNodes);
        final FrameworkProject frameworkProject = testFramework.getFrameworkProjectMgr().createFrameworkProject(
            TEST_PROJECT);
        //create resources.xml with node data

    }

    protected void tearDown() throws Exception {
        File ctlbase = new File("target/test-ctl-base");
        ctlbase.delete();
    }

    public static void main(String args[]) {
        junit.textui.TestRunner.run(suite());
    }


    static class testExecutionService implements ExecutionService {
        List<ExecutionItem> executionItemList = new ArrayList<ExecutionItem>();
        int count = 0;


        public ExecutionResult executeItem(ExecutionItem executionItem) throws ExecutionException {
            this.executionItemList.add(executionItem);
            count++;
            return BaseExecutionResult.createSuccess("TestResult" + count);
        }
    }

    static class failExecutor implements Executor {
        ExecutionItem item;
        ExecutionListener listener;
        ExecutionService service;
        Framework framework;

        public ExecutionResult executeItem(ExecutionItem item, ExecutionListener listener, ExecutionService service,
                                           Framework framework) {
            this.item = item;
            this.listener = listener;
            this.service = service;
            this.framework = framework;
            return BaseExecutionResult.createFailure(new Exception("failed"));
        }
    }

    static interface testExecutionItem extends ExecutionItem {

    }

    static class testWorkflowCmdItem implements IWorkflowCmdItem {
        String returnProperty;
        String ifString;
        String unlessString;
        String equalsString;
        String project;
        String type;
        String name;
        String command;
        String argString;
        String user;
        Boolean nodeKeepgoing = Boolean.FALSE;
        Integer nodeThreadcount;
        String adhocRemoteString;
        String adhocLocalString;
        String adhocFilepath;
        Boolean adhocExecution = Boolean.FALSE;

        public String getReturnProperty() {
            return returnProperty;
        }

        public String getIfString() {
            return ifString;
        }

        public String getUnlessString() {
            return unlessString;
        }

        public String getEqualsString() {
            return equalsString;
        }

        public String getProject() {
            return project;
        }

        public String getType() {
            return type;
        }

        public String getName() {
            return name;
        }

        public String getCommand() {
            return command;
        }

        public String getArgString() {
            return argString;
        }

        public String getUser() {
            return user;
        }

        public Boolean getNodeKeepgoing() {
            return nodeKeepgoing;
        }

        public Integer getNodeThreadcount() {
            return nodeThreadcount;
        }

        public String getAdhocRemoteString() {
            return adhocRemoteString;
        }

        public String getAdhocLocalString() {
            return adhocLocalString;
        }

        public String getAdhocFilepath() {
            return adhocFilepath;
        }

        public Boolean getAdhocExecution() {
            return adhocExecution;
        }

        @Override
        public String toString() {
            return "testWorkflowCmdItem{" +
                   "returnProperty='" + returnProperty + '\'' +
                   ", ifString='" + ifString + '\'' +
                   ", unlessString='" + unlessString + '\'' +
                   ", equalsString='" + equalsString + '\'' +
                   ", project='" + project + '\'' +
                   ", type='" + type + '\'' +
                   ", name='" + name + '\'' +
                   ", command='" + command + '\'' +
                   ", argString='" + argString + '\'' +
                   ", user='" + user + '\'' +
                   ", nodeKeepgoing=" + nodeKeepgoing +
                   ", nodeThreadcount=" + nodeThreadcount +
                   ", adhocRemoteString='" + adhocRemoteString + '\'' +
                   ", adhocLocalString='" + adhocLocalString + '\'' +
                   ", adhocFilepath='" + adhocFilepath + '\'' +
                   ", adhocExecution=" + adhocExecution +
                   '}';
        }
    }

    static class testWorkflowJobCmdItem extends testWorkflowCmdItem implements IWorkflowJobItem {
        private String jobIdentifier;

        public String getJobIdentifier() {
            return jobIdentifier;
        }
    }

    public void testExecuteWorkflow() throws Exception {
        {
            assertEquals("testnode1", testFramework.getFrameworkNodeName());
            final FrameworkProject frameworkProject = testFramework.getFrameworkProjectMgr().getFrameworkProject(
                TEST_PROJECT);
            final Nodes nodes = frameworkProject.getNodes();
            assertNotNull(nodes);
            assertEquals(2, nodes.countNodes());

        }

        {
            //test empty workflow
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final WorkflowImpl workflow = new WorkflowImpl(new ArrayList<IWorkflowCmdItem>(), 1, false, WorkflowAction.NODE_FIRST);
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "user1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            if (!result.isSuccess() && null != result.getException()) {
                result.getException().printStackTrace(System.err);
            }
            assertNull("threw exception: " + result.getException(), result.getException());
            assertTrue(result.isSuccess());
            assertEquals(0, executionService.executionItemList.size());
        }
        {
            //test empty workflow
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final WorkflowImpl workflow = new WorkflowImpl(new ArrayList<IWorkflowCmdItem>(), 1, false, WorkflowAction.STEP_FIRST);
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "user1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            if (!result.isSuccess() && null != result.getException()) {
                result.getException().printStackTrace(System.err);
            }
            assertNull("threw exception: " + result.getException(), result.getException());
            assertTrue(result.isSuccess());
            assertEquals(0, executionService.executionItemList.size());
        }

        {
            //test item with undefined content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            workflowCmdItemArrayList.add(new testWorkflowCmdItem());

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.NODE_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "user1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertEquals(0, executionService.executionItemList.size());
            final Exception thrown = result.getException();
            if (!result.isSuccess() && null != thrown) {
                thrown.printStackTrace(System.err);
            }
            assertFalse("should have failed: " + result, result.isSuccess());
            assertNotNull("should have failed: " + result, thrown);
            assertTrue("unexpected exception type: " + thrown.getClass().getName(),
                thrown instanceof CtlException);
            Throwable cause1 = thrown.getCause();
            assertTrue("unexpected exception type: " + cause1.getClass().getName(),
                cause1 instanceof WorkflowAction.WorkflowStepFailureException);
            assertTrue("unexpected cause exception type: " + cause1.getCause(),
                cause1.getCause() instanceof IllegalArgumentException);
        }
        {
            //test item with undefined content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            workflowCmdItemArrayList.add(new testWorkflowCmdItem());

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.STEP_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "user1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());
            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertEquals(0, executionService.executionItemList.size());
            assertFalse("should have failed: " + result, result.isSuccess());
            assertNotNull("should have failed: " + result, result.getException());
            assertTrue("unexpected exception type" + result.getException(),
                result.getException() instanceof WorkflowAction.WorkflowStepFailureException);
            assertTrue("unexpected cause exception type: " + result.getException().getCause(),
                result.getException().getCause() instanceof IllegalArgumentException);
        }

        {
            //test item with simple command exec content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            final testWorkflowCmdItem testWorkflowCmdItem = new testWorkflowCmdItem();
            testWorkflowCmdItem.command = "TestCommand";
            testWorkflowCmdItem.type = "TestType";
            testWorkflowCmdItem.name = "TestResource";
            testWorkflowCmdItem.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItem);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.STEP_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(1, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem eitem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                eitem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                eitem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                eitem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                eitem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                eitem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                eitem.getExecutionContext().getUserContext().getUsername());
        }
        {
            //test item with simple command exec content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            final testWorkflowCmdItem testWorkflowCmdItem = new testWorkflowCmdItem();
            testWorkflowCmdItem.command = "TestCommand";
            testWorkflowCmdItem.type = "TestType";
            testWorkflowCmdItem.name = "TestResource";
            testWorkflowCmdItem.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItem);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.NODE_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals("wrong size", 1, l.size());
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(1, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem eitem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                eitem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                eitem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                eitem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                eitem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                eitem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                eitem.getExecutionContext().getUserContext().getUsername());
        }

        {
            //test item with simple script exec content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            final testWorkflowCmdItem testWorkflowCmdItem = new testWorkflowCmdItem();
            testWorkflowCmdItem.adhocExecution = true;
            testWorkflowCmdItem.adhocRemoteString = "a command";
            testWorkflowCmdItem.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItem);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.STEP_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(1, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem eitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(0);
            assertNotNull("wrong exec item property", eitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, eitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", eitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", eitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", eitem.getDispatchedScript().getFrameworkProject());

        }
        {
            //test item with simple script exec content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            final testWorkflowCmdItem testWorkflowCmdItem = new testWorkflowCmdItem();
            testWorkflowCmdItem.adhocExecution = true;
            testWorkflowCmdItem.adhocRemoteString = "a command";
            testWorkflowCmdItem.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItem);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.NODE_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(1, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem eitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(0);
            assertNotNull("wrong exec item property", eitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, eitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", eitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", eitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", eitem.getDispatchedScript().getFrameworkProject());

        }

        {
            //test item with simple job exec content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            final testWorkflowJobCmdItem testWorkflowCmdItem = new testWorkflowJobCmdItem();
            testWorkflowCmdItem.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItem);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.STEP_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(1, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof JobExecutionItem);
            JobExecutionItem eitem = (JobExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "/some/job/name", eitem.getJobIdentifier());

        }

        {
            //test item with simple job exec content
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();

            final testWorkflowJobCmdItem testWorkflowCmdItem = new testWorkflowJobCmdItem();
            testWorkflowCmdItem.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItem);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.NODE_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(1, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof JobExecutionItem);
            JobExecutionItem eitem = (JobExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "/some/job/name", eitem.getJobIdentifier());

        }


        {
            //test a workflow of three successful items.
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();
            final testWorkflowCmdItem testWorkflowCmdItemCmd = new testWorkflowCmdItem();
            testWorkflowCmdItemCmd.command = "TestCommand";
            testWorkflowCmdItemCmd.type = "TestType";
            testWorkflowCmdItemCmd.name = "TestResource";
            testWorkflowCmdItemCmd.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItemCmd);

            final testWorkflowCmdItem testWorkflowCmdItemScript = new testWorkflowCmdItem();
            testWorkflowCmdItemScript.adhocExecution = true;
            testWorkflowCmdItemScript.adhocRemoteString = "a command";
            testWorkflowCmdItemScript.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItemScript);

            final testWorkflowJobCmdItem testWorkflowCmdItemJob = new testWorkflowJobCmdItem();
            testWorkflowCmdItemJob.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItemJob);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.STEP_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals(3, l.size());
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertEquals("incorrect result" + result, "TestResult2", l.get(1));
            assertEquals("incorrect result" + result, "TestResult3", l.get(2));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(3, executionService.executionItemList.size());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem cmditem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                cmditem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                cmditem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                cmditem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                cmditem.getExecutionContext().getUserContext().getUsername());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(1) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem scptitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(1);
            assertNotNull("wrong exec item property", scptitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, scptitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", scptitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", scptitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", scptitem.getDispatchedScript().getFrameworkProject());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(2) instanceof JobExecutionItem);
            JobExecutionItem jobitem = (JobExecutionItem) executionService.executionItemList.get(2);
            assertEquals("wrong exec item property", "/some/job/name", jobitem.getJobIdentifier());

        }
        {
            //test a workflow of three successful items.
            testExecutionService executionService = new testExecutionService();
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();
            final testWorkflowCmdItem testWorkflowCmdItemCmd = new testWorkflowCmdItem();
            testWorkflowCmdItemCmd.command = "TestCommand";
            testWorkflowCmdItemCmd.type = "TestType";
            testWorkflowCmdItemCmd.name = "TestResource";
            testWorkflowCmdItemCmd.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItemCmd);

            final testWorkflowCmdItem testWorkflowCmdItemScript = new testWorkflowCmdItem();
            testWorkflowCmdItemScript.adhocExecution = true;
            testWorkflowCmdItemScript.adhocRemoteString = "a command";
            testWorkflowCmdItemScript.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItemScript);

            final testWorkflowJobCmdItem testWorkflowCmdItemJob = new testWorkflowJobCmdItem();
            testWorkflowCmdItemJob.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItemJob);

            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, false, WorkflowAction.NODE_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertTrue("should have succeeded: " + result, result.isSuccess());
            assertTrue("incorrect result" + result, result.getResultObject() instanceof List);
            List l = (List) result.getResultObject();
            assertEquals(3, l.size());
            assertEquals("incorrect result" + result, "TestResult1", l.get(0));
            assertEquals("incorrect result" + result, "TestResult2", l.get(1));
            assertEquals("incorrect result" + result, "TestResult3", l.get(2));
            assertNull("should not have failed" + result, result.getException());
            assertEquals(3, executionService.executionItemList.size());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem cmditem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                cmditem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                cmditem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                cmditem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                cmditem.getExecutionContext().getUserContext().getUsername());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(1) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem scptitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(1);
            assertNotNull("wrong exec item property", scptitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, scptitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", scptitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", scptitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", scptitem.getDispatchedScript().getFrameworkProject());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(2) instanceof JobExecutionItem);
            JobExecutionItem jobitem = (JobExecutionItem) executionService.executionItemList.get(2);
            assertEquals("wrong exec item property", "/some/job/name", jobitem.getJobIdentifier());

        }
        {
            //test a workflow with a failing item (1), with keepgoing=false
            final boolean testKeepgoing = false;
            testExecutionService executionService = new testExecutionService() {
                @Override
                public ExecutionResult executeItem(ExecutionItem executionItem) throws ExecutionException {
                    ExecutionResult result = super.executeItem(executionItem);
                    if (1 == count) {
                        throw new ExecutionException("Test Failure 1");
                    }
                    return result;
                }
            };
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();
            final testWorkflowCmdItem testWorkflowCmdItemCmd = new testWorkflowCmdItem();
            testWorkflowCmdItemCmd.command = "TestCommand";
            testWorkflowCmdItemCmd.type = "TestType";
            testWorkflowCmdItemCmd.name = "TestResource";
            testWorkflowCmdItemCmd.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItemCmd);

            final testWorkflowCmdItem testWorkflowCmdItemScript = new testWorkflowCmdItem();
            testWorkflowCmdItemScript.adhocExecution = true;
            testWorkflowCmdItemScript.adhocRemoteString = "a command";
            testWorkflowCmdItemScript.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItemScript);

            final testWorkflowJobCmdItem testWorkflowCmdItemJob = new testWorkflowJobCmdItem();
            testWorkflowCmdItemJob.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItemJob);


            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, testKeepgoing,
                WorkflowAction.NODE_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertFalse("should have failed: " + result, result.isSuccess());
            assertNull("incorrect result" + result, result.getResultObject());
            final Exception thrown = result.getException();
            assertNotNull("expected exception" + result, thrown);
            assertTrue("expected exception" + result,
                thrown instanceof CtlException);
            Throwable cause1 = thrown.getCause();
            assertTrue("expected exception" + result,
                cause1 instanceof WorkflowAction.WorkflowStepFailureException);
            assertTrue("expected exception" + result, cause1.getCause() instanceof ExecutionException);
            assertEquals("unexpected exception message" + result, "Test Failure 1",
                cause1.getCause().getMessage());


            assertEquals(1, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem cmditem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                cmditem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                cmditem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                cmditem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                cmditem.getExecutionContext().getUserContext().getUsername());

        }

        {
            //test a workflow with a failing item (2), with keepgoing=false
            final boolean testKeepgoing = false;
            testExecutionService executionService = new testExecutionService() {
                @Override
                public ExecutionResult executeItem(ExecutionItem executionItem) throws ExecutionException {
                    ExecutionResult result = super.executeItem(executionItem);
                    if (2 == count) {
                        throw new ExecutionException("Test Failure " + count);
                    }
                    return result;

                }
            };
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();
            final testWorkflowCmdItem testWorkflowCmdItemCmd = new testWorkflowCmdItem();
            testWorkflowCmdItemCmd.command = "TestCommand";
            testWorkflowCmdItemCmd.type = "TestType";
            testWorkflowCmdItemCmd.name = "TestResource";
            testWorkflowCmdItemCmd.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItemCmd);

            final testWorkflowCmdItem testWorkflowCmdItemScript = new testWorkflowCmdItem();
            testWorkflowCmdItemScript.adhocExecution = true;
            testWorkflowCmdItemScript.adhocRemoteString = "a command";
            testWorkflowCmdItemScript.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItemScript);

            final testWorkflowJobCmdItem testWorkflowCmdItemJob = new testWorkflowJobCmdItem();
            testWorkflowCmdItemJob.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItemJob);


            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, testKeepgoing,
                WorkflowAction.STEP_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertFalse("should have failed: " + result, result.isSuccess());
            assertNull("incorrect result" + result, result.getResultObject());
            assertNotNull("expected exception" + result, result.getException());
            assertTrue("expected exception" + result,
                result.getException() instanceof WorkflowAction.WorkflowStepFailureException);
            assertTrue("expected exception" + result, result.getException().getCause() instanceof ExecutionException);
            assertEquals("unexpected exception message" + result, "Test Failure 2",
                result.getException().getCause().getMessage());


            assertEquals(2, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem cmditem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                cmditem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                cmditem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                cmditem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                cmditem.getExecutionContext().getUserContext().getUsername());


            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(1) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem scptitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(1);
            assertNotNull("wrong exec item property", scptitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, scptitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", scptitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", scptitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", scptitem.getDispatchedScript().getFrameworkProject());

        }
        {
            //test a workflow with a failing item (2), with keepgoing=false
            final boolean testKeepgoing = false;
            testExecutionService executionService = new testExecutionService() {
                @Override
                public ExecutionResult executeItem(ExecutionItem executionItem) throws ExecutionException {
                    ExecutionResult result = super.executeItem(executionItem);
                    if (2 == count) {
                        throw new ExecutionException("Test Failure " + count);
                    }
                    return result;

                }
            };
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();
            final testWorkflowCmdItem testWorkflowCmdItemCmd = new testWorkflowCmdItem();
            testWorkflowCmdItemCmd.command = "TestCommand";
            testWorkflowCmdItemCmd.type = "TestType";
            testWorkflowCmdItemCmd.name = "TestResource";
            testWorkflowCmdItemCmd.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItemCmd);

            final testWorkflowCmdItem testWorkflowCmdItemScript = new testWorkflowCmdItem();
            testWorkflowCmdItemScript.adhocExecution = true;
            testWorkflowCmdItemScript.adhocRemoteString = "a command";
            testWorkflowCmdItemScript.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItemScript);

            final testWorkflowJobCmdItem testWorkflowCmdItemJob = new testWorkflowJobCmdItem();
            testWorkflowCmdItemJob.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItemJob);


            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, testKeepgoing,
                WorkflowAction.NODE_FIRST);
            assertFalse(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertFalse("should have failed: " + result, result.isSuccess());
            assertNull("incorrect result" + result, result.getResultObject());
            final Exception thrown = result.getException();
            assertNotNull("expected exception" + result, thrown);
            assertTrue("expected exception" + result,
                thrown instanceof CtlException);
            Throwable cause1 = thrown.getCause();
            assertTrue("expected exception" + result,
                cause1 instanceof WorkflowAction.WorkflowStepFailureException);
            assertTrue("expected exception" + result, cause1.getCause() instanceof ExecutionException);
            assertEquals("unexpected exception message" + result, "Test Failure 2",
                cause1.getCause().getMessage());


            assertEquals(2, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem cmditem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                cmditem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                cmditem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                cmditem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                cmditem.getExecutionContext().getUserContext().getUsername());


            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(1) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem scptitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(1);
            assertNotNull("wrong exec item property", scptitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, scptitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", scptitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", scptitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", scptitem.getDispatchedScript().getFrameworkProject());

        }

        {
            //test a workflow with a failing item (2), with keepgoing=true
            final boolean testKeepgoing = true;
            testExecutionService executionService = new testExecutionService() {
                @Override
                public ExecutionResult executeItem(ExecutionItem executionItem) throws ExecutionException {
                    ExecutionResult result = super.executeItem(executionItem);
                    if (2 == count) {
                        throw new ExecutionException("Test Failure " + count);
                    }
                    return result;

                }
            };
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();
            final testWorkflowCmdItem testWorkflowCmdItemCmd = new testWorkflowCmdItem();
            testWorkflowCmdItemCmd.command = "TestCommand";
            testWorkflowCmdItemCmd.type = "TestType";
            testWorkflowCmdItemCmd.name = "TestResource";
            testWorkflowCmdItemCmd.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItemCmd);

            final testWorkflowCmdItem testWorkflowCmdItemScript = new testWorkflowCmdItem();
            testWorkflowCmdItemScript.adhocExecution = true;
            testWorkflowCmdItemScript.adhocRemoteString = "a command";
            testWorkflowCmdItemScript.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItemScript);

            final testWorkflowJobCmdItem testWorkflowCmdItemJob = new testWorkflowJobCmdItem();
            testWorkflowCmdItemJob.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItemJob);


            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, testKeepgoing,
                WorkflowAction.STEP_FIRST);
            assertTrue(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertFalse("should have failed: " + result, result.isSuccess());
            assertNull("incorrect result" + result, result.getResultObject());
            assertNotNull("expected exception" + result, result.getException());
            assertTrue("expected exception" + result,
                result.getException() instanceof WorkflowAction.WorkflowFailureException);
            assertTrue("unexpected exception message" + result, result.getException().getMessage().startsWith(
                "Some steps in the workflow failed: "));


            assertEquals(3, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem cmditem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                cmditem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                cmditem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                cmditem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                cmditem.getExecutionContext().getUserContext().getUsername());


            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(1) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem scptitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(1);
            assertNotNull("wrong exec item property", scptitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, scptitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", scptitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", scptitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", scptitem.getDispatchedScript().getFrameworkProject());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(2) instanceof JobExecutionItem);
            JobExecutionItem jobitem = (JobExecutionItem) executionService.executionItemList.get(2);
            assertEquals("wrong exec item property", "/some/job/name", jobitem.getJobIdentifier());
        }
        {
            //test a workflow with a failing item (2), with keepgoing=true
            final boolean testKeepgoing = true;
            testExecutionService executionService = new testExecutionService() {
                @Override
                public ExecutionResult executeItem(ExecutionItem executionItem) throws ExecutionException {
                    ExecutionResult result = super.executeItem(executionItem);
                    if (2 == count) {
                        throw new ExecutionException("Test Failure " + count);
                    }
                    return result;

                }
            };
            final NodeSet nodeset = new NodeSet();
            final ArrayList<IWorkflowCmdItem> workflowCmdItemArrayList = new ArrayList<IWorkflowCmdItem>();
            final testWorkflowCmdItem testWorkflowCmdItemCmd = new testWorkflowCmdItem();
            testWorkflowCmdItemCmd.command = "TestCommand";
            testWorkflowCmdItemCmd.type = "TestType";
            testWorkflowCmdItemCmd.name = "TestResource";
            testWorkflowCmdItemCmd.project = TEST_PROJECT;
            workflowCmdItemArrayList.add(testWorkflowCmdItemCmd);

            final testWorkflowCmdItem testWorkflowCmdItemScript = new testWorkflowCmdItem();
            testWorkflowCmdItemScript.adhocExecution = true;
            testWorkflowCmdItemScript.adhocRemoteString = "a command";
            testWorkflowCmdItemScript.project = "aProject";
            workflowCmdItemArrayList.add(testWorkflowCmdItemScript);

            final testWorkflowJobCmdItem testWorkflowCmdItemJob = new testWorkflowJobCmdItem();
            testWorkflowCmdItemJob.jobIdentifier = "/some/job/name";
            workflowCmdItemArrayList.add(testWorkflowCmdItemJob);


            final WorkflowImpl workflow = new WorkflowImpl(workflowCmdItemArrayList, 1, testKeepgoing,
                WorkflowAction.NODE_FIRST);
            assertTrue(workflow.isKeepgoing());
            final WorkflowExecutionItemImpl executionItem = new WorkflowExecutionItemImpl(workflow,
                nodeset,
                "User1", 1, TEST_PROJECT, null);
            workflowAction = new WorkflowAction(testFramework, executionService, executionItem, new testListener());

            final ExecutionResult result = workflowAction.executeWorkflow();
            assertNotNull(result);
            assertFalse("should have failed: " + result, result.isSuccess());
            assertNull("incorrect result" + result, result.getResultObject());
            final Exception thrown = result.getException();
            assertNotNull("expected exception" + result, thrown);
            assertTrue("expected exception" + result,
                thrown instanceof CtlException);
            Throwable cause1 = thrown.getCause();
            assertTrue("expected exception" + result,
                cause1 instanceof WorkflowAction.WorkflowFailureException);
            assertTrue("unexpected exception message" + result, cause1.getMessage().startsWith(
                "Some steps in the workflow failed: "));


            assertEquals(3, executionService.executionItemList.size());
            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(0) instanceof DispatchedCommandExecutionItem);
            DispatchedCommandExecutionItem cmditem =
                (DispatchedCommandExecutionItem) executionService.executionItemList.get(0);
            assertEquals("wrong exec item property", "TestCommand",
                cmditem.getExecutionContext().getCommandContext().getCommand());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getCommandContext().getType());
            assertEquals("wrong exec item property", "TestType",
                cmditem.getExecutionContext().getObjectContext().getResourceType());
            assertEquals("wrong exec item property", "TestResource",
                cmditem.getExecutionContext().getObjectContext().getResourceName());
            assertEquals("wrong exec item property", TEST_PROJECT,
                cmditem.getExecutionContext().getObjectContext().getFrameworkProject());
            assertEquals("wrong exec item property", "User1",
                cmditem.getExecutionContext().getUserContext().getUsername());


            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(1) instanceof DispatchedScriptExecutionItem);
            DispatchedScriptExecutionItem scptitem = (DispatchedScriptExecutionItem) executionService.executionItemList
                .get(1);
            assertNotNull("wrong exec item property", scptitem.getDispatchedScript().getArgs());
            assertEquals("wrong exec item property", 2, scptitem.getDispatchedScript().getArgs().length);
            assertEquals("wrong exec item property", "a", scptitem.getDispatchedScript().getArgs()[0]);
            assertEquals("wrong exec item property", "command", scptitem.getDispatchedScript().getArgs()[1]);
            assertEquals("wrong exec item property", "aProject", scptitem.getDispatchedScript().getFrameworkProject());

            assertTrue("wrong exec item type for workflow item",
                executionService.executionItemList.get(2) instanceof JobExecutionItem);
            JobExecutionItem jobitem = (JobExecutionItem) executionService.executionItemList.get(2);
            assertEquals("wrong exec item property", "/some/job/name", jobitem.getJobIdentifier());
        }
    }

    static class testListener implements ExecutionListener {
        public void log(int i, String s) {
            System.err.println(i + ": " + s);
        }

        public FailedNodesListener getFailedNodesListener() {
            return null;
        }

        public BuildListener getBuildListener() {
            return null;
        }
    }


}