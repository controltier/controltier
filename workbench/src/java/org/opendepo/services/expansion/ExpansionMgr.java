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

//
// $Id: ExpansionMgr.java 8009 2008-03-31 21:19:40Z gschueler $
//

package org.opendepo.services.expansion;


import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.util.HashMap;

import org.opendepo.services.dav.DAVFacility;
import org.opendepo.services.dav.DAVMgr;

import com.networkgps.itnav.ItNavConstants;

import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.storedresource.XMLResource;

import org.apache.log4j.Logger;

import org.dom4j.Document;

import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.Templates;
import javax.xml.transform.stream.StreamSource;


public class ExpansionMgr {

    static Logger logger = Logger.getLogger(ExpansionMgr.class.getName());

    private static HashMap transletHashMap = new HashMap();


    /** No-args Constructor
     */
    public ExpansionMgr() {}

 

    /**
        * Create an Simple text expansion process object using a StoredResource to contain input data
     */
    public ExpansionProcess createSimpleTextExpansionProcess(StoredResource dataResource, 
                            StoredResource templateResource)
    throws DepoException {
        logger.debug("returning a SimpleTextExpansionProcess with dataResource: " + 
                      dataResource.getDocKey() + 
                      " and templateResource path: " + templateResource.getCollection() + "/" + templateResource.getDocKey());
        return (ExpansionProcess) new SimpleTextExpansionProcess(dataResource, templateResource);
    }


    /**
     * Create an Simple text expansion process object with String input data
     */

    public ExpansionProcess createSimpleTextExpansionProcess(String inputSource,
                                                             StoredResource templateResource)
            throws DepoException {
        return (ExpansionProcess) new SimpleTextExpansionProcess(inputSource, templateResource);
    }

    /**
     * Create an Simple text expansion process object with String input data
     */
    public ExpansionProcess createSimpleTextExpansionProcess(String inputSource,
                                                             String templateSource)
            throws DepoException {
        return (ExpansionProcess) new SimpleTextExpansionProcess(inputSource, templateSource);
    }

    /**
     * Create xslt expansion process with Document and template as a StoredResource 
     */
    public ExpansionProcess createXSLTExpansionProcess(Document dataDocument, 
                                                       StoredResource templateResource)
    throws DepoException {
        return (ExpansionProcess) new XSLTExpansionProcess(dataDocument, templateResource);
    }

    /**
     * Create xslt expansion process with Document and template as a String
     */
    public ExpansionProcess createXSLTExpansionProcess(Document dataDocument, 
                                                       String templateString)
    throws DepoException {
        return (ExpansionProcess) new XSLTExpansionProcess(dataDocument, templateString);
    }

   /**
     * Create xslt expansion process with Document and translet
     */
    public ExpansionProcess createXSLTExpansionProcess(Document dataDocument,
                                                       Templates translet)
    throws DepoException {
        return (ExpansionProcess) new XSLTExpansionProcess(dataDocument, translet);
    }


    /**
     * Create Ant filter expansion process with Document and template as a StoredResource
     */
    public ExpansionProcess createAntFilterExpansionProcess(Document dataDocument,
                                                       StoredResource templateResource)
    throws DepoException {
        return (ExpansionProcess) new AntFilterExpansionProcess(dataDocument, templateResource);
    }

   /**
     * Create Ant filter expansion process with Document and template as a StoredResource
     */
   public ExpansionProcess createAntFilterExpansionProcess(String xmlString, String templateContents) throws DepoException {

        StoredResource templateResource = StoredResource.create("DAVResource");
        templateResource.setContents(templateContents);

        XMLResource dataResource = (XMLResource) StoredResource.create("XMLResource");
        dataResource.setContents(xmlString);
        Document dataDocument = dataResource.getContentsAsDOM();

        return this.createAntFilterExpansionProcess(dataDocument, templateResource);
    }



    public void process(ExpansionProcess expansionProcess)  throws IOException,DepoException {
        expansionProcess.process();
    }

    /**
     * add translet for xslPath.  
     * For resourceType = classpath, use xslPath from classloader to obtain inputstream 
     * For resourceType = dav, use xslPath from dav store to obtain inputstream, then add
     * a translet to a hash table indexed by this xslPath
     * 
     */
    public void putTransletFromUri(String xslPath, String resourceType) throws DepoException {
       logger.debug("adding translet for: " + xslPath + " from: " + resourceType);

       InputStream xslInputStream = null;
       if (resourceType.equals("classpath")) {
          // use absolute path as relative to WEB-INF/classes
          logger.debug("getting translet associated with classpath");
          xslInputStream = ExpansionMgr.class.getClassLoader().getResourceAsStream(xslPath);
       } else if (resourceType.equals("dav")) {
          // use dav share path
          logger.debug("getting translet associated with dav share");
          if (! DAVFacility.instance().hasStoredResource(xslPath)) {
             logger.warn("DAV Share does not have stored resource " + xslPath + " uploading to dav ");
             this.copyXformTemplateToDAV(xslPath);
             //throw new DepoException("
             //uploadTemplateFromClassPath(xslPath);
             //return;
          }
          logger.debug("getting stored stored resource for stylesheet " + xslPath);
          StoredResource storedResource = DAVFacility.instance().getStoredResource(xslPath, "TEXT");
          xslInputStream = (InputStream)new ByteArrayInputStream( ((String)storedResource.getContents()).getBytes() );
       } else {
          throw new DepoException(DepoErrorCodes.INVALID_URI, "resource type: " + resourceType + 
                                  " not supported for resource " + xslPath);
       }

       if (null == xslInputStream) {
          logger.error("Unable to get InputStream from path " + xslPath + " throwing DepoException");
          throw new DepoException(DepoErrorCodes.INVALID_URI, "Unable to get InputStream from path " + xslPath);
       }

       logger.debug("creating translet for input stream from stored resource");
       TransformerFactory tfactory = TransformerFactory.newInstance();
       tfactory.setURIResolver(new WBURIResolver(DepoConstants.DOCUMENT_ROOT));
       Templates translet = null;
       try {
          translet = tfactory.newTemplates(
             new StreamSource (xslInputStream)
          );
       } catch (TransformerConfigurationException e) {
          logger.error("Unable to complete transform: "+e.getMessage(),e);
          throw new DepoException(DepoErrorCodes.EXPAND_TRANSFORMATION_ERROR, 0, e.getMessage());
       }

       logger.debug("adding translet for " + xslPath + " to hash of translets");

       ExpansionMgr.transletHashMap.put(xslPath, translet);
       //this.transletHashMap.put(xslUri, tfactory); I don't know if this is needed
    }

    /**
     * return a translet for given template identified by xslPath 
     * if translet does not exist, one will be created 1st.
     */
    public Templates getTransletFromUri(String xslPath, String resourceType) {
       // if one does not exist on hash, create one
       if (null == ExpansionMgr.transletHashMap.get(xslPath))  {
          logger.debug("xslPath " + xslPath + " not present, creating translet");
          try {
             this.putTransletFromUri(xslPath, resourceType);
          } catch (DepoException e) {
             logger.error("Unable to create translet for stylesheet: " + xslPath); 
             return (Templates)null;
          }
       }
       logger.debug("returning translet");
       return (Templates)ExpansionMgr.transletHashMap.get(xslPath);
    }

    /**
     * upload supported templates from the classpath to the dav share
     */
    public void copyXformTemplateToDAV(String xslPath) throws DepoException {
       DAVMgr davMgr = DAVFacility.instance();

       InputStream is = null;
       if (xslPath.equals(DepoConstants.DAV_URI + ItNavConstants.COLONY_XFORM_TEMPLATE_PATH)) {
          logger.debug("uploading DepoConstants.DAV_URI + ItNavConstants.COLONY_XFORM_TEMPLATE_PATH");
          is = ExpansionMgr.class.getClassLoader().getResourceAsStream(ItNavConstants.COLONY_XFORM_TEMPLATE_RESOURCE);
          if (null == is) {
             logger.error("template identified by " + xslPath + " not found in classpath, throwing DepoException");
             throw new DepoException(DepoErrorCodes.NO_SUCH_RESOURCE, "template identified by " + xslPath + 
                                  " not found in classpath");
          }
       } else {
          logger.error("template identified by " + xslPath + " not suppored by translet");
          throw new DepoException(DepoErrorCodes.INVALID_URI, "template identified by " + xslPath + 
                                  " not suppored by translet");
       }

       String colUri = DepoConstants.DAV_URI+"/"+ItNavConstants.COLONY_XFORM_TEMPLATE_DIR;

       // ensure collection for template: ItNavConstants.COLONY_XFORM_TEMPLATE_DIR, exists.
       if (! davMgr.hasStoredCollection(colUri)) {
          logger.debug("adding stored collection " + colUri);
          davMgr.addStoredCollection(colUri);
       }

       logger.debug("creating davResource: " + ItNavConstants.COLONY_XFORM_TEMPLATE_NAME);
       StoredResource res = StoredResource.create(ItNavConstants.COLONY_XFORM_TEMPLATE_NAME,
            colUri, "DAVResource","TEXT");

       if(davMgr.addStoredResource(res,is, false)){
          logger.debug("returning davResource");
       } else {
          logger.error("failed to upload  to dav share");
          throw new DepoException(DepoErrorCodes.RESOURCE_STORAGE_ERROR, "Failed to copy template to DAV share");
       }
       // create DAVResource for ItNavConstants.COLONY_XFORM_TEMPLATE_NAME in ItNavConstants.COLONY_XFORM_TEMPLATE_DIR
       // davMgr.addStoredResource(the davresource)
    }

    /** 
     * Check if the string parses as valid XSL.
     * @return true if it is valid XSL, false if not 
     * @throws DepoException if it doesn't parse or there is an error
     */
    public boolean isValidXSL(String xsltString) throws DepoException{
         return XSLTExpansionProcessor.validateXSL(xsltString);
    }



}
