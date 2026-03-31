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
// $Id: ClsDescImpl.java 5688 2006-01-14 20:00:28Z connary_scott $
//
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;
import com.hp.hpl.jena.rdf.model.Model;

import java.util.Collection;


/**
 * ClsDescImpl is a basic implementation of {@link ClsDesc}
 *
 * @author Greg Schueler
 * @version $Revision: 5688 $
 */

public class ClsDescImpl implements ClsDesc{
    private String order = null;
    private String name;
    private String superclassName;
    private String comment;
    boolean uniqueInstanceNames;
	boolean abstractRole;

    /**
     * Create a ClsDescImpl instance
     *
     *@param name the Type name
     * @param order the Order name
     * @param superClassName the name of the super Type
     * @param comment a string comment
     * @param uniqueInstanceNames the uniqueInstanceNames property value
     * @param abstractRole the abstract property value
     */
    public ClsDescImpl(String name, String order, String superClassName, String comment, boolean uniqueInstanceNames, boolean abstractRole) {
        this.setName(name);
        this.setOrderName(order);
        this.setSuperclassName(superClassName);
        this.setComment(comment);
        this.setUniqueInstanceNames(uniqueInstanceNames);
        this.setAbstract(abstractRole);
    }


    public String getOrderName() {
        return this.order;
    }

    public void setOrderName(String order) {
        this.order = order;
    }




    public boolean isAbstract() {
        return abstractRole;
    }

    public void setAbstract(boolean v) {
        abstractRole=v;
    }

    public boolean isUniqueInstanceNames() {
        return uniqueInstanceNames;
    }

    public void setUniqueInstanceNames(boolean b) {
        uniqueInstanceNames=b;
    }


    public String getSuperclassName() {
        return superclassName;
    }

    public void setSuperclassName(String superclassName) {
        this.superclassName = superclassName;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }


    public String toString() {
        return "EntityClsDesc:[name=" + getName() + ", comment: " + getComment()
                + ", superclassName=" + getSuperclassName() + ", orderName=" + getOrderName() 
                + "]";
    }
    
}
    