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

package com.networkgps.itnav.projects;
import org.apache.commons.scaffold.util.LabelValueBean;

import java.util.Comparator;

public class LabelValueBeanComparator implements Comparator {

   public int compare(Object o1, Object o2) {
      LabelValueBean l1 = (LabelValueBean)o1;
      LabelValueBean l2 = (LabelValueBean)o2;

      return ( l1.getLabel() ).compareTo(l2.getLabel() );
   }
   public boolean equals(Object o1, Object o2) {
      return o1.equals(o2);
   }

}

