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

package org.opendepo.depo.map.query;


import java.util.*;


public class InstancesSortFilter {

    private Collection sortedInstances;

    public InstancesSortFilter(Collection instances) {

        this.sortedInstances = sort(instances, new InstanceComparator());

    }

    public static Collection sort(Collection instances, Comparator c) {

        Object[] objs = instances.toArray();
        List list = Arrays.asList(objs);
        ArrayList aList = new ArrayList((Collection) list);

        Collections.sort(aList, c);
        return aList;

    }

    public Collection getResults() {
        return this.sortedInstances;
    }
}
