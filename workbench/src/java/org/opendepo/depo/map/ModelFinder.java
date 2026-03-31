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
 * ModelFinder.java
 *
 * Created on February 6, 2004, 4:10 PM
 * $Id: ModelFinder.java 6073 2006-05-19 00:28:47Z gschueler $
 */

package org.opendepo.depo.map;

import com.hp.hpl.jena.rdf.model.Model;
/**
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 6073 $
 */
public interface ModelFinder {
    public Model getWorkbenchModel();
    public Model getMapModel();
    public Model getObjectsModel();
    public Model getTypesModel();
    public Model getXformsModel();
    public Model getObjectsArchiveModel();

    public Model getTypesArchiveModel();

    public Model getXformsArchiveModel();

    public Model getMapArchiveModel();
}
