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
 * SingleTransactionLockingStrategyImpl.java
 * 
 * User: greg
 * Created: Dec 15, 2005 1:41:08 PM
 * $Id: SingleTransactionLockingStrategyImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import org.opendepo.services.metadata.ModelHelper;
import org.apache.log4j.Logger;

import java.util.HashMap;


/**
 * SingleTransactionLockingStrategyImpl is a LockingStrategy used by {@link Workbench} for
 * the situation where the backing store for Jena is a filesystem rather than a RDB.  In this
 * case, nested transactions are not supported.  This LockingStrategy uses a counter
 * to count the number of nested write locks taken for a Model. Only the first writelock will
 * initiate a transaction, and only the last unlock will commit or abort the transaction, effectively
 * folding all nested write locks into a single transaction.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class SingleTransactionLockingStrategyImpl implements LockingStrategy {
    private static Logger logger = Logger.getLogger(SingleTransactionLockingStrategyImpl.class);
    private HashMap modelTransactionCountersMap = new HashMap();

    /**
     * counter for writelocks on a Model for a given Thread.
     */
    private class counter {
        private int count = 0;
        private Thread thread;
        private Model model;

        public counter(Thread th, Model m) {
            this.thread = th;
            this.model = m;
        }

        public int intValue() {
            return count;
        }

        public void add() {
            count++;
        }

        public void subtract() {
            count--;
        }

        /**
         * Removes this counter from the transaction counters maps if it is at 0,
         * also removes
         */
        public void clean() {
            if (0 == count) {
                cleanCounterForModelAndThread(model, thread);
            }
        }
    }

    public void readlock(Model m) {
        logger.debug("calling readlock, model: " + m.hashCode());
        ModelHelper.readlock(m);
        logger.debug("+calling readlock, model: " + m.hashCode());
    }

    public void writelock(Model m) {
        counter level = getTransactionNestingLevelCounter(m);

        boolean doTransaction = 0 == level.intValue();
        logger.debug(
            "calling writelock, level: " + level.intValue() + ", trans? " + doTransaction + ", model: " + m.hashCode());
        //start a transaction only the first time writeLock is called
        ModelHelper.writelock(m, doTransaction);
        logger.debug("+calling writelock, level: " + level.intValue() + ", trans? " + doTransaction + ", model: "
                     + m.hashCode());

        level.add();
    }

    public void unlockwrite(Model m) {
        counter level = getTransactionNestingLevelCounter(m);

        boolean doTransaction = 1 == level.intValue();
        logger.debug("calling unlockwrite, level: " + level.intValue() + ",trans? " + doTransaction + ", model: "
                     + m.hashCode());
        //finish a transaction only the last time unlockwrite is called
        ModelHelper.unlockwrite(doTransaction, m);
        logger.debug("+calling unlockwrite, level: " + level.intValue() + ",trans? " + doTransaction + ", model: "
                     + m.hashCode());
        level.subtract();
        level.clean();
    }

    public void unlockwrite(Model m, boolean commit) {

        counter level = getTransactionNestingLevelCounter(m);

        boolean doTransaction = 1 == level.intValue();
        logger.debug("calling unlockwrite, level: " + level.intValue() + ", trans? " + doTransaction + ", model: "
                     + m.hashCode());
        //finish a transaction only the last time unlockwrite is called
        ModelHelper.unlockwrite(doTransaction, m, commit);
        logger.debug("+calling unlockwrite, level: " + level.intValue() + ", trans? " + doTransaction
                     + ", model: "
                     + m.hashCode());
        level.subtract();
        level.clean();
    }

    public void unlockread(Model m) {
        logger.debug("calling unlockread, model: " + m.hashCode());
        ModelHelper.unlockread(m);
        logger.debug("+calling unlockread, model: " + m.hashCode());
    }

    public void unwrite(Model m) {
        counter level = getTransactionNestingLevelCounter(m);
        boolean doTransaction = 1 == level.intValue();
        //finish a transaction only the last time unwrite is called
        logger.debug(
            "calling unwrite, level: " + level.intValue() + ", trans? " + doTransaction + ", model: " + m.hashCode());
        if (doTransaction) {
            ModelHelper.unwrite(m);
        } else {
            ModelHelper.unlockwrite(false, m);
        }
        logger.debug("+calling unwrite, level: " + level.intValue() + ", trans? " + doTransaction + ", model: "
                     + m.hashCode());
        level.subtract();
        level.clean();
    }

    /**
     * Clears a counter from the maps for a Model and Thread.
     * @param m
     * @param t
     */
    private void cleanCounterForModelAndThread(Model m, Thread t){
        synchronized (modelTransactionCountersMap) {
            if (modelTransactionCountersMap.containsKey(m)) {
                HashMap threadTransactionCounterMap = ((HashMap) modelTransactionCountersMap.get(m));
                threadTransactionCounterMap.remove(t);
                if (0 == threadTransactionCounterMap.size()) {
                    modelTransactionCountersMap.remove(m);
                }
            }
        }
    }

    /**
     * Gets the counter used for the current thread and given model.
     * @param m
     * @return
     */
    private counter getTransactionNestingLevelCounter(Model m) {

        //We store one counter for each (model,thread) pair.
        //Really only one counter for each model is needed, because
        //we are only counting write locks, and only one thread
        //may have the writelock on a model at a time, however
        //then synchronization on the counter is required.
        //by using a separate counter per thread, we have the same result
        //and only need to synch here.

        Thread current = Thread.currentThread();
        HashMap threadTransactionCountersMap;

        synchronized (modelTransactionCountersMap) {
            threadTransactionCountersMap = (HashMap) modelTransactionCountersMap.get(m);
            if (null == threadTransactionCountersMap) {
                threadTransactionCountersMap = new HashMap();
                modelTransactionCountersMap.put(m, threadTransactionCountersMap);
            }
        }

        counter i = (counter) threadTransactionCountersMap.get(current);

        if (null == i) {
            i = new counter(current, m);
            threadTransactionCountersMap.put(current, i);
        }

        return i;
    }


}
