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

package com.controltier.commander.types;

import com.networkgps.itnav.colony.wrap.NodeEntImpl;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

public class Node extends Assembly {

    /**
     * Holds value of property ctlBase.
     */
    private String ctlBase;
    /**
     * Holds value of property ctlHome.
     */
    private String ctlHome;
    /**
     * Holds value of property ctlUsername.
     */
    private String ctlUsername;
    /**
     * Holds value of property ctlPassword.
     */
    private String ctlPassword;
    private String osFamily = "";

    public String getOsFamily() {
        return this.osFamily;
    }

    public void setOsFamily(String date) {
        this.osFamily = date;
    }

    private String osName = "";

    public String getOsName() {
        return this.osName;
    }

    public void setOsName(String name) {
        this.osName = name;
    }

    private String osArch = "";

    public String getOsArch() {
        return this.osArch;
    }

    public void setOsArch(String arch) {
        this.osArch = arch;
    }

    private String osVersion = "";

    public String getOsVersion() {
        return this.osVersion;
    }

    public void setOsVersion(String vers) {
        this.osVersion = vers;
    }

    private String hostname = "";

    public String getHostname() {
        return this.hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public boolean validate() {
        super.validate();
        if (null == osFamily) return false;
        if (null == osName) return false;
        if (null == osArch) return false;
        if (null == osVersion) return false;
        if (null == ctlBase) return false;
        if (null == ctlHome) return false;
        if (null == ctlUsername) return false;
        if (null == hostname || "".equals(hostname)) {
            try {
                hostname = InetAddress.getLocalHost().getCanonicalHostName();
            } catch (UnknownHostException e) {
                return false;
            }
        }
        return true;
    }

    public String usage() {
        return "<node name=\"aName\"\n" +
                "   type=\"aNodeType\"\n" +
                "   description=\"a description\"\n" +
                "   maprefUri=\"aMaprefUri\"\n" +
                "   osfamily=\"osfamily\"\n" +
                "   osname=\"osname\"\n" +
                "   osversion=\"osversion\"\n" +
                "   osarch=\"osarch\"\n" +
                "   ctlbase=\"ctlbase\"\n" +
                "   ctlhome=\"ctlhome\"\n" +
                "   ctlusername=\"ctlusername\"\n" +
                "   ctlpassword=\"ctlpassword\"\n" +
                "   tags=\"tags\"\n" +
                "   hostname=\"hostname\"/>";
    }

    public ResourceEntImpl populateEnt() {
        NodeEntImpl nei = new NodeEntImpl();
        nei.setMaprefUri(this.getMaprefUri());
        nei.setName(this.getName());
        nei.setType(this.getType());
        nei.setDescription(this.getDescription());
        nei.setOsFamily(this.getOsFamily());
        nei.setOsName(this.getOsName());
        nei.setOsArch(this.getOsArch());
        nei.setOsVersion(this.getOsVersion());
        nei.setHostname(this.getHostname());
        nei.setCtlBase(this.getCtlBase());
        nei.setCtlHome(this.getCtlHome());
        nei.setCtlUsername(this.getCtlUsername());
        nei.setCtlPassword(this.getCtlPassword());
        final List l = new ArrayList();
        l.addAll(this.getTags());
        nei.setSelectedResourceTags(l);
        nei.setFrameworkProject(this.getFrameworkProject());
        nei.setComment(this.getComment());
        nei.setAuthor(this.getAuthor());
        return nei;
    }

    public String getCtlBase() {
        return ctlBase;
    }

    public void setCtlBase(String ctlBase) {
        this.ctlBase = ctlBase;
    }

    public String getCtlHome() {
        return ctlHome;
    }

    public void setCtlHome(String ctlHome) {
        this.ctlHome = ctlHome;
    }

    public String getCtlUsername() {
        return ctlUsername;
    }

    public void setCtlUsername(String ctlUsername) {
        this.ctlUsername = ctlUsername;
    }

    public String getCtlPassword() {
        return ctlPassword;
    }

    public void setCtlPassword(String ctlPassword) {
        this.ctlPassword = ctlPassword;
    }
}

