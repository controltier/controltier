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

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.InputStream;
import org.dom4j.Document;


/**
 * StoredResource is an abstract class representiing a resource stored in the StorageFacility or 
   DAVFacility.
 * There are create factory methods for returning the appropiate concrete class.
 * @author        Chuck Scott
 */
public abstract class StoredResource {

   // document identifier
   private String docKey;

   // collection path
   private String collection;

   // resource type
   private String resourceType;

   // content type
   private String contentType;

   //
   // public concrete methods
   //

   // getDocKey() ~ getKeyName()
   // setDocKey() ~ setKeyName()
   // [ get|set ]DocKey() and [ get|set ]KeyName() are identical and are aliased for 
   // historical reasons. We should rectify this by eliminating usage of set|getDocKey()

   /**
    * gets the document name
    * @return String
    */
   public String getDocKey() { return this.docKey; }
   /**
    * gets the document name 
    * @return String
    */
   public String getKeyName() { return this.getDocKey(); }

   /**
    * gets the collection path 
    * @return String
    * <p>aliased to getDocKey()</p>
    */
   public String getCollection() { return this.collection; }

   /**
    * gets the resource type
    * @return String
    */
   public String getResourceType() { return this.resourceType; }

   /**
    * gets the content type
    * @return String
    */
   public String getContentType() { return this.contentType; }


   /**
    * sets the document name
    * @param     String containing document name
    */
   public void setDocKey(String docKey) {
      this.docKey = docKey;
   }

   /**
    * sets the document name
    * @param     String containing document name
    * <p>aliased to setDocKey()</p>
    */
   public void setKeyName(String keyName) {
      this.setDocKey(keyName);
   }

   /**
    * sets the collection path
    * @param     String containing collection path
    */
   public void setCollection(String collection) {
      this.collection = collection;
   }

   /**
    * sets the resource type
    * @param     String containing the resource type
    */
   public void setResourceType(String resourceType) {
      this.resourceType = resourceType;
   }

   /**
    * sets the content type
    * @param     String containing the content type
    */
   public void setContentType(String contentType) {
      this.contentType = contentType;
   }

   //
   //static factory methods
   //
   /**
     * create StoredResource
     * @param resourceName       String identifying name of resource
     * @param collection         String identifying path to the collection
     * @param resourceType       String identifying type of resource (allowed values:  XMLResource|DAVResource)
     * @return StoredResource
     * @throws DepoException     checks for valid resource, sets DepoErrorCodes.INVALID_RESOURCE if invalid
     * <p>default contentType is TEXT</p>
     */
   static public StoredResource create(String resourceName, String collection, String resourceType)
      throws DepoException {

      return StoredResource.create(resourceName, collection, resourceType, null);
   }

   /**
     * create StoredResource
     * @param resourceName       String identifying name of resource
     * @param collection         String identifying path to the collection
     * @param resourceType       String identifying resource type (allowed values:  XMLResource|DAVResource)
     * @param contentType        String content type (allowed values:  TEXT|BINARY)
     * @return StoredResource
     * @throws DepoException     checks for valid resource, sets DepoErrorCodes.INVALID_RESOURCE if invalid
     * <p>NOTE:  BINARY content type is only applicable to a DAVResource which handles both types</p>
     */
   static public StoredResource create(String resourceName, String collection, String resourceType,
                                       String contentType)
      throws DepoException {

      return StoredResourceCreator.create(resourceName, collection, resourceType, contentType);
   }

   /**
     * create StoredResource
     * @param resourceType       String identifying resource type (allowed values:  XMLResource|DAVResource)
     * @return StoredResource
     * @throws DepoException     checks for valid resource, sets DepoErrorCodes.INVALID_RESOURCE if invalid
     */
   static public StoredResource create(String resourceType) throws DepoException {
      return StoredResourceCreator.create(resourceType);
   }

   //
   // Methods to be overridden if necessary
   //

   /**
    * gets contents from document as a dom4j DOM 
    * @return Document
    * @throws DepoException
    * <p>Default implementation does nothing, requires overriding method and is needed
    *    for XMLResource</p>
    * <p>Override is optional for DAVResource since it may not need to support xml</p>
    */
   public Document getContentsAsDOM() throws DepoException {return null;}

   /**
    * gets contents from document as a w3c Document
    * @return org.w3c.dom.Document
    * @throws DepoException
    * <p>Default implementation does nothing, requires overriding method and is needed
    *    for XMLResource</p>
    * <p>Override is optional for DAVResource since it may not need to support xml</p>
    */
   public org.w3c.dom.Document getContentsAsDOMTree() throws DepoException {return null;}


   /**
    * validator of document contents
    * @return boolean
    * <p>Default implementation does nothing, requires overriding method and is needed
    *    for XMLResource</p>
    * <p>Override is optional for DAVResource since it may not need to support xml</p>
    */
   public boolean contentIsValid() {return true;}

   /**
    * validator of document contents
    * @return boolean
    * <p>see contentIsValid()</p>
    */
   public boolean contentIsValidXml() { return this.contentIsValid(); }



   //
   // abstract methods, requires implementation
   //

   /**
    * getContents interface.  returns an Object which will be casted at runtime.
    * @return Object
    * @throws DepoException
    */
   public abstract Object getContents() throws DepoException; 

   /**
    * setContents interface.  
    * It is recommended that implementing method catches ClassCastException and throws DepoException
    * @param Object
    * @throws DepoException
    */
   public abstract void setContents(Object contents) throws DepoException;

   /**
    * set contents from a File object
    * @param File   input File object 
    * @throws IOException,FileNotFoundException
    */
   public abstract void setContents(File file) throws IOException;

   /**
    * set contents from a Reader object
    * @param Reader   Reader input object
    * @throws IOException
    */
   public abstract void setContents(Reader reader) throws IOException;

   /**
    * set contents from an InputStream
    * @param InputStream   InputStream input object
    * @throws IOException
    */
   public abstract void setContents(InputStream inputStream) throws IOException;

   /**
    * set contents from a dom4j Document
    * @param Document   dom4j input Document
    * @throws IOException
    */
   public abstract void setContents(Document doc) throws IOException;


}
