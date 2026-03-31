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
 * EntityBeanBase.java
 *
 * Created on September 15, 2003, 2:39 PM
 * $Id: EntityBeanBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;
/**
 * Abstract base class for Entity subclass bean implementations
 * @author greg
 */
 abstract class EntityBeanBase implements EntityBean {
    
    
    /**
     * Create a EntityBeanBase 
     */
    public EntityBeanBase() {
        super();
    }
    
    /**
     * Create a EntityBeanBase
     * @param maprefUri the Entity's URI
     */
    public EntityBeanBase(String maprefUri ) {
        this();
        setMaprefUri( maprefUri );
    }
    
    /**
     * Create a EntityBeanBase
     * @param maprefUri the Entity's URI
     * @param project the Depot name
     */
    public EntityBeanBase(String maprefUri, String project ) {
        this( maprefUri );
        setFrameworkProject( project );
    }
    
    
    private String description = "";
    /** the description of the entity */
    public String getDescription() {return this.description;}
    public void setDescription(String desc) {this.description = desc;}
    
    
    private String project = null;
    public String getFrameworkProject() {return this.project;}
    public void setFrameworkProject(String project) {this.project = project;}
    
    private String resourceType = null;
    public String getResourceType() {return this.resourceType;}
    public void setResourceType(String cls) {this.resourceType = cls;}
    
    public abstract String getResourceOrder() ;
    public abstract void setResourceOrder(String order);
    
    private String resourceName = "";
    public String getResourceName() {return this.resourceName;}
    public void setResourceName(String name) {this.resourceName = name;}
    
    private String maprefUri = null;
    public String getMaprefUri() {return this.maprefUri;}
    public void setMaprefUri(String uri) {this.maprefUri = uri;}
    
    private String author = "";
    public String getAuthor() {return this.author;}
    public void setAuthor(String author) {this.author = author;}
    
    Collection descriptionDefaultsCollection;
    
    
    public Collection getDescriptionDefaultsCollection(){ return descriptionDefaultsCollection; }
    public void setDescriptionDefaultsCollection(Collection descriptionDefaultsCollection) {
        this.descriptionDefaultsCollection=descriptionDefaultsCollection;
    }
    
    /** Holds value of property resourceNameDefaultsCollection. */
    private Collection resourceNameDefaultsCollection;
    
    /** Getter for property resourceNamesDefaultsCollection.
     * @return Value of property resourceNamesDefaultsCollection.
     *
     */
    public Collection getResourceNameDefaultsCollection() {
        return this.resourceNameDefaultsCollection;
    }
    
    /** Setter for property resourceNamesDefaultsCollection.
     * @param resourceNamesDefaultsCollection New value of property resourceNamesDefaultsCollection.
     *
     */
    public void setResourceNameDefaultsCollection(Collection resourceNameDefaultsCollection) {
        this.resourceNameDefaultsCollection = resourceNameDefaultsCollection;
    }

    /**
     * Checks if the entity has project, class and name defined
     * @return true if project, class and name are defined
     */
    public boolean isObjectContext() {
        return  null != resourceName && null != resourceType && null != project;
    }

}
