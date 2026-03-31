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
 * Command.java
 * 
 * User: greg
 * Created: Jun 28, 2004 12:17:11 PM
 * $Id: Command.java 8723 2008-10-03 22:09:02Z gschueler $
 */
package org.opendepo.services.mbuilder;

import com.controltier.shared.core.ICommandCore;
import com.controltier.shared.core.IDispatchCommandCore;


/**
 * Command provides access to an existant command and its parent module.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8723 $
 */
public interface Command extends DispatchCommandMapRef, IDispatchCommandCore {
    /**
     * Return the Module which contains this Command.
     */
    public Module getParentModule();
}
