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
 * MakeQuery.java
 * 
 * User: greg
 * Created: Jun 13, 2005 2:46:29 PM
 * $Id: GetAllowedTypes.java 7989 2008-03-26 23:30:52Z gschueler $
 */
package com.networkgps.itnav.instances;


import com.networkgps.itnav.colony.Marshallable;
import org.apache.log4j.Logger;


/**
 * GetAllowedTypes process bean performs the query based on colony input, and returns a colony response
 * which is normally an EntityResultSet.
 *
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class GetAllowedTypes extends Bean {
    private static Logger logger = Logger.getLogger(GetAllowedTypes.class);

    private boolean resources;
    private boolean checkObjects;
    private String restrictToSubclass;
    /**
     * Execute process bean logic.  Subclasses should override this method.
     *
     * @return Process results
     *
     * @throws Exception
     */
    public Object go() throws Exception {
        validProject();
        validMaprefUri();
        Object result = Access.colonyGetAllowedTypes(this);
        if (result instanceof String) {
            addColonyResponse((String) result, "Query performed");
        } else if (result instanceof Marshallable) {
            addColonyResponse((Marshallable) result, "Query performed");
        } else {
            addColonyResponse(result, "Query performed");
        }
        return null;

    }

    public boolean isResources() {
        return resources;
    }

    public void setResources(boolean resources) {
        this.resources = resources;
    }

    public boolean isCheckObjects() {
        return checkObjects;
    }

    public void setCheckObjects(boolean checkObjects) {
        this.checkObjects = checkObjects;
    }

    public String getRestrictToSubclass() {
        return restrictToSubclass;
    }

    public void setRestrictToSubclass(String restrictToSubclass) {
        this.restrictToSubclass = restrictToSubclass;
    }
}
