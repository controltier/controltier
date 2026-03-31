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

import com.controltier.ctl.Constants;
import com.controltier.ctl.Constants;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.types.EnumeratedAttribute;
import com.controltier.ctl.Constants;


/**
 * Property accessor for the deployment order of properties.
 * <p/>
 * <deploymentproperty resultproperty="my.result" field="type" inputproperty="deployment.Type.name.doc"/>
 * ControlTier Software Inc.
 * User: alexh
 * Date: Sep 2, 2004
 * Time: 1:46:41 PM
 * @version $Revision: 9668 $
 * @ant.task name="deployment-property"
 */
public class DeploymentProperty extends ResourceProperty {

    /**
     * reference to field
     */
    private String field;

    /**
     * Setter to field
     *
     * @param f a <code>PropField</code> value
     */
    public void setField(final PropField f) {
        field = f.getValue();
    }

    /**
     * Executes the task
     */
    public void execute() {
        validate();

        if (field.equals(Constants.PROPERTY_RES_TYPE_FIELD)) {
            setAntResultpropertyNotNull(getType(getInputproperty()));
        } else if (field.equals(Constants.PROPERTY_RES_NAME_FIELD)) {
            setAntResultpropertyNotNull(getName(getInputproperty()));
        } else if (field.equals(Constants.PROPERTY_RES_DOC_FIELD)) {
            setAntResultpropertyNotNull(getDoc(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_RES_MAPREF_FIELD)) {
            setAntResultpropertyNotNull(getMapref(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_RES_PROX_FIELD)) {
            setAntResultpropertyNotNull(getProximity(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_DEP_RUNLEVEL_FIELD)) {
            setAntResultpropertyNotNull(getRunlevel(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_DEP_BASEDIR_FIELD)) {
            setAntResultpropertyNotNull(getBasedir(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_DEP_CONTROLLER_FIELD)) {
            setAntResultpropertyNotNull(getController(getType(), getName()));
        }
    }

    /**
     * Returns the runlevel
     *
     * @param type the resourceType
     * @param name the resourceName
     * @return
     */
    private String getRunlevel(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("deployment.").append(type + ".").append(name + ".").append(Constants.PROPERTY_DEP_RUNLEVEL_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the basedir
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getBasedir(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("deployment.").append(type + ".").append(name + ".").append(Constants.PROPERTY_DEP_BASEDIR_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the controller
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getController(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("deployment.").append(type + ".").append(name + ".").append(Constants.PROPERTY_DEP_CONTROLLER_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the doc
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getDoc(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("deployment.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_DOC_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the mapref-uri
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getMapref(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("deployment.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_MAPREF_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the target-proximity
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getProximity(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("deployment.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_PROX_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Validates the task input
     */
    protected void validate() {
        super.validate();
        if (null == getInputproperty()) {
            if (null == getType()) {
                throw new BuildException("type attribute not set");
            }
            if (null == getName()) {
                throw new BuildException("name attribute not set");
            }
        } else {
            final String value = getProject().getProperty(getInputproperty());
            if (null == value) {
                throw new BuildException("inputproperty specified does not exist.");
            }
            final String[] stringTokens = getInputproperty().split(SPLIT_PAT);
            if (stringTokens.length != 4) {
                throw new BuildException("malformed inputproperty: " + getInputproperty()
                        + ", numtokens=" + stringTokens.length);
            }
            setType(getType(getInputproperty()));
            setName(getName(getInputproperty()));
        }
    }

    /**
     * enumeration of property fields
     */
    public static class PropField extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{Constants.PROPERTY_RES_TYPE_FIELD,
                                Constants.PROPERTY_RES_NAME_FIELD,
                                Constants.PROPERTY_RES_DOC_FIELD,
                                Constants.PROPERTY_RES_MAPREF_FIELD,
                                Constants.PROPERTY_RES_PROX_FIELD,
                                Constants.PROPERTY_DEP_RUNLEVEL_FIELD,
                                Constants.PROPERTY_DEP_CONTROLLER_FIELD
            };
        }
    }

}
