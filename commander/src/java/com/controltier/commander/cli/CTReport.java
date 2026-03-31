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
 * CTReport.java
 * 
 * User: greg
 * Created: Jul 14, 2005 11:29:49 AM
 * $Id: CTReport.java 9668 2010-01-10 17:19:12Z ahonor $
 */
package com.controltier.commander.cli;


import com.controltier.commander.utils.HttpClientException;
import com.controltier.commander.utils.WorkbenchHttpClient;
import com.controltier.commander.utils.WorkbenchHttpClientFactory;
import com.controltier.ctl.authentication.IUserInfo;
import com.controltier.ctl.common.Framework;
import org.apache.avalon.framework.logger.ConsoleLogger;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.Parser;
import org.apache.commons.cli.PosixParser;
import org.apache.fop.apps.Driver;
import org.apache.fop.messaging.MessageHandler;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.DocumentSource;
import org.dom4j.io.SAXReader;

import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.sax.SAXResult;
import javax.xml.transform.stream.StreamSource;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;


/**
 * CTReport is a commandline tool for creating PDF Activity reports based on workbench data.
 * The data is downloaded from workbench and transformed using XSLT and FO.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9668 $
 */
public class CTReport {
    private static final Logger log = Logger.getLogger(CTReport.class);


    public static final String ITNAV_PATH = "/reports/ActivityReportXML.do";
    ////  CLI support ////
    protected CommandLine cli;
    private String project;
    private String format = "pdf";
    private String server;
    private String output;
    private int timeRange = 7;
    private HashMap qparams= new HashMap();
    /**
     * reference to the command line {@link org.apache.commons.cli.Options} instance.
     */
    protected static Options options = new Options();
    private static final String XSL_RES_PATH = "com/controltier/commander/cli/report2fo.xsl";

    static {
        options.addOption("p", "project", true, "Name of project");
//        options.addOption("f", "format", true, "Output format [pdf]");
        options.addOption("s", "server", true, "Base URL of workbench server");
        options.addOption("o", "output", true, "Output filename");
        options.addOption("t", "timeRange", true, "Time range of report, in days [7]");
        options.addOption("h", "help", false, "Display usage");

        options.addOption("d", "date", true, "Date (long) (match exact date)");
        options.addOption("D", "dateStart", true, "Date start (long): include reports after this date");
        options.addOption("E", "dateEnd", true, "Date end (long): include reports before this date");
        options.addOption("a", "action", true, "Action text");
        options.addOption("A", "actionType", true, "Action type: create, delete, fail, succeed, update");
        options.addOption("I", "itemType", true, "Item type: object, type, project, pattern, commandExec");
        options.addOption("T", "author", true, "Author name");
        options.addOption("c", "commandName", true, "Command name");
        options.addOption("C", "controller", true, "Controller name");
        options.addOption("e", "resourceName", true, "Entity name");
        options.addOption("Y", "resourceType", true, "Entity type");
        options.addOption("u", "maprefUri", true, "Entity mapref URI");
        options.addOption("m", "message", true, "Message text");
        options.addOption("n", "nodename", true, "Node name");
        options.addOption("P", "patternName", true, "Pattern name");
        options.addOption("r", "reportId", true, "Report ID field");
        options.addOption("q", "text", true, "Full lucene query text");
        options.addOption("b", "sortBy", true, "SortBy field: name of query field. (date)");
        options.addOption("O", "sortOrder", true, "Sort order direction: ascending, descending. (descending)");
    }

    public CTReport() {

    }

    public void help() {
        final HelpFormatter formatter = new HelpFormatter();
        formatter.printHelp(80,
                "[-h] -p project -s serverURL -o file.pdf [-t <days>] [...query options...]",
                null,
                options,
                "Examples:\n"
                + "| -p ContentApp -s http://localhost:8080/itnav -o ContentApp-Monthly.pdf -t 30\n|    => Generate a 30-day report for the ContentApp project\n"
                + "Query options are used to filter out non-matching reports:\n"
                + "| --commandName doSomething --itemType commandExec\n"
                + "|    => Include reports for command execution of a command named \"doSomething\".\n"
                + "| --dateStart 1166603074312\n"
                + "|    => 7 day report starting at Wed Dec 20 00:24:34 PST 2006\n"
                + "| --dateStart  1166603074312 --timeRange 3\n"
                + "|    => 3 day report starting at Wed Dec 20 00:24:34 PST 2006\n"
                + "| --dateStart 1166603074312 --dateEnd 1166845845697\n" 
                + "|    => 3 day report (range is determined by the dateStart and dateEnd)");
    }

    public static void main(String[] args) throws Exception {
        new CTReport().run(args);
    }

    private boolean initArgs(String[] args) throws ParseException {
        Parser parser = new PosixParser();
        cli = parser.parse(options, args);
        if (cli.hasOption("h")) {
            help();
            return false;
        }
        if (!cli.hasOption("p")) {
            throw new RuntimeException("Project is missing");
        }
        if (!cli.hasOption("s")) {
            throw new RuntimeException("Server is missing");
        }
        if (!cli.hasOption("o")) {
            throw new RuntimeException("Output is missing");
        }
        project = cli.getOptionValue("p");
        server = cli.getOptionValue("s");
        output = cli.getOptionValue("o");
//        if (cli.hasOption("f")) {
//            format = cli.getOptionValue("f");
//        }
        if (cli.hasOption("t")) {

            try {
                timeRange = new Integer(cli.getOptionValue("t")).intValue();
            } catch (NumberFormatException e) {
                throw new RuntimeException("Not a valid length of days: " + cli.getOptionValue("t"));
            }

        }
        String[] qchars = new String[]{
            "d", //"date",
            "D", //"dateStart",
            "E", //"dateEnd",
            "a", //"action",
            "A", //"actionType",
            "I", //"itemType",
            "T", //"author",
            "c",// "commandName",
            "C", //"controller",
            "e", //"resourceName",
            "Y",// "resourceType",
            "u", //"maprefUri",
            "m",// "message",
            "n", //"nodename",
            "P", //"patternName"
            "r", //"reportId"
            "q", //"text"
            "b", //"sortBy"
            "O", //"sortOrder"
        };
        String[] qopts = new String[]{
            "date",
            "dateStart",
            "dateEnd",
            "action",
            "actionType",
            "itemType",
            "author",
            "commandName",
            "controller",
            "resourceName",
            "resourceType",
            "maprefUri",
            "message",
            "nodename",
            "patternName",
            "reportId",
            "text",
            "sortBy",
            "sortOrder"
        };

        for (int i = 0; i < qchars.length; i++) {
            String qchar = qchars[i];
            String qopt = qopts[i];
            if(cli.hasOption(qchar)) {
                log.warn("saw query option: " + qchar);
                qparams.put(qopt, cli.getOptionValue(qchar));
            }
        }


        return true;
    }

    public void run(String[] args) throws ParseException, IOException, HttpClientException, DocumentException {
        if (!initArgs(args)) {
            return;
        }
        IUserInfo userinfo = Framework.getInstance().getAuthenticationMgr().getUserInfoWithoutPrompt();
        while (server.endsWith("/")) {
            server = server.substring(0, server.length() - 1);
        }
        HashMap params = new HashMap();
        params.put("project", project);
        params.put("timeRange", new Integer(timeRange).toString());
        params.putAll(qparams);
        WorkbenchHttpClient client = WorkbenchHttpClientFactory.getInstance().getWorkbenchHttpClient(server + ITNAV_PATH,
                userinfo.getUsername(),
                userinfo.getPassword(),
                params);
        client.makeRequest();
        String content = client.getResultContentType();
        if (content == null || !content.startsWith("text/xml")) {
            throw new RuntimeException("Unexpected content type in response: " + content);
        }
        File f = File.createTempFile("report", "xml");

        String result = client.getResults();
        FileWriter fw = new FileWriter(f);
        fw.write(result);
        fw.flush();
        fw.close();

        HashMap images = new HashMap();

        //open the XML file.  Separately download any referenced images and cache them
        SAXReader reader = new SAXReader();

        Document document = reader.read(f);
        List list = document.selectNodes("//image");
        URL serverUrl = new URL(server);
        for (Iterator i = list.iterator(); i.hasNext();) {
            Element node = (Element) i.next();
            String url = node.valueOf("@url");
            if (url.startsWith("/")) {
                url = new URL(serverUrl, url).toExternalForm();
            } else if (!url.startsWith(server)) {
                continue;
            }
            if (images.containsKey(url)) {
                String newurl = (String) images.get(url);
                node.attribute("url").setValue(newurl);
            } else {
                //download the given URL
                WorkbenchHttpClient client2 = WorkbenchHttpClientFactory.getInstance().getWorkbenchHttpClient(url,
                        userinfo.getUsername(),
                        userinfo.getPassword(),
                        null);
                try {
                    client2.makeRequest();
                    if (null != client2.getResultContentType() && client2.getResultContentType().startsWith("image")) {
                        //save image to temp file
                        log.debug("caching image: " + url);
                        File temp = File.createTempFile("cached", "image");
                        OutputStream fout = new FileOutputStream(temp);
                        fout.write(client2.getResponseBody());
                        fout.close();
                        String newurl = temp.toURL().toExternalForm();
                        images.put(url, newurl);

                        node.attribute("url").setValue(newurl);
                        log.debug("finished caching: " + newurl);
                    } else {
                        log.warn("An image could not be retrieved because the content type was not correct: " + url
                                + " ("
                                + client2.getResultContentType()
                                + ")");
                    }
                } catch (IOException e) {
                    log.warn("An image could not be retrieved: " + url, e);
                } catch (HttpClientException e) {
                    log.warn("An image could not be retrieved: " + url, e);
                }

            }
        }


        //load transform XSL file
        InputStream xslstream = CTReport.class.getClassLoader().getResourceAsStream(XSL_RES_PATH);
        if (null == xslstream) {
            throw new RuntimeException("XSL file was not found: " + XSL_RES_PATH);
        }



        //process the xml file with XSLT and then apply FOP to the resulting FO file
        Driver driver = new Driver();
        org.apache.avalon.framework.logger.Logger logger = new ConsoleLogger(ConsoleLogger.LEVEL_INFO);
        MessageHandler.setScreenLogger(logger);
        driver.setLogger(logger);
        //Setup logging here: driver.setLogger(...
        driver.setRenderer(Driver.RENDER_PDF);

        //Setup the OutputStream for FOP
        driver.setOutputStream(new java.io.FileOutputStream(output));

        //Make sure the XSL transformation's result is piped through to FOP
        Result res = new SAXResult(driver.getContentHandler());

        //Setup XML input
        Source src = new DocumentSource(document);

        //Setup Transformer
        Source xsltSrc = new StreamSource(xslstream);
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        try {
            Transformer transformer = transformerFactory.newTransformer(xsltSrc);

            //set the "absURLBase" parameter passed to the XSL stylesheet.
            //it is used to make relative URL links into absolute links.
            URL base = new URL(serverUrl, "/");
            transformer.setParameter("absURLBase", base.toExternalForm());

            //Start the transformation and rendering process
            transformer.transform(src, res);
        } catch (TransformerException e) {
            e.printStackTrace();
        }

        //clean up temp files
        f.delete();
        for (Iterator i = images.values().iterator(); i.hasNext();) {
            String fileurl = (String) i.next();
            try {
                File f2 = new File(new URI(fileurl));
                if (f2.exists()) {
                    f2.delete();
                }
            } catch (URISyntaxException e) {

            }

        }
    }
}

