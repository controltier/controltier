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
 * LockingStrategy.java
 * 
 * User: greg
 * Created: Dec 15, 2005 1:33:16 PM
 * $Id: LockingStrategy.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;


/**
 * LockingStrategy is an interface for the method of locking for Jena models.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface LockingStrategy {

    /**
     * Obtain a read lock on the model
     *
     * @param m the model
     */
    public void readlock(Model m) ;


    /**
     * Obtain a write lock on the model. Begin a transaction if supported.
     *
     * @param m the model
     */
    public void writelock(Model m) ;

    /**
     * Release the read or write lock.  commit the transaction if supported.
     *
     * @param m
     */
    public void unlockwrite(Model m) ;



    /**
     * Release the read or write lock.  optionally commit the transaction if supported.
     *
     * @param m
     * @param commit if true, commit changes, otherwise just release lock
     */
    public void unlockwrite(Model m, boolean commit) ;


    /**
     * Release the read or write lock.  commit the transaction if supported.
     *
     * @param m
     */
    public void unlockread(Model m) ;


    /**
     * Release the write lock.  Abort the transaction if supported.
     *
     * @param m
     */
    public void unwrite(Model m) ;

}
