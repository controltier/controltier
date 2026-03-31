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
 * Module.java
 * 
 * User: greg
 * Created: Jun 28, 2004 12:16:52 PM
 * $Id: Module.java 8723 2008-10-03 22:09:02Z gschueler $
 */
package org.opendepo.services.mbuilder;


import org.opendepo.depo.map.Revis;

import java.util.Collection;

import com.controltier.shared.core.IModuleCore;
import com.controltier.model.gen.ModuleRep;


/**
 * Module provides access to an existant Module and its properties.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8723 $
 */
public interface Module extends ModuleDesc, ModuleRef, IModuleCore, ModuleRep {

    /**
     * Return the list of {@link Command} objects.
     *
     * @return collection of {@link Command} objects.
     */
    public Collection getCommands();

    /**
     * Return a command by name.
     *
     * @param name
     *
     * @return
     */
    public Command getCommand(String name);

    /**
     * Return a command by URI
     *
     * @param commandUri
     *
     * @return
     */
    public Command getCommandByURI(String commandUri);

    /**
     * Return a collection of URI Strings identifying all of the Modules which this Module inherits from.
     *
     * @return Collection of String
     */
    public Collection getSuperModules();

    /**
     * Return the map for this module.
     *
     * @return
     */
    public ModuleMapStrategy getModuleMap();

    /**
     * Return a collection of URI strings identifying all of the submodules which inherit from this module.
     *
     * @return Collection of String
     */
    public Collection getSubModules();

    /**
     * Return the revision number for the head revision of this object.
     *
     * @return
     */
    public Revis getHeadRevision();

    /**
     * Return true if the currently staged set of handlers has become out of date.
     * @return
     */
    public boolean isStagingDirty();
}
