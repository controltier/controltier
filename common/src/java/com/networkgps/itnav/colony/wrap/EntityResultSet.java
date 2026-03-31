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
 * Boolean.java
 *
 * Created on January 9, 2004, 2:25 PM
 * $Id: EntityResultSet.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;

import com.networkgps.itnav.colony.Marshallable;

import java.util.HashMap;
import java.util.Map;
/**
 * Wrapper for a result set of entity objects.
 * @author greg
 */
public class EntityResultSet implements Marshallable{
    /** Holds value of property value. */
    private Map resultSet;

    /** Creates a new instance of Wrapper */
    public EntityResultSet() {
        resultSet = new HashMap();
    }
    

    /**
     * Creates a new instance of Wrapper
     */
    public EntityResultSet(Map value) {
        this();
        this.setResultSet(value);
    }
    

    public Map getResultSet(){
        return this.resultSet;
    }



    public void setResultSet(Map resultSet) {

        if (resultSet == null) {
            this.resultSet = new HashMap();
        } else {
            this.resultSet = resultSet;
        }
    }


    public String toString() {
        return "EntityResultSet{" +
               "resultSet=" + resultSet +
               "}";
    }
}
