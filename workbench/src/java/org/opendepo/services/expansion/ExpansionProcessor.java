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

import org.opendepo.depo.*;
import org.opendepo.depo.storedresource.StoredResource;
import java.io.*;
import org.dom4j.Document;

import javax.xml.transform.Templates;

/**
  * ExpansionProcessor Abstract Class supports load, transform, and getResult methods
  * and a static method createInstance to factory out aExpansionProcessor such as XSLTExpansionProcessor
  */
public abstract class ExpansionProcessor  {


   /**
     * load the data to be processed by expansion processor
     */
   abstract public void load(String textData);

   abstract public void load(StoredResource templateResource) throws DepoException, IOException;

   abstract public void load(ExpansionTokenCollection expTokCollection) throws DepoException, IOException;

   /**
     * transform the loaded data
     */
   abstract protected void transform(String contextString) throws IOException, DepoException;
   abstract protected void transform(String contextString, String xsltString) throws IOException, DepoException;
   abstract protected void transform(Document dataDocument, String xsltString) throws IOException, DepoException;
   abstract protected void transform(Document dataDocument, Templates  translet) throws IOException, DepoException;

   /**
     * get the transformed data
     */
   abstract public String getResult();
   /**
     * get the input transformation data
     */
   abstract public String getTextData();

   /**
     * factory method to return appropiate expansionProcessor
     * this will eventually make use of procClassName so we don't have to check for procType in Hash
     */
   public static ExpansionProcessor instance(String processorType)
      throws DepoException, IOException
   {

      // return appropiate.  NOTE:  should be no lookup here, needs refining so no hardcoding of procType
      if (processorType.equals("xslt")) {
         return new XSLTExpansionProcessor();
      } else if (processorType.equals("xpath")) {
         return new XPathExpansionProcessor();
      } else if (processorType.equals(AntFilterExpansionProcess.PROCESS_TYPE)) {
          return new AntFilterExpansionProcessor();
      } else {
         throw new DepoException(DepoErrorCodes.NOT_IMPLEMENTED, 
                                 "expansion processor " + processorType + " not supported");
      }
   }


}
