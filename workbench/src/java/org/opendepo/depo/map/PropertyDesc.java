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
 * PropertyDesc.java
 * 
 * User: greg
 * Created: Mar 5, 2004 3:07:00 PM
 * $Id: PropertyDesc.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.Collection;


/**
 * PropertyDesc is a description of a property.
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface PropertyDesc extends PropertyRef {

    /**
     * @return the name of the domain class
     *
     * @throws DepoException
     */
    String getDomainName() throws DepoException;

    /**
     * @return the Name of this property
     */
    String getName();

    /**
     * A range definition
     *
     * @return
     *
     * @throws DepoException
     */
    PropertyRange getRange() throws DepoException;

    /**
     * Return the Allowed Classes of this property for the given class
     *
     * @param cls
     *
     * @return Collection of Cls instances
     *
     * @throws DepoException
     */
    Collection getAllowedClses(ClsRef cls) throws DepoException;

    /**
     * Get the
     *
     * @return
     */
    Collection getAllowedParents();

    /**
     * @return
     */
    Collection getAllowedValues();
}
