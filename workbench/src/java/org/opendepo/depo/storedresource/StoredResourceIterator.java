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

package org.opendepo.depo.storedresource;

import java.util.Iterator;
import java.util.Vector;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;


public class StoredResourceIterator {

   private String type;
   private Iterator iterator;

   /**
    * Constructs a StoredResourceIterator 
    * @param iterator    Iterator containing StoredResource's to iterate on
    * @param type        String identifying StoredResourceIterator type
    */
   protected StoredResourceIterator(Iterator iterator, String type) {
      this.iterator = iterator;
      this.setType(type);
   }

   /**
    * sets the StoredResourceIterator type
    * @param type    String identifying StoredResourceIterator type
    */
   protected void setType(String type) { this.type = type; }

   /**
    * gets the StoredResourceIterator type
    * @return String
    */
   public String getType() { return this.type; }


   /**
    * returns a StoredResourceIterator 
    * @param iterator    Iterator containing StoredResource's
    * @param type        String identifying StoredResourceIterator type
    * @return StoredResourceIterator
    * @throws DepoException sets DepoErrorCodes.UNKNOWN_RESOURCE_TYPE
    */
   public static StoredResourceIterator create(Iterator iterator, String type) 
      throws DepoException {

      StoredResourceIterator srIterator = null;
      if (type.equals("XMLResource")) { 
         srIterator = new XMLResourceIterator(iterator);
      } else if (type.equals("DAVResource")) {
         srIterator = new DAVResourceIterator(iterator);
      } else {
         throw new DepoException(DepoErrorCodes.UNKNOWN_RESOURCE_TYPE, 0, 
                                 "unknown resource type: " + type);
      }

      return srIterator;

   }

   /**
    * determines of this object has a StoredResource
    * @return boolean
    */
   public boolean hasNext() {
      return this.iterator.hasNext();
   }

   /**
    * returns the next StoredResource
    * @return StoredResource
    */
   public StoredResource next() {
      return (StoredResource)iterator.next();
   }

   public void reset() {
   }
}
