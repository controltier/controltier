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
 * $Id: InheritanceQuery.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.services.mbuilder.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.mbuilder.MbuilderException;
import org.opendepo.services.mbuilder.ModuleMapStrategy;
import org.opendepo.services.mbuilder.ModuleRef;
import org.opendepo.services.mbuilder.vocabulary.Modules;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * InheritanceQuery searches for all Modules which match a set of super modules.
 * 
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public class InheritanceQuery extends RdfQuery {
    private Collection superModules;

    /**
     * Create an InheritanceQuery.
     *
     * @param strat        The Module map access.
     * @param model        The Module model.
     * @param superModules super module URIs, Collection of String
     */
    public InheritanceQuery(ModuleMapStrategy strat, Model model, Collection superModules) {
        super(null, model);
        this.superModules = superModules;
    }

    public QueryBuilder getQueryBuilder() {
        QueryBuilder qb = QueryBuilder.newQuery();

        qb.select("?uri")
                .where("?uri", RDF.type, RDFS.Class)
                .where("?uri", Types.order, Modules.Module)
                ;

        for (Iterator i = superModules.iterator(); i.hasNext();) {
            String puri = (String) i.next();
            qb.where("?uri", RDFS.subClassOf, QueryBuilder.uri(puri));
        }


        return qb;
    }

    // Get the queryString
    public String getQueryString() {
        return getQueryBuilder().toString();
    }

    /**
     * @return Collection of ModuleRef instances.
     *
     * @throws MbuilderException
     */
    public Collection exec() throws MbuilderException {
        ArrayList al = new ArrayList();
        QueryResults qs = performQuery();
        while (qs.hasNext()) {
            ResultBinding rb = (ResultBinding) qs.next();
            final String uri = ((Resource) ((RDFNode) rb.get("uri")).as(Resource.class)).getURI();
            al.add(new ModuleRef() {
                public String getMaprefUri() {
                    return uri;
                }
            });
        }
        return al;
    }
}
