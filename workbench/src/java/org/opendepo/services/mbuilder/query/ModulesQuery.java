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
 * InheritanceQuery.java
 * 
 * User: greg
 * Created: Jun 28, 2004 4:14:47 PM
 * $Id: ModulesQuery.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.mbuilder.query;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.mbuilder.vocabulary.Modules;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;


/**
 * ModulesQuery gets the list of all modules in the Model.
 * 
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class ModulesQuery extends RdfQuery {
    private String superUri;
    /**
     * Create the ModulesQuery.
     * @param strat the map strat
     * @param model the RDFS model
     */
    public ModulesQuery(ModuleMapStrategy strat, Model model) {
        super(strat, model);
    }
    /**
     * Create the ModulesQuery.  Search for all submodules of the given uri.
     * @param strat  the map strat
     * @param model the RDFS model
     * @param superModuleUri URI of the super module.
     */
    public ModulesQuery(ModuleMapStrategy strat, Model model, String superModuleUri){
        this(strat, model);
        this.superUri = superModuleUri;
    }

    public QueryBuilder getQueryBuilder() {
        QueryBuilder qb = QueryBuilder.newQuery();

        qb.select("?uri")
                .where("?uri", RDF.type, RDFS.Class)
                .where("?uri", Types.order, Modules.Module)
                ;


        return qb;
    }

    // Get the queryString
    public String getQueryString() {
        return getQueryBuilder().toString();
    }

    /**
     * @return Collection of ModuleRef instances.
     *
     * @throws org.opendepo.depo.DepoException
     *
     */
    public Collection exec() throws MbuilderException {
        ArrayList al = new ArrayList();
        if(superUri==null){
            QueryResults qs = performQuery();
            while (qs.hasNext()) {
                ResultBinding rb = (ResultBinding) qs.next();
                String uri = ((Resource) ((RDFNode) rb.get("uri")).as(Resource.class)).getURI();

                al.add(uri);
            }
            return al;
        }else{
            //perform loop query.
            al.add(superUri);
            for(int i=0;i<al.size();i++){
                String uri = (String) al.get(i);
                Resource res = getModel().getResource(uri);
                ResIterator sti = getModel().listSubjectsWithProperty(RDFS.subClassOf,res);
                while(sti.hasNext()){
                    Resource stm = sti.nextResource();
                    if(null!=stm.getURI()){
                        al.add(stm.getURI());
                    }
                }
            }
            return al;

        }
    }
}
