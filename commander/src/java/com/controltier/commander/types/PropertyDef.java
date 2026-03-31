/*
 * Property.java
 * 
 * User: greg
 * Created: Sep 14, 2006 3:26:46 PM
 * $Id: PropertyDef.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;


/**
 * Property is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 * @ant.type name="prop"
 */
public class PropertyDef {
    private String name;
    private String value;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public void validateAttributes(){
        if(null==getName()){
            throw new CtlException("name required");
        }
        if(null==getValue()){
            throw new CtlException("value required");
        }
    }
}
