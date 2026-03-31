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
 * ModelChange.java
 * 
 * User: greg
 * Created: Sep 8, 2004 4:12:24 PM
 * $Id: ModelChange.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;

/**
 * ModelChange encapsulates a change to be made to the model.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface ModelChange {

    public static final String MODEL_CHANGE_OPERATION_ADD = "add";
    public static final String MODEL_CHANGE_OPERATION_REMOVE = "remove";
    public static final String MODEL_CHANGE_OPERATION_ALTER = "alter";

    /**
     * The type of change.
     *
     * @return
     */
    public String getOperation();

    /**
     * URI of the instance to be set as the object of the statement.
     *
     * @return
     */
    public String getAlterObjectURI();

    /**
     * Object literal of the literal to be set as the object of the statement.
     *
     * @return
     */
    public Object getAlterObject();

    /**
     * URI of the instance that is the subject of the statement.
     *
     * @return
     */
    public String getStatementSubjectURI();

    /**
     * URI of the property that is predicate.
     *
     * @return
     */
    public String getStatementPredicateURI();

    /**
     * URI of the object of the statement.
     *
     * @return
     */
    public String getStatementObjectURI();

    /**
     * Object literal of the statement.
     *
     * @return
     */
    public Object getStatementObject();

}
