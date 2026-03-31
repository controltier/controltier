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

/*
 * $Id: RdqlQuery.java 9657 2010-01-09 23:08:48Z ahonor $
 *
 */
package com.controltier.commander.tasks.map;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.hp.hpl.jena.rdql.Query;
import com.hp.hpl.jena.rdql.QueryEngine;
import com.hp.hpl.jena.rdql.QueryExecution;
import com.hp.hpl.jena.rdql.QueryResults;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.MapExportImpl;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.Constants;
import org.apache.log4j.Category;
import org.apache.tools.ant.types.EnumeratedAttribute;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;

/**
 * A task to query a map using RDQL.
 *
 * @ant.task name="rdql-query"
 */
public class RdqlQuery extends CommanderTaskBase {

    static Category logger = Category.getInstance(RdqlQuery.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/maps/ColonyRenderRdf";

    private String exportFormat = "RDF/XML-ABBREV";

    /**
     * Holds RDQL text
     */
    private String rdql;

    public void addText(String rdql) {
        this.rdql = rdql;
    }

    /**
     * Describes what content of the map to query
     */
    private String mapContentType = Constants.MAP_CONTENT_OBJECTS;

    /**
     * Setter for mapContentType
     *
     * @param ctype a <code>MapContentType</code> value
     */
    public void setMapContentType(MapContentType ctype) {
        this.mapContentType = ctype.getValue();
    }

    /**
     * File to contain query result output
     */
    private File output = null;

    /**
     * Setter for output
     *
     * @param file a <code>File</code> value
     */
    public void setOutput(File file) {
        this.output = file;
    }

    /**
     * Flag specifying whether or not to append results. default is false
     */
    private boolean append = false;

    /**
     * Setter for output
     *
     * @param append a <code>boolean</code> value
     */
    public void setAppend(boolean b) {
        this.append = b;
    }

    /**
     * Output format
     */
    private String outputFormat = "text";

    /**
     * Setter for output
     *
     * @param fmt a <code>OutputFormat</code> value
     */
    public void setOutputFormat(OutputFormat fmt) {
        this.outputFormat = fmt.getValue();
    }

    /**
     * Column separator
     */
    private String colSep = "|";

    /**
     * Setter for colSep
     *
     * @param sep a <code>String</code> value
     */
    public void setColSep(String sep) {
        this.colSep = sep;
    }

    private String lineEnd = "";

    public void setLineEnd(String end) {
        this.lineEnd = end;
    }


    public String usage() {
        return "<map-query project=\"aDepot\"\n" +
                "   resultproperty=\"aProperty\"\n" +
                "   mapContentType=\"content\"\n" +
                "   output=\"filename\"\n" +
                "   outputFormat=\"format\"\n" +
                "   colSept=\"sep\">\n" +
                " RDQL text\n" +
                "</map-query>";
    }

    /**
     * validate the attributes of this task
     */
    protected boolean validate() throws CtlException {
        if (null == this.rdql) return false;
        return true;
    }


    public void executeQuery(File dataFile) throws CtlException {
        try {
            Model model = ModelFactory.createDefaultModel();
            model.read(new FileInputStream(dataFile),
                    "http://nowhere/",
                    "RDF/XML");
            String expandedText = getProject().replaceProperties(this.rdql);
            Query query = new Query(expandedText);
            query.setSource(model);
            QueryExecution qe = new QueryEngine(query);
            QueryResults results = qe.exec();
            logger.debug("Executed query: " + expandedText);
            com.hp.hpl.jena.rdql.QueryResultsFormatter fmt = new com.hp.hpl.jena.rdql.QueryResultsFormatter(results);
            PrintWriter pw = null;
            FileOutputStream fos = null;
            if (null != output) {
                fos = new FileOutputStream(output, append);
                pw = new PrintWriter(fos);
            } else {
                pw = new PrintWriter(System.out);
            }
            if ("html".equals(outputFormat)) {
                fmt.printHTML(pw);
            } else if ("tuples".equals(outputFormat)) {
                fmt.dump(pw, true);
            } else if ("xml".equals(outputFormat)) {
                XMLResultsFormatter xfmt = new XMLResultsFormatter(results);
                xfmt.printXML(pw);
            } else {
                fmt.printAll(pw, colSep);
            }
            pw.flush();
            fmt.close();
            results.close();
            if (null != fos) fos.close();

        } catch (Exception ex) {
            throw new CtlException("failed executing query: " + ex.getMessage());
        }

    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        if (!this.validate()) {
            throw new CtlException("usage: " + usage());
        }

        File dataFile;
        MapExportImpl mei = new MapExportImpl();
        mei.setFrameworkProject(getFrameworkProject());
        mei.setExportFormat(this.exportFormat);
        mei.setMapContent(this.mapContentType);

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, mei);
        if (result != null) {
            if (result instanceof MapExportImpl) {
                MapExportImpl gen = (MapExportImpl) result;
                if (gen.getContent() != null) {

                    try {
                        dataFile = File.createTempFile("RdqlQuery", null);
                        writeFile(dataFile, gen.getContent());
                        setResponse(RESULT_SUCCESS_CODE);
                        logger.debug("Map data written to temp file: "
                                + gen.getContent().length + " bytes");
                    } catch (java.io.IOException e) {
                        logger.error("Couldn't write to tmpfile :", e);
                        throw new CtlException("Error writing to tmpfile "
                                + ": " + e.getMessage());
                    }
                } else {
                    throw new CtlException("No file content was received");
                }
            } else
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
        } else {
            throw new CtlException("Server response was empty");
        }

        executeQuery(dataFile);
        if (!dataFile.delete())
            throw new CtlException("Failed to delete temp file: "
                    + dataFile.getAbsolutePath());
    }

    /**
     * Enumerated attribute for the map content attribute
     */
    public static class MapContentType extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{Constants.MAP_CONTENT_OBJECTS,
                                Constants.MAP_CONTENT_TYPES,
                                Constants.MAP_CONTENT_COMBINED};
        }
    }

    /**
     * Enumerated attribute for the output format attribute
     */
    public static class OutputFormat extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{"text",
                                "html",
                                "tuple",
                                "xml"};
        }
    }

}
