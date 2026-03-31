package com.controltier.shared.convert;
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
* TestTypeXMLUtility_RdfToXml.java
* 
* User: greg
* Created: Feb 28, 2007 7:33:08 PM
* $Id: TestTypeXMLUtility_RdfToXml.java 9667 2010-01-10 17:14:29Z ahonor $
*/


import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Node;
import org.dom4j.Attribute;
import org.dom4j.DocumentException;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;
import org.apache.tools.ant.filters.StringInputStream;

import java.util.*;
import java.io.OutputStream;
import java.io.IOException;


public class TestTypeXMLUtility_RdfToXml extends TestCase {
    TypeXMLUtility test1;
    Model types1;
    Model modules1;
    private static final String COMMANDNS = "http://test/command/#";
    private static final String MODULENS = "http://test/module/#";
    private static final String TYPENS = "http://test/type/#";
    private static final String N3_PREFIX = "@prefix cmd:     <" + COMMANDNS + "> .\n"
                                            + "@prefix depo:    <http://www.opendepo.org/DepOnt#> .\n"
                                            + "@prefix type:    <" + TYPENS + "> .\n"
                                            + "@prefix protege:  <http://protege.stanford.edu/system#> .\n"
                                            + "@prefix rdfs:    <http://www.w3.org/2000/01/rdf-schema#> .\n"
                                            + "@prefix rdf:     <http://www.w3.org/1999/02/22-rdf-syntax-ns#> .\n"
                                            + "@prefix module:  <" + MODULENS + "> .\n"
                                            + "@prefix dsys:    <http://www.opendepo.org/DepOnt/System#> .\n\n";

    private static final String N3_BASIC_TYPE = "type:Test\n"
                                                + "      a       rdfs:Class ;\n"
                                                + "      rdfs:comment \"blah\" ;\n"
                                                + "      rdfs:label \"Test\" ;\n"
                                                + "      rdfs:subClassOf type:Service ;\n"
                                                + "      protege:role \"concrete\" ;\n"
                                                + "      depo:order type:Service ;\n"
                                                + "      depo:uniqueInstanceNames\n"
                                                + "              \"true\" .\n"
                                                + "\n";

    private static final String TEST_XML = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                                           + "<types xmlns:module=\"" + MODULENS + "\"\n"
                                           + "      xmlns:cmd=\"" + COMMANDNS + "\"\n"
                                           + "      xmlns:type=\"" + TYPENS + "\">\n"
                                           + "<type"
                                           + "      name=\"WwwApache\"\n"
                                           + "      role=\"concrete\" \n"
                                           + "      uniqueInstances=\"true\">\n"
                                           + "  <description>WwwApache is a subtype of Apache2Httpd</description>\n"
                                           + "  <supertype>\n"
                                           + "    <typereference name=\"Apache2Httpd\"/>\n"
                                           + "  </supertype>\n"
                                           + "  <attributes>\n"
                                           + "    <attribute name=\"apache_home\"\n"
                                           + "               type-property=\"deployment-install-root\"/>\n"
                                           + "    <attribute name=\"apache_home2\"\n"
                                           + "               type-property=\"deployment-blah\"/>\n"
                                           + "    <attribute-default name=\"httpPort\" value=\"80\"/>\n"
                                           + "    <attribute-default name=\"httpPath\" value=\"/something/somewhere\"/>\n"
                                           + "  </attributes>\n"
                                           + "  <constraints>\n"
                                           + "    <allowedvalue-constraint \n"
                                           + "        enforced=\"false\"\n"
                                           + "        type-property=\"deployment-install-root\"><!--\"depo:\" prefix is implicitly default-->\n"
                                           + "        <allowedvalue value=\"/usr/local/apache\" default=\"true\"/>\n"
                                           + "        <allowedvalue value=\"/usr/local/apache2\" default=\"false\"/>\n"
                                           + "    </allowedvalue-constraint>\n"
                                           + "    <dependency-constraint kind=\"parent\"  enforced=\"false\"><!--\"parent\" == depo:referrers-->\n"
                                           + "      <allowedtypes>\n"
                                           + "          <typereference name=\"WwwApachePool\"/>\n"
                                           + "      </allowedtypes>\n"
                                           + "    </dependency-constraint>\n"
                                           + "    <dependency-constraint kind=\"child\" enforced=\"true\"><!--\"child\" == depo:resources-->\n"
                                           + "      <allowedtypes>\n"
                                           + "          <typereference name=\"HttpPort\"/><!--this declares the httpPort attribute-->\n"
                                           + "      </allowedtypes>\n"
                                           + "      <singletontypes>\n"
                                           + "          <typereference name=\"HttpPort\"/>\n"
                                           + "      </singletontypes>\n"
                                           + "    </dependency-constraint>\n"
                                           + "  </constraints>\n"
                                           + "  <commands>\n"
                                           + "    <command name=\"startService\" description=\"starts the service\"\n"
                                           + "             command-type=\"AntCommand\">\n"
                                           + "       <opts><!--this is the exact set of tags used in handlers-->\n"
                                           + "        <opt parameter=\"apache_base\" description=\"apache instance dir\" \n"
                                           + "             required=\"false\" property=\"opts.apache_base\" \n"
                                           + "             type=\"string\" default=\"/usr/local/apache2\"/>  \n"
                                           + "        <opt parameter=\"apache_home\" description=\"apache install root\" \n"
                                           + "             required=\"true\" property=\"opts.apache_home\" \n"
                                           + "             type=\"string\" default=\"/usr/local/apache2/home\"/> \n"
                                           + "      </opts> \n"
                                           + "    </command>\n"
                                           + "\n"
                                           + "    <command name=\"doBlah\" \n"
                                           + "             description=\"does blah\"\n"
                                           + "             command-type=\"Command\"\n"
                                           + "             daemonized=\"true\"\n"
                                           + "             >\n"
                                           + "        <execution-string>bash</execution-string>\n"
                                           + "         <argument-string>echo blah bloo blee</argument-string>\n"
                                           + "    </command>\n"
                                           + "\n"
                                           + "    <command name=\"doShah\" \n"
                                           + "             description=\"does shah\"\n"
                                           + "             command-type=\"WorkflowCommand\"\n"
                                           + "             error-handler-type=\"handler\"\n"
                                           + "             >\n"
                                           + "        <error-handler quiet=\"false\">\n"
                                           + "           <prompt>a prompt message</prompt>\n"
                                           + "           <command name=\"doBlah\"/>\n"
                                           + "           <notify email=\"somebody@somewhere\">\n"
                                           + "                 <subject>Blah</subject>\n"
                                           + "                 <message-file>/bleeh</message-file>\n"
                                           + "           </notify>\n"
                                           + "           <report>This is a serious error, yeahhaa.</report>\n"
                                           + "        </error-handler>\n"
                                           + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                           + "            <notify-subject>Success!</notify-subject>\n"
                                           + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                           + "        </success-handler>\n"
                                           + "        <workflow threadcount=\"3\">\n"
                                           + "            <command name=\"startService\"/>\n"
                                           + "            <command name=\"doBlah\"/>\n"
                                           + "        </workflow>\n"
                                           + "    </command>\n"
                                           + "    <command name=\"doShah2\" \n"
                                           + "             description=\"does shah\"\n"
                                           + "             command-type=\"WorkflowCommand\"\n"
                                           + "             error-handler-type=\"handler\"\n"
                                           + "             >\n"
                                           + "        <error-handler quiet=\"false\">\n"
                                           + "           <prompt>a prompt message</prompt>\n"
                                           + "           <command name=\"doBlah\"/>\n"
                                           + "           <notify email=\"somebody@somewhere\">\n"
                                           + "                 <subject>Blah</subject>\n"
                                           + "                 <message-file>/bleeh</message-file>\n"
                                           + "           </notify>\n"
                                           + "           <report>This is a serious error, yeahhaa.</report>\n"
                                           + "        </error-handler>\n"
                                           //x-test-delete="true" indicates the target document should not have the element
                                           + "        <success-handler notify-email=\"\" x-test-delete=\"true\">\n"
                                           + "            <notify-subject>Success!</notify-subject>\n"
                                           + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                           + "        </success-handler>\n"
                                           + "        <workflow threadcount=\"3\">\n"
                                           + "            <command name=\"startService\"/>\n"
                                           + "            <command name=\"doBlah\"/>\n"
                                           + "        </workflow>\n"
                                           + "    </command>\n"
                                           + "    <command name=\"doShah3\" \n"
                                           + "             description=\"does shah\"\n"
                                           + "             command-type=\"WorkflowCommand\"\n"
                                           + "             error-handler-type=\"handler\"\n"
                                           + "             >\n"
                                           + "        <error-handler quiet=\"false\">\n"
                                           + "           <prompt>a prompt message</prompt>\n"
                                           + "           <command name=\"doBlah\"/>\n"
                                           + "           <notify email=\"somebody@somewhere\">\n"
                                           + "                 <subject>Blah</subject>\n"
                                           + "                 <message-file>/bleeh</message-file>\n"
                                           + "           </notify>\n"
                                           + "           <report>This is a serious error, yeahhaa.</report>\n"
                                           + "        </error-handler>\n"
                                           //x-test-delete="true" indicates the target document should not have the element
                                           + "        <success-handler notify-email=\"yes@weeha.yo\" x-test-delete=\"true\">\n"
                                           + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                           + "        </success-handler>\n"
                                           + "        <workflow threadcount=\"3\">\n"
                                           + "            <command name=\"startService\"/>\n"
                                           + "            <command name=\"doBlah\"/>\n"
                                           + "        </workflow>\n"
                                           + "    </command>\n"
                                           + "    <command name=\"doShah4\" \n"
                                           + "             description=\"does shah\"\n"
                                           + "             command-type=\"WorkflowCommand\"\n"
                                           + "             error-handler-type=\"handler\"\n"
                                           + "             >\n"
                                           + "        <error-handler quiet=\"false\">\n"
                                           + "           <prompt>a prompt message</prompt>\n"
                                           + "           <command name=\"doBlah\"/>\n"
                                           + "           <notify email=\"somebody@somewhere\">\n"
                                           + "                 <subject>Blah</subject>\n"
                                           + "                 <message-file>/bleeh</message-file>\n"
                                           + "           </notify>\n"
                                           + "           <report>This is a serious error, yeahhaa.</report>\n"
                                           + "        </error-handler>\n"
                                           //x-test-delete="true" indicates the target document should not have the element
                                           + "        <success-handler notify-email=\"yes@weeha.yo\" x-test-delete=\"true\">\n"
                                           + "            <notify-subject>Success!</notify-subject>\n"
                                           + "        </success-handler>\n"
                                           + "        <workflow threadcount=\"3\">\n"
                                           + "            <command name=\"startService\"/>\n"
                                           + "            <command name=\"doBlah\"/>\n"
                                           + "        </workflow>\n"
                                           + "    </command>\n"
                                           + "  </commands>\n"
                                           + "  <command-settings><!--could also be called module-settings-->\n"
                                           + "    <notification notify=\"true\">\n"
                                           + "        <email>admin@domain.com</email>\n"
                                           + "    </notification>\n"
                                           + "    <template-directory>${module.dir}/templates</template-directory>\n"
                                           + "    <dependency-view parents=\"false\" children=\"true\" proximity=\"1\"/>\n"
                                           + "    <logger name=\"Apache\"/>\n"
                                           + "  </command-settings>\n"
                                           + "</type>\n"
                                           + "</types>";

    private static final String TEST_XML2 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                                            + "<types xmlns:module=\"" + MODULENS + "\"\n"
                                            + "      xmlns:cmd=\"" + COMMANDNS + "\"\n"
                                            + "      xmlns:type=\"" + TYPENS + "\">\n"
                                            + "<type"
                                            + "      name=\"Test\"\n"
                                            + "      role=\"abstract\" \n"
                                            + "      uniqueInstances=\"false\">\n"
                                            + "  <description>Test is a subtype of Apache2Httpd</description>\n"
                                            + "  <supertype>\n"
                                            + "    <typereference name=\"Apache2Httpd\"/>\n"
                                            + "  </supertype>\n"
                                            + "  <constraints>\n"
                                            + "    <allowedvalue-constraint \n"
                                            + "        enforced=\"false\"\n"
                                            + "        type-property=\"deployment-install-root\">\n"
                                            + "        <allowedvalue value=\"/usr/local/apache2\" />\n"
                                            + "    </allowedvalue-constraint>\n"
                                            + "    <dependency-constraint kind=\"parent\"  enforced=\"false\">\n"
                                            + "      <allowedtypes>\n"
                                            + "          <typereference name=\"TestPool\"/>\n"
                                            + "          <typereference name=\"TestPool2\"/>\n"
                                            + "          <typereference name=\"TestPool3\"/>\n"
                                            + "      </allowedtypes>\n"
                                            + "    </dependency-constraint>\n"
                                            + "    <dependency-constraint kind=\"child\">\n"
                                            + "      <allowedtypes>\n"
                                            + "          <typereference name=\"HttpPort\"/>\n"
                                            + "          <typereference name=\"TestMonkey\"/>\n"
                                            + "      </allowedtypes>\n"
                                            + "      <singletontypes>\n"
                                            + "          <typereference name=\"HttpPort\"/>\n"
                                            + "      </singletontypes>\n"
                                            + "    </dependency-constraint>\n"
                                            + "  </constraints>\n"
                                            + "  <commands>\n"
                                            + "    <command name=\"startService\" \n"
                                            + "             description=\"starts the service\"\n"
                                            + "             command-type=\"AntCommand\">\n"
                                            + "       <opts>\n"
                                            + "        <opt parameter=\"apache_base\" description=\"apache instance dir\" \n"
                                            + "             required=\"false\" property=\"opts.apache_base\" \n"
                                            + "             type=\"string\" default=\"/usr/local/apache2\"/>  \n"
                                            + "        <opt parameter=\"apache_home\" description=\"apache install root\" \n"
                                            + "             required=\"true\" property=\"opts.apache_home\" \n"
                                            + "             type=\"string\" default=\"/usr/local/apache2/home\"/> \n"
                                            + "        <opt parameter=\"apache_homez\" description=\"apache install root\" \n"
                                            + "             property=\"opts.apache_homez\" \n"
                                            + "             type=\"string\" default=\"/usr/local/apache2/home\"/> \n"
                                            + "        <opt parameter=\"apache_homey\" description=\"apache install root\" \n"
                                            + "             required=\"true\" \n"
                                            + "             type=\"string\"/> \n"
                                            + "        <opt parameter=\"apache_homex\" description=\"apache install root\" \n"
                                            + "             required=\"true\" /> \n"
                                            + "        <opt parameter=\"apache_homew\" description=\"apache install root\" \n"
                                            + "             required=\"true\" \n"
                                            + "             type=\"boolean\"/> \n"
                                            + "        <opt parameter=\"apache_homev\" description=\"apache install rootv\" \n"
                                            + "             required=\"true\" \n"
                                            + "             type=\"string\" defaultproperty=\"some.property.v\"/> \n"
                                            + "        <opt parameter=\"apache_homeu\" description=\"apache install rootu\" \n"
                                            + "             required=\"true\" \n"
                                            + "             type=\"string\" default=\"uvalue\" defaultproperty=\"some.property.u\"/> \n"
                                            + "      </opts> \n"
                                            + "    </command>\n"
                                            + "\n"
                                            + "    <command name=\"doBlah\" \n"
                                            + "             description=\"does blah\"\n"
                                            + "             command-type=\"Command\"\n"
                                            + "             daemonized=\"false\"\n"
                                            + "             >\n"
                                            + "        <execution-string>bash</execution-string>\n"
                                            + "         <argument-string>echo blah bloo blee</argument-string>\n"
                                            + "    </command>\n"
                                            + "\n"
                                            + "    <command name=\"doBlahZ\" \n"
                                            + "             description=\"does blahz\"\n"
                                            + "             command-type=\"Command\"\n"
                                            + "             >\n"
                                            + "        <execution-string>monkey</execution-string>\n"
                                            + "         <argument-string>potato</argument-string>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"doBlahZXY\" \n"
                                            + "             description=\"does blahz\"\n"
                                            + "             >\n"
                                            + "        <execution-string>monkey</execution-string>\n"
                                            + "         <argument-string>potato</argument-string>\n"
                                            + "    </command>\n"
                                            + "\n"
                                            + "    <command name=\"doShah\" \n"
                                            + "             description=\"does shah\"\n"
                                            + "             command-type=\"WorkflowCommand\"\n"
                                            + "             error-handler-type=\"fail\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "        <workflow threadcount=\"3\">\n"
                                            + "            <command name=\"startService\"/>\n"
                                            + "            <command name=\"doBlah\"/>\n"
                                            + "            <command name=\"potato\"/>\n"
                                            + "            <command uri=\"" + COMMANDNS + "doBlah\"/>\n"
                                            + "            <command uri=\"" + COMMANDNS + "startService\"/>\n"
                                            + "            <command uri=\"" + COMMANDNS + "elfChore\"/>\n"
                                            + "        </workflow>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"doShahZZ\" \n"
                                            + "             description=\"does shah\"\n"
                                            + "             command-type=\"WorkflowCommand\"\n"
                                            + "             error-handler-type=\"fail\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "        <workflow>\n"
                                            + "            <command name=\"startService\"/>\n"
                                            + "            <command name=\"doBlah\"/>\n"
                                            + "            <command name=\"potato\"/>\n"
                                            + "            <command uri=\"" + COMMANDNS + "doBlah\"/>\n"
                                            + "            <command uri=\"" + COMMANDNS + "startService\"/>\n"
                                            + "            <command uri=\"" + COMMANDNS + "elfChore\"/>\n"
                                            + "        </workflow>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"aDispatchCommand\" \n"
                                            + "             description=\"dispatch command with attributes\"\n"
                                            + "             command-type=\"DispatchCommand\"\n"
                                            + "             error-handler-type=\"fail\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "         <property-default property=\"opts.threadCount\" from=\"resource.attribute.attr_threadcount\"/>"
                                            + "         <property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\"/>"
                                            + "         <property-default property=\"opts.requireMatch\" from=\"resource.attribute.attr_require_match\"/>"
                                            + "         <property-default property=\"opts.sortKey\" from=\"resource.attribute.attr_sortkey\"/>"
                                            + "         <property-default property=\"opts.sortOrder\" from=\"resource.attribute.attr_sortorder\"/>"
                                            + "         <property-default property=\"opts.resourceBaseType\" from=\"resource.attribute.attr_relationtype\"/>"
                                            + "         <property-default property=\"opts.resourceName\" from=\"resource.attribute.attr_name\"/>"
                                            + "         <property-default property=\"opts.resourceType\" from=\"resource.attribute.attr_type\"/>"
                                            + "         <property-default property=\"opts.options\" from=\"resource.attribute.attr_args\"/>"
                                            + "         <dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requireMatch}\" threadcount=\"${opts.threadCount}\">"
                                            + "             <command name=\"jounce\"/>"
                                            + "             <arg line=\"${opts.options}\"/>"
                                            + "             <contexts>"
                                            + "                 <select-dependencies sortkey=\"${opts.sortKey}\" sortorder=\"${opts.sortOrder}\" relationtype=\"${opts.resourceBaseType}\">"
                                            + "                     <include type=\"${opts.resourceType}\" name=\"${opts.resourceName}\" />"
                                            + "                 </select-dependencies>"
                                            + "             </contexts>"
                                            + "        </dispatch-command>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"bDispatchCommand\" \n"
                                            + "             description=\"dispatch command with attributes and property defaults\"\n"
                                            + "             command-type=\"DispatchCommand\"\n"
                                            + "             error-handler-type=\"handler\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "         <property-default property=\"opts.threadCount\" from=\"resource.attribute.attr_threadcount\" default=\"3\"/>"
                                            + "         <property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\" default=\"nodedispatch\"/>"
                                            + "         <property-default property=\"opts.requireMatch\" from=\"resource.attribute.attr_require_match\" default=\"true\"/>"
                                            + "         <property-default property=\"opts.sortKey\" from=\"resource.attribute.attr_sortkey\" default=\"startup-rank\"/>"
                                            + "         <property-default property=\"opts.sortOrder\" from=\"resource.attribute.attr_sortorder\" default=\"descending\"/>"
                                            + "         <property-default property=\"opts.resourceBaseType\" from=\"resource.attribute.attr_relationtype\" default=\"service\"/>"
                                            + "         <property-default property=\"opts.resourceName\" from=\"resource.attribute.attr_name\" default=\"zag\"/>"
                                            + "         <property-default property=\"opts.resourceType\" from=\"resource.attribute.attr_type\" default=\"Blee\"/>"
                                            + "         <property-default property=\"opts.options\" from=\"resource.attribute.attr_args\" default=\"w x y\"/>"
                                            + "         <dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requireMatch}\" threadcount=\"${opts.threadCount}\">"
                                            + "             <command name=\"jounce\"/>"
                                            + "             <arg line=\"${opts.options}\"/>"
                                            + "             <contexts>"
                                            + "                 <select-dependencies sortkey=\"${opts.sortKey}\" sortorder=\"${opts.sortOrder}\" relationtype=\"${opts.resourceBaseType}\">"
                                            + "                     <include type=\"${opts.resourceType}\" name=\"${opts.resourceName}\" />"
                                            + "                 </select-dependencies>"
                                            + "             </contexts>"
                                            + "        </dispatch-command>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"cDispatchCommand\" \n"
                                            + "             description=\"dispatch with attributes and property defaults, and a passed-in option\"\n"
                                            + "             command-type=\"DispatchCommand\"\n"
                                            + "             error-handler-type=\"handler\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "         <property-default property=\"opts.threadCount\" from=\"resource.attribute.attr_threadcount\" default=\"3\"/>"
                                            + "         <property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\" default=\"nodedispatch\"/>"
                                            + "         <property-default property=\"opts.requireMatch\" from=\"resource.attribute.attr_require_match\" default=\"true\"/>"
                                            + "         <property-default property=\"opts.sortKey\" from=\"resource.attribute.attr_sortkey\" default=\"startup-rank\"/>"
                                            + "         <property-default property=\"opts.sortOrder\" from=\"resource.attribute.attr_sortorder\" default=\"descending\"/>"
                                            + "         <property-default property=\"opts.resourceBaseType\" from=\"resource.attribute.attr_relationtype\" default=\"service\"/>"
                                            + "         <property-default property=\"opts.resourceName\" from=\"resource.attribute.attr_name\" default=\"zag\"/>"
                                            + "         <property-default property=\"opts.options\" from=\"resource.attribute.attr_args\" default=\"w x y\"/>"
                                            + "         <dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requireMatch}\" threadcount=\"${opts.threadCount}\">"
                                            + "             <command name=\"jounce\"/>"
                                            + "             <arg line=\"${opts.options}\"/>"
                                            + "             <contexts>"
                                            + "                 <select-dependencies sortkey=\"${opts.sortKey}\" sortorder=\"${opts.sortOrder}\" relationtype=\"${opts.resourceBaseType}\">"
                                            + "                     <include type=\"${opts.param2}\" name=\"${opts.resourceName}\" />"
                                            + "                 </select-dependencies>"
                                            + "             </contexts>"
                                            + "        </dispatch-command>\n"
                                            + "        <opts>\n"
                                            + "           <opt parameter=\"param2\" description=\"the installation root\" required=\"true\" property=\"opts.param2\" type=\"string\" default=\"some default\"/>\n" 
                                            + "        </opts>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"dDispatchCommand\" \n"
                                            + "             description=\"dispatch deployments\"\n"
                                            + "             command-type=\"DispatchCommand\"\n"
                                            + "             error-handler-type=\"handler\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "         <property-default property=\"opts.threadCount\" from=\"resource.attribute.attr_threadcount\" default=\"3\"/>"
                                            + "         <property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\" default=\"nodedispatch\"/>"
                                            + "         <property-default property=\"opts.requireMatch\" from=\"resource.attribute.attr_require_match\" default=\"true\"/>"
                                            + "         <property-default property=\"opts.sortKey\" from=\"resource.attribute.attr_sortkey\" default=\"startup-rank\"/>"
                                            + "         <property-default property=\"opts.sortOrder\" from=\"resource.attribute.attr_sortorder\" default=\"descending\"/>"
                                            + "         <property-default property=\"opts.resourceName\" from=\"resource.attribute.attr_name\" default=\"zag\"/>"
                                            + "         <property-default property=\"opts.options\" from=\"resource.attribute.attr_args\" default=\"w x y\"/>"
                                            + "         <dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requireMatch}\" threadcount=\"${opts.threadCount}\">"
                                            + "             <command name=\"jounce\"/>"
                                            + "             <arg line=\"${opts.options}\"/>"
                                            + "             <contexts>"
                                            + "                 <select-deployments sortkey=\"${opts.sortKey}\" sortorder=\"${opts.sortOrder}\">"
                                            + "                     <include type=\"${opts.param2}\" name=\"${opts.resourceName}\" />"
                                            + "                 </select-deployments>"
                                            + "             </contexts>"
                                            + "        </dispatch-command>\n"
                                            + "        <opts>\n"
                                            + "           <opt parameter=\"param2\" description=\"the installation root\" required=\"true\" property=\"opts.param2\" type=\"string\" default=\"some default\"/>\n"
                                            + "        </opts>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"eDispatchCommand\" \n"
                                            + "             description=\"dispatch objects\"\n"
                                            + "             command-type=\"DispatchCommand\"\n"
                                            + "             error-handler-type=\"handler\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "         <property-default property=\"opts.threadCount\" from=\"resource.attribute.attr_threadcount\" default=\"3\"/>"
                                            + "         <property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\" default=\"nodedispatch\"/>"
                                            + "         <property-default property=\"opts.requireMatch\" from=\"resource.attribute.attr_require_match\" default=\"true\"/>"
                                            + "         <property-default property=\"opts.sortKey\" from=\"resource.attribute.attr_sortkey\" default=\"startup-rank\"/>"
                                            + "         <property-default property=\"opts.sortOrder\" from=\"resource.attribute.attr_sortorder\" default=\"descending\"/>"
                                            + "         <property-default property=\"opts.resourceName\" from=\"resource.attribute.attr_name\" default=\"zag\"/>"
                                            + "         <property-default property=\"opts.options\" from=\"resource.attribute.attr_args\" default=\"w x y\"/>"
                                            + "         <dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requireMatch}\" threadcount=\"${opts.threadCount}\">"
                                            + "             <command name=\"jounce\"/>"
                                            + "             <arg line=\"${opts.options}\"/>"
                                            + "             <contexts>"
                                            + "                 <select-objects sortkey=\"${opts.sortKey}\" sortorder=\"${opts.sortOrder}\">"
                                            + "                     <include type=\"${opts.param2}\" name=\"${opts.resourceName}\" />"
                                            + "                 </select-objects>"
                                            + "             </contexts>"
                                            + "        </dispatch-command>\n"
                                            + "        <opts>\n"
                                            + "           <opt parameter=\"param2\" description=\"the installation root\" required=\"true\" property=\"opts.param2\" type=\"string\" default=\"some default\"/>\n"
                                            + "        </opts>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"fDispatchCommand\" \n"
                                            + "             description=\"dispatch use all opt params\"\n"
                                            + "             command-type=\"DispatchCommand\"\n"
                                            + "             error-handler-type=\"handler\"\n"
                                            + "             is-static=\"true\"\n"
                                            + "             is-private=\"true\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            + "        <success-handler notify-email=\"yes@weeha.yo\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "         <property-default property=\"opts.threadCount\" from=\"resource.attribute.attr_threadcount\" default=\"3\"/>"
                                            + "         <property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\" default=\"nodedispatch\"/>"
                                            + "         <property-default property=\"opts.requireMatch\" from=\"resource.attribute.attr_require_match\" default=\"true\"/>"
                                            + "         <dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requireMatch}\" threadcount=\"${opts.threadCount}\">"
                                            + "             <command name=\"jounce\"/>"
                                            + "             <arg line=\"${opts.param1}\"/>"
                                            + "             <contexts>"
                                            + "                 <select-objects sortkey=\"${opts.param2}\" sortorder=\"${opts.param3}\">"
                                            + "                     <include type=\"${opts.param4}\" name=\"${opts.param5}\" />"
                                            + "                 </select-objects>"
                                            + "             </contexts>"
                                            + "        </dispatch-command>\n"
                                            + "        <opts>\n"
                                            + "           <opt parameter=\"param2\" description=\"the installation root\" required=\"true\" property=\"opts.param2\" type=\"string\" default=\"some default\"/>\n"
                                            + "        </opts>\n"
                                            + "    </command>\n"
                                            + "    <command name=\"gDispatchCommand\" \n"
                                            + "             description=\"dispatch use all opt params\"\n"
                                            + "             command-type=\"DispatchCommand\"\n"
                                            + "             error-handler-type=\"handler\"\n"
                                            + "             is-static=\"true\"\n"
                                            + "             is-private=\"true\"\n"
                                            + "             >\n"
                                            + "        <error-handler quiet=\"false\">\n"
                                            + "           <prompt>a prompt message</prompt>\n"
                                            + "           <command name=\"doBlah\"/>\n"
                                            + "           <notify email=\"somebody@somewhere\">\n"
                                            + "                 <subject>Blah</subject>\n"
                                            + "                 <message-file>/bleeh</message-file>\n"
                                            + "           </notify>\n"
                                            + "           <report>This is a serious error, yeahhaa.</report>\n"
                                            + "        </error-handler>\n"
                                            //x-test-delete="true" indicates the target document should not have the element
                                            + "        <success-handler notify-email=\"\" x-test-delete=\"true\">\n"
                                            + "            <notify-subject>Success!</notify-subject>\n"
                                            + "            <notify-message-file>/blah/bleoo</notify-message-file>\n"
                                            + "        </success-handler>\n"
                                            + "         <property-default property=\"opts.threadCount\" from=\"resource.attribute.attr_threadcount\" default=\"3\"/>"
                                            + "         <property-default property=\"opts.strategy\" from=\"resource.attribute.attr_strategy\" default=\"nodedispatch\"/>"
                                            + "         <property-default property=\"opts.requireMatch\" from=\"resource.attribute.attr_require_match\" default=\"true\"/>"
                                            + "         <dispatch-command strategy=\"${opts.strategy}\" requirematch=\"${opts.requireMatch}\" threadcount=\"${opts.threadCount}\">"
                                            + "             <command name=\"jounce\"/>"
                                            + "             <arg line=\"${opts.param1}\"/>"
                                            + "             <contexts>"
                                            + "                 <select-objects sortkey=\"${opts.param2}\" sortorder=\"${opts.param3}\">"
                                            + "                     <include type=\"${opts.param4}\" name=\"${opts.param5}\" />"
                                            + "                 </select-objects>"
                                            + "             </contexts>"
                                            + "        </dispatch-command>\n"
                                            + "        <opts>\n"
                                            + "           <opt parameter=\"param2\" description=\"the installation root\" required=\"true\" property=\"opts.param2\" type=\"string\" default=\"some default\"/>\n"
                                            + "        </opts>\n"
                                            + "    </command>\n"
                                            + "  </commands>\n"
                                            + "  <command-settings>\n"
                                            + "    <notification notify=\"true\">\n"
                                            + "        <email>admin@domain.com</email>\n"
                                            + "    </notification>\n"
                                            + "    <template-directory>${module.dir}/templates</template-directory>\n"
                                            + "    <dependency-view parents=\"false\" children=\"true\" proximity=\"1\"/>\n"
                                            + "    <logger name=\"Apache\"/>\n"
                                            + "  </command-settings>\n"
                                            + "</type>\n"
                                            + "</types>";


    /*
   test plan:
   1. type basics
   2. type
    */
    public void testBasics() throws TypeXMLGeneratorException {
        //Test basic rdf properties

        types1 = forN3(N3_PREFIX
                       + N3_BASIC_TYPE);
        modules1 = forN3(N3_PREFIX
                         + "module:Test\n"
                         + "          a rdfs:Class ;\n"
                         + "          rdfs:label \"Test\" ;\n"
                         + "          rdfs:comment \"blah\" ;\n"
                         + "          depo:order  depo:Module ; \n"
                         + "          .");
        Document d1 = test1.convertTypeModel(types1, modules1);
        assertNotNull(d1);
    }

    private static void writeDoc(Document d, OutputStream os) {
        OutputFormat format = OutputFormat.createPrettyPrint();
        try {
            XMLWriter writer = new XMLWriter(os, format);

            writer.write(d);
            writer.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * test the RDF to XML conversion by converting a test document to RDF and back, and comparing the source
     * with the result.
     * @throws DocumentException
     * @throws TypeXMLProcessorException
     * @throws TypeXMLGeneratorException
     */
    public void testCompareDocuments() throws DocumentException, TypeXMLProcessorException, TypeXMLGeneratorException {
        //Use test XML docs to test the RDF to XML conversion.
        //1. convert XML doc to RDF
        //2. convert RDF to XML
        //3. compare original and test docs
        {
            Model t1 = ModelFactory.createDefaultModel();
            Model m1 = ModelFactory.createDefaultModel();
            Document d1 = TestTypeXMLUtility.getDoc(TEST_XML);

            test1.convertDocument(d1, t1, m1);

            //now convert the models to a document

            Document dtest = test1.convertTypeModel(t1, m1);

//        writeDoc(dtest, System.out);

            assertNotNull(dtest);
            //compare the source document and the test
            assertEquals("DocTest 1", d1, dtest);
        }
        {
            Model t1 = ModelFactory.createDefaultModel();
            Model m1 = ModelFactory.createDefaultModel();
            Document d1 = TestTypeXMLUtility.getDoc(TEST_XML2);

            test1.convertDocument(d1, t1, m1);

            //now convert the models to a document

            Document dtest = test1.convertTypeModel(t1, m1);

//            writeDoc(dtest, System.out);

            assertNotNull(dtest);
            //compare the source document and the test
            assertEquals("DocTest 2", d1, dtest);
        }
    }

    /**
     * Compare two type.xml documents for equality.
     * There are three types of search/comparisons used:
     *  shallowTester - compares two elements from the two documents for equality in a shallow way,
     * based on attribute names and values, and text content.
     * deepTester -  compares the elements for deep equality by iterating through subelements.
     * attributeKeyXpathTester - finds an element via xpath and an attribute "key". The xpath may match multiple elements (in both
     * documents), so the key is used to match which elements to compare. This key is an attribute name, and both elements
     * in the two docs must have the same value for this attribute.  A callback mechanism is used to define how to compare the
     * elements once they are found.
     *
     * @param d1 source document
     * @param dtest result document to test the value of
     * @param message
     */
    public void assertEquals(final String message, Document d1, Document dtest) {
        /**
         * simple iteration of xpath elements that should be equal with a shallow comparison (name,attributes)
         */
        class shallowTester {
            public void test(Element esource, Element etest, String xpath) {
                assertNotNull(message + ": xpath was not found in source doc: " + xpath,
                              esource.selectSingleNode(xpath));
                assertEquals(message + ": xpath result was not element in source doc: " + xpath,
                             esource.selectSingleNode(xpath).getNodeType(),
                             Node.ELEMENT_NODE);
                Element e1 = (Element) esource.selectSingleNode(xpath);
                assertNotNull(message + ": xpath was not found in test doc: " + xpath, etest.selectSingleNode(xpath));
                assertEquals(message + ": xpath result was not element in test doc: " + xpath,
                             etest.selectSingleNode(xpath).getNodeType(),
                             Node.ELEMENT_NODE);
                Element e2 = (Element) etest.selectSingleNode(xpath);
                assertEqualsShallow(message + ": Result document is different.", e1, e2);
            }

            public void testAll(Element esource, Element etest, Collection xpaths) {
                for (Iterator i = xpaths.iterator(); i.hasNext();) {
                    String xpath = (String) i.next();
                    test(esource, etest, xpath);
                }
            }
        }
        ArrayList shallowList = new ArrayList();
        shallowList.add("."); // compare top level "types" element
        shallowList.add("type");

        //for each xpath in the list, find the element in each doc, then compare them shallowly
        new shallowTester().testAll(d1.getRootElement(), dtest.getRootElement(), shallowList);

        /**
         *simple iteration of xpath elements that should be equal with a deep comparison (name,attributes, subelements of same name)
         */
        class deepTester {
            public void test(Element esource, Element etest, String xpath) {
                assertNotNull(message + ": xpath was not found in source doc: " + xpath,
                              esource.selectSingleNode(xpath));
                assertEquals(message + ": xpath result was not element in source doc: " + xpath,
                             esource.selectSingleNode(xpath).getNodeType(),
                             Node.ELEMENT_NODE);
                Element e1 = (Element) esource.selectSingleNode(xpath);
                if ("true".equals(e1.attributeValue("x-test-delete"))) {
                    assertNull(message + ": xpath should not be found in target doc: " + xpath, etest.selectSingleNode(
                        xpath));
                    return;
                }

                assertNotNull(message + ": xpath was not found in test doc: " + xpath,
                              etest.selectSingleNode(xpath));
                assertEquals(message + ": xpath result was not element in test doc: " + xpath,
                             etest.selectSingleNode(xpath).getNodeType(),
                             Node.ELEMENT_NODE);
                Element e2 = (Element) etest.selectSingleNode(xpath);
                assertEqualsDeep(message + ": Result document is different.", e1, e2);
            }

            public void testAll(Element esource, Element etest, Collection xpaths) {

                for (Iterator i = xpaths.iterator(); i.hasNext();) {
                    String xpath = (String) i.next();
                    test(esource, etest, xpath);
                }
            }
        }
        ArrayList deepXpath = new ArrayList();
        deepXpath.add("type/description");
        deepXpath.add("type/supertype");
        deepXpath.add("type/command-settings");

        //for each xpath in the list, find the element in each doc, then compare them deeply 
        new deepTester().testAll(d1.getRootElement(), dtest.getRootElement(), deepXpath);

        /**********
         * Now compare subelements that require more logic to iterate through.
         * E.G. each command under xpath "commands/command" must be compared
         * with the command element that has the same name in the test doc.
         * We use the attributeKeyXpathTester to search for a particular xpath, such as "commands/command"
         * and a particular attribute name, such as "name".  When found in the source doc,
         * the test doc is searched for the same xpath with a matching attribute value, i.e. "commands/command[@name='commandName']
         * The two elements are then compared, using the class tester_callback to specify what kind of further
         * comparison should take place.
         */

        /**
         * callback class.  Calls back with two found elements.
         */
        abstract class tester_callback {
            public abstract void doCallback(Element e1, Element e2);
        }
        /**
         * deepCompareCallback compares the two elements using assertEqualsDeep
         */
        final tester_callback deepCompareCallback = new tester_callback() {

            public void doCallback(Element e1, Element e2) {

                assertEqualsDeep(message + ": elements differed, at path: " + e1.getUniquePath(), e1, e2);
            }
        };
        /**
         * attributeKeyXpathTester class.  This class compares two elements using an xpath expression and attribute name.  When
         * matching subelements are found, the callback is called with those subelements.
         */
        class attributeKeyXpathTester {
            /**
             * compare two elements for some kind of equality.  The first element (esource) is searched using the xpath
             * expression supplied to find a subelement, with an attribute name matching the attribute parameter. When
             * an element is found matching the pseudo-xpath expression "xpath/@attribute", then the etest element is
             * searched for "xpath" with an attribute "@attribute" with the same value as the one found in esource. if
             * they are found, then the callback is called for both elements found by "xpath", both now having matching
             * attributes named by the attribute parameter.
             *
             * @param esource
             * @param etest
             * @param xpathElement
             * @param attribute
             * @param callback
             */
            public void test(Element esource,
                             Element etest,
                             String xpathElement,
                             String attribute,
                             tester_callback callback) {
                String xpath = xpathElement + "/@" + attribute;
                String xpathcomp1 = xpathElement + "[@" + attribute + "='";
                String xpathcomp2 = "']/@" + attribute;

                List l1 = esource.selectNodes(xpath);
                List l2 = etest.selectNodes(xpath);
                assertEquals(message + ": Different number of matching xpath values: " + xpath, l1.size(), l2.size());
                for (Iterator i = l1.iterator(); i.hasNext();) {
                    Node node = (Node) i.next();
                    assertEquals(message + ": xpath result was not attribute in source doc: " + xpath,
                                 node.getNodeType(),
                                 Node.ATTRIBUTE_NODE);
                    Attribute a1 = (Attribute) node;
                    String value = a1.getValue();

                    String compare = xpathcomp1 + value + xpathcomp2;
                    Node node2 = etest.selectSingleNode(compare);
                    assertNotNull(message + ": xpath result not found in test doc: " + compare, node2);
                    assertEquals(message + ": xpath result was not element in test doc: " + compare,
                                 node2.getNodeType(),
                                 Node.ATTRIBUTE_NODE);
                    Attribute a2 = (Attribute) node2;

                    Element e1 = a1.getParent();
                    Element e2 = a2.getParent();
                    callback.doCallback(e1, e2);

                }
            }
        }

        //now test the elements of the documents using the attributeKeyXpathTester


        {
            //attributes

            String xpath = "type/attributes/attribute";
            String attribute = "name";
            //find matching type/attributes/attribute elements with the same attribute value for the @name attribute.
            //do a deepcompare of them
            new attributeKeyXpathTester().test(d1.getRootElement(),
                                               dtest.getRootElement(),
                                               xpath,
                                               attribute,
                                               deepCompareCallback);

        }
        {
            //attribute-defaults

            String xpath = "type/attributes/attribute-default";
            String attribute = "name";
            //find matching type/attributes/attribute-default elements with the same attribute value for the @name attribute.
            //do a deepcompare of them
            new attributeKeyXpathTester().test(d1.getRootElement(),
                                               dtest.getRootElement(),
                                               xpath,
                                               attribute,
                                               deepCompareCallback);

        }
        /**
         * optionAttribute_tester_callback class.
         * This tester_callback class performs a custom comparison of two elements.
         * Some attributes can be considered to have a default value if absent, and some
         * attributes can be ignored completely.
         * Also, by setting the caseInsensitive set, attributes can have their values compared case insensitively.
         * if deepCompare is set to true, then a deep compare is performed on the elements after their attributes
         * are compared.
         *
         */
        class optionAttribute_tester_callback extends tester_callback {
            private HashMap absentDefaults = new HashMap();
            private HashSet ignored = new HashSet();
            private HashSet caseInsensitive = new HashSet();
            private boolean deepCompare = false;

            /**
             * Create with no options.
             */
            public optionAttribute_tester_callback() {

            }

            /**
             * Create with a set of attributes that have default value "false" when not present.
             * @param attrs
             */
            public optionAttribute_tester_callback(Collection attrs) {
                this(attrs, "false");
            }

            /**
             * Create with a set of attributes with a specified default value when not present.
             * @param attrs the attribute names
             * @param value the default value when not present in the element
             */
            public optionAttribute_tester_callback(Collection attrs, String value) {
                for (Iterator iterator = attrs.iterator(); iterator.hasNext();) {
                    Object o = iterator.next();
                    absentDefaults.put(o, value);
                }
            }

            /**
             * Create with a default value mapping, and set of ignored attributes
             * @param attrs mapping of attribute name to default value
             * @param ignored set of ignored attribute names
             */
            public optionAttribute_tester_callback(Map attrs, HashSet ignored) {
                if (null != attrs) {
                    absentDefaults.putAll(attrs);
                }
                if (null != ignored) {
                    this.ignored = ignored;
                }
            }

            /**
             * Create with a single default attribute value
             * @param attr attribute name
             * @param value default value for attribute
             */
            public optionAttribute_tester_callback(String attr, String value) {
                absentDefaults.put(attr, value);
            }

            public void doCallback(Element e1, Element e2) {
                assertEqualsNode(message + ": elements differed, at path: " + e1.getUniquePath(), e1, e2);

                assertEquals(message + ": text differed: " + e1.getUniquePath() + ", " + e2.getUniquePath(),
                             e1.getTextTrim(),
                             e2.getTextTrim());
                List al1 = e1.attributes();
                List al2 = e2.attributes();
                int atsize1 = al1.size();
                int atsize2 = al2.size();
                for (Iterator i = absentDefaults.keySet().iterator(); i.hasNext();) {
                    String attr = (String) i.next();
                    String defaultValue = (String) absentDefaults.get(attr);

                    String def1 = e1.attributeValue(attr);
                    String def2 = e2.attributeValue(attr);
                    boolean casei = getCaseInsensitive().contains(attr);
                    if (null != def1 && null != def2) {
                        if (casei) {
                            assertEqualsIgnoreCase(
                                message + ": attributes " + attr + " were different: " + e1.getUniquePath(),
                                def1,
                                def2);
                        } else {
                            assertEquals(message + ": attributes " + attr + " were different: " + e1.getUniquePath(),
                                         def1,
                                         def2);
                        }
                    } else if (null != def1) {

                        atsize1--;
                        if (casei) {
                            assertEqualsIgnoreCase(
                                message + ": attributes " + attr + " were different: " + e1.getUniquePath(),
                                 def1, defaultValue);
                        } else {
                            assertEquals(message + ": attributes " + attr + " were different: " + e1.getUniquePath(),
                                         def1,defaultValue);
                        }
                    } else if (null != def2) {

                        atsize2--;
                        if (casei) {
                            assertEqualsIgnoreCase(
                                message + ": attributes " + attr + " were different: " + e2.getUniquePath(),
                                defaultValue, def2);
                        } else {

                            assertEquals(message + ": attributes " + attr + " were different: " + e2.getUniquePath(),
                                         defaultValue, def2);
                        }

                    }

                }
                for (Iterator i = ignored.iterator(); i.hasNext();) {
                    String attr = (String) i.next();

                    String def1 = e1.attributeValue(attr);
                    String def2 = e2.attributeValue(attr);
                    if (null != def1) {
                        atsize1--;
                    }
                    if (null != def2) {
                        atsize2--;
                    }
                }
                assertEquals(message + ": number of attributes differed: " + e1.getUniquePath() +"("+al1+" : "+al2+")", atsize1, atsize2);
                for (int i = 0; i < al1.size(); i++) {
                    Attribute a1 = (Attribute) al1.get(i);
                    Attribute a2 = e2.attribute(a1.getQName());
                    if (absentDefaults.containsKey(a1.getName()) || ignored.contains(a1.getName())) {

                        continue;
                    }
                    assertNotNull(a1);
                    assertNotNull(a2);
                    if (getCaseInsensitive().contains(a1.getName())) {
                        assertEqualsIgnoreCase(message + ": error-handler nodes", a1, a2);
                    } else {
                        assertEquals(message + ": error-handler nodes", a1, a2);
                    }
                }
                if (isDeepCompare()) {
                    assertEqualsDeep_subelements(message, e1, e2);
                }
            }

            public HashSet getIgnored() {
                return ignored;
            }

            /**
             * set the ignored attributes list
             * @param ignored
             */
            public void setIgnored(HashSet ignored) {
                this.ignored = ignored;
            }

            public HashMap getAbsentDefaults() {
                return absentDefaults;
            }

            /**
             * set the absent default attributes map
             * @param absentDefaults
             */
            public void setAbsentDefaults(HashMap absentDefaults) {
                this.absentDefaults = absentDefaults;
            }

            public HashSet getCaseInsensitive() {
                return caseInsensitive;
            }

            /**
             * set the case instensitive attributes set
             * @param caseInsensitive
             */
            public void setCaseInsensitive(HashSet caseInsensitive) {
                this.caseInsensitive = caseInsensitive;
            }

            public boolean isDeepCompare() {
                return deepCompare;
            }

            /**
             * set if deep compare should be done after attribute comparison of the elements
             * @param deepCompare
             */
            public void setDeepCompare(boolean deepCompare) {
                this.deepCompare = deepCompare;
            }
        }
        {
            //allowed-value constraints

            String xpath = "type/constraints/allowedvalue-constraint";
            String attribute = "type-property";
            //find matching type/constraints/allowedvalue-constraint elements with the same attribute value for the @type-property attribute.
            //compare the elements shallowly,
            //then do a test on the subelement "allowedvalue" keyed by "value" attribute.

            new attributeKeyXpathTester().test(d1.getRootElement(),
                                               dtest.getRootElement(),
                                               xpath,
                                               attribute,
                                               new tester_callback() {
                                                   public void doCallback(Element e1, Element e2) {
                                                       assertEqualsShallow(
                                                           message + ": elements differed, at path: " + e1.getUniquePath(),
                                                           e1,
                                                           e2);
                                                       //compare "allowedvalue" subelements keyed by "value" attribute.
                                                       //use optionAttribute_tester_callback to allow "default" attribute to use default value "false"
                                                       new attributeKeyXpathTester().test(e1, e2,
                                                                                          "allowedvalue",
                                                                                          "value",
                                                                                          new optionAttribute_tester_callback(
                                                                                              "default", "false"));

                                                   }
                                               });

        }
        {
            //dependency constraints

            String xpath = "type/constraints/dependency-constraint";
            String attribute = "kind";
            //find matching type/constraints/dependency-constraint elements with the same attribute value for the @kind attribute.
            //compare the elements shallowly, using optionAttribute_tester_callback to set default value for the "enforced" attribute
            //then do a deep test on the subelement "allowedtypes/typereference" keyed by "name" attribute.
            //then do a deep test on the subelement "allowedtypes/typereference" keyed by "uri" attribute.
            //then do a deep test on the subelement "singletontypes/typereference" keyed by "name" attribute.
            //then do a deep test on the subelement "singletontypes/typereference" keyed by "uri" attribute.
            new attributeKeyXpathTester().test(d1.getRootElement(),
                                               dtest.getRootElement(),
                                               xpath,
                                               attribute,
                                               new tester_callback() {
                                                   public void doCallback(Element e1, Element e2) {
                                                       new optionAttribute_tester_callback("enforced",
                                                                                           "false").doCallback(
                                                           e1,
                                                           e2);
                                                       new attributeKeyXpathTester().test(e1, e2,
                                                                                          "allowedtypes/typereference",
                                                                                          "name",
                                                                                          deepCompareCallback);
                                                       new attributeKeyXpathTester().test(e1,
                                                                                          e2,
                                                                                          "singletontypes/typereference",
                                                                                          "name",
                                                                                          deepCompareCallback);
                                                       new attributeKeyXpathTester().test(e1,
                                                                                          e2,
                                                                                          "allowedtypes/typereference",
                                                                                          "uri",
                                                                                          deepCompareCallback);
                                                       new attributeKeyXpathTester().test(e1,
                                                                                          e2,
                                                                                          "singletontypes/typereference",
                                                                                          "uri",
                                                                                          deepCompareCallback);
                                                   }
                                               });

        }
        {
            //dependency constraints

            String xpath = "type/commands/command";
            String attribute = "name";
            //find matching type/commands/command elements with the same attribute value for the @name attribute.

            tester_callback command_callback = new tester_callback() {
                public void doCallback(Element e1, Element e2) {

                    {
                        //1. compare the command elements shallowly, with defaults and other options

                        optionAttribute_tester_callback command_shallow
                            = new optionAttribute_tester_callback();

                        HashSet insensitive = new HashSet();
                        HashMap defaults = new HashMap();

                        insensitive.add("error-handler-type");
                        defaults.put("daemonized", "false");
                        defaults.put("command-type", "Command");
                        defaults.put("is-static", "false");
                        defaults.put("is-private", "false");

                        command_shallow.setAbsentDefaults(defaults);
                        command_shallow.setCaseInsensitive(insensitive);

                        //compare with case-insensitive "error-handler-type" attribute
                        //and default value for "daemonized" attribute, and "command-type" attribute
                        command_shallow.doCallback(e1, e2);
                    }
                    {
                        //2. find the opts/opt elements keyed by "parameter" attribute.
                        // allow defaults for "required" and "type", and ignore the "property" attribute.

                        attributeKeyXpathTester xpathTester
                            = new attributeKeyXpathTester();

                        optionAttribute_tester_callback opt_shallow = new optionAttribute_tester_callback();

                        HashMap defaults = new HashMap();
                        HashSet ignored = new HashSet();

                        defaults.put("required", "false");
                        defaults.put("type", "boolean");
                        ignored.add("property");

                        opt_shallow.setAbsentDefaults(defaults);
                        opt_shallow.setIgnored(ignored);

                        xpathTester.test(e1, e2,
                                         "opts/opt",
                                         "parameter",
                                         opt_shallow);
                    }
                    //3. for the specific command type, either "Command" or "Workflow" do...
                    final deepTester deep = new deepTester();

                    if ("Command".equals(e1.attributeValue("command-type"))) {
                        //then do a deep test on all subelements "execution-string"
                        deep.test(e1, e2, "execution-string");
                        deep.test(e1, e2, "argument-string");
                    } else if ("WorkflowCommand".equals(e1.attributeValue("command-type"))) {
                        //compare the error-handler elements deeply, allow default for quiet attribute
                        {
                            List l1 = e1.selectNodes("error-handler");
                            assertTrue(message, l1.size() <= 1);
                            List l2 = e2.selectNodes("error-handler");
                            assertTrue(message, l2.size() <= 1);
                            assertEquals(message, l1.size(), l2.size());
                            if (null != e1.element("error-handler")) {
                                Element wf1 = e1.element("error-handler");
                                Element wf2 = e2.element("error-handler");
                                optionAttribute_tester_callback eh_callback = new optionAttribute_tester_callback(
                                    "quiet",
                                    "false");
                                eh_callback.setDeepCompare(true);

                                eh_callback.doCallback(wf1, wf2);
                            }
                        }

                        //compare success-handler element deeply
                        deep.test(e1, e2, "success-handler");

                        //compare the workflow elements shallowly allow default for threadcount attribute
                        {
                            List l1 = e1.selectNodes("workflow");
                            assertTrue(message, l1.size() <= 1);
                            List l2 = e2.selectNodes("workflow");
                            assertTrue(message, l2.size() <= 1);
                            assertEquals(message, l1.size(), l2.size());
                            if (null != e1.element("workflow")) {
                                Element wf1 = e1.element("workflow");
                                Element wf2 = e2.element("workflow");
                                new optionAttribute_tester_callback("threadcount",
                                                                    "1").doCallback(wf1,
                                                                                    wf2);
                            }
                        }


                        //go through the workflow/command elements are compare each
                        //each command must have a "name" or "uri" attribute.
                        //the names must match, or the uris must match, or the URI created
                        //for one name must match the URI of the other command.

                        List l1 = e1.selectNodes("workflow/command");
                        List l2 = e1.selectNodes("workflow/command");
                        assertEquals(message
                                     + ": number of workflow subcommands differs: "
                                     + e1.getUniquePath(), l1.size(), l2.size());

                        for (int i = 0; i < l1.size(); i++) {
                            Node n1 = (Node) l1.get(i);
                            Node n2 = (Node) l2.get(i);
                            assertEqualsNode(message, n1, n2);

                            //assert they are elements
                            assertEquals(message + ": workflow/command is not an element: " + n1.getUniquePath(),
                                         n1.getNodeType(),
                                         Node.ELEMENT_NODE);
                            assertEquals(message + ": workflow/command is not an element in test doc: " + n2.getUniquePath(),
                                         n2.getNodeType(),
                                         Node.ELEMENT_NODE);

                            Element c1 = (Element) n1;
                            Element c2 = (Element) n2;

                            //either uri or name attribute required
                            assertTrue(
                                message + ": command element does not have uri or name attribute: " + e1.getUniquePath(),
                                null != c1.attribute("name") || null != c1.attribute("uri"));
                            assertTrue(message + ": command element does not have uri or name attribute in test doc: "
                                       + e2.getUniquePath(), null != c2.attribute("name") || null != c2.attribute("uri"));


                            if (null != c1.attributeValue("name")
                                && null != c2.attributeValue("name")) {
                                //if both names
                                assertEqualsDeep(message, c1, c2);
                            } else if (null != c1.attributeValue("uri")
                                       && null != c2.attributeValue("uri")) {
                                //else if both uris
                                assertEqualsDeep(message, c1, c2);
                            } else if (null != c1.attributeValue("name") && null != c2
                                .attributeValue("uri")) {
                                //if one name and one uri, compare the URI formed by the command namespace and the
                                //name against the other uri

                                String name1 = c1.attributeValue("name");
                                String uri2 = c2.attributeValue("uri");
                                assertEquals(message
                                             + ": command URIs don't match, at path: "
                                             + c1.getUniquePath(),
                                             COMMANDNS + name1, uri2);
                            } else if (null != c2.attributeValue("name") && null != c1
                                .attributeValue("uri")) {
                                //if one name and one uri, compare the URI formed by the command namespace and the
                                //name against the other uri

                                String uri1 = c1.attributeValue("uri");
                                String name2 = c2.attributeValue("name");
                                assertEquals(message
                                             + ": command URIs don't match, at path: "
                                             + c1.getUniquePath(),
                                             uri1, COMMANDNS + name2);
                            }

                        }
                    }else if ("DispatchCommand".equals(e1.attributeValue("command-type"))){
                        //compare the error-handler elements deeply, allow default for quiet attribute
                        {
                            List l1 = e1.selectNodes("error-handler");
                            assertTrue(message, l1.size() <= 1);
                            List l2 = e2.selectNodes("error-handler");
                            assertTrue(message, l2.size() <= 1);
                            assertEquals(message, l1.size(), l2.size());
                            if (null != e1.element("error-handler")) {
                                Element wf1 = e1.element("error-handler");
                                Element wf2 = e2.element("error-handler");
                                optionAttribute_tester_callback eh_callback = new optionAttribute_tester_callback(
                                        "quiet",
                                        "false");
                                eh_callback.setDeepCompare(true);

                                eh_callback.doCallback(wf1, wf2);
                            }
                        }

                        //compare success-handler element deeply
                        deep.test(e1, e2, "success-handler");

                        //compare dispatch-command element
                        final shallowTester shallow = new shallowTester();
                        shallow.test(e1, e2, "dispatch-command");
                        shallow.test(e1, e2, "dispatch-command/command");
                        shallow.test(e1, e2, "dispatch-command/arg");
                        shallow.test(e1, e2, "dispatch-command/contexts");
                        if(null!=e1.selectSingleNode("dispatch-command/select-dependencies")){
                            optionAttribute_tester_callback eh_callback = new optionAttribute_tester_callback(
                                    "source",
                                    "context");
                            eh_callback.setDeepCompare(true);

                            Element sdeps1 = e1.element("dispatch-command/select-dependencies");
                            Element sdeps2 = e2.element("dispatch-command/select-dependencies");
                            eh_callback.doCallback(sdeps1, sdeps2);
                        }else if(null != e1.selectSingleNode("dispatch-command/select-objects")){
                            deep.test(e1, e2, "dispatch-command/select-objects");
                        }else if(null != e1.selectSingleNode("dispatch-command/select-deployments")){
                            deep.test(e1, e2, "dispatch-command/select-deployments");
                        }

                        //compare all property-default elements
                        final String pdefaultxpath = "property-default";
                        final String pdefaultattr = "property";
                        final optionAttribute_tester_callback pd_callback = new optionAttribute_tester_callback(
                                "override",
                                "false");
                        pd_callback.setDeepCompare(true);
                        final optionAttribute_tester_callback pd_callback_reqmatch = new optionAttribute_tester_callback(
                                Arrays.asList("override","default"),
                                "false");
                        pd_callback_reqmatch.setDeepCompare(true);
                        HashMap tcdefaults = new HashMap();
                        tcdefaults.put("override", "false");
                        tcdefaults.put("default", "1");
                        final optionAttribute_tester_callback pd_callback_threadcount = new optionAttribute_tester_callback(tcdefaults, null);
                        pd_callback_threadcount.setDeepCompare(true);
                        new attributeKeyXpathTester().test(e1,
                                e2,
                                pdefaultxpath,
                                pdefaultattr,
                                new tester_callback(){
                                    public void doCallback(Element e1, Element e2) {
                                        if("opts.requireMatch".equals(e1.attributeValue("property"))){
                                            pd_callback_reqmatch.doCallback(e1,e2);
                                        }else if ("opts.threadCount".equals(e1.attributeValue("property"))){
                                            pd_callback_threadcount.doCallback(e1,e2);
                                        }else{
                                            pd_callback.doCallback(e1,e2);
                                        }
                                    }
                                });
                    }

                }
            };
            //perform this test against the xpath and with the callback
            new attributeKeyXpathTester().test(d1.getRootElement(),
                                               dtest.getRootElement(),
                                               xpath,
                                               attribute,
                                               command_callback);

        }

    }

    private void assertEqualsIgnoreCase(String message, String def1, String def2) {
        assertEquals(message, def1.toLowerCase(), def2.toLowerCase());
    }

    private static Model forN3(String n3) {
        Model m = ModelFactory.createDefaultModel();
        m.read(new StringInputStream(n3), null, "N3");
        return m;
    }

    public TestTypeXMLUtility_RdfToXml(String name) {
        super(name);
    }

    public static Test suite() {
        return new TestSuite(TestTypeXMLUtility_RdfToXml.class);
    }

    protected void setUp() throws Exception {
        test1 = new TypeXMLUtility();
        types1 = ModelFactory.createDefaultModel();
        modules1 = ModelFactory.createDefaultModel();
    }

    /**
     * assert that two elements are equal in a shallow comparison. The elements are compared for basic node equality,
     * trimmed text content, and attributes. The attributes are compared by name, and by number of attributes for each
     * element.
     *
     * @param message
     * @param e1
     * @param e2
     */
    public static void assertEqualsShallow(String message, Element e1, Element e2) {
        assertEqualsNode(message, e1, e2);
        assertEquals(message + ": text differed: " + e1.getUniquePath() + ", " + e2.getUniquePath(),
                     e1.getTextTrim(),
                     e2.getTextTrim());

        List al1 = e1.attributes();
        List al2 = e2.attributes();
        assertEquals(message + ": attribute content sizes were different: " + e1.getUniquePath(), al1.size(), al2.size());
        for (int i = 0; i < al1.size(); i++) {
            Attribute a1 = (Attribute) al1.get(i);
            Attribute a2 = e2.attribute(a1.getQName());
            assertNotNull(a1);
            assertNotNull(a2);
            assertEquals(message, a1, a2);
        }
    }

    /**
     * assert two elements are equal in a deep way.  Compares first in a shallow way {@link #assertEqualsShallow(String,
     *org.dom4j.Element,org.dom4j.Element)}, then iterates through the subelements. asserts that number of subelements
     * are equal. for each subelement found of the first element, compare to the single subelement of the same name from
     * the second element recursively.
     *
     * @param message
     * @param e1
     * @param e2
     */
    public static void assertEqualsDeep(String message, Element e1, Element e2) {
        assertEqualsShallow(message, e1, e2);
        List l1 = e1.elements();
        List l2 = e2.elements();
        assertEquals(message + ": element content sizes were different: " + e1.getUniquePath(), l1.size(), l2.size());
        assertEqualsDeep_subelements(message, e1, e2);
    }

    private static void assertEqualsDeep_subelements(String message, Element e1, Element e2) {
        List l1 = e1.elements();
        for (int i = 0; i < l1.size(); i++) {
            Element se1 = (Element) l1.get(i);
            Element se2 = e2.element(se1.getName());
            assertEqualsDeep(message, se1, se2);
        }
    }

    /**
     * assert two attributes are equal.  Compares basic node equality, and attribute fully qualified name and values.
     *
     * @param message
     * @param a1
     * @param a2
     */
    public static void assertEquals(String message, Attribute a1, Attribute a2) {
        assertEqualsNode(message, a1, a2);
        assertEquals(message, a1.getQualifiedName(), a2.getQualifiedName());
        assertEquals(message, a1.getValue(), a2.getValue());
    }

    /**
     * assert two attributes are equal.  Compares basic node equality, and attribute fully qualified name and values.
     *
     * @param message
     * @param a1
     * @param a2
     */
    public static void assertEqualsIgnoreCase(String message, Attribute a1, Attribute a2) {
        assertEqualsNode(message, a1, a2);
        assertEquals(message, a1.getQualifiedName(), a2.getQualifiedName());
        assertEquals(message, a1.getValue().toLowerCase(), a2.getValue().toLowerCase());
    }

    /**
     * assert two nodes are equal in basic form.  Compares the node name, and the type of nodes.
     *
     * @param message
     * @param n1
     * @param n2
     */
    public static void assertEqualsNode(String message, Node n1, Node n2) {
        assertEquals(message + ": node names were different:" + n1.getUniquePath() + ", " + n2.getUniquePath(),
                     n1.getName(),
                     n2.getName());
        assertEquals(message + ": node types were different" + n1.getUniquePath() + ", " + n2.getUniquePath(),
                     n1.getNodeTypeName(),
                     n2.getNodeTypeName());
    }

    protected void tearDown() throws Exception {
    }

    public static void main(String args[]) {
        junit.textui.TestRunner.run(suite());
    }


}