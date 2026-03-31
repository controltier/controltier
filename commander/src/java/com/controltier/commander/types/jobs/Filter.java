/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* Filter.java
* 
* User: greg
* Created: Jul 24, 2008 10:16:05 AM
* $Id$
*/
package com.controltier.commander.types.jobs;

import org.apache.tools.ant.types.EnumeratedAttribute;


/**
 * Filter is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class Filter {
    private String name;
    private String value;

    public String getName() {
        return name;
    }

    public void setName(FilterNames name) {
        this.name = name.getValue();
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public boolean isValid() {
        return null != value && !"".equals(value) && !value.startsWith("${");
    }


    public String toString() {
        return "" + name + ": " + "'" + value + "'" ;
    }

    public static class FilterNames extends EnumeratedAttribute {

        public String[] getValues() {
            return new String[]{
                "name",
                "group",
                "project",
                "object",
                "type",
                "command",
                "idlist"
            };
        }
    }
}
