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
 * ConvertModulesRDF.java
 * 
 * User: greg
 * Created: Aug 5, 2004 12:39:45 PM
 * $Id: ConvertModulesRDF.java 8007 2008-03-29 01:06:19Z gschueler $
 */
package org.opendepo.utils;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.mbuilder.vocabulary.Modules;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Properties;


/**
 * ConvertModulesRDF creates a new-style model containing Modules and Command for Module Builder, using input from the
 * Types and Objects models of an existing Workbench installation.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8007 $
 */
public class ConvertModulesRDF {
    private static final String INPUT_TYPES = "-t";
    private static final String INPUT_OBJEC = "-o";
    private static final String OUTPUT_MODULES = "-m";
    private static final String GEN_NAMESPACE = "-ns";

    /**
     * default namespace used for generated objects
     */
    public static final String DEFAULT_NAMESPACE = "rdf://org.opendepo.utils.ConvertModulesRDF#";

    /**
     * @value
     */

    final static String USAGE = "usage: java ConvertModulesRDF " + INPUT_TYPES + " file:///.../types.rdfs "
                                + INPUT_OBJEC +
                                " file:///.../obj.rdfs [ " + OUTPUT_MODULES + " file.rdf] [ " + GEN_NAMESPACE
                                + " namespace]";
    static Logger logger = Logger.getLogger(ConvertModulesRDF.class);

    /**
     * displays usage for CLI interface.
     */
    public static void usage() {
        System.out.println(USAGE);
        logger.info(USAGE);
    }

    public static void main(String args[]) throws Exception {
        if (args.length < 4) {
            usage();
            System.exit(2);
        }
        Properties params = new Properties();
        for (int i = 0; i < args.length; i += 2) {
            String s = args[i];
            String a = i + 1 < args.length ? args[i + 1] : "";
            params.put(s, a);

        }
        if (!params.containsKey(INPUT_TYPES) || !params.containsKey(INPUT_OBJEC)
            || params.containsKey("-?") || params.containsKey("-h")
            || params.containsKey("--help")) {
            usage();
            System.exit(2);
        }
        ConvertModulesRDF v = new ConvertModulesRDF(params);
        v.convert();
    }


    private String newNamespace = DEFAULT_NAMESPACE;

    private Model typesMod = null;
    private Model objMod = null;
    private Model outMod = null;
    private OutputStream writeOut = null;

    private ConvertModulesRDF(Properties input) throws IOException {
        String typUrl = input.getProperty(INPUT_TYPES);
        typesMod = ModelFactory.createDefaultModel();
        typesMod.read(typUrl);
        String objUrl = input.getProperty(INPUT_OBJEC);
        objMod = ModelFactory.createDefaultModel();
        objMod.read(objUrl);
        String modOut = input.getProperty(OUTPUT_MODULES);
        if (null != modOut) {
            writeOut = new FileOutputStream(modOut);
        } else {
            writeOut = System.out;
        }
        outMod = ModelFactory.createDefaultModel();
    }

    private String getNamespace() {
        return newNamespace;
    }

    private void convert() {
        convert(typesMod, objMod, getNamespace(), outMod);
        outMod.write(writeOut, "RDF/XML");
    }


    /**
     * Use the types and objects to create Modules in a new model, using the default namespace.
     *
     * @param typesMod The Types model
     * @param objMod   the Objects model
     *
     * @return The model containing the Modules.
     */
    public static Model convert(Model typesMod, Model objMod) {
        return convert(typesMod, objMod, null, null);
    }

    /**
     * Use the types and objects to create Modules.
     *
     * @param typesMod  The Types model
     * @param objMod    the Objects model
     * @param namespace optional base namespace
     * @param outMod    optional existing model to which the Modules statements should be added.
     *
     * @return The model containing the Modules.
     */
    public static Model convert(Model typesMod, Model objMod, String namespace, Model outMod) {
        HashSet seenCommands = new HashSet();
        HashMap newModules = new HashMap();
        int counter = 0;
        if (null == namespace) {
            namespace = DEFAULT_NAMESPACE;
        }
        if (null == outMod) {
            outMod = ModelFactory.createDefaultModel();
        }
        logger.info("running convert... (types model :" + typesMod.size() + ", objects model: " + objMod.size() + ")");
        //Model rmod = ModelFactory.createRDFSModel(typesMod);
        for (StmtIterator stm = typesMod.listStatements(null, Types.order, Types.Deployment); stm.hasNext();) {
            Statement s = stm.nextStatement();
            Resource depType = s.getSubject();
            //logger.info("checking for instances of deployment type: " + depType.getProperty(RDFS.label).getString() +"("+s+")");
            if (depType.equals(RDFS.Resource) || depType.equals(Types.Resource)) {
                continue;
            }
            for (StmtIterator ostm = objMod.listStatements(null, RDF.type, depType); ostm.hasNext();) {
                Statement sn = ostm.nextStatement();
                Resource objRes = sn.getSubject();
                for (NodeIterator ni = objMod.listObjectsOfProperty(objRes, Types.resources); ni.hasNext();) {
                    RDFNode node = ni.nextNode();
                    if (node.canAs(Resource.class)) {
                        Resource res = (Resource) node.as(Resource.class);
                        Resource theType = res.getProperty(RDF.type).getResource();
                        if (typesMod.contains(theType, Types.order, Types.Command)) {
                            //node is a Command instance
                            if (seenCommands.contains(res.getURI())) {
                                continue;
                            }
                            String controller = res.getProperty(Types.controller).getString();
                            String cmdName = res.getProperty(RDFS.label).getString();
                            String execString = res.getProperty(Types.executionString).getString();
                            String argString = res.getProperty(Types.argumentString).getString();
                            String cmdComment = res.getProperty(RDFS.comment).getString();

                            Resource newModule = null;
                            if (newModules.containsKey(controller)) {
                                newModule = (Resource) newModules.get(controller);
                            } else {
                                newModule = outMod.createResource(namespace + controller, RDFS.Class);
                                newModule.addProperty(Types.order, Modules.Module);
                                newModule.addProperty(RDFS.label, controller);
                                newModule.addProperty(RDFS.comment,
                                                      "Module for \"" + depType.getProperty(RDFS.comment).getString()
                                                      + "\"");
                                newModule.addProperty(Modules.moduleNotify, false);
                                newModule.addProperty(Modules.moduleXformsDir, "");
                                newModules.put(controller, newModule);
                            }
                            int id = ++counter;
                            Resource newCmd = outMod.createResource(namespace + "cmd_" + id,
                                                                    Modules.Command);

                            seenCommands.add(res.getURI());
                            newCmd.addProperty(RDFS.label, cmdName);
                            newCmd.addProperty(RDFS.comment, cmdComment);
                            newCmd.addProperty(Types.executionString, execString);
                            newCmd.addProperty(Types.argumentString, argString);
                            newModule.addProperty(Modules.commands, newCmd);
                        }
                    }
                }
            }
        }
        logger.info("Created " + newModules.size() + " new Modules, and " + seenCommands.size() + " Commands");
        return outMod;
    }
}
