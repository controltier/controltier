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

package org.opendepo.services.dav;


import org.apache.log4j.Logger;
import org.opendepo.depo.DepoConstants;
import org.opendepo.services.AbstractFacility;


public class DAVFacility extends AbstractFacility {

    static Logger logger = Logger.getLogger(DAVFacility.class.getName());

    static private DAVMgrFactoryFunctor _factory = null;

    static private DAVMgr _instance = null;

    static private DAVMgr makeInstance() {
        return new DAVMgr();
    }

    static public synchronized DAVMgr instance() {
        if (null == _instance) {
            logger.debug("Creating new DAVMgr instance");
            _instance = (null == _factory) ? makeInstance() : _factory.makeInstance();
        }
        return _instance;
    }

    static public synchronized void setFactory(DAVMgrFactoryFunctor factory) {
        _factory = factory;
    }

    static public synchronized void setInstance(DAVMgr instance) {
        _instance = instance;
    }

    /** 
     * @return the module path for the given project
     */     
    public static String modulePath(String project) {
        return "/" + project + "/modules";
    }

    /**
     * @return the module uri for the given project
     */
    public static String moduleUri(String project) {
        return DepoConstants.DAV_URI + "projects/" + modulePath(project);
    }   

    /**
     * @return the template path for the given project
     */
    public static String templatePath(String project) {
        return "/" + project + "/templates";
    }

    /**
     * @return the template uri for the given project
     */
    public static String templateUri(String project) {
        return DepoConstants.DAV_URI + templatePath(project);
    }

    /**
     * Generate the DAV facility absolute path for a path relative to a given project
     *
     * @param project name of the project
     * @param path    absolute path from the project directory base
     *
     * @return URI for DAV
     */
    public static String davPathForProject(String project, String path) {
        return "/projects/" + project + path;
    }

    /**
     * Generate the DAV facility URI for a given path
     *
     * @param path the absolute path on the dav share
     *
     * @return
     */
    public static String uriForPath(String path) {
        return DepoConstants.DAV_URI + path;
    }

    /**
     * Generate the DAV facility URI for a path with a given project
     *
     * @param project name of the project
     * @param path    absolute path from the project directory base
     *
     * @return URI for DAV
     */
    public static String uriForPath(String project, String path) {
        return uriForPath("/projects/" + project + path);
    }
}
