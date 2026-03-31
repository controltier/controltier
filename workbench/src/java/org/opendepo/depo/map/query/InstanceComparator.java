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

import org.opendepo.depo.map.Instance;
import java.util.Comparator;

public class InstanceComparator implements Comparator {

   public int compare(Object o1, Object o2) {
      Instance i1 = (Instance)o1;
      Instance i2 = (Instance)o2;

      String i1Name = i1.getName();
      String i2Name = i2.getName();

      return i1Name.compareTo(i2Name);
   }
   public boolean equals(Object o1, Object o2) {
      return o1.equals(o2);
   }

}


