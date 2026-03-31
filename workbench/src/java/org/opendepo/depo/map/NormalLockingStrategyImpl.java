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
 * NormalLockingStrategyImpl.java
 * 
 * User: greg
 * Created: Dec 15, 2005 1:39:23 PM
 * $Id: NormalLockingStrategyImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import org.opendepo.services.metadata.ModelHelper;


/**
 * NormalLockingStrategyImpl is the basic locking strategy, which uses the normal locking for Jena models:
 * transactions are begun() on a writelock when supported, and either committed (by calling unlockwrite) or
 * aborted (by calling unwrite()).
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class NormalLockingStrategyImpl implements LockingStrategy {
    public void readlock(Model m) {
        ModelHelper.readlock(m);
    }

    public void writelock(Model m) {
        ModelHelper.writelock(m);
    }

    public void unlockwrite(Model m) {
        ModelHelper.unlockwrite(m);
    }

    public void unlockwrite(Model m, boolean commit) {
        ModelHelper.unlockwrite(m, commit);
    }

    public void unlockread(Model m) {
        ModelHelper.unlockread(m);
    }

    public void unwrite(Model m) {
        ModelHelper.unwrite(m);
    }
}
