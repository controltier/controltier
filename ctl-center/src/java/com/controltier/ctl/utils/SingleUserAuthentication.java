/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* SingleUserAuthentication.java
* 
* User: greg
* Created: Feb 26, 2009 10:18:48 AM
* $Id$
*/
package com.controltier.ctl.utils;

import com.controltier.ctl.authentication.IUserInfo;
import com.controltier.ctl.authentication.UserInfoException;
import com.controltier.ctl.authentication.Authenticator;


/**
 * SingleUserAuthentication implements {@link Authenticator} and merely supplies a single username/password.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class SingleUserAuthentication implements Authenticator {
    private final String username;
    private final String password;

    /**
     * Create instance using a username and password
     * @param username username
     * @param password password
     */
    public SingleUserAuthentication(final String username, final String password) {
        this.username = username;
        this.password=password;
    }
    public final IUserInfo getUserInfoWithoutPrompt() {
        return new IUserInfo(){
            public String getUsername() {
                return username;
            }

            public String getPassword() {
                return password;
            }
        };
    }

    public final IUserInfo getNewUserInfo() throws UserInfoException{
        return getUserInfoWithoutPrompt();
    }

    public final IUserInfo getPromptUserInfo() throws UserInfoException {
        return getUserInfoWithoutPrompt();
    }

    public final IUserInfo getUserInfo() throws UserInfoException {
        return getUserInfoWithoutPrompt();
    }
}
