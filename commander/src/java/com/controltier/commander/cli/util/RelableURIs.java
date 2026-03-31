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
* RelableURIs.java
* 
* User: greg
* Created: Feb 13, 2007 3:44:17 PM
* $Id: RelableURIs.java 6854 2007-02-14 20:53:58Z gschueler $
*/
package com.controltier.commander.cli.util;

import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.Parser;
import org.apache.commons.cli.PosixParser;
import org.apache.log4j.Logger;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.regex.Pattern;


/**
 * RelableURIs is a commandline tool to modify the URIs of some resources, and rewrite them using the RDFS:label
 * property as part of the URI.<br>
 * Execute "java com.controltier.commander.cli.util.RelabelURIs -h" for usage information.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6854 $
 */
public class RelableURIs {
    /**
     * reference to the command line {@link org.apache.commons.cli.Options} instance.
     */
    protected static Options options = new Options();

    static {
        options.addOption("f", "file", true, "RDF file.  To use STDIN, specify '-' as the file value.");
        options.addOption("F", "format", true, "RDF input format (RDF/XML).  RDF/XML, RDF/XML-ABBREV, N3, ... ");
        options.addOption("r", "regex", true, "regex to match URI local names (.*).  All URIs that match this regex and have rdfs:label value will be modified.");
        options.addOption("o", "output", true, "Output filename. To use STDOUT, specify '-' as the output value.");
        options.addOption("O","outformat",true,"Output format (RDF/XML-ABBREV).  RDF/XML, RDF/XML-ABBREV, N3, ...");
        options.addOption("p", "prefix", true, "prefix for output of URI local names.  Local names of modified URIs will have this prefix.");
        options.addOption("h", "help", false, "Display usage");
    }

    public RelableURIs() {

    }

    public void help() {
        final HelpFormatter formatter = new HelpFormatter();
        formatter.printHelp(80,
                            "[-h] -f <file> [-F <format>] [-r <regex>] -o <outfile> [-O <outformat>] -p <prefix>",
                            null,
                            options,
                            "Examples:\n"
                            + "| -f /download/module.rdf -r cmd_.* -o out.n3 -p Command_\n"
                            + "|    => rewrite all local names matching \"cmd_.*\" to be \"Command_<label>\", and write as N3 to out.n3 file.\n");
    }

    public static void main(String[] args) throws Exception {
        new RelableURIs().run(args);
    }

    public static final Logger logger = Logger.getLogger(RelableURIs.class);
    private String file;
    private String format;
    private String regex;
    private String output;
    private String outformat;
    private String prefix;
    protected CommandLine cli;

    private void run(String[] args) throws ParseException, IOException {
        if(!initArgs(args)){
            return;
        }

        Pattern regexpat = Pattern.compile(regex);
        Model input = ModelFactory.createDefaultModel();
        InputStream readFrom=null;
        if("-".equals(file)) {
            readFrom = System.in;
        }else {
            readFrom = new FileInputStream(file);
        }
        input.read(readFrom, format);
        readFrom.close();

        ArrayList toRemove = new ArrayList();
        ArrayList toAdd = new ArrayList();
        HashMap uriMap = new HashMap();
        for(ResIterator ri =input.listSubjects();ri.hasNext();){
            Resource res = ri.nextResource();
            if(res.isAnon()){
                continue;
            }
            String local = res.getLocalName();
            if(!regexpat.matcher(local).matches()){
                continue;
            }
            logger.debug("Matched uri: " + res.getURI());
            if(!res.hasProperty(RDFS.label)){
                continue;
            }
            String label = res.getProperty(RDFS.label).getString();
            String newLocal = prefix + label;
            String newUri = res.getNameSpace() + newLocal;
            Resource newRes = ResourceFactory.createResource(newUri);
            uriMap.put(res.getURI(), newUri);


        }
        for(Iterator i = uriMap.keySet().iterator();i.hasNext();) {
            String uri = (String) i.next();
            Resource from = input.getResource(uri);
            Resource newRes = ResourceFactory.createResource((String) uriMap.get(uri));
            for (StmtIterator j = input.listStatements(from, null, (RDFNode) null); j.hasNext();) {
                Statement stm = j.nextStatement();
                toRemove.add(stm);
                logger.debug("remove statement: " + stm);
                Statement added = ResourceFactory.createStatement(newRes, stm.getPredicate(), stm.getObject());
                logger.debug("added statement: " + added);
                toAdd.add(added);
            }
            for (StmtIterator j = input.listStatements(null, null, from); j.hasNext();) {
                Statement stm = j.nextStatement();
                toRemove.add(stm);
                logger.debug("remove statement: " + stm);
                Statement added = ResourceFactory.createStatement(stm.getSubject(), stm.getPredicate(), newRes);
                logger.debug("added statement: " + added);
                toAdd.add(added);
            }
        }
        logger.debug("removed statements: " + toRemove.size());
        input.remove(toRemove);
        logger.debug("added statements: " + toAdd.size());
        input.add(toAdd);

        //output result
        OutputStream writeTo=null;
        if("-".equals(output)) {
            writeTo = System.out;
        }else {
            writeTo = new FileOutputStream(output);
        }
        input.write(writeTo, outformat);

    }

    private boolean  initArgs(String[] args) throws ParseException {
        Parser parser = new PosixParser();
        cli = parser.parse(options, args);

        if (cli.hasOption("h")) {
            help();
            return false;
        }
        if(!cli.hasOption("f")) {
            throw new RuntimeException("file option required");
        }
        if(!cli.hasOption("o")) {
            throw new RuntimeException("output option required");
        }
        if(!cli.hasOption("p")) {
            throw new RuntimeException("prefix option required");
        }
        file = cli.getOptionValue("f");
        format = cli.getOptionValue("F");
        if(null==format && file.toLowerCase().endsWith(".n3")) {
            format = "N3";
        }else if (null==format) {
            format = "RDF/XML";
        }
        regex = cli.getOptionValue("r");
        if(null==regex) {
            regex = ".*";
        }
        output = cli.getOptionValue("o");
        outformat = cli.getOptionValue("O");
        if(null==outformat && output.toLowerCase().endsWith(".n3")){
            outformat="N3";
        }else if (null==outformat) {
            outformat = "RDF/XML-ABBREV";
        }
        prefix = cli.getOptionValue("p");

        return true;
    }

    public String getRegex() {
        return regex;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }
}
