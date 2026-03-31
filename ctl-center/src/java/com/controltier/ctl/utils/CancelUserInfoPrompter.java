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
* CancelUserInfoPrompter.java
* 
* User: greg
* Created: Jun 28, 2007 10:33:56 AM
* $Id: CancelUserInfoPrompter.java 452 2008-02-13 01:02:24Z ahonor $
*/
package com.controltier.ctl.utils;

import com.controltier.ctl.authentication.UserInfoPrompter;
import com.controltier.ctl.authentication.IUserInfo;
import com.controltier.ctl.authentication.PromptCancelledException;

import java.io.IOException;


/**
 * CancelUserInfoPrompter is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 452 $
 */
public class CancelUserInfoPrompter implements UserInfoPrompter {
    public IUserInfo prompt(String s) throws IOException, PromptCancelledException {
        throw new PromptCancelledException("Prompted login is not available.");
    }
}
