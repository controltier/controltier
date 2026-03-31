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
 * Boolean.java
 *
 * Created on January 9, 2004, 2:25 PM
 * $Id: Wrapper.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony.wrap;

import com.networkgps.itnav.colony.Marshallable;

import java.util.List;
import java.util.ArrayList;

import org.apache.log4j.Logger;
/**
 * Wrapper for any type of marshallable object.
 * @author greg
 */
public class Wrapper implements Marshallable{
    /** Holds value of property value. */
    private Object value;
    private List listValue;

    /** Creates a new instance of Wrapper */
    public Wrapper() {
        listValue = new ArrayList();
    }
    
    /** Creates a new instance of Wrapper */
    public Wrapper(Object value){
        this();
        if(value instanceof List){
            this.listValue =(List) value;
        }else{
            this.value=value;
        }
    }

    /**
     * Creates a new instance of Wrapper
     */
    public Wrapper(List value) {
        this();
        this.setListValue(value);
    }
    
    /** Getter for property value.
     * @return Value of property value.
     *
     */
    public Object getValue() {
        return this.value;
    }

    public List getListValue(){
        return this.listValue;
    }

    /** Setter for property value.
     * @param value New value of property value.
     *
     */
    public void setValue(Object value) {
        this.value = value;
    }
    
    public boolean booleanValue(){
        return ((Boolean)value).booleanValue();
    }
    public boolean booleanType(){
        return value instanceof Boolean;
    }
    
    public boolean stringType(){
        return value instanceof String;
    }
    public String stringValue(){
        return (String)value;
    }
    
    public boolean intType(){
        return value instanceof Integer;
    }
    
    public int intValue(){
        return ((Integer)value).intValue();
    }
    
    public boolean floatType(){
        return value instanceof Float;
    }
    
    public float floatValue(){
        return ((Float)value).floatValue();
    }


    public void setListValue(List listValue) {

        if (listValue == null) {
            this.listValue = new ArrayList();
        } else {
            this.listValue = listValue;
        }
    }
    public boolean listType(){
        return null != getListValue();
    }

    public String toString() {
        return "Wrapper{value: " + value + ", listValue: " + listValue+"}";
    }
}
