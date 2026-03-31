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

//
// $Id: Bean.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.classes;


import com.networkgps.itnav.colony.ColonyResultSource;
import com.networkgps.itnav.colony.wrap.ClassDefImpl;
import com.networkgps.itnav.instances.ClassEntity;
import org.apache.regexp.RE;
import org.apache.regexp.RESyntaxException;
import org.apache.commons.scaffold.lang.ResourceException;


/**
 * Base class for instance queries. This class contains all the slots known within the AOME ontology.
 *
 * @author Alex Honor
 * @version $Revision: 9673 $ $Date: 2010-01-10 19:09:08 +0100 (Sun, 10 Jan 2010) $
 */
public class Bean extends com.networkgps.itnav.instances.Bean implements ColonyResultSource {
    private boolean fullDelete=false;

    private boolean typeCreate = false;
    private String resourceSupertype = null;
    private String attributeName = null;
    private String attributePropertyURI = null;
    private String attributeDefaultValue=null;
    /** URI of controller module with same name as the type */
    private String moduleUri;
    private String[] selectedResourceTypees;
    private com.networkgps.mbuilder.Bean moduleBean;
    private String historyComment;

    public String getResourceSupertype() {return this.resourceSupertype;}

    public void setResourceSupertype(String className) {this.resourceSupertype = className;}

    private ClassEntity resourceEntity = new ClassEntity((String) null);

    public ClassEntity getClassEntity() {return this.resourceEntity;}

    public void setClassEntity(ClassEntity re) {this.resourceEntity = re;}

    private String origName = null;

    public String getOrigName() {return this.origName;}

    public void setOrigName(String name) {this.origName = name;}

    private String updateViews = "datadocs"; // "datadocs" or "both" are valid values

    public String getUpdateViews() {return this.updateViews;}

    public void setUpdateViews(String updateViews) {this.updateViews = updateViews;}

    private boolean historyLocked = false;

    public boolean isHistoryLocked() {return this.historyLocked;}

    public void setHistoryLocked(boolean historyLocked) {this.historyLocked = historyLocked;}

    private String copyName;
    private String copyComment;

    public String getCopyName() {
        return copyName;
    }

    public void setCopyName(String copyName) {
        this.copyName = copyName;
    }

    public String getCopyComment() {
        return copyComment;
    }

    public void setCopyComment(String copyComment) {
        this.copyComment = copyComment;
    }

    /*
     * Utility functions
     */
    protected String removeWhitespace(String in) {
        String patt = "[:space:]+";
        String retString = in;
        try {
            RE r = new RE(patt);
            if (r.match(in)) {
                retString = r.subst(in, "");
            }
        } catch (RESyntaxException e) {
            // ignoring because the regex is static and shouldn't get any exceptions
        }
        return retString;
    }

    public com.networkgps.itnav.colony.Marshallable colonyResult() {
        ClassDefImpl cdi = new ClassDefImpl();
        cdi.setMaprefUri(getMaprefUri());
        cdi.setFrameworkProject(getFrameworkProject());
        if (getClassEntity() != null) {
            cdi.setRole(getClassEntity().getRole());
            cdi.setComment(getClassEntity().getComment());
        }
        cdi.setDescription(getDescription());
        cdi.setResourceSuperType(getResourceSupertype());
        cdi.setName(getResourceType());
        cdi.setType(getResourceType());

        return cdi;
    }

    public boolean isFullDelete() {
        return fullDelete;
    }

    public void setFullDelete(boolean fullDelete) {
        this.fullDelete = fullDelete;
    }

    public boolean isTypeCreate() {
        return typeCreate;
    }

    public void setTypeCreate(boolean typeCreate) {
        this.typeCreate = typeCreate;
    }


    public void validResourceType() throws ResourceException {
        if (null == getResourceType() || "".equals(getResourceType())) {
            throw new ResourceException("ResourceType is not set");
        }
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    public String getAttributePropertyURI() {
        return attributePropertyURI;
    }

    public void setAttributePropertyURI(String attributePropertyURI) {
        this.attributePropertyURI = attributePropertyURI;
    }

    public String getAttributeDefaultValue() {
        return attributeDefaultValue;
    }

    public void setAttributeDefaultValue(String attributeDefaultValue) {
        this.attributeDefaultValue = attributeDefaultValue;
    }

    public String getModuleUri() {
        return moduleUri;
    }

    public void setModuleUri(String moduleUri) {
        this.moduleUri = moduleUri;
    }

    public String[] getSelectedResourceTypees() {
        return selectedResourceTypees;
    }

    public void setSelectedResourceTypees(String[] selectedResourceTypees) {
        this.selectedResourceTypees = selectedResourceTypees;
    }

    public com.networkgps.mbuilder.Bean getModuleBean() {
        return moduleBean;
    }

    public void setModuleBean(com.networkgps.mbuilder.Bean moduleBean) {
        this.moduleBean = moduleBean;
    }

    protected void validModuleBean() throws ResourceException {
        if(null==getModuleBean()){
            throw new ResourceException("moduleBean is null");
        }
    }

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }
}
