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
 * ClassEntityInstance.java
 *
 * Created on September 17, 2003, 3:44 PM
 * $Id: ClassEntityInstance.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import org.opendepo.depo.map.Cls;

/**
 * @author greg
 */
public class ClassEntityInstance extends ClassEntityBase implements ClassEntity, EntityWrapper {
    Cls resourceType;
    /** Creates a new instance of ClassEntityInstance */
    public ClassEntityInstance(Cls cls, String project) {
        super(cls.getMaprefUri(),project);
        this.resourceType=cls;
    }
    
    public EntityBean getEntityBean() {
        return this;
    }
    
    public org.opendepo.depo.map.Instance getEntityInstance() {
        //REFACTOR
        return null;//resourceType;
    }
    
    public EntityBean initEntityBean(EntityBean eb) {
        return eb;
    }
    
}
