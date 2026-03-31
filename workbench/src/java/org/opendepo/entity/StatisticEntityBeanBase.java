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
 * StatisticEntityBeanBase.java
 *
 * Created on September 16, 2003, 3:59 PM
 * $Id: StatisticEntityBeanBase.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;

/**
 * Mutable bean implementation of StatisticEntity
 * @author greg
 */
public class StatisticEntityBeanBase extends StatisticEntityBase implements StatisticEntityBean {
    
    /** Creates a new instance of StatisticEntityBeanBase */
    public StatisticEntityBeanBase() {
        super();
    }
    
    /** Creates a new instance of StatisticEntityBeanBase */
    public StatisticEntityBeanBase(String maprefUri) {
        super(maprefUri);
    }
    
    /** Creates a new instance of StatisticEntityBeanBase */
    public StatisticEntityBeanBase(String maprefUri, String project) {
        super(maprefUri, project);
    }
}
