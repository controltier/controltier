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
// $Id: Cls.java 8723 2008-10-03 22:09:02Z gschueler $
//

package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;

import java.util.*;

import com.controltier.model.gen.ClsRep;


/**
 * Interface for manipulating and querying for information about a Type in the model.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 8723 $
 */
public interface Cls extends ClsDesc, ClsMapRef, ClsRep {

    /**
     * @return the map associated with the Cls.
     */
    public Map getKnowledgeMap();

    /**
     * Create an instance of this class.
     *
     * @param name name of the instance
     *
     * @return the instance
     *
     * @throws DepoException
     */
    public Instance createDirectInstance(String name) throws DepoException;

    /**
     * @return the number of instances of this class
     */
    public int getDirectInstanceCount();

    /**
     * @return the direct instances
     */
    public Collection getDirectInstances() throws DepoException;

    /**
     * @return the number of subclasses
     */
    public int getDirectSubclassCount();

    /**
     * @return the direct subclasses
     */
    public Collection getDirectSubclasses();

    /**
     * @return the number of instances of this or any subclass
     */
    public int getInstanceCount() throws DepoException;

    /**
     * @return the instances of this or any subclass
     */
    public Collection getInstances()  throws DepoException;

    /**
     * @return all subclasses
     */
    public Collection getSubclasses();

    /**
     * @return the Cls for the superclass
     */
    public Cls getSuperclass();

    /**
     * @param cls reference to a Type
     *
     * @return true if this class has cls as a superclass
     */
    public boolean hasSuperclass(ClsRef cls);

    /**
     * Set whether this class is concrete or abstract.
     *
     * @param abstr true to set to abstract, false to set to concrete
     *
     * @throws DepoException
     */
    public void setAbstract(boolean abstr) throws DepoException;

    /**
     * Set whether this class requires instances to be uniquely named.
     *
     * @param b true to require unique names
     *
     * @throws DepoException
     */
    public void setUniqueInstanceNames(boolean b) throws DepoException;

    /**
     * @return the Cls representing the order of this class
     */
    public Cls getOrder() throws DepoException;

    /**
     * @return associated properties as a Collection of  Property objects
     */
    public Collection getProperties() throws DepoException;

    /**
     * Search for instances that have a property value matching a regular expression.
     *
     * @param property the property
     * @param regexp   the regular expression
     *
     * @return a Collection of Instance objects
     */
    public Collection propertyValueRegexQuery(Property property, String regexp) throws DepoException;

    /**
     * Return a mapping of Property URIs to attribute namees.
     * @return
     */
    public java.util.Map getAttributeMap();

    /**
     * Return a mapping of Property URIs to attribute names for all attributes inherited from super types.
     *
     * @return
     */
    public java.util.Map getInheritedAttributeMap();

    /**
     * Return a mapping of attribute name to default values.
     * @return
     */
    public java.util.Map getAttributeDefaultsMap();

    /**
     * Return a mapping of attribute name to default values for all attriute defaults inherited from super types.
     * @return
     */
    public java.util.Map getInheritedAttributeDefaultsMap();

    /**
     * Returns a list of the super class names making up the super class ancestry for this Cls, in order from
     * closest ancestor to farthest.
     * @return List of superclass names.
     * @throws org.opendepo.depo.DepoException
     */
    List getSuperclassList() throws DepoException;
}
