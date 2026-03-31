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
 * EntityBean.java
 *
 * Created on September 15, 2003, 2:29 PM
 * $Id: EntityBean.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;

/**
 * Mutable bean interface for Entity
 *
 * @see Entity
 * @author  greg
 */
public interface EntityBean extends Entity {
    /** 
     * setter for author property 
     */
    public void setAuthor(String author);
    
    /**
     * set project property
     */
    public void setFrameworkProject(String project);
    
    /**
     * set description property
     */
    public void setDescription(String desc);
    
    /** set resourceType property
     */
    public void setResourceType(String cls);
    
    /** set resourceName property
     */
    public void setResourceName(String name);
    
    /** set maprefUri property
     */
    public void setMaprefUri(String maprefUri);
    
    
    public void setDescriptionDefaultsCollection(Collection defaults);
    
    /** Setter for property resourceNamesDefaultsCollection.
     * @param resourceNamesDefaultsCollection New value of property resourceNamesDefaultsCollection.
     *
     */
    public void setResourceNameDefaultsCollection(Collection resourceNamesDefaultsCollection);
    
}
