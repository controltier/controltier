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
import org.opendepo.depo.map.vocabulary.*;
import org.opendepo.depo.map.ExtKnowledgeMapFactory;
import org.opendepo.depo.map.RevNum;
import org.opendepo.depo.map.Utility;
import org.opendepo.services.metadata.*;

import java.util.*;
import java.io.*;
import java.text.DateFormat;


/**
 * Utility class to generate a schema RDF file for use as the WorkbenchSchema model based on a 
 * basic "types.rdfs" schema.  This adds the versionhistory to the types in the types.rdfs model.
 */
public class MakeWorkbenchSchema {
    private static final DateFormat dFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
    HashMap files;
    HashMap output;
    PrintStream out;
    String outForm;
    int serialInt = 0;
    Resource serialIDAssignor;
    RevisionModelStrategy rms = new RevisionModelStrategyImpl();

    /**
     */
    public MakeWorkbenchSchema(HashMap files, HashMap output, String outputformat) {
        //this.out=new PrintStream(out, true);
        this.files = files;
        this.output = output;
        this.outForm = outputformat;

    }

    static HashMap reverseMap(HashMap hm) {
        HashMap m = new HashMap();
        for (Iterator i = hm.keySet().iterator(); i.hasNext();) {
            Object o = i.next();
            m.put(hm.get(o), o);
        }
        return m;
    }

    private String getSerialID() {
        return Integer.toHexString(serialInt++).toUpperCase();
    }

    /**
     * Main method for commandline execution. <br> Arguments:<br> <ol> 
     * <li>input filename</li><li>input file rdf language [repeat "filename language" two at a time]</li> 
     * <li>"--" rdf language for output</li>
     * </ol>
     */
    public static void main(String[] args) throws Exception {
        HashMap hm = new HashMap();
        HashMap out = new HashMap();
        int i = 0;
        //files
        for (; i < args.length; i += 2) {
            if ("--".equals(args[i])) {
                break;
            }
            hm.put(args[i], args[i + 1]);
        }
        /*output files
                if(args.length>i){
                        i++;
                        for(;i<args.length;i+=1){
                                if("--".equals(args[i]))
                                        break;
                                out.put(args[i],"ignore");
                        }
                }*/
        String output = args[++i];

        new MakeWorkbenchSchema(hm, out, output).generate();
    }


    /**
     * generate the java source and write to the outputstream
     */
    public void generate() throws Exception {
        Model m;


        for (Iterator i = files.keySet().iterator(); i.hasNext();) {
            m = ModelFactory.createDefaultModel();
            Model nm = ModelFactory.createDefaultModel();
            String f = (String) i.next();
            String lang = (String) files.get(f);
            m.read(new FileInputStream(f), null, lang);
            nm.add(m);
            String pref = KM.getURI().substring(0,KM.getURI().indexOf("#"));
            StmtIterator si = m.listStatements(null, RDF.type, RDFS.Class);
            while (si.hasNext() ) {
                Statement st = si.nextStatement();

                Resource r = st.getSubject();
                rms.createNewTypeRevision(pref,
                                            nm,
                                            r,
                                            Utility.deltaContext("System", "Base type defined"),
                                            DeltaType.CREATE);
                rms.createNewTypeRevision(pref,
                                            nm, r, Utility.deltaContext("System", "Base type locked"), DeltaType.LOCK);
            }
            nm.setNsPrefix("dsys", KM.getURI());
            nm.setNsPrefix("d", Types.getURI());
            nm.setNsPrefix("rdf", RDF.getURI());
            nm.setNsPrefix("rdfs", RDFS.getURI());
            nm.setNsPrefix("protege", "http://protege.stanford.edu/system#");
            nm.write(System.out, outForm);

        }


    }

}

