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

import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import java.util.Vector;
import java.util.Iterator;

// ProjectMgr, ProjectHelper, DocumentMgr, IndexHelper, LastInstanceChangesQuery, LastMapChangesQuery, VersionMgr
// convert StoredResourceSet to this object


/**
 * StoredCollection represents a collection stored in the StorageFacility or DAVFacility.
 * There are create factory methods for returning the appropiate concrete class.
 * @author  Chuck Scott
 */
public class StoredCollection {
   private String name;
   private String type;
   protected Vector storedResourceList = new Vector();

   /**
    *  constructs a stored collection
    *  @param type    String identifying type of collection
    */
   protected StoredCollection(String type) {
      this.setType(type);
   }

   /**
    *  sets name of collection
    *  @param name    String identifying name of collection
    */
   public void setName(String name) {
      this.name = name;
   }

   /**
    *  gets name of collection
    *  @return String
    */
   public String getName() { return this.name; }

   /**
    *  sets type of collection
    *  @param String
    */
   public void setType(String type) {
      this.type = type;
   }

   /**
    *  gets type of collection
    *  @return String
    */
   public String getType() { return this.type; }

//


   // eliminate getStoredResourceAt(int)

   /**
    *  adds a StoredResouce to the collection
    *  @param StoredResource  StoredResource to add
    */
   public void add(StoredResource storedResource) {
      this.storedResourceList.add(storedResource);
   }

   /**
    *  adds StoredResouce's to the collection
    *  @param StoredResourceIterator  StoredResourceIterator identifying StoredResouce's
    */
   public void add(StoredResourceIterator iterator) {
      while (iterator.hasNext()) {
         StoredResource storedResource = iterator.next();
         this.add(storedResource);
      }
   }

   /**
    *  determines if the StoredCollection is empty 
    *  @return boolean
    */
   public boolean isEmpty() {
      return storedResourceList.isEmpty();
   }

   /**
    *  gets a StoredResourceIterator from the collection
    *  @return StoredResourceIterator
    */
   public StoredResourceIterator getIterator() {
      try {
         return StoredResourceIterator.create(this.storedResourceList.iterator(), this.getType());
      } catch (DepoException e) {
         return null;
      }
   }

   /**
    *  returns the size of the collection
    *  @return int
    */
   public int sizeOf() {
      return storedResourceList.size();   
   }


   //
   // static Factory methods
   //

   /**
    *  returns a StoredCollection based on name and type
    *  @param name               String identifying path to collection
    *  @param type               String identifying type of collection
    *  @return StoredCollection
    *  @throws DepoException     sets DepoErrors.UNKNOWN_RESOURCE_TYPE if type is unknown
    */
   public static StoredCollection create(String name, String type) 
      throws DepoException {

      StoredCollection collection = null;
      if (type.equals("XMLResource")) {
         collection = new XMLCollection(name);
      } else if (type.equals("DAVResource")) {
         collection = new DAVCollection(name);
      } else {
         throw new DepoException(DepoErrorCodes.UNKNOWN_RESOURCE_TYPE, 0,
                                 "unknown resource type: " + type);
      }

      return collection;
   }

   /**
    *  returns a StoredCollection based on type
    *  @param type               String identifying type of collection
    *  @return StoredCollection
    *  @throws DepoException     sets DepoErrors.UNKNOWN_RESOURCE_TYPE if type is unknown
    */
   public static StoredCollection create(String type) 
      throws DepoException {

      StoredCollection collection = null;
      if (type.equals("XMLResource")) {
         collection = new XMLCollection();
      } else if (type.equals("DAVResource")) {
         collection = new DAVCollection();
      } else {
         throw new DepoException(DepoErrorCodes.UNKNOWN_RESOURCE_TYPE, 0,
                                 "unknown resource type: " + type);
      }
      return collection;
   }

}
