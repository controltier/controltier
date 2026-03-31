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

import java.io.File;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.StringReader;
import java.io.StringReader;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.io.Reader;
import java.io.FileReader;
import java.io.BufferedReader;
import org.dom4j.Document;
import org.dom4j.io.SAXReader;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import org.dom4j.DocumentException;
import org.dom4j.io.DOMWriter;

import org.apache.log4j.Logger;


import org.apache.log4j.Logger;



public class XMLResource extends StoredResource { 

   static Logger logger = Logger.getLogger(StoredResource.class.getName());


   // will only be String (as opposed to sister class DAVResource which can be either)
   private StringBuffer contents = new StringBuffer();

   /**
    * Constructor w/o docKey and collection identifiers
    */
   public XMLResource(String resourceType) {
      this.setResourceType(resourceType);
      this.setContentType("TEXT");
   }

   public XMLResource(String docKey, String collection, String resourceType) {
      this.setResourceType("XMLResource");
      this.setDocKey(docKey);
      this.setCollection(collection);
      this.setContentType("TEXT");
      this.setResourceType(resourceType);
   }

   public void setContents(File inFile) throws IOException {
      BufferedReader is = null;

      if (inFile.canRead()) {
         is = new BufferedReader(new FileReader(inFile.getPath()));
      } else {
         throw new IllegalArgumentException("file not readable " +inFile.getPath());
      }
      this.setContents(is);
   }

   public void setContents(Reader reader) throws IOException {
      BufferedReader is = new BufferedReader(reader);

      this.contents.delete(0, this.contents.length()); 

      String s = null;
      while ((s = is.readLine()) != null) {
         this.contents.append(s);
      }
      is.close();
   }


   public void setContents(InputStream inputStream) throws IOException {
   }



   public void setContents(Object contents) throws DepoException {
      this.checkContentType(contents);
      this.setContents((String)contents);
   }

   private void setContents(String contents) {
      this.contents.insert(0, contents);
   }


   public Object getContents() throws DepoException {
      if (this.contents.length() < 0) return (String)null;
      return this.contents.toString();
   }


   private void checkContentType(Object contents) throws DepoException {
      String stringContents = null;
      try {
         stringContents = (String)contents;
      } catch (ClassCastException e) {
         throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0,
                                 "cannot cast contents to String");
      }
   }

   public void setContents(Document doc) throws IOException {
        // Write it out to  string
        StringWriter sw = new StringWriter();
        OutputFormat outformat = OutputFormat.createPrettyPrint();
        outformat.setEncoding( "UTF-8" );
        outformat.setExpandEmptyElements( true );
        XMLWriter writer = new XMLWriter(sw, outformat);
        writer.write( doc );
        writer.flush();
        this.setContents( sw.toString() );
    }

   public Document getContentsAsDOM() throws DepoException {

      SAXReader xmlReader = new SAXReader();
      Document document = null;

      String xmlcontents = this.contents.toString();
      if (null == xmlcontents || "".equals(xmlcontents)) {
         String msg = "StoredResource contains no data, cannot parse";
         logger.error(msg);
         throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, msg);
      }

      try {
         document = xmlReader.read(
            new StringReader(xmlcontents)
         );
      } catch (DocumentException e) {
         logger.error("failed to parse xmlcontents: " + e.getMessage());
         throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, e.getMessage());
      }

      return document;

   }

   public org.w3c.dom.Document getContentsAsDOMTree() throws DepoException {
      org.w3c.dom.Document domTree = null;
      DOMWriter writer = new DOMWriter();

      try {
         domTree = writer.write( this.getContentsAsDOM() );
      } catch (DocumentException e) {
         throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, e.getMessage());
      }
      return domTree;
   }

   public boolean contentIsValid() {
        boolean isValid = false;

        try {
            // Create an input stream for the SAXReader
            SAXReader xmlReader = new SAXReader();
            Document doc = xmlReader.read(
                              new StringReader( this.contents.toString() )
                           );
            isValid = true;
        } catch (DocumentException e) {
            logger.error("failed to parse contents: " + e.getMessage());
        }
        return isValid;
   }



}
