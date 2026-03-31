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
 * RefererLockedQuery.java
 * 
 * User: greg
 * Created: Mar 4, 2004 1:06:45 PM
 * $Id: RefererLockedQuery.java 8167 2008-06-03 16:33:07Z gschueler $
 */
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdf.model.ResIterator;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.InstanceRef;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.metadata.DeltaType;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.HashSet;


/**
 * RefererLockedQuery queries the model to all referers of a particular instance which have locked version histories.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8167 $
 */
public class RefererLockedQuery extends DefaultRdfQuery {
    static Logger logger = Logger.getLogger(RefererLockedQuery.class);
    InstanceRef instance = null;

    private Collection referrerUris;
    // Get the queryString
    public String getQueryString() {

        QueryBuilder qb = QueryBuilder.newQuery()
            .select("?ref")
            .where("?ref", KM.version_history, "?vh")
            .where("?vh", KM.head_revision, "?hrev")
            .where("?hrev", KM.revision_type, DeltaType.LOCK.literal());

        StringBuffer sb = new StringBuffer();
        if(null!=getReferrerUris()){
            for (Iterator i = getReferrerUris().iterator(); i.hasNext();) {
                String uri = (String) i.next();
                if(sb.length()>0){
                    sb.append(" || ");
                }
                sb.append("?ref eq <").append(uri).append(">");


            }
            qb.and(sb.toString());
        }
        applyFilters(qb, "?ref");
        return qb.toString();
    }

    private Model histMod;
    /**
     * create new RefererLockedQuery
     *
     * @param map      the map
     * @param model    the model
     * @param instance the instance to search for
     */
    public RefererLockedQuery(ExtMap map, Model model, Model histMod, InstanceRef instance) {
        super(map, model);
        this.histMod = histMod;
        this.instance = instance;
    }

    /**
     * Perform the query and return a collection of InstanceRef objects pointing to referers which have locked version
     * histories.
     *
     * @return
     *
     * @throws DepoException
     */
    public Collection exec() throws DepoException {
        ArrayList al = new ArrayList();
        logger.debug("Executing query");
        Model mod = getModel();
        Resource res = mod.getResource(instance.getMaprefUri());
        ResIterator resi = mod.listSubjectsWithProperty(Types.resources, res);
        HashSet refs=new HashSet();

        while( resi.hasNext()) {
            Resource ref = resi.nextResource();
            refs.add(ref.getURI());
        }
        if(0==refs.size()){
            return al;
        }
        setReferrerUris(refs);
        setModel(histMod);

        QueryResults qr = performQuery();
        while (qr.hasNext()) {
            ResultBinding rb = (ResultBinding) qr.next();
            Resource ref = (Resource) ((RDFNode) rb.get("ref")).as(Resource.class);
            al.add(Utility.instanceRef(ref.getURI()));
            logger.debug("Found locked referer: " + ref);
        }

        return al;
    }

    private Collection getReferrerUris() {
        return referrerUris;
    }

    private void setReferrerUris(Collection referrerUris) {
        this.referrerUris = referrerUris;
    }
}
