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

package com.controltier.commander.utils;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.PropertyResourceBundle;

/**
 * takes a property file name as input and manufactures a Map object via HashMap
 */
public class PropertyMap {

   private HashMap keyvalues = new HashMap();

   public PropertyMap(String propertyFile) throws IOException {
      PropertyResourceBundle prBundle = new PropertyResourceBundle(new FileInputStream(propertyFile));
      
      Enumeration keys = prBundle.getKeys();
      while (keys.hasMoreElements()) {
         String key = (String)keys.nextElement();
         String value = (String)prBundle.handleGetObject(key);
         keyvalues.put(key, value);
      }
   }

   /**
    * return the map of the propertyfile input
    */
   public Map toMap() {
      return (Map)this.keyvalues;
   }

   /**
    * return a key's value within the map
    */
   public String get(String key) {
      return (String)this.keyvalues.get(key);
   }

}
