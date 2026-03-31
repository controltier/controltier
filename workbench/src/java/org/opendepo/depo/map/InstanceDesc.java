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
 * InstanceDesc.java
 * 
 * User: greg
 * Created: Feb 20, 2004 1:08:38 PM
 * $Id: InstanceDesc.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package org.opendepo.depo.map;


import org.opendepo.depo.DepoException;


/**
 * InstanceDesc is a description of an Instance.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9673 $
 */
public interface InstanceDesc extends InstanceRef {

    /**
     * @return name of the instance
     */
    public String getResourceName();

    /**
     * @return class name of the instance
     */
    public String getResourceType() throws DepoException;

    /**
     * @return description of the instance
     */
    public String getDocumentation();


}
