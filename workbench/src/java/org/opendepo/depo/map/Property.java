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

//
// $Id: Property.java 8702 2008-09-12 00:14:59Z gschueler $
//
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.Collection;


/**
 * The description of a constraint on the value of a property.
 *
 * @author Greg Schueler, Alex Honor
 * @version $Revision: 8702 $
 */
public interface Property extends PropertyDesc {

    /**
     * @return the domain Cls
     *
     * @throws DepoException
     */
    Cls getDomain() throws DepoException;

    /* UNIMPLEMENTED
     *
     * @param domain set the domain Cls
     * @throws DepoException
     */
    //void setDomain(Cls domain) throws DepoException;

    /*UNIMPLEMENTED
     *
     * @param range set the range Cls
     */
    //void setRange(Cls range);
    Collection getAllowedClses(ClsRef cls) throws DepoException;

    Collection getAllowedParents(ClsRef cls) throws DepoException;

    /**
     * @param domain set the allowed range classes for this property when applied to the given domain
     * @param clses
     *
     * @throws DepoException
     */
    void setAllowedClses(Cls domain, Collection clses) throws DepoException;

    void setAllowedParents(Cls domain, Collection parents) throws DepoException;

    /*UNIMPLEMENTED
     *
     * @param parents set the allowed parents
     */
    //void setAllowedParents(Collection parents);

    /**
     * Set the values allowed for this property on the given domain.
     *
     * @param domain the domain Cls to set the allowed values for
     * @param values the values
     *
     * @throws DepoException
     */
    void setAllowedValues(Cls domain, String[] values) throws DepoException;


    /**
     * Set the default values for this property on the given domain.
     *
     * @param domain the domain Cls to set the default values for
     * @param values the values
     *
     * @throws DepoException
     */
    void setDefaultValues(Cls domain, String[] values) throws DepoException;

   /**
     * Set the boolean flag for enforceFromAllowedValue
     *
     * @param b the boolean
     *
     * @throws DepoException
     */
    void setEnforceConstrainedValues(Cls domain, boolean b) throws DepoException;

    /**
      * Returns boolean signifying if choice should be set to enforce
      *
      *
      * @throws DepoException
      */
     boolean isEnforceConstrainedValues(Cls domain) throws DepoException;

    Collection getSingletonAllowedClses(ClsRef cls) throws DepoException;

    void setSingletonAllowedClses(Cls domain, Collection c) throws DepoException;

    boolean hasSingletonAllowedCls(Cls parentCls, ClsRef childClsRef) throws DepoException;

    /**
     * Return the URI of the type that defines the property override for this property in the given domain's type hierarchy
     * @param domain the domain class
     * @return URI of type defining property override in the given domain class' type hierarchy, or null if not found
     * @throws org.opendepo.depo.DepoException
     */
    String findInheritedPropertyOverride(Cls domain) throws DepoException;
}