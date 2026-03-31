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
* ConstraintOperation.java
* 
* User: greg
* Created: Jan 18, 2007 3:47:11 PM
* $Id: Operation.java 6761 2007-01-19 01:56:30Z gschueler $
*/
package com.controltier.commander.types.type;

import org.apache.tools.ant.types.EnumeratedAttribute;


/**
 * ConstraintOperation is an {@link EnumeratedAttribute} used by {@link com.controltier.commander.tasks.type.SetTypeConstraint}.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6761 $
 */
public class Operation extends EnumeratedAttribute {
    /** Operation for "add" */
    public static final String ADD = "add";
    /** Operation for "remove" */
    public static final String REMOVE ="remove";
    /** operation for "set" */
    public static final String SET = "set";
    public String[] getValues() {
        return new String[]{
            ADD,
            REMOVE,
            SET
        };
    }
}
