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
 * AssemblyEntityBeanBase.java
 *
 * Created on September 15, 2003, 3:42 PM
 * $Id: AssemblyEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;
import java.util.HashMap;

/**
 * Mutable bean implementation of AssemblyEntity
 * @author greg
 */
abstract class AssemblyEntityBase extends ResourceEntityBase implements AssemblyEntity {
    
    /** Creates a new instance of AssemblyEntityBeanBase */
    public AssemblyEntityBase() {
        super();
        setResourceOrder("Assembly");
    }
    
    /** Creates a new instance of AssemblyEntityBeanBase */
    public AssemblyEntityBase(String maprefUri) {
        super(maprefUri);
        setResourceOrder("Assembly");
    }
    
    /** Creates a new instance of AssemblyEntityBeanBase */
    public AssemblyEntityBase(String maprefUri, String project){
        super(maprefUri,project);
        setResourceOrder("Assembly");
    }
    
    String orderName="Assembly";
    public String getOrderName() {
        return this.orderName;
    }
    public void setOrderName(String orderName) {
        this.orderName=orderName;
    }
    
    HashMap resourceMap;
    public Object getResource(String key) {
        return resourceMap.get(key);
    }
    public void setResource(String key, Object resource) {
        resourceMap.put(key,resource);
    }
    
    public java.util.HashMap getResourceMap() {
        return resourceMap;
    }
    public void setResourceMap(java.util.HashMap resources) {
        this.resourceMap=resources;
    }
    
    String[] resources;
    public String[] getResources() {
        return resources;
    }
    public void setResources(String[] resources) {
        this.resources=resources;
    }
    
    String[] selectedResources;
    public String[] getSelectedResources() {
        return selectedResources;
    }
    public void setSelectedResources(String[] selectedResources) {
        this.selectedResources=selectedResources;
    }
    
    
    
    
    
}
