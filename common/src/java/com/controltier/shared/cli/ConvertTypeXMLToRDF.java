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
* TestConvert.java
* 
* User: greg
* Created: Feb 20, 2007 1:05:31 PM
* $Id: ConvertTypeXMLToRDF.java 7769 2008-02-07 00:50:23Z gschueler $
*/
package com.controltier.shared.cli;

import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.controltier.shared.convert.TypeXMLUtility;
import org.dom4j.Document;
import org.dom4j.io.SAXReader;

import java.io.File;
import java.io.FileOutputStream;


/**
 * ConvertTypeXMLToRDF is a CLI tool for converting type.xml to RDF.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class ConvertTypeXMLToRDF {
    public static void main(String[] args) throws Exception {
        if (null == args || args.length < 3) {
            System.err
                .println(ConvertTypeXMLToRDF.class.getName()
                         + ": Converts type.xml format to the type/module RDF files.  RDF Format defaults to RDF/XML-ABBREV." );
            System.err.println("Usage:  <type.xml> <out-type.rdf> <out-module.rdf> [RDF Format]");
            System.exit(2);
        }
        File f = new File(args[0]);
        SAXReader reader = new SAXReader();
        Document doc = reader.read(f);
//        Model m = TypeXMLUtility.convertXMLToRDF(doc, "http://test/module#", "http://test/type#", "http://test/module/commands#");
        Model typemodel = ModelFactory.createDefaultModel();
        Model modulemodel = ModelFactory.createDefaultModel();
        TypeXMLUtility.convertXMLToRDF(doc, typemodel, modulemodel);

        File f2 = new File(args[1]);
        File f3 = new File(args[2]);
        String format = "RDF/XML-ABBREV";
        if(args.length>3) {
            format = args[3];
        }
        typemodel.write(new FileOutputStream(f2), format);
        modulemodel.write(new FileOutputStream(f3), format);
    }
}
