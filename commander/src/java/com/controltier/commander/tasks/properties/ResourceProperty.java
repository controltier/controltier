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

import com.controltier.ctl.CtlException;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Task;

/**
 * Abstract class that defines and implements basic interfaces to Ctl resource.properties accessor tasks
 * ControlTier Software Inc.
 * User: alexh
 * Date: Sep 2, 2004
 * Time: 1:50:13 PM
 *
 * @version $Revision: 9668 $
 */
public abstract class ResourceProperty extends Task {
    protected static final int TYPE_IDX = 1;
    protected static final int NAME_IDX = 2;
    protected static final int ATTR_IDX = 3;

    protected static final String SPLIT_PAT = "\\.";

    /**
     * Name of proerty to hold result
     */
    private String resultproperty;
    /**
     * Name of the field to lookup from property name
     */
    private String field;
    /**
     * Name of property that is parsed
     */
    private String inputproperty;
    /**
     * Name of the enties type. Used to lookup a property.
     */
    private String type;

    /**
     * Getter to type
     *
     * @return
     */
    protected String getType() {
        return type;
    }

    /**
     * Setter to type
     *
     * @param type name of resourceType/context.type
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * Getter to type
     *
     * @return
     */
    protected String getName() {
        return name;
    }

    /**
     * Name of the entity.
     *
     * @param name name of the object resourceName/context.name
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * holds name
     */
    private String name;

    /**
     * Getter to resultproperty
     *
     * @return
     */
    protected String getResultproperty() {
        return resultproperty;
    }

    /**
     * Setter to resultproperty
     *
     * @param resultproperty
     */
    public void setResultproperty(final String resultproperty) {
        this.resultproperty = resultproperty;
    }

    /**
     * Sets the result property if the value is not null. If the value
     * contains property references they are automatically replaced.
     * @param value result property value
     */
    protected void setAntResultpropertyNotNull(final String value) {
        if (null != value) {
            final String expanded = getProject().replaceProperties(value);
            getProject().setProperty(getResultproperty(), expanded);
        }
    }

    /**
     * Getter to field proeprty
     *
     * @return
     */
    protected String getField() {
        return field;
    }

    /**
     * Setter to field
     *
     * @param field name of the field
     */
    public void setField(final String field) {
        this.field = field;
    }

    /**
     * Getter to inputproperty
     *
     * @return
     */
    protected String getInputproperty() {
        return inputproperty;
    }

    /**
     * Setter to the property
     *
     * @param inputproperty Name of property to parse
     */
    public void setInputproperty(final String inputproperty) {
        this.inputproperty = inputproperty;
    }


    /**
     * Returns the type given the inputproperty name
     *
     * @param inputproperty
     * @return the resourceType value
     */
    protected String getType(final String inputproperty) {
        return inputproperty.split(SPLIT_PAT)[TYPE_IDX];
    }

    /**
     * Returns the name gien the inputprperty name
     *
     * @param inputproperty
     * @return the resourceName value
     */
    protected String getName(final String inputproperty) {
        if (null == inputproperty) throw new CtlException("inputproperty was null");
        return inputproperty.split(SPLIT_PAT)[NAME_IDX];
    }

    /**
     * Validate the task input
     */
    protected void validate() {
        if (null == resultproperty) {
            throw new BuildException("resultproperty attribute not set");
        }
        if (null == inputproperty && (null == type || null == name)) {
            throw new BuildException("inputproperty attribute not set");
        }
        /**
         if (null == field) {
         throw new BuildException("field attribute not set");
         }
         **/
    }

    /**
     * Must implement this to be an Ant task
     */
    public abstract void execute();


}
