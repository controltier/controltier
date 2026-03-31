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
 * LockingAccess.java
 * 
 * User: greg
 * Created: Jun 25, 2004 11:45:51 AM
 * $Id: LockingAccess.java 6108 2006-05-26 19:10:34Z gschueler $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;


/**
 * <p> LockingAccess is an interface for using the model locking and versioning mechanism of {@link ExtKnowledgeMap}.
 * </p><p> ExtKnowledgeMap provides the {@link ExtKnowledgeMap#registerModelLockPlugin(ModelLockPlugin)
 * registerModelLockPlugin} method for registering a plugin and retrieving an instance of LockingAccess.</p>
 * <p>LockingAccess works with ExtKnowledgeMap to allow transactional access to the underlying jena {@link Model} and to
 * determine when an item in the model has been changed and a new revision should be created.</p> <p>A model should be
 * locked with a call to {@link #readlockModel()} or {@link #writelockModel()} prior to any reads or writes, and should
 * have a matching call to {@link #unlockModel()} if it is a read lock, or to {@link #commitModel(boolean)} if it is a
 * write lock.  This is usually best done with: <br/>
 * <pre> <i>lock</i>;
 * try{...}
 * finally{ <i>unlock</i>; }
 * </pre>
 * (Note: all model writes that affect the state of the <i>Knowledge Map</i> should be bookended by calls to {@link
 * ExtKnowledgeMap#writelockMap()} and {@link ExtKnowledgeMap#commitMap(boolean)} in the same manner in order to log
 * those changes to the overall <i>Knowledge Map</i> state.) </p> <p>The methods {@link
 * #changedItem(com.hp.hpl.jena.rdf.model.Resource) changedItem}, {@link #deletedItem(com.hp.hpl.jena.rdf.model.Resource)
 * deletedItem}, {@link #lockedItem(com.hp.hpl.jena.rdf.model.Resource, boolean) lockedItem}, {@link
 * #createdItem(com.hp.hpl.jena.rdf.model.Resource) createdItem} should be called sometime after a change has been made
 * within a write lock to tell ExtKnowledgeMap to create new revisions of the objects immediately prior to committing
 * the changes to the model.</p>
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 6108 $
 * @see ModelLockPlugin
 */
public interface LockingAccess {
    /**
     * Returns true if the resource was modified within the map without yet committing.
     * @param res
     * @return
     */
    boolean wasModifiedItem(Resource res);
    /**
     * A resource has changed.
     *
     * @param res the resource
     */
    void changedItem(Resource res);

    /**
     * A lock has been set/unset on the resource.
     *
     * @param res
     * @param locked the locked value
     */
    void lockedItem(Resource res, boolean locked);

    /**
     * Resource was deleted
     *
     * @param res
     */
    void deletedItem(Resource res);

    /**
     * Resource was created.
     *
     * @param res
     */
    void createdItem(Resource res);

    /**
     * Retrieve a write lock on the model
     */
    public Model writelockModel();

    /**
     * Unlock the model
     *
     * @return this LockingAccess instance for cascading method calls
     */
    public LockingAccess unlockModel();

    /**
     * Retrieve a read lock on the model
     *
     * @return the model
     */
    public Model readlockModel();

    /**
     * Release a write lock and commit or abort.
     *
     * @param commit true to commit the changes
     *
     * @return this LockingAccess instance for cascading method calls
     */
    public LockingAccess commitModel(boolean commit);

    /**
     * Import the version history for a resource
     * @param res resource input
     * @param input model containing resource version history
     */
    void importItemHistory(Resource res, Model input);
}
