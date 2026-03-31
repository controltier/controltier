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
 * StageHandlers.java
 * 
 * User: greg
 * Created: Aug 2, 2004 11:43:57 AM
 * $Id: StageMultipleHandlers.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;

import java.util.Arrays;


/**
 * input: project, resourceType, selectedResourceTypees.
 *
 * StageMultipleHandlers calls the batch stage handlers method for the list of class names
 * in the input bean's selectedResourceTypees property
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class StageMultipleHandlers extends Bean {
    public boolean shouldForkProcess() {
        return true;
    }

    public String getProcessTitle() {
        return "Staging Selected Types";
    }

    public String getProcessDescription() {
        return "Generating and Staging " + this.getSelectedResourceTypees().length + " Type"
               + (this.getSelectedResourceTypees().length ==1 ? "" : "s");
    }

    public Object go() throws Exception {
        validProject();
        validResourceType();
        if(null==this.getSelectedResourceTypees()){
            throw new ResourceException("selectedResourceTypees was null");
        }

        com.networkgps.mbuilder.Access a = new com.networkgps.mbuilder.Access(getProject(),
                                                                              getContext().getUserName(),
                                                                              "Generated multiple handlers");
        a.generateAndStageMultipleHandlersByName(this.getSelectedResourceTypees());

        a.redeployIntegrationModules(Arrays.asList(this.getSelectedResourceTypees()));
            

        com.networkgps.mbuilder.Bean res = a.getModule(getResourceType());

        addToRequest("moduleForm", res);
        return null;
    }
}
