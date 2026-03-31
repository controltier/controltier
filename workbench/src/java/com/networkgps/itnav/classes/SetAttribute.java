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
 * SetAttribute.java
 * 
 * User: greg
 * Created: Jan 9, 2006 1:32:18 PM
 * $Id: SetAttribute.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;


/**
 * SetAttribute sets, changes or removes an attribute name for a property of a given type.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class SetAttribute extends Bean{
    public static Logger log = Logger.getLogger(SetAttribute.class);
    public Object go() throws Exception {
        validProject();
        validResourceType();

        if(null==getAttributePropertyURI() || "".equals(getAttributePropertyURI().trim())){
            throw new ResourceException("Invalid value for attributePropertyURI:" + getAttributePropertyURI());
        }
        if(null==getAttributeName() || "".equals(getAttributeName().trim())){
            Access.removeClsAttributeName(this, getResourceType(), getAttributePropertyURI(), getContext().getUserName(),
                                          "");
        }else{
            log.debug(
                "calling setClsAttributeName(" + getResourceType() + ", " + getAttributePropertyURI() + ", "
                + getAttributeName());
            Access.setClsAttributeName(this,
                                       getResourceType(),
                                       getAttributePropertyURI(),
                                       getAttributeName(),
                                       getContext().getUserName(),
                                       "");
        }
        addToRequest("SELECT_TAB", "property");
        return null;
    }
}
