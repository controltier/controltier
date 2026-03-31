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
import org.apache.log4j.NDC;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;

import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;


/**
 * usage: java ValidateRDF -t file:///.../types.rdfs [-o file:///.../obj.rdfs]
 */
public class ValidateRDF {
    public static final String INPUT_TYPES = "-t";
    public static final String INPUT_OBJEC = "-o";
    public static final String OUTPUT_TYPE = "-types-out";
    public static final String OUTPUT_OBJE = "-objects-out";
    static final String TYPES_DELETE = "-types-delete";
    static final String TYPES_ADD = "-types-add";
    static final String OBJECTS_DELETE = "-objects-delete";
    static final String OBJECTS_ADD = "-objects-add";


    String objUrl = null;
    String typUrl = null;
    String objOut = null;
    String typOut = null;
    Model objSug = ModelFactory.createDefaultModel();
    Model objDel = ModelFactory.createDefaultModel();
    Model typSug = ModelFactory.createDefaultModel();
    Model typDel = ModelFactory.createDefaultModel();
    static HashSet builtin = new HashSet();
    static HashSet assemblyTypes = new HashSet();
    static HashSet orderTypes = new HashSet();

    static {
        builtin.add(Types.Resource);
        orderTypes.add(Types.Resource);
        assemblyTypes.add(Types.Assembly);
        orderTypes.add(Types.Assembly);
        assemblyTypes.add(Types.Module);
        builtin.add(Types.Statistic);
        orderTypes.add(Types.Statistic);
        builtin.add(Types.Setting);
        orderTypes.add(Types.Setting);
        builtin.add(Types.Command);
        orderTypes.add(Types.Command);

        assemblyTypes.add(Types.Node);
        orderTypes.add(Types.Node);

        assemblyTypes.add(Types.Package);
        orderTypes.add(Types.Package);

        builtin.add(Types.Port);
        assemblyTypes.add(Types.Deployment);
        orderTypes.add(Types.Deployment);
        builtin.add(Types.DeploymentSetting);
        assemblyTypes.add(Types.Mediator);
        orderTypes.add(Types.Mediator);
        assemblyTypes.add(Types.Service);
        orderTypes.add(Types.Service);

        builtin.add(Types.FilePath);

        builtin.addAll(assemblyTypes);

        orderTypes.add(Types.Reference);

    }

    public ValidateRDF(Map params) {
        if (params.containsKey(INPUT_TYPES)) {
            typUrl = (String) params.get(INPUT_TYPES);
        } else {
            throw new IllegalArgumentException("Expected the " + INPUT_TYPES + " parameter key");
        }
        if (params.containsKey(INPUT_OBJEC)) {
            objUrl = (String) params.get(INPUT_OBJEC);
        }
        if (params.containsKey(OUTPUT_TYPE)) {
            typOut = (String) params.get(OUTPUT_TYPE);
        }
        if (params.containsKey(OUTPUT_OBJE)) {
            objOut = (String) params.get(OUTPUT_OBJE);
        }
        init();
    }

    public ValidateRDF(String objUrl, String typeUrl, String objOutput, String typOutput) {
        this.objUrl = objUrl;
        this.typUrl = typeUrl;
        this.objOut = objOutput;
        this.typOut = typOutput;
        init();
    }

    private void init() {

    }

    /**
     *
     */
    final static String USAGE = "usage: java ValidateRDF " + INPUT_TYPES + " file:///.../types.rdfs [" + INPUT_OBJEC +
            " file:///.../obj.rdfs ]";
    final static String USAGE_ADDITIONAL =
            "\toutput options:\n" +
            "\t" + OUTPUT_TYPE + " <filename>\n\t\tnew Types RDF\n" +
            "\t" + OUTPUT_OBJE + " <filename>\n\t\tnew Objects RDF\n" +
            "\t" + TYPES_DELETE + " <filename>\n\t\tremoved Types statements\n" +
            "\t" + TYPES_ADD + " <filename>\n\t\tadded Types statements\n" +
            "\t" + OBJECTS_DELETE + " <filename>\n\t\tremoved Objects statements\n" +
            "\t" + OBJECTS_ADD + " <filename>\n\t\tadded Objects statements\n" +
            "\n\t-h, -?, --help\n\t\tthis help";
    static Logger logger = Logger.getLogger(ValidateRDF.class);

    private static void usage() {
        System.err.println(USAGE + "\n" + USAGE_ADDITIONAL);
        logger.error(USAGE);
        logger.info(USAGE_ADDITIONAL);
    }

    public static void main(String args[]) throws Exception {
        if (args.length < 2) {
            usage();
            System.exit(2);
        }
        String typUrl = null;
        String objUrl = null;
        String objOut = null;
        String typOut = null;
        HashMap params = new HashMap();
        for (int i = 0; i < args.length; i += 2) {
            String s = args[i];
            String a = i + 1 < args.length ? args[i + 1] : "";
            params.put(s, a);

        }
        if (!params.containsKey(INPUT_TYPES) || params.containsKey("-?") || params.containsKey("-h")
                || params.containsKey("--help")) {
            usage();
            System.exit(2);
        }
        ValidateRDF v = new ValidateRDF(params);
        v.validate(params);
    }


    public void validate(HashMap params) throws Exception {
        Model ty = ModelFactory.createDefaultModel();
        ty.read(typUrl);
        validateTypes(ty);
        logger.info("Suggested Types Model modifications: Remove " + typDel.size() + " statements, add " +
                    typSug.size() +
                    " statements");
        if (unfixableType) {
            logger.error("Some Types Model problems could not be fixed, and must be fixed by hand.");
        }
        if (params.containsKey(TYPES_DELETE)) {
            typDel.write(new FileOutputStream((String) params.get(TYPES_DELETE)));
        }
        if (params.containsKey(TYPES_ADD)) {
            typSug.write(new FileOutputStream((String) params.get(TYPES_ADD)));
        }
        if (null != typOut) {
            ty.remove(typDel);
            ty.add(typSug);
            logger.info("Writing new Types model to " + typOut + "...");
            ty.write(new FileOutputStream(typOut));
            logger.info("Done writing new Types model to " + typOut + ".");

        }
        if (null != objUrl) {
            Model ob = ModelFactory.createDefaultModel();
            ob.read(objUrl);
            validateObjects(ty, ob);
            logger.info("Suggested Objects Model modifications: Remove " + objDel.size() + " statements, add " +
                        objSug.size() +
                        " statements");
            if (unfixableObject) {
                logger.error("Some Objects Model problems could not be fixed, and must be fixed by hand.");
            }
            if (params.containsKey(OBJECTS_DELETE)) {
                objDel.write(new FileOutputStream((String) params.get(OBJECTS_DELETE)));
            }
            if (params.containsKey(OBJECTS_ADD)) {
                objSug.write(new FileOutputStream((String) params.get(OBJECTS_ADD)));
            }
            if (null != objOut) {
                ob.remove(objDel);
                ob.add(objSug);
                logger.info("Writing new Objects model to " + objOut + "...");
                ob.write(new FileOutputStream(objOut));
                logger.info("Done writing new Objects model to " + objOut + ".");
            }
        }
    }

    private HashMap seenNames = new HashMap();
    private HashMap validatedTypes = new HashMap();

    private synchronized boolean isValidType(Resource res) {
        if (validatedTypes.containsKey(res)) {
            return ((Boolean) validatedTypes.get(res)).booleanValue();
        }
        validatedTypes.put(res, Boolean.FALSE);
        NDC.push("Type:" + res.getLocalName());
        boolean val = uncachedIsValidtype(res);
        NDC.pop();
        validatedTypes.put(res, Boolean.valueOf(val));
        return val;
    }

    private boolean uncachedIsValidtype(Resource res) {
        boolean valid = true;
        if (res.getNameSpace().equals(RDF.getURI()) || res.getNameSpace().equals(RDFS.getURI())) {
            //logger.info("(is valid type: "+res+")");
            return true;
        }
        if (!isValidSingleStatement(res, RDF.type)) {
            logger.error("Type " + res + ": Missing or multiple RDF:type statements. Stopping further check.");

            typDel.add(res.getModel().listStatements(res, RDF.type, (RDFNode) null));
            typSug.add(res, RDF.type, RDFS.Class);
            return false;
        } else if (!res.hasProperty(RDF.type, RDFS.Class)) {
            logger.error("Type " + res + ": incorrect RDF:type statement. Stopping further check.");
            typSug.add(res, RDF.type, RDFS.Class);
            return false;
        }
        if (!res.hasProperty(RDFS.subClassOf)) {
            logger.error("Type " + res + ": Missing RDFS:subClassOf statement");
            typSug.add(res, RDFS.subClassOf, Types.Resource);
            valid = false;
        } else {
            Resource obj = res.getProperty(RDFS.subClassOf).getResource();
            if (!builtin.contains(res) && !isValidType(obj)) {
                logger.error("Type " + res + ": superclass is invalid: " + obj);
                unfixableType();
                valid = false;
            }
        }
        if (!res.hasProperty(Types.order)) {
            logger.error("Type " + res + ": Missing Depo:order statement");
            unfixableType();
            valid = false;
        } else {
            Resource obj = res.getProperty(Types.order).getResource();
            if (!orderTypes.contains(obj)) {//!isValidType(obj)) {
                logger.error("Type " + res + ": Depo:order is invalid: " + obj);
                unfixableType();
                valid = false;
            }
        }
        if (!isValidSingleStatement(res, RDFS.label)) {
            logger.error("Type " + res + ": Missing or multiple RDFS:label statements");
            valid = false;
            typDel.add(res.getModel().listStatements(res, RDFS.label, (RDFNode) null));
            typSug.add(res, RDFS.label, res.getLocalName());

        } else if (!validStringObject(res.getProperty(RDFS.label))) {
            logger.error("Type " + res + ": Invalid RDFS:label statement");
            typDel.add(res.getModel().listStatements(res, RDFS.label, (RDFNode) null));
            typSug.add(res, RDFS.label, res.getLocalName());
            valid = false;
        }
        if (!isValidSingleStatement(res, RDFS.comment)) {
            logger.warn("(Type " + res + ": Missing or multiple RDFS:comment statements)");
            typDel.add(res.getModel().listStatements(res, RDFS.comment, (RDFNode) null));
            typSug.add(res, RDFS.comment, "The " + res.getLocalName() + " Type");
            //valid = false;
        }
        if (!isNotMultipleStatement(res, Protege.role)) {
            logger.error("Type " + res + ": Multiple Protege:role statements");
            typDel.add(res.getModel().listStatements(res, Protege.role, (RDFNode) null));
            typSug.add(res, Protege.role, "concrete");
            valid = false;
        } else if (res.hasProperty(Protege.role)) {
            if (!validStringObject(res.getProperty(Protege.role))) {
                logger.error("Type " + res + ": Invalid Protege:role statement");
                typDel.add(res.getModel().listStatements(res, Protege.role, (RDFNode) null));
                typSug.add(res, Protege.role, "concrete");
                valid = false;
            } else {
                String val = res.getProperty(Protege.role).getString();
                if (!"concrete".equals(val) && !"abstract".equals(val)) {
                    logger.error("Type " + res + ": Incorrect Protege:role statement value: '" + val + "'");
                    typDel.add(res.getModel().listStatements(res, Protege.role, (RDFNode) null));
                    typSug.add(res, Protege.role, "concrete");
                    valid = false;
                }
            }
        } else {
            logger.warn("(Type " + res + ": Missing a Protege:role statement)");
            typSug.add(res, Protege.role, "concrete");
        }
        if (!isValidSingleStatement(res, Types.uniqueInstanceNames)) {
            logger.error("Type " + res + ": Missing or multiple Depo:uniqueInstanceNames statements");
            typDel.add(res.getModel().listStatements(res, Types.uniqueInstanceNames, (RDFNode) null));
            typSug.add(res, Types.uniqueInstanceNames, "true");
            valid = false;
        } else {
            if (!validStringObject(res.getProperty(Types.uniqueInstanceNames))) {
                logger.error("Type " + res + ": Invalid Depo:uniqueInstanceNames statement");
                typDel.add(res.getModel().listStatements(res, Types.uniqueInstanceNames, (RDFNode) null));
                typSug.add(res, Types.uniqueInstanceNames, "true");
                valid = false;
            } else {
                String val = res.getProperty(Types.uniqueInstanceNames).getString();
                if (!"true".equals(val) && !"false".equals(val)) {
                    logger.error("Type " + res + ": Incorrect Depo:uniqueInstanceNames statement value: '" + val + "'");
                    typDel.add(res.getModel().listStatements(res, Types.uniqueInstanceNames, (RDFNode) null));
                    typSug.add(res, Types.uniqueInstanceNames, "true");
                    valid = false;
                }
            }
        }

        if (!res.hasProperty(KM.version_history)) {
            //logger.warn("(Resource " + res + ": has no DepoSys:version-history statement)");
        }


        return valid;
    }

    private boolean isValidOverriddenProperty(Resource res, Resource typeRes) {
        boolean valid = true;
        if (!isValidSingleStatement(res, RDF.type)) {
            logger.error("OverriddenProperty " + res + ": missing or multiple RDF:type statements");
            typDel.add(res.getModel().listStatements(res, RDF.type, (RDFNode) null));
            typSug.add(res, RDF.type, Protege.OverridingProperty);
            valid = false;
        } else if (!res.hasProperty(RDF.type, Protege.OverridingProperty)) {
            logger.error("OverriddenProperty " + res + ": the RDF:type statement is not Protege:OverridingProperty");
            typSug.add(res, RDF.type, Protege.OverridingProperty);
            valid = false;
        }
        if (!res.hasProperty(Protege.domain, typeRes)) {
            logger.error("OverriddenProperty " + res + ": the Protege:domain statement is invalid");
            typSug.add(res, Protege.domain, typeRes);
            valid = false;
        }
        Statement s = res.getProperty(Protege.overriddenProperty);
        if (null == s) {
            logger.error("OverriddenProperty " + res + ": the Protege:overriddenProperty statement is missing");
            unfixableType();
            valid = false;
        } else {
            Resource op = s.getResource();
            if (!op.hasProperty(RDF.type, RDF.Property)) {
                logger.error(
                        "OverriddenProperty " + res +
                        ": the Protege:overriddenProperty does not point to a RDF:Property");
                unfixableType();
                valid = false;
            }
        }
        NodeIterator ni = res.getModel().listObjectsOfProperty(res, Protege.allowedClasses);
        while (ni.hasNext()) {
            RDFNode n = ni.nextNode();
            if (!isValidType((Resource) n.as(Resource.class))) {
                logger.error("OverriddenProperty " + res +
                             ": a Protege:allowedClasses statement points to an invalid Type: " + n);
                unfixableType();
                valid = false;
            }
        }
        /*ni = res.getModel().listObjectsOfProperty(res, KM.singletonAllowedClasses);
        while (ni.hasNext()) {
            RDFNode n = ni.nextNode();
            if (!isValidType((Resource) n.as(Resource.class))) {
            logger.error("OverriddenProperty " + res +
                            ": a DepoSys:singletonAllowedClasses statement points to an invalid Type");
                valid = false;
            }
            if (!res.hasProperty(Protege.allowedClasses, (Resource) n.as(Resource.class))) {
            logger.error(
                        "OverriddenProperty " + res +
                        ": a DepoSys:singletonAllowedClasses statement exists without a Protege:allowedClases statement");
                valid = false;
            }

        }*/
        ni = res.getModel().listObjectsOfProperty(res, Protege.allowedParents);
        while (ni.hasNext()) {
            RDFNode n = ni.nextNode();
            if (!isValidType((Resource) n.as(Resource.class))) {
                logger.error("OverriddenProperty " + res +
                             ": a Protege:allowedParents statement points to an invalid Type");
                unfixableType();
                valid = false;
            }
        }
        ni = res.getModel().listObjectsOfProperty(res, Protege.allowedValues);
        while (ni.hasNext()) {
            RDFNode n = ni.nextNode();
            if (!validStringObject(n)) {
                logger.error("OverriddenProperty " + res +
                             ": a Protege:allowedvalues statement is not a String");
                unfixableType();
                valid = false;
            }
        }

        return valid;
    }

    private boolean isValidOverrides(Resource typeRes) {
        boolean valid = true;
        NodeIterator ni = typeRes.getModel().listObjectsOfProperty(typeRes, Types.propertyOverride);
        while (ni.hasNext()) {
            RDFNode n = ni.nextNode();
            if (!n.canAs(Resource.class)) {
                logger.error("Type " + typeRes + ": a Depo:propertyOverride statement doesn't have a resource object");
                unfixableType();
                valid = false;
            }
            Resource r = (Resource) n.as(Resource.class);
            if (!isValidOverriddenProperty(r, typeRes)) {
                valid = false;
            }
        }
        return valid;
    }

    private boolean validStringProperty(Resource res, Property prop) {
        if (!res.hasProperty(prop)) {
            logger.error("Resource <" + res + "> has no <" + prop + "> statement");
            return false;
        }
        boolean valid = validStringObject(res.getProperty(prop));
        if (!valid) {
            logger.error("Resource <" + res + ">: the <" + prop + "> statement is not a valid string statement");
        }
        return valid;
    }

    private boolean validStringObject(Statement stm) {
        if (null == stm) {
            return false;
        }
        RDFNode obj = stm.getObject();
        return validStringObject(obj);
    }

    private boolean validStringObject(RDFNode obj) {
        if (!obj.canAs(Literal.class)) {
            return false;
        } else {
            Literal l = (Literal) obj.as(Literal.class);
            return !(null != l.getDatatype() && l.getDatatype() != com.hp.hpl.jena.datatypes.xsd.XSDDatatype.XSDstring);
        }
    }

    public void validateTypes(Model types) {
        logger.info("Begin Types Validation");
        StmtIterator stmi = types.listStatements(null, RDF.type, RDFS.Class);
        int invalidTypes = 0;
        while (stmi.hasNext()) {
            Statement stm = stmi.nextStatement();
            Resource subj = stm.getSubject();
            //logger.info("Testing valid type: "+subj);
            if (!isValidType(subj)) {
                invalidTypes++;
            }

        }
        stmi = types.listStatements(null, RDF.type, RDFS.Class);
        int invalidOvers = 0;
        while (stmi.hasNext()) {
            Statement stm = stmi.nextStatement();
            Resource subj = stm.getSubject();
            if (!isValidOverrides(subj)) {
                invalidOvers++;
            }

        }
        if (invalidTypes > 0) {
            logger.info("Found " + invalidTypes + " invalid Types");
        } else {
            logger.info("All Types valid");
        }
        if (invalidOvers > 0) {
            logger.info("Found " + invalidOvers + " invalid OverriddenProperties");
        } else {
            logger.info("(All OverriddenProperties valid)");
        }
    }

    private HashMap validObjects = new HashMap();

    public boolean isValidObject(Resource res, Model types) {
        if (validObjects.containsKey(res.getURI())) {
            return ((Boolean) validObjects.get(res.getURI())).booleanValue();
        }
        validObjects.put(res.getURI(), Boolean.FALSE);
        NDC.push("Obj:" + res.getLocalName());
        boolean val = isCachedValidObject(res, types);
        NDC.pop();
        validObjects.put(res.getURI(), Boolean.valueOf(val));
        return val;
    }

    /**
     * checks tthat the resource has valid string values for the properties. adds suggested modifications to the
     * suggestion models.
     *
     * @param res   the resource
     * @param props the properties
     *
     * @return true if all properties were valid
     */
    boolean validObjectStringProperties(Resource res, Property[] props) {
        boolean valid = true;
        for (int i = 0; i < props.length; i++) {
            if (!isValidSingleStatement(res, props[i])) {

                logger.error("Object " + res + " has none or multiple <" + props[i] + "> statements");
                objDel.add(res.getModel().listStatements(res, props[i], (RDFNode) null));
                objSug.add(res, props[i], "");
                valid = false;
            } else if (!validStringProperty(res, props[i])) {
                logger.error("Object " + res + " has invalid (non-string) <" + props[i] + "> statement");
                objDel.add(res.getModel().listStatements(res, props[i], (RDFNode) null));
                objSug.add(res, props[i], "");
                valid = false;
            }
        }
        return valid;
    }

    public boolean isValidOrderStatements(Resource res, Resource order) {
        Model types = order.getModel();
        boolean valid = true;
        if (assemblyTypes.contains(order)) {
            NodeIterator ni = res.getModel().listObjectsOfProperty(res, Types.resources);
            while (ni.hasNext()) {
                RDFNode n = ni.nextNode();
                if (!n.canAs(Resource.class)) {
                    logger.error("Object " + res + " a Depo:resources statement is invalid: " + n);
                    objDel.add(res, Types.resources, n);
                    valid = false;
                } else if (!isValidObject((Resource) n.as(Resource.class), types)) {
                    //logger.warn("Object " + res + " a Depo:resources statement points to a possibly invalid Object: " + n);
                    //unfixableObject();
                    //objDel.add(res, Types.resources, n);
                    //valid = false;
                }
            }
        }
        if (order.equals(Types.Resource)) {

        } else if (order.equals(Types.Assembly)) {

        } else if (order.equals(Types.Command)) {
            if (!validObjectStringProperties(res, new Property[]{
                Types.executionString,
                Types.argumentString,
                Types.controller
            })) {
                logger.error("Object " + res + " had some invalid statement for order " + order);

                valid = false;
            }

            //   String con = res.getProperty(Types.controller).getString();
            //TODO: something
        } else if (order.equals(Types.Deployment) || order.equals(Types.Service) || order.equals(Types.Mediator)) {
            if (!validObjectStringProperties(res, new Property[]{
                Types.deployment_basedir,
                Types.deployment_install_root,
                Types.deployment_startup_rank,
                Types.manages_deployments
            })) {
                logger.error("Object " + res + " had some invalid statement for order " + order);
                valid = false;
            }
            if (!isValidSingleStatement(res, Types.deployment_startup_rank)) {
                logger.error("Object " + res + ": Missing or multiple Depo:deployment_runlevel statements");
                objDel.add(res.getModel().listStatements(res, Types.deployment_startup_rank, (RDFNode) null));
                objSug.add(res, Types.deployment_startup_rank, "");
                valid = false;
            }
            if (!isValidSingleStatement(res, Types.manages_deployments)) {
                logger.error("Object " + res + ": Missing or multiple Depo:manages_deployments statements");
                objDel.add(res.getModel().listStatements(res, Types.manages_deployments, (RDFNode) null));
                objSug.add(res, Types.manages_deployments, "false");
                valid = false;
            }
        } else if (order.equals(Types.Node)) {
            if (!validObjectStringProperties(res, new Property[]{
                Types.ctl_base,
                Types.ctl_home,
                Types.ctl_username,
                Types.ctl_password,
                Types.os_arch,
                Types.os_family,
                Types.os_name,
                Types.os_version,
                Types.hostname
            })) {
                logger.error("Object " + res + " had some invalid statement for order " + order);
                valid = false;
            }
        } else if (order.equals(Types.Package)) {
            if (!validObjectStringProperties(res, new Property[]{
                Types.package_arch,
                Types.package_base,
                Types.package_buildtime,
                Types.package_filename,
                Types.package_filetype,
                Types.package_release,
                Types.package_vendor,
                Types.package_version,
                Types.package_install_root,
                Types.package_repo_url,
                Types.package_release_tag,
                Types.package_install_rank
            })) {
                logger.error("Object " + res + " had some invalid statement for order " + order);
                valid = false;
            }
            if (!isValidSingleStatement(res, Types.package_restart)) {
                logger.error("Object " + res + ": Missing or multiple Depo:package_restart statements");
                objDel.add(res.getModel().listStatements(res, Types.package_restart, (RDFNode) null));
                objSug.add(res, Types.package_restart, "false");
                valid = false;
            }
           if (!isValidSingleStatement(res, Types.package_install_root)) {
                logger.error("Object " + res + ": Missing or multiple Depo:package_install_root statements");
                objDel.add(res.getModel().listStatements(res, Types.package_install_root, (RDFNode) null));
                objSug.add(res, Types.package_install_root, "");
                valid = false;
            }
        } else if (order.equals(Types.Setting)) {
            if (!validObjectStringProperties(res, new Property[]{
                Types.settingType,
                Types.settingValue
            })) {
                logger.error("Object " + res + " had some invalid statement for order " + order);
                valid = false;
            }
        } else if (order.equals(Types.Statistic)) {
            if (!validObjectStringProperties(res, new Property[]{
                Types.metricType,
                Types.metricName
            })) {
                logger.error("Object " + res + " had some invalid statement for order " + order);
                valid = false;
            }
        } else if (order.equals(Types.Reference)) {
            //do nothing
        } else {
            logger.error("Object " + res + " has an unkown Depo:order property value: " + order);
            unfixableObject();
            valid = false;
        }
        return valid;
    }

    public boolean validStringProperties(Resource res, Property[] props) {
        boolean valid = true;
        for (int i = 0; i < props.length; i++) {
            if (!validStringProperty(res, props[i])) {
                valid = false;
            }
        }
        return valid;
    }

    public boolean validSingleStringProperties(Resource res, Property[] props) {
        boolean valid = true;
        for (int i = 0; i < props.length; i++) {
            if (!isValidSingleStatement(res, props[i])) {

                logger.error(res + " has none or multiple <" + props[i] + "> statements");
                valid = false;
            }
            if (!validStringProperty(res, props[i])) {
                valid = false;
            }
        }
        return valid;
    }

    public boolean isConcreteType(Resource type) {
        return "concrete".equals(type.getProperty(Protege.role).getString());
    }

    private HashMap uniqueNames = new HashMap();

    public boolean isValidUniqueInstanceName(Resource res, Resource type) {
        if ("true".equals(type.getProperty(Types.uniqueInstanceNames).getString())
        ) {
            String name = res.getProperty(RDFS.label).getString();
            HashMap names = (HashMap) uniqueNames.get(type.getURI());
            if (names == null) {
                names = new HashMap();
            }
            if (names.containsKey(name) && !res.getURI().equals(names.get(name))) {
                logger.error("Type " + type + ": duplicate name \"" + name + "\" found in multiple instances");
                logger.error("Duplicate names: (" + res + "," + names.get(name) + ")");
                unfixableObject();
                return false;
            }
            names.put(res.getProperty(RDFS.label).getString(), res.getURI());
            uniqueNames.put(type.getURI(), names);

        }
        return true;
    }

    boolean unfixableType = false;

    void unfixableType() {
        logger.warn("***[ no suggested fixes made for the previous error ]***");
        unfixableType = true;
    }

    boolean unfixableObject = false;

    void unfixableObject() {
        logger.warn("***[ no suggested fixes made for the previous error ]***");
        unfixableObject = true;
    }

    public boolean isCachedValidObject(Resource res, Model types) {
        boolean valid = true;
        if (!isValidSingleStatement(res, RDF.type)) {

            logger.error("Object " + res +
                         ": has no or multiple RDF:type statements. Stopping further check.");
            unfixableObject();
            return false;
        } else {
            Resource typeRes = res.getProperty(RDF.type).getResource();

            if (!isValidType(types.getResource(typeRes.getURI()))) {
                logger.error("Object " + res + " RDF:type points to an invalid Type: " + typeRes);
                unfixableObject();
                valid = false;
            } else {
                //check label
                if (!isValidSingleStatement(res, RDFS.label)) {
                    logger.error("Object " + res + " has none or multiple RDFS:label statements");
                    objDel.add(res.getModel().listStatements(res, RDFS.label, (RDFNode) null));
                    objSug.add(res, RDFS.label, res.getLocalName());
                    valid = false;
                } else if (!validStringObject(res.getProperty(RDFS.label))) {
                    logger.error("Object " + res + " RDFS:label statement is not valid");
                    objDel.add(res.getModel().listStatements(res, RDFS.label, (RDFNode) null));
                    objSug.add(res, RDFS.label, res.getLocalName());
                    valid = false;
                } else {

                    //check instance names.
                    if (!isValidUniqueInstanceName(res, types.getResource(typeRes.getURI()))) {
                        objDel.add(res.getModel().listStatements(res, RDFS.label, (RDFNode) null));
                        objSug.add(res, RDFS.label, res.getLocalName());
                        valid = false;
                    }
                }
                //check type role
                if (!isConcreteType(types.getResource(typeRes.getURI()))) {
                    logger.error("Object " + res + " is an instance of an Abstract type: " + typeRes);
                    objDel.add(res.getModel().listStatements(res, RDF.type, (RDFNode) null));
                    objSug.add(res, RDF.type, Types.Assembly);
                    valid = false;
                }

                //check statements specific to the Order
                Resource tres = types.getResource(typeRes.getURI());
                Resource ord = tres.getProperty(Types.order).getResource();
                if (!isValidOrderStatements(res, ord)) {
                    valid = false;
                }
            }
        }
        if (!isValidSingleStatement(res, RDFS.comment)) {
            logger.error("Object " + res + " has none or multiple RDFS:comment statements");
            objDel.add(res.getModel().listStatements(res, RDFS.comment, (RDFNode) null));
            objSug.add(res, RDFS.comment, "");
            //valid = false;
        } else if (!validStringObject(res.getProperty(RDFS.comment))) {
            logger.error("Object " + res + " RDFS:label statement is not valid");
            objDel.add(res.getModel().listStatements(res, RDFS.comment, (RDFNode) null));
            objSug.add(res, RDFS.comment, "");
            //valid = false;
        }


        return valid;
    }

    public boolean isValidSingleStatement(Resource res, Property prop) {
        StmtIterator si = res.getModel().listStatements(res, prop, (RDFNode) null);
        int i = 0;
        while (si.hasNext()) {
            si.nextStatement();
            i++;
            if (i > 1) {
                si.close();
                break;
            }
        }

        return i == 1;
    }

    public boolean isNotMultipleStatement(Resource res, Property prop) {
        StmtIterator si = res.getModel().listStatements(res, prop, (RDFNode) null);
        int i = 0;
        while (si.hasNext()) {
            si.nextStatement();
            i++;
            if (i > 1) {
                si.close();
                break;
            }
        }

        return i <= 1;
    }

    public void validateObjects(Model types, Model objects) {
        StmtIterator stmi = objects.listStatements(null, RDF.type, (RDFNode) null);
        logger.info("Begin Objects Validation");
        int invalid = 0;
        while (stmi.hasNext()) {
            Statement stm = stmi.nextStatement();
            Resource subj = stm.getSubject();
            Resource obj = stm.getResource();
            if (obj.equals(RDFS.Class) || obj.equals(RDF.Property)) {
                logger.error("Resource " + subj + " is not an Object: type is " + obj);
                continue;
            }
            if (!isValidObject(subj, types)) {
                invalid++;
                logger.error("Object " + subj + " is invalid (" + invalid + ")");
            }

        }
        if (invalid > 0) {
            logger.info("Found " + invalid + " invalid Objects");
        } else {
            logger.info("All Objects valid");
        }

    }


}
