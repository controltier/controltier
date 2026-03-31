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
* SetTypeConstraint.java
* 
* User: greg
* Created: Jan 16, 2007 5:52:54 PM
* $Id: SetTypeConstraint.java 9668 2010-01-10 17:19:12Z ahonor $
*/
package com.controltier.commander.tasks.type;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.tasks.query.Util;
import com.controltier.commander.types.AllowedParents;
import com.controltier.commander.types.AllowedTypes;
import com.controltier.commander.types.AllowedValue;
import com.controltier.commander.types.SingletonTypes;
import com.controltier.commander.types.TypeReference;
import com.controltier.commander.types.type.EnforceConstrainedValues;
import com.controltier.commander.types.type.Operation;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;
import org.opendepo.utils.PropertiesUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;


/**
 * SetTypeConstraint task modifies the constraints placed on a property for a certain Type. <br> Example:<br>
 * <pre>
 * &lt;settypeconstraint entityclass="&lt;name&gt;" property="&lt;propuri/prefixed&gt;"
 * enforceconstrainedvalues="true/false" operation="add/remove/set"&gt;
 
 *  &lt;allowedtypes&gt;
 *      &lt;typeref name="&lt;typename&gt;"/&gt;
 *      &lt;typeref name="&lt;typename2&gt;"/&gt;
 *  &lt;/allowedtypes&gt;
 *  &lt;singletontypes&gt;
 *      &lt;typeref name="&lt;typename&gt;"/&gt;
 *      &lt;typeref name="&lt;typename2&gt;"/&gt;
 *  &lt;/singletontypes&gt;
 *  &lt;allowedvalue value="&lt;string/entityURI&gt;" default="true/false"/&gt;
 *
 * &lt;/set-type-constraint&gt;
 * </pre>
 * <p>
 * These are the attributes: <ul> <li>resourceType - the name of the Type to modify</li> <li>property - the URI of the
 * Property to be constrained.  This can be the full property URI, or can be used with these prefixes:
 * "rdf:","rdfs:","depo:","dsys:".  For example: "depo:deployment-runlevel", "depo:resources", "depo:referrers".</li>
 * <li>enforceconstrainedvalues - for String properties, if true it enforces that only the specified allowed/default
 * values can be selected.  If this attribute is unspecified, then the existing value will be maintained for "add" and
 * "remove" operations.</li> <li>operation - The value of this attribute determines how the attributes/elements supplied
 * to the task are used to modify the constraints on the property.  "add" means that the types/values specified are
 * added to the existing constraints. "remove" means they are removed from the existing constraints.  "set" means that
 * the constraints are set to exactly the values specified.  (The default operation is "add".) </li> </ul> </p>
 * <p>
 * If the "enforceconstrainedvalues" attribute is specified, it will always change the Property constraint whichever
 * operation is specified.  If you don't want the Enforce Constrained Values constraint on the Property to be modified,
 * then you should use a "add" or "remove" operation, and not specify the "enforceconstrainedvalues" attribute.  If you
 * use a "set" operation, then the constraint will be set to "false" by default if the attribute is not specified. </p>
 * <p>
 * The &lt;singletontypes&gt; element specifies that the "singleton" constraint on the supplied types is to be added (or
 * removed.)  Therefore, you need both a &lt;allowedtypes&gt; and &lt;singletontypes&gt; entry for each new Type that is
 * to be a singleton allowed type.  Specifiying just the &lt;singletontypes&gt; for a particular Type will only affect
 * whether the Allowed Type is a singleton or not, and so an "add" operation with only the &lt;singletontypes&gt; entry
 * will have no effect.
 * </p>
 * <p>
 * Note that the &lt;allowedparents&gt; element is available, but is currently disabled due to no clear use case. </p>
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9668 $
 * @ant.task name="settypeconstraint"
 */
public class SetTypeConstraint extends CommanderTaskBase {
    static Category logger = Category.getInstance(SetTypeConstraint.class.getName());

    public static final String ITNAV_ACTION_PATH = "/properties/ColonySetConstraint.do";

    /**
     * The name of the type to modify the property constraint of.
     */
    private String resourceType;
    /**
     * The URI of the property to modify the constraint of (certain prefixed URIs are allowed.)
     */
    private String property;
    /**
     * The Operation allowed: "add","remove" or "set".
     */
    private Operation operation;
    /**
     * The EnforceConstrainedValues value: either "true" or "false", or absent.
     */
    private EnforceConstrainedValues enforceConstrainedValues;
    /**
     * The set of TypeReferences for the Allowed Types for the constraint.
     */
    private AllowedTypes allowedClasses;
    /**
     * The set of TypeReferences for the Allowed Parents for the constraint.
     */
    private AllowedParents allowedParents;
    /**
     * The set of TypeReferences for the Singleton Allowed Types for the constraint.
     */
    private SingletonTypes singletonClasses;

    /**
     * The list of Allowedvalues for the constraint.
     */
    private ArrayList allowedValues = new ArrayList();

    /**
     * Execute the task.
     * @throws CtlException if an error occurs.
     */
    public void executeTask() throws CtlException {

        Properties requestProps = generateProperties();

        Wrapper wrap = new Wrapper();
        try {
            wrap.setValue(PropertiesUtil.stringFromProperties(requestProps));
        } catch (IOException e) {
            throw new CtlException("Error serializing properties: " + e.getMessage(), e);
        }

        HashMap params = new HashMap();
        params.put("project", getFrameworkProject());
        Marshallable bean = this.makeCommanderRequest(ITNAV_ACTION_PATH, params, wrap);

        if (null != bean /*&& bean instanceof ISettingEnt*/) {
            logger.warn("Unexpected bean response:" + getResponseMessage());
        }
    }

    public AllowedParents createAllowedParents() throws CtlException {
        if (null != allowedParents) {
            throw new CtlException("Only one AllowedParents type allowed.");
        }
        allowedParents = new AllowedParents();
        return allowedParents;
    }

    public AllowedTypes createAllowedTypes() throws CtlException {
        if (null != allowedClasses) {
            throw new CtlException("Only one AllowedTypes allowed");
        }
        allowedClasses = new AllowedTypes();
        return allowedClasses;
    }

    public SingletonTypes createSingletonTypes() throws CtlException {
        if (null != singletonClasses) {
            throw new CtlException("Only one SingletonTypes allowed");
        }
        singletonClasses = new SingletonTypes();
        return singletonClasses;
    }

    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if (null == getResourceType()) {
            throw new CtlException("resourceType attribute is required.");
        }
        if (null == getProperty()) {
            throw new CtlException("property attribute is required");
        }
    }

    /**
     * Produces the Properties to be sent to the server in the request.
     * @return Properties object containing the request properties.
     */
    private Properties generateProperties() {
        Properties props = new Properties();
        props.setProperty("resourceType", getResourceType());
        props.setProperty("propertyURI", Util.resolveUriWithPrefix(getProperty()));
        props.setProperty("comment", getComment());
        if (null != getEnforceConstrainedValues()) {
            props.setProperty("enforceConstrainedValues", getEnforceConstrainedValues().getValue());
        }
        props.setProperty("operation", null != getOperation() ? getOperation().getValue() : Operation.ADD);

        //set the allowedClasses
        int c = 0;
        if (null != allowedClasses) {
            for (Iterator i = allowedClasses.getTypes().iterator(); i.hasNext(); c++) {
                TypeReference type = (TypeReference) i.next();
                props.setProperty("allowedClasses." + c, type.getName());
            }
        }

        //set the allowedParents
        c = 0;
        if (null != allowedParents) {
            for (Iterator i = allowedParents.getTypes().iterator(); i.hasNext(); c++) {
                TypeReference type = (TypeReference) i.next();
                props.setProperty("allowedParents." + c, type.getName());
            }
        }

        //set the singletonAllowedClasses
        c = 0;
        if (null != singletonClasses) {
            for (Iterator i = singletonClasses.getTypes().iterator(); i.hasNext(); c++) {
                TypeReference type = (TypeReference) i.next();
                props.setProperty("singletonAllowedClasses." + c, type.getName());
            }
        }
        c = 0;

        for (Iterator i = allowedValues.iterator(); i.hasNext(); c++) {
            AllowedValue value = (AllowedValue) i.next();
            props.setProperty("allowedValues." + c, value.getValue());
            if (value.isDefault()) {
                props.setProperty("defaultValues." + c, value.getValue());
            }
        }

        return props;

    }

    public void addAllowedValue(AllowedValue allowedValue) {
        allowedValues.add(allowedValue);
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public EnforceConstrainedValues getEnforceConstrainedValues() {
        return enforceConstrainedValues;
    }

    public void setEnforceConstrainedValues(EnforceConstrainedValues enforceConstrainedValues) {
        this.enforceConstrainedValues = enforceConstrainedValues;
    }

    public ArrayList getAllowedValues() {
        return allowedValues;
    }

    public void setAllowedValues(ArrayList allowedValues) {
        this.allowedValues = allowedValues;
    }

    public Operation getOperation() {
        return operation;
    }

    public void setOperation(Operation operation) {
        this.operation = operation;
    }
}
