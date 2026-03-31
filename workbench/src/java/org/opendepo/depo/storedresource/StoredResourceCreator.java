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
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;

/**
 * Factory class for returning a concrete StoredResource object such as XMLResource or DAVResource
 * @author  Chuck Scott
 */
public class StoredResourceCreator {

   /**
    * returns DAVResource or XMLResource as a StoredResource 
    * @param  resourceType    String identifying resource type
    * @return StoredResource  
    * @throws DepoException   sets DepoErrorCodes.UNKNOWN_RESOURCE_TYPE if resourceType is invalid
    */
   public static StoredResource create(String resourceType) throws DepoException {
      if (resourceType.equals("DAVResource")) {
            return new DAVResource(resourceType);
      } else if (resourceType.equals("XMLResource")) {
         return new XMLResource(resourceType);
      } else {
         throw new DepoException(DepoErrorCodes.UNKNOWN_RESOURCE_TYPE, 0,
                                 "unknown resource type: " + resourceType);
      }
   }

   /**
    * returns DAVResource or XMLResource as a StoredResource 
    * @param  resourceName    String identifying resource name
    * @param  collection      String identifying collection path
    * @param  resourceType    String identifying resource type
    * @param  contentType     String identifying resource's content type
    * @return StoredResource  
    * @throws DepoException   sets DepoErrorCodes.UNKNOWN_RESOURCE_TYPE if resourceType is invalid
                              sets DepoErrorCodes.UNKNOWN_CONTENT_TYPE if contentType is invalid
    */
   public static StoredResource create(String resourceName, String collection, String resourceType,
                                          String contentType)
   throws DepoException {


      if (resourceType.equals("DAVResource")) {
         if (null == contentType) {
            return new DAVResource(resourceName, collection, resourceType);
         } else {
            if ( !contentType.equals("TEXT") && !contentType.equals("BINARY") ) {
               throw new DepoException(DepoErrorCodes.UNKNOWN_CONTENT_TYPE, 0,
                                 "unknown content type: " + contentType);
            } 
            return new DAVResource(resourceName, collection, resourceType, contentType);
         }
      } else if (resourceType.equals("XMLResource")) {
         return new XMLResource(resourceName, collection, resourceType);
      } else {
         throw new DepoException(DepoErrorCodes.UNKNOWN_RESOURCE_TYPE, 0,
                                 "unknown resource type: " + resourceType);
      }

   }
}
