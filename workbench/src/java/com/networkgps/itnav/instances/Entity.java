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
// $Id: Entity.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.InstanceRef;


/**
 * Standard interface for interfacing with the depo the RDF layer
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public interface Entity extends InstanceRef {

    String getMaprefUri();

    void setMaprefUri(String uri);

    String getResourceName();

    void setResourceName(String name);

    String getResourceType();

    void setResourceType(String className);

    String getProject();

    void setProject(String projectDepot);

    String getDescription();

    void setDescription(String description);

    String getAuthor();

    void setAuthor(String author);

    // Load the instance bean with it's data from the map
    void load(ExtMap knowledgeMap) throws ResourceException;

    // Store the instance bean to the map
    void store(ExtMap knowledgeMap) throws ResourceException;

    // Remove the instance bean from the map
    void remove(ExtMap knowledgeMap) throws ResourceException;
}

