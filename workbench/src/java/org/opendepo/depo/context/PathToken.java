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

package org.opendepo.depo.context;


// change this to conform with PathStringTokenizer

public class PathToken {

   protected String orderName;
   protected String className;

   public PathToken(String orderName, String className)
   {
      this.setOrderName(orderName);
      this.setClassName(className);
   }


   protected void setOrderName(String orderName) {
      this.orderName = orderName;
   }

   public String getOrderName() {
      return this.orderName;
   }

   protected void setClassName(String className) {
      this.className = className;
   }

   public String getClassName() {
      return this.className;
   }
}
