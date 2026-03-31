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
* IntegrationService.java
* 
* User: greg
* Created: Oct 12, 2007 12:00:01 PM
* $Id$
*/
package org.opendepo.services.cmdr;

import org.opendepo.depo.DepoConstants;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;


/**
 * IntegrationService provides factory for {@link CtlIntegration} and is used to determine if integration is enabled.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class IntegrationService {
    private static final Class defaultIntegrationClass = CtlIntegrationImpl.class;

    private static CtlIntegration instance;
    private static Class integrationClass = defaultIntegrationClass;

    /**
     * Return true if CTL integration is enabled and configured
     *
     * @return
     */
    public static boolean isIntegrationEnabled() {
        String base = DepoConstants.INT_CTL_BASE;
        boolean enabled = DepoConstants.INT_CTL_ENABLED;
        if (enabled && null != base) {
            File t = new File(base);
            File fwprops = new File(t, "etc/framework.properties");
            if (fwprops.exists() && fwprops.isFile()) {
                return true;
            }
        }
        return false;
    }

    public synchronized static CtlIntegration instance() {
        if (null == instance) {
            String ctlBase = DepoConstants.INT_CTL_BASE;
            try {
                Constructor constructor = integrationClass.getConstructor(new Class[]{String.class});
                instance = (CtlIntegration) constructor.newInstance(new Object[]{ctlBase});
            } catch (NoSuchMethodException e) {
                throw new RuntimeException("Unable to create integration service instance: " + e.getMessage(), e);
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to create integration service instance: " + e.getMessage(), e);
            } catch (InvocationTargetException e) {
                throw new RuntimeException("Unable to create integration service instance: " + (
                    null != e.getTargetException() ? e.getTargetException().getMessage() : ""), e);
            } catch (InstantiationException e) {
                throw new RuntimeException("Unable to create integration service instance: " + e.getMessage(), e);
            }
        }
        return instance;
    }

    public synchronized void setImplementationClass(Class integrationClass) {
        IntegrationService.integrationClass = integrationClass;
    }
}
