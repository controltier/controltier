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
 * KnowledgeMapPlugin.java
 * 
 * User: greg
 * Created: Jun 24, 2004 2:58:10 PM
 * $Id: LockingAccessImpl.java 6109 2006-05-26 19:11:15Z gschueler $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;


/**
 * LockingAccessImpl is a non-public implementation of LockingAccess which uses the non-public methods in
 * ExtKnowledgeMap to work correctly.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 6109 $
 */
class LockingAccessImpl implements LockingAccess {
    private ExtKnowledgeMap map;
    private ModelLockPlugin parameters;

    LockingAccessImpl(ExtKnowledgeMap map, ModelLockPlugin parameters) {
        this.map = map;
        this.parameters = parameters;
    }

    public boolean wasModifiedItem(Resource res) {
        return map.wasModifiedGeneric(parameters.getLockingKey(), parameters.getLockingModel(), res);
    }

    public void changedItem(Resource res) {
        map.changedGeneric(parameters.getLockingKey(), parameters.getLockingModel(), res);
    }

    /**
     * Import the version history for a resource
     * @param res resource input
     * @param input model containing resource version history
     */
    public void importItemHistory(Resource res, Model input) {
        map.importItemHistoryGeneric(parameters.getLockingKey(), parameters.getLockingModel(), res, input);
    }

    public void lockedItem(Resource res, boolean locked) {
        map.lockedGeneric(parameters.getLockingKey(), parameters.getLockingModel(), res, locked);

    }

    public void deletedItem(Resource res) {
        map.deletedGeneric(parameters.getLockingKey(), parameters.getLockingModel(), res);
    }

    public void createdItem(Resource res) {
        map.createdGeneric(parameters.getLockingKey(), parameters.getLockingModel(), res);
    }

    public Model writelockModel() {
        return map.writelockGenericModel(parameters.getLockingKey(), parameters.getLockingModel());
    }

    public LockingAccess unlockModel() {
        map.unlockGenericModel(parameters.getLockingKey(), parameters.getLockingModel());
        return this;
    }

    public Model readlockModel() {
        return map.readlockGenericModel(parameters.getLockingKey(), parameters.getLockingModel());
    }

    public LockingAccess commitModel(boolean commit) {
        map.commitGenericModel(parameters.getLockingKey(), parameters.getLockingModel(), commit);
        return this;
    }
}
