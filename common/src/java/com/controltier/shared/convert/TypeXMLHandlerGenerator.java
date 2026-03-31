/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* TypeXMLGenerator.java
* 
* User: greg
* Created: Feb 4, 2008 3:37:03 PM
* $Id$
*/
package com.controltier.shared.convert;

import com.controltier.shared.SharedConstants;
import com.controltier.shared.core.ICLIOptionCore;
import com.controltier.shared.core.ICommandCore;
import com.controltier.shared.core.IDispatchCommandCore;
import com.controltier.shared.core.IModuleCore;
import com.networkgps.itnav.colony.wrap.ICommandEnt;
import org.apache.log4j.Logger;
import org.apache.tools.ant.types.FilterSet;
import org.apache.tools.ant.types.FilterSetCollection;
import org.dom4j.*;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;
import org.opendepo.services.mbuilder.vocabulary.Modules;
import org.opendepo.utils.Streams;
import org.opendepo.utils.XmlEncoder;

import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * TypeXMLHandlerGenerator generates Ant command handlers based on the embedded implementation in type.xml files.  If a
 * handler file exists, it is updated to contain the proper implementation and commandline options.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class TypeXMLHandlerGenerator {
    public static final String TEMPLATES_BASE = "com/controltier/shared/convert/";
    public static final String TEMPLATES_SUFFIX = ".template.xml";
    private File cmdsDirectory;
    public static final Logger logger = Logger.getLogger(TypeXMLHandlerGenerator.class.getName());

    /**
     * Constructor.
     *
     * @param cmdsDirectory The directory to contain the generated handlers.
     */
    public TypeXMLHandlerGenerator(final File cmdsDirectory) {
        super();
        this.cmdsDirectory = cmdsDirectory;
    }


    /**
     * Utility method to generate Ant handler files for Ant commands in the input document that contain ant
     * implementations:
     * <pre>
     * &lt;command ... type="AntCommand" &gt;
     *     ...
     *     &lt;implementation&gt;
     *        &lt;-- Ant Code Here --&gt;
     *     &lt;/implementation&gt;
     * &lt;/commands&gt;
     * <p/>
     * It will also update the CLI options definitions for any existing handler files
     * </pre>
     *
     * @param input         input XML document
     * @param cmdsDirectory Directory to contain the handler files.
     *
     * @throws TypeXMLProcessorException if an error occurs
     */
    public static void generateHandlers(final Document input, final File cmdsDirectory)
        throws TypeXMLHandlerGeneratorException {
        new TypeXMLHandlerGenerator(cmdsDirectory).generateHandlers(input);
    }


    /**
     * Generate handler content for type.xml document
     *
     * @param input type.xml document
     *
     * @throws TypeXMLProcessorException if there is a problem.
     */
    public void generateHandlers(final Document input) throws TypeXMLHandlerGeneratorException {


        if (input.getRootElement().getName().equals("type")) {
            readType(input.getRootElement());
        } else if (input.getRootElement().getName().equals("types")) {

            for (Iterator i = input.getRootElement().elements("type").iterator(); i.hasNext();) {
                final Element elem = (Element) i.next();
                if (readType(elem)) {
                    break;
                }
            }
        }
    }

    private boolean readType(final Element element)
        throws TypeXMLHandlerGeneratorException {

        final String order = element.attributeValue("order");
        if (!("Setting".equals(order) || "Assembly".equals(order) || "Resource".equals(order))) {

            new moduleGen().generate(element);
            return true;
        }
        return false;
    }

    /**
     * generator interface for processing elements of a document
     */
    private interface hndlrGenerator {
        /**
         * process the XML element and perform any generation or subsequent processing necessary
         *
         * @param element process the element
         *
         * @throws TypeXMLProcessorException if there is a problem
         */
        public void generate(Element element) throws TypeXMLHandlerGeneratorException;
    }

    private class moduleGen implements hndlrGenerator {

        commandGen cmdgenerator = new commandGen();

        public moduleGen() {

        }

        public void generate(final Element element) throws TypeXMLHandlerGeneratorException {
            Module mod = new Module(element);
            final String name = mod.getName();
            if (null == name) {
                throw new TypeXMLHandlerGeneratorException("Attribute name required for type element.");
            }

            final String typeNs = element.getNamespaceForPrefix("type").getURI();
            final String modNs = element.getNamespaceForPrefix("module").getURI();


            final propertiesGen propsGen = new propertiesGen(typeNs, modNs);
            propsGen.addModuleInfo(mod, mod.getSupertype());
            propsGen.addTypeInfo(element.attributeValue("role"), Boolean.getBoolean(element.attributeValue(
                    "uniqueInstances")));
            for (Iterator j = element.selectNodes("commands/command").iterator(); j.hasNext() ;) {
                final Node node = (Node) j.next();
                cmdgenerator.generate((Element) node, element, propsGen,mod);
            }

            for (Iterator j = element.selectNodes("attributes/attribute-default").iterator(); j.hasNext() ;) {
                final Node node = (Node) j.next();
                propsGen.addAttributeDefault(((Element) node).attributeValue("name"), ((Element) node).attributeValue(
                        "value"));
            }
            for (Iterator j = element.selectNodes("attributes/attribute").iterator(); j.hasNext() ;) {
                final Node node = (Node) j.next();
                propsGen.addPropertyAttribute(((Element) node).attributeValue("name"), ((Element) node).attributeValue(
                        "type-property"));
            }

            propsGen.generate(cmdsDirectory.getParentFile());
        }

    }

    public static class propertiesGen {
        final List cmds;
        private final Properties moduleProperties;
        private final Properties commandProperties;
        private final Properties typeProperties;

        public propertiesGen(final String typeNs, final String modNs) {
            this(typeNs, modNs, null, null, null);
        }
        public propertiesGen(final String typeNs, final String modNs, final Properties modProps, final Properties cmdProps, final Properties typeProps){
            if(null==modProps) {
                this.moduleProperties = new Properties();
            }else {
                this.moduleProperties = modProps;
            }
            if(null==cmdProps){
                this.commandProperties = new Properties();
            }else{
                this.commandProperties =cmdProps;
            }
            if(null==typeProps) {
                this.typeProperties = new Properties();
            }else{
                this.typeProperties =typeProps;
            }

            this.moduleProperties.setProperty("module.mapref-uri", modNs);
            this.typeProperties.setProperty("type.mapref-uri", typeNs);
            this.cmds = new ArrayList();
        }

        /**
         * Add type properties
         * @param role role value: abstract/concrete
         * @param unique true if instance names are unique
         */
        public void addTypeInfo(String role, boolean unique) {
            typeProperties.setProperty("type.role", role);
            typeProperties.setProperty("type.unique-instance-names", Boolean.toString(unique));
        }

        /**
         * Add module info
         * @param module module
         * @param superMod supermodule name
         */
        public void addModuleInfo(final IModuleCore module, String superMod) {
            commandProperties.setProperty("module.name", module.getName());
            this.moduleProperties.setProperty("module.name", module.getName());
            this.moduleProperties.setProperty("module.resource.classname", module.getName());
            this.moduleProperties.setProperty("module.description", module.getDescription());
            this.moduleProperties.setProperty("module.supermodules", superMod);

            typeProperties.setProperty("type.name", module.getName());
            typeProperties.setProperty("type.description", module.getDescription());
            typeProperties.setProperty("type.supertype", superMod);
            
            moduleProperties.setProperty("module.logger.name", module.getLoggerName());
            moduleProperties.setProperty("module.viewdoc.direction-constraint", module.getDirectionConstraint());
            moduleProperties.setProperty("module.viewdoc.proximity-constraint",
                    Integer.toString(module.getProximityConstraint()));
            moduleProperties.setProperty("module.notify", Boolean.toString(module.isNotifyOnFailure()));
            moduleProperties.setProperty("module.notify.email", null != module.getNotifyEmail() ? module.getNotifyEmail() : "");
            moduleProperties.setProperty("module.transforms.dir", null != module.getXformsDir() ? module.getXformsDir() : "");
        }

        /**
         * Add command properties for the specifed command, including CLI option properties
         * @param cmd the command definition
         */
        public void addCommandInfo(final IDispatchCommandCore cmd, final IModuleCore module) {
            final String resolvedCtype;
            if ("AntCommand".equals(cmd.getCommandType())) {
                resolvedCtype = "ant";
            } else if ("BsfCommand".equals(cmd.getCommandType())) {
                resolvedCtype = "bsf";
            } else if ("Command".equals(cmd.getCommandType())) {
                resolvedCtype = "shell";
            } else if ("WorkflowCommand".equals(cmd.getCommandType())) {
                resolvedCtype = "workflow";
            } else if ("DispatchCommand".equals(cmd.getCommandType())) {
                resolvedCtype = "dispatch";
            } else {
                resolvedCtype = "ant";
            }
            String doc = cmd.getDescription();
            if(null==doc) {
                doc = "";
            }
            final String cmdPropsPref = "command." + cmd.getName();
            commandProperties.setProperty(cmdPropsPref +".command-type", resolvedCtype);
            commandProperties.setProperty(cmdPropsPref +".doc",doc);
            final String modulename = moduleProperties.getProperty("module.name");
            commandProperties.setProperty(cmdPropsPref + ".controller", null != modulename ? modulename : "?");
            if (!cmds.contains(cmd.getName())){
                cmds.add(cmd.getName());
            }
            commandProperties.setProperty(cmdPropsPref + ".is-static", Boolean.toString(cmd.isStaticAccess()));
            commandProperties.setProperty(cmdPropsPref + ".private-access", Boolean.toString(cmd.isPrivateAccess()));
            if("Command".equals(cmd.getCommandType())){
                final String executionString = cmd.getExecutionString();
                commandProperties.setProperty(cmdPropsPref + ".execution-string",
                        null != executionString ? executionString : "");
                final String argumentString = cmd.getArgumentString();
                commandProperties.setProperty(cmdPropsPref + ".argument-string",
                        null != argumentString ? argumentString : "");
                commandProperties.setProperty(cmdPropsPref + ".daemon",
                        Boolean.valueOf(cmd.isExecutionDaemonized()).toString());

            }else if ("WorkflowCommand".equals(cmd.getCommandType())) {
                StringBuffer sb = new StringBuffer();
                for (Iterator i = cmd.getWorkflowCommands().iterator(); i.hasNext();) {
                    String wfCmdUri=(String) i.next();
                    String cmdName = module.getCommandNameForUri(wfCmdUri);

                    sb.append(cmdName);
                    if(i.hasNext()) {
                        sb.append(",");
                    }
                }
                commandProperties.setProperty(cmdPropsPref + ".workflow", sb.toString());

                if (cmd.getThreadCount() > 1) {
                    commandProperties.setProperty(cmdPropsPref + ".workflow.threadCount",
                            Integer.toString(cmd.getThreadCount()));
                }
            }else if("DispatchCommand".equals(cmd.getCommandType())){

                if(null==cmd.getDispatchCommand()) {
                    logger.error("Dispatch command has null command name: " + cmd.getName());
                }else{
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-command", cmd.getDispatchCommand());
                }
                if(null!=cmd.getDispatchOptionsAttribute()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-options-attribute", cmd.getDispatchOptionsAttribute());
                }
                if(null!=cmd.getDispatchOptions()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-options", cmd.getDispatchOptions());
                }
                if(null!=cmd.getDispatchStrategyAttribute()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-strategy-attribute", cmd.getDispatchStrategyAttribute());
                }
                if(null!=cmd.getDispatchStrategy()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-strategy", cmd.getDispatchStrategy());
                }
                if(null==cmd.getDispatchTargetType()) {
                    logger.error("Dispatch command has null target type: " + cmd);
                }else{
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-target-type", cmd.getDispatchTargetType());
                }
                if(null!=cmd.getResourceNameAttribute()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-resource-name-attribute", cmd.getResourceNameAttribute());
                }
                if(null!=cmd.getResourceName()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-resource-name", cmd.getResourceName());
                }
                if(null!=cmd.getResourceTypeAttribute()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-resource-type-attribute", cmd.getResourceTypeAttribute());
                }
                if(null!=cmd.getResourceType()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-resource-type", cmd.getResourceType());
                }
                if (IDispatchCommandCore.DISPATCH_DEPENDENCIES.equals(cmd.getDispatchTargetType())) {
                    if(null!=cmd.getResourceOrderAttribute()){
                        commandProperties.setProperty(cmdPropsPref + ".dispatch-resource-order-attribute", cmd.getResourceOrderAttribute());
                    }
                    if(null!=cmd.getResourceOrder()){
                        commandProperties.setProperty(cmdPropsPref + ".dispatch-resource-order", cmd.getResourceOrder());
                    }
                }
                if(null!=cmd.getRequireMatchAttribute()) {
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-require-match-attribute",
                            cmd.getRequireMatchAttribute());
                }
                
                commandProperties.setProperty(cmdPropsPref + ".dispatch-require-match", Boolean.toString(cmd.isRequireMatch()));

                if(null!=cmd.getSortOrderAttribute()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-sortorder-attribute", cmd.getSortOrderAttribute());
                }
                if(null!=cmd.getSortOrder()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-sortorder", cmd.getSortOrder());
                }
                if(null!=cmd.getSortKeyAttribute()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-sortkey-attribute", cmd.getSortKeyAttribute());
                }
                if(null!=cmd.getSortKey()){
                    commandProperties.setProperty(cmdPropsPref + ".dispatch-sortkey", cmd.getSortKey());
                }
                if (null != cmd.getThreadCountAttribute()) {
                    commandProperties.setProperty(cmdPropsPref + ".dispatch.threadCount-attribute",
                            cmd.getThreadCountAttribute());

                }
                if (cmd.getThreadCount() > 1 ) {
                    commandProperties.setProperty(cmdPropsPref + ".dispatch.threadCount",
                                         Integer.toString(cmd.getThreadCount()));
                } 
            }
            if(null!=cmd.getMaprefUri()){
                commandProperties.setProperty(cmdPropsPref + ".mapref-uri", cmd.getMaprefUri());
            }

            //add CLI options
            if (null != cmd.getCommandlineOptions() && cmd.getCommandlineOptions().size() > 0) {
                for (Iterator j = cmd.getCommandlineOptions().iterator(); j.hasNext() ;) {
                    ICLIOptionCore opt = (ICLIOptionCore) j.next();
                    addOptInfo(cmd.getName(), opt);
                }
            }
        }

        /**
         * Add a command option field
         * @param name command name
         * @param opt option name
         * @param arg the name of the option field: "arguments", "parameter", "description", "required", "type",
        "defaultproperty", "default"
         * @param value the value of the option field.
         */
        void addOptInfo(final String name, final String opt, final String arg, final String value) {
            commandProperties.setProperty("command."+name+".opts."+opt+"."+arg,value);
        }

        /**
         *
         * Add properties for a command option
         * @param command command name
         * @param opt option definition
         */
        public void addOptInfo(final String command, ICLIOptionCore opt) {
            addOptInfo(command, opt.getName(), "arguments", Boolean.toString(opt.isStringType()));
            addOptInfo(command, opt.getName(), "parameter", opt.getName());
            addOptInfo(command, opt.getName(), "description", null!=opt.getDescription()? opt.getDescription():"");
            addOptInfo(command, opt.getName(), "required", Boolean.toString(opt.isRequired()));
            addOptInfo(command, opt.getName(), "type", opt.isStringType() ? "string" : "boolean");
            if(opt.isStringType()){
                if(null!= opt.getDefaultProperty() && !"".equals(opt.getDefaultProperty().trim())){
                    addOptInfo(command, opt.getName(), "defaultproperty", opt.getDefaultProperty());
                }
                if(null!= opt.getDefaultValue()){
                    addOptInfo(command, opt.getName(), "default", opt.getDefaultValue());
                }
            }
        }

        /**
         * Store the three properties files in the specified directory
         * @param moduleDir module directory to store files, modules.properties, commands.properties, and type.properties.
         * @throws TypeXMLHandlerGeneratorException
         */
        public void generate(final File moduleDir) throws TypeXMLHandlerGeneratorException {
            final String comment = "generated by TypeXMLHandlerGenerator";
            addCommandsList();
            try {

                moduleProperties.store(new FileOutputStream(new File(moduleDir,"module.properties")), comment);
                commandProperties.store(new FileOutputStream(new File(moduleDir,"commands.properties")), comment);
                typeProperties.store(new FileOutputStream(new File(moduleDir,"type.properties")), comment);
            } catch (IOException e) {
                throw new TypeXMLHandlerGeneratorException("error occurred while generating properties", e);
            }
        }

        /**
         * Set the property declaring the commands in the module.
         */
        public void addCommandsList() {
            StringBuffer sb = new StringBuffer();
            int i = 0;
            for (Iterator iter = cmds.iterator(); iter.hasNext();) {
                sb.append(iter.next());
                if (i < cmds.size()-1) sb.append(",");
                i++;
            }
            moduleProperties.setProperty("module.commands", sb.toString());
        }

        /**
         * Add an attribute default
         * @param attribute attribute
         * @param value value
         */
        public void addAttributeDefault(final String attribute, final String value) {
            typeProperties.setProperty("resource.attribute." + attribute, value);
            typeProperties.put("type.imported-attributes." + attribute + ".default", value);
        }

        /**
         * Add a property attribute
         * @param attribute
         * @param propertyName
         */
        public void addPropertyAttribute(final String attribute, final String propertyName) {
            typeProperties.put("type.attribute." + attribute , propertyName);
        }

        public Properties getModuleProperties() {
            return moduleProperties;
        }

        public Properties getCommandProperties() {
            return commandProperties;
        }

        public Properties getTypeProperties() {
            return typeProperties;
        }
    }


    private class commandGen {
        private static final String DAEMON_COMMAND = "DaemonCommand";
        private static final String BAT_COMMAND = "BatCommand";
        private static final String WORKFLOW_COMMAND = "WorkflowCommand";
        private static final String DISPATCH_COMMAND = "DispatchCommand";
        public static final String COMMAND = "Command";
        private static final String BSF_COMMAND = "BsfCommand";


        public commandGen() {
        }


        public void generate(final Element element, final  Element moduleElement, final propertiesGen propsGen, final Module module)
            throws TypeXMLHandlerGeneratorException {

            elementCommand cmd = new Command(element);
            final String name = element.attributeValue("name");
            String desc = cmd.getDescription();
            String ctype = cmd.getCommandType();
            String isstatic = element.attributeValue("is-static");
            if (null == name) {
                throw new TypeXMLHandlerGeneratorException(
                    "name attribute required, " + TypeXMLUtility.reportNodeErrorLocation(element));
            }
            if (null == desc) {
                desc = "";
            }
            if (!(ctype.equals(COMMAND) || ctype.equals("AntCommand")
                    || ctype.equals(BSF_COMMAND) || ctype.equals(WORKFLOW_COMMAND)|| ctype.equals(DISPATCH_COMMAND))) {
                throw new TypeXMLHandlerGeneratorException(
                    "Unexpected command-type: " + ctype + ", " + TypeXMLUtility.reportNodeErrorLocation(element));
            }
            // save command metadata, including cli option data
            propsGen.addCommandInfo(cmd, module);

            final String cmdTypeUri = Modules.getURI() + ctype;

            String cmdHandlerType = ctype;

            if (Modules.Command.getURI().equals(cmdTypeUri)) {
                if (null == cmd.getExecutionString()) {
                    throw new TypeXMLHandlerGeneratorException("execution-string element is required for shell command: "
                                                        + TypeXMLUtility.reportNodeErrorLocation(element));
                }
                if (null == cmd.getArgumentString()) {
                    throw new TypeXMLHandlerGeneratorException("argument-string element is required for shell command: "
                                                        + TypeXMLUtility.reportNodeErrorLocation(element));
                }
                //a shell script using the execution-string "cmd.exe" uses a special template just for windows.
                if ("cmd.exe".equals(cmd.getExecutionString())) {
                    cmdHandlerType = BAT_COMMAND;
                } else if (cmd.isExecutionDaemonized()) {
                    cmdHandlerType = DAEMON_COMMAND;
                }
            }


            FilterSet set = new FilterSet();
            set.addFilter("command.name", name);
            set.addFilter("command.type", ctype);
            set.addFilter("command.controller", TypeXMLUtility.findParentTypeName(element));
            set.addFilter("command.description", XmlEncoder.encode(desc));
            set.addFilter("command.user", "");
            set.addFilter("command.template", TEMPLATES_BASE + cmdHandlerType + TEMPLATES_SUFFIX);
            set.addFilter("command.create.date", new Date().toString());
            /**
             * execution-string and argument-string filters are defined a property references.
             */
            set.addFilter("command.execution-string.property", "command." + name + ".execution-string");
            set.addFilter("command.argument-string.property", "command." + name + ".argument-string");
            set.addFilter("command.daemon.property", "command." + name + ".daemon");
            FilterSetCollection filters = new FilterSetCollection();

            filters.addFilterSet(set);

            final File cmdHandler = new File(cmdsDirectory, name + ".xml");

            boolean isNewHandler = ! cmdHandler.exists();
            final Document templateDoc;
            //copy template into location if the handler doesn't already exist.  load the template to use content.
            try {
                final InputStream is = getCmdHandlerTemplateStream(cmdHandlerType);
                logger.debug("Loaded template: "+ TEMPLATES_BASE + cmdHandlerType + TEMPLATES_SUFFIX);
                if (null == is) {
                    throw new TypeXMLHandlerGeneratorException(
                        "Unable to find required resource: templates/"+cmdHandlerType+".template.xml");
                }


                final SAXReader reader = new SAXReader();
                templateDoc = reader.read(is);
                is.close();


                if (!cmdHandler.exists()) {
                    isNewHandler = true;
                    final FileOutputStream fos = new FileOutputStream(cmdHandler);
                    final InputStream is2 = getCmdHandlerTemplateStream(cmdHandlerType);
                    Streams.copyStreamWithFilterSet(is2, fos, set);
                    fos.close();
                    is2.close();
                }

            } catch (FileNotFoundException e) {
                throw new TypeXMLHandlerGeneratorException("Unable to write to handler file: " + cmdHandler, e);
            } catch (IOException e) {
                throw new TypeXMLHandlerGeneratorException("Error creating handler file from template: " + cmdHandler, e);
            } catch (DocumentException e) {
                throw new TypeXMLHandlerGeneratorException("Unable to parse handler template from resource: "
                                                           + TEMPLATES_BASE + cmdHandlerType + TEMPLATES_SUFFIX, e);
            }

            //load handler and parse dom
            final SAXReader reader = new SAXReader();
            final Document handlerDoc;
            try {
                handlerDoc = reader.read(cmdHandler);
            } catch (DocumentException e) {
                throw new TypeXMLHandlerGeneratorException("Error parsing handler file for update: " + cmdHandler, e);
            }

            
            //update project
            final Element projNode = handlerDoc.getRootElement();
            //
            // Only create a name attribute if it is a new handler
            // thus allowing a user to edit the generated handler and remove
            // the attribute, facilitating the import action
            //
            if (null == projNode.attribute("name") && isNewHandler) {
                projNode.addAttribute("name", name);
            } else if (null != projNode.attribute("name")) {
                projNode.attribute("name").setText(name);
            }

            //update description
            final Node descNode = projNode.selectSingleNode("description");
            if (null == descNode) {
                final Element descElem = DocumentFactory.getInstance().createElement("description");
                descElem.setText(desc);
                projNode.getParent().content().add(0, descElem);
            } else {
                descNode.setText(desc);
            }

            //update command.name property
            final Node propNode = projNode.selectSingleNode("property[@name='command.name']");
            if (null == propNode) {
                final Element propElem = projNode.addElement("property");
                propElem.addAttribute("name", "command.name");
                propElem.addAttribute("value", name);
            } else {
                ((Element) propNode).attribute("value").setText(name);
            }

            final Node execNode = handlerDoc.selectSingleNode("/project/target[@name=\"-execute\"]");


            if(null!= execNode){
                final Element execTarget = (Element) execNode;
                //for Ant command and Bsf command, copy the implementation/script content into the handler
                if (Modules.AntCommand.getURI().equals(cmdTypeUri)) {

                    //check if embedded content, if so, assume it is execution content and generate handler appropriately
                    final Node n = element.selectSingleNode("implementation");
                    final Element antImpl = (Element) n;
                    if (null != antImpl) {
                        //copy implementation content to execute target
                        execTarget.clearContent();
                        //insert comment about how the content will be overwritten by the generator
                        execTarget.addComment("Generator: " + TypeXMLHandlerGenerator.class.getName());
                        execTarget.addComment(
                                "NOTE: -execute target content is auto-generated by the handler generation process. ");
                        for (Iterator iterator = antImpl.content().iterator(); iterator.hasNext();) {
                            final Node contentNode = (Node) iterator.next();
                            if (contentNode.getNodeType() == Node.ELEMENT_NODE) {
                                execTarget.content().add(((Element) contentNode).createCopy());
                            } else {
                                execTarget.content().add(contentNode.clone());
                            }
                        }
                    }
                } else if (Modules.BsfCommand.getURI().equals(cmdTypeUri)) {
                    //check if embedded content, if so, assume it is script content and generate handler appropriately
                    final Node n = element.selectSingleNode("script");
                    final Element scriptImpl = (Element) n;
                    if (null != scriptImpl) {
                        //copy implementation content to execute target
                        execTarget.clearContent();
                        //insert comment about how the content will be overwritten by the generator
                        execTarget.addComment("Generator: " + TypeXMLHandlerGenerator.class.getName());
                        execTarget.addComment(
                                "NOTE: script task content is auto-generated by the handler generation process. ");
                        execTarget.content().add(((Element) n).createCopy());

                    }
                } else if (Modules.Command.getURI().equals(cmdTypeUri)
                           || Modules.DispatchCommand.getURI().equals(cmdTypeUri)
                           || Modules.WorkflowCommand.getURI().equals(cmdTypeUri)) {
                    //for shell/dispatch/workflow commands, generate the handler content based on the template
                    //and the command definition
                    modifyHandler(cmd, module, true, handlerDoc);
                }
            } else {
                logger.warn("-execute target not found in handler, skipping content generation for: " + name);
            }


            writeCommandlineOptions(handlerDoc, cmd, module);

            final OutputFormat format = OutputFormat.createPrettyPrint();
            try {
                final XMLWriter writer = new XMLWriter(new FileOutputStream(cmdHandler), format);

                writer.write(handlerDoc);
                writer.flush();
            } catch (IOException e) {
                throw new TypeXMLHandlerGeneratorException("Error writing handler file: " + cmdHandler, e);
            }
        }


    }


    /**
     * modify the xml for the handler to be correct for the command and module.
     *
     * @param xml xml document for the handler
     * @param cmd command definition
     * @param m module definition
     * @param refresh if true, load the appropriate template as basis for the handler xml.
     *
     * @return
     *
     */
    public static String modifyHandlerXml( String xml, IDispatchCommandCore cmd, IModuleCore m,
                                           boolean refresh) throws
            TypeXMLHandlerGeneratorException {
        SAXReader xmlReader = new SAXReader();
        final Document document;

        try {
            document = xmlReader.read(new StringReader(xml));
        } catch (DocumentException e) {
            throw new TypeXMLHandlerGeneratorException("Could not create the handler for command " + cmd.getName()
                                                       + ", could not parse template :"
                                                       + e.getMessage(),
                    e);
        }
        modifyHandler( cmd, m, refresh, document);

        StringWriter sw = new StringWriter();
        OutputFormat of = new OutputFormat("  ", true);
        of.setTrimText(false);

        XMLWriter writer = new XMLWriter(sw, of);

        try {
            writer.write(document);
        } catch (IOException e) {
            throw new TypeXMLHandlerGeneratorException("Could not serialize XML command handler: " + e.getMessage(),
                    e);
        }
        String result = sw.toString();

        try {
            return reformatXMLString(result);
        } catch (DocumentException e) {
            logger.debug("Could not reformat XML: " + e.getMessage(), e);
        } catch (IOException e) {
            logger.debug("Could not reformat XML: " + e.getMessage(), e);
        }
        return result;
    }

    /**
     * Modify the command handler document to match the command type and definition.
     *
     * @param cmd      command definition.  Implementation should be an {@link IDispatchCommandCore} instance for
     *                 dispatch commands
     * @param m        module
     * @param refresh  if true, refresh the handler content from the template
     * @param document handler document
     *
     * @throws TypeXMLHandlerGeneratorException
     *          if an error occurs
     */
    public static void modifyHandler(final ICommandCore cmd, final IModuleCore m, final boolean refresh,
                                     final Document document) throws TypeXMLHandlerGeneratorException {
        final SAXReader xmlReader = new SAXReader();
        Element execTarget = selectdashExecuteTarget(document);
        if (null == execTarget) {
            // try the 'execute' target. the user may have overriden that target
            execTarget = selectExecuteTarget(document);
            if (null == execTarget) {
                throw new TypeXMLHandlerGeneratorException("could not select execute target to append workflow");
            }
        }

        if (refresh) {
            // load the template xml and duplicate the contents of the "-execute" target into the handler

            String cmdType = cmd.getCommandType();

            //a shell script using the execution-string "cmd.exe" uses a special template just for windows.
            if (ICommandEnt.COMMAND_TYPE.equals(cmd.getCommandType()) &&
                "cmd.exe".equals(cmd.getExecutionString())) {
                cmdType = ICommandEnt.BAT_HANDLER_TEMPLATE_NAME;
            } else if (cmd.isExecutionDaemonized()) {
                cmdType = ICommandEnt.DAEMON_HANDLER_TEMPLATE_NAME;
            }

            InputStream streamXml = getCmdHandlerTemplateStream(cmdType);
            final Document templdocument;

            try {
                templdocument = xmlReader.read(streamXml);
            } catch (DocumentException e) {
                throw new TypeXMLHandlerGeneratorException(
                        "Could not create the handler for command " + cmd.getName()
                        + ", could not parse template :"
                        + e.getMessage(),
                        e);
            }
            Element templexecTarget = selectdashExecuteTarget(templdocument);
            if (null == templexecTarget) {
                // try the 'execute' target. the user may have overriden that target
                templexecTarget = selectExecuteTarget(templdocument);
                if (null == templexecTarget) {
                    throw new TypeXMLHandlerGeneratorException(
                            "could not select execute target to append workflow");
                }
            }

            //remove the contents of the current execTarget, and duplicate the template content
            //execTarget.clearContent();
            int index = execTarget.getParent().indexOf(execTarget);
            execTarget.getParent().content().add(index + 1, templexecTarget.createCopy());
            execTarget.getParent().content().remove(index);
            execTarget = selectdashExecuteTarget(document);
            if (null == execTarget) {
                // try the 'execute' target. the user may have overriden that target
                execTarget = selectExecuteTarget(document);
                if (null == execTarget) {
                    throw new TypeXMLHandlerGeneratorException(
                            "could not select execute target to append workflow");
                }
            }

        }

        if (ICommandEnt.WORKFLOWCOMMAND_TYPE.equals(cmd.getCommandType())) {
            try {
                TypeXMLHandlerGenerator.appendWorkflowExecution(execTarget, cmd, m);
            } catch (TypeXMLHandlerGeneratorException e) {
                throw new TypeXMLHandlerGeneratorException(
                        "Exception generating handler content: " + e.getMessage(), e);
            }
        } else if (ICommandEnt.DISPATCHCOMMAND_TYPE.equals(cmd.getCommandType())
                   && cmd instanceof IDispatchCommandCore) {
            IDispatchCommandCore dcmd = (IDispatchCommandCore) cmd;
            if (dcmd.getDispatchTargetType() != null) {
                try {
                    TypeXMLHandlerGenerator.appendDispatchExecution(execTarget, dcmd, m);
                } catch (TypeXMLHandlerGeneratorException e) {
                    throw new TypeXMLHandlerGeneratorException(
                            "Exception generating handler content: " + e.getMessage(), e);
                }
            }
        } else if (ICommandEnt.COMMAND_TYPE.equals(cmd.getCommandType())) {
            Element handler = (Element) execTarget.selectSingleNode("shell-exec");

            if (null != handler && null != handler.attribute("executable")) {
                Attribute shell = handler.attribute("executable");
                shell.setValue(cmd.getExecutionString());
                Element arg = (Element) handler.selectSingleNode("arg");
                if (cmd.isExecutionDaemonized() &&
                    !"cmd.exe".equals(cmd.getExecutionString())) {
                    if (null == arg) {
                        arg = handler.addElement("arg");
                    }
                    if (null != arg.attribute("line")) {
                        arg.attribute("line").setValue(cmd.getArgumentString());
                    } else {
                        arg.addAttribute("line", cmd.getArgumentString());
                    }
                } else {

                    Element scriptEl = (Element) handler.selectSingleNode("script");
                    if (null == scriptEl) {
                        scriptEl = handler.addElement("script");
                    } else {
                        scriptEl.clearContent();
                    }
                    scriptEl.addText(cmd.getArgumentString());
                }

            }
        }

        //modify document to include GetOpts target based on Command's cli options
        if (cmd.isCommandlineOptionsEnabled()) {
            writeCommandlineOptions(document, cmd, m);
        }
    }


    static Element selectExecuteTarget(final Document document) {
        return (Element) document.selectSingleNode("/project/target[@name='execute']");
    }

    static Element selectdashExecuteTarget(final Document document) {
        return (Element) document.selectSingleNode("/project/target[@name='-execute']");
    }

    /**
     * Modify a command handler's name and description
     *
     * @param newcmd   the command
     * @param document the handler
     */
    public static void updateCommandHandlerName(ICommandCore newcmd, Document document) {
        //modify the xml document for the name change
        /*
        <project name="Plod" default="execute">
      <description>jlasjdf</description>
      <property name="command.name" value="Plod"/>
    */
        Element project = (Element) document.selectSingleNode("/project");
        Attribute pname = project.attribute("name");
        if (null != pname) {
            pname.setValue(newcmd.getName());
        } else {
            project.addAttribute("name", newcmd.getName());
        }
        Element descr = project.element("description");
        if (null != descr) {
            descr.setText(newcmd.getDescription());
        }
        Element nameprop = (Element) document.selectSingleNode("/project/property[@name='command.name']");
        if (null != nameprop) {
            Attribute val = nameprop.attribute("value");
            if (null != val) {
                val.setValue(newcmd.getName());
            }
        }
    }

    /**
     * Remove any existing "-getopts" target, and the dependency on it from the "execute" target
     *
     * @param document the document
     */
    public static void removeCommandlineOptions(final Document document) {
        //remove any existing/stubbed target named -getopts
        Element existingTarget = (Element) document.selectSingleNode("/project/target[@name='-getopts']");
        if (null != existingTarget) {
            existingTarget.getParent().remove(existingTarget);
        }
        Element execTarget = selectExecuteTarget(document);
        if (execTarget != null) {
            if (execTarget.attribute("depends") != null) {
                Attribute attr = execTarget.attribute("depends");
                String attrval = attr.getValue();
                if (attrval.indexOf("-getopts") >= 0 ) {
                    attrval = attrval.replaceAll(",?\\s*-getopts\\b*", "");
                    attrval = attrval.replaceAll("^\\s*-getopts\\s*,?", "");

                }
                attr.setValue(attrval);
            }
        }
    }

    /**
     * Add (or modify an existing) "-getopts" target in the ant build file, setting the "execute" target to have it as a
     * dependency
     * @param document the document
     * @param cmd the command
     * @param m the module
     */
    public static void writeCommandlineOptions(final Document document, final ICommandCore cmd, final IModuleCore m) {
        //remove any existing/stubbed target named -getopts
        Element existingTarget = (Element) document.selectSingleNode("/project/target[@name='-getopts']");
        if (null != existingTarget) {
            existingTarget.getParent().remove(existingTarget);
        }

        //modify document to include GetOpts target based on Command's cli options
        if (cmd.isCommandlineOptionsEnabled()) {
            Element projElement = (Element) document.selectSingleNode("/project");
            Element getopttarget = projElement.addElement("target");
            getopttarget.addAttribute("name", "-getopts");
            getopttarget.addComment(
                    "NOTE: -getopts target and content is auto-generated by the handler generation process. ");
            if (cmd.getCommandlineOptions() != null && cmd.getCommandlineOptions().size() > 0) {
                Element getopt = getopttarget.addElement("get-opts");
                getopt.addAttribute("failonerror", "true");
                getopt.addAttribute("usageProperty", "getopts.usage");
                getopt.addAttribute("errorProperty", "getopts.error");
                getopt.addAttribute("optsValue", "${cmd.line}");
                Element opts = getopt.addElement("opts");
                for (Iterator i = cmd.getCommandlineOptions().iterator(); i.hasNext() ;) {
                    ICLIOptionCore option = (ICLIOptionCore) i.next();
                    Element opt = opts.addElement("opt");
                    opt.addAttribute("parameter", option.getName());
                    opt.addAttribute("description", option.getDescription());
                    opt.addAttribute("required",
                            Boolean.valueOf(option.isRequired()).toString());
                    opt.addAttribute("property", "opts." + option.getName());
                    opt.addAttribute("type", option.isStringType() ? "string" : "boolean");
                    if (null != option.getDefaultValue() && !"".equals(option.getDefaultValue())) {
                        opt.addAttribute("default", option.getDefaultValue());
                    }
                    if (null != option.getDefaultProperty() && !"".equals(option.getDefaultProperty())) {
                        opt.addAttribute("defaultproperty", option.getDefaultProperty());
                    }
                }
            }
            getopttarget.addAttribute("depends", "-pre-opts");
            Element execTarget = selectExecuteTarget(document);
            if (execTarget != null) {
                if (execTarget.attribute("depends") != null) {
                    Attribute attr = execTarget.attribute("depends");
                    String attrval = attr.getValue();
                    if (!attrval.matches("^.*,?\\s*-getopts\\b.*$")) {
                        attr.setValue(attrval + ",-getopts");
                    }
                } else {
                    execTarget.addAttribute("depends", "-getopts");
                }
            }
        }

    }
    /**
     * Read the cmd handler template and return the string content
     *
     * @param cmdHandlerType name of template
     *
     * @return String content of template
     *
     * @throws TypeXMLHandlerGeneratorException if an IOException occurs
     *
     */
    public static String getCmdHandlerTemplateXml(final String cmdHandlerType) throws TypeXMLHandlerGeneratorException {
        final Document templateDoc;
        final StringBuffer sb = new StringBuffer();
        //copy template into location if the handler doesn't already exist.  load the template to use content.
        try {
            final InputStream is = getCmdHandlerTemplateStream(cmdHandlerType);

            final BufferedReader isr = new BufferedReader(new InputStreamReader(is));
            char[] cb = new char[4096];
            int i = isr.read(cb);
            if(i>=0){
                sb.append(cb, 0, i);
            }
            while (i >= 0) {
                i = isr.read(cb);
                if(i>0){
                    sb.append(cb, 0, i);
                }
            }
            isr.close();
            return sb.toString();
        } catch (IOException e) {
            throw new TypeXMLHandlerGeneratorException("Error reading handler template: " + cmdHandlerType, e);
        }
    }
    /**
     * Read the cmd handler template and return the string content
     *
     * @param cmdHandlerType name of template
     *
     * @return String content of template
     *
     * @throws TypeXMLHandlerGeneratorException if an IOException occurs or the template is not found
     *
     */
    public static InputStream getCmdHandlerTemplateStream(final String cmdHandlerType) throws TypeXMLHandlerGeneratorException {
        //copy template into location if the handler doesn't already exist.  load the template to use content.
        final InputStream is = TypeXMLHandlerGenerator.class.getClassLoader()
                .getResourceAsStream(TEMPLATES_BASE + cmdHandlerType + TEMPLATES_SUFFIX);
        logger.debug("Loaded template: " + TEMPLATES_BASE + cmdHandlerType + TEMPLATES_SUFFIX);
        if (null == is) {
            throw new TypeXMLHandlerGeneratorException(
                    "Unable to find required resource: "+TEMPLATES_BASE + cmdHandlerType + TEMPLATES_SUFFIX);
        }

        return is;
    }

    /**
     * Attempts to reformat the XML string and return the new XML.
     *
     * @param xml
     *
     * @return reformatted XML string, unless exception is thrown
     *
     * @throws DocumentException
     * @throws IOException
     */
    public static String reformatXMLString(String xml) throws DocumentException, IOException {
        SAXReader xmlReader = new SAXReader();
        xmlReader.setStripWhitespaceText(true);
        final Document document;

        document = xmlReader.read(new StringReader(xml));
        StringWriter sw = new StringWriter();
        OutputFormat of = OutputFormat.createPrettyPrint();

        XMLWriter writer = new XMLWriter(sw, of);

        writer.write(document);

        return sw.toString();

    }
    /**
     * Append the handler code for a dispatch command
     * @param execTarget dispatch-command elem in which to generate ant xml
     * @param cmd
     * @param m
     * @throws TypeXMLHandlerGeneratorException
     */
    public static void appendDispatchExecution(Element execTarget, IDispatchCommandCore cmd, IModuleCore m) throws TypeXMLHandlerGeneratorException {
        execTarget.clearContent();
        //insert comment about how the content will be overwritten by the generator
        execTarget.addComment("Generator: " + TypeXMLHandlerGenerator.class.getName());
        execTarget.addComment(
                "NOTE: -execute target content is auto-generated by the handler generation process. ");        

        Element dcelem = execTarget.addElement("dispatch-command");
        //generate <property-default> elements.
        int loc = execTarget.indexOf(dcelem);

        // generate <copy-opts> task
        if (cmd.isCommandlineOptionsEnabled()) {
            //
            //  <copy-opts resultproperty="arg.line" override="true" opts="${opts.dispatchOptions}" />            
            Element copyopts = DocumentFactory.getInstance().createElement("copy-opts");
            copyopts.addAttribute("resultproperty","passed.argline")
                    .addAttribute("override","true")
                    .addAttribute("opts",null!=cmd.getDispatchOptionsAttribute()?"${opts.options}": cmd .getDispatchOptions());
            execTarget.content().add(loc, copyopts);
        }

        if(null!=cmd.getDispatchStrategyAttribute() ){
            Element pd = createPropertyDefault("strategy", cmd.getDispatchStrategyAttribute(),
                    cmd.getDispatchStrategy());
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getDispatchOptionsAttribute()){
            Element pd = createPropertyDefault("options", cmd.getDispatchOptionsAttribute(), cmd.getDispatchOptions());
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getRequireMatchAttribute()) {
            Element pd = createPropertyDefault("requireMatch", cmd.getRequireMatchAttribute(), Boolean.toString(
                    cmd.isRequireMatch()));
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getResourceNameAttribute()) {
            Element pd = createPropertyDefault("resourcename", cmd.getResourceNameAttribute(), cmd.getResourceName());
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getResourceTypeAttribute()) {
            Element pd = createPropertyDefault("resourcetype", cmd.getResourceTypeAttribute(), cmd.getResourceType());
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getResourceOrderAttribute()) {
            Element pd = createPropertyDefault("resourceorder", cmd.getResourceOrderAttribute(), cmd.getResourceOrder());
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getSortKeyAttribute()) {
            Element pd = createPropertyDefault("sortKey", cmd.getSortKeyAttribute(), cmd.getSortKey());
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getSortOrderAttribute()) {
            Element pd = createPropertyDefault("sortorder", cmd.getSortOrderAttribute(), cmd.getSortOrder());
            execTarget.content().add(loc, pd);
        }
        if(null!=cmd.getThreadCountAttribute()) {
            Element pd = createPropertyDefault("threadCount", cmd.getThreadCountAttribute(),
                    cmd.getThreadCount() > 0 ? Integer.toString(cmd.getThreadCount()) : null);
            execTarget.content().add(loc, pd);
        }

        dcelem.addAttribute("name", cmd.getName());
        HashMap moduleCmds = new HashMap();
        if (null != m.getCommands()) {
            for (Iterator i = m.getCommands().iterator(); i.hasNext();) {
                ICommandCore c = (ICommandCore) i.next();
                moduleCmds.put(c.getMaprefUri(), c);
            }
        }
        if(null!=cmd.getThreadCountAttribute()) {
            dcelem.addAttribute("threadcount", genDispatchPropertyString("threadCount"));
        } else if (cmd.getThreadCount() > 1) {
            int tcvalue = cmd.getThreadCount();
            dcelem.addAttribute("threadcount", new Integer(tcvalue).toString());
        }
        appendErrorSuccessHandler(cmd, dcelem, moduleCmds, dcelem.getDocument());


        if(null!=cmd.getRequireMatchAttribute()) {
            dcelem.addAttribute("requirematch", genDispatchPropertyString("requireMatch"));
        }else{
            dcelem.addAttribute("requirematch", Boolean.toString(cmd.isRequireMatch()));
        }
        if(null!=cmd.getDispatchStrategyAttribute()){
            dcelem.addAttribute("strategy", genDispatchPropertyString("strategy"));
        }else{
            dcelem.addAttribute("strategy", cmd.getDispatchStrategy());

        }        
        Element cmdelement = dcelem.addElement("command");
        cmdelement.addAttribute("name", cmd.getDispatchCommand());
        Element argelement = dcelem.addElement("arg")
                .addAttribute("line","${passed.argline}");;

        Element ctxelement = dcelem.addElement("contexts");
        final String targetType = cmd.getDispatchTargetType();
        final Element selelem;
        if (IDispatchCommandCore.DISPATCH_DEPLOYMENTS.equals(targetType)) {
            selelem = ctxelement.addElement("select-deployments");
        } else if (IDispatchCommandCore.DISPATCH_DEPENDENCIES.equals(targetType)) {
            selelem = ctxelement.addElement("select-dependencies");
        } else if (IDispatchCommandCore.DISPATCH_OBJECT.equals(targetType)) {
            selelem = ctxelement.addElement("select-objects");
        } else {
            throw new TypeXMLHandlerGeneratorException(
                "unknown dispatch target type: " + targetType + " for command: " + cmd);
        }

        if(null!=cmd.getSortKeyAttribute()) {
            selelem.addAttribute("sortkey", genDispatchPropertyString("sortKey"));
        }else{
            selelem.addAttribute("sortkey", cmd.getSortKey());

        }
        if(null!=cmd.getSortOrderAttribute()) {
            selelem.addAttribute("sortorder", genDispatchPropertyString("sortorder"));
        } else {
            selelem.addAttribute("sortorder", cmd.getSortOrder());
        }
        final Element incelem = selelem.addElement("include");
        if(null!=cmd.getResourceNameAttribute()) {
            incelem.addAttribute("name", genDispatchPropertyString("resourcename"));
        } else {
            incelem.addAttribute("name", cmd.getResourceName());
        }
        if(null!=cmd.getResourceTypeAttribute()) {
            incelem.addAttribute("type", genDispatchPropertyString("resourcetype"));
        } else {
            incelem.addAttribute("type", cmd.getResourceType());
        }
        if (IDispatchCommandCore.DISPATCH_DEPENDENCIES.equals(targetType)) {
            /*
               <select-dependencies sortkey="startup-rank" sortorder="${opts.sortorder}" relationtype="${opts.resourceorder}"
                    source="context | file " file="aFile">
                  <include type="${opts.resourcetype}" name="${opts.resourcename}"/>
              </select-dependencies>
            */
            if(null!=cmd.getResourceOrderAttribute()) {
                selelem.addAttribute("relationtype", genDispatchPropertyString("resourceorder"));
            } else {
                selelem.addAttribute("relationtype", cmd.getResourceOrder());
            }
            selelem.addAttribute("source", "context");
        }
    }

    /**
     * Create a property-default element with the given attribute values
     * @param propertyName name for the "opts.X" property to define
     * @param attributeName attribute name for the default property
     * @param defaultValue value for the default value
     * @return property-default element
     */
    public static Element createPropertyDefault(final String propertyName, final String attributeName,
                                              final String defaultValue) {
        Element pd = DocumentFactory.getInstance().createElement("property-default");
        pd.addAttribute("override", "false");
        pd.addAttribute("property", "opts." + propertyName);
        pd.addAttribute("from", "resource.attribute." + attributeName);
        if(null!=defaultValue){
            pd.addAttribute("default", defaultValue);
        }
        return pd;
    }

    private static String genDispatchPropertyString(final String attributeName) {
        return "${opts." + attributeName + "}";
    }

    /**
     * Append common error-handler/success-handler xml for workflow/dispatch-command elements.
     * @param cmd
     * @param dcelem
     * @param moduleCmds
     * @param document
     * @throws TypeXMLHandlerGeneratorException
     */
    public static void appendErrorSuccessHandler(final ICommandCore cmd,
                                                 final Element dcelem,
                                                 final HashMap moduleCmds,
                                                 final Document document) throws TypeXMLHandlerGeneratorException {
        Element erhandler = dcelem.addElement("errorhandler");
        if (ICommandEnt.ERROR_HANDLER_FAIL.equals(cmd.getErrorHandlerType())) {
            erhandler.addElement("fail");
        } else if (ICommandEnt.ERROR_HANDLER_HANDLER.equals(cmd.getErrorHandlerType())) {

            if (cmd.getErrorHandlerNotifyEmail() != null) {
                writeMailElement(erhandler,
                                 cmd.getErrorHandlerNotifyEmail(),
                                 cmd.getErrorHandlerNotifySubject(),
                                 cmd.getErrorHandlerNotifyMessagefile(), false);
            }
            if (cmd.getErrorHandlerPrompt() != null) {
                Element prmpt = erhandler.addElement("prompt");
                prmpt.addAttribute("message", cmd.getErrorHandlerPrompt());
            }
            if (cmd.getErrorHandlerCommandURI() != null ) {
                final String cmdName;
                if (moduleCmds.containsKey(cmd.getErrorHandlerCommandURI())) {
                    ICommandCore c = (ICommandCore) moduleCmds.get(cmd.getErrorHandlerCommandURI());
                    cmdName = c.getName();
                } else {
                    logger.warn("The '"+cmd.getName()+"' workflow error handler command was not found in its commands.properties"
                            +" Obtaining name by spliting the command uri: "+cmd.getErrorHandlerCommandURI());
                    String[] split = cmd.getErrorHandlerCommandURI().split("#");
                    if (split.length == 2) {
                        cmdName = split[1];
                    } else {
                        throw new TypeXMLHandlerGeneratorException("Could not obtain error handler command name " +
                                "in workflow: " + cmd.getName());
                    }
                }


                /**
                 * Add the copy-opts task:
                 * <copy-opts resultproperty="cmdName.argline" override="true" opts="param1,param2,param3">
                 *  <to><command name="cmdName"/></to>
                 * </copy-opts>
                 */
                Element copyopttask = erhandler.addElement("copy-opts")
                    .addAttribute("resultproperty", cmdName+".argline")
                    .addAttribute("override","true");
                if (cmd.isCommandlineOptionsEnabled()) {
                    copyopttask.addAttribute("opts",formatOptionPropertyNames(cmd));
                } else {
                    copyopttask.addAttribute("opts","");
                }
                copyopttask.addElement("to").addElement("command").addAttribute("name",cmdName);
                /**
                 * Add the <command name="cmdName"/>
                 */
                Element cmdExec = erhandler.addElement("command");
                cmdExec.addAttribute("name", cmdName);
                //if static context, set the module value
                if(cmd.isStaticAccess()) {
                    cmdExec.addAttribute("module", "${context.module}");
                }
                /**
                 * Add the <arg line="${cmdName.argline}"/>
                 */
                Element cmdArg = erhandler.addElement("arg");
                cmdArg.addAttribute("line", "${"+cmdName+".argline}");
            }
            if (cmd.getErrorHandlerReportMessage() != null) {
                Element prmpt = erhandler.addElement("report");
                prmpt.addAttribute("success", "false");
                prmpt.addAttribute("resourcetype", "${context.type}");
                prmpt.addAttribute("resourcename", "${context.name}");
                prmpt.addAttribute("module", "${module.name}");
                prmpt.addAttribute("maprefuri", "${resource.mapref-uri}");
                prmpt.addAttribute("author", "${context.user}");
                prmpt.addAttribute("projectname", "${context.project}");
                prmpt.addAttribute("command", "${command.name}");
                prmpt.addText(cmd.getErrorHandlerReportMessage());
                // add fail task
                erhandler.addElement("fail").addText(cmd.getErrorHandlerReportMessage());
            }

            erhandler.addAttribute("quiet", String.valueOf(cmd.isErrorHandlerQuiet()));

        } else if (ICommandEnt.ERROR_HANDLER_IGNORE.equals(cmd.getErrorHandlerType())) {
            //nada
        } else {
            throw new TypeXMLHandlerGeneratorException("Invalid error handler type:" + cmd.getErrorHandlerType());
        }
        /**
         * Generate elements in the -pre-execute/-post-execute targets for success handlers
         */
        final Element pretarget = (Element) document.selectSingleNode("/project/target[@name='-pre-execute']");
        if (null != pretarget) {
            final Element tempfile = (Element) pretarget.selectSingleNode("tempfile[@property='command.log.file']");
            if (null == tempfile && cmd.getSuccessHandlerNotifyEmail() != null) {
                pretarget.addElement("tempfile")
                    .addAttribute("property", "command.log.file")
                    .addAttribute("destDir", "${framework.logs.dir}")
                    .addAttribute("prefix", "${command.name}-")
                    .addAttribute("deleteonexit", "true")
                    .addAttribute("suffix", "tmplog.txt");
            }else if (null == cmd.getSuccessHandlerNotifyEmail() && null != tempfile) {
                pretarget.remove(tempfile);
            }
            final Element record = (Element) pretarget.selectSingleNode("record[@name='${command.log.file}']");
            if (null == record && cmd.getSuccessHandlerNotifyEmail() != null) {
                pretarget.addElement("record")
                    .addAttribute("name", "${command.log.file}")
                    .addAttribute("action", "start");
            }else if (null == cmd.getSuccessHandlerNotifyEmail() && null!=record) {
                pretarget.remove(record);
            }
        }

        final Element posttarget = (Element) document.selectSingleNode("/project/target[@name='-post-execute']");
        if (null != posttarget) {
            final Element record = (Element) posttarget.selectSingleNode("record[@name='${command.log.file}']");
            if (null == record && null != cmd.getSuccessHandlerNotifyEmail()) {
                posttarget.addElement("record")
                    .addAttribute("name", "${command.log.file}")
                    .addAttribute("action", "stop");
            } else if (null != record && null==cmd.getSuccessHandlerNotifyEmail()) {
                posttarget.remove(record);
            }
            final Element mail = (Element) posttarget.selectSingleNode("mail");
            if (null != cmd.getSuccessHandlerNotifyEmail()) {
                posttarget.remove(mail);
                writeMailElement(posttarget, cmd.getSuccessHandlerNotifyEmail(),
                                 cmd.getSuccessHandlerNotifySubject(), cmd.getSuccessHandlerNotifyMessagefile(), true);
            } else if (null == cmd.getSuccessHandlerNotifyEmail()) {
                posttarget.remove(mail);
            }
        }
    }

    public static String commandMaprefUri(String name, Document doc) {
        String ns = doc.getRootElement().getNamespaceForPrefix("cmd").getURI();
        if (null == ns) {
            ns = "http://open.controltier.com/base/Modules/Commands#";
        }
        return ns  + name;
    }
    private static interface elementCommand extends ICommandCore, IDispatchCommandCore{

    }

    static class Command implements elementCommand {
        private Element cmdElement;
        private String name;
        private String maprefUri;
        private String errorHandlerType;
        private int threadCount = -1;
        private Map wfcommands;
        private List<String> wfcommandsUris;
        private List wfcommandsnames;
        private String executionString;
        private String argumentString;
        private String errorHandlerNotifyEmail;
        private String errorHandlerNotifyMessagefile;
        private String errorHandlerNotifySubject;
        private String successHandlerNotifyEmail;
        private String successHandlerNotifyMessagefile;
        private String successHandlerNotifySubject;
        private String errorHandlerPrompt;
        private String errorHandlerCommandURI;
        private String errorHandlerReportMessage;
        private boolean errorHandlerQuiet;
        private List<ICLIOptionCore> commandlineOptions;
        private boolean isStatic=false;
        private String commandType;
        private String description;
        private String dispatchCommand;
        private boolean requireMatch;
        private String sortOrder;
        private String sortKey;
        private String dispatchStrategy;
        private String dispatchMacro;
        private String dispatchOptions;
        private String dispatchTargetType;
        private String resourceName;
        private String resourceType;
        private String resourceOrder;
        private String requireMatchAttribute;
        private String sortOrderAttribute;
        private String sortKeyAttribute;
        private String dispatchStrategyAttribute;
        private String dispatchOptionsAttribute;
        private String resourceNameAttribute;
        private String resourceTypeAttribute;
        private String resourceOrderAttribute;
        private String threadCountAttribute;
        private static final String SORTKEY_XPATH = "dispatch-command/contexts/*[1]/@sortkey";
        private static final String SORTORDER_XPATH = "dispatch-command/contexts/*[1]/@sortorder";
        private static final String REQUIREMATCH_XPATH = "dispatch-command/@requirematch";
        private static final String STRATEGY_XPATH = "dispatch-command/@strategy";
        private static final String MACRO_XPATH = "dispatch-command/@macro";
        private static final String OPTIONS_XPATH = "dispatch-command/arg/@line";
        private static final String RESOURCENAME_XPATH = "dispatch-command/contexts/*[1]/include/@name";
        private static final String RESOURCETYPE_XPATH = "dispatch-command/contexts/*[1]/include/@type";
        private static final String RESOURCEORDER_XPATH = "dispatch-command/contexts/select-dependencies/@relationtype";
        private static final String COMMAND_XPATH = "dispatch-command/command/@name";
        private static final String DISPATCH_THREADCOUNT_XPATH = "dispatch-command/@threadcount";

        public Command(Element elem) {
            this.cmdElement = elem;
        }

        public String getName() {
            if (null == name) {
                name = cmdElement.attribute("name").getText();
            }
            return name;
        }

        public String getMaprefUri() {
            if (null == maprefUri) {
                maprefUri = commandMaprefUri(getName(), cmdElement.getDocument());
            }
            return maprefUri;
        }

        public String getExecutionString() {
            if (null == executionString && null != cmdElement.selectSingleNode("execution-string")) {
                executionString = cmdElement.selectSingleNode("execution-string").getText();
            }
            return executionString;
        }
        public String getArgumentString() {
            if (null == argumentString && null != cmdElement.selectSingleNode("argument-string")) {
                argumentString = cmdElement.selectSingleNode("argument-string").getText();
            }
            return argumentString;
        }
        public boolean isExecutionDaemonized() {
            return null != cmdElement.selectSingleNode("@daemonized") && "true".equals(cmdElement.selectSingleNode(
                    "@daemonized").getText());
        }

        public boolean isPrivateAccess() {
            return null != cmdElement.attribute("is-private") && "true".equals(cmdElement.attributeValue("is-private"));
        }


        public int getThreadCount() {
            if(commandGen.WORKFLOW_COMMAND.equals(getCommandType())){
                if (threadCount < 0 && null!= cmdElement.selectSingleNode("workflow/@threadcount")) {
                    threadCount = Integer.parseInt(cmdElement.selectSingleNode("workflow/@threadcount").getText());
                }
            }else if(commandGen.DISPATCH_COMMAND.equals(getCommandType())){
                if (threadCount < 0 && null != cmdElement.selectSingleNode(DISPATCH_THREADCOUNT_XPATH)) {
                    final String tcstring = matchDefaultedValue(DISPATCH_THREADCOUNT_XPATH);
                    if(null!=tcstring){
                        try{
                        threadCount = Integer.parseInt(tcstring);
                        } catch (NumberFormatException e){
                            threadCount=1;
                        }
                    }else{
                        threadCount=1;
                    }
                }
            }
            return threadCount;
        }

        public Collection<String> getWorkflowCommands() {
            if(null== wfcommandsUris){
                wfcommandsUris=new ArrayList<String>();
                for (Iterator i = cmdElement.selectNodes("workflow/command").iterator(); i.hasNext();) {
                    Element wfcmd = (Element) i.next();
                    String modhack="";
                    if(wfcmd.attributeValue("module")!=null && !"${module.name}".equals(wfcmd.attributeValue("module"))) {
                        modhack = wfcmd.attributeValue("module") + "/";
                    }
                    final String wfCmdUri = commandMaprefUri(modhack + wfcmd.attribute("name").getText(),
                                                             wfcmd.getDocument());
                    wfcommandsUris.add(wfCmdUri);
                }
            }
            return wfcommandsUris;
        }


        public String getErrorHandlerType() {
            if (null == errorHandlerType && null != cmdElement.attribute("error-handler-type")) {
                errorHandlerType = cmdElement.attribute("error-handler-type").getText();
            }
            return errorHandlerType;
        }

        public String getErrorHandlerNotifyEmail() {

            if (null == errorHandlerNotifyEmail && null != cmdElement.selectSingleNode("error-handler/notify/@email")) {
                errorHandlerNotifyEmail = cmdElement.selectSingleNode("error-handler/notify/@email").getText();
            }
            return errorHandlerNotifyEmail;
        }

        public String getErrorHandlerNotifySubject() {
            if (null == errorHandlerNotifySubject && null != cmdElement.selectSingleNode("error-handler/notify/subject")) {
                    errorHandlerNotifySubject = cmdElement.selectSingleNode("error-handler/notify/subject").getText();
            }
            return errorHandlerNotifySubject;
        }

        public String getErrorHandlerNotifyMessagefile() {
            if (null == errorHandlerNotifyMessagefile) {
                if (null != cmdElement.selectSingleNode("error-handler/notify/message-file")) {
                    errorHandlerNotifyMessagefile = cmdElement.selectSingleNode("error-handler/notify/message-file")
                        .getText();
                }
            }
            return errorHandlerNotifyMessagefile;
        }

        public String getErrorHandlerPrompt() {

            if (null == errorHandlerPrompt && null != cmdElement.selectSingleNode("error-handler/prompt")) {
                errorHandlerPrompt = cmdElement.selectSingleNode("error-handler/prompt").getText();
            }
            return errorHandlerPrompt;
        }

        public String getErrorHandlerCommandURI() {
            if (null == errorHandlerCommandURI && null != cmdElement.selectSingleNode("error-handler/command/@name")) {
                errorHandlerCommandURI
                    = commandMaprefUri(cmdElement.selectSingleNode("error-handler/command/@name").getText(),
                                       cmdElement.getDocument());
            }
            return errorHandlerCommandURI;
        }

        public String getErrorHandlerReportMessage() {
            if (null == errorHandlerReportMessage && null != cmdElement.selectSingleNode("error-handler/report")) {
                errorHandlerReportMessage = cmdElement.selectSingleNode("error-handler/report").getText();
            }
            return errorHandlerReportMessage;
        }

        private boolean handlerQuietChecked=false;
        public boolean isErrorHandlerQuiet() {
            if(!handlerQuietChecked) {
                errorHandlerQuiet = null != cmdElement.selectSingleNode("error-handler/@quiet") ? Boolean.valueOf(
                    cmdElement.selectSingleNode("error-handler/@quiet").getText()).booleanValue()
                                    : Boolean.FALSE.booleanValue();
                handlerQuietChecked=true;
            }
            return errorHandlerQuiet;
        }

        public String getSuccessHandlerNotifyEmail() {
            if (null == successHandlerNotifyEmail && null != cmdElement.selectSingleNode("success-handler/@notify-email")) {
                successHandlerNotifyEmail = cmdElement.selectSingleNode("success-handler/@notify-email").getText();
            }
            return successHandlerNotifyEmail;
        }

        public String getSuccessHandlerNotifySubject() {
            if (null == successHandlerNotifySubject
                && null != cmdElement.selectSingleNode("success-handler/notify-subject")) {
                successHandlerNotifySubject = cmdElement.selectSingleNode("success-handler/notify-subject").getText();
            }
            return successHandlerNotifySubject;
        }

        public String getSuccessHandlerNotifyMessagefile() {
            if (null == successHandlerNotifyMessagefile
                && null != cmdElement.selectSingleNode("success-handler/notify-message-file")) {
                successHandlerNotifyMessagefile = cmdElement.selectSingleNode("success-handler/notify-message-file").getText();
            }
            return successHandlerNotifyMessagefile;
        }

        public boolean isCommandlineOptionsEnabled() {
            //enabled if opts exists and @disabled!="true"
            return null != cmdElement.selectSingleNode("opts") &&
                   (
                       null == cmdElement.selectSingleNode("opts/@disabled")
                       || !"true".equals(cmdElement.selectSingleNode("opts/@disabled").getText())
                   );

        }

        public Collection<ICLIOptionCore> getCommandlineOptions() {
            if(null== commandlineOptions && null != cmdElement.selectSingleNode("opts/opt") && isCommandlineOptionsEnabled()){
                commandlineOptions = new ArrayList<ICLIOptionCore>();
                for (Iterator i = cmdElement.selectNodes("opts/opt").iterator(); i.hasNext();) {
                    Element optElement = (Element) i.next();
                    commandlineOptions.add(new CLIOption(optElement));
                }
            }
            return commandlineOptions;
        }

        public boolean isStaticAccess() {
            return null != cmdElement.attribute("is-static") && "true".equals(cmdElement.attributeValue("is-static"));
        }

        public String getCommandType() {
            if(null==commandType) {
                commandType = cmdElement.attributeValue("command-type");
                if(null==commandType) {
                    commandType = commandGen.COMMAND;
                }
            }
            return commandType;
        }

        public String getDescription() {
            if (null == description) {
                description = cmdElement.attributeValue("description");
            }
            return description;
        }

        public String getDispatchCommand() {
            if (null == dispatchCommand && null != cmdElement.selectSingleNode(COMMAND_XPATH)) {
                dispatchCommand = cmdElement.selectSingleNode(COMMAND_XPATH).getText();
            }
            return dispatchCommand;
        }

        public boolean isRequireMatch() {
            String val= matchDefaultedValue(REQUIREMATCH_XPATH);
            return null != val && "true".equals(val);
        }

        public String getSortOrder() {
            if (null == sortOrder && null != cmdElement.selectSingleNode(SORTORDER_XPATH)) {
                sortOrder = matchDefaultedValue(SORTORDER_XPATH);
            }
            return sortOrder;
        }

        /**
         * Return true if dispatch sortorder attribute is a property reference
         * @return
         */
        public boolean hasSortorderProperty() {
            return hasPropertyValue(SORTORDER_XPATH);
        }

        public String getSortKey() {
            if (null == sortKey && null != cmdElement.selectSingleNode(SORTKEY_XPATH)) {
                sortKey = matchDefaultedValue(SORTKEY_XPATH);
            }
            return sortKey;
        }

        public String getDispatchStrategy() {
            if (null == dispatchStrategy && null != cmdElement.selectSingleNode(STRATEGY_XPATH)) {
                dispatchStrategy = matchDefaultedValue(STRATEGY_XPATH);
            }
            return dispatchStrategy;
        }

        /**
         * Return true if dispatch strategy attribute is a property reference.
         * @return
         */
        public boolean hasDispatchStrategyProperty() {
            return hasPropertyValue(STRATEGY_XPATH);
        }
        public String getDispatchMacro() {
            if (null == dispatchMacro && null != cmdElement.selectSingleNode(MACRO_XPATH)) {
                dispatchMacro = matchDefaultedValue(MACRO_XPATH);
            }
            return dispatchMacro;
        }

        public String getDispatchOptions() {
            if (null == dispatchOptions && null != cmdElement.selectSingleNode(OPTIONS_XPATH)) {
                dispatchOptions = matchDefaultedValue(OPTIONS_XPATH);
            }
            return dispatchOptions;
        }
        public String getDispatchOptionsOriginal() {
            if (null != cmdElement.selectSingleNode(OPTIONS_XPATH)) {
                return cmdElement.selectSingleNode(OPTIONS_XPATH).getText();
            }
            return null;
        }

        public String getDispatchTargetType() {
            if (null == dispatchTargetType ){
                if(null != cmdElement.selectSingleNode("dispatch-command/contexts/select-deployments")) {
                    dispatchTargetType = IDispatchCommandCore.DISPATCH_DEPLOYMENTS;
                }else if (null != cmdElement.selectSingleNode("dispatch-command/contexts/select-dependencies")) {
                    dispatchTargetType = IDispatchCommandCore.DISPATCH_DEPENDENCIES;
                }else if( null != cmdElement.selectSingleNode("dispatch-command/contexts/select-objects")){
                    dispatchTargetType = IDispatchCommandCore.DISPATCH_OBJECT;
                }
            }
            return dispatchTargetType;
        }

        public String getResourceName() {
            if (null == resourceName && null != cmdElement.selectSingleNode(RESOURCENAME_XPATH)) {
                resourceName = matchDefaultedValue(RESOURCENAME_XPATH);
            }
            return resourceName;
        }

        public String getResourceType() {
            if (null == resourceType && null != cmdElement.selectSingleNode(RESOURCETYPE_XPATH)) {
                resourceType = matchDefaultedValue(RESOURCETYPE_XPATH);
            }
            return resourceType;
        }

        public String getResourceOrder() {
            if (null == resourceOrder && null != cmdElement.selectSingleNode(RESOURCEORDER_XPATH)) {
                resourceOrder = matchDefaultedValue(RESOURCEORDER_XPATH);
            }
            return resourceOrder;
        }

        Pattern attrvaluePattern = Pattern.compile("^\\$\\{resource\\.attribute\\.(.+)\\}$");
        Pattern propPattern = Pattern.compile("^\\$\\{(.+)\\}$");
        public String getRequireMatchAttribute() {
            if(null==requireMatchAttribute && null != cmdElement.selectSingleNode(REQUIREMATCH_XPATH)) {
                requireMatchAttribute = matchDefaultedAttributeName(REQUIREMATCH_XPATH);
            }
            return requireMatchAttribute;
        }

        /**
         * Match the xpath given to the command element.  If the text value matches the ant property expansion text
         * for an entity attribute, "${resource.attribute.NAME}", then return the matching NAME, otherwise return null.
         * @param xpath xpath to select attribute/text
         * @return matching attribute name, or null
         */
        private String  matchAttributePattern(final String xpath) {
            final Node node = cmdElement.selectSingleNode(xpath);
            if(null==node){
                return null;
            }
            String value = node.getText();
            Matcher m = attrvaluePattern.matcher(value);
            String result = null;
            if (m.matches()) {
                result = m.group(1);
            }
            return result;
        }

        /**
         * Match the xpath given to the command element.  If the text value matches the ant property expansion text
         * for an entity attribute, "${resource.attribute.NAME}", then return the matching NAME, otherwise return null.
         * @param xpath xpath to select attribute/text
         * @return matching attribute name, or null
         */
        private String  matchPropertyPattern(final String xpath) {
            final Node node = cmdElement.selectSingleNode(xpath);
            if(null==node){
                return null;
            }
            String value = node.getText();
            Matcher m = propPattern.matcher(value);
            String result = null;
            if (m.matches()) {
                result = m.group(1);
            }
            return result;
        }
        HashMap propDefaults ;
        private Map loadDefaults(){
            if(null==propDefaults) {
                propDefaults = new HashMap();
                final List list = cmdElement.selectNodes("property-default");
                if (null != list && list.size() > 0) {
                    for (Iterator i = list.iterator(); i.hasNext() ;) {
                        Element node = (Element) i.next();
                        String prop = node.attributeValue("property");
                        String attr = node.attributeValue("from");

                        HashMap hashMap = new HashMap();
                        hashMap.put("property", attr);
                        if (null != node.attribute("default")) {
                            String def = node.attributeValue("default");
                            hashMap.put("default", def);
                        }
                        propDefaults.put(prop, hashMap);
                    }
                }
            }
            return propDefaults;
        }


        public String getSortOrderAttribute() {
            if (null == sortOrderAttribute && null != cmdElement.selectSingleNode(SORTORDER_XPATH)) {
                sortOrderAttribute = matchDefaultedAttributeName(SORTORDER_XPATH);
            }
            return sortOrderAttribute;
        }

        /**
         * Attempt to get either the attribute property at the given xpath, or the default-property's
         * entity attribute property source for a referenced ant property .
         * @param xpath xpath to value
         * @return name of attribute matched at the xpath, or attribute name of a default property specified for the property, or null
         */
        private String matchDefaultedAttributeName(final String xpath) {
            String x=matchAttributePattern(xpath);
            if(null==x) {
                //load property default
                String test = matchPropertyPattern(xpath);
                if(null!=loadDefaults().get(test)) {
                    Map defaults = (Map) loadDefaults().get(test);
                    String t2 = (String) defaults.get("property");
                    if(t2.startsWith("resource.attribute.")) {
                        x = t2.substring("resource.attribute.".length());
                    }
                }
            }
            return x;
        }

        /**
         * Attempt to get either the value at the given xpath, or the default-property's default value
         * for a referenced ant property.  If the value is an attribute reference, return null, otherwise return
         * the default value or the actual value of the xpath location.
         * @param xpath xpath to value
         * @return the default value for a property reference found at the xpath, or the literal value at the xpath
         */
        private String matchDefaultedValue(final String xpath) {
            if(null!=matchAttributePattern(xpath)){
                return null;
            }
            String test = matchPropertyPattern(xpath);
            if (null != test) {
                //load property default
                if (null != loadDefaults().get(test)) {
                    Map defaults = (Map) loadDefaults().get(test);
                    String t2 = (String) defaults.get("default");
                    return t2;
                }
            }

            final Node node = cmdElement.selectSingleNode(xpath);
            if(null!=node){
                return node.getText();
            }else{
                return null;
            }
        }
        /**
         * Return true if the value at the given xpath has a property reference which matches a property-default element.
         *
         * @param xpath xpath to value
         * @return true if a property reference at the xpath location matches a property-default element
         */
         boolean  hasPropertyDefault(final String xpath) {
            String test = matchPropertyPattern(xpath);
            if (null != test && null != loadDefaults().get(test)) {
                return true;
            }
            return false;
        }
        /**
         * Return true if the value at the xpath is a property reference
         * @param xpath xpath to value
         * @return True if the value at the xpath is a property reference
         */
         boolean  hasPropertyValue(final String xpath) {
            return null!=matchPropertyPattern(xpath);
        }

        public String getSortKeyAttribute() {
            if (null == sortKeyAttribute && null != cmdElement.selectSingleNode(SORTKEY_XPATH)) {
                sortKeyAttribute = matchDefaultedAttributeName(SORTKEY_XPATH);
            }
            return sortKeyAttribute;
        }

        public String getDispatchStrategyAttribute() {

            if (null == dispatchStrategyAttribute && null != cmdElement.selectSingleNode(STRATEGY_XPATH)) {
                dispatchStrategyAttribute = matchDefaultedAttributeName(STRATEGY_XPATH);
            }
            return dispatchStrategyAttribute;
        }

        public String getDispatchOptionsAttribute() {
            if (null == dispatchOptionsAttribute && null != cmdElement.selectSingleNode(OPTIONS_XPATH)) {
                dispatchOptionsAttribute = matchDefaultedAttributeName(OPTIONS_XPATH);
            }
            return dispatchOptionsAttribute;
        }

        public String getResourceNameAttribute() {

            if (null == resourceNameAttribute && null != cmdElement.selectSingleNode(RESOURCENAME_XPATH)) {
                resourceNameAttribute = matchDefaultedAttributeName(RESOURCENAME_XPATH);
            }
            return resourceNameAttribute;
        }

        public String getResourceTypeAttribute() {
            if (null == resourceTypeAttribute && null != cmdElement.selectSingleNode(RESOURCETYPE_XPATH)) {
                resourceTypeAttribute = matchDefaultedAttributeName(RESOURCETYPE_XPATH);
            }
            return resourceTypeAttribute;
        }

        public String getResourceOrderAttribute() {
            if (null == resourceOrderAttribute && null != cmdElement.selectSingleNode(RESOURCEORDER_XPATH)) {
                resourceOrderAttribute = matchDefaultedAttributeName(RESOURCEORDER_XPATH);
            }
            return resourceOrderAttribute;
        }

        public String getThreadCountAttribute() {
            if (null == threadCountAttribute && null != cmdElement.selectSingleNode(DISPATCH_THREADCOUNT_XPATH)) {
                threadCountAttribute = matchDefaultedAttributeName(DISPATCH_THREADCOUNT_XPATH);
            }
            return threadCountAttribute;
        }

    }

    private static class CLIOption implements ICLIOptionCore {
        private Element optElement;
        private String name;
        private String description;
        private String parameter;
        private String defaultproperty;
        private String defaultValue;
        public CLIOption(Element optElement) {
            this.optElement = optElement;
        }

        public String getName() {
            if(null==name) {
                name = optElement.attribute("parameter").getText();
            }
            return name;
        }

        public boolean isStringType() {
            return null== optElement.attributeValue("type") || "string".equals(optElement.attributeValue("type"));
        }
        public String getDescription(){
            if(null==description && null!=optElement.attribute("description")) {
                description = optElement.attribute("description").getText();
            }
            return description;
        }
        public boolean isRequired() {
            return null != optElement.selectSingleNode("@required") && "true".equals(optElement.selectSingleNode(
                    "@required").getText());
        }

        public String getDefaultProperty() {
            if (null == defaultproperty && null != optElement.attribute("defaultproperty")) {
                defaultproperty = optElement.attribute("defaultproperty").getText();
            }
            return defaultproperty;
        }
        public String getDefaultValue() {
            if (null == defaultValue && null != optElement.attribute("default")) {
                defaultValue = optElement.attribute("default").getText();
            }
            return defaultValue;
        }
    }

    private static class Module implements IModuleCore {
        private Element modElement;
        private List commands;
        private String name;
        private String description;
        private String supertype;
        private String loggerName = null;
        private int proximityConstraint = 0;
        private String directionConstraint = null;
        private String notifyEmail = null;
        private boolean notifyOnFailure = false;
        private String xformsDir = null;
        private HashMap cmdNamesMap ;

        public Module(Element elem) {
            this.modElement = elem;
        }
        public String getName(){
            if(null==name && null!=modElement.attributeValue("name")) {
                name = modElement.attributeValue("name");
            }
            return name;
        }

        public Collection getCommands() {
            if (null == commands) {
                ArrayList commands = new ArrayList();
                for (Iterator i = modElement.selectNodes("commands/command").iterator(); i.hasNext();) {
                    Element o = (Element) i.next();
                    commands.add(new Command(o));
                }
                this.commands = commands;

            }
            return commands;
        }

        public String getDescription() {
            if(null==description && null!=modElement.selectSingleNode("description")) {
                description = modElement.selectSingleNode("description").getStringValue();
            }
            return description;
        }

        public String getXformsDir() {
            if(null==xformsDir && null!=modElement.selectSingleNode("command-settings/template-directory")) {
                xformsDir = modElement.selectSingleNode("command-settings/template-directory").getText();
            }
            return xformsDir;
        }

        public boolean isNotifyOnFailure() {
            return null != modElement.selectSingleNode("command-settings/notification/@notify") && "true".equals(
                    modElement.selectSingleNode("command-settings/notification/@notify").getText());
        }

        public String getNotifyEmail() {
            if (null == notifyEmail && null != modElement.selectSingleNode("command-settings/notification/email")) {
                notifyEmail = modElement.selectSingleNode("command-settings/notification/email").getText();
            }
            return notifyEmail;
        }

        public String getDirectionConstraint() {
            if (null == directionConstraint && null != modElement.selectSingleNode(
                    "command-settings/dependency-view")) {
                boolean parents = null != modElement.selectSingleNode("command-settings/dependency-view/@parents")
                                  && "true".equals(
                        modElement.selectSingleNode("command-settings/dependency-view/@parents").getText());
                boolean child = null != modElement.selectSingleNode("command-settings/dependency-view/@children")
                                && "true".equals(
                        modElement.selectSingleNode("command-settings/dependency-view/@children").getText());
                directionConstraint = child && parents ? SharedConstants.BIDIRECTIONAL
                                      : child ? SharedConstants.INTERNAL : SharedConstants.EXTERNAL;
            }
            return directionConstraint;
        }

        public int getProximityConstraint() {
            if ( proximityConstraint <=0&& null != modElement.selectSingleNode(
                    "command-settings/dependency-view/@proximity")) {
                try {
                    proximityConstraint = Integer.parseInt(modElement.selectSingleNode(
                            "command-settings/dependency-view/@proximity")
                            .getText());
                } catch (NumberFormatException e) {

                }
            }
            return proximityConstraint;
        }

        public String getLoggerName() {
            if(null==loggerName && null!=modElement.selectSingleNode("command-settings/logger/@name")) {
                loggerName = modElement.selectSingleNode("command-settings/logger/@name").getText();
            }
            return loggerName;
        }

        public String getCommandNameForUri(String cmdUri) {
            if(null==cmdNamesMap) {
                cmdNamesMap = new HashMap();
                for (Iterator i = getCommands().iterator(); i.hasNext() ;) {
                    Command command = (Command) i.next();
                    cmdNamesMap.put(command.getMaprefUri(), command.getName());
                    if(command.getWorkflowCommands()!=null){
                        for (Iterator j = command.getWorkflowCommands().iterator(); j.hasNext() ;) {
                            String uri = (String) j.next();
                            String cmd = uri.substring(uri.lastIndexOf("#") + 1);
                            if(cmd.indexOf("/")>0) {
                                cmd = cmd.substring(cmd.indexOf("/")+1);
                            }
                            cmdNamesMap.put(uri, cmd);
                        }
                    }
                }
            }
            return (String) cmdNamesMap.get(cmdUri);
        }

        public String getSupertype() {
            if(null==supertype && null!=modElement.selectSingleNode("supertype/typereference/@name")) {
                supertype = modElement.selectSingleNode("supertype/typereference/@name").getStringValue();
            }
            return supertype;
        }
    }

    public static  void appendWorkflowExecution(Element handler, ICommandCore cmd, IModuleCore m) throws
                                                                                    TypeXMLHandlerGeneratorException {
        Element controller = (Element) handler.selectSingleNode("controller");
        if (null == controller) {
            handler.clearContent();
            handler.addComment("auto generated: begin ");
            controller = handler.addElement("controller");
            handler.addComment("auto generated: end ");
        } else {
            controller.clearContent();
        }
        Element exec = controller.addElement("execute");
        Element ctx = exec.addElement("context");
        /*
        <context project="${context.project}"
        resourceType="${context.type}"
        resourceName="${context.name}"/>
        */
        ctx.addAttribute("project", "${context.project}")
            .addAttribute("resourceType", "${context.type}")
            .addAttribute("resourceName", "${context.name}");
        /*
        <workflow name="Restart">
            <errorhandler>
                <mail from="${framework.admin.email}" replyto="do-not-reply@${framework.node.hostname}"
		  mailhost="${framework.email.relayhost}" mailport="${framework.email.mailport}"
		  tolist="user@domain"
		  subject="[${context.type}:${context.name} @ ${framework.node.hostname}] ${command.name} - ERROR"
		  user="${framework.email.user}" password="${framework.email.password}"
		  messagefile="${modules.dir}/Deployment/templates/notice.html" messagemimetype="text/html"
		  files="${command.log.file}"
		  />
                <prompt message="Continue to next command "/>
                <command name="Status"/>
                <report
                    success="false"
                    resourcetype="${context.type}"
                    resourcename="${context.name}"
                    module="${module.name}"
                    maprefuri="${context.mapref-uri}"
                    author="${context.user}"
                    projectname="${context.project}"
                    command="${command.name}">...</report>
                 <fail>...</fail>
            </errorhandler>
            <tasksequence>
                <echo level="info">running command: Stop</echo>
                <controller>
                    <execute>
                        <context project="${context.project}"
                        resourceType="${context.type}"
                        resourceName="${context.name}"/>
                        <command name="Stop"/>
                    </execute>
                </controller>
            </tasksequence>
        </workflow>
        */
        Element wflow = exec.addElement("workflow");
        wflow.addAttribute("name", cmd.getName());
        HashMap moduleCmds = new HashMap();
        if(null!= m.getCommands()){
            for (Iterator i = m.getCommands().iterator(); i.hasNext();) {
                ICommandCore c = (ICommandCore) i.next();
                moduleCmds.put(c.getMaprefUri(), c);
            }
        }
        if (cmd.getThreadCount() > 1) {
            int tcvalue = cmd.getThreadCount();
            //limit the threadcount to the number of workflow commands if the threadcount is larger than that.
            tcvalue = tcvalue > cmd.getWorkflowCommands().size() ? cmd.getWorkflowCommands().size() : tcvalue;
            wflow.addAttribute("threadcount", new Integer(tcvalue).toString());
        }
        appendErrorSuccessHandler(cmd,wflow,moduleCmds, controller.getDocument());

        Element tseq = wflow.addElement("tasksequence");
        boolean isstaticcmd = cmd.isStaticAccess();

        int cnt = 1;
        int nCmds = cmd.getWorkflowCommands().size();

        for (Iterator i = cmd.getWorkflowCommands().iterator(); i.hasNext();) {
            String wfCmdUri = (String) i.next();
//            if (moduleCmds.containsKey(wfCmdUri)) {
//        for (Iterator i = cmd.getWorkflowCommands().keySet().iterator(); i.hasNext();) {
//            Element wfCmdEl = (Element) cmd.getWorkflowCommandsMap().get(wfCmdUri);
            String wfCmdName;
            if (moduleCmds.containsKey(wfCmdUri)) {
                ICommandCore wfCmd = (ICommandCore) moduleCmds.get(wfCmdUri);
                wfCmdName = wfCmd.getName();
            }else {
                wfCmdName = wfCmdUri.substring(wfCmdUri.lastIndexOf("#") + 1);
            }

            // wfCommandName and wfModuleName are used as values inside the generated XML
            final String wfCommandName;
            final String wfModuleName;
            final int idx = wfCmdName.indexOf("/");
            if(idx >0) {
                wfCommandName = wfCmdName.substring(idx + 1);
                wfModuleName = wfCmdName.substring(0,idx);
            }else{
                wfCommandName = wfCmdName;
                wfModuleName = "${context.module}";
            }

            tseq.addComment(" ** Initialize the "+wfCommandName+".argline to an empty string  ");
            Element cmdArg = tseq.addElement("property");
                    cmdArg.addAttribute("name",wfCommandName+".argline");
                    cmdArg.addAttribute("value","");

            if (cmd.isCommandlineOptionsEnabled()) {
                tseq.addComment(" ** Set the "+wfCommandName+".argline value to the option list supported by " + wfCommandName);                
                Element copyopttask = tseq.addElement("copy-opts")
                        .addAttribute("resultproperty",wfCommandName+".argline")
                        .addAttribute("override","true")
                        .addAttribute("opts",formatOptionPropertyNames(cmd));
                copyopttask.addElement("to").addElement("command").addAttribute("name",wfCommandName);
            }
            tseq.addElement("echo").addAttribute("level", "info")
                    .addText("begin workflow command (" + cnt + "/" + nCmds + ") -> "
                            + "\"" + wfCommandName + " ${"+wfCommandName+".argline}\" ...");

            Element cmdExec = tseq.addElement("controller").addElement("execute");
            /*
            <controller>
            <execute>
                <context/>
                <command name="ps" module="shellutil" project="${context.project}"/> 
            </execute>
            </controller>
             */
            if(isstaticcmd){
                cmdExec.addElement("context");
                Element cmdEl = cmdExec.addElement("command");
                final int i1 = wfCmdName.indexOf("/");
                if(i1 >0) {
                    String newWfCmdName = wfCmdName.substring(i1 + 1);
                    String wfCmdModuleName = wfCmdName.substring(0,i1);
                    cmdEl.addAttribute("name", newWfCmdName);
                    cmdEl.addAttribute("module", wfCmdModuleName);
                }else{
                    cmdEl.addAttribute("name", wfCmdName);
                    cmdEl.addAttribute("module", "${context.module}");
                }

                cmdEl.addAttribute("project", "${context.project}");
            }else{
                cmdExec.addElement("context")
                    .addAttribute("project", "${context.project}")
                    .addAttribute("resourceType", "${context.type}")
                    .addAttribute("resourceName", "${context.name}")
                        .addAttribute("ignoremalformed","true");
                Element cmdEl = cmdExec.addElement("command");
                final int i1 = wfCmdName.indexOf("/");
                if (i1 > 0) {
                    String newWfCmdName = wfCmdName.substring(i1 + 1);
                    String wfCmdModuleName = wfCmdName.substring(0, i1);
                    cmdEl.addAttribute("name", newWfCmdName);
                    cmdEl.addAttribute("module", wfCmdModuleName);
                }else{
                    cmdEl.addAttribute("name", wfCmdName);
                    cmdEl.addAttribute("resolvemodule","true");
                }
            }
            //
            // <arg line="${passed.argline}"/>
            cmdExec.addElement("arg").addAttribute("line", "${"+wfCommandName+".argline}");

            tseq.addElement("echo").addAttribute("level", "info")
                    .addText("end workflow command (" + cnt + "/" + nCmds + ") -> "
                             + "\"" + wfCommandName + " ${"+wfCommandName+".argline}\"");

            cnt++;
        }

    }

    /**
     * TODO: If cmd does not have any options, perhaps an empty String should be returned          
     */
    public static String formatOptionPropertyNames(ICommandCore cmd) {
        final StringBuffer sb = new StringBuffer();
        int cnt = 0;
        for (Iterator i = cmd.getCommandlineOptions().iterator(); i.hasNext();) {
            final ICLIOptionCore option = (ICLIOptionCore) i.next();
            sb.append(option.getName());
            if (cnt < cmd.getCommandlineOptions().size() - 1) {
                sb.append(",");
            }
            cnt++;
        }
        return sb.toString();
    }

    public static void writeMailElement(final Element elem,
                                  final String tolist, final String subject, final String messagefile,
                                  final boolean didSucceed) {
        if (null==elem) throw new IllegalArgumentException("Input document element was null");
        Element cntProp = (Element) elem.selectSingleNode("property[@name='notify.message']");
        if (null == cntProp) {
            cntProp = elem.addElement("property");
            cntProp.addAttribute("name", "notify.message");
            if (didSucceed) {
                cntProp.addAttribute("value", subject);
            } else {
                cntProp.addAttribute("value", "${workflow.exception.message}");
            }
        }
        Element email = elem.addElement("mail");
        email.addAttribute("from", "${framework.email.from}");
        email.addAttribute("replyto", "${framework.email.replyto}");
        email.addAttribute("mailhost", "${framework.email.mailhost}");
        email.addAttribute("mailport", "${framework.email.mailport}");
        email.addAttribute("replyto", "${framework.email.replyto}");
        email.addAttribute("user", "${framework.email.user}");
        email.addAttribute("password", "${framework.email.password}");
        email.addAttribute("ssl", "${framework.email.ssl}");
        System.out.println("Adding tolist, subject and message file attributes");
        email.addAttribute("tolist", tolist);
        email.addAttribute("subject", subject);
        email.addAttribute("messagefile", messagefile);
        if (null!=messagefile) {
            email.addAttribute("messagemimetype",
                    messagefile.endsWith("html") ? "text/html" : "text/plain");
        }
        email.addAttribute("files", "${command.log.file}");
        email.addAttribute("failonerror", "${framework.email.failonerror}");
    }
}
