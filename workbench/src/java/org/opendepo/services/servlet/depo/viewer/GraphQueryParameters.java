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
 * GraphQueryParameters.java
 *
 * Created on September 17, 2003, 5:19 PM
 * $Id: GraphQueryParameters.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.services.servlet.depo.viewer;


import java.util.Collection;


/**
 * Interface for parameters passed to the GraphGenerator.
 *
 * @author greg
 */
public interface GraphQueryParameters {
    /**
     * the depo to use
     */
    public String getFrameworkProject();

    /**
     * the URI of the selected item
     */
    public String getMaprefUri();

    /**
     * the scope
     */
    public String getScope();

    /**
     * Return the collection of items to exclude from the graph
     * @return
     */
    public Collection getExcludeOptions();

    /**
     * internal or external view
     */
    public boolean isInternalView();

    /**
     * URI of module target
     */
    public String getModuleUri();

    /**
     * degrees of proximate resources to view
     */
    public int getProximity();

    /**
     * Return a URL used as the link for an item in the graph.
     *
     * @param params The query params being used to generate the graph
     * @param key    the unique key representing the item in the graph
     *
     * @return a URL
     */
    public String getLinkForKey(String key, String type);

    /**
     * return a URL used as the link for a module in the graph.
     *
     * @param key URI of the module
     *
     * @return the URL
     */
    public String getLinkForModule(String key);

    /**
     * Get the link for the module page.
     * @param key URI key for the module
     * @return URL for hte module view page
     */
    String getLinkForModulePage(String key);
}
