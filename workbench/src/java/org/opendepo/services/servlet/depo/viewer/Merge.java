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

//package org.opendepo.services.viewer;
package org.opendepo.services.servlet.depo.viewer;


import com.hp.hpl.jena.rdf.model.*;
import java.io.*;

public class Merge{
    public static void main (String args[]) throws Exception{
        Model m = ModelFactory.createDefaultModel();
        Model t = ModelFactory.createDefaultModel();
        m.read(new InputStreamReader(new FileInputStream(args[0])),"");
        t.read(new InputStreamReader(new FileInputStream(args[1])),"");

        // merge the graphs
        Model u = m.union(t);
                    
        // print the graph as RDF/XML
        u.write(new PrintWriter(System.out), "RDF/XML-ABBREV");


    }
}
