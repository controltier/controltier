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
// $Id: SimpleTextExpansionProcess.java 8009 2008-03-31 21:19:40Z gschueler $
//

package org.opendepo.services.expansion;


import java.io.IOException;

import org.apache.log4j.Logger;

import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.context.ContextPath;

import org.opendepo.services.expansion.parser.TextParser;
import org.opendepo.depo.storedresource.StoredResource;

import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.DocumentException;




public class SimpleTextExpansionProcess implements ExpansionProcess {

    static Logger logger = Logger.getLogger(SimpleTextExpansionProcess.class.getName());


    // set from constructor
    private StoredResource templateResource;

    private String templateSource;
    
    // templateUri data parsed into tokens
    private ExpansionTokenCollection templateTokenCollection;

    // templateTokenCollection  transformed into expanded tokens (where necessary)
    private ExpansionTokenCollection transformedTokenCollection;

    // the data of the context view we want to use to expand with
    private String contextViewContents;

    
    // the desired results
    private String results;

    /**
     * Constructor with ContextPath/StoredResource
     */

    public SimpleTextExpansionProcess(String inputSource, String  templateSource) throws DepoException {
        this.setDataSource(inputSource);
        this.templateSource = templateSource;
        this.templateResource = null;
    }

    /**
        * Constructor with ContextPath/StoredResource
     */

    public SimpleTextExpansionProcess(String inputSource, StoredResource templateResource) throws DepoException {
        this.setDataSource(inputSource);
        this.templateResource = templateResource;
    }


    /** 
        * Constructor with StoredResource/StoredResource
     */
    public SimpleTextExpansionProcess(StoredResource inputResource, StoredResource templateResource) throws DepoException {
        this.setDataSource(inputResource);
        this.templateResource = templateResource;
    }

    

    protected void setDataSource(StoredResource contextViewResource) throws DepoException {
        
        String contextViewContents = (String)contextViewResource.getContents();

        logger.debug("setDataSource() : contextViewResource data is " + contextViewContents);

        // this shouldn't happen, but if null, throw an exception
        if (contextViewContents == null || contextViewContents.equals("") ) {

            logger.debug("setDataSource() : contextViewResource data is null throwing DepoException");

            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, "dataSource is null or empty");
        }

        // set the datamember with views contents
        this.contextViewContents = contextViewContents;

    }
    
    protected void setDataSource(String contextViewContents) throws DepoException {
        

        logger.debug("setDataSource() : contextViewResource data is " + contextViewContents);

        // this shouldn't happen, but if null, throw an exception
        if (contextViewContents == null || contextViewContents.equals("") ) {

            logger.debug("setDataSource() : contextViewResource data is null throwing DepoException");

            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR, 0, "dataSource is null or empty");
        }

        // set the datamember with views contents
        this.contextViewContents = contextViewContents;

    }
    

    public void loadTemplate() throws DepoException, IOException {
    }

    // parse this.templateUri and set the templateTokenCollection
    public void parseTemplate()  throws DepoException, IOException {

        TextParser textParser =null;
        if(null!= templateResource ){
            textParser =
                    TextParser.instance(
                            this.templateResource.getCollection() + "/" + this.templateResource.getDocKey(), "simple");
        }else if (null != templateSource){
            textParser = TextParser.stringParserInstance(templateSource, "simple");
        }else{
            throw new DepoException(DepoErrorCodes.MAP_TRANSFORM_ERROR,
                                    "No template source set");
        }
        logger.debug("parseTemplate() : setting start/end tags for parsing");
        textParser.setStartTag("depo:expand");
        textParser.setEndTag("depo:expand");
        // obtain a ExpansionTokenCollection from aTextParser. This is a series of tokens that preserves
        // order of the parsed text file (template).  Each token is either an expandable token
        // or a non expandable token.
        logger.debug("parseTemplate() : calling TextParser.parse() and setting templateTokenCollection");
        this.templateTokenCollection = textParser.parse();



    }
    
    // transform templateTokenCollection to transformedTokenCollection
    public void transform()  throws IOException,DepoException {

        logger.debug("SimpleTextExpansionProcess.transform() : entering");

        logger.debug("SimpleTextExpansionProcess.transform(), getting ExpansionProcessor instance");
        ExpansionProcessor expProc = ExpansionProcessor.instance("xslt");

        logger.debug("SimpleTextExpansionProcess.transform(), loading templateTokenCollection");
        expProc.load(templateTokenCollection);

        logger.debug("SimpleTextExpansionProcess.transform(), applying xsl header/footer to template");
        String xsltBody = expProc.getTextData();
        StringBuffer xsltStringBuffer = new StringBuffer();
        xsltStringBuffer.append(DepoConstants.XSL_HEADER_TEXT);
        xsltStringBuffer.append(expProc.getTextData());
        xsltStringBuffer.append(DepoConstants.XSL_FOOTER);

        logger.debug("SimpleTextExpansionProcess.transform(), transforming contextViewContents");
        Document dataDocument = null;
        try {
           dataDocument = DocumentHelper.parseText(this.contextViewContents);
        } catch (DocumentException e) {
           logger.error("unable to validate data document as xml: " + e.getMessage() + ", throwing DepoException");
           throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, "unable to validate data document as xml: " + e.getMessage());
        }
        expProc.transform(dataDocument, xsltStringBuffer.toString());

        logger.debug("SimpleTextExpansionProcess.transform(), setting results");
        this.results = expProc.getResult();

    }

    public String getResults() {
        return this.results;
    }

    public void setTemplateResource(StoredResource templateResource) {
        this.templateResource = templateResource;
    }

    public StoredResource getTemplateResource() {
        return this.templateResource;
    }

    public void process() throws DepoException, IOException {
        logger.debug("SimpleTextExpansionProcess.process(), running loadTemplate()");
        this.loadTemplate();
        logger.debug("SimpleTextExpansionProcess.process(), running parseTemplate()");
        this.parseTemplate();
        logger.debug("SimpleTextExpansionProcess.process(), running transform()");
        this.transform();
    }

    public void setResults(String results) {
        this.results = results;
    }
    
}
