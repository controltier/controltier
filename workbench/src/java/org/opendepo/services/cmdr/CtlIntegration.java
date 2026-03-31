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
* CtlIntegration.java
* 
* User: greg
* Created: Oct 12, 2007 11:59:27 AM
* $Id$
*/
package org.opendepo.services.cmdr;

import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.InstanceRef;

import java.io.File;


/**
 * CtlIntegration interface declares the integration methods
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface CtlIntegration {
    /**
     * Return true if the specified project is configured in the ctl_base
     * @param project
     * @return
     */
    public boolean isProjectConfigured(String project);

    /**
     * Execute the ctl-project -a create action
     * @param project
     * @throws CtlIntegrationException
     */
    void projectSetupCreate(String project) throws CtlIntegrationException;

    /**
     * Execute the ctl-project -a deploy action
     * @param project
     * @throws CtlIntegrationException
     */
    void projectSetupDeploy(String project) throws CtlIntegrationException;

    /**
     * Execute the ctl-project -a undeploy action
     * @param project
     * @throws CtlIntegrationException
     */
    void projectSetupUndeploy(String project) throws CtlIntegrationException;

    /**
     * Execute the ctl-project -a remove action
     * @param project
     * @throws CtlIntegrationException
     */
    void projectSetupRemove(String project) throws CtlIntegrationException;

    /**
     * Return the hostname of the framework.node.hostname
     * @return
     */
    String getFrameworkNodeHostname();


    /**
     * Return the hostname of the framework.node.name
     * @return
     */
    String getFrameworkNodeName();
    /**
     * Return the hostname of the framework.node.type
     * @return
     */
    String getFrameworkNodeType();

    /**
     * Deploy or re-deploy an object in ctl
     * @param project
     * @param type
     * @param name
     * @return true if succesful
     * @throws CtlIntegrationException
     */
    boolean deployObject(String project, String type, String name) throws CtlIntegrationException;

    /**
     * Undeploy (remove) an object from ctl
     * @param project
     * @param type
     * @param name
     * @return true if successful
     * @throws CtlIntegrationException
     */
    boolean undeployObject(String project, String type, String name) throws CtlIntegrationException;

    /**
     * Return true if the specified nodename is equal to the framework.node.hostname value.
     * @param nodename
     * @return
     */
    boolean isFrameworkNode(String nodename);

    /**
     * Check a set of resource changes, and invoke deployment/undeployment for resources of the framework.node.hostname
     * @param project
     * @param changes
     * @throws CtlIntegrationException
     */
    void processResourceChanges(ExtMap map, ResourceChangeSet changes) throws CtlIntegrationException;

    /**
     * Redeploy any objects of the given deployment sub-type that are resources of the management node.
     * WARNING: do not call this method while holding any writelock on the Modules model.
     * @param map map
     * @param type type
     * @throws CtlIntegrationException
     */
    void redeployByType(ExtMap map, String type) throws CtlIntegrationException;

    /**
     * Return true if the hostname of the given instance is equal to the framework.node.hostname value.
     *
     * @param map map to use
     * @param obj
     * @return
     */
    boolean isFrameworkNode(ExtMap map, InstanceRef obj);

    /**
     * Duplicate a local copy of nodes.properties to the appropriate CTL Base location 
     * @param project project name
     * @param nodesPropertiesSource properties file
     */
    void copyLocalNodesPropertiesFile(String project, File nodesPropertiesSource) throws CtlIntegrationException;

    /**
     * Copy a local nodes file data file in project.xml format to the CTL project's correct path
     * @param project project
     * @param nodesDatafileSource data file source
     * @throws org.opendepo.services.cmdr.CtlIntegrationException if an error occurs or the configuration is the incorrect format
     */
    void copyLocalNodesXMLFile(String project, File nodesDatafileSource) throws CtlIntegrationException;
}
