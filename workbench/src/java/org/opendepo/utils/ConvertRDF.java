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

package org.opendepo.utils;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;


/**
 * usage:  java ConvertRDF file:///.../some.rdfs [outputfile]
 */
public class ConvertRDF {
    /**
     * @value
     */
    final static String USAGE = "usage: java ConvertRDF file:///.../some.rdfs [outputfile]";
    static Logger logger = Logger.getLogger(ConvertRDF.class);

    public static void main(String args[]) throws Exception {
        if (args.length < 1) {
            System.err.println(USAGE);
            logger.error(USAGE);
            return;
        }
        String file = args[0];
        Model m = ModelFactory.createDefaultModel();
        m.read(file);
        fixOldTypesModel(m);
        if (args.length > 1) {
            m.write(new java.io.FileOutputStream(args[1]));
        } else {
            m.write(new java.io.PrintWriter(System.out));
        }
    }

    /**
     * Fix up propertyOverride statements, and order statements for the types.  Will NOT add propertyOverride statements
     * if they already exist.  WILL modify order statements if they exist.
     */
    public static void fixOldTypesModel(Model m) {
        fixAllTypeOrders(m);
        fixOverriddenPropertyStatements(m);
        fixTypos(m);
        fixOldBuiltins(m);
    }

    /**
     * Fix old-model typos ("rdf:maxCardinality" instead of "protege:maxCardinality").
     */
    public static void fixTypos(Model m) {
        StmtIterator sm = m.listStatements(null,
                                           ResourceFactory.createProperty(RDF.getURI() + "maxCardinality"),
                                           (RDFNode) null);
        ArrayList l = new ArrayList();
        while (sm.hasNext()) {
            Statement sm2 = sm.nextStatement();
            l.add(sm2);
        }
        for (Iterator i = l.iterator(); i.hasNext();) {
            Statement sm2 = (Statement) i.next();
            Resource sub = sm2.getSubject();
            RDFNode obj = sm2.getObject();

            m.remove(sm2);
            m.add(sub, Protege.maxCardinality, obj);
        }
    }

    /**
     * Fix the Order statements for all Types in the model.
     */
    public static void fixAllTypeOrders(Model m) {
        InfModel i = ModelFactory.createRDFSModel(m);
        fixTypeOrderInternal(i, "Resource", "Resource");
        fixTypeOrderInternal(i, "Command", "Command");
        fixTypeOrderInternal(i, "Setting", "Setting");
        fixTypeOrderInternal(i, "Statistic", "Statistic");
        fixTypeOrderInternal(i, "Assembly", "Assembly");
        fixTypeOrderInternal(i, "Node", "Node");
        fixTypeOrderInternal(i, "Package", "Package");
        fixTypeOrderInternal(i, "Deployment", "Deployment");

    }

    /**
     * Set the Order for a Type and all of its sub-Types.
     *
     * @param m     the Model
     * @param base  the name of the "base" type (must be a built-in Depo type)
     * @param order the name of the "order" for the types
     */
    public static void fixTypeOrder(Model m, String base, String order) {
        InfModel i = ModelFactory.createRDFSModel(m);
        fixTypeOrderInternal(i, base, order);
    }

    private static void fixTypeOrderInternal(Model i, String base, String order) {

        StmtIterator stmi = i.listStatements(null, RDFS.subClassOf, i.getResource(Types.getURI() + base));
        ArrayList al = new ArrayList();

        while (stmi.hasNext()) {
            Statement stm = stmi.nextStatement();
            Resource subj = stm.getSubject();
            Statement ord = subj.getProperty(Types.order);
            if (null != ord) {
                logger.debug("subj " + subj.getLocalName() + " has ord: " + ord.getResource().getLocalName());
            }
            //i.remove(ord);

            //i.add(subj, ResourceFactory.createProperty(DepOnt+"order"), ResourceFactory.createResource(DepOnt+"Command"));
            al.add(subj);

        }
        Resource newordRes = ResourceFactory.createResource(Types.getURI() + order);
        for (Iterator it = al.iterator(); it.hasNext();) {
            Resource subj = (Resource) it.next();
            Statement ord = subj.getProperty(Types.order);
            if (ord != null) {
                ord.changeObject(newordRes);
            } else {
                subj.addProperty(Types.order, newordRes);
            }
            logger.debug("Changed order for " + subj.getLocalName() + " to " + order);
        }

    }

    /**
     * Add statements for overridden properties to all types
     */
    public static void fixOverriddenPropertyStatements(Model in) {
        StmtIterator stmi = in.listStatements(null, RDF.type, Protege.OverridingProperty);
        while (stmi.hasNext()) {
            Statement stm = stmi.nextStatement();
            Resource subj = stm.getSubject();
            Statement stm2 = subj.getProperty(Protege.domain);
            if (null == stm2) {
                continue;
            }
            Resource dom = stm2.getResource();
            if (!dom.hasProperty(Types.propertyOverride, subj)) {
                in.add(dom, Types.propertyOverride, subj);
            }

        }
    }

    /**
     * add missing Protege:role and Depo:uniqueInstanceNames statements to the map for the builtin types.
     *
     * @param in the model
     */
    public static void fixOldBuiltins(Model in) {
        HashSet absTypes = new HashSet();
        absTypes.add(Types.Resource);
        absTypes.add(Types.Command);
        ResIterator ni = in.listSubjectsWithProperty(RDF.type, RDFS.Class);
        while (ni.hasNext()) {
            Resource b = ni.nextResource();
            if (!in.contains(b, Types.uniqueInstanceNames)) {
                in.add(b, Types.uniqueInstanceNames, "true");
            }
            if (!in.contains(b, Protege.role)) {
                if (absTypes.contains(b)) {
                    in.add(b, Protege.role, "abstract");
                } else {
                    in.add(b, Protege.role, "concrete");
                }
            }

        }
    }

}
