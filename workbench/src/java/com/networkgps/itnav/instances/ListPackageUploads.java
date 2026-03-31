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
* ListPackageUploads.java
* 
* User: greg
* Created: Nov 20, 2008 5:30:23 PM
* $Id$
*/
package com.networkgps.itnav.instances;

import org.opendepo.depo.DepoConstants;
import org.apache.commons.scaffold.lang.ResourceException;

import java.util.*;
import java.io.File;

/**
 * ListPackageUploads is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class ListPackageUploads extends Bean{
    public Object go() throws Exception {

        if (null == DepoConstants.UPLOAD_ROOT || "".equals(DepoConstants.UPLOAD_ROOT)) {
            return null;
        }
        File root = new File(DepoConstants.UPLOAD_ROOT);
        TreeSet set = new TreeSet();
        if (root.exists() && root.isDirectory()) {

            final String[] strings = root.list();
            if (null != strings) {
                for (int i = 0; i < strings.length ; i++) {
                    String s = strings[i];
                    if(new File(root,s).isFile()) {
                        set.add(s);
                    }
                }
            }
        }
        addToRequest("UPLOAD_DIR_CONTENT", set);
        return null;
    }
}
