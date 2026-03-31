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
* IntegrationServiceImpl.java
* 
* User: greg
* Created: Oct 12, 2007 11:59:07 AM
* $Id$
*/
package org.opendepo.services.cmdr;

import com.controltier.ctl.cli.CLIToolLogger;
import com.controltier.ctl.cli.ctldeploy.DeploymentUtils;
import com.controltier.ctl.cli.ctlproject.*;
import com.controltier.ctl.common.*;
import com.controltier.ctl.common.context.FrameworkProjectContext;
import com.controltier.ctl.common.context.IObjectContext;
import com.controltier.ctl.common.context.ObjectContext;
import org.apache.log4j.Logger;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.MbuilderFacility;
import org.opendepo.services.mbuilder.Module;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.metadata.WorkbenchPluginException;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * IntegrationServiceImpl implementation of integration commands.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class CtlIntegrationImpl implements CtlIntegration, CLIToolLogger {
    public static final Logger logger = Logger.getLogger(CtlIntegrationImpl.class);
    private String ctlBase;
    private Framework fw;
    private static final String RESOURCE_INSTALL = "resource-install";
    private static final String RESOURCE_UNINSTALL = "resource-uninstall";
    private static final String BASE_MODULE_TYPE_NAME = "Module";
    private static final String NODE_TYPE_NAME = "Node";
    private static final String FRAMEWORK_NODE_NAME = "framework.node.name";
    private static final String FRAMEWORK_NODE_HOSTNAME = "framework.node.hostname";
    private static final String FRAMEWORK_NODE_TYPE = "framework.node.type";

    public CtlIntegrationImpl(String ctlBase) {
        logger.debug("CtlIntegrationImpl constructor: using ctl_base: " + ctlBase);
        fw = Framework.getInstance(ctlBase);
    }

    /**
     * Return the Instance associated with the integration node, based on the name value
     * matching the name property of the instance.
     * @param map
     * @return the matching Instance, or null if none found
     * @throws DepoException if there is a problem accessing the map
     * @throws CtlIntegrationException If multiple matching Node instances are found
     */
    Instance getInstanceNode(ExtMap map) throws DepoException, CtlIntegrationException {
        String nodename = getFrameworkNodeName();
        String nodetype = getFrameworkNodeType();
        try {
            Instance nodeinstance= map.getInstance(nodename, Utility.clsRef(nodetype));
            return nodeinstance;
        } catch (DepoException e) {
            throw new CtlIntegrationException(
                    "Unable to find a unique node instance matching name, type: "
                    + nodename
                    + ", "
                    + nodetype
           + " cause: "+ e.getMessage());

        }

    }

    /**
     * Return the name of the framework.node.name
     *
     * @return
     */
    public String getFrameworkNodeName() {
        return fw.getProperty(FRAMEWORK_NODE_NAME);
    }
    /**
     * Return the name of the framework.node.hostname
     * @return
     */
    public String getFrameworkNodeHostname() {
        return fw.getProperty(FRAMEWORK_NODE_HOSTNAME);
    }
    /**
     * Return the type of the framework node
     * @return
     */
    public String getFrameworkNodeType() {
        final String type = fw.getProperty(FRAMEWORK_NODE_TYPE);
        if(null!=type){
            return type;
        }
        return NODE_TYPE_NAME;
    }

    /**
     * Return true if the specified name is equal to the framework.node.name value.
     * @param name
     * @return
     */
    public boolean isFrameworkNode(final String name) {
        
        return null != name && name.equals(fw.getProperty(FRAMEWORK_NODE_NAME));
    }

    /**
     * Return true if the name of the given instance is identified as the framework's node.
     *
     * @param map map to use
     * @param obj
     * @return
     */
    public boolean isFrameworkNode(final ExtMap map, final InstanceRef obj) {
        try {
            Instance ins = map.getInstance(obj);
            if (!NODE_TYPE_NAME.equals(ins.getOrder().getName())) {
                return false;
            }

            String nodename = ins.getName();
            if (null != nodename && nodename.equals(fw.getProperty(FRAMEWORK_NODE_NAME))) {
                return true;
            }

        } catch (DepoException e) {
            logger.warn("isInstanceNode: Unable to get instance " + obj.getMaprefUri() + ": " + e.getMessage(), e);
        }
        return false;

    }

    public void copyLocalNodesPropertiesFile(final String project, final File nodesPropertiesSource) throws CtlIntegrationException{
        if (fw.isWorkbenchIntegrationEnabled() && fw.getFrameworkProjectMgr().existsFrameworkProject(project)) {
            final String path = fw.getFrameworkProjectMgr().getFrameworkProject(project).getNodesResourceFilePath();
            File parentDir = new File(path).getParentFile();
            if (!parentDir.exists()) {
                throw new CtlIntegrationException(
                    "Not copying CTL Nodes data file: destination directory does not exist");
            }
            if (!path.endsWith(".properties")) {
                throw new CtlIntegrationException(
                    "Not copying CTL Nodes data file: framework.nodes.file.name does not end with .properties, expected properties format");
            }
            try {
                DeploymentUtils.updateNodesFileFromFile(project, fw.getFrameworkProjectMgr(), nodesPropertiesSource);
            } catch (DeploymentUtils.DeploymentFileException e) {
                throw new CtlIntegrationException("Unable to update nodes resource file: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Copy a local nodes file data file in project.xml format to the CTL project's correct path
     * @param project project
     * @param nodesDatafileSource data file source
     * @throws CtlIntegrationException if an error occurs or the configuration is the incorrect format
     */
    public void copyLocalNodesXMLFile(final String project, final File nodesDatafileSource) throws CtlIntegrationException {
        if (fw.isWorkbenchIntegrationEnabled() && fw.getFrameworkProjectMgr().existsFrameworkProject(project)) {
            final String path = fw.getFrameworkProjectMgr().getFrameworkProject(project).getNodesResourceFilePath();
            File parentDir = new File(path).getParentFile();
            if (!parentDir.exists()) {
                throw new CtlIntegrationException(
                    "Not copying CTL Nodes data file: destination directory does not exist");
            }
            if (!path.endsWith(".xml")) {
                throw new CtlIntegrationException(
                    "Not copying CTL Nodes data file: framework.nodes.file.name does not end with .xml, expected project.xml format");
            }
            //test whether nodes resource file autogenerate is set
            try {
                DeploymentUtils.updateNodesFileFromFile(project, fw.getFrameworkProjectMgr(), nodesDatafileSource);
            } catch (DeploymentUtils.DeploymentFileException e) {
                throw new CtlIntegrationException("Unable to update nodes resource file: " + e.getMessage(), e);
            }
        }
    }

    public boolean isProjectConfigured(String project) {
        return fw.getFrameworkProjectMgr().existsFrameworkProject(project);
    }

    public void projectSetupCreate(final String project) throws CtlIntegrationException {
        CreateAction action = SetupActionFactory.createCreateAction(this, fw, new BaseAction.BaseActionArgs() {

            public String getProject() {
                return project;
            }

            public boolean isVerbose() {
                return true;
            }
        }, new CreateAction.CreateActionArgs() {

            public String getBuildFile() {
                return null;
            }

            public String getPackagedModuleDir() {
                return null;
            }

            public String getFrameworkProjectModuleDir() {
                return null;
            }

            public boolean isCygwin() {
                return false;
            }
        });
        runDepotSetupAction(action);
    }

    public void projectSetupDeploy(final String project) throws CtlIntegrationException {
        DeployAction action = SetupActionFactory.createDeployAction(this, fw, new BaseAction.BaseActionArgs() {

            public String getProject() {
                return project;
            }

            public boolean isVerbose() {
                return true;
            }
        }, new DeployAction.DeployActionArgs() {

            public String getDeploymentsFile() {
                return null;
            }

            public boolean isStrict() {
                return false;
            }

            public String getNamePattern() {
                return ".*";
            }

            public boolean isGetProcessView() {
                return true;
            }

            public boolean isGetModule() {
                return false;
            }
        });
        runDepotSetupAction(action);
    }

    public void projectSetupUndeploy(final String project) throws CtlIntegrationException {
        UndeployAction action = SetupActionFactory.createUndeployAction(this, fw, new BaseAction.BaseActionArgs() {

            public String getProject() {
                return project;
            }

            public boolean isVerbose() {
                return true;
            }
        }, new UndeployAction.UndeployActionArgs() {

            public String getDeploymentsFile() {
                return null;
            }

            public String getNamePattern() {
                return ".*";
            }
        });
        runDepotSetupAction(action);
    }

    public void projectSetupRemove(final String project) throws CtlIntegrationException {
        RemoveAction action = SetupActionFactory.createRemoveAction(this, fw, new BaseAction.BaseActionArgs() {

            public String getProject() {
                return project;
            }

            public boolean isVerbose() {
                return true;
            }
        }, new RemoveAction.RemoveActionArgs() {

            public String getBuildFile() {
                return null;
            }

            public boolean isRemoveModules() {
                return true;
            }

            public boolean isRemoveObjects() {
                return true;
            }
        });
        runDepotSetupAction(action);
    }
    private void runDepotSetupAction(final BaseAction action) throws CtlIntegrationException {

        try {
            action.exec();
        } catch (Throwable t) {
            throw new CtlIntegrationException("Error running action: " + t.getMessage(), t);
        }
    }

    /**
     * Deploy or re-deploy an role in ctl
     * @param project
     * @param type
     * @param name
     * @return true if succesful
     * @throws CtlIntegrationException
     */
    public boolean deployObject(final String project, final String type, final String name) throws CtlIntegrationException {
        logger.debug("deployObject: [" + project + ", " + type + ", " + name + "]");
        return executeCommand(project, type, name, RESOURCE_INSTALL, BASE_MODULE_TYPE_NAME);
    }

    /**
     * Undeploy (remove) a resource from ctl, if it is deployed, otherwise do nothing.
     * @param project
     * @param type
     * @param name
     * @return true if successful
     * @throws CtlIntegrationException
     */
    public boolean undeployObject(final String project, final String type, final String name) throws CtlIntegrationException {
        logger.debug("undeployObject: [" + project + ", " + type + ", " + name + "]");
        if (!fw.getFrameworkProjectMgr().existsFrameworkProject(project)) {
            return false;
        }
        FrameworkProject d = fw.getFrameworkProjectMgr().getFrameworkProject(project);
        if (!fw.getFrameworkProjectMgr().existsFrameworkProject(project, type)) {
            return false;
        }
        FrameworkType dtype = d.getFrameworkType(type);
        IFrameworkProjectMgr projectresourceMgr = fw.getFrameworkProjectMgr();
        IObjectContext ctx = ObjectContext.create(name, type, FrameworkProjectContext.create(project));
        if (FrameworkResourceInstance.exists(ctx.asIObject(), projectresourceMgr)) {
            return executeCommand(project, type, name, RESOURCE_UNINSTALL, BASE_MODULE_TYPE_NAME);
        } else {
            logger.debug("undeployObject: resource was already not installed: " + ctx);
            return true;
        }
    }


    /**
     * Execute a command in the ctl layer for a specific project
     * @param project project
     * @param type type context
     * @param name resource context
     * @param command command
     * @return true if successful
     * @throws CtlIntegrationException
     */
    private boolean executeCommand(final String project, final String type, final String name, final String command)
        throws CtlIntegrationException {
        return executeCommand(project, type, name, command, null);
    }
    /**
     * Execute a command in the ctl layer for a specific project
     * @param project project
     * @param type type context
     * @param name resource context
     * @param command command
     * @param moduleName module to load command from, or null to use Type's module
     * @return true if successful
     * @throws CtlIntegrationException
     */
    private boolean executeCommand(final String project, final String type, final String name, final String command, final String moduleName)
        throws CtlIntegrationException {

        logger.debug("executeCommand: [" + project + "," + type + "," + name + "," + command + "]");
        Project aproject = null;
        boolean success = false;
        BuildException exc = null;
        try {
            FrameworkProject d = fw.getFrameworkProjectMgr().getFrameworkProject(project);
            IFrameworkProjectMgr projectresourceMgr = fw.getFrameworkProjectMgr();

            FrameworkResourceInstance obj ;
            IObjectContext ctx = ObjectContext.create(name, type, FrameworkProjectContext.create(project));
            if(FrameworkResourceInstance.exists(ctx.asIObject(),projectresourceMgr) && d.existsChild(type)){
                FrameworkType dtype = d.getFrameworkType(type);
                obj = (FrameworkResourceInstance) dtype.getChild(name);
            }else if(RESOURCE_INSTALL.equals(command)){
                obj = FrameworkResourceInstance.create(ctx.asIObject(), false, projectresourceMgr);
            }else {
                throw new CtlIntegrationException("resource is not installed: " + name + " (" + type + ")");
            }
            CmdModule module = obj.getCmdModule();
            if(null!=moduleName){
                module = d.getModuleLookup().getCmdModule(moduleName);
            }
            CmdHandler hndler = module.getCmdHandler(command);

            AntProject proj = AntProject.create(obj, hndler, fw);
            //proj.setArg(arg);
            proj.parse();
            //proj.getProject().addBuildListener(buildlogger);
            aproject = proj.getProject();
            aproject.fireBuildStarted();
            aproject.executeTarget(aproject.getDefaultTarget());
            success = true;

        } catch (BuildException e) {
            if (null != aproject) {
//                aproject.fireBuildFinished(e);
                exc = e;
            } else {
                throw new CtlIntegrationException("Error executing " + command + " for resource: " + e.getMessage(), e);
            }
        } finally {
            if (null != aproject) {
                aproject.fireBuildFinished(exc);
            }
        }
        if (null != exc) {
            throw new CtlIntegrationException("Error executing " + command + " for resource: " + exc.getMessage(), exc);
        }
        return success;
    }

    /**
     * Redeploy any resources of the given deployment sub-type that are resources of the management node
     * @param map map
     * @param type type
     * @throws CtlIntegrationException
     */
    public void redeployByType(final ExtMap map, final String type) throws CtlIntegrationException {
        try {
            Instance node = getInstanceNode(map);
            if (null == node) {
                logger.debug("not redeploying by type ("+type+"), no integration node found.");
                return;
            }
            ModuleMapStrategy mbuilder = MbuilderFacility.instance(map);
            Cls cls = map.getCls(map.getTypeURI(type));
            
            if (map.hasSuperclass(cls, Utility.clsRef(BASE_MODULE_TYPE_NAME))) {

                Collection nodres = node.getResources();
                ArrayList todeploy = new ArrayList();
                for (Iterator i = nodres.iterator(); i.hasNext();) {
                    Instance instance = (Instance) i.next();
                    Cls icls = instance.getType();
                    //XXX: should this check for super-class condition?
                    //XXX: probably not, because this method will be called for all re-packaged types..is that right?
                    if(icls.getName().equals(cls.getName())) {
                        todeploy.add(instance);
                    }
                }
                if (todeploy.size() > 0 && mbuilder.moduleExistsWithName(cls.getName())) {
                    

                    //get module if it exists
                    com.networkgps.mbuilder.Access mbuild = new com.networkgps.mbuilder.Access(mbuilder);
                    String moduleUri = mbuilder.getModuleUri(cls.getName());
                    Module m = mbuilder.getModule(moduleUri);
                    if (mbuild.hasCurrentRevisionStaged(moduleUri, m)) {
                        for (Iterator i = todeploy.iterator(); i.hasNext();) {
                            Instance instance = (Instance) i.next();
                            try {
                                deployObject(map.getProject().getName(), type, instance.getName());
                            } catch (CtlIntegrationException e) {
                                logger.warn("Unable to install resource: [" + map.getProject().getName() + ", " + type
                                            + ", " + instance.getName() + "]: " + e.getMessage(), e);
                            }
                        }
                    }
                }
            }
        } catch (DepoException e) {
            throw new CtlIntegrationException("Error during redeployByType(" + type + "): " + e.getMessage(), e);
        } catch (MbuilderException e) {
            throw new CtlIntegrationException("Error during redeployByType(" + type + "): " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            throw new CtlIntegrationException("Error during redeployByType(" + type + "): " + e.getMessage(), e);
        }
    }


    /**
     * Check a set of resource changes, and invoke deployment/undeployment for resources of the framework.node.name
     *
     * @param changes
     *
     * @throws CtlIntegrationException
     */
    public void processResourceChanges(final ExtMap map, final ResourceChangeSet changes) throws CtlIntegrationException {
        logger.debug("processResourceChanges: " + changes);
        Instance fwnode;
        ModuleMapStrategy mbuilder;
        try {
            fwnode = getInstanceNode(map);
            if(null==fwnode){
                logger.debug("not processing changes, no integration node found.");
                return;
            }
            mbuilder = MbuilderFacility.instance(map);
        } catch (DepoException e) {
            throw new CtlIntegrationException("Unable to process resource changes: " + e.getMessage(), e);
        } catch (WorkbenchPluginException e) {
            throw new CtlIntegrationException("Unable to process resource changes: " + e.getMessage(), e);
        }

        //check the changes, if the parent resource in the change is the framework.node.name, then process
        //any added or removed resources for deployment
        Collection added = changes.getAddedSet(fwnode.getMaprefUri());
        if (null != added && added.size() > 0) {
            for (Iterator j = added.iterator(); j.hasNext();) {
                String addres = (String) j.next();
                performResourceInstall(map, mbuilder, addres, false);
            }
        }
        Collection removed = changes.getRemovedSet(fwnode.getMaprefUri());
        if (null != removed && removed.size() > 0) {
            for (Iterator j = removed.iterator(); j.hasNext();) {
                String removeres = (String) j.next();
                performResourceInstall(map, mbuilder, removeres, true);
            }
        }

    }
    private void performResourceInstall(ExtMap map, ModuleMapStrategy mbuilder, String entityUri, boolean isRemove) {
        try {
            Instance add = map.getInstance(Utility.instanceRef(entityUri));
            //check if entity's type is up to date
            Cls cls = add.getType();
            if (map.hasSuperclass(cls, Utility.clsRef(BASE_MODULE_TYPE_NAME))
                && mbuilder.moduleExistsWithName(cls.getName())) {
                

                //get module if it exists
                com.networkgps.mbuilder.Access mbuild = new com.networkgps.mbuilder.Access(mbuilder);
                String moduleUri = mbuilder.getModuleUri(cls.getName());
                Module m = mbuilder.getModule(moduleUri);
                if (mbuild.hasCurrentRevisionStaged(moduleUri, m)) {
                    //execute Install command to install the entity
                    try {
                        boolean success=false;
                        if (isRemove) {
                            success=undeployObject(map.getProject().getName(), cls.getName(), add.getName());
                        } else {
                            success=deployObject(map.getProject().getName(), cls.getName(), add.getName());
                        }
                        logger.info("CTL Integration: " + add.getName() + " [" + cls.getName()
                                    + "] -> "+ (isRemove ? "uninstall" : "install") + " action "
                                    + (success ? "succeeded" : "failed") );
                    } catch (CtlIntegrationException e) {
                        logger.error("Error performing resource " + (isRemove ? "un" : "") + "install ["
                                     + map.getProject().getName() + ","
                                     + cls.getName() + "," + add.getName() + "]: " + e.getMessage(), e);
                    }
                }

            }
        } catch (DepoException e) {
            logger.error(e.getMessage(), e);
        } catch (MbuilderException e) {
            logger.error(e.getMessage(), e);
        }
    }


    public void log(String s) {
        logger.info(s);
    }

    public void error(String s) {
        logger.error(s);
    }

    public void warn(String s) {
        logger.error(s);
    }

    public void verbose(String s) {
        logger.debug(s);
    }
}
