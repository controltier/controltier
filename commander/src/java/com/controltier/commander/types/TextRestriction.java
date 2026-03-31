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
 * TextRestriction.java
 * 
 * User: greg
 * Created: Jun 14, 2005 1:35:05 PM
 * $Id: TextRestriction.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;

import java.util.*;


/**
 * TextRestriction is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public class TextRestriction extends BaseRestriction {
    private String value;
    private boolean negate;
    private boolean regex;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isNegate() {
        return negate;
    }

    public void setNegate(boolean negate) {
        this.negate = negate;
    }

    public boolean isRegex() {
        return regex;
    }

    public void setRegex(boolean regex) {
        this.regex = regex;
    }

    public void validate() throws CtlException {
        super.validate();
        if(null==value||"".equals(value.trim())){
            throw new CtlException("TextRestriction: value is null or missing");
        }
    }
}
