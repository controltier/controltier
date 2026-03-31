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
 * UpgradeConstants.java
 * 
 * User: greg
 * Created: Oct 28, 2005 1:07:18 AM
 * $Id: UpgradeConstants.java 6721 2006-12-02 02:04:19Z ahonor $
 */
package org.opendepo.services.metadata;


/**
 * Constants for the project upgrade model.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6721 $
 */
public abstract class UpgradeConstants {

    /**
     * The current schema patch version.
     */
    public static final float SCHEMA_PATCH_VERSION = 31.0f;
    /**
     * insertType operation.
     */
    public static final String OP_INSERTTYPE = "insertType";
    /**
     * lockType operation
     */
    public static final String OP_LOCKTYPE = "lockType";
    /**
     * addStatements operation
     */
    public static final String OP_ADDSTATEMENTS = "addStatements";
    /**
     * removeStatements operation
     */
    public static final String OP_REMOVESTATEMENTS = "removeStatements";
    /**
     * unlockType operation
     */
    public static final String OP_UNLOCKTYPE = "unlockType";
    /**
     * insertTypeINE (if not exists)
     */
    public static final String OP_INSERTTYPEINE = "insertTypeINE";
    /**
     * changeOrder operation
     */
    public static final String OP_CHANGE_ORDER = "changeOrder";

    /**
     * convertToSeparateHistory operation
     */
    public static final String OP_CONVERT_TO_SEPARATE_HISTORY = "convertToSeparateHistory";

    /**
     * The set of all valid operations constants.
     */
    public static final String[] OP_SET = new String[]{
        OP_INSERTTYPE,
        OP_LOCKTYPE,
        OP_ADDSTATEMENTS,
        OP_REMOVESTATEMENTS,
        OP_UNLOCKTYPE,
        OP_INSERTTYPEINE,
        OP_CHANGE_ORDER
    };
    /**
     * "Types" target model
     */
    public static final String MODEL_TARGET_TYPES = "Types";
    /**
     * "Objects" target model
     */
    public static final String MODEL_TARGET_OBJECTS = "Objects";
    /**
     * "Map" target model
     */
    public static final String MODEL_TARGET_MAP = "Map";
    /**
     * "Xforms" target model
     */
    public static final String MODEL_TARGET_XFORMS = "Xforms";

    /**
     * The set of known model target constants.
     */
    public static final String[] MODEL_SET = new String[]{
        MODEL_TARGET_TYPES,
        MODEL_TARGET_OBJECTS,
        MODEL_TARGET_MAP,
        MODEL_TARGET_XFORMS,
    };
}
