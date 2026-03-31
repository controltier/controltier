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
import com.hp.hpl.jena.rdql.*;
import java.io.*;

public class DoQuery{
    public static void main (String args[]) throws Exception{
        Model m = ModelFactory.createDefaultModel();
        //Model t = new ModelMem();
        m.read(new InputStreamReader(new FileInputStream(args[0])),"");
        //t.read(new InputStreamReader(new FileInputStream(args[1])),"");

        // merge the graphs
        //Model u = m.union(t);

        Query q = new Query("SELECT ?inst, ?name, ?instClassLabel, ?appName, ?envName\n"
        +"WHERE\n"
            +"(?inst, <rdf:type>, ?instClass),\n"
            +"(?instClass, <rdfs:subClassOf>, ?parentClass),\n"
            +"(?instClass, <rdfs:label>, ?instClassLabel),\n"
            +"(?parentClass, <rdfs:subClassOf>, <d:Module>),\n"
            +"(?inst, <d:name>, ?name),\n"
            +"(?appInst, <d:resources>, ?inst),\n"
            +"(?appInst, <d:name>, ?appName),\n"
            +"(?envInst, <d:resources>, ?appInst),\n"
            +"(?envInst, <d:name>, ?envName)\n"
        +"USING\n"
            +"d FOR <http://www.opendepo.org/DepOnt#> ,\n"
            +"rdf FOR <http://www.w3.org/1999/02/22-rdf-syntax-ns#>,\n"
            +"rdfs FOR <http://www.w3.org/2000/01/rdf-schema#> ,\n"
            +"pro FOR <http://protege.stanford.edu/system#>");
        q.setSource(m); 
        QueryEngine engine = new QueryEngine(q);
        QueryResults response = engine.exec();
        System.out.println("inst\t| name\t| instClassLabel\t| appName\t| envName");
        System.out.println("============================================");
        while(response.hasNext()){
            ResultBinding bind = (ResultBinding) response.next();
            System.out.print(bind.get("inst")+"\t|");
            System.out.print(bind.get("name")+"\t|");
            System.out.print(bind.get("instClassLabel")+"\t|");
            System.out.print(bind.get("appName")+"\t|");
            System.out.print(bind.get("envName")+"\n");
        }
        // print the graph as RDF/XML
        //u.write(new PrintWriter(System.out), "RDF/XML-ABBREV");


    }
}
