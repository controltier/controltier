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
 * LockingParameters.java
 * 
 * User: greg
 * Created: Jun 25, 2004 11:36:21 AM
 * $Id: ModelLockPlugin.java 6665 2006-11-21 20:35:50Z gschueler $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import org.opendepo.services.metadata.RevisionItemStrategy;


/**
 * ModelLockPlugin is an interface for plugins to {@link ExtKnowledgeMap} to make use of the locking and revisioning
 * features provided by it.  The method {@link ExtKnowledgeMap#registerModelLockPlugin(org.opendepo.depo.map.ModelLockPlugin)
 * registerModelLockPlugin} is used to register the plugin, and retrieve a {@link LockingAccess} instance allowing use
 * of the features.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 6665 $
 * @see LockingAccess
 */
public interface ModelLockPlugin {
    /**
     * Return a key identifying the plugin.
     *
     * @return unique plugin key
     */
    public String getLockingKey();

    /**
     * Return the model used for locking.
     *
     * @return the model
     */
    public Model getLockingModel();

    /**
     * Return the base namespace URI String for the model.
     *
     * @return Base URI string for the model.
     */
    public String getLockingModelURIBase();

    /**
     * Return a strategy for creating revisions of objects that are modified in the model.
     *
     * @return a RevisionItemStrategy instance.
     */
    public RevisionItemStrategy getRevisionItemStrategy();

    /**
     * Return any object known as the 'owner' of this plugin.
     *
     * @return an object
     */
    public Object getOwner();

    /**
     * Return the archive model for the plugin
     * @return
     */
    Model getArchiveModel();
}
