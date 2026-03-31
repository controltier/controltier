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
* ProjectCreateListener.java
* 
* User: greg
* Created: Mar 18, 2009 10:12:52 AM
* $Id$
*/
package org.opendepo.services.project;

/**
 * ProjectCreateListener interface for receiving updates about project creation process.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public interface ProjectCreateListener {
    /**
     * Called when the Project creation begins
     * @param name
     */
    public void beginProjectCreation(final String name);

    /**
     * Called when Project creation completes successfully
     * @param name
     */
    public void finishProjectCreation(final String name);

    /**
     * Called when project models begin creation
     * @param name
     */
    public void beginModelCreation(final String name);

    /**
     * Called when project models are finished creation.
     * @param name
     */
    public void finishModelCreation(final String name);

    /**
     * Called when base seed is beginning to be extracted
     */
    public void beginSeedExtraction();

    /**
     * Called when base seed is finished extracting
     */
    public void finishSeedExtraction();

    /**
     * Called at beginning of seed installation
     */
    public void beginSeedInstallation();

    /**
     * Called when seed installation completes
     */
    public void finishSeedInstallation();

    /**
     * Called when restaging all imported modules
     */
    public void beginModuleRestaging();

    /**
     * Called after restaging all imported modules
     */
    public void finishModuleRestaging();
    /**
     * 
     * Called when project creation fails
     * @param name project name
     * @param err cause of failure
     */
    public void failProjectCreation(final String name, Throwable err);

}
