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
 * ColonyDecryptSettingValue.java
 * 
 * User: greg
 * Created: Jan 3, 2005 2:59:29 PM
 * $Id: ColonyDecryptSettingValue.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;

import java.util.*;


/**
 * ColonyDecryptSettingValue is a colony task to decrypt the value of a setting entity.  Decrypted value is
 * included inside a Wrapper value.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class ColonyDecryptSettingValue extends Bean{
    public Object go() throws Exception {
        validProject();
        validMaprefUri();
        Bean render = Access.getInstance(getMaprefUri(), getFrameworkProject(), this, false);

        ArrayList aggregate = new ArrayList();
        if ("Setting".equals(render.getResourceOrder())) {
            SettingEntity set = render.getSettingEntity();
            if(set.isSettingValueEncrypted()){
                String value = Access.getSettingValueDecrypted(getMaprefUri(), getFrameworkProject());
                addColonyResponse((Object) value, "Decrypted value", aggregate);
            }else{
                String value = set.getSettingValue();
                addColonyResponse((Object) value, "Value unencrypted", aggregate);
            }
        }else{
            throw new ResourceException("Chosen instance is not a Setting entity: " + getMaprefUri());
        }
        ProcessResult res = new ProcessResultBase();
        res.setData(aggregate);
        res.setAggregate(true);
        return res;
    }
}
