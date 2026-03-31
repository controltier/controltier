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
 * PluginAccess.java
 * 
 * User: greg
 * Created: Jun 24, 2004 12:07:44 PM
 * $Id: PluginAccess.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.metadata;


import com.hp.hpl.jena.rdf.model.Property;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.MapStrategy;


/**
 * PluginAccess provides access to internal APIs provided by Workbench to plugins.
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface PluginAccess {
    /**
     * Add a propert to the project
     *
     * @param project name of the project
     * @param p       the property
     * @param value   value of the property
     *
     * @throws WorkbenchPluginException if the property already exist for the project, or if there was an error
     */
    public void registerProjectProperty(String project, Property p, String value) throws WorkbenchPluginException;

    /**
     * Remove a property from the project.
     *
     * @param project name of the project
     * @param p       the property
     *
     * @throws WorkbenchPluginException if there was an error
     */
    public void removeProjectProperty(String project, Property p) throws WorkbenchPluginException;

    /**
     * Configure a map strategy instance with access to the knowledgeMap
     *
     * @param project project name
     * @param dct     context
     * @param strat   the map strategy
     *
     * @throws org.opendepo.depo.DepoException
     *          if there is an error getting the knowledgeMap
     */
    void configureMapStrategy(String project, DeltaContext dct, MapStrategy strat) throws DepoException;

    /**
     * Configure a map strategy instance with access to the knowledgeMap
     *
     * @param extMap an existing ExtMap
     * @param strat  the map strategy
     *
     * @throws org.opendepo.depo.DepoException
     *          if there is an error getting the knowledgeMap
     */
    void configureMapStrategy(ExtMap extMap, MapStrategy strat) throws DepoException;
}
