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
* AllowedValue.java
* 
* User: greg
* Created: Jan 17, 2007 5:15:11 PM
* $Id: AllowedValue.java 6763 2007-01-19 01:59:44Z gschueler $
*/
package com.controltier.commander.types;

/**
 * AllowedValue type holds a string value, and a boolean "default" attribute.  This type is used by {@link
 * com.controltier.commander.tasks.type.SetTypeConstraint}.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6763 $
 * @ant.type name="allowedvalue"
 */
public class AllowedValue {
    private String value;
    private boolean defaultValue;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isDefault() {
        return defaultValue;
    }

    public void setDefault(boolean defaultValue) {
        this.defaultValue = defaultValue;
    }
}
