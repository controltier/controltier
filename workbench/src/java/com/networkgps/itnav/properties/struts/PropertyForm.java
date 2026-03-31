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
// $Id: PropertyForm.java 9798 2010-02-04 06:54:28Z gschueler $
//
package com.networkgps.itnav.properties.struts;

import javax.servlet.http.HttpServletRequest;

import org.apache.struts.action.*;

import com.networkgps.itnav.instances.PropertyEntity;

/**
* PropertyForm ActionForm.
* <p>
* This class adds a <code>validate()</code> method for the article
* data-entry forms.
*
* @author Alex Honor
* @version $Revision: 9798 $ $Date: 2010-02-04 07:54:28 +0100 (Thu, 04 Feb 2010) $
*/
public class PropertyForm extends com.networkgps.itnav.instances.struts.InstanceForm {

    private PropertyEntity resourceEntity = new PropertyEntity(null);
    public PropertyEntity getPropertyEntity() {return resourceEntity;}
    public void setPropertyEntity(PropertyEntity re) {this.resourceEntity = re;}
    
    
    public ActionErrors validate(
                                 ActionMapping mapping,
                                 HttpServletRequest request) {

        ActionErrors errors = new ActionErrors();

        String project = getFrameworkProject();


        // replacement parameters (up to 4) are allowed in resources file such as resources/itnav.properties
        if ((null == project) || ("".equals(project))) {
            errors.add(ActionErrors.GLOBAL_ERROR,
                    new ActionError("errors.required","FrameworkProject"));
        }


        return (errors);

    }
}
