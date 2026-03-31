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

//
// $Id: ResourceEntity.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.entity;


import java.util.Collection;
import java.util.HashMap;


/**
 * Base class for instance entity objects
 *
 * @author Alex Honor
 * @version $Revision: 9673 $ $Date: 2010-01-10 19:09:08 +0100 (Sun, 10 Jan 2010) $
 */
public interface ResourceEntity extends Entity {

    /**
     * Creator name
     */
    public String getCreator();

    /**
     * Version comment
     */
    public String getComment();

    /**
     * Order of type
     */
    public String getResourceOrder();

    /**
     * last modified date
     */
    public String getLastModified();

    /**
     * Collection of HashMaps.  Each HashMap contains the keys: "type","predicate","label","maprefUri".  "type" will be
     * either "resource" or "literal".  "predicate" will be the URI of the predicate. "Label" will be a label string,
     * either the literal value, or URI of the object's type.  "maprefUri" will be the URI of the object.
     */
    public Collection getProperties();

    /**
     * A HashMap which contains the referers for this entity. Each entry key is the referer's URI, and the value is a
     * ResourceEntityBean instance with basic properties filled in.
     */
    public HashMap getReferers();

    /**
     * The URI of the module for a deployment
     *
     * @return
     */
    public String getDeploymentControllerModuleUri();

    /**
     * set the URI of the module for a deployment
     */
    public void setDeploymentControllerModuleUri(String deploymentControllerModuleUri);


    /**
     * the name of the module for a deployment
     */
    public String getDeploymentControllerModuleName();

    /**
     * set the name of the module for a deployment
     */
    public void setDeploymentControllerModuleName(String deploymentControllerModuleName);

    /**
     * Checks if the entity has project, class and name defined
     * @return true if project, class and name are defined
     */
    boolean isObjectContext();
}

