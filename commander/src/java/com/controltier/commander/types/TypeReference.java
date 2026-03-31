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
 * Entity.java
 *
 * Created on January 6, 2004, 5:13 PM
 * $Id: TypeReference.java 7796 2008-02-12 22:15:33Z ahonor $
 */

package com.controltier.commander.types;

import com.controltier.ctl.CtlException;
/**
 * simple reference to Mapref
 * @author greg
 * @ant.type name="typereference"
 */
public class TypeReference {
    
    private String name;
    
    /** Creates a new instance of Entity */
    public TypeReference() {
    }
    
    /** Getter for property maprefUri.
     * @return Value of property maprefUri.
     *
     */
    public String getName() {
        return this.name;
    }
    
    /** Setter for property maprefUri.
     * @param name New value of property maprefUri.
     *
     */
    public void setName(String name) {
        this.name = name;
    }
    
    public void validAttributes() throws CtlException{
        if(null==getName())
            throw new CtlException("ClassReference requires 'name' attribute");
    }
}
