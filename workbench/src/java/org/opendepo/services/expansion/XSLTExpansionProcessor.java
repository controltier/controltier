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

import org.apache.log4j.Logger;
import org.apache.xerces.jaxp.DocumentBuilderFactoryImpl;
import org.apache.xpath.XPathAPI;
import org.dom4j.Document;
import org.dom4j.io.DocumentSource;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.storedresource.StoredResource;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;




/**
  * Concrete Expansion Processor for xslt
  */
public class XSLTExpansionProcessor extends ExpansionProcessor {

   static Logger logger = Logger.getLogger(XSLTExpansionProcessor.class.getName());

   public final static String DOCUMENT_ROOT = DepoConstants.DOCUMENT_ROOT;

   //private Templates translet = null;

   /**
     * textData is the xslt code to eval
     */
   private String textData = null;

   /**
     * results of eval stored here
     */
   private String resultData = null;

   /**
     * data member containing reference to the parser being used for xslt
     */
   private DocumentBuilder documentBuilder = null;

   /**
     * constructor initiates the DocumentBuilder via DocumentBuilderFactoryImpl
     */
   public XSLTExpansionProcessor() 
      throws IOException
   {

      DocumentBuilderFactoryImpl docBuilderFactory = new DocumentBuilderFactoryImpl();
      try {
          this.documentBuilder = docBuilderFactory.newDocumentBuilder();
      }
      catch (ParserConfigurationException e) {
         throw new IOException(e.getMessage());
      }

   }

   /**
     * when we load the textData we just set the associated datamember
     */
   public void load(String textData) {
      this.textData = textData;
   }

   public void load(StoredResource templateResource) 
      throws DepoException, IOException {

      //this.textData = templateResource.getContents();
      this.textData = (String)templateResource.getContents();
   }

   public void load(ExpansionTokenCollection expTokCollection) 
      throws DepoException, IOException {

      this.textData = expTokCollection.getContentsAsString();
      logger.debug("XSLTExpansionProcessor.load(ExpansionTokenCollection), textData is " + this.textData);


   }

   /**
     * transform takes textData and runs xpath eval on it and stores into resultData datamember
     */
   protected void transform(String contextString) 
      throws IOException, DepoException
   {

      logger.debug("XSLTExpansionProcessor.transform(String), contextString is: " + contextString);
      logger.debug("XSLTExpansionProcessor.transform(String), this.textData is: " + this.textData);

      // we use ByteArrayInputStream since DocumentBuilder.parse() likes it so we convert
      // contextString to a byte[] array as its param
      org.w3c.dom.Document docContextString = null;
      try {
         // get a w3c conformant Document from DocumentBuilder parse() method representing contextString
         logger.debug("XSLTExpansionProcessor.transform(String), parsing w/DocumentBuilder");
         docContextString = this.documentBuilder.parse(new ByteArrayInputStream(contextString.getBytes()));
      } 
      catch (SAXException e) {
         String msg = e.getMessage();
         logger.error("XSLTExpansionProcessor.transform(String), caught SAXException, throwing DepoException, message: " + 
                       msg);
         throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, msg);
      }

      // use XPath via XPathAPI
      XPathAPI xpathAPI = new XPathAPI();
      String resultData = null;
      try {
         // call eval method to XPathAPI using textData on contextString
         // and convert to a String format before setting resultData
         logger.debug("XSLTExpansionProcessor.transform(String), running XPathAPI.eval()");
         resultData = xpathAPI.eval((Node)docContextString, this.textData).toString();
      } catch (TransformerException e) {
         String msg = e.getMessage();
         logger.error("XSLTExpansionProcessor.transform(String), caught TransformerException, throwing DepoException, message: " + 
                      msg);
         throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, msg);
      }

      // assign desired results to datamember
      logger.debug("XSLTExpansionProcessor.transform(String), setting resultData");
      this.resultData = resultData;

   }


   protected void transform(Document dataDocument, Templates translet) 
      throws IOException, DepoException 
   {

     logger.debug("transforming against translet");

      Transformer serializer = null;
      try {
         serializer = translet.newTransformer();
      } catch (TransformerConfigurationException e) {
          logger.error("Unable to complete transform: "+e.getMessage(),e);
          throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, 0, e.getMessage());
      }

      StringWriter sw = new StringWriter();

      try {
         //serializer.transform( new StreamSource( new StringReader(contextString)), new StreamResult(sw));
         serializer.transform(
            new DocumentSource(dataDocument), 
            new StreamResult(sw)
         );
      } catch (TransformerException e) {
          throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, 0, e.getMessage());
      }

      this.resultData = sw.toString().trim();
      logger.debug("XSLTExpansionProcessor.transform(), resultData is " + this.resultData);
   
   }

   protected void transform(String dataString, String xsltString)
      throws IOException, DepoException 
   {
      throw new DepoException(DepoErrorCodes.NOT_SUPPORTED, "string based stylesheets not supported");
   }

   protected void transform(Document dataDocument, String xsltString) 
      throws IOException, DepoException
   {

long start = System.currentTimeMillis();


      Transformer serializer = null;
      try {
         // get instance of TransformerFactory and apply UriResolver, WBURIResolver, to map "/" to the  document root
         // (root of servlet context) of the app so stylesheets can be softcoded to reference other stylesheets via 
         // xsl:import/xsl:include.  This avoids using absolute path names or using a hyperlink containing interface and 
         // port number.
         TransformerFactory tfactory = TransformerFactory.newInstance();
         logger.debug("Setting transformer DOCUMENT_ROOT to " + DOCUMENT_ROOT);
         tfactory.setURIResolver(new WBURIResolver(DOCUMENT_ROOT));
         serializer = tfactory.newTransformer(
            new StreamSource (
               new StringReader (xsltString)
            )
         );

      } catch (TransformerConfigurationException e) {
          logger.error("Unable to complete transform: "+e.getMessage(),e);
          throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, 0, e.getMessage());
      }

 
      StringWriter sw = new StringWriter();

      try {
         //serializer.transform( new StreamSource( new StringReader(dataString)), new StreamResult(sw)); 
         serializer.transform(
            new DocumentSource(dataDocument), 
            new StreamResult(sw)
         );
      } catch (TransformerException e) {
          throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, 0, e.getMessage());
      }

long elapsed = System.currentTimeMillis()-start;

logger.debug("Transformer Factory took " + elapsed + " seconds");


      this.resultData = sw.toString().trim();

      logger.debug("XSLTExpansionProcessor.transform(), resultData is " + this.resultData);
   }

   /**
     * return desired results back to ExpansionFacility
     */
   public String getResult() {
      return this.resultData;
   }

   public String getTextData() {
      return this.textData;
   }



    /**
     * ErrorListener to listen to parsing errors
     */
    private static class myErrorListener implements ErrorListener{
        boolean error=false;
        public void error(TransformerException exc){
            logger.error(exc.getException());
            error=true;
        }
        public void warning(TransformerException exc){
            logger.warn(exc.getException());
        }
        public void fatalError(TransformerException exc){
            logger.error(exc.getException());
            error=true;
        }
        public boolean isError(){
            return error;
        }
    }
   
    /**
     * Check if an XSL string is valid.
     * @return true if the string is valid, false if not
     * @throws DepoException if it is invalid, or there is an error
     */
   public static boolean validateXSL(String xsltString) throws DepoException{
       

      logger.debug("XSLTExpansionProcessor.validateXSL(String), xsltString is " + xsltString);

      Transformer serializer = null;
      try {
         TransformerFactory tfactory = TransformerFactory.newInstance();
         tfactory.setURIResolver(new WBURIResolver(DOCUMENT_ROOT));
         myErrorListener el = new myErrorListener();
         tfactory.setErrorListener(el);
         serializer = tfactory.newTransformer(
            new StreamSource (
               new StringReader (xsltString)
            )
         );
          return !el.isError();

      } catch (TransformerConfigurationException e) {
          logger.error("Unable to validate XSL: "+e.getMessage(),e);
          throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, 0, e.getMessage());
      }
   }


}
