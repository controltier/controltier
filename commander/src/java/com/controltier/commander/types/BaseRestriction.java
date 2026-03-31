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
 * AbsRestriction.java
 * 
 * User: greg
 * Created: Jun 14, 2005 2:13:36 PM
 * $Id: BaseRestriction.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;

import java.util.*;


/**
 * BaseRestriction is a base class for Restriction types.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public class BaseRestriction implements Restriction {
    private String name;
    private String rdfProperty;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRdfProperty() {
        return rdfProperty;
    }

    public void setRdfProperty(String rdfProperty) {
        this.rdfProperty = rdfProperty;
    }
    public void validate() throws CtlException{
        if(null==getName()&&null==getRdfProperty()){
            throw new CtlException("Restriction requires one of name or rdfproperty");
        }
    }
}
