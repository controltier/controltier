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

import org.dom4j.Document;

import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.storedresource.StoredResource;

import java.io.IOException;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Jun 21, 2004
 * Time: 4:18:12 PM
 */
public class AntFilterExpansionProcess implements ExpansionProcess {
    static Logger logger = Logger.getLogger(XSLTExpansionProcess.class.getName());

    public final static String PROCESS_TYPE = "antfilter";

    // the processor doing the transformation
    protected ExpansionProcessor expansionProcessor;


    private Document dataSourceDocument;

    public AntFilterExpansionProcess(Document datadoc, StoredResource templateResource)
            throws DepoException {
        try {
            this.expansionProcessor = ExpansionProcessor.instance(PROCESS_TYPE);
        } catch (IOException e) {
            logger.error("AntFilterExpansionProcess constructor, caught IOException message " +
                    e.getMessage() + " throwing DepoException");
            throw new DepoException(DepoErrorCodes.EXPAND_PARSING_ERROR, 0,
                    e.getMessage());
        }

        this.dataSourceDocument = datadoc;
        setTemplateResource(templateResource);
    }

    private String results;

    public String getResults() {
        return this.results;
    }

    public void setResults(String results) {
        this.results = results;
    }

    private StoredResource templateResource;

    public void setTemplateResource(StoredResource templateResource) {
        this.templateResource = templateResource;
    }

    public StoredResource getTemplateResource() {
        return this.templateResource;
    }

    public void loadTemplate() throws DepoException, IOException {
        logger.debug("services.expansion.AntFilterExpansionProcess.loadTemplate()," +
                " loading " + getTemplateResource() + " into ExpansionProcessor");
        if (null != getTemplateResource()) {
            this.expansionProcessor.load(getTemplateResource());
        } else if (null != getTemplateResource().getContents()) {
            this.expansionProcessor.load((String)getTemplateResource().getContents());
        } else {
            throw new DepoException(DepoErrorCodes.MAP_TRANSFORM_ERROR, "No template source found");
        }
    }

    public void parseTemplate() throws DepoException, IOException {
        //nothing to do
    }

    public void transform() throws DepoException, IOException {
        this.expansionProcessor.transform(this.dataSourceDocument,
                this.expansionProcessor.getTextData());
        setResults(this.expansionProcessor.getResult());
    }

    public void process() throws DepoException, IOException {
        this.loadTemplate();
        this.parseTemplate();
        this.transform();
    }

}
