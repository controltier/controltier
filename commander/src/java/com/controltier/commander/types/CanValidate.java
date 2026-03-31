/*
 * CanValidate.java
 * 
 * User: greg
 * Created: Jan 20, 2006 8:11:09 PM
 * $Id: CanValidate.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;


/**
 * For antdepo tasks/types that need to validate.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public interface CanValidate {
    /**
     * checks validity and throws exception if invalid.
     * @throws CtlException
     */
    public void validate() throws CtlException;
}
