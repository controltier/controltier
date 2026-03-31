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
 * rdfDiff.java
 * 
 * User: greg
 * Created: Oct 27, 2005 5:03:48 PM
 * $Id: rdfDiff.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.utils;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;
import java.net.MalformedURLException;


/**
 * rdfDiff performs a simplistic "diff" between two models A and B, and writes the differences found into two output
 * models, one containing all statements "removed" from A, and one containing all statements "added" to B.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class rdfDiff {
    public static void main(final String[] args) throws MalformedURLException, FileNotFoundException {

        if (args.length < 2) {
            System.err.println("usage: rdfDiff <model1> <model2> [<removed> [<added>]]");
            System.err.println();
            System.err.println(
                "RDF language is assumed to be RDF/XML, unless the input/output file ends with \".n3\".\n"
                + "<removed> and <added> can be \"-\" to print on STDOUT.  (Or \"-.n3\" to print in N3).");
            System.exit(2);
        }
        String file1 = args[0];
        String file2 = args[1];
        String format1 = "RDF/XML";
        String format2 = "RDF/XML";

        if (file1.endsWith(".n3")) {
            format1 = "N3";
        }
        if (file2.endsWith(".n3")) {
            format2 = "N3";
        }
        File f1 = new File(file1);
        if (!f1.exists()) {
            System.err.println("File does not exist: " + file1);
            System.exit(2);
        }
        File f2 = new File(file2);
        if (!f2.exists()) {
            System.err.println("File does not exist: " + file2);
            System.exit(2);
        }


        Model model1 = ModelFactory.createDefaultModel();
        model1.read(f1.toURL().toExternalForm(), format1);

        Model model2 = ModelFactory.createDefaultModel();
        model2.read(f2.toURL().toExternalForm(), format2);

        System.out.println("Performing diff (" + file1 + " -> " + file2 + ")...");

        Model removed = model1.difference(model2);
        Model added = model2.difference(model1);
        removed.setNsPrefixes(model1.getNsPrefixMap());
        added.setNsPrefixes(model1.getNsPrefixMap());

        System.out.println(removed.size() + " Statements removed.");

        if (args.length > 2) {
            String rmfile = args[2];
            String outformat1 = "RDF/XML";
            if (rmfile.endsWith(".n3")) {
                outformat1 = "N3";
            }
            if ("-".equals(rmfile) || "-.n3".equals(rmfile)) {
                removed.write(System.out, outformat1);
            } else {
                removed.write(new FileOutputStream(new File(rmfile)), outformat1);
            }
        }
        System.out.println(added.size() + " Statements added.");
        if (args.length > 3) {
            String addedfile = args[3];
            String outformat2 = "RDF/XML";
            if (addedfile.endsWith(".n3")) {
                outformat2 = "N3";
            }

            if ("-".equals(addedfile) || "-.n3".equals(addedfile)) {
                added.write(System.out, outformat2);
            } else {
                added.write(new FileOutputStream(new File(addedfile)), outformat2);
            }
        }

    }
}
