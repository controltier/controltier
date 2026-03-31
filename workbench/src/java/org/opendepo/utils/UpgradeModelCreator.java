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
 * UpgradeModelCreator.java
 * 
 * User: greg
 * Created: Oct 26, 2005 12:14:27 PM
 * $Id: UpgradeModelCreator.java 8007 2008-03-29 01:06:19Z gschueler $
 */
package org.opendepo.utils;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Protege;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.metadata.UpgradeConstants;

import java.io.File;
import java.io.FileOutputStream;
import java.util.*;


/**
 * UpgradeModelCreator can generate and modify the upgrade.rdf model.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8007 $
 */
public class UpgradeModelCreator {

    /**
     * comparator for sorting changesets by their version number
     */
    static Comparator changeSetVersionComparator = new Comparator() {
        public int compare(Object o, Object o1) {
            return new Float(((Resource) o).getRequiredProperty(KM.change_version_number).getFloat())
                .compareTo(new Float(((Resource) o1).getRequiredProperty(KM.change_version_number).getFloat()));
        }
    };
    /**
     * comparator for sorting changesets by their version number, in reverse
     */
    static Comparator changeSetVersionComparatorReverse = new Comparator() {
        public int compare(Object o, Object o1) {
            return new Float(((Resource) o1).getRequiredProperty(KM.change_version_number).getFloat())
                .compareTo(new Float(((Resource) o).getRequiredProperty(KM.change_version_number).getFloat()));
        }
    };
    private static void usage(){
        System.err.println(
            "usage: [-o] <file.rdf> version (\"description\" author | \"--\" ) operation targetModel ( <model.rdf> | -- ) [resourceUri] ");
        System.err.println();
        System.err.println(
            "UpgradeModelCreator can generate and modify an upgrade model.\n"
            + "-o flag as first argument will overwrite file.rdf, otherwise the new model is written to file.rdf.tmp\n"
            + "The upgrade model has a sequence of Change Sets, each with a version.  Each Change Set has a sequence\n"
            + "of Changes, each with an Operation and TargetModel, and either an input model or an input URI or both.\n"
            + "\n"
            + "Subsequent calls with the same version will append Changes to the Change Set with that version.");
    }
    public static void main(String[] args) throws Exception {
        if(args.length<6){
            usage();
            System.exit(1);
        }
        int c=0;
        boolean overwrite=false;
        if ("-o".equals(args[0])) {
            overwrite=true;
            c++;
        }

        String f = args[c++];
//        String cmd = args[c++];
        float vers = Float.parseFloat(args[c++]);
        String desc=null;
        String auth=null;

        if("--".equals(args[c])){
            c++;
            
        }else{
            desc = args[c++];
            auth = args[c++];
        }
        String operation = args[c++];
        HashSet allOps = new HashSet(Arrays.asList(UpgradeConstants.OP_SET));
        if(!allOps.contains(operation)){
            System.err.println("invalid operation: " + operation);
            System.exit(2);
        }
        String targetName = args[c++];
        HashSet targets = new HashSet(Arrays.asList(UpgradeConstants.MODEL_SET));
        if(!targets.contains(targetName)){
            System.err.println("warning: target name " + targetName + " not recognized.");
        }


        String inmodelfile = args[c++];
        String uri=null;
        if(c<args.length){
            uri = args[c++];
        }

        File ugfile = new File(f);
        Model upgrades = ModelFactory.createDefaultModel();
        upgrades.setNsPrefix("rdf", RDF.getURI());
        upgrades.setNsPrefix("rdfs", RDFS.getURI());
        upgrades.setNsPrefix("dsys", KM.getURI());
        upgrades.setNsPrefix("depo", Types.getURI());
        upgrades.setNsPrefix("prot", Protege.getURI());
        if(ugfile.exists()){
            upgrades.read(ugfile.toURL().toExternalForm());
        }
        Resource bundle=null;
        if (!upgrades.contains(KM.ProjectUpgradeBundleInst, null, (RDFNode) null)) {
            bundle = upgrades.createResource(KM.ProjectUpgradeBundleInst.getURI(), KM.ProjectUpgradeBundle);
        }else{
            bundle = upgrades.getResource(KM.ProjectUpgradeBundleInst.getURI());
        }
        Seq changesets =null;
        if(upgrades.contains(bundle,KM.change_sets,(RDFNode)null)){

            changesets = bundle.getProperty(KM.change_sets).getSeq();
        }

        Resource cset = null;
        TreeSet newChangeSetList = new TreeSet(changeSetVersionComparatorReverse);
        if(null!=changesets){
            //find existing changeset with given version number if it exists
            for(NodeIterator ni = changesets.iterator();ni.hasNext();){
                RDFNode node = ni.nextNode();
                if(node.canAs(Resource.class)){
                    Resource cres = (Resource) node.as(Resource.class);
                    if(cres.hasProperty(RDF.type,KM.ProjectUpgradeChangeSet)){
                        if(cres.hasProperty(KM.change_version_number,vers)){
                            if(null!=cset){
                                throw new Exception("Found multiple change sets with the same version number: " + vers);
                            }
                            cset=cres;
                        }
                        newChangeSetList.add(cres);
                    }
                }
            }
        }
        if(null==cset){
            //create a new changeset
            cset = upgrades.createResource(KM.ProjectUpgradeChangeSet);
            cset.addProperty(KM.change_version_number, vers);
            cset.addProperty(KM.change_version_date,
                             upgrades.createTypedLiteral(Calendar.getInstance(TimeZone.getTimeZone("GMT"))));
            cset.addProperty(KM.change_creator, auth);
            cset.addProperty(RDFS.comment, desc);
            newChangeSetList.add(cset);
        }
        //add a new Change to the changeset
        Resource change = upgrades.createResource(KM.ProjectUpgradeChange);
        change.addProperty(KM.change_operation, operation);
        change.addProperty(KM.change_target_model, targetName);
        if(null!=uri){
            Resource res = upgrades.getResource(uri);
            change.addProperty(KM.change_resource, res);
        }
        Model temp=null;
        if(null!=inmodelfile && !"--".equals(inmodelfile)){
            //load and reify the change model
            File cfile = new File(inmodelfile);
            if(!cfile.exists()){
                throw new Exception("Input model file does not exist: " + inmodelfile);
            }

            temp = ModelFactory.createDefaultModel();
            String lang = "RDF/XML";
            if(inmodelfile.endsWith(".n3")){
                lang = "N3";
            }
            temp.read(cfile.toURL().toExternalForm(), lang);

            Bag reimod = upgrades.createBag();
            for (StmtIterator stmi = temp.listStatements(); stmi.hasNext();) {
                Statement stm = stmi.nextStatement();
                Resource rstm = upgrades.getAnyReifiedStatement(stm);
                reimod.add(rstm);
            }
            change.addProperty(KM.change_model, reimod);

        }

        //add the change to the changes of the changeset
        Seq changes=null;
        if(cset.hasProperty(KM.changes)){
            changes = cset.getProperty(KM.changes).getSeq();
        }else{
            changes = upgrades.createSeq();
            cset.addProperty(KM.changes, changes);
        }
        changes.add(change);

        //create a new seq with the correctly ordered changesets
        Seq newcsets = upgrades.createSeq();
        for (Iterator i = newChangeSetList.iterator(); i.hasNext();) {
            Resource resource = (Resource) i.next();
            newcsets.add(resource);
        }
        if (bundle.hasProperty(KM.change_sets)) {
            bundle.getProperty(KM.change_sets).changeObject(newcsets);
        }else{
            bundle.addProperty(KM.change_sets, newcsets);
        }
        if(null!=changesets){
            changesets.removeProperties();
        }



        //write the upgrades model to a file
        File outfile = new File(f + (overwrite ? "" : ".tmp"));

        upgrades.write(new FileOutputStream(outfile), "RDF/XML");
        System.out.println("Upgrades model written to: " + outfile);

    }
}
