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

package com.controltier.commander.tasks.properties;

import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.types.EnumeratedAttribute;
import org.opendepo.depo.map.vocabulary.Types;

/**
 * <ref-prop
 * name="app.port"
 * resourceOrder="Setting"
 * resourceField="value"
 * resultproperty="ref.value"/>
 * <p/>
 * ControlTier Software Inc.
 * User: alexh
 * Date: Oct 27, 2004
 * Time: 9:50:16 AM
 * @version $Revision: 5690 $
 * @ant.task name="reference-property"
 */
public class ReferenceProperty extends ResourceProperty {

    private String resourceOrder;

    public void setResourceOrder(final ResourceOrder ro) {
        resourceOrder = ro.getValue();
    }

    private String resourceField;

    public void setResourceField(final String field) {
        resourceField = field;
    }

    public void validate() {
        if (null == resourceField) log("resourceFiled set null", Project.MSG_ERR);
    }

    public void execute() {
        log("reference name: " + getName(), Project.MSG_DEBUG);
        setType("Reference");

        if (resourceOrder.equals(Types.Setting.getLocalName())) {
            final SettingProperty p = new SettingProperty();
            p.setProject(getProject());
            p.setOwningTarget(p.getOwningTarget());
            final SettingProperty.PropField field = new SettingProperty.PropField();
            if (!field.containsValue(resourceField)) {
                throw new BuildException("unsupported field: " + resourceField);
            }
            field.setValue(resourceField);
            p.setField(field);
            p.setName(getResourceName());
            p.setType(getResourceType());
            p.setResultproperty(getResultproperty());
            log("calling: " + p.toString(), Project.MSG_DEBUG);
            p.execute();
        } else if (resourceOrder.equals(Types.Package.getLocalName())) {
            final PackageProperty p = new PackageProperty();
            p.setProject(getProject());
            p.setOwningTarget(p.getOwningTarget());
            final PackageProperty.PropField field = new PackageProperty.PropField();
            if (!field.containsValue(resourceField)) {
                throw new BuildException("unsupported field: " + resourceField);
            }
            field.setValue(resourceField);
            p.setField(field);
            p.setName(getResourceName());
            p.setType(getResourceType());
            p.setResultproperty(getResultproperty());
            log("calling: " + p.toString(), Project.MSG_DEBUG);
            p.execute();
        } else if (resourceOrder.equals(Types.Deployment.getLocalName())) {
            final DeploymentProperty p = new DeploymentProperty();
            p.setProject(getProject());
            p.setOwningTarget(p.getOwningTarget());
            final DeploymentProperty.PropField field = new DeploymentProperty.PropField();
            if (!field.containsValue(resourceField)) {
                throw new BuildException("unsupported field: " + resourceField);
            }
            field.setValue(resourceField);
            p.setField(field);
            p.setName(getResourceName());
            p.setType(getResourceType());
            p.setResultproperty(getResultproperty());
            log("calling: " + p.toString(), Project.MSG_DEBUG);
            p.execute();
        } else {
            throw new BuildException("resourceOrder unrecognized: " + resourceOrder);
        }
    }


    /**
     * Example reference data:
     * reference.apacheRef.resource-name = apache
     * reference.apacheRef.resource-project = ContentApp
     * reference.apacheRef.resource-type  =  Apache
     */

    /**
     * Get the resource-name
     *
     * @return
     */
    public String getResourceName() {
        final String propName = "reference." + getName() + ".resource-name";
        if (!getProject().getProperties().containsKey(propName)) {
            throw new BuildException(propName + " property not found");
        }
        return getProject().getProperty(propName);
    }


    /**
     * get the resource-type
     *
     * @return
     */
    public String getResourceType() {
        final String propName = "reference." + getName() + ".resource-type";
        if (!getProject().getProperties().containsKey(propName)) {
            throw new BuildException(propName + " property not found");
        }

        return getProject().getProperty(propName);
    }


    public static class ResourceOrder extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{Types.Setting.getLocalName(),
                                Types.Package.getLocalName(),
                                Types.Deployment.getLocalName()};
        }
    }
}
