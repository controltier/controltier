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

//
// $Id: MapSetOperation.java 5688 2006-01-14 20:00:28Z connary_scott $
//
package org.opendepo.services.metadata;

import java.util.Collection;

import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.map.Map;

import org.opendepo.depo.DepoException;

/**
 * Generic methods for map set operations
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 */

public interface MapSetOperation {

    Map getSourceMap();
    void setSourceMap(Map m);

    Map getImportedMap();
    void setImportedMap(Map km);

    Map getMapFromRdfResource(StoredResource sr) throws DepoException;

    Map exec() throws DepoException;
}
