/*
 * OverrideCommand.java
 * 
 * User: greg
 * Created: Jun 12, 2006 4:05:49 PM
 * $Id: OverrideCommand.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.classes;


import org.apache.commons.scaffold.lang.ResourceException;


/**
 * OverrideCommand duplicates an inherited command
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class OverrideCommand extends Bean{
    public Object go() throws Exception {
        validProject();
        validResourceType();
        validModuleBean();
        if (null == getModuleBean().getNewCommand().getName()) {
            throw new ResourceException("newCommand.name is empty");
        }


        com.networkgps.mbuilder.Access access = new com.networkgps.mbuilder.Access(getProject(),
                                                                                   getContext().getUserName(),
                                                                                   "Duplicated command");
        access.overrideCommand(getResourceType(), getModuleBean().getNewCommand().getName());
        addToRequest("SELECT_TAB", "commands");
        return null;
    }
}
