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
 * $Id: SetAttributeDefault.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;


/**
 * SetAttributeDefault sets, changes or removes a default attribute value for a type.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class SetAttributeDefault extends Bean{
    public static Logger log = Logger.getLogger(SetAttributeDefault.class);
    public Object go() throws Exception {
        validProject();
        validResourceType();

        if(null==getAttributeName() || "".equals(getAttributeName().trim())){
            throw new ResourceException("Invalid value for attributeName:" + getAttributeName());
        }
        if(null==getAttributeDefaultValue() || "".equals(getAttributeDefaultValue().trim())){
            Access.removeClsAttributeDefault(this, getResourceType(), getAttributeName(), getContext().getUserName(),
                                          "");
        }else{
            log.debug(
                "calling setClsAttributeDefaultValue(" + getResourceType() + ", " + getAttributeName() + ", "
                + getAttributeDefaultValue());
            Access.setClsAttributeDefaultValue(this,
                                       getResourceType(),
                                       getAttributeName(),
                                       getAttributeDefaultValue(),
                                       getContext().getUserName(),
                                       "");
        }
        addToRequest("SELECT_TAB", "property");
        return null;
    }
}
