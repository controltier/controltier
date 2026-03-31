/*
 * ResourceChoice.java
 * 
 * User: greg
 * Created: Sep 25, 2006 4:45:48 PM
 * $Id: ResourceChoice.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;

import java.util.ArrayList;
import java.util.Iterator;


/**
 * ResourceChoice defines a URI for a resource, and a collection of embedded properties.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public class ResourceChoice {
    private String maprefUri;
    private ArrayList props=new ArrayList();

    public void add(PropertyDef property){
        getProps().add(property);
    }

    public void validateAttributes(){
        if(null==getMaprefUri()){
            throw new CtlException("maprefUri is required");
        }
        for (Iterator i = getProps().iterator(); i.hasNext();) {
            PropertyDef def = (PropertyDef) i.next();
            def.validateAttributes();
        }
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public ArrayList getProps() {
        return props;
    }
}
