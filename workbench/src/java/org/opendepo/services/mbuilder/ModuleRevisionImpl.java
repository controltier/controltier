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
 * ModuleRevisionImpl.java
 * 
 * User: greg
 * Created: Jan 17, 2005 12:04:11 PM
 * $Id: ModuleRevisionImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.mbuilder;


import org.opendepo.depo.map.Revis;

import java.util.*;

import com.hp.hpl.jena.rdf.model.Model;


/**
 * ModuleRevisionImpl implements ModuleRevision.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class ModuleRevisionImpl extends ModuleImpl implements ModuleRevision{
    private Model revisionModel;
    private Revis revision;

    /**
     * Create instance with a revisionModel and a revision.
     * @param name
     * @param desc
     * @param dir
     * @param isNotify
     * @param URI
     * @param map
     * @param superModules
     * @param subModules
     */ 
    public ModuleRevisionImpl(String name,
                              String desc,
                              String dir,
                              boolean isNotify,
                              String notifyEmail,
                              String URI,
                              ModuleMapStrategy map,
                              Collection superModules,
                              Collection subModules,
                              Revis revision,
                              Model revisionModel) {
        super(name, desc, dir, isNotify, notifyEmail, URI, map, superModules, subModules);
        setRevision(revision);
        setRevisionModel(revisionModel);
    }

    /**
     * Get the Jena Model for the current revision.
     * @return
     */
    public Model getRevisionModel() {
        return revisionModel;
    }

    public void setRevisionModel(Model revisionModel) {
        this.revisionModel = revisionModel;
    }

    /**
     * Get the current revision information.
     * @return
     */
    public Revis getRevision() {
        return revision;
    }

    public void setRevision(Revis revision) {
        this.revision = revision;
    }
}
