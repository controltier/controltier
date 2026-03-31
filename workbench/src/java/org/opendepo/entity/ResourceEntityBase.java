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
 * $Id: ResourceEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;


import org.opendepo.depo.map.Instance;

import java.util.Collection;
import java.util.HashMap;


/**
 * Mutable ResourceEntity bean.
 *
 * @author greg
 */
abstract class ResourceEntityBase extends EntityBeanBase implements ResourceEntity, EntityWrapper {
    private Instance entityInstance;
    private String deploymentControllerModuleUri;
    private String deploymentControllerModuleName;

    /**
     * Create a ResourceEntityBeanBase
     */
    public ResourceEntityBase() {
        super();
        setResourceOrder("Resource");
    }

    /**
     * Create a ResourceEntityBeanBase
     */
    public ResourceEntityBase(String maprefUri) {
        super(maprefUri);
    }

    /**
     * Create new ResourceEntityBeanBase
     *
     * @param maprefUri the Entity's URI
     * @param project     the project project
     */
    public ResourceEntityBase(String maprefUri, String project) {
        super(maprefUri, project);
    }


    private String resourceOrder = "Resource"; // safe default

    public String getResourceOrder() {return this.resourceOrder;}

    public void setResourceOrder(String order) {this.resourceOrder = order;}


    String comment = "";

    public String getComment() {
        return this.comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    String creator;

    public String getCreator() {
        return this.creator;
    }

    public void setCreator(String creator) {
        this.creator = creator;
    }

    String lastModified;

    public String getLastModified() {
        return lastModified;
    }

    public void setLastModified(String lastmod) {
        this.lastModified = lastmod;
    }

    Collection properties = null;

    public Collection getProperties() {
        return properties;
    }

    public void setProperties(Collection properties) {
        this.properties = properties;
    }

    HashMap referers = null;

    public java.util.HashMap getReferers() {
        return referers;
    }

    public void setReferers(java.util.HashMap referers) {
        this.referers = referers;
    }

    public Instance getEntityInstance() {
        return entityInstance;
    }

    public void setEntityInstance(Instance mapInstance) {
        this.entityInstance = mapInstance;
    }

    /**
     * return an EntityBean with data from this Entity. Implementations create a new instance of the appropriate
     * EntityBean subclass, then call initEntityBean()
     */
    public EntityBean getEntityBean() {
        ResourceEntityBeanBase rebb = new ResourceEntityBeanBase(getMaprefUri(), getFrameworkProject());
        return initEntityBean(rebb);
    }

    /**
     * initialize the properties for an entityBean based on the properties for this Entity.
     * <p/>
     * Implementations should call super.initEntityBean() if overriding this method.
     *
     * @param eb an EntityBean instance to initialize
     *
     * @throws ClassCastException if the EntityBean is not a compatible type
     */
    public EntityBean initEntityBean(EntityBean eb) {
        if (!(eb instanceof ResourceEntityBean)) {
            throw new ClassCastException("EntityBean is not a ResourceEntityBean: " + eb.getClass().getName());
        }
        ResourceEntityBean reb = (ResourceEntityBean) eb;

        reb.setAuthor(getAuthor());
        reb.setComment(getComment());
        reb.setCreator(getCreator());
        reb.setDescription(getDescription());
        reb.setDescriptionDefaultsCollection(getDescriptionDefaultsCollection());
        reb.setResourceType(getResourceType());
        reb.setResourceName(getResourceName());
        reb.setResourceNameDefaultsCollection(getResourceNameDefaultsCollection());
        reb.setResourceOrder(getResourceOrder());
        reb.setLastModified(getLastModified());
        reb.setProperties(getProperties());
        reb.setReferers(getReferers());
        return reb;
    }

    public String getDeploymentControllerModuleUri() {
        return deploymentControllerModuleUri;
    }

    public void setDeploymentControllerModuleUri(String deploymentControllerModuleUri) {
        this.deploymentControllerModuleUri = deploymentControllerModuleUri;
    }

    public String getDeploymentControllerModuleName() {
        return deploymentControllerModuleName;
    }

    public void setDeploymentControllerModuleName(String deploymentControllerModuleName) {
        this.deploymentControllerModuleName = deploymentControllerModuleName;
    }
}

