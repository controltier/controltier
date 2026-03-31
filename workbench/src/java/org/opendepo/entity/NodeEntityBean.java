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
 * NodeEntityBean.java
 * 
 * User: greg
 * Created: Feb 27, 2004 10:30:41 AM
 * $Id: NodeEntityBean.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.entity;

/**
 * NodeEntityBean is ...
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface NodeEntityBean extends NodeEntity, EntityBean {
    /**
     * set the OS family property
     *
     * @param family
     */
    public void setOsFamily(String family);

    /**
     * set the OS name property
     *
     * @param name
     */
    public void setOsName(String name);

    /**
     * set the OS architecture property
     *
     * @param arch
     */
    public void setOsArch(String arch);

    /**
     * set the OS version property
     *
     * @param version
     */
    public void setOsVersion(String version);

    /**
     * set the hostname property
     *
     * @param hostname
     */
    public void setHostname(String hostname);
}
