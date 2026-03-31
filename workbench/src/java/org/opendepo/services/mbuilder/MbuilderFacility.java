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
 * MbuilderFacility.java
 * 
 * User: greg
 * Created: Jun 24, 2004 2:10:14 PM
 * $Id: MbuilderFacility.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.mbuilder;


import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.services.metadata.DeltaContext;
import org.opendepo.services.metadata.Workbench;
import org.opendepo.services.metadata.WorkbenchPluginException;


/**
 * MbuilderFacility is the access point for the Module Builder component. <br> The {@link
 * #instance(java.lang.String,org.opendepo.services.metadata.DeltaContext) instance} method retrieves an instance of
 * {@link ModuleMapStrategy} which provides access to the Modules model.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8009 $
 */
public class MbuilderFacility {
    private MbuilderFacility() {
    }

    /**
     * Return a {@link ModuleMapStrategy} for interacting with the Module model.
     *
     * @param project The project name
     * @param ctx     the change context
     *
     * @return the ModuleMapStrategy
     *
     * @throws WorkbenchPluginException if there is a problem with the MbuilderPlugin
     * @throws DepoException            if there is a problem with the knowledge map
     */
    public static ModuleMapStrategy instance(String project) throws WorkbenchPluginException,
                                                                    DepoException {
        return instance(project, new DeltaContext() {
            public String getAuthor() { return "NONE";}

            public String getComment() { return "NONE";}
        });
    }

    /**
     * Return a {@link ModuleMapStrategy} for interacting with the Module model.
     *
     * @param project The project name
     * @param ctx     the change context
     *
     * @return the ModuleMapStrategy
     *
     * @throws WorkbenchPluginException if there is a problem with the MbuilderPlugin
     * @throws DepoException            if there is a problem with the knowledge map
     */
    public static ModuleMapStrategy instance(String project, DeltaContext ctx) throws WorkbenchPluginException,
                                                                                      DepoException {


        MbuilderPlugin plugin = (MbuilderPlugin) Workbench.getPlugin(MbuilderPlugin.PLUGIN_NAME);
        if (null == plugin) {
            throw new WorkbenchPluginException("The Mbuilder plugin was not registered with Workbench");
        }
        return plugin.getModuleMapStrategy(project, ctx);
    }


    /**
     * Return a {@link ModuleMapStrategy} for interacting with the Module model.
     *
     * @param project The project name
     * @param ctx     the change context
     *
     * @return the ModuleMapStrategy
     *
     * @throws WorkbenchPluginException if there is a problem with the MbuilderPlugin
     * @throws DepoException            if there is a problem with the knowledge map
     */
    public static ModuleMapStrategy instance(ExtMap knowledgeMap) throws WorkbenchPluginException,
                                                                         DepoException {


        MbuilderPlugin plugin = (MbuilderPlugin) Workbench.getPlugin(MbuilderPlugin.PLUGIN_NAME);
        if (null == plugin) {
            throw new WorkbenchPluginException("The Mbuilder plugin was not registered with Workbench");
        }
        return plugin.getModuleMapStrategy(knowledgeMap);
    }

    /**
     * Check that the mbuilder plugin is registered with Workbench.
     *
     * @throws WorkbenchPluginException if the plugin is not registered.
     */
    public static void checkPluginRegistered() throws WorkbenchPluginException {
        if (!isPluginRegistered()) {
            throw new WorkbenchPluginException("The Mbuilder plugin was not registered with Workbench");
        }
    }

    /**
     * Check that the mbuilder plugin is registered with Workbench
     *
     * @return true if the plugin is registered, false otherwise
     */
    public static boolean isPluginRegistered() {
        MbuilderPlugin plugin = (MbuilderPlugin) Workbench.getPlugin(MbuilderPlugin.PLUGIN_NAME);
        return null != plugin;
    }
}
