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
 * PatManifest.java
 * 
 * User: greg
 * Created: Mar 3, 2005 2:01:06 PM
 * $Id: PatManifest.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.par;

/**
 * PatManifest defines the metadata for a Pattern (.pat) archive.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface PatManifest extends CtierArchiveManifest {
    /**
     * Returns name of archived pattern or Null if not found.
     */
    String getPatternName();

    /**
     * Returns description of archived pattern or Null if not found.
     */
    String getPatternDesc();

    /**
     * Returns date of creation of archived pattern or Null if not found.
     */
    String getPatDate();

    /**
     * Returns creator of archived pattern or Null if not found.
     */
    String getPatAuthor();

    /**
     * Returns true if the archive includes the Map
     */
    boolean getBooleanIncludesTypes();

    /**
     * Returns true if the archive includes the Views
     */
    boolean getBooleanIncludesObjects();

    /**
     * Returns true if the archive includes the Docs
     */
    boolean getBooleanIncludesTransforms();

    /**
     * Returns true if the archive includes the files
     */
    boolean getBooleanIncludesFiles();

    /**
     * Returns the language used in serialization of the models
     */
    String getModelLanguage();

    /**
     * Return pat version as a float, or -1 if not available or not valid.
     */
    float getFloatPatVersion();

    /**
     * Get the boolean value for whether the archive includes modules.
     *
     * @return true or false
     */
    boolean getBooleanIncludesModules();

    /**
     * Get the boolean value for whether the archive includes tasks.
     * @return  true or false
     */
    boolean getBooleanIncludesTasks();
}
