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

package org.opendepo.utils;

import java.util.Calendar;
import java.util.GregorianCalendar;


/**
 * Timestamp and other useful static methods associated w/time
 */
public class DepoTime {

   public static String stamp() {
      Calendar now = new GregorianCalendar();
      return sigfigString(now.get(Calendar.YEAR), 4) +
             sigfigString(now.get(Calendar.MONTH)+1, 2) +
             sigfigString(now.get(Calendar.DAY_OF_MONTH), 2) +
             sigfigString(now.get(Calendar.HOUR_OF_DAY), 2) +
             sigfigString(now.get(Calendar.MINUTE), 2) +
             sigfigString(now.get(Calendar.SECOND), 2);
   }

   private static String sigfigString(int num, int n_digits) {
      String numString = Integer.toString(num);
      String rtnString = null;

      int numLength = numString.length();
      if (numLength < n_digits) {
         rtnString = zeros(n_digits - numLength) + numString;
      } else {
         rtnString = numString;
      }

      return rtnString;
   }

   private static String zeros(int num) {
      StringBuffer zeros = new StringBuffer();
      for (int i=0; i<num; i++) {
         zeros.append("0");
      }

      return zeros.toString();
   }
}
