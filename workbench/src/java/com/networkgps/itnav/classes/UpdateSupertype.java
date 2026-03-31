/*
 * UpdateSuperclass.java
 * 
 * User: greg
 * Created: Jun 8, 2006 4:57:09 PM
 * $Id: UpdateSupertype.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;


/**
 * UpdateSupertype changes the the supertype of the type named by resourceType to be that named by resourceSupertype
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class UpdateSupertype extends Bean{
    public Object go() throws Exception {
        validProject();
        validResourceType();
        if(null==getResourceSupertype()){
            throw new ResourceException("resourceSupertype is null");
        }
        Access.changeSuperType(getProject(),
                               getContext().getUserName(),
                               getHistoryComment(),
                               getResourceType(),
                               getResourceSupertype());
        return null;
    }
}
