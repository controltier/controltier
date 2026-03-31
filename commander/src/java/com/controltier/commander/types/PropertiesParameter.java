/*
 * PropertiesParameter.java
 * 
 * User: greg
 * Created: Sep 14, 2006 3:01:44 PM
 * $Id: PropertiesParameter.java 6548 2006-09-28 00:12:39Z gschueler $
 */
package com.controltier.commander.types;


import java.util.ArrayList;
import java.util.Properties;
import java.util.Iterator;


/**
 * PropertiesParameter is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 6548 $
 * @ant.type name="propertiesparameter"
 */
public class PropertiesParameter {

    private ArrayList properties = new ArrayList();

    public void addProp(PropertyDef propertyDef){
        properties.add(propertyDef);
    }

    public Properties getProperties(){
        Properties props = new Properties();
        for (Iterator iterator = properties.iterator(); iterator.hasNext();) {
            PropertyDef propertyDef = (PropertyDef) iterator.next();
            props.setProperty(propertyDef.getName(), propertyDef.getValue());
        }
        return props;
    }
}
