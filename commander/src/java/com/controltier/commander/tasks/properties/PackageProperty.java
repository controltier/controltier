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

package com.controltier.commander.tasks.properties;

import com.controltier.ctl.Constants;
import org.apache.tools.ant.BuildException;
import org.apache.tools.ant.Project;
import org.apache.tools.ant.types.EnumeratedAttribute;


/**
 * Property accessor for the package order of properties.
 * <p/>
 * <packageproperty resultproperty="my.result" field="package-base" inputproperty="package.Type.name.doc"/>
 * ControlTier Software Inc.
 * User: alexh
 * Date: Sep 2, 2004
 * Time: 1:46:41 PM
 *
 * @version $Revision: 9668 $
 * @ant.task name="package-property"
 */
public class PackageProperty extends ResourceProperty {

    /**
     * reference to field
     */
    private String field;

    /**
     * Setter to field
     *
     * @param f a <code>PropField</code> value
     */
    public void setField(final PropField f) {
        field = f.getValue();
    }

    /**
     * Executes the task
     */
    public void execute() {
        validate();

        if (field.equals(Constants.PROPERTY_RES_TYPE_FIELD)) {
            if (null == getInputproperty() && null != getType()) {
                setAntResultpropertyNotNull(getType());
            } else {
                setAntResultpropertyNotNull(getType(getInputproperty()));
            }
        } else if (field.equals(Constants.PROPERTY_RES_NAME_FIELD)) {
            if (null == getInputproperty() && null != getName()) {
                setAntResultpropertyNotNull(getName());
            } else {
                setAntResultpropertyNotNull(getName(getInputproperty()));
            }
        } else if (field.equals(Constants.PROPERTY_RES_DOC_FIELD)) {
            setAntResultpropertyNotNull(getDoc(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_RES_MAPREF_FIELD)) {
            setAntResultpropertyNotNull(getMapref(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_RES_PROX_FIELD)) {
            setAntResultpropertyNotNull(getProximity(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_ARCH_FIELD)) {
            setAntResultpropertyNotNull(getArch(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_BASE_FIELD)) {
            setAntResultpropertyNotNull(getBase(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_BUILDTIME_FIELD)) {
            setAntResultpropertyNotNull(getBuildtime(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_FILENAME_FIELD)) {
            setAntResultpropertyNotNull(getFilename(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_FILETYPE_FIELD)) {
            setAntResultpropertyNotNull(getFiletype(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_RELEASE_FIELD)) {
            setAntResultpropertyNotNull(getRelease(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_RELEASETAG_FIELD)) {
            setAntResultpropertyNotNull(getReleaseTag(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_RESTART_FIELD)) {
            setAntResultpropertyNotNull(getRestart(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_VENDOR_FIELD)) {
            setAntResultpropertyNotNull(getVendor(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_VERSION_FIELD)) {
            setAntResultpropertyNotNull(getVersion(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_INSTALLROOT_FIELD)) {
            setAntResultpropertyNotNull(getInstallRoot(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_INSTALLRANK_FIELD)) {
            setAntResultpropertyNotNull(getInstallRank(getType(), getName()));
        } else if (field.equals(Constants.PROPERTY_PKG_REPOURL_FIELD)) {
            setAntResultpropertyNotNull(getRepoUrl(getType(), getName()));
        }
    }

    /**
     * Returns the package-arch
     *
     * @param type the resourceType
     * @param name the resourceName
     * @return
     */
    private String getArch(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_ARCH_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the package-base
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getBase(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_BASE_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the package-buildtime
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getBuildtime(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_BUILDTIME_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-filename
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getFilename(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_FILENAME_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-filetype
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getFiletype(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_FILETYPE_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-release
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getRelease(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_RELEASE_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-release-tag
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getReleaseTag(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_RELEASETAG_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the package-restart
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getRestart(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_RESTART_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-vendor
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getVendor(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_VENDOR_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-version
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getVersion(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_VERSION_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-install-root
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getInstallRoot(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_INSTALLROOT_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the package-install-root
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getInstallRank(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_INSTALLRANK_FIELD);
        return getProject().getProperty(sb.toString());
    }

       /**
     * Returns the package-repo-url
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getRepoUrl(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_PKG_REPOURL_FIELD);
        return getProject().getProperty(sb.toString());
    }
    /**
     * Returns the doc
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getDoc(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_DOC_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Returns the mapref-uri
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getMapref(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_MAPREF_FIELD);
        return getProject().getProperty(sb.toString());
    }

    /**
     * Returns the target-proximity
     *
     * @param type the resourceType
     * @param name then resourceName
     * @return
     */
    private String getProximity(final String type, final String name) {
        final StringBuffer sb = new StringBuffer();
        sb.append("package.").append(type + ".").append(name + ".").append(Constants.PROPERTY_RES_PROX_FIELD);
        return getProject().getProperty(sb.toString());
    }


    /**
     * Validates the task input
     */
    protected void validate() {
        super.validate();
        if (null == getInputproperty()) {
            if (null == getType()) {
                throw new BuildException("type attribute not set");
            }
            if (null == getName()) {
                throw new BuildException("name attribute not set");
            }
        } else {
            final String value = getProject().getProperty(getInputproperty());
            if (null == value) {
                throw new BuildException("inputproperty specified does not exist.");
            }
            final String[] stringTokens = getInputproperty().split(SPLIT_PAT);
            if (stringTokens.length != 4) {
                throw new BuildException("malformed inputproperty: " + getInputproperty()
                        + ", numtokens=" + stringTokens.length);
            }
            setType(getType(getInputproperty()));
            setName(getName(getInputproperty()));
        }
        if (null == field)
            log("field attribute not set", Project.MSG_ERR);
    }

    /**
     * enumeration of property fields
     */
    public static class PropField extends EnumeratedAttribute {
        public String[] getValues() {
            return new String[]{Constants.PROPERTY_RES_TYPE_FIELD,
                                Constants.PROPERTY_RES_NAME_FIELD,
                                Constants.PROPERTY_RES_DOC_FIELD,
                                Constants.PROPERTY_RES_MAPREF_FIELD,
                                Constants.PROPERTY_RES_PROX_FIELD,
                                Constants.PROPERTY_PKG_ARCH_FIELD,
                                Constants.PROPERTY_PKG_BASE_FIELD,
                                Constants.PROPERTY_PKG_BUILDTIME_FIELD,
                                Constants.PROPERTY_PKG_FILENAME_FIELD,
                                Constants.PROPERTY_PKG_FILETYPE_FIELD,
                                Constants.PROPERTY_PKG_RELEASE_FIELD,
                                Constants.PROPERTY_PKG_RELEASETAG_FIELD,
                                Constants.PROPERTY_PKG_RESTART_FIELD,
                                Constants.PROPERTY_PKG_VENDOR_FIELD,
                                Constants.PROPERTY_PKG_VERSION_FIELD,
                                Constants.PROPERTY_PKG_INSTALLROOT_FIELD,
                                Constants.PROPERTY_PKG_INSTALLRANK_FIELD,
                                Constants.PROPERTY_PKG_REPOURL_FIELD

            };
        }
    }

}
