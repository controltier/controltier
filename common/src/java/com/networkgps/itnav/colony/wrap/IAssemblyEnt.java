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
 * IAssemblyEnt.java
 *
 * Created on December 15, 2003, 3:56 PM
 * $Id: IAssemblyEnt.java 8393 2008-07-12 00:27:32Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;

import java.util.List;
/**
 *
 * @author  greg
 */
public interface IAssemblyEnt extends IResourceEnt {
    
    /** Getter for property resources.
     * @return Value of property resources.
     *
     *
     */
    public List getResources();
    
    /** Setter for property resources.
     * @param resources New value of property resources.
     *
     *
     */
    public void setResources(List resources);
    

    /** Getter for property selectedResources.
     * @return Value of property selectedResources.
     *
     *
     */
    public List getSelectedResources();
    
    /** Setter for property selectedResources.
     * @param selectedResources New value of property selectedResources.
     *
     *
     */
    public void setSelectedResources(List selectedResources);
    

    /**
     * Describe <code>getIncludeExistingResources</code> method here.
     *
     * @return a <code>boolean</code> value
     */
    public boolean getIncludeExistingResources();

    /**
     * Describe <code>setIncludeExistingResources</code> method here.
     *
     * @param b a <code>boolean</code> value
     */
    public void setIncludeExistingResources(boolean b);

}
