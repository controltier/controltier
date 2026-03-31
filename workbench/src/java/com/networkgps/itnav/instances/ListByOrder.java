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
// $Id: ListByOrder.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;

import java.util.*;


/**
 * List all Instances in the form of a Map keyed by resourceOrder
 *
 * @author Greg Schueler <greg@controltier.com>
 */
public class ListByOrder extends Bean {

    public Object go() throws Exception {
        validProject();

        Collection found = Access.list(getFrameworkProject());
//        addToRequest("INSTANCES_BY_ORDER", getInstancesByOrder(found));
        addToRequest("INSTANCES_BY_TYPE", getInstancesByType(found));

        return null;
    }


    private java.util.Map getInstancesByOrder(Collection found) throws ResourceException {
        HashMap instances = new HashMap();
        Comparator comp = new ResourceNameComparator();
        for (Iterator iter = found.iterator(); iter.hasNext();) {
            Bean ent = (Bean) iter.next();
            String order = ent.getResourceOrder();
            if (!instances.containsKey(order)) {
                instances.put(order, new TreeSet(comp));
            }
            Collection col = (Collection) instances.get(order);
            col.add(ent);
        }
        return instances;
    }

    private java.util.Map getInstancesByType(Collection found) throws ResourceException {
        HashMap instances = new HashMap();
        Comparator comp = new ResourceNameComparator();
        for (Iterator iter = found.iterator(); iter.hasNext();) {
            Bean ent = (Bean) iter.next();
            String type = ent.getResourceType();
            if (!instances.containsKey(type)) {
                instances.put(type, new TreeSet(comp));
            }
            Collection col = (Collection) instances.get(type);
            col.add(ent);
        }
        return instances;
    }
}

