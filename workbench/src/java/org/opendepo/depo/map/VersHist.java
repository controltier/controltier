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
 * VersHist.java
 *
 * Created on January 29, 2004, 4:22 PM
 * $Id: VersHist.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;

import java.util.Collection;


/**
 * Abstraction of a Version History definition.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface VersHist {
    /**
     * @return the current newest revision
     */
    public Revis getHeadRevision();

    /**
     * @return a revision with a certain revision number
     */
    public Revis getRevision(RevNum revnum);

    /**
     * @return the revision with a certain tag
     */
    public Revis getRevision(String tag);

    /**
     * @return true if a revision with this revision number exists
     */
    public boolean revisionExists(RevNum revnum);

    /**
     * @return true if a revision with this tag exists
     */
    public boolean tagExists(String tag);

    /**
     * @return true if the version history is locked
     */
    public boolean isLocked();

    /**
     * @return true if the version history is locked
     */
    public Collection getRevisions();

    /**
     * @return true if the version history is locked
     */
    public Model getModel();
}
