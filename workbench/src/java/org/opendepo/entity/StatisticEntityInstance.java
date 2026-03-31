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
 * StatisticEntityInstance.java
 *
 * Created on September 16, 2003, 4:30 PM
 * $Id: StatisticEntityInstance.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;
import org.opendepo.depo.map.Instance;

/**
 * @author greg
 */
public class StatisticEntityInstance extends StatisticEntityBase implements StatisticEntity, EntityWrapper {
    Instance resourceEntityInstance;
    /** Creates a new instance of StatisticEntityInstance */
    public StatisticEntityInstance(Instance inst, String project) {
        super(inst.getMaprefUri(),project);
        resourceEntityInstance=inst;
    }

    public EntityBean getEntityBean() {
        return this;
    }
    
    public Instance getEntityInstance() {
        return resourceEntityInstance;
    }
    
    public EntityBean initEntityBean(EntityBean eb) {
        //StatisticEntityBean seb = (StatisticEntityBean) super.initEntityBean
        return eb;
    }
    
}
