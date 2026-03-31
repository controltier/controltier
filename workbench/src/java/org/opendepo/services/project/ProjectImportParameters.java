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
 * UnarchiveParameters.java
 *
 * Created on November 5, 2003, 5:20 PM
 * $Id: ProjectImportParameters.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.services.project;

/**
 * Interface for passing parameters for unarchiving around.
 * @author  greg
 */
public interface ProjectImportParameters {
    //note: no options for current version.
    
    /** Getter for property includeTypes.
     * @return Value of property includeTypes.
     *
     */
    //public boolean isIncludeTypes();
    
    /** Getter for property includeObjects.
     * @return Value of property includeObjects.
     *
     */
    //public boolean isIncludeObjects();
    
    /** Getter for property includeViews.
     * @return Value of property includeViews.
     *
     */
    //public boolean isIncludeViews();
    
    /** Getter for property includeTransforms.
     * @return Value of property includeTransforms.
     *
     */
    //public boolean isIncludeTransforms();
    public String getAuthor();

}
