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
// $Id: SubclassesTreeQuery.java 9372 2009-08-03 20:10:08Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.*;


/**
 * Quickly build a tree structure representing the subclasses from a certain base class.
 *
 * @author Alex Honor
 * @version %I%, %G%
 */

public class SubclassesTreeQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(DirectSubclassesQuery.class.getName());

    // Class object we'll use to use as point of reference for query
    private ClsMapRef cls = null;

    // Constructor
    public SubclassesTreeQuery(ExtMap map, Model model, ClsMapRef cls) {
        super(map, model);
        this.cls = Utility.clsMapRef(cls.getName(), cls.getMaprefUri());
    }


    public static ClsMapRef clsMapRef(Resource r) {
        return Utility.clsMapRef(r.getLocalName(), r.getURI());//XXX: call labelOrLocalName to be super-correct?
    }

    /**
     * returns a Collection containing one {@link java.util.Map} which contains a ClsMapRef->Map mapping for each
     * subclass of the requested base type. Each Map value contains similarly the subclasses for that type with the
     * ClsMapRef as the key value. A type with no subclasses has an empty HashMap as a value.
     *
     * @return
     */
    public synchronized Collection exec() {
        ArrayList al = new ArrayList();
        al.add(search(cls));
        return al;
    }

    /**
     * returns a  {@link java.util.Map} which contains a ClsMapRef->Map mapping for each subclass of the requested base
     * type. Each Map value contains similarly the subclasses for that type with the ClsMapRef as the key value. A type
     * with no subclasses has an empty HashMap as a value.
     *
     * @return
     */
    public synchronized HashMap execMap() {
        return search(cls);
    }

    public synchronized Collection execFlat() {
        return flatten(search(cls));
    }

    private synchronized HashMap search(ClsMapRef cls) {
        /* Go through each subClassOf relationship and
         * attach them into a tree structure 
         * each hashmap contains
         * key: ClsMapRef instance
         * value: HashMap instance (never null)
         *
         * 'all' map contains all keys.
         * This seems a lot faster than recursive
         * querying..
         */
        HashMap all = new HashMap();
        all.put(cls, new HashMap());
        Model m = getModel();
        logger.debug("begin query for " + cls.getName());
        ArrayList supersList = new ArrayList();
        supersList.add(cls);
        HashSet seenSupers = new HashSet();
        for (int i =0; i< supersList.size();i++) {
            ClsMapRef ref = (ClsMapRef) supersList.get(i);
            seenSupers.add(ref.getMaprefUri());

            StmtIterator stmi = m.listStatements(null, RDFS.subClassOf, m.getResource(ref.getMaprefUri()));

            while (stmi.hasNext()) {
                Statement stm = stmi.nextStatement();
                //logger.debug("checking statement: "+stm);
                Resource sub = stm.getSubject();
                if (!stm.getObject().canAs(Resource.class)) {
                    //logger.debug("object not resource");
                    continue;
                }
                Resource sup = stm.getResource();
                if (sup.isAnon()) {
                    //logger.debug("object is anon");
                    continue;
                }
                if (sup.equals(RDFS.Resource)) {
                    continue;
                }
                if (seenSupers.contains(sub.getURI())) {
                    continue;
                }
                if (sup.hasProperty(Types.order, Types.Command)) {
                    continue;
                }
                if(!getMap().clsExists(sub.getURI())){
                    continue;
                }

                ClsMapRef supRef = clsMapRef(sup);
                ClsMapRef subRef = clsMapRef(sub);
                Object o = all.get(supRef);
                Object x = all.get(subRef);
                HashMap supMap = null;
                HashMap subMap = null;
                if (null != o) {
                    supMap = (HashMap) o;
                    //logger.debug("object seen previously");
                    if (supMap.containsKey(subRef)) {

                        //logger.debug("already seen statement");
                        continue;
                    }
                } else {
                    supMap = new HashMap();
                    all.put(supRef, supMap);
                    //logger.debug("object newly seen");
                }

                if (sub.hasProperty(Types.order, Types.Command)) {
                    continue;
                }
                if (null != x) {
                    subMap = (HashMap) x;
                } else {
                    subMap = new HashMap();
                    all.put(subRef, subMap);
                }
                supersList.add(subRef);
                supMap.put(subRef, subMap);
            }
        }
        printMap(all);
        return  (HashMap) all.get(cls);
    }

    private void printMap(java.util.Map all) {
        for (Iterator i = all.keySet().iterator(); i.hasNext();) {
            ClsMapRef uri = (ClsMapRef) i.next();
            HashMap hm = (HashMap) all.get(uri);
            //logger.debug("Found mapping: "+uri+"=> "+hm.size()+" subclasses");
        }
    }

    private static String labelOrLocalName(Resource r) {
        if (r.hasProperty(RDFS.label)) {
            return r.getProperty(RDFS.label).getString();
        } else {
            return r.getLocalName();
        }
    }

    private Collection flatten(java.util.Map map) {
        ArrayList al = new ArrayList();
        flatten(map, al);
        return al;
    }

    private void flatten(java.util.Map map, ArrayList l) {

        for (Iterator i = map.keySet().iterator(); i.hasNext();) {
            Object k = i.next();
            l.add(k);
            java.util.Map m = (java.util.Map) map.get(k);
            flatten(m, l);
        }
    }
}


