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
 * ProjectPlugin.java
 * 
 * User: greg
 * Created: Jun 24, 2004 11:40:44 AM
 * $Id: WorkbenchModelPlugin.java 6667 2006-11-21 20:40:46Z gschueler $
 */
package org.opendepo.services.metadata;


import com.hp.hpl.jena.rdf.model.Model;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.Project;
import org.opendepo.depo.map.ExtMap;

import java.util.Properties;


/**
 * WorkbenchModelPlugin provides an interface for adding new Models to Workbench, and allowing them to be accessed via
 * Workbench.<br/> Workbench provides {@link Workbench#getPlugin(String key) Workbench.getPlugin} to retrieve a
 * registered plugin instance. <BR> NOTE: implementations of this class MUST have a constructor with this signature:
 * <pre>
 *  public &lt;ClassName&gt;(PluginAccess);
 * </pre>
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 6667 $
 * @see PluginAccess
 */
public interface WorkbenchModelPlugin {

    /**
     * Called after a new project has been created.
     *
     * @param project
     *
     * @throws WorkbenchPluginException
     */
    public void createdProject(String project) throws WorkbenchPluginException;

    /**
     * Called after a project has been removed
     *
     * @param project
     *
     * @throws WorkbenchPluginException
     */
    public void removedProject(String project) throws WorkbenchPluginException;

    /**
     * Called after a project has been copied.
     * @param original the source project
     * @param project the new project
     * @throws WorkbenchPluginException
     */
    public void copiedProject(ExtMap original, ExtMap project) throws WorkbenchPluginException;

    /**
     * Called before a project has been copied.
     *
     * @param original the source project
     * @param project  the new project
     *
     * @throws WorkbenchPluginException
     */
    public void willCopyProject(ExtMap original, ExtMap project) throws WorkbenchPluginException;


    /**
     * Return the plugin's unique registration name.
     *
     * @return the name
     */
    public String getPluginName();

    /**
     * Configure the plugin with the configuration properties.
     *
     * @param props
     */
    public void configure(Properties props);

    /**
     * Return the base namespace URI  for the model given the project.
     *
     * @param proj the project
     *
     * @return base namespace URI
     */
    public String getModelUriBase(Project proj);

    /**
     * Return the base namespace URI for the model given the project name an project namespace URI stem.
     *
     * @param namespaceUri namespace URI stem for the project
     * @param project      the project
     *
     * @return base namespace URI
     */
    public String getModelUriBase(String namespaceUri, String project);

    /**
     * Return the base namespace URI for the model given the project name by querying for the project namespace URI
     * stem.
     *
     * @param project the project
     *
     * @return base namespace URI
     */
    public String getModelUriBase(String project) throws DepoException;

    /**
     * Return the Model associated with this Model plugin.
     *
     * @param project the project name
     *
     * @return the Model
     *
     * @throws WorkbenchPluginException
     */
    public Model getPluginModel(String project) throws WorkbenchPluginException;

    /**
     * Return the name of the plugin model for the given project.
     *
     * @param project the project name
     *
     * @return the Jena model name
     */
    String getPluginModelName(String project);

    /**
     * Return the Model for archiving version history
     * @param project
     * @return
     * @throws WorkbenchPluginException
     */
    Model getPluginArchiveModel(String project) throws WorkbenchPluginException;

    /**
     * Return the name of the plugin model for the given project.
     *
     * @param project the project name
     *
     * @return the Jena model name
     */
    String getPluginArchiveModelName(String project);
}
