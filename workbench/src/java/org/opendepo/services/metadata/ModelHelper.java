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
 * ModelHelper.java
 *
 * Created on May 24, 2004, 9:33 AM
 * $Id: ModelHelper.java 8009 2008-03-31 21:19:40Z gschueler $
 */

package org.opendepo.services.metadata;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.shared.Lock;
import org.apache.log4j.Logger;

import org.opendepo.depo.map.vocabulary.KM;


/**
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8009 $
 */
public class ModelHelper {
    static Logger logger = Logger.getLogger(ModelHelper.class);

    /**
     * Creates a new instance of ModelHelper
     */
    public ModelHelper() {
    }

    /**
     * Obtain a read lock on the model
     *
     * @param m the model
     */
    public static void readlock(Model m) {
        readlock(m, null);
    }

    public static void readlock(Model m, String name) {
        m.enterCriticalSection(Lock.READ);
    }

    /**
     * Obtain a write lock on the model. Begin a transaction if supported.
     *
     * @param m the model
     */
    public static void writelock(Model m) {
        writelock(m, null);
    }

    /**
     * Obtain a write lock on the model. Begin a transaction if supported.
     *
     * @param m the model
     */
    public static void writelock(Model m, boolean doTransaction) {
        writelock(m, doTransaction, null);
    }

    public static void writelock(Model m, String name) {
        writelock(m, true, name);
    }

    public static void writelock(Model m, boolean doTransaction, String name) {
        m.enterCriticalSection(Lock.WRITE);
        if (m.supportsTransactions() && doTransaction) {
            m.begin();
        }
    }

    /**
     * Release the read or write lock.  commit the transaction if supported.
     *
     * @param m
     */
    public static void unlockwrite(Model m) {
        unlockwrite(m, null);
    }

    /**
     * Release the read or write lock.  optionally commit the transaction if supported, otherwise merely unlock.
     *
     * @param m
     */
    public static void unlockwrite(Model m, boolean commit) {
        unlockwrite(m, null, commit);
    }

    /**
     * Release the read or write lock.  commit the transaction if supported.
     *
     * @param m
     */
    public static void unlockwrite(boolean doTransaction, Model m) {
        unlockwrite(m, null, doTransaction, true);
    }

    /**
     * Release the read or write lock.  optionally commit the transaction if supported, otherwise merely unlock.
     *
     * @param m
     */
    public static void unlockwrite(boolean doTransaction, Model m, boolean commit) {
        unlockwrite(m, null, doTransaction, commit);
    }

    public static void unlockwrite(Model m, String name) {
        unlockwrite(m, name, true);
    }

    public static void unlockwrite(Model m, String name, boolean commit) {
        unlockwrite(m, name, true, commit);
    }

    public static void unlockwrite(Model m, String name, boolean doTransaction, boolean commit) {

        if (m.supportsTransactions() && doTransaction) {
            if (commit) {
                m.commit();
            } else {
                m.abort();
            }
        }
        m.leaveCriticalSection();
    }

    /**
     * Release the read or write lock.  commit the transaction if supported.
     *
     * @param m
     */
    public static void unlockread(Model m) {
        unlockread(m, null);
    }

    public static void unlockread(Model m, String name) {
        m.leaveCriticalSection();
    }

    /**
     * Release the write lock.  Abort the transaction if supported.
     *
     * @param m
     */
    public static void unwrite(Model m) {
        unwrite(m, null);
    }

    public static void unwrite(Model m, String name) {
        if (m.supportsTransactions()) {
            m.abort();
            logger.debug("ABORT write TRANSACTION on a model." + name);
        }
        m.leaveCriticalSection();
    }


    private static class safeSelector extends SimpleSelector {
        public safeSelector(Resource res, Property pred, RDFNode node) {
            super(res, pred, node);
        }

        public boolean selects(Statement stmt) {

            boolean safe =
                (stmt.getSubject().isAnon() || !stmt.getSubject().getNameSpace().equals(KM.getURI()))
                &&
                (stmt.getPredicate().isAnon() || !stmt.getPredicate().getNameSpace().equals(KM.getURI()))
                ;
            if (!safe) {
                return safe;
            }
            RDFNode nod = stmt.getObject();
            if (nod.canAs(Literal.class)) {
                return safe;
            } else if (nod.canAs(Resource.class)) {
                Resource r = (Resource) nod.as(Resource.class);
                return r.isAnon() || !r.getNameSpace().equals(KM.getURI());
            } else {
                return false;
            }

        }

        public boolean isSimple() {
            return false;
        }
    }

    /**
     * Returns a Selector which will ignore statements related to the revisioning and structure of the ontology.
     *
     * @param res  a Resource
     * @param pred a Property
     * @param node a RDFNode
     *
     * @return a Selector
     */
    public static Selector safeSelector(Resource res, Property pred, RDFNode node) {
        return new safeSelector(res, pred, node);
    }


    /**
     * Return true if this property is a Workbench system property. Statements with this property should be ignored by
     * others when modifying or reading the ontology.
     *
     * @param pred a Property
     *
     * @return true if the property is a system property.
     */
    public static boolean isSystemProperty(Property pred) {
        return pred.getNameSpace().equals(KM.getURI());
    }

    /**
     * Return true if this resource is a Workbench system resource. Statements with this resource should be ignored by
     * others when modifying or reading the ontology.
     *
     * @param res a Resource
     *
     * @return true if the resource is a system resource
     */
    public static boolean isSystemResource(Resource res) {
        return res.getNameSpace().equals(KM.getURI());
    }
}
