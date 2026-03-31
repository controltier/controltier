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

package org.opendepo.services.expansion;

import java.io.*;

import org.apache.xerces.parsers.*;
import org.xml.sax.*;

import org.opendepo.depo.*;


/**
  * ExpansionToken is a token that either has xml to expand or is passthru data
  * Each token will be collected into a collection that represents the data in correct order
  * for processing
  */


public class ExpansionToken {

   /**
     * boolean whether current token is an expandable one or not
     */
   private boolean expandable;

   /**
     * the string of xml to expand
     */
   private String tokenString = null;

   /**
     * if provided, the stylesheet data to apply
     */
   private String xslString = null;


   /**
     * aTextParser invokes us with tokenString and boolean on whether it is expandable or not
     */
   public ExpansionToken(String tokenString, boolean isExpandable)
      throws IOException, DepoException {


      /**
        * If tokenString is not expandable, indicate so, and then ensure any generic xml is 
        * encoded before it gets sent to the XSLT transformation engine.
        *
        * If tokenString is expandable, indicate so, and then convert all <depo:expand>"xpath"</depo:expand>
        * tokens to their respective <xsl:value-of .../> xpath stmt.
        */
      if (!isExpandable) {
         this.expandable = false;
         this.tokenString = this.encodeNonDepoXML(tokenString);
      } else {
         this.expandable = true;
         this.tokenString = this.depoXML2XPath(tokenString);
      }
   }

   /**
     * ExpansionFacility invokes us here to create an ExpansionToken with xml data to transform
     * and the stylesheet data to apply
     */
   public ExpansionToken(String xmlData, String xslString)
      throws IOException, DepoException {
       this.tokenString = xmlData;
       this.xslString = xslString;
       this.expandable = true;
   }

   /**
     * return value of tokenString datamember which is data to be transformed
     */
   public String getTokenString() {
      return this.tokenString;
   }

   /**
     * return value of xslString datamember 
     */
   public String getXslString() {
      return this.xslString;
   }

   /**
     * returns whether this token object is an expandable one
     */
   public boolean isExpandable() {
      return this.expandable;
   }

   /**
     * obtain processorType
     */
   public String getProcessorType() {

      if (null != this.xslString) {
         return "xslt";
      }

      return "xpath";
   }

   private String encodeNonDepoXML(String str) throws DepoException {

      return org.opendepo.services.expansion.Util.xmlEncode(str);
   }

   /** converts depo:expand to xsl:value-of counter part, such as: 
    * <depo:expand processor="xpath">/viewdoc/entities/entity[@role=['"]target['"]]/resources/setting[name=['"]IPCKEY['"]]/value</depo:expand> 
    *  => 
    *  <xsl:value-of select="/viewdoc/entities/entity[@role='target']/resources/setting[name='IPCKEY']/value"/> 
    */
   private String depoXML2XPath(String str) {

      int xpathStart = str.indexOf('>') + 1;
      int xpathEnd = str.lastIndexOf('<'); 
      String xpathString = ( str.substring(xpathStart, xpathEnd) ).replace('"','\'');


      return "<xsl:value-of select=\"" + xpathString + "\"/>";

   }

}
