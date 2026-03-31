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
 * TypeEntity.java
 *
 * Created on January 6, 2004, 5:13 PM
 * $Id: TypeEntity.java 7796 2008-02-12 22:15:33Z ahonor $
 */

package com.controltier.commander.types;

import com.controltier.ctl.CtlException;
import org.apache.regexp.RE;
import org.apache.regexp.RESyntaxException;

import java.util.StringTokenizer;

/**
 * Represents a map type
 *
 * @author alex
 */

public class TypeEntity {

    /**
     * Creates a new instance of TypeEntity
     */
    public TypeEntity() {
    }

    private String name;

    /**
     * Getter for property name.
     *
     * @return Value of property name.
     */
    public String getName() {
        return this.name;
    }

    /**
     * Setter for property name.
     *
     * @param name New value of property name.
     */
    public void setName(String name) {
        this.name = name;
    }

    private String description;

    /**
     * Getter for property description.
     *
     * @return Value of property description.
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Setter for property description.
     *
     * @param description New value of property description.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    private String superclass;

    /**
     * Getter for property superclass.
     *
     * @return Value of property superclass.
     */
    public String getSuperclass() {
        return this.superclass;
    }

    /**
     * Setter for property superclass.
     *
     * @param superclass New value of property superclass.
     */
    public void setSuperclass(String superclass) {
        this.superclass = superclass;
    }

    private boolean isAbstract = false;

    /**
     * Getter for property isAbstract.
     *
     * @return Value of property isAbstract.
     */
    public boolean getAbstract() {
        return this.isAbstract;
    }

    public boolean isAbstract() {
        return this.isAbstract;
    }

    /**
     * Setter for property isAbstract.
     *
     * @param isAbstract New value of property isAbstract.
     */
    public void setAbstract(boolean isAbstract) {
        this.isAbstract = isAbstract;
    }

    private boolean uniqueInstanceNames = true;

    /**
     * Getter for property uniqueInstanceNames.
     *
     * @return Value of property uniqueInstanceNames.
     */
    public boolean getUniqueInstanceNames() {
        return this.uniqueInstanceNames;
    }

    /**
     * Setter for property uniqueInstanceNames.
     *
     * @param uniqueInstanceNames New value of property uniqueInstanceNames.
     */
    public void setUniqueInstanceNames(boolean uniqueInstanceNames) {
        this.uniqueInstanceNames = uniqueInstanceNames;
    }

    public String getAllowedTypes() {
        return allowedTypes;
    }

    public void setAllowedTypes(final String allowedTypes) {
        this.allowedTypes = allowedTypes;
    }

    private String allowedTypes;

    public void validAttributes() throws CtlException {
        if (null != getName()) {
            if (!isValidName(getName())) {
                throw new CtlException("name attribute invalid.");
            }

        } else {
            throw new CtlException("TypeEntity requires 'name' attribute");
        }
        if (null == getSuperclass())
            throw new CtlException("TypeEntity requires 'superclass' attribute");
        if (null == getDescription())
            throw new CtlException("TypeEntity requires 'description' attribute");
        if (null != allowedTypes) {
            final String delim = ",";
            StringTokenizer st = new StringTokenizer(allowedTypes, delim);
            while (st.hasMoreTokens()) {
                String s = st.nextToken();
                if (s.equals(delim)) {
                    continue;
                } else {
                    if (!isValidName(s)) {
                        throw new CtlException("allowedType '" + s + "' is not a valid type name.");
                    }
                }
            }
        }
    }

    /**
     * utility method to check type name for basic validity.
     *
     * @param s
     * @return
     */
    private boolean isValidName(final String s) {
        //XXX: regex used to come from DepoConstants before a common jar was used...should be shared value tho
        final String pattern = "^[a-zA-Z][-_a-zA-Z0-9+]*$";
        try {
            final RE r = new RE(pattern);
            return r.match(getName());
        } catch (RESyntaxException e) {
            throw new CtlException("failed validating name attribute.");
        }
    }
}
