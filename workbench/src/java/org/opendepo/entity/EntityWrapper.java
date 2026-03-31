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
 * EntityWrapper.java
 *
 * Created on September 15, 2003, 2:44 PM
 * $Id: EntityWrapper.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.entity;

import org.opendepo.depo.map.Instance;

/**
 *
 * @author  greg
 */
public interface EntityWrapper  {
    
    /**
     * Returns the underlying Instance for an Entity
     */
    public Instance getEntityInstance();
    
    /**
     * return an EntityBean with data from this Entity.
     * Implementations create a new instance of the appropriate EntityBean
     * subclass, then call initEntityBean()
     */
    public EntityBean getEntityBean();
    
    /**
     * initialize the properties for an entityBean based
     * on the properties for this Entity.
     *
     * Implementations should call super.initEntityBean()
     * if overriding this method.
     *
     * @param eb an EntityBean instance to initialize
     * @throws ClassCastException if the EntityBean is not
     * a compatible type
     */
    public EntityBean initEntityBean(EntityBean eb);
    
}
