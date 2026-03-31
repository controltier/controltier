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
 * OrderNameComparator.java
 *
 * Created on May 3, 2004, 2:37 PM
 * $Id: OrderNameComparator.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package com.networkgps.itnav.classes;

import java.util.Comparator;

/**
 * Compare {@link com.networkgps.itnav.instances.Bean} instances by resourceOrder.
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9673 $
 */
public class OrderNameComparator implements Comparator{
    
    /** Creates a new instance of OrderNameComparator */
    public OrderNameComparator() {
    }
    
    public int compare(Object a, Object b){
        com.networkgps.itnav.instances.Bean beanA = (com.networkgps.itnav.instances.Bean)a;
        com.networkgps.itnav.instances.Bean beanB = (com.networkgps.itnav.instances.Bean)b;
        return beanA.getResourceOrder().compareTo(beanB.getResourceOrder());
    }
}
