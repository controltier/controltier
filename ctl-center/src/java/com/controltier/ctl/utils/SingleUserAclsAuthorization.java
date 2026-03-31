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
* StaticUserAclsAuthorization.java
* 
* User: greg
* Created: Jun 28, 2007 10:47:23 AM
* $Id: SingleUserAclsAuthorization.java 452 2008-02-13 01:02:24Z ahonor $
*/
package com.controltier.ctl.utils;

import com.controltier.ctl.authorization.BaseAclsAuthorization;
import com.controltier.ctl.authorization.providers.PoliciesParseException;
import com.controltier.ctl.common.Framework;

import java.io.File;
import java.io.IOException;


/**
 * StaticUserAclsAuthorization is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 452 $
 */
public class SingleUserAclsAuthorization extends BaseAclsAuthorization {

    private String username;
    private String[] roles;
    public SingleUserAclsAuthorization(final Framework framework, final File basedir, String username, String[] roles)
        throws IOException, PoliciesParseException {
        super(framework, basedir);
        this.username = username;
        this.roles = roles;
    }

    public String[] determineUserRoles(String user) {
        if(username.equals(user)){
            return roles;
        }else{
            return new String[0];

        }
    }
}
