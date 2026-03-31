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
 * BuilderContext.java
 * 
 * User: greg
 * Created: Jun 3, 2005 5:54:05 PM
 * $Id: BuilderContext.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;

/**
 * BuilderContext provides provides contextual access for the Query being built to Restrictions
 * during the apply phase.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
 interface BuilderContext {
    /** Return the variable name of the current target entity for the restriction.*/
    public String getEntityVarName();

    /** Get the entity variable name for the given parameter key */
    String getQueryEntityParam(Keyed r);

    /** Get a new BuilderContext focusing on the entity variable for the given key */
    BuilderContext getEntitySubContext(Keyed r);

    /** Create a new variable name */
    String createVar();
}
