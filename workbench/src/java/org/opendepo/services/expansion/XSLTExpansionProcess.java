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
// $Id: XSLTExpansionProcess.java 8009 2008-03-31 21:19:40Z gschueler $
//

package org.opendepo.services.expansion;


import java.io.IOException;

import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.context.ContextPath;

import org.opendepo.depo.storedresource.StoredResource;

import org.apache.log4j.Logger;

import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.DocumentException;

import javax.xml.transform.Templates;



public class XSLTExpansionProcess implements ExpansionProcess {

    static Logger logger = Logger.getLogger(XSLTExpansionProcess.class.getName());

    private boolean cachedTemplate = false;

    // set from constructor
    private StoredResource templateResource;
    private String templateSource;
    private Templates translet;

    // the data that we want to transform
    private Document dataDocument;

    // the processor doing the transformation
    protected ExpansionProcessor expProc;
    
    // the desired results
    private String results;


    public XSLTExpansionProcess(Document dataDocument, StoredResource templateResource) 
    throws DepoException {
        this(dataDocument,templateResource,"xslt");
    }
    public XSLTExpansionProcess(Document dataDocument, StoredResource templateResource, String procType) 
    throws DepoException {
        try {
           this.expProc = ExpansionProcessor.instance(procType);
        } catch (IOException e) {
           logger.error("XSLTExpansionProcess constructor, caught IOException message " +
                        e.getMessage() + " throwing DepoException");
           throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, 0, 
                                   e.getMessage());
        }
        this.setDataDocument(dataDocument);
        this.templateResource = templateResource;
    }

    public XSLTExpansionProcess(Document dataDocument, String templateString)
            throws DepoException {
        this(dataDocument, templateString, "xslt");
    }
    public XSLTExpansionProcess(Document dataDocument, String templateString, String procType)
            throws DepoException {
        try {
            this.expProc = ExpansionProcessor.instance(procType);
        } catch (IOException e) {
            logger.error("XSLTExpansionProcess constructor, caught IOException message " +
                         e.getMessage() + " throwing DepoException");
            throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, 0,
                                    e.getMessage());
        }
        this.setDataDocument(dataDocument);
        this.templateSource = templateString;
        this.templateResource=null;
    }

    public XSLTExpansionProcess(Document dataDocument, Templates translet)
            throws DepoException {

        logger.debug("constructing new XSLTExpansionProcess for translet");

        try {
            this.expProc = ExpansionProcessor.instance("xslt");
        } catch (IOException e) {
            logger.error("XSLTExpansionProcess constructor, caught IOException message " +
                         e.getMessage() + " throwing DepoException");
            throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, 0,
                                    e.getMessage());
        }
        this.setDataDocument(dataDocument);
        this.translet = translet;
        this.cachedTemplate = true;


    }

    /**
      * dataResource represents the input data to transform
      */
    protected void setDataDocument(StoredResource dataResource) throws DepoException {
        
        String dataResourceContents = (String)dataResource.getContents();

        logger.debug("setDataSource() : dataResourceContents data is " + dataResourceContents);

        // this shouldn't happen, but if null, throw an exception
        if (dataResourceContents == null || dataResourceContents.equals("") ) {

            logger.debug("setDataSource() : dataResourceContents data is null throwing DepoException");

            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, 
                                    "dataSource is null or empty");
        }

        // set the datamember with views contents
        this.setDataDocument(dataResourceContents);

    }

    /**
      * Set data source as a String
      */
    protected void setDataDocument(String dataResourceContents) throws DepoException {
        Document dataDocument = null;
        try {
           dataDocument = DocumentHelper.parseText(dataResourceContents);
        } catch (DocumentException e) {
           logger.error("cannot set dataDocument due to unable to parse dataResourceContents: " + e.getMessage() + 
                        " throwing DepoException");
           throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, 0, 
              "cannot set dataDocument due to unable to parse dataResourceContents: " + e.getMessage());
        }
        this.setDataDocument(dataDocument);
    }

    protected void setDataDocument(Document dataDocument) {
       this.dataDocument = dataDocument;
    }
    
    

    /**
      * not necessary as xslt has been loaded via constructor (templateResource)
      */
    public void loadTemplate() throws DepoException, IOException {

       if (this.cachedTemplate) {
          logger.debug("template is cached, not loading");
          return;
       }

       logger.debug("services.expansion.XSLTExpansionProcess.loadTemplate()," +
          " loading " + this.templateResource + " into ExpansionProcessor");
        if(null != templateResource){
            this.expProc.load(this.templateResource);
        }else if(null != templateSource){
            this.expProc.load(templateSource);
        }else{
            throw new DepoException(DepoErrorCodes.MAP_TRANSFORM_ERROR, "No template source found");
        }
    }

    /**
      * not necessary since parsing is not needed on a well formed xml doc
      */
    public void parseTemplate()  throws DepoException, IOException {


    }
    
    /**
      * Use XSLTExpansinonProcessor via ExpansionProcess interface to do the transform
      */
    protected void transform()  throws IOException,DepoException {

       logger.debug("services.expansion.XSLTExpansionProcess.transform()," +
          " transforming");

       if (this.cachedTemplate)  {
          logger.debug("transforming contents from byte encoded translet");
          //this.expProc.transform(this.dataResourceContents, this.translet);
          this.expProc.transform(this.dataDocument, this.translet);
       } else { 
          logger.debug("transforming contents from text based xsl");
          //this.expProc.transform(this.dataResourceContents, this.expProc.getTextData());
          this.expProc.transform(this.dataDocument, this.expProc.getTextData());
       }
       logger.debug("services.expansion.XSLTExpansionProcess.transform()," +
          " getting results from ExpansionProcessor");
        this.results = this.expProc.getResult();
    }

    /**
      * return transform results
      */
    public String getResults() {
        return this.results;
    }

    public void setTemplateResource(StoredResource templateResource) {
        this.templateResource = templateResource;
    }

    public StoredResource getTemplateResource() {
        return this.templateResource;
    }

    /**
      * load, parse, and transform from here
      */
    public void process() throws DepoException, IOException {
        this.loadTemplate();
        this.parseTemplate();
        this.transform();
    }

    public void setResults(String results) {
        this.results = results;
    }
    
}
