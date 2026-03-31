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
// $Id: RenderFragment.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.log4j.Logger;
import org.apache.struts.action.ActionErrors;


/**
 * Retrieves the type definition and adds the clsForm bean to the request.  Used by the classes/TypeLinkFragment action.
 * @author Greg Schueler
 */

public class RenderFragment extends Bean {


    private String transformResults;

    // the log4j logging object
    static Logger logger = Logger.getLogger(RenderFragment.class.getName());

    /**
     *
     */
    public Object go() throws Exception {

        ActionErrors errors = new ActionErrors();
        

        String resourceType = getResourceType();
        String project = getFrameworkProject();

        if (null == project || null == resourceType) {
            throw new ParameterException("project and resourceType params incomplete");
        }
        
        Bean bean = Access.getCls(this);

        addToRequest("clsForm", bean);

        return null;

    }

}

