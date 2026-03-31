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
 * JenaBackend.java
 *
 * Created on February 3, 2004, 2:30 PM
 * $Id: JenaBackend.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;

import com.hp.hpl.jena.rdf.model.ModelMaker;

/**
 * Interface for getting a ModelMaker instance for a certain backend data store.
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface JenaBackend {
    /** return a ModelMaker instance 
     * @param configuration configuration properties for the backend.
     */
    public ModelMaker getBackendModelMaker();
    /**
     * Return a LockingStrategy instance to use for locking models
     *
     * @return
     */
    public LockingStrategy getLockingStrategyInstance();
}
