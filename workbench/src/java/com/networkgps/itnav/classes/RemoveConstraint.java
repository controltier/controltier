/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* ClearConstraint.java
* 
* User: greg
* Created: Sep 11, 2008 1:42:21 PM
* $Id$
*/
package com.networkgps.itnav.classes;

import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;


/**
 * ClearConstraint is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class RemoveConstraint extends Bean {
    static Logger logger = Logger.getLogger(RemoveConstraint.class.getName());
    public Object go() throws Exception {
        validProject();
        validResourceType();

        if (null == getAttributePropertyURI() || "".equals(getAttributePropertyURI().trim())) {
            throw new ResourceException("Invalid value for attributePropertyURI:" + getAttributePropertyURI());
        }

        logger.debug("removing constraints for property '" + getAttributePropertyURI() + "' for type: "
                     + getResourceType() + ", project: " + getProject());
        

        Access.removeClsPropertyConstraint(this,getResourceType(),getAttributePropertyURI(),
                                           getContext().getUserName(),
                                           "");

        addToRequest("SELECT_TAB", "property");
        return null;
    }
}