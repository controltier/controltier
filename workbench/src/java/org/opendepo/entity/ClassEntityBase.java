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
 * ClassEntityBeanBase.java
 *
 * Created on September 15, 2003, 4:10 PM
 * $Id: ClassEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.HashMap;
import java.util.Collection;

/**
 * Mutable ClassEntity bean implementation.
 * @author greg
 */
abstract class ClassEntityBase extends ResourceEntityBase implements ClassEntity {
    
    /** Creates a new instance of ClassEntityBeanBase */
    public ClassEntityBase() {
        super();
        setResourceOrder("Class");
    }
    /** Creates a new instance of ClassEntityBeanBase */
    public ClassEntityBase(String maprefUri) {
        super(maprefUri);
        setResourceOrder("Class");
    }
    
    /** Creates a new instance of ClassEntityBeanBase */
    public ClassEntityBase(String maprefUri, String project) {
        super(maprefUri,project);
        setResourceOrder("Class");
    }
    
    boolean isAbstract;
    public boolean isAbstract(){
        return this.isAbstract;
    }
    boolean isUniqueInstanceNames;
    public boolean isUniqueInstanceNames() {
        return isUniqueInstanceNames;
    }
    public void setUniqueInstanceNames(boolean isUnique){
        this.isUniqueInstanceNames=isUnique;
    }

    public void setAbstract(boolean isAbstract){
        this.isAbstract=isAbstract;
    }
    
    String role;
    public String getRole(){
        return this.role;
    }
    public void setRole(String role){
        this.role=role;
    }
    
    String resourceSupertype;
    public String getResourceSupertype(){
        return this.resourceSupertype;
    }
    public void setResourceSupertype(String superclass){
        this.resourceSupertype=resourceSupertype;
    }
    
    Collection directSubclasses;
    public Collection getDirectSubclasses(){
        return this.directSubclasses;
    }
    public void setDirectSubclasses(Collection directSubclasses){
        this.directSubclasses=directSubclasses;
    }
    
    String[] propertiesUris;
    public String[] getPropertiesUris(){
        return propertiesUris;
    }
    public void setPropertiesUris(String[] propertiesUris){
        this.propertiesUris=propertiesUris;
    }
    
    HashMap propertiesMap;
    public HashMap getPropertiesMap() {
        return this.propertiesMap;
    }
    public void setPropertiesMap(HashMap propertiesMap){
        this.propertiesMap=propertiesMap;
    }
    
}
