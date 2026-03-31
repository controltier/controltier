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

import java.util.Map;
import java.util.Comparator;

public class HashedResourceComparator implements Comparator {

   public int compare(Object o1, Object o2) {
      Map m1 = (Map)o1;
      Map m2 = (Map)o2;

      String m1Type = (String)m1.get("type");
      String m2Type = (String)m2.get("type");
      String m1Label = (String)m1.get("label");
      String m2Label = (String)m2.get("label");

      if (m1Type == null) {
         m1Type = "";
      }
      if (m2Type == null) {
         m2Type = "";
      }
      if (m1Label == null) {
         m1Label = "";
      }
      if (m2Label == null) {
         m2Label = "";
      }

      if (m1Type.equals(m2Type))
         return m1Label.compareTo(m2Label);

      return m1Type.compareTo(m2Type);
   }
   public boolean equals(Object o1, Object o2) {
      return o1.equals(o2);
   }

}


