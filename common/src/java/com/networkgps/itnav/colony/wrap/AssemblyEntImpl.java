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
 * AssemblyEnt.java
 *
 * Created on December 15, 2003, 3:35 PM
 * $Id: AssemblyEntImpl.java 8393 2008-07-12 00:27:32Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;

import java.util.List;
import java.util.ArrayList;
/**
 * @author greg
 */
public class AssemblyEntImpl extends ResourceEntImpl implements IAssemblyEnt{
    
    /** Holds value of property resources. */
    private List resources;

    private List selectedResources;

    /** Creates a new instance of AssemblyEnt */
    public AssemblyEntImpl() {
        super();
        resources=new ArrayList();
        selectedResources = new ArrayList();
        selectedResourceTags = new ArrayList();
    }
    
    /** Getter for property resources.
     * @return Value of property resources.
     *
     */
    public List getResources() {
        return this.resources;
    }
    
    /** Setter for property resources.
     * @param resources New value of property resources.
     *
     */
    public void setResources(List resources) {
        if(resources==null)
            this.resources=new ArrayList();
        else
            this.resources = resources;
    }
    

    /** Getter for property selectedResources.
     * @return Value of property selectedResources.
     *
     */
    public List getSelectedResources() {
        return this.selectedResources;
    }
    
    /** Setter for property selectedResources.
     * @param selectedResources New value of property selectedResources.
     *
     */
    public void setSelectedResources(List selectedResources) {
        if(selectedResources==null)
            this.selectedResources=new ArrayList();
        else
            this.selectedResources = selectedResources;
    }
    

    /**
     * Describe variable <code>includeExistingResources</code> here.
     *
     */
    private boolean includeExistingResources = true;
    /**
     * Describe <code>getIncludeExistingResources</code> method here.
     *
     * @return a <code>boolean</code> value
     */
    public boolean getIncludeExistingResources() {return this.includeExistingResources;}
    /**
     * Describe <code>setIncludeExistingResources</code> method here.
     *
     * @param b a <code>boolean</code> value
     */
    public void setIncludeExistingResources(boolean b) {this.includeExistingResources = b;}

}
