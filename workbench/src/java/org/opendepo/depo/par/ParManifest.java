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
 * IParManifestVersion1.java
 *
 * Created on November 4, 2003, 4:49 PM
 * $Id: ParManifest.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.par;

/**
 * Interface for basic PAR archive manifest file metadata.
 * @author  greg
 */
public interface ParManifest extends CtierArchiveManifest{
    
    /** Return par version as a float, or -1 if not available or not valid.
     *
     */
    public float getFloatParVersion();
    
    /** Returns creator of archived project or Null if not found.
     *
     */
    public String getParAuthor();
    
    /** Returns creator of archived project or Null if not found.
     *
     */
    public String getParComment();
    
    /** Returns date of creation of archived project or Null if not found.
     *
     */
    public String getParDate();
    
    /** Return par version string
     *
     */
    public String getParVersion();
    
    /** Returns description of archived project or Null if not found.
     *
     */
    public String getProjectDesc();
    
    /** Returns name of archived project or Null if not found.
     *
     */
    public String getProjectName();
    
    /**
     * Returns the language used for model serialization
     */
    public String getModelLanguage();
    
}
