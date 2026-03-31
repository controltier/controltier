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


import com.hp.hpl.jena.db.IDBConnection;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.shared.ReificationStyle;
import com.hp.hpl.jena.vocabulary.RDF;

import java.util.ArrayList;
import java.util.Iterator;


/**
 * fix a jena model in a database which contains nodes with uri "".
 */
public class FixBlankUris {
    public static final String usage =
        "Usage: java -classpath $CP [-D...] " + FixBlankUris.class.getName() + " modelname badUri [RDF format]\n\n"
        + "define these system properties on java commandline: \n"
        + "\t-Djena.db.url=jdbc:mysql://localhost:3306/workbenchdb \\\n"
        + "\t-Djena.db.user=user \\\n"
        + "\t-Djena.db.password=pass \\\n"
        + "\t-Djena.db.type=MySQL \\\n"
        + "\t-Djdbc.drivers=com.mysql.jdbc.Driver "
        ;

    public static void main(String args[]) {
        if (args.length < 1) {
            System.err.println(usage);
            System.exit(2);
        }
        String name = "default";
        String format = null;
        String informat="RDF/XML";
        String fspath=null;
        String uriToFix="";
        int c=0;
        if (args.length > c) {
            name = args[c++];
        }
        if (args.length > c) {
            uriToFix = args[c++];
        }
        if (args.length > c) {
            format = args[c++];
        }
        IDBConnection con = ModelFactory.createSimpleRDBConnection();
        ModelMaker m = ModelFactory.createModelRDBMaker(con, ReificationStyle.Convenient);
        Model mod = m.openModel(name);

        System.err.println("Looking in model for bad URI: \"" + uriToFix + "\"");
        fixDbModel(mod,uriToFix);

        System.err.println("Fixed Model: " + name);
        if (null != format) {
            System.err.println("Serializing in " + format + " format to STDOUT...");
            mod.write(System.out, format);
        }
    }


    /**
     * Fix a model containing resource with uri "".
     *
     * @param name
     *
     * @return
     */
    public static Model fixDbModel(Model mod, String uriToFix) {
        if(null==uriToFix){
            uriToFix = "";
        }
        Resource blank = mod.getResource(uriToFix);
        int bcount = 0;
        int rcount = 0;
        StmtIterator st = mod.listStatements(null, null, blank);
        ArrayList reifs = new ArrayList();
        //look for all statements with "" as the object
        while (st.hasNext()) {
            Statement x = st.nextStatement();
            System.err.println(x.toString());
            Resource subject = x.getSubject();
            if (subject.hasProperty(RDF.type, RDF.Statement)) {
                //if the subject is a reified statement, add it
                reifs.add(subject);
            }
        }
        st = mod.listStatements(null, null, blank);
        while (st.hasNext()) {
            Statement stm = st.nextStatement();
            System.err.println("removing statement: " + stm);
            //remove all found statements
            mod.remove(stm);
            bcount++;
        }

        if (mod.getReificationStyle().conceals()) {
            RSIterator rsi = mod.listReifiedStatements();
            while (rsi.hasNext()) {
                ReifiedStatement sm = rsi.nextRS();
                Statement unreif = sm.getStatement();
                if (unreif.getSubject().equals(blank) || unreif.getObject().equals(blank)
                    || uriToFix.equals(unreif.getSubject().getURI())) {

                    reifs.add(sm);

                } else {
                    RDFNode n = unreif.getObject();
                    if (n.canAs(Resource.class)) {
                        Resource pb = (Resource) n.as(Resource.class);
                        if (pb.equals(blank) || uriToFix.equals(pb.getURI())) {
                            System.err.println("found blank on second look at reification's object");
                            reifs.add(sm);
                        }

                    }
                }

            }
        }

        //clean up references to now invalid reifications
        for (Iterator i = reifs.iterator(); i.hasNext();) {
            Resource reif = (Resource) i.next();
            StmtIterator s = mod.listStatements(null, null, reif);
            //remove references to reified stmt
            while (s.hasNext()) {
                Statement sstm = s.nextStatement();
                System.err.println("removing all references to reification: " + reif);
                mod.remove(sstm);
                bcount++;
            }


            if (reif.canAs(ReifiedStatement.class)) {
                ReifiedStatement rsm = (ReifiedStatement) reif.as(ReifiedStatement.class);
                Statement sm = rsm.getStatement();
                System.err.println("removing all reifications of statement: " + sm);
                mod.removeAllReifications(sm);
                rcount++;
            }

        }

        //remove any properties assigned to "" ( not probable)
        if (mod.contains(blank, null, (RDFNode) null)) {
            Resource mblank = mod.getResource(uriToFix);
            mblank.removeProperties();
        }
        if (mod.contains(blank, null, (RDFNode) null)) {
            System.err.println("mod contains blank subject: true");
        }
        if (mod.contains(null, null, blank)) {
            System.err.println("mod contains blank object: true");
        }
        Resource mblank = mod.getResource(uriToFix);
        if (mod.contains(null, null, mblank)) {
            System.err.println("mod contains mblank object: true");

        }

        System.err.println("Removed " + rcount + " offending reifications, and " + bcount + " normal statements");

        return mod;
    }
}
