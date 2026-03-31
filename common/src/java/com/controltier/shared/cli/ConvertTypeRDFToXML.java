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
* TestRDF.java
* 
* User: greg
* Created: Feb 21, 2007 4:45:09 PM
* $Id: ConvertTypeRDFToXML.java 7769 2008-02-07 00:50:23Z gschueler $
*/
package com.controltier.shared.cli;

import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.controltier.shared.convert.TypeXMLUtility;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Date;


/**
 * ConvertTypeRDFToXML is a CLI tool for converting Type and Module RDF models to the type.xml format.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class ConvertTypeRDFToXML {
    public static void main(String[] args) throws Exception {
        String baseNs = "http://open.controltier.com/base";
        if(null==args || args.length<3 ) {
            System.err.println(ConvertTypeRDFToXML.class.getName()+": Converts type/module RDF files to the type.xml format, using a base Namespace URI.\n"
                               + "By default, the base namespace URI is: "+baseNs);
            System.err.println("Usage: <type.rdf> <module.rdf> <output.xml> [Namespace Base URI]");
            System.exit(2);
        }
        File f = new File(args[0]);
        File f2 = new File(args[1]);
        if(args.length>3) {
            baseNs = args[3];
        }
        Model types = ModelFactory.createDefaultModel();
        Model modules = ModelFactory.createDefaultModel();
        types.read(new FileInputStream(f), f.toURL().toString(), args[0].endsWith(".n3") ? "N3" : "RDF/XML");
        modules.read(new FileInputStream(f2), f2.toURL().toString(), args[1].endsWith(".n3") ? "N3" : "RDF/XML");
        Document doc = new TypeXMLUtility(baseNs+"/Modules#",
                                          baseNs +"/Types#",
                                          baseNs +"/Modules/Commands#").convertTypeModel(types,
                                                                                           modules);
        doc.content().add(0, DocumentHelper.createComment("\ntype-xml.generated.date: " + (new Date()) + "\n"
                                                          + "type-xml.generator.class: " + ConvertTypeRDFToXML.class.getName()+"\n"
                                                          + "type-xml.author: $"+"Author$\n"
                                                          + "type-xml.id: $"+"Id$\n"
                                                          + ""));
        File f3 = new File(args[2]);
        OutputFormat format = OutputFormat.createPrettyPrint();
        XMLWriter writer = new XMLWriter(new FileOutputStream(f3), format);
        
        writer.write(doc);
        writer.flush();
    }
}
