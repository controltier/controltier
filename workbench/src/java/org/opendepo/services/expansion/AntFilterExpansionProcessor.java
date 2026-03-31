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

import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;
import org.opendepo.depo.DepoConstants;
import org.dom4j.Document;
import org.apache.log4j.Logger;
import org.apache.tools.ant.types.FilterSetCollection;
import org.apache.tools.ant.util.FileUtils;
import org.apache.tools.ant.Project;

import javax.xml.transform.Templates;
import java.io.*;
import java.util.Vector;

import com.networkgps.itnav.ItNavConstants;

/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Jun 21, 2004
 * Time: 4:18:56 PM
 */
public class AntFilterExpansionProcessor extends ExpansionProcessor {
    static Logger logger = Logger.getLogger(AntFilterExpansionProcessor.class.getName());

    private Project project;

    /**
     * textData is the xslt code to eval
     */
    private String textData = null;

    /**
     * results of eval stored here
     */
    private String resultData = null;

    public AntFilterExpansionProcessor() {
        project = new Project();

    }

    public void load(String textData) {
        this.textData = textData;
    }

    public void load(StoredResource templateResource) throws DepoException, IOException {
        this.textData = (String) templateResource.getContents();
    }

    public void load(ExpansionTokenCollection expTokCollection) throws DepoException, IOException {
        throw new DepoException(DepoErrorCodes.NOT_SUPPORTED, "ExpansionTokenCollections unsupported.");
    }

    protected void transform(String contextString) throws IOException, DepoException {
        throw new DepoException(DepoErrorCodes.NOT_SUPPORTED, "string based stylesheets not supported");

    }

    protected void transform(String contextString, String xsltString) throws IOException, DepoException {
        throw new DepoException(DepoErrorCodes.NOT_SUPPORTED, "string based stylesheets not supported");
    }

    /**
     * Takes a datadoc XML document and template file content and generates result
     *
     * @param dataDocument
     * @param templateContent
     * @throws IOException
     * @throws DepoException
     */
    protected void transform(Document dataDocument, String templateContent) throws IOException, DepoException {
        long start = System.currentTimeMillis();

        // translate datadoc XML to java props and configure Ant project
        readFilters(getPropertiesFile(dataDocument));

        // create tmp file for template data
        File templateFile = File.createTempFile("template", "tmp");
        FileOutputStream fos = new FileOutputStream(templateFile);
        Writer out = new OutputStreamWriter(fos);
        out.write(templateContent);
        out.close();

        // create a temp file for result data
        File resultFile = File.createTempFile("result", "tmp");

        // generate the result from template
        doFileOperations(templateFile, resultFile);

        // read the result data content
        Reader is = new FileReader(resultFile);
        StringBuffer sb = new StringBuffer();
        char[] b = new char[1024];
        int n;
        while ((n = is.read(b)) > 0) {
            sb.append(b, 0, n);
        }

        // save the result content into data member
        this.resultData = sb.toString();

        long elapsed = System.currentTimeMillis() - start;
        logger.debug("Transformer Factory took " + elapsed + " seconds");

        // cleanup
        templateFile.delete();
        resultFile.delete();
    }

    protected void transform(Document dataDocument, Templates translet) throws IOException, DepoException {
        throw new DepoException(DepoErrorCodes.NOT_SUPPORTED, "translets not supported");
    }

    public String getResult() {
        return this.resultData;
    }

    public String getTextData() {
        return this.textData;
    }


    /**
     * Given an datadoc XML view, calls ExpansionFacility to generate an entity properties
     * format.
     *
     * @param datadoc
     * @return
     * @throws DepoException
     * @throws IOException
     */
    protected File getPropertiesFile(Document datadoc) throws DepoException, IOException {
        File propFile = File.createTempFile(AntFilterExpansionProcess.PROCESS_TYPE, ".properties");

        Templates translet = ExpansionFacility.instance().getTransletFromUri(DepoConstants.DAV_URI + ItNavConstants.COLONY_XFORM_TEMPLATE_PATH, "dav");
        if (null == translet) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_TEMPLATE_PATH, 0,
                    "Translet could not be created for template, "
                    + DepoConstants.DAV_URI + ItNavConstants.COLONY_XFORM_TEMPLATE_PATH);
        }
        ExpansionProcess expansionProcess = ExpansionFacility.instance().createXSLTExpansionProcess(datadoc,
                translet);
        logger.debug("invoking expansion process");
        ExpansionFacility.instance().process(expansionProcess);
        String results = expansionProcess.getResults();

        FileOutputStream fos = new FileOutputStream(propFile);
        Writer out = new OutputStreamWriter(fos);
        out.write(results);
        out.close();
        return propFile;
    }


    /**
     * Given a properties file configures the Ant project with a filtersfile
     *
     * @param props
     */
    protected void readFilters(File props) {
        logger.info("Reading filters");
        this.project.getGlobalFilterSet().readFiltersFromFile(props);
    }

    /**
     * Takes the antfilter template file and generates results to result file
     *
     * @param fromFile
     * @param toFile
     * @throws IOException
     */

    private void doFileOperations(File fromFile, File toFile) throws IOException {
        logger.info("Copying " + fromFile + " to " + toFile);

        FilterSetCollection filters = new FilterSetCollection();
        filters.addFilterSet(this.project.getGlobalFilterSet());

        Vector filterChains = null;
        boolean overwrite = true;
        boolean preserveLastModified = false;
        String inputEncoding = null;

        FileUtils fileUtils = FileUtils.newFileUtils();
        fileUtils.copyFile(fromFile, toFile,
                filters, filterChains,
                overwrite, preserveLastModified,
                inputEncoding,
                this.project);
    }

}
