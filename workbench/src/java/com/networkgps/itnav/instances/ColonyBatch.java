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
// $Id: ColonyBatch.java 7989 2008-03-26 23:30:52Z gschueler $
//
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.utils.PropertiesUtil;

import java.util.Properties;


/**
 * ColonyBatch processes batch requests from Properties data from a colony request
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class ColonyBatch extends Bean {

    private String colonyString;
    // the log4j logging object
    static Logger logger = Logger.getLogger(ColonyBatch.class.getName());

    /**
     * Add or update an Instance
     */
    public Object go() throws Exception {
        validProject();
        if(null==getColonyString()){
            throw new ResourceException("colonyString input expected (properties format)");
        }

        Properties props = PropertiesUtil.propertiesFromString(getColonyString());

        Access.colonyBatchProcess(getProject(), getContext().getUserName(), getHistoryComment(), props);

        //TODO: better response information...
        addColonyResponse(Boolean.TRUE, "Ok");

        return null;

    }

    public String getColonyString() {
        return colonyString;
    }

    public void setColonyString(String colonyString) {
        this.colonyString = colonyString;
    }
}

