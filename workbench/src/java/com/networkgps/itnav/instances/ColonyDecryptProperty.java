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
 * $Id: ColonyDecryptProperty.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.*;

import com.hp.hpl.jena.rdf.model.ResourceFactory;


/**
 * ColonyDecryptSettingValue is a colony task to decrypt the value of a setting entity.  Decrypted value is
 * included inside a Wrapper value.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class ColonyDecryptProperty extends Bean{
    private static final ArrayList allowedDecryptedProps = new ArrayList();
    static{
        allowedDecryptedProps.add(Types.ctl_password.getURI());
        allowedDecryptedProps.add(Types.settingValue.getURI());
    }
    private String selectedPropertyUri;
    public Object go() throws Exception {
        validProject();

        if ((null == getMaprefUri() || "".equals(getMaprefUri()))) {
            if ((null == getResourceType() || "".equals(getResourceType())) && (null == getResourceName() || "".equals(
                getResourceName()))) {
                throw new ResourceException("resourceType and resourceName, or maprefUri are required.");
            }
        }
        if (null == getSelectedPropertyUri() || "".equals(getSelectedPropertyUri().trim())) {
            throw new ResourceException("selectedPropertyUri is required");
        }

        //validate chosen property
        if(!allowedDecryptedProps.contains(getSelectedPropertyUri())) {
            throw new ResourceException("this selectedPropertyUri is not allowed: " + selectedPropertyUri);
        }

        if(null==getMaprefUri()) {
            setMaprefUri(Access.getMaprefUri(getResourceName(), getResourceType(), getFrameworkProject()));
        }
        String value = Access.getPropertyDecrypted(getMaprefUri(),
                                                   ResourceFactory.createProperty(getSelectedPropertyUri()),
                                                   getFrameworkProject());
        if(null==value){
            throw new ResourceException("selected Property does not exist for object: " + getMaprefUri());
        }
        addColonyResponse((Object) value, "Decrypted value");
        return null;
    }

    public String getSelectedPropertyUri() {
        return selectedPropertyUri;
    }

    public void setSelectedPropertyUri(String selectedPropertyUri) {
        this.selectedPropertyUri = selectedPropertyUri;
    }
}
