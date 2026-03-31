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
 * ResourceEntityBeanBase.java
 *
 * Created on September 15, 2003, 2:33 PM
 * $Id: ResourceEntityBeanBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.HashMap;

/**
 * Mutable ResourceEntity bean.
 * @author greg
 */
public class ResourceEntityBeanBase extends ResourceEntityBase implements ResourceEntityBean{
    
    
    /**
     * Create a ResourceEntityBeanBase
     */
    public ResourceEntityBeanBase() {
        super();
        setResourceOrder("Resource");
    }
    
    /**
     * Create a ResourceEntityBeanBase
     */
    public ResourceEntityBeanBase(String maprefUri ) {
        super( maprefUri );
    }
    
    /**
     * Create new ResourceEntityBeanBase
     * @param maprefUri the Entity's URI
     * @param project the project project
     */
    public ResourceEntityBeanBase(String maprefUri, String project ) {
        super( maprefUri,project );
    }
    
    public void setProperties(java.util.Collection properties) {
    }    
    
}

