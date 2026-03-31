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

//
// $Id: WorkbenchProjectsQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.hp.hpl.jena.vocabulary.XSD;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.WorkbenchProjDesc;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;


/**
 * Query the Workbench model to list the properties of a certain Project, or
 * of all projects.
 *
 * @author Greg Schueler
 * @version $Revision: 8167 $
 */

public class WorkbenchProjectsQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(WorkbenchProjectsQuery.class.getName());

    private String projectName;
    private String  wbBaseURI;

    /**
     * Create the query.
     *
     * @param wkbench     the workbench model
     * @param projectName an optional project name to search for.  may be null to
     *                    retrieve all projects
     */
    public WorkbenchProjectsQuery(Model wkbench, String projectName, String wbBaseURI) {
        super(null, wkbench);
        this.projectName = projectName;
        this.wbBaseURI=wbBaseURI;
    }

    // Query string constructor
    public String getQueryString() {
        QueryBuilder qb = new QueryBuilder();
        qb.select(new String[]{
            "?projUri",
            "?objModelName",
            "?typeModelName",
            "?xformModelName",
            "?mapModelName",
            "?groupName",
            "?projDesc",
            "?projName"
        });
        qb.where(KM.WorkbenchInst, KM.project, "?projUri")
                .whereIf(projectName != null,
                         "?projUri", RDFS.label, projectName)
                .where("?projUri", RDF.type, KM.Project)
                .where("?projUri", RDFS.label, "?projName")
                .where("?projUri", KM.objects_model_name, "?objModelName")
                .where("?projUri", KM.types_model_name, "?typeModelName")
                .where("?projUri", KM.xforms_model_name, "?xformModelName")
                .where("?projUri", KM.map_model_name, "?mapModelName")
                .where("?projUri", KM.group_name, "?groupName")
                .where("?projUri", KM.project_description, "?projDesc")

                ;
        qb.using("d", KM.getURI())
                .using("rdf", RDF.getURI())
                .using("rdfs", RDFS.getURI())
                .using("a", "http://protege.stanford.edu/system#");

        logger.debug("template query string set to:\n" + qb.toString());
        applyFilters(qb, "?projUri");
        return qb.toString();
    }

    /**
     * Returns a collection of {@link org.opendepo.depo.map.WorkbenchProjDesc}
     * instances.
     */
    public synchronized Collection exec() {
        HashMap hashmap = new HashMap();
        Query query = new Query(getQueryString());
        query.setSource(getModel());
        QueryExecution qe = new QueryEngine(query);
        QueryResults results = qe.exec();
        for (; results.hasNext();) {
            ResultBinding res = (ResultBinding) results.next();
            Resource proj = ((Resource) ((RDFNode) res.get("projUri")).as(Resource.class));
            String projUri = proj.getURI();
            Literal objModelName = ((Literal) ((RDFNode) res.get("objModelName")).as(Literal.class));
            Literal typeModelName = ((Literal) ((RDFNode) res.get("typeModelName")).as(Literal.class));
            Literal xformModelName = ((Literal) ((RDFNode) res.get("xformModelName")).as(Literal.class));
            Literal mapModelName = ((Literal) ((RDFNode) res.get("mapModelName")).as(Literal.class));
            Literal groupName = ((Literal) ((RDFNode) res.get("groupName")).as(Literal.class));
            Literal projDesc = ((Literal) ((RDFNode) res.get("projDesc")).as(Literal.class));
            Literal projName = ((Literal) ((RDFNode) res.get("projName")).as(Literal.class));
            HashMap projmap = new HashMap();
            projmap.put("projUri", projUri);
            projmap.put("objModelName", objModelName.toString());
            projmap.put("typeModelName", typeModelName.toString());
            projmap.put("xformModelName", xformModelName.toString());
            projmap.put("mapModelName", mapModelName.toString());
            projmap.put("groupName", groupName.toString());
            projmap.put("projDesc", projDesc.toString());
            projmap.put("projName", projName.toString());
            if(!proj.hasProperty(KM.project_base_ns)){
                projmap.put("baseNamespaceURI", wbBaseURI);
            }else{
                projmap.put("baseNamespaceURI", proj.getProperty(KM.project_base_ns).getString());
            }
            //add the project patch version if it exists
            if(getModel().contains(proj,KM.project_patch_version,(RDFNode)null)){
                Statement sm = getModel().getProperty(proj, KM.project_patch_version);
                RDFNode ob = sm.getObject();
                if(ob.canAs(Literal.class)){
                    Literal l = (Literal) ob.as(Literal.class);
                    if(XSD.xfloat.getURI().equals(l.getDatatypeURI())){
                        projmap.put("patchVersion", new Float(l.getFloat()));
                    }
                }
            }
            // create a new instance
            hashmap.put(projName.toString(), new hashMapProjDesc(projmap));
            logger.debug("found project: " + projName.toString());
        }

        //return (Collection) hashmap.values();
        return nameSort(hashmap);

    }

    private static Collection nameSort(HashMap hm) {
        ArrayList l = new ArrayList();
        ArrayList names = new ArrayList(hm.keySet());
        java.util.Collections.sort(names);
        for (Iterator i = names.iterator(); i.hasNext();) {
            l.add(hm.get(i.next()));
        }
        return l;
    }

    private static class hashMapProjDesc implements WorkbenchProjDesc {
        HashMap map;

        public hashMapProjDesc(HashMap hm) {
            this.map = hm;
        }

        public String getName() {
            return (String) map.get("projName");
        }

        public String getGroup() {
            return (String) map.get("groupName");
        }

        public String getMapModel() {
            return (String) map.get("mapModelName");
        }

        public float getPatchVersion() {
            return null == map.get("patchVersion") ? 0.0f :
                   ((Float) map.get("patchVersion")).floatValue();
        }

        public String getObjectModel() {
            return (String) map.get("objModelName");
        }

        public String getTypeModel() {
            return (String) map.get("typeModelName");
        }

        public String getURI() {
            return (String) map.get("projUri");
        }

        public String getBaseNamespaceURI() {
            return (String) map.get("baseNamespaceURI");
        }

        public String getXformModel() {
            return (String) map.get("xformModelName");
        }

        public String getDesc() {
            return (String) map.get("projDesc");
        }

    }
}

