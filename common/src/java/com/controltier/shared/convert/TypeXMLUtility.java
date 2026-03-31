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
* TypeXMLUtility.java
* 
* User: greg
* Created: Feb 20, 2007 12:01:42 PM
* $Id: TypeXMLUtility.java 9656 2010-01-09 23:05:58Z ahonor $
*/
package com.controltier.shared.convert;

import com.controltier.shared.SharedConstants;
import com.controltier.shared.core.IDispatchCommandCore;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.networkgps.itnav.colony.wrap.ICommandEnt;
import org.apache.log4j.Logger;
import org.dom4j.Document;
import org.dom4j.DocumentFactory;
import org.dom4j.Element;
import org.dom4j.Namespace;
import org.dom4j.Node;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.mbuilder.vocabulary.Modules;

import java.util.*;


/**
 * TypeXMLUtility converts between the XML type format and RDF.  When converting to RDF, namespace defintions must be
 * defined. They can either be defined explicitly in the method call, or implicitly in the root element of the input
 * document using xml namespaces. <br> The static methods {@link #convertRDFToXML(com.hp.hpl.jena.rdf.model.Model,
 *com.hp.hpl.jena.rdf.model.Model)}, {@link #convertXMLToRDF(org.dom4j.Document,com.hp.hpl.jena.rdf.model.Model,
 *com.hp.hpl.jena.rdf.model.Model)}, and {@link #convertXMLToRDF(org.dom4j.Document,com.hp.hpl.jena.rdf.model.Model,
 *com.hp.hpl.jena.rdf.model.Model,String,String,String)} can be used, or a new TypeXMLUtility instance can be
 * created and the non-static methods used: {@link #convertDocument(org.dom4j.Document,com.hp.hpl.jena.rdf.model.Model,
 *com.hp.hpl.jena.rdf.model.Model)} and {@link #convertTypeModel(com.hp.hpl.jena.rdf.model.Model,
 *com.hp.hpl.jena.rdf.model.Model)} to convert from/to XML respectively.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9656 $
 */
public class TypeXMLUtility {
    public static final Logger logger = Logger.getLogger(TypeXMLUtility.class);

    private String moduleNS;
    private String typeNS;
    private String commandNS;

    /**
     * Create a new TypeXMLUtility with empty namespaces
     */
    public TypeXMLUtility() {
        super();
    }

    /**
     * Create a new TypeXMLUtility and define namespaces.
     *
     * @param moduleNS
     * @param typeNS
     * @param commandNS
     */
    public TypeXMLUtility(String moduleNS, String typeNS, String commandNS) {
        this.moduleNS = moduleNS;
        this.typeNS = typeNS;
        this.commandNS = commandNS;

    }

    /**
     * Utility method to convert XML to RDF.  Namespaces for commands, modules and types must be defined in the root
     * element of the XML document. Prefixes are "cmd", "module", and "type" respectively. e.g.:
     * <pre>
     * &lt;types xmlns:cmd="http://..." xmlns:module="http://..." xmlns:type="http://..." &gt; ...
     * </pre>
     *
     * @param input       input XML document
     * @param typemodel   model to add type statements to
     * @param modulemodel model to add module statements to.
     *
     * @throws TypeXMLProcessorException
     */
    public static void convertXMLToRDF(Document input, Model typemodel, Model modulemodel)
        throws TypeXMLProcessorException {
        new TypeXMLUtility().convertDocument(input, typemodel, modulemodel);
    }

    /**
     * Utility method to convert XML to RDF.
     *
     * @param input       input XML document
     * @param typemodel   model to add type statements to
     * @param modulemodel model to add module statements to.
     * @param moduleNS    namespace URI for modules
     * @param typeNS      namespace URI for types
     * @param commandNS   namespace URI for commands
     *
     * @throws TypeXMLProcessorException if there is an error processing the rdf
     */
    public static void convertXMLToRDF(Document input,
                                       Model typemodel,
                                       Model modulemodel,
                                       String moduleNS,
                                       String typeNS,
                                       String commandNS)
        throws TypeXMLProcessorException {
        new TypeXMLUtility(moduleNS, typeNS, commandNS).convertDocument(input, typemodel, modulemodel);
    }

    /**
     * Converts types in the type and module models into an XML document.
     *
     * @param typeinput   model containing type definitions
     * @param moduleinput model containing module definitions
     *
     * @return a Document
     *
     * @throws TypeXMLGeneratorException if there is an error generating xml or understanding the rdf
     */
    public static Document convertRDFToXML(Model typeinput,
                                           Model moduleinput)
        throws TypeXMLGeneratorException {

        return new TypeXMLUtility().convertTypeModel(typeinput, moduleinput);
    }

    /**
     * Convert an input document to RDF.
     *
     * @param input       document
     * @param typemodel   type model
     * @param modulemodel module model
     *
     * @throws TypeXMLProcessorException if there is a problem.
     */
    public void convertDocument(Document input, Model typemodel, Model modulemodel) throws TypeXMLProcessorException {
        if (null == typemodel) {
            typemodel = ModelFactory.createDefaultModel();
        }
        if (null == modulemodel) {
            modulemodel = typemodel;
        }

        if (null == moduleNS) {
            Namespace ns = input.getRootElement().getNamespaceForPrefix("module");
            if (null != ns) {
                moduleNS = ns.getURI();
            }
        }
        if (null == typeNS) {
            Namespace ns = input.getRootElement().getNamespaceForPrefix("type");
            if (null != ns) {
                typeNS = ns.getURI();
            }
        }
        if (null == commandNS) {
            Namespace ns = input.getRootElement().getNamespaceForPrefix("cmd");
            if (null != ns) {
                commandNS = ns.getURI();
            }
        }
        if (null == commandNS || null == typeNS || null == moduleNS) {
            throw new TypeXMLProcessorException(
                "XML Namepsaces not defined for these prefixes: " + (null == commandNS ? "cmd " : "") +
                (null == typeNS ? "type " : "") + (null == moduleNS ? "module" : ""));

        }
        typemodel.setNsPrefix("rdf", RDF.getURI());
        typemodel.setNsPrefix("rdfs", RDFS.getURI());
        typemodel.setNsPrefix("module", moduleNS);
        typemodel.setNsPrefix("type", typeNS);
        typemodel.setNsPrefix("cmd", commandNS);
        typemodel.setNsPrefix("depo", Types.getURI());
        typemodel.setNsPrefix("dsys", KM.getURI());
        typemodel.setNsPrefix("protege", Protege.getURI());
        modulemodel.setNsPrefixes(typemodel.getNsPrefixMap());

        if (input.getRootElement().getName().equals("type")) {
            readType(input.getRootElement(), typemodel, modulemodel);
        } else if (input.getRootElement().getName().equals("types")) {
            for (Iterator i = input.getRootElement().elements("type").iterator(); i.hasNext();) {
                Element elem = (Element) i.next();
                readType(elem, typemodel, modulemodel);
            }
        }
    }

    /**
     * Convert a Type model to a XML document.
     *
     * @param typeInput   input type model
     * @param moduleInput input module model
     *
     * @return a Document
     *
     * @throws TypeXMLGeneratorException if there is an error generating XML or understanding the RDF
     */
    public Document convertTypeModel(Model typeInput, Model moduleInput) throws TypeXMLGeneratorException {
        Document output = DocumentFactory.getInstance().createDocument();
        Element elem = output.addElement("types");
        if (null != moduleInput.getNsPrefixURI("cmd")) {
            elem.addNamespace("cmd", moduleInput.getNsPrefixURI("cmd"));
        }else if (null!=getCommandNS()){
            elem.addNamespace("cmd", getCommandNS());
        }
        if (null != moduleInput.getNsPrefixURI("module")) {
            elem.addNamespace("module", moduleInput.getNsPrefixURI("module"));
        }else if (null!=getModuleNS()) {
            elem.addNamespace("module", getModuleNS());
        }
        if (null != moduleInput.getNsPrefixURI("type")) {
            elem.addNamespace("type", moduleInput.getNsPrefixURI("type"));
        } else if (null != typeInput.getNsPrefixURI("type")) {
            elem.addNamespace("type", typeInput.getNsPrefixURI("type"));
        }else if (null!=getTypeNS()) {
            elem.addNamespace("type", getTypeNS());
        }

        TreeMap ts = new TreeMap();
        for (ResIterator i = typeInput.listSubjectsWithProperty(RDF.type, RDFS.Class); i.hasNext();) {
            Resource typeres = i.nextResource();
            if (!(typeres.hasProperty(RDFS.label) && typeres.hasProperty(Types.uniqueInstanceNames))) {
                continue;
            }
            String label = typeres.getRequiredProperty(RDFS.label).getString();

            ts.put(label, typeres);
        }
        for (Iterator i = ts.keySet().iterator(); i.hasNext();) {
            String label = (String) i.next();
            Resource typeres = (Resource) ts.get(label);

            Element typeelem = writeType(typeres, elem);
            Resource modres = null;
            for (ResIterator j = moduleInput.listSubjectsWithProperty(RDF.type, RDFS.Class); j.hasNext();) {
                Resource test = j.nextResource();
                if (test.hasProperty(RDFS.label, label) && test.hasProperty(Modules.module_direction_constraint)) {
                    modres = test;
                    break;
                }

            }
            if (null != modres) {
                writeModule(modres, typeelem);
            }

        }
        return output;
    }


    private static HashMap modProps = new HashMap();
    private static HashMap modPropsTypes = new HashMap();
    private static HashMap modPropsMulti = new HashMap();

    public String getModuleNS() {
        return moduleNS;
    }

    public String getTypeNS() {
        return typeNS;
    }

    public String getCommandNS() {
        return commandNS;
    }

    static {
        modProps.put(RDFS.label, "@name");
        modProps.put(RDFS.comment, "description");
        modProps.put(RDFS.subClassOf, "supertype/typereference/@name");
        modPropsTypes.put(RDFS.subClassOf, "module-name-resource");
        /*
        <command-settings><!--could also be called module-settings-->
    <notification notify="true">
	<email>admin@domain.com</email>
    </notification>
    <template-directory>${module.dir}/templates</template-directory>
    <dependency-view parents="false" children="true" proximity="1"/>
    <logger name="Apache"/>
  </command-settings>
         */
        modProps.put(Modules.moduleNotify, "command-settings/notification/@notify");
        modPropsTypes.put(Modules.moduleNotify, "boolean");
        modProps.put(Modules.module_proximity_constraint, "command-settings/dependency-view/@proximity");
        modProps.put(Modules.module_direction_constraint, "command-settings/dependency-view");
        modPropsTypes.put(Modules.module_direction_constraint, "module-dependency-view-direction");
        modProps.put(Modules.module_logger_name, "command-settings/logger/@name");
        modProps.put(Modules.moduleXformsDir, "command-settings/template-directory");

    }

    /**
     * processor interface for reading XML and creating statements for a Resource
     */
    private interface processor {
        /**
         * process the XML element, and produce statements for the Resource
         *
         * @param element
         * @param resource
         *
         * @throws TypeXMLProcessorException
         */
        public void process(Element element, Resource resource) throws TypeXMLProcessorException;
    }

    /**
     * generator interface for generating XML from statements of a Resource
     */
    private interface generator {
        /**
         * generate XML for the Resource at the given Element
         *
         * @param resource
         * @param element
         *
         * @throws TypeXMLGeneratorException
         */
        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException;
    }

    private class allowedValue implements processor, generator {

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String prop = element.attributeValue("type-property");
            if (null == prop) {
                throw new TypeXMLProcessorException(
                    "type-property attribute is required, " + reportNodeErrorLocation(element));
            }
            String typeName = resource.getLocalName();
            String depoPropUri = Types.getURI() + prop;
            String propUri = Protege.getURI() + typeName + "_" + prop;
            Model mod = resource.getModel();
            Resource cres = mod.createResource(propUri, Protege.OverridingProperty);
            resource.addProperty(Types.propertyOverride, cres);
            cres.addProperty(Protege.overriddenProperty, mod.getResource(depoPropUri));
            cres.addProperty(Protege.domain, resource);
            processBoolean(element.attribute("enforced"), cres, Types.enforceConstrainedValues);


            for (Iterator i = element.selectNodes("allowedvalue").iterator(); i.hasNext();) {
                Node node = (Node) i.next();

                Element elem = (Element) node;
                String val = elem.attributeValue("value");
                if (null == val) {
                    throw new TypeXMLProcessorException("value attribute is required, " + reportNodeErrorLocation(
                        element));
                }
                cres.addProperty(Protege.allowedValues, val);
                if ("true".equals(elem.attributeValue("default"))) {
                    cres.addProperty(Protege.defaultValues, val);
                }
            }


        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            /*

    <allowedvalue-constraint
	enforced="false"
	type-property="deployment-install-root"><!--"depo:" prefix is implicitly default-->
	<allowedvalue value="/usr/local/apache" default="true"/>
	<allowedvalue value="/usr/local/apache2" default="false"/>
    </allowedvalue-constraint>
             */
            Resource prop = resource.getRequiredProperty(Protege.overriddenProperty).getResource();
            Element alv = element.addElement("allowedvalue-constraint");
            if (resource.hasProperty(Types.enforceConstrainedValues)) {
                addAttribute(alv, "enforced", resource, Types.enforceConstrainedValues);
            }
            alv.addAttribute("type-property", prop.getLocalName());
            TreeSet values = new TreeSet();
            for (StmtIterator si = resource.listProperties(Protege.allowedValues); si.hasNext();) {
                Statement stm = si.nextStatement();
                String value = stm.getString();
                values.add(value);
            }
            for(Iterator i=values.iterator();i.hasNext();) {
                String value = (String) i.next();
                Element ave = alv.addElement("allowedvalue");

                ave.addAttribute("value", value);
                ave.addAttribute("default", Boolean.toString(resource.hasProperty(Protege.defaultValues, value)));
            }
        }
    }


    private class dependencyConstraint implements processor, generator {

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String kind = element.attributeValue("kind");
            String prop = null;
            if ("parent".equals(kind)) {
                prop = "referrers";
            } else if ("child".equals(kind)) {
                prop = "resources";
            } else {
                throw new TypeXMLProcessorException(
                    "kind attribute must be either child or parent, " + reportNodeErrorLocation(element));
            }
            String typeName = resource.getLocalName();
            String depoPropUri = Types.getURI() + prop;
            String propUri = Protege.getURI() + typeName + "_" + prop;
            Model mod = resource.getModel();
            Resource cres = mod.createResource(propUri, Protege.OverridingProperty);
            resource.addProperty(Types.propertyOverride, cres);
            cres.addProperty(Protege.overriddenProperty, mod.getResource(depoPropUri));
            cres.addProperty(Protege.domain, resource);
            processBoolean(element.attribute("enforced"), cres, Types.enforceConstrainedValues);


            for (Iterator i = element.selectNodes("allowedtypes/typereference").iterator(); i.hasNext();) {
                Element node = (Element) i.next();
                String tname = node.attributeValue("name");
                if(null==tname) {
                    throw new TypeXMLProcessorException(
                        "attribute name is required for typereference element, " + reportNodeErrorLocation(element));
                }
                String typeUri = typeNS + tname;
                cres.addProperty(Protege.allowedClasses, ResourceFactory.createResource(typeUri));
            }


            for (Iterator i = element.selectNodes("singletontypes/typereference").iterator(); i.hasNext();) {
                Element node = (Element) i.next();
                String tname = node.attributeValue("name");
                if (null == tname) {
                    throw new TypeXMLProcessorException(
                        "attribute name is required for typereference element, " + reportNodeErrorLocation(element));
                }
                String typeUri = typeNS + tname;
                cres.addProperty(Protege.allowedClasses, ResourceFactory.createResource(typeUri));
                cres.addProperty(KM.singletonAllowedClasses, ResourceFactory.createResource(typeUri));
            }

        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            Resource prop = resource.getRequiredProperty(Protege.overriddenProperty).getResource();
            Element alv = element.addElement("dependency-constraint");
            alv.addAttribute("enforced",
                             resource.hasProperty(Types.enforceConstrainedValues)
                             ? resource.getProperty(Types.enforceConstrainedValues).getString() : "false");
            alv.addAttribute("kind", Types.resources.equals(prop) ? "child" : "parent");

            if (resource.hasProperty(Protege.allowedClasses)) {
                Element allowed = alv.addElement("allowedtypes");

                TreeSet types = new TreeSet();
                for (StmtIterator si = resource.listProperties(Protege.allowedClasses); si.hasNext();) {
                    Statement stm = si.nextStatement();
                    Resource res = stm.getResource();
                    types.add(res.getLocalName());
                }
                for (Iterator i = types.iterator(); i.hasNext();) {
                    String name = (String) i.next();
                    Element ave = allowed.addElement("typereference");
                    ave.addAttribute("name", name);
                }
            }
            if (resource.hasProperty(KM.singletonAllowedClasses)) {
                Element allowed = alv.addElement("singletontypes");


                TreeSet types = new TreeSet();
                for (StmtIterator si = resource.listProperties(KM.singletonAllowedClasses); si.hasNext();) {
                    Statement stm = si.nextStatement();
                    Resource res = stm.getResource();
                    types.add(res.getLocalName());
                }
                for (Iterator i = types.iterator(); i.hasNext();) {
                    String name = (String) i.next();
                    Element ave = allowed.addElement("typereference");
                    ave.addAttribute("name", name);
                }
            }
        }

    }

    private class attribute implements processor, generator {

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String label = element.attributeValue("name");
            String prop = element.attributeValue("type-property");
            if (null == label) {
                throw new TypeXMLProcessorException("attribute name is required, " + reportNodeErrorLocation(element));
            }
            if (null == prop) {
                throw new TypeXMLProcessorException(
                    "attribute type-property is required, " + reportNodeErrorLocation(element));
            }
            Resource attr = resource.getModel().createResource(KM.Attribute);
            attr.addProperty(RDFS.label, label);
            attr.addProperty(KM.attribute_property, ResourceFactory.createResource(Types.getURI() + prop));
            resource.addProperty(KM.attribute, attr);
        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            if (!resource.hasProperty(RDF.type, KM.Attribute)
                || !resource.hasProperty(RDFS.label)
                || !resource.hasProperty(KM.attribute_property)) {
                logger.warn("attribute resource is missing required properties: " + resource);
                return;
            }
            Element attr = element.addElement("attribute");
            attr.addAttribute("name", resource.getRequiredProperty(RDFS.label).getString());
            attr.addAttribute("type-property",
                              resource.getRequiredProperty(KM.attribute_property).getResource().getLocalName());

        }

    }

    private class attributeDefault implements processor, generator {
        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String label = element.attributeValue("name");
            String value = element.attributeValue("value");
            if (null == label) {
                throw new TypeXMLProcessorException("attribute name is required, " + reportNodeErrorLocation(element));
            }
            if (null == value) {
                throw new TypeXMLProcessorException("attribute value is required, " + reportNodeErrorLocation(element));
            }
            Resource attr = resource.getModel().createResource(KM.AttributeDefault);
            attr.addProperty(RDFS.label, label);
            attr.addProperty(KM.attribute_default_value, value);
            resource.addProperty(KM.attribute_default, attr);
        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            if (!resource.hasProperty(RDF.type, KM.AttributeDefault) || !resource.hasProperty(RDFS.label)
                || !resource.hasProperty(KM.attribute_default_value)) {
                logger.warn("attribute_default resource is missing required properties: " + resource);
                return;
            }
            Element attr = element.addElement("attribute-default");
            attr.addAttribute("name", resource.getRequiredProperty(RDFS.label).getString());
            attr.addAttribute("value",
                              resource.getRequiredProperty(KM.attribute_default_value).getString());

        }

    }

    private class successhandler implements processor, generator {
        private Map commandsMap;

        public successhandler(Map commandsMap) {
            this.commandsMap = commandsMap;
        }

        public successhandler() {
            super();
        }

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String email = element.attributeValue("notify-email");
            String subj = "";
            if (null != element.element("notify-subject")) {
                subj = element.element("notify-subject").getText();
            }
            String file = "";
            if (null != element.element("notify-message-file")) {
                file = element.element("notify-message-file").getText();
            }
            if (null != email) {
                resource.addProperty(Modules.success_handler_notify_email, email);
            }
            resource.addProperty(Modules.success_handler_notify_subject, subj);
            resource.addProperty(Modules.success_handler_notify_messagefile, file);
        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {

            //success handler
            if (resource.hasProperty(Modules.success_handler_notify_email)
                && !"".equals(resource.getRequiredProperty(Modules.success_handler_notify_email).getString())
                && resource.hasProperty(Modules.success_handler_notify_subject)
                && !"".equals(resource.getRequiredProperty(Modules.success_handler_notify_subject).getString())
                && resource.hasProperty(Modules.success_handler_notify_messagefile)
                && !"".equals(resource.getRequiredProperty(Modules.success_handler_notify_messagefile).getString())
                ) {

                Element shelem = element.addElement("success-handler");
                shelem.addAttribute("notify-email",
                    resource.getProperty(Modules.success_handler_notify_email).getString());

                shelem.addElement("notify-subject")
                    .setText(resource.getProperty(Modules.success_handler_notify_subject).getString());

                shelem.addElement("notify-message-file")
                    .setText(resource.getProperty(Modules.success_handler_notify_messagefile).getString());
            }
        }
    }

    private class errorhandler implements processor, generator {
        private Map commandsMap;

        public errorhandler(Map commandsMap) {
            super();
            this.commandsMap = commandsMap;
        }

        public errorhandler() {
            super();
        }

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {

            String prompt = null;
            if (null != element.element("prompt")) {
                prompt = element.element("prompt").getText();
            }
            String command = null;
            if (null != element.element("command")) {
                command = element.element("command").attributeValue("name");
            }
            String notifyemail = null;
            if (null != element.element("notify")) {
                notifyemail = element.element("notify").attributeValue("email");
            }
            String notifysubject = null;
            if (null != element.element("notify") && null != element.element("notify").element("subject")) {
                notifysubject = element.element("notify").element("subject").getText();
            }
            String notifymessagefile = null;
            if (null != element.element("notify") && null != element.element("notify").element("message-file")) {
                notifymessagefile = element.element("notify").element("message-file").getText();
            }
            String report = null;
            if (null != element.element("report")) {
                report = element.element("report").getText();
            }
            processBoolean(element.attribute("quiet"), resource, Modules.error_handler_quiet);
            if (null != prompt) {
                resource.addProperty(Modules.error_handler_prompt_message, prompt);
            }
            if (null != command) {
                resource.addProperty(Modules.error_handler_command, command);
            }
            if (null != notifyemail) {
                resource.addProperty(Modules.error_handler_notify_email, notifyemail);
            }
            if (null != notifysubject && !"".equals(notifysubject)) {
                resource.addProperty(Modules.error_handler_notify_subject, notifysubject);
            }
            if (null != notifymessagefile && !"".equals(notifymessagefile)) {
                resource.addProperty(Modules.error_handler_notify_messagefile, notifymessagefile);
            }
            if (null != report) {
                resource.addProperty(Modules.error_handler_report_message, report);
            }

        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            Element ehelem = element.addElement("error-handler");
            element.addAttribute("error-handler-type",
                                 resource.getRequiredProperty(Modules.error_handler_type).getString());
            if (resource.hasProperty(Modules.error_handler_quiet, true)) {
                ehelem.addAttribute("quiet", "true");
            }
            if (resource.hasProperty(Modules.error_handler_prompt_message)) {
                ehelem.addElement("prompt")
                    .setText(resource.getProperty(Modules.error_handler_prompt_message).getString());
            }
            if (resource.hasProperty(Modules.error_handler_command)) {
                RDFNode cmdNode = resource.getProperty(Modules.error_handler_command).getObject();
                if (null != cmdNode) {
                    Element e1 = ehelem.addElement("command");
                    if (cmdNode.isResource()) {
                        Resource ehcmd = (Resource) cmdNode.as(Resource.class);
                        if (commandsMap.containsKey(ehcmd.getURI())) {
                            e1.addAttribute("name", (String) commandsMap.get(ehcmd.getURI()));
                        } else {
                            e1.addAttribute("uri", ehcmd.getURI());
                        }
                    } else if (cmdNode.isLiteral()) {

                        e1.addAttribute("name", ((Literal) cmdNode.as(Literal.class)).getString());
                    }
                }
            }

            if (resource.hasProperty(Modules.error_handler_notify_email)
                || resource.hasProperty(Modules.error_handler_notify_subject)
                || resource.hasProperty(Modules.error_handler_notify_messagefile)) {

                Element notify = ehelem.addElement("notify");
                if (resource.hasProperty(Modules.error_handler_notify_email)) {
                    notify.addAttribute("email", resource.getProperty(Modules.error_handler_notify_email).getString());
                }
                if (resource.hasProperty(Modules.error_handler_notify_subject)) {
                    notify.addElement("subject")
                        .setText(resource.getProperty(Modules.error_handler_notify_subject).getString());
                }
                if (resource.hasProperty(Modules.error_handler_notify_messagefile)) {
                    notify.addElement("message-file")
                        .setText(resource.getProperty(Modules.error_handler_notify_messagefile).getString());
                }
            }

            if (resource.hasProperty(Modules.error_handler_report_message)) {
                ehelem.addElement("report")
                    .setText(resource.getProperty(Modules.error_handler_report_message).getString());
            }
        }
    }

    private class command implements processor, generator {

        private shellcommand shell = new shellcommand();
        private workflowcommand workflow = null;
        private dispatchcommand dispatch = null;

        public command() {
            workflow = new workflowcommand();
            dispatch = new dispatchcommand();
        }

        public command(Map commandsMap) {
            workflow = new workflowcommand(commandsMap);
            dispatch = new dispatchcommand(commandsMap);
        }

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String name = element.attributeValue("name");
            String desc = element.attributeValue("description");
            String ctype = element.attributeValue("command-type");
            if (null == name) {
                throw new TypeXMLProcessorException(
                    "name attribute required, " + reportNodeErrorLocation(element));
            }
            if (null == desc) {
                desc = "";
            }
            if (null == ctype) {
                ctype = "Command";
            }
            if (!(ctype.equals("Command") || ctype.equals("AntCommand") || ctype.equals("BsfCommand")
                    || ctype.equals("WorkflowCommand") || ctype.equals("DispatchCommand"))) {
                throw new TypeXMLProcessorException(
                    "Unexpected command-type: " + ctype + ", " + reportNodeErrorLocation(element));
            }
            String isStatic = element.attributeValue("is-static");
            String isPrivate = element.attributeValue("is-private");

            String cmdUri = commandNS + name;
            Model mod = resource.getModel();
            String cmdTypeUri = Modules.getURI() + ctype;
            Resource typeRes = mod.createResource(cmdTypeUri);
            Resource cres = mod.createResource(cmdUri, typeRes);
            resource.addProperty(Modules.commands, cres);
            cres.addProperty(RDFS.label, name);
            cres.addProperty(RDFS.comment, desc);

            if (Modules.Command.equals(typeRes)) {
                shell.process(element, cres);
            } else if (Modules.WorkflowCommand.equals(typeRes)) {
                workflow.process(element, cres);
            }else if (Modules.DispatchCommand.equals(typeRes)) {
                dispatch.process(element, cres);
            }
            if (null != isStatic && "true".equalsIgnoreCase(isStatic)) {
                cres.addProperty(Modules.is_static, "true");
            }
            if (null != isPrivate && "true".equalsIgnoreCase(isPrivate)) {
                cres.addProperty(Modules.access_level, "private");
            }

            if (null == element.element("opts") || "true".equals(element.element("opts").attributeValue("disabled"))) {
                cres.addProperty(Modules.uses_options, false);
            } else if (null != element.element("opts")) {
                cres.addProperty(Modules.uses_options, true);
            }
            Iterator optsIterator = element.selectNodes("opts/opt").iterator();
            if (optsIterator.hasNext()) {
                Seq seq = mod.createSeq();
                for (Iterator i = optsIterator; i.hasNext();) {
                    Element node = (Element) i.next();

/*

        <opt parameter="apache_home" description="apache install root"
	     required="false" property="opts.apache_home"
	     type="string" default="/usr/local/apache2" defaultproperty="some.ant.property"/>
 */
                    String oname = node.attributeValue("parameter");
                    String odesc = node.attributeValue("description");
                    String otype = node.attributeValue("type");
                    String def = node.attributeValue("default");
                    String defprop = node.attributeValue("defaultproperty");
                    if (null == oname) {
                        throw new TypeXMLProcessorException(
                            "parameter attribute is required, " + reportNodeErrorLocation(element));
                    }
                    if (null == odesc) {
                        odesc = "";
                    }
                    boolean argsbool = "string".equals(otype);

                    Resource optres = mod.createResource(Modules.CLIOption);
                    optres.addProperty(RDFS.label, oname);
                    optres.addProperty(RDFS.comment, odesc);
                    optres.addProperty(Modules.option_type, argsbool ? "string" : "boolean");
                    if (null != def && argsbool) {
                        optres.addProperty(Modules.option_default_value, def);
                    }
                    if (null != defprop && argsbool) {
                        optres.addProperty(Modules.option_default_property, defprop);
                    }
                    processBoolean(node.attribute("required"), optres, Modules.option_required);
                    seq.add(optres);
                }
                cres.addProperty(Modules.cli_options, seq);
            }
        }


        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {

            Element cmd = element.addElement("command");
            cmd.addAttribute("name", resource.getRequiredProperty(RDFS.label).getString());
            cmd.addAttribute("description", resource.getRequiredProperty(RDFS.comment).getString());
            Resource cmdtype = resource.getRequiredProperty(RDF.type).getResource();
            cmd.addAttribute("command-type", cmdtype.getLocalName());
            if (resource.hasProperty(Modules.is_static, true)) {
                cmd.addAttribute("is-static", "true");
            }
            if (resource.hasProperty(Modules.access_level, "private")) {
                cmd.addAttribute("is-private", "true");
            }

            //add cli options

            if (resource.hasProperty(Modules.cli_options)) {
                Seq seq = resource.getRequiredProperty(Modules.cli_options).getSeq();
                if (seq.size() > 0) {
                    Element opts = cmd.addElement("opts");
                    if (resource.hasProperty(Modules.uses_options, false)) {
                        opts.addAttribute("disabled", "true");
                    }
                    TreeMap optsMap = new TreeMap();
                    for (NodeIterator ni = seq.iterator(); ni.hasNext();) {
                        RDFNode node = ni.nextNode();
                        if (!node.isResource()) {
                            continue;
                        }
                        Resource cliopt = (Resource) node.as(Resource.class);
                        String optname = cliopt.getRequiredProperty(RDFS.label).getString();
                        optsMap.put(optname, cliopt);
                    }
                    for (Iterator i = optsMap.keySet().iterator(); i.hasNext();) {
                        String optname = (String) i.next();
                        Resource cliopt = (Resource) optsMap.get(optname);
                        Element opt = opts.addElement("opt");
                        /*
                       parameter="apache_base" description="apache instance dir"
        required="false" property="opts.apache_base"
        type="string" default="/usr/local/apache2"
                        */

                        opt.addAttribute("parameter", optname);
                        opt.addAttribute("description", cliopt.getRequiredProperty(RDFS.comment).getString());
                        opt.addAttribute("required",
                                         Boolean.toString(cliopt.getRequiredProperty(Modules.option_required).getBoolean()));
                        opt.addAttribute("property", "opts." + optname);
                        opt.addAttribute("type", cliopt.getRequiredProperty(Modules.option_type).getString());
                        if (cliopt.hasProperty(Modules.option_default_value)) {
                            opt.addAttribute("default",
                                             cliopt.getRequiredProperty(Modules.option_default_value).getString());
                        }
                        if (cliopt.hasProperty(Modules.option_default_property)) {
                            opt.addAttribute("defaultproperty",
                                             cliopt.getRequiredProperty(Modules.option_default_property).getString());
                        }

                    }
                }
            }

            //add cmd type specific elements
            if (Modules.Command.equals(cmdtype)) {
                shell.generate(resource, cmd);
            } else if (Modules.WorkflowCommand.equals(cmdtype)) {
                workflow.generate(resource, cmd);
            }else if (Modules.DispatchCommand.equals(cmdtype)) {
                dispatch.generate(resource, cmd);
            }

        }
    }

    private class module implements processor, generator {


        private HashMap moduleProcessing = new HashMap();

        public module() {

            moduleProcessing.put("commands/command", new command());
        }

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {

            Model model = resource.getModel();
            String name = element.attributeValue("name");
            if (null == name) {
                throw new TypeXMLProcessorException("Attribute name required for type element.");
            }

            String modUri = moduleNS + name;
            Resource modRes = model.createResource(modUri, RDFS.Class);
            modRes.addProperty(Types.order, Modules.Module);
            processDOMToRDF(element, modRes, modProps, modPropsTypes, modPropsMulti, null);

            if (null != element.selectSingleNode("command-settings/notification/email")) {
                modRes.addProperty(Modules.moduleNotifyEmail,
                                   element.selectSingleNode("command-settings/notification/email").getText());
            }


            for (Iterator i = moduleProcessing.keySet().iterator(); i.hasNext();) {
                String xpath = (String) i.next();
                Object v = moduleProcessing.get(xpath);
                processor p = null;
                if (!(v instanceof processor)) {
                    throw new RuntimeException("TypeXMLUtility is misconfigured: " + xpath
                                               + " processor object has type: " + v.getClass().toString());

                } else {
                    p = (processor) v;
                }
                for (Iterator j = element.selectNodes(xpath).iterator(); j.hasNext();) {
                    Node node = (Node) j.next();
                    p.process((Element) node, modRes);
                }
            }
        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            Element csettings = element.addElement("command-settings");
            Element notification = csettings.addElement("notification");
            notification.addAttribute("notify",
                                      Boolean.toString(resource.getRequiredProperty(Modules.moduleNotify).getBoolean()));
            if (resource.getRequiredProperty(Modules.moduleNotify).getBoolean()) {
                notification.addElement("email")
                    .setText(resource.getRequiredProperty(Modules.moduleNotifyEmail).getString());
            }

            csettings.addElement("template-directory")
                .setText(resource.getRequiredProperty(Modules.moduleXformsDir).getString());
            Element depview = csettings.addElement("dependency-view");
            String dirconstraint = resource.getRequiredProperty(Modules.module_direction_constraint).getString();
            depview.addAttribute("parents", Boolean.toString(!SharedConstants.INTERNAL.equals(dirconstraint)));
            depview.addAttribute("children", Boolean.toString(!SharedConstants.EXTERNAL.equals(dirconstraint)));
            depview.addAttribute("proximity",
                                 Integer.toString(resource.getRequiredProperty(Modules.module_proximity_constraint).getInt()));

            csettings.addElement("logger")
                .addAttribute("name", resource.getRequiredProperty(Modules.module_logger_name).getString());

            if (resource.hasProperty(Modules.commands)) {
                Element commands = element.addElement("commands");
                HashMap commandsMap = new HashMap();//maps commandUri -> commandName
                TreeMap nameMap = new TreeMap();
                for (StmtIterator si = resource.listProperties(Modules.commands); si.hasNext();) {
                    Statement stm = si.nextStatement();
                    Resource cmd = stm.getResource();
                    if (!cmd.hasProperty(RDFS.label)) {
                        continue;
                    }
                    String name = cmd.getRequiredProperty(RDFS.label).getString();
                    commandsMap.put(cmd.getURI(), name);
                    nameMap.put(name, cmd);
                }
                command command = new command(commandsMap);
                for (Iterator i = nameMap.keySet().iterator(); i.hasNext();) {
                    String name = (String) i.next();
                    Resource cmdres = (Resource) nameMap.get(name);
                    if (!(cmdres.hasProperty(RDF.type, Modules.WorkflowCommand)
                          || cmdres.hasProperty(RDF.type, Modules.DispatchCommand)
                          || cmdres.hasProperty(RDF.type, Modules.AntCommand)
                          || cmdres.hasProperty(RDF.type, Modules.BsfCommand)
                          || cmdres.hasProperty(RDF.type, Modules.Command))
                        || !cmdres.hasProperty(RDFS.label)) {
                        continue;
                    }

                    command.generate(cmdres, commands);
                }

            }
        }

    }

    private static HashMap typeProps = new HashMap();
    private static HashMap typePropsTypes = new HashMap();
    private static HashMap typePropsMulti = new HashMap();
    private static HashMap typeSubprocess = new HashMap();

    static {


        typeProps.put(RDFS.label, "@name");
        typeProps.put(RDFS.comment, "description");
        typeProps.put(RDFS.subClassOf, "supertype/typereference/@name");
        typePropsTypes.put(RDFS.subClassOf, "type-name-resource");
        typeProps.put(Protege.role, "@role");
        typeProps.put(Types.uniqueInstanceNames, "@uniqueInstances");
        typePropsTypes.put(Types.uniqueInstanceNames, "boolean");
    }

    /**
     * Attempts to find the name attribute of an enclosing element named "type"
     * @param e node
     * @return type name, or "(Unknown type-name)"
     */
    protected static String findParentTypeName(Node e) {
        Node node = e.selectSingleNode("ancestor-or-self::type/@name");
        if (null != node) {
            return node.getStringValue();
        } else {
            return "(Unknown type-name)";
        }
    }

    /**
     * Return a String describing the DOM node's location and parent type name
     * @param e the node
     * @return string describing xpath location and parent "type" element name
     */
    protected static String reportNodeErrorLocation(Node e) {
        return "at xpath " + e.getUniquePath() + " [type name: " + findParentTypeName(e) + "]";
    }

    private class type implements processor, generator {

        private TreeMap typeProcessing = new TreeMap();

        TreeMap gentypeProps = new TreeMap(new Comparator(){

            public int compare(Object object, Object object1) {
                return ((Resource) object).getURI().compareTo(((Resource) object1).getURI());
            }
        });
        HashMap gentypePropTypes = new HashMap();

        public type() {

            typeProcessing.put("constraints/allowedvalue-constraint", new allowedValue());
            typeProcessing.put("constraints/dependency-constraint", new dependencyConstraint());
            typeProcessing.put("attributes/attribute", new attribute());
            typeProcessing.put("attributes/attribute-default", new attributeDefault());

            gentypeProps.put(RDFS.label, "name");
            gentypeProps.put(Protege.role, "role");
            gentypeProps.put(Types.uniqueInstanceNames, "uniqueInstances");
            gentypeProps.put(RDFS.comment, "description");
            gentypePropTypes.put(RDFS.comment, "element");

        }

        /**
         * Validate xml element
         * @param element
         * @throws TypeXMLProcessorException
         */
        public void validateElement(Element element) throws TypeXMLProcessorException {
            String name = element.attributeValue("name");
            if (null == name) {
                throw new TypeXMLProcessorException("Attribute name required for type element. "+reportNodeErrorLocation(element));
            }
            final Node stnode = element.selectSingleNode("supertype/typereference/@name");
            if(null==stnode){
                throw new TypeXMLProcessorException("Supertype declaration required for type element: supertype/typereference/@name");
            }
            String supertype= stnode.getText();
            if(name.equals(supertype)) {
                throw new TypeXMLProcessorException(
                        "Invalid supertype: cannot be the same name as the type: " + supertype + ". "
                        + reportNodeErrorLocation(stnode));
            }

        }

        public void process(Element element, Resource resource)
            throws TypeXMLProcessorException {
            validateElement(element);
            Model model = resource.getModel();
            String name = element.attributeValue("name");
            
            logger.debug("Processing type element with name: " + name);

            String typeUri = typeNS + name;
            Resource typeRes = model.createResource(typeUri, RDFS.Class);
            processDOMToRDF(element, typeRes, typeProps, typePropsTypes, typePropsMulti, typeSubprocess);

            for (Iterator i = typeProcessing.keySet().iterator(); i.hasNext();) {
                String xpath = (String) i.next();
                Object v = typeProcessing.get(xpath);
                processor p = null;
                if (!(v instanceof processor)) {
                    throw new RuntimeException("TypeXMLUtility is misconfigured: " + xpath
                                               + " processor object has type: " + v.getClass().toString());

                } else {
                    p = (processor) v;
                }
                for (Iterator j = element.selectNodes(xpath).iterator(); j.hasNext();) {
                    Node node = (Node) j.next();
                    p.process((Element) node, typeRes);
                }
            }

        }



        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            for (Iterator i = gentypeProps.keySet().iterator(); i.hasNext();) {
                Property property = (Property) i.next();
                String nodename = (String) gentypeProps.get(property);
                String type = (String) gentypePropTypes.get(property);
                if ("element".equals(type)) {
                    addElement(element, nodename, resource, property);
                } else {
                    addAttribute(element, nodename, resource, property);
                }
            }
            Resource supertype = resource.getRequiredProperty(RDFS.subClassOf).getResource();
            element.addElement("supertype").addElement("typereference").addAttribute("name", supertype.getLocalName());
            if (resource.hasProperty(KM.attribute) || resource.hasProperty(KM.attribute_default)) {
                Element attrs = element.addElement("attributes");
                attribute attribute = new attribute();
                TreeMap attrsMap = new TreeMap();
                for (StmtIterator ni = resource.listProperties(KM.attribute); ni.hasNext();) {
                    Statement stm = ni.nextStatement();
                    Resource attres = stm.getResource();
                    if (!attres.hasProperty(RDF.type, KM.Attribute)
                        || !attres.hasProperty(RDFS.label)
                        || !attres.hasProperty(KM.attribute_property)) {
                        logger.warn("attribute resource is missing required properties: " + resource);
                        continue;
                    }
                    attrsMap.put(attres.getRequiredProperty(RDFS.label).getString(), attres);
                }
                for (Iterator i = attrsMap.keySet().iterator(); i.hasNext();) {
                    String name = (String) i.next();
                    Resource attres = (Resource) attrsMap.get(name);
                    attribute.generate(attres, attrs);
                }

                attributeDefault attributeDefault = new attributeDefault();
                TreeMap adefsmap = new TreeMap();
                for (StmtIterator ni = resource.listProperties(KM.attribute_default); ni.hasNext();) {
                    Statement stm = ni.nextStatement();
                    Resource attres = stm.getResource();
                    if (!attres.hasProperty(RDF.type, KM.AttributeDefault)
                        || !attres.hasProperty(RDFS.label)
                        || !attres.hasProperty(KM.attribute_default_value)) {
                        logger.warn("attribute_default resource is missing required properties: " + resource);
                        continue;
                    }
                    adefsmap.put(attres.getRequiredProperty(RDFS.label).getString(), attres);
                }
                for (Iterator i = adefsmap.keySet().iterator(); i.hasNext();) {
                    String name = (String) i.next();
                    Resource attres = (Resource) adefsmap.get(name);

                    attributeDefault.generate(attres, attrs);
                }
            }
            if (resource.hasProperty(Types.propertyOverride)) {
                Element constraints = element.addElement("constraints");
                Resource resOver=null;
                Resource refOver=null;
                //sort allowed-value properties by property name
                TreeMap treeMap = new TreeMap();
                for (StmtIterator si = resource.listProperties(Types.propertyOverride); si.hasNext();) {
                    Statement stm = si.nextStatement();
                    Resource over = stm.getResource();
                    if (!over.hasProperty(RDF.type, Protege.OverridingProperty)
                        || !over.hasProperty(Protege.overriddenProperty)) {
                        logger.warn("propertyOverride resource is missing required properties: " + over);
                        continue;
                    }
                    Resource overProp = over.getRequiredProperty(Protege.overriddenProperty).getResource();
                    if (Types.resources.equals(overProp)) {
                        resOver = over;
                    } else if (Types.referrers.equals(overProp)) {
                        refOver = over;
                    } else {
                        if (over.hasProperty(Protege.allowedValues)) {
                            if(over.hasProperty(Protege.overriddenProperty)){

                                Resource prop = over.getRequiredProperty(Protege.overriddenProperty).getResource();
                                String local = prop.getLocalName();
                                treeMap.put(local, over);
                            }
                        }
                    }
                }
                dependencyConstraint dependencyConstraint = new dependencyConstraint();
                if(null!=resOver){
                    dependencyConstraint.generate(resOver, constraints);
                }
                if(null!=refOver){
                    dependencyConstraint.generate(refOver, constraints);
                }
                allowedValue allowedValue = new allowedValue();
                for (Iterator i = treeMap.keySet().iterator(); i.hasNext();) {
                    String name = (String) i.next();
                    Resource over = (Resource) treeMap.get(name);
                    allowedValue.generate(over, constraints);

                }

            }

        }

    }


    private class shellcommand implements generator, processor {

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            element.addAttribute("daemonized",
                                 Boolean.toString(resource.getRequiredProperty(Modules.daemonize_execution).getBoolean()));
            element.addElement("execution-string")
                .setText(resource.getRequiredProperty(Types.executionString).getString());
            element.addElement("argument-string")
                .setText(resource.getRequiredProperty(Types.argumentString).getString());
        }

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            if (null == element.element("execution-string")) {
                throw new TypeXMLProcessorException(
                    "child element execution-string is required, "+ reportNodeErrorLocation(element));
            }
            if (null == element.element("argument-string")) {
                throw new TypeXMLProcessorException(
                    "child element argument-string is required, " + reportNodeErrorLocation(element));
            }
            String exec = element.element("execution-string").getText();
            String args = element.element("argument-string").getText();
            processBoolean(element.attribute("daemonized"), resource, Modules.daemonize_execution);
            resource.addProperty(Types.executionString, exec);
            resource.addProperty(Types.argumentString, args);
        }
    }

    private class workflowcommand implements processor, generator {
        Map commandsMap;
        errorhandler ehp;
        successhandler shp;

        public workflowcommand() {
            ehp = new errorhandler();
            shp = new successhandler();
        }

        public workflowcommand(Map commandsMap) {
            this.commandsMap = commandsMap;
            ehp = new errorhandler(commandsMap);
            shp = new successhandler(commandsMap);
        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            ehp.generate(resource, element);

            shp.generate(resource, element);

            Element workflow = element.addElement("workflow");
            if (resource.hasProperty(Modules.thread_count)) {
                workflow.addAttribute("threadcount",
                                      Integer.toString(resource.getProperty(Modules.thread_count).getInt()));
            }
            if (resource.hasProperty(Modules.workflow_commands)) {
                Seq seq = resource.getProperty(Modules.workflow_commands).getSeq();
                for (NodeIterator ni = seq.iterator(); ni.hasNext();) {
                    RDFNode node = ni.nextNode();
                    Element e1 = workflow.addElement("command");
                    if (node.isResource()) {
                        Resource ehcmd = (Resource) node.as(Resource.class);
                        if (commandsMap.containsKey(ehcmd.getURI())) {
                            e1.addAttribute("name", (String) commandsMap.get(ehcmd.getURI()));
                        } else {
                            e1.addAttribute("uri", ehcmd.getURI());
                        }
                    } else if (node.isLiteral()) {

                        e1.addAttribute("name", ((Literal) node.as(Literal.class)).getString());
                    } else {
                        logger.warn("Unnode wfcommand node type: " + node);
                    }
                }
            }
        }

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String etype = element.attributeValue("error-handler-type");
            if (null != etype) {
                if (ICommandEnt.ERROR_HANDLER_HANDLER.equals(etype.toUpperCase())
                    || ICommandEnt.ERROR_HANDLER_FAIL.equals(etype.toUpperCase())
                    || ICommandEnt.ERROR_HANDLER_IGNORE.equals(etype.toUpperCase())) {
                    resource.addProperty(Modules.error_handler_type, etype.toUpperCase());

                    if (null != element.selectSingleNode("error-handler")) {
                        new errorhandler().process((Element) element.selectSingleNode(
                            "error-handler"), resource);
                    }


                } else {
                    throw new TypeXMLProcessorException(
                        "error-handler-type attribute must be either ignore, handler, or fail. "
                        + reportNodeErrorLocation(element));
                }
            }
            if (null != element.selectSingleNode("success-handler")) {
                new successhandler().process((Element) element.selectSingleNode("success-handler"), resource);
            }

            if (null == element.element("workflow")) {
                throw new TypeXMLProcessorException("workflow element required, " + reportNodeErrorLocation(element));
            }
            String tcount = element.element("workflow").attributeValue("threadcount");
            resource.addProperty(Modules.thread_count, new Integer(null == tcount ? "1" : tcount));

            Seq wfseq = resource.getModel().createSeq();
            for (Iterator i = element.selectNodes("workflow/command").iterator(); i.hasNext();) {
                Element element1 = (Element) i.next();
                if (null != element1.attributeValue("name")) {
                    wfseq.add(element1.attributeValue("name"));
                } else if (null != element1.attributeValue("uri")) {
                    wfseq.add(ResourceFactory.createResource(element1.attributeValue("uri")));
                } else {
                    throw new TypeXMLProcessorException("attribute name or uri required for command element in workflow");
                }
            }
            resource.addProperty(Modules.workflow_commands, wfseq);
        }
    }
    private class dispatchcommand implements processor, generator {
        Map commandsMap;
        errorhandler ehp;
        successhandler shp;

        public dispatchcommand() {
            ehp = new errorhandler();
            shp = new successhandler();
        }

        public dispatchcommand(Map commandsMap) {
            this.commandsMap = commandsMap;
            ehp = new errorhandler(commandsMap);
            shp = new successhandler(commandsMap);
        }

        public void generate(Resource resource, Element element) throws TypeXMLGeneratorException {
            final String propPrefix = "${opts.";
            ehp.generate(resource, element);

            shp.generate(resource, element);

            Element dispatchcmdelement = element.addElement("dispatch-command");
            int loc = element.indexOf(dispatchcmdelement);
            String tcount=null;
            if (resource.hasProperty(Modules.thread_count)) {
                final int i = resource.getProperty(Modules.thread_count).getInt();
                if(i>0){
                    tcount = Integer.toString(i);
                }else {
                    tcount = "1";
                }
            }
            if(resource.hasProperty(Modules.dispatch_thread_count_attribute)) {
                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("threadCount", resource.getProperty(
                        Modules.dispatch_thread_count_attribute).getString(), tcount);
                element.content().add(loc, pd);
                dispatchcmdelement.addAttribute("threadcount", propPrefix+"threadCount}");
            }else {
                dispatchcmdelement.addAttribute("threadcount", tcount);
            }
            String reqmatch=null;
            if(resource.hasProperty(Modules.dispatch_require_match)) {
                reqmatch = Boolean.toString(resource.getProperty(Modules.dispatch_require_match).getBoolean());
            }else {
                reqmatch = "true";
            }
            if(resource.hasProperty(Modules.dispatch_require_match_attribute)) {

                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("requireMatch", resource.getProperty(
                        Modules.dispatch_require_match_attribute).getString(), reqmatch);
                element.content().add(loc, pd);
                dispatchcmdelement.addAttribute("requirematch", propPrefix+"requireMatch}");
            }else {
                dispatchcmdelement.addAttribute("requirematch", reqmatch);
            }

            String dstrat =null;
            if (resource.hasProperty(Modules.dispatch_strategy)) {
                dstrat = resource.getProperty(Modules.dispatch_strategy).getString();
            }
            if(resource.hasProperty(Modules.dispatch_strategy_attribute)){

                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("strategy", resource.getProperty(
                        Modules.dispatch_strategy_attribute).getString(), dstrat);
                element.content().add(loc, pd);
                dispatchcmdelement.addAttribute("strategy", propPrefix+"strategy}");
            }else if(null!=dstrat){
                dispatchcmdelement.addAttribute("strategy", dstrat);
            }else {
                throw new TypeXMLGeneratorException(
                        "dispatch_strategy property or dispatch_strategy_attribute are required");
            }
            Element cmdelement = dispatchcmdelement.addElement("command");
            cmdelement.addAttribute("name", resource.getProperty(Modules.dispatch_command).getString());

            String dopts = null;
            if (resource.hasProperty(Modules.dispatch_options)) {
                dopts = resource.getProperty(Modules.dispatch_options).getString();
            }
            if (resource.hasProperty(Modules.dispatch_options_attribute)) {

                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("options", resource.getProperty(
                        Modules.dispatch_options_attribute).getString(), dopts);
                element.content().add(loc, pd);
                Element argelement = dispatchcmdelement.addElement("arg");
                argelement.addAttribute("line", propPrefix+"options}");
            } else {
                Element argelement = dispatchcmdelement.addElement("arg");
                argelement.addAttribute("line", null != dopts ? dopts : "");
            }


            Element ctxelement = dispatchcmdelement.addElement("contexts");
            final String targetType = resource.getProperty(Modules.dispatch_target_type).getString();
            Element selelem;
            if ("deployments".equals(targetType)) {
                /*
                    <select-deployments sortkey="type" sortorder="${opts.sortorder}">
                       <include type="${opts.resourcetype}" name="${opts.resourcename}"/>
                   </select-deployments>
                 */
                final Element seldeps = ctxelement.addElement("select-deployments");
                selelem=seldeps;
            }else if("dependencies".equals(targetType)){
                /*
                    <select-dependencies sortkey="startup-rank" sortorder="${opts.sortorder}" relationtype="${opts.resourceorder}"
                         source="context | file " file="aFile">
                       <include type="${opts.resourcetype}" name="${opts.resourcename}"/>
                   </select-dependencies>
                 */
                final Element seldepends = ctxelement.addElement("select-dependencies");
                selelem=seldepends;
            }else if("object".equals(targetType)){
                /*
                    <select-objects sortkey="type" sortorder="${opts.sortorder}" project="${context.project}">
                       <include type="${opts.resourcetype}" name="${opts.resourcename}"/>
                   </select-objects>
                 */
                final Element selobjs = ctxelement.addElement("select-objects");
                selobjs.addAttribute("project", "${context.project}");
                selelem = selobjs;
            }else {
                throw new TypeXMLGeneratorException(
                    "unknown dispatch target type: " + targetType + " for command: " + resource);
            }


            String sortkey = null;
            if (resource.hasProperty(Modules.dispatch_sortkey)) {
                sortkey = resource.getProperty(Modules.dispatch_sortkey).getString();
            }
            if (resource.hasProperty(Modules.dispatch_sortkey_attribute)) {

                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("sortKey", resource.getProperty(
                        Modules.dispatch_sortkey_attribute).getString(), sortkey);
                element.content().add(loc, pd);
                selelem.addAttribute("sortkey", propPrefix+"sortKey}");
            } else if (null != sortkey) {
                selelem.addAttribute("sortkey", sortkey);
            } else {
                throw new TypeXMLGeneratorException(
                        "dispatch_sortkey or dispatch_sortkey_attribute property is required");
            }
            String sortorder = null;
            if (resource.hasProperty(Modules.dispatch_sortorder)) {
                sortorder = resource.getProperty(Modules.dispatch_sortorder).getString();
            }
            if (resource.hasProperty(Modules.dispatch_sortorder_attribute)) {

                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("sortOrder", resource.getProperty(
                        Modules.dispatch_sortorder_attribute).getString(), sortorder);
                element.content().add(loc, pd);
                selelem.addAttribute("sortorder", propPrefix+"sortOrder}");
            } else if (null != sortorder) {
                selelem.addAttribute("sortorder", sortorder);
            } else {
                throw new TypeXMLGeneratorException(
                        "dispatch_sortorder or dispatch_sortorder_attribute property is required");
            }
            final Element incelem = selelem.addElement("include");
            String resname = null;
            if (resource.hasProperty(Modules.dispatch_resource_name)) {
                resname = resource.getProperty(Modules.dispatch_resource_name).getString();
            }
            if (resource.hasProperty(Modules.dispatch_resource_name_attribute)) {

                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("resourceName", resource.getProperty(
                        Modules.dispatch_resource_name_attribute).getString(), resname);
                element.content().add(loc, pd);
                incelem.addAttribute("name", propPrefix+"resourceName}");
            } else if (null != resname) {
                incelem.addAttribute("name", resname);
            } else {
                throw new TypeXMLGeneratorException(
                        "dispatch_resource_name or dispatch_resource_name_attribute property is required");
            }
            String restype = null;
            if (resource.hasProperty(Modules.dispatch_resource_type)) {
                restype = resource.getProperty(Modules.dispatch_resource_type).getString();
            }
            if (resource.hasProperty(Modules.dispatch_resource_type_attribute)) {

                Element pd = TypeXMLHandlerGenerator.createPropertyDefault("resourceType", resource.getProperty(
                        Modules.dispatch_resource_type_attribute).getString(), restype);
                element.content().add(loc, pd);
                incelem.addAttribute("type", propPrefix+"resourceType}");
            } else if (null != restype) {
                incelem.addAttribute("type", restype);
            } else {
                throw new TypeXMLGeneratorException(
                        "dispatch_resource_type or dispatch_resource_type_attribute property is required");
            }
            
            if("dependencies".equals(targetType)){
                selelem.addAttribute("source", "context");
                String resorder = null;
                if (resource.hasProperty(Modules.dispatch_resource_order)) {
                    resorder = resource.getProperty(Modules.dispatch_resource_order).getString();
                }
                if (resource.hasProperty(Modules.dispatch_resource_order_attribute)) {

                    Element pd = TypeXMLHandlerGenerator.createPropertyDefault("resourceBaseType", resource.getProperty(
                            Modules.dispatch_resource_order_attribute).getString(), resorder);
                    element.content().add(loc, pd);
                    selelem.addAttribute("relationtype", propPrefix+"resourceBaseType}");
                } else if (null != resorder) {
                    selelem.addAttribute("relationtype", resorder);
                } else {
                    throw new TypeXMLGeneratorException(
                            "dispatch_resource_order or dispatch_resource_order_attribute property is required");
                }
            }

        }

        public void process(Element element, Resource resource) throws TypeXMLProcessorException {
            String etype = element.attributeValue("error-handler-type");
            if (null != etype) {
                if (ICommandEnt.ERROR_HANDLER_HANDLER.equals(etype.toUpperCase())
                    || ICommandEnt.ERROR_HANDLER_FAIL.equals(etype.toUpperCase())
                    || ICommandEnt.ERROR_HANDLER_IGNORE.equals(etype.toUpperCase())) {
                    resource.addProperty(Modules.error_handler_type, etype.toUpperCase());

                    if (null != element.selectSingleNode("error-handler")) {
                        new errorhandler().process((Element) element.selectSingleNode(
                            "error-handler"), resource);
                    }


                } else {
                    throw new TypeXMLProcessorException(
                        "error-handler-type attribute must be either ignore, handler, or fail. "
                        + reportNodeErrorLocation(element));
                }
            }
            if (null != element.selectSingleNode("success-handler")) {
                new successhandler().process((Element) element.selectSingleNode("success-handler"), resource);
            }

            final Element dcelem = element.element("dispatch-command");
            if (null == dcelem) {
                throw new TypeXMLProcessorException("dispatch-command element required, " + reportNodeErrorLocation(element));
            }
            //use the TypeXMLHandlerGenerator.Command to parse the element, providing mechanisms for loading the
            //appropriate default values/attribute-names using default-property elements, for all of the
            //dispatch-command properties.
            TypeXMLHandlerGenerator.Command cmd = new TypeXMLHandlerGenerator.Command(element);

            resource.addProperty(Modules.thread_count, new Integer(cmd.getThreadCount()>0 ? cmd.getThreadCount() : 1));
            if(null!=cmd.getThreadCountAttribute()) {
                resource.addProperty(Modules.dispatch_thread_count_attribute, cmd.getThreadCountAttribute());
            }

            resource.addProperty(Modules.dispatch_require_match, Boolean.valueOf(cmd.isRequireMatch()));
            if (null != cmd.getRequireMatchAttribute()) {
                resource.addProperty(Modules.dispatch_require_match_attribute, cmd.getRequireMatchAttribute());
            }
            if(null!= cmd.getDispatchStrategy()){
                if(!cmd.hasDispatchStrategyProperty() && !"localdispatch".equals(cmd.getDispatchStrategy()) && !"nodedispatch".equals(cmd.getDispatchStrategy())){
                    throw new TypeXMLProcessorException("strategy must be either \"localdispatch\" or \"nodedispatch\", " + reportNodeErrorLocation(
                            element));
                }
                resource.addProperty(Modules.dispatch_strategy, cmd.getDispatchStrategy());
            }
            if(null!=cmd.getDispatchStrategyAttribute()){
                resource.addProperty(Modules.dispatch_strategy_attribute, cmd.getDispatchStrategyAttribute());
            }
            if(null== cmd.getDispatchStrategy() && null==cmd.getDispatchStrategyAttribute()) {
                throw new TypeXMLProcessorException("strategy must be specified");
            }

            //command name
            if (null == cmd.getDispatchCommand() || "".equals(cmd.getDispatchCommand())) {
                throw new TypeXMLProcessorException("command element required, " + reportNodeErrorLocation(dcelem));
            }

            resource.addProperty(Modules.dispatch_command, cmd.getDispatchCommand());

            //options
            if (null != cmd.getDispatchOptions()) {
                resource.addProperty(Modules.dispatch_options, cmd.getDispatchOptions());
            }
            if (null != cmd.getDispatchOptionsAttribute()) {
                resource.addProperty(Modules.dispatch_options_attribute, cmd.getDispatchOptionsAttribute());
            }
            if (null == cmd.getDispatchOptions() && null == cmd.getDispatchOptionsAttribute()) {
                throw new TypeXMLProcessorException("arg element must be specified");
            }

            //validate xml for select element
            final Element ctxs = dcelem.element("contexts");
            if (null == ctxs) {
                throw new TypeXMLProcessorException("contexts element required, " + reportNodeErrorLocation(dcelem));
            }
            final Element deplelem = ctxs.element("select-deployments");
            final Element depenelem = ctxs.element("select-dependencies");
            final Element objselem = ctxs.element("select-objects");
            int i = (null == deplelem ? 0 : 1) + (null == depenelem ? 0 : 1) + (null == objselem ? 0 : 1);
            if(1 != i) {
                throw new TypeXMLProcessorException(
                    "contexts element must contain exactly one of: select-deployments, select-dependencies, or select-objects, "
                    + reportNodeErrorLocation(ctxs));
            }

            Element selelem=null;
            if(null!=deplelem) {
                selelem = deplelem;
                resource.addProperty(Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPLOYMENTS);
            }else if(null!=depenelem) {
                selelem = depenelem;
                resource.addProperty(Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_DEPENDENCIES);
                final String resorder = depenelem.attributeValue("relationtype");
                if (null == resorder) {
                    throw new TypeXMLProcessorException(
                        "relationtype attribute required, " + reportNodeErrorLocation(depenelem));
                }
            }else if(null!=objselem) {
                resource.addProperty(Modules.dispatch_target_type, IDispatchCommandCore.DISPATCH_OBJECT);
                selelem = objselem;
            }

            //sortkey and sortorder
            if(null!=cmd.getSortKey()){
                resource.addProperty(Modules.dispatch_sortkey, cmd.getSortKey());
            }
            if(null!=cmd.getSortKeyAttribute()){
                resource.addProperty(Modules.dispatch_sortkey_attribute, cmd.getSortKeyAttribute());
            }
            if ((null == cmd.getSortKey() || "".equals(cmd.getSortKey())) && (null == cmd.getSortKeyAttribute() || ""
                    .equals(cmd.getSortKeyAttribute()))) {
                throw new TypeXMLProcessorException("sortkey attribute required: " + reportNodeErrorLocation(selelem));
            }

            if (null != cmd.getSortOrder()) {
                resource.addProperty(Modules.dispatch_sortorder, cmd.getSortOrder());
            }
            if (null != cmd.getSortOrderAttribute()) {
                resource.addProperty(Modules.dispatch_sortorder_attribute, cmd.getSortOrderAttribute());
            }
            if(null!=cmd.getSortOrder() && !cmd.hasSortorderProperty() && !"ascending".equals(cmd.getSortOrder())
                                            && !"descending".equals(cmd.getSortOrder())){
                throw new TypeXMLProcessorException("sortorder attribute must be a property reference or 'ascending' or 'descending': " + reportNodeErrorLocation(
                        selelem));
            }
            if (null == cmd.getSortOrder() && (null == cmd.getSortOrderAttribute() || "".equals(cmd.getSortOrderAttribute()))) {
                throw new TypeXMLProcessorException("sortorder attribute required: " + reportNodeErrorLocation(
                        selelem));
            }

            //validate xml for include element
            final Element inclelem = selelem.element("include");
            if (null == inclelem) {
                throw new TypeXMLProcessorException("include element required, " + reportNodeErrorLocation(selelem));
            }
            final String restype = inclelem.attributeValue("type");
            final String resname = inclelem.attributeValue("name");
            if (null == restype || "".equals(restype)) {
                throw new TypeXMLProcessorException("type attribute required, " + reportNodeErrorLocation(inclelem));
            }
            if (null == resname|| "".equals(resname)) {
                throw new TypeXMLProcessorException("name attribute required, " + reportNodeErrorLocation(inclelem));
            }

            //add resource properties: name,type,orders
            if (null != cmd.getResourceName()) {
                resource.addProperty(Modules.dispatch_resource_name, cmd.getResourceName());
            }
            if (null != cmd.getResourceNameAttribute()) {
                resource.addProperty(Modules.dispatch_resource_name_attribute, cmd.getResourceNameAttribute());
            }
            if (null == cmd.getResourceName() && null == cmd.getResourceNameAttribute()) {
                throw new TypeXMLProcessorException("name attribute required, " + reportNodeErrorLocation(inclelem));
            }
            if (null != cmd.getResourceType()) {
                resource.addProperty(Modules.dispatch_resource_type, cmd.getResourceType());
            }
            if (null != cmd.getResourceTypeAttribute()) {
                resource.addProperty(Modules.dispatch_resource_type_attribute, cmd.getResourceTypeAttribute());
            }
            if (null == cmd.getResourceType() && null == cmd.getResourceTypeAttribute()) {
                throw new TypeXMLProcessorException("type attribute required, " + reportNodeErrorLocation(inclelem));
            }
            if("dependencies".equals(cmd.getDispatchTargetType())){
                if (null != cmd.getResourceOrder()) {
                    resource.addProperty(Modules.dispatch_resource_order, cmd.getResourceOrder());
                }
                if (null != cmd.getResourceOrderAttribute()) {
                    resource.addProperty(Modules.dispatch_resource_order_attribute, cmd.getResourceOrderAttribute());
                }
                if ((null == cmd.getResourceOrder() || "".equals(cmd.getResourceOrder()))
                    && (null == cmd.getResourceOrderAttribute() || "".equals(cmd.getResourceOrderAttribute()))) {
                    throw new TypeXMLProcessorException("relationtype attribute required, " + reportNodeErrorLocation(selelem));
                }
            }


        }
    }

    ///////////////////////

    private void readType(Element element, Model typemodel, Model modulemodel)
        throws TypeXMLProcessorException {

        new type().process(element, typemodel.createResource());
        String order = element.attributeValue("order");
        if(!("Setting".equals(order)||"Assembly".equals(order)|| "Resource".equals(order))){
            new module().process(element, modulemodel.createResource());
        }
    }

    private Element writeType(Resource typeres, Element element) throws TypeXMLGeneratorException {
        Element element1 = element.addElement("type");
        new type().generate(typeres, element1);
        return element1;
    }

    private void writeModule(Resource modres, Element element) throws TypeXMLGeneratorException {
        new module().generate(modres, element);
    }

    private void addAttribute(Element element, String attrName, Resource res, Property prop) {
        addAttribute(element, attrName, res, prop, false);
    }

    private void addAttribute(Element element, String attrName, Resource res, Property prop, boolean skipIfMissing) {
        if (skipIfMissing && !res.hasProperty(prop)) {
            return;
        }
        element.addAttribute(attrName, res.getRequiredProperty(prop).getString());
    }

    private Element addElement(Element element, String elemName, Resource res, Property prop) {
        return addElement(element, elemName, res, prop, false);
    }

    private Element addElement(Element element, String elemName, Resource res, Property prop, boolean skipIfMissing) {
        if (skipIfMissing && !res.hasProperty(prop)) {
            return null;
        }
        Element element1 = element.addElement(elemName);
        element1.setText(res.getRequiredProperty(prop).getString());
        return element1;
    }

    private void processDOMToRDF(Element element,
                                 Resource resource,
                                 Map props,
                                 Map types,
                                 Map multi,
                                 Map subs)

        throws TypeXMLProcessorException {
        for (Iterator i = props.keySet().iterator(); i.hasNext();) {
            Property prop = (Property) i.next();
            String xpath = (String) props.get(prop);
            String type = (String) types.get(prop);
            ArrayList nodes = new ArrayList();
            if ("true".equals(multi.get(prop))) {
                List list = element.selectNodes(xpath);
                if (null == list || 0 == list.size()) {
                    throw new TypeXMLProcessorException(
                        "Could not find xpath: " + xpath + ", " + reportNodeErrorLocation(element));
                }
                nodes.addAll(list);
            } else {
                Node node = element.selectSingleNode(xpath);
                if (null == node) {
                    throw new TypeXMLProcessorException(
                        "Could not find xpath: " + xpath + ", " + reportNodeErrorLocation(element));
                }
                nodes.add(node);
            }

            for (Iterator j = element.selectNodes(xpath).iterator(); j.hasNext();) {
                Node node = (Node) j.next();
                processXPathResult(type, node, resource, prop, subs);

            }

        }
    }

    private void processBoolean(Node node, Resource resource, Property prop)
        throws TypeXMLProcessorException {
        processXPathResult("boolean", node, resource, prop, null);
    }

    private void processXPathResult(String type, Node node, Resource resource, Property prop, Map subs)
        throws TypeXMLProcessorException {
        Object value = null;
        if ("boolean".equals(type)) {
            value = null != node ? Boolean.valueOf(node.getText()) : Boolean.FALSE;
        } else if ("type-name-resource".equals(type)) {
            String tname = node.getText();
            value = ResourceFactory.createResource(typeNS + tname);
        } else if ("module-name-resource".equals(type)) {
            String tname = node.getText();
            value = ResourceFactory.createResource(moduleNS + tname);
        } else if ("module-dependency-view-direction".equals(type)) {
            Element dpelem = (Element) node;
            String childstr = dpelem.attributeValue("children");
            boolean child = "true".equals(childstr);
            String parentstr = dpelem.attributeValue("parents");
            boolean parents = "true".equals(parentstr);
            if (!child && !parents) {
                throw new TypeXMLProcessorException("dependency-view must have children or parents equal to \"true\"");
            }
            value = child && parents ? SharedConstants.BIDIRECTIONAL
                    : child ? SharedConstants.INTERNAL : SharedConstants.EXTERNAL;
        } else if ("subprocess".equals(type)) {
            if (null != subs && null != subs.get(node.getPath())) {

                Map submap = (Map) subs.get(node.getPath());
                Map props = (Map) submap.get("props");
                Map types = (Map) submap.get("types");
                Map multi = (Map) submap.get("multi");
                Map subsubs = (Map) submap.get("subs");
                processDOMToRDF((Element) node, resource, props, types, multi, subsubs);
            } else {
                throw new TypeXMLProcessorException(
                    "Could not process element, no subs found: " + reportNodeErrorLocation(node));
            }
        } else {
            value = node.getText();
        }
        logger.debug("adding property to resource: " + resource + ": " + prop + " = " + value);
        if (null != value) {
            resource.addProperty(prop, value);
        }
    }
}
