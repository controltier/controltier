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
* ColonySetConstraint.java
* 
* User: greg
* Created: Jan 17, 2007 11:49:28 AM
* $Id: ColonySetConstraint.java 9673 2010-01-10 18:09:08Z ahonor $
*/
package com.networkgps.itnav.properties;

import com.networkgps.itnav.instances.PropertyEntity;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.utils.PropertiesUtil;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.HashSet;
import java.util.Arrays;


/**
 * ColonySetConstraint action bean performs a modification of a type's property constraint based on input from a Colony
 * request. The input comes from the "colonyString" input parameter, which must parse into Properties format. These are
 * the input properties:
 * <p/>
 * <ul> <li>resourceType - type name </li> <li>propertyURI - URI of property to modify</li> <li>comment - modification
 * comment </li> <li>operation - operation to perform: "add","remove","set".  If unspecified, "add" is used.
 * <li>enforceConstrainedValues - true/false.  sets the string values to be enforced or not.</li> <li>allowedClasses.* -
 * each entry starting with "allowedClasses." is a Type name used as an Allowed Class.</li> <li>allowedParents.* - each
 * entry starting with "allowedParents." is a Type name used as an Allowed Parent.</li> <li>singletonAllowedClasses.* -
 * each entry starting with "singletonAllowedClasses." is a Type name used as a Singleton Allowed Class.</li>
 * <li>allowedValues.* - each entry starting with "allowedValues." is a Type name used as an Allowed Value.</li>
 * <li>defaultValues.* - each entry starting with "defaultValues." is a Type name used as a Default Value.</li> </ul>
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class ColonySetConstraint extends Bean {
    private String colonyString;
    private static Logger logger = Logger.getLogger(ColonySetConstraint.class);

    public Object go() throws Exception {
        validProject();
        if (null == getColonyString()) {
            throw new ResourceException("colonyString input expected (properties format)");
        }


        Properties props = PropertiesUtil.propertiesFromString(getColonyString());
        logger.debug("Properties from colony request: " + props);
        String resourceType = props.getProperty("resourceType");
        String prop = props.getProperty("propertyURI");
        setResourceType(resourceType);
        getPropertyEntity().setResourceType(resourceType);
        getPropertyEntity().setMaprefUri(prop);
        getPropertyEntity().setDomainCls(resourceType);
        getPropertyEntity().setAuthor(getContext().getUserName());
        getPropertyEntity().setComment(props.getProperty("comment"));
        String operation = props.getProperty("operation");
        if (null == operation) {
            operation = "add";
        }
        Collection allowedClassesSet = PropertiesUtil.listPropertiesWithPrefix(props, "allowedClasses.");
        Collection allowedParents = PropertiesUtil.listPropertiesWithPrefix(props, "allowedParents.");
        Collection singletonClasses = PropertiesUtil.listPropertiesWithPrefix(props, "singletonAllowedClasses.");
        Collection allowedValues = PropertiesUtil.listPropertiesWithPrefix(props, "allowedValues.");
        Collection defaultValues = PropertiesUtil.listPropertiesWithPrefix(props, "defaultValues.");
        boolean isEnforceConstrainedValues = "true".equals(props.getProperty("enforceConstrainedValues"));

        if ("set".equals(operation)) {
            //if "set" operation, use all user supplied values to replace existing ones.

        } else {
            //else if "add" or "remove", use the user supplied values to modify the existing ones.
            //also, maintain the "isEnforceConstrainedValues" value unless specified in the input
            Bean propBean = Access.getInstance(prop, resourceType, getFrameworkProject(), false);
            PropertyEntity loaded = propBean.getPropertyEntity();

            HashSet allowedClassesHash = new HashSet();
            if (null != loaded.getAllowedClasses()) {
                allowedClassesHash.addAll(loaded.getAllowedClasses());
            }
            HashSet allowedParentsHash = new HashSet();
            if (null != loaded.getAllowedParents()) {
                allowedParentsHash.addAll(loaded.getAllowedParents());
            }
            HashSet singletonClassesHash = new HashSet();
            if (null != loaded.getSingletonAllowedClasses()) {
                singletonClassesHash.addAll(loaded.getSingletonAllowedClasses());
            }
            HashSet allowedValuesHash = new HashSet();
            if (null != loaded.getAllowedValues() && loaded.getAllowedValues().length > 0) {
                allowedValuesHash.addAll(Arrays.asList(loaded.getAllowedValues()));
            }
            HashSet defaultValuesHash = new HashSet();
            if (null != loaded.getDefaultValues() && loaded.getDefaultValues().length > 0) {
                defaultValuesHash.addAll(Arrays.asList(loaded.getDefaultValues()));
            }
            if (null == props.getProperty("enforceConstrainedValues")) {
                isEnforceConstrainedValues = loaded.isEnforceConstrainedValues();
            }

            if ("remove".equals(operation)) {
                allowedClassesHash.removeAll(allowedClassesSet);
                allowedParentsHash.removeAll(allowedParents);
                singletonClassesHash.removeAll(singletonClasses);
                allowedValuesHash.removeAll(allowedValues);
                defaultValuesHash.removeAll(defaultValues);
            } else {
                allowedClassesHash.addAll(allowedClassesSet);
                allowedParentsHash.addAll(allowedParents);
                singletonClassesHash.addAll(singletonClasses);
                allowedValuesHash.addAll(allowedValues);
                defaultValuesHash.addAll(defaultValues);
            }
            allowedClassesSet = allowedClassesHash;
            allowedParents = allowedParentsHash;
            singletonClasses = singletonClassesHash;
            allowedValues = allowedValuesHash;
            defaultValues = defaultValuesHash;
        }

        //now convert properties input to allowedClasses
        //store as the PropertyEntity.selectedAllowedClasses String[]
        getPropertyEntity().setSelectedAllowedClassesNames(allowedClassesSet);

        //convert allowedParents
        getPropertyEntity().setSelectedAllowedParentsNames(allowedParents);

        //convert singletonAllowedClasses
        HashMap map = new HashMap();
        for (Iterator i = singletonClasses.iterator(); i.hasNext();) {
            String clsName = (String) i.next();
            map.put(clsName, "true");
        }
        getPropertyEntity().setIsaSingletonAllowedClassesMap(map);

        //convert allowedValues
        logger.debug("Saw allowedValues: " + allowedValues);
        getPropertyEntity().setAllowedValues((String[]) allowedValues.toArray(new String[allowedValues.size()]));

        //get "enforceConstrainedValues" property
        getPropertyEntity().setEnforceConstrainedValues(isEnforceConstrainedValues);

        //convert defaultValues
        logger.debug("Saw defaultValues: " + defaultValues);
        getPropertyEntity().setDefaultValues((String[]) defaultValues.toArray(new String[defaultValues.size()]));


        Access.store(this);

        //TODO: better response information...
        addColonyResponse("Ok");

        return null;
    }


    public String getColonyString() {
        return colonyString;
    }

    public void setColonyString(String colonyString) {
        this.colonyString = colonyString;
    }
}
