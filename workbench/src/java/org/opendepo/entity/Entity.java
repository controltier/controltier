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
// $Id: Entity.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.entity;

import org.opendepo.depo.map.Map;
import org.opendepo.depo.map.InstanceRef;

import java.util.Collection;

/**
* Standard interface for interfacing with the depo the RDF layer
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 */

public interface Entity extends InstanceRef{

    public String getMaprefUri();

    public String getResourceName();

    public String getResourceType();

    public String getFrameworkProject();

    public String getDescription();

    public String getAuthor();

    public Collection getDescriptionDefaultsCollection();
    
    /** Getter for property resourceNamesDefaultsCollection.
     * @return Value of property resourceNamesDefaultsCollection.
     *
     */
    public Collection getResourceNameDefaultsCollection();
    
    //public EntityBean mutableInstance();
    //public EntityBean mutableCopy(Entity ent);
}

