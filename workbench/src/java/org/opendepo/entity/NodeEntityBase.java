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
 * NodeEntityBase.java
 * 
 * User: greg
 * Created: Feb 27, 2004 10:33:55 AM
 * $Id: NodeEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package org.opendepo.entity;

/**
 * NodeEntityBase is ...
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 9673 $
 */
public class NodeEntityBase extends ResourceEntityBase implements NodeEntity{
    private String osFamily;
    private String osName;
    private String osArch;
    private String osVersion;
    private String hostname;

    /**
     * Create a NodeEntityBase
     */
    public NodeEntityBase(){
        super();
        setResourceOrder("Node");
    }

    /**
     * Create a NodeEntityBase
     * @param maprefUri URI of the entity
     */
    public NodeEntityBase(String maprefUri){
        super(maprefUri);
        setResourceOrder("Node");
    }
    /**
     * Create a NodeEntityBase
     * @param maprefUri URI of the entity
     * @param project name of the project
     */
    public NodeEntityBase(String maprefUri, String project){
        super(maprefUri, project);
        setResourceOrder("Node");
    }

    public String getOsFamily() {
        return osFamily;
    }

    public void setOsFamily(String osFamily) {
        this.osFamily = osFamily;
    }

    public String getOsName() {
        return osName;
    }

    public void setOsName(String osName) {
        this.osName = osName;
    }

    public String getOsArch() {
        return osArch;
    }

    public void setOsArch(String osArch) {
        this.osArch = osArch;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }
}
