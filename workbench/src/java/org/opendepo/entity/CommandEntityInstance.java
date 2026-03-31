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
 * CommandEntityInstance.java
 *
 * Created on September 16, 2003, 4:27 PM
 * $Id: CommandEntityInstance.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;

import org.opendepo.depo.map.Instance;

/**
 * @author greg
 */
public class CommandEntityInstance extends CommandEntityBase implements CommandEntity, EntityWrapper {
    

    /** Creates a new instance of CommandEntityInstance */
    public CommandEntityInstance(Instance inst, String project) {
        super(inst.getMaprefUri(),project);
        setEntityInstance(inst);
    }
    
    public EntityBean getEntityBean() {return this;
    }    
    
    public EntityBean initEntityBean(EntityBean eb) {return eb;
    }
    
}
