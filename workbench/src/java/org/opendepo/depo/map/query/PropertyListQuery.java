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
// $Id: PropertyListQuery.java 8167 2008-06-03 16:33:07Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.rdql.*;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.EntityProperty;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.HashSet;


/**
 * Query for a list of properties for with the domain of one of a list
 * of types.
 *
 */
public class PropertyListQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(PropertyListQuery.class.getName());

    // Class object we'll use to use as point of reference for query
    private Collection clses = null;

    // Constructor

    public PropertyListQuery(ExtMap map, Model model, Collection col) {
        super(map, model);
        this.clses=col;
    }

    public String getQueryString(){
        QueryBuilder qb1 = QueryBuilder.newQuery();

        qb1.select("?puri", "?label")
            .where("?puri", RDF.type, RDF.Property)
            .where("?puri", RDFS.domain, "?uri")
            .where("?puri", RDFS.label, "?label");
        StringBuffer sb = new StringBuffer();
        int c = 0;
        for(Iterator i = clses.iterator();i.hasNext();){
            ClsMapRef cls = (ClsMapRef)i.next();
            if(c!=0)
                sb.append("\n|| ");
            sb.append("?uri eq <").append(cls.getMaprefUri()).append(">");
            c++;
        }
        qb1.and(sb.toString());

        QueryBuilder qb = qb1;
        applyFilters(qb, "?puri");
        return qb.toString();
    }
    /**
     * @return a Collection containing Property instances
     */
    public synchronized Collection exec() {
        ArrayList al = new ArrayList();
        
        HashSet all = new HashSet();
        QueryResults qr = performQuery();
        while(qr.hasNext()){
            ResultBinding res = (ResultBinding) qr.next();
            Resource propRes = (Resource) res.get("puri");
            Literal label = (Literal) res.get("label");
            if(all.contains(propRes.getURI()))
                continue;
            all.add(propRes.getURI());
            // create a new cls instance
            logger.debug("found property: " + label.toString());
            al.add(new EntityProperty(getMap(),propRes.getURI(), label.getString()));
        }
        return al;
    }

}


