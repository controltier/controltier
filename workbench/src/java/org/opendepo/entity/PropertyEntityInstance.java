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
 * PropertyEntityInstance.java
 *
 * Created on September 17, 2003, 11:53 AM
 * $Id: PropertyEntityInstance.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.entity;

import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.Property;
import org.opendepo.depo.map.Cls;

/**
 * @author greg
 */
public class PropertyEntityInstance extends PropertyEntityBase implements PropertyEntity, EntityWrapper {
    Property property;
    
    /** Creates a new instance of PropertyEntityInstance 
     */
    public PropertyEntityInstance(Property prop, Cls domainCls, String project) {
        super(prop.getMaprefUri(),project);
        property=prop;
        setDomainCls(domainCls.getName());
    }
    
    public EntityBean getEntityBean() {
        return this;
    }
    
//    public org.opendepo.depo.map.Instance getEntityInstance() {
//        return property;
//    }
    
    public EntityBean initEntityBean(EntityBean eb) {
        return eb;
    }
    
}
