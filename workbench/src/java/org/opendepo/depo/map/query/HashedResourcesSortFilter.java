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

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;

public class HashedResourcesSortFilter {

   private Collection sortedResources;

   public HashedResourcesSortFilter(Collection resources) {

      Comparator resourceComparator = (Comparator)new HashedResourceComparator();

      Object[] objs = resources.toArray();
      List list = Arrays.asList(objs);
      ArrayList aList = new ArrayList((Collection)list);
      Collections.sort(aList, resourceComparator);

      this.sortedResources = (Collection)aList;
      
   }

   public Collection getResults() {
      return this.sortedResources;
   }
}
