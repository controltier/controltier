/*
 * ListAvailableSupertypes.java
 * 
 * User: greg
 * Created: Jun 13, 2006 1:23:25 PM
 * $Id: ListAvailableSupertypes.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import java.util.Collection;


/**
 * ListAvailableSupertypes sets the available supertypes bean as a collection named TYPES.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class ListAvailableSupertypes extends Bean{
    public Object go() throws Exception {
        validProject();
        validResourceType();
        Collection availableSupers = Access.listAvailableSupertypes(getProject(), getResourceType());

        addToRequest("TYPES", availableSupers);

        return null;
    }
}
