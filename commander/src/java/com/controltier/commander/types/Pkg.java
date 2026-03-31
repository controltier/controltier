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

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import com.networkgps.itnav.colony.wrap.PackageEntImpl;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import org.apache.tools.ant.Project;

public class Pkg extends Assembly {

    protected List entityRefs = new ArrayList();

    private String packageFilename = "";

    public String getFilename() {
        return this.packageFilename;
    }

    public void setFilename(String name) {
        this.packageFilename = name;
    }

    private String packageFiletype;

    public String getFiletype() {
        return packageFiletype;
    }

    public void setFiletype(String type) {
        packageFiletype = type;
    }

    private String packageBase = "";

    public String getBase() {
        return this.packageBase;
    }

    public void setBase(String name) {
        this.packageBase = name;
    }

    private String packageVersion = "";

    public String getVersion() {
        return this.packageVersion;
    }

    public void setVersion(String ver) {
        this.packageVersion = ver;
    }

    private String packageRelease = "";

    public String getRelease() {
        return this.packageRelease;
    }

    public void setRelease(String rel) {
        this.packageRelease = rel;
    }

    private String packageArch = "";

    public String getArch() {
        return this.packageArch;
    }

    public void setArch(String packageArch) {
        this.packageArch = packageArch;
    }

    private String vendor = "";

    public String getVendor() {
        return this.vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    private String buildtime = "";

    public String getBuildtime() {
        return this.buildtime;
    }

    public void setBuildtime(final String timestamp) {
        this.buildtime = timestamp;
    }

    private boolean restart = false;

    public boolean getRestart() {
        return this.restart;
    }

    public void setRestart(boolean b) {
        this.restart = b;
    }

    private String repoUrl = "";

    public String getRepoUrl() {
        return repoUrl;
    }

    /**
     * Setter for the repoUrl property. Input strings are expanded
     * in the project context. If the urlString begins with a "/"
     * then the path is assumed to be relative to ${framework.pkgRepo.upload-url}/${context.project}.
     * @param urlString Package repo URL
     */
    public void setRepoUrl(final String urlString) {
        this.repoUrl = urlString;
    }

    /**
     * Input strings are expanded
     * in the project context. If the urlString begins with a "/"
     * then the path is assumed to be relative to ${framework.pkgRepo.upload-url}/${context.project}.
     * @param input Package repo URL
     * @param project The executing Ant project
     * @return an expanded input value
     */
    public static String expandRepoUrl(String input, Project project) {
        if (null==input) return input; // nothing to expand
        final String result;
        if (null==project) return input; // cant' use project to expand
        String expandedValue = project.replaceProperties(input);
        if (expandedValue.matches("^/.*")) {
            final String pkgRepoUrl = project.getProperty("framework.pkgRepo.upload-url");
            result = pkgRepoUrl + "/" +project + expandedValue;
            project.log("Expanded relative repoUrl: " +
                "input='"+input+"', expanded='"+result+"'", Project.MSG_VERBOSE);
        } else {
            result = expandedValue; 
        }
        return result;
    }

    private String installRoot = "";

    public String getInstallRoot() {
        return installRoot;
    }

    public void setInstallroot(final String dir) {
        this.installRoot = dir;
    }

    private String releaseTag = "";

    public String getReleaseTag() {
        return releaseTag;
    }

    public void setReleasetag(final String tag) {
        this.releaseTag = tag;
    }

    private String installRank = "";

    public String getInstallRank() {
        return installRank;
    }

    public void setInstallrank(final String rank) {
        this.installRank = rank;
    }

    public boolean validate() {
        super.validate();
        if (null == packageFilename) return false;
        if (null == packageBase) return false;
        if (null == packageVersion) return false;
        if (null == packageRelease) return false;
        if (null == packageArch) return false;
        if (null == vendor) return false;
        if (null == buildtime) return false;
        return true;
    }

    public String usage() {
        return "<package name=\"aName\"\n" +
                "   type=\"aPackageType\"\n" +
                "   description=\"a description\"\n" +
                "   maprefUri=\"aMaprefUri\"\n" +
                "   filename=\"filename\"\n" +
                "   filetype=\"filetype\"\n" +
                "   basename=\"base\"\n" +
                "   version=\"version\"\n" +
                "   release=\"release\"\n" +
                "   releasetag=\"releasetag\"\n" +
                "   arch=\"arch\"\n" +
                "   vendor=\"vendor\"\n" +
                "   buildtime=\"time\"\n" +
                "   repourl=\"url\"\n" +
                "   installroot=\"dir\"\n" +
                "   installrank=\"rank\"\n" +
                "   restart=\"boolean\"/>";
    }

    public EntityReference createEntityReference() {
        EntityReference er = new EntityReference();
        entityRefs.add(er);
        return er;
    }

    public ResourceEntImpl populateEnt() {
        final PackageEntImpl pei = new PackageEntImpl();
        pei.setMaprefUri(this.getMaprefUri());
        pei.setName(this.getName());
        pei.setType(this.getType());
        pei.setDescription(this.getDescription());
        pei.setPackageFilename(this.getFilename());
        pei.setPackageFiletype(getFiletype());
        pei.setPackageBase(this.getBase());
        pei.setPackageVersion(this.getVersion());
        pei.setPackageRelease(this.getRelease());
        pei.setPackageArch(this.getArch());
        pei.setPackageBuildtime(this.getBuildtime());
        pei.setPackageVendor(this.getVendor());
        pei.setPackageRestart(this.getRestart());
        pei.setPackageRepoURL(this.getRepoUrl());
        pei.setPackageInstallRoot(this.getInstallRoot());
        pei.setPackageReleaseTag(this.getReleaseTag());
        pei.setPackageInstallRank(this.getInstallRank());
        pei.setFrameworkProject(this.getFrameworkProject());
        pei.setComment(this.getComment());
        pei.setAuthor(this.getAuthor());

        List refUris = new ArrayList();
        for (Iterator iter = entityRefs.iterator(); iter.hasNext();) {
            EntityReference er = (EntityReference) iter.next();
            er.validAttributes();
            refUris.add(er.getMaprefUri());
            //logger.info("added entityreference with mapref-uri:" + er.getMaprefUri());
        }
        pei.setSelectedResources(refUris);
        return pei;
    }
}

