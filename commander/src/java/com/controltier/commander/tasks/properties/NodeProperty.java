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
 * Property accessor for the node order of properties.
 * <p/>
 * <nodeproperty resultproperty="my.result" field="name" inputproperty="node.Node.name.doc"/>
 * ControlTier Software Inc.
 * User: alexh
 * Date: Sep 2, 2004
 * Time: 1:46:41 PM
 * @version $Revision: 9668 $
 * @ant.task name="node-property"
 */
public class NodeProperty extends ResourceProperty {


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
        } else if (field.equals(Constants.PROPERTY_NODE_OSFAMILY_FIELD)) {
            setAntResultpropertyNotNull(getOsfamily(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_NODE_OSNAME_FIELD)) {
            setAntResultpropertyNotNull(getOsname(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_NODE_OSVERSION_FIELD)) {
            setAntResultpropertyNotNull(getOsversion(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_NODE_OSARCH_FIELD)) {
            setAntResultpropertyNotNull(getOsarch(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_NODE_HOSTNAME_FIELD)) {
            setAntResultpropertyNotNull(getHostname(getType(), getName()));
        }
    }


    /**
     * Returns the os-family
     *
     * @param type the resourceType
     * @param name the resourceName
     * @return
     */
    private String getOsfamily(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_NODE_OSFAMILY_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the os-name
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getOsname(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_NODE_OSNAME_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the os-version
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getOsversion(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_NODE_OSVERSION_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the os-arch
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getOsarch(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_NODE_OSARCH_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the hostname
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getHostname(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_NODE_HOSTNAME_FIELD);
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
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_DOC_FIELD);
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
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_MAPREF_FIELD);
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
        sb.append("node.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_PROX_FIELD);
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
                                Constants.PROPERTY_NODE_OSFAMILY_FIELD,
                                Constants.PROPERTY_NODE_OSVERSION_FIELD,
                                Constants.PROPERTY_NODE_OSNAME_FIELD,
                                Constants.PROPERTY_NODE_OSARCH_FIELD,
                                Constants.PROPERTY_NODE_HOSTNAME_FIELD
            };
        }
    }

}
