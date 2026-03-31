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
// $Id: ClsForm.java 9798 2010-02-04 06:54:28Z gschueler $
//
package com.networkgps.itnav.classes.struts;


import com.networkgps.itnav.colony.ColonyInputParameters;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ClassDefImpl;
import com.networkgps.itnav.instances.ClassEntity;
import org.apache.log4j.Logger;
import org.apache.struts.action.*;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.services.metadata.MetadataFacility;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.StringTokenizer;


/**
 * ClsForm ActionForm.
 * <p/>
 * This class adds a <code>validate()</code> method for the class data-entry forms.
 *
 * @author Alex Honor
 * @version $Revision: 9798 $ $Date: 2010-02-04 07:54:28 +0100 (Thu, 04 Feb 2010) $
 */
public class ClsForm extends com.networkgps.itnav.instances.struts.InstanceForm implements ColonyInputParameters {
    static Logger logger = Logger.getLogger(ClsForm.class.getName());
    private boolean fullDelete = false;

    private boolean typeCreate = false;
    private String resourceSupertype = null;
    private String attributeName=null;
    private String attributePropertyURI=null;
    private String attributeDefaultValue=null;
    private String[] selectedResourceTypees;
    private com.networkgps.mbuilder.Bean moduleBean=new com.networkgps.mbuilder.Bean();
    private String historyComment;

    public String getResourceSupertype() {
        return this.resourceSupertype;
    }

    public void setResourceSupertype(String className) {
        this.resourceSupertype = className;
    }

    private ClassEntity resourceEntity = new ClassEntity((String) null);

    public ClassEntity getClassEntity() {
        return this.resourceEntity;
    }

    public void setClassEntity(ClassEntity re) {
        this.resourceEntity = re;
    }

    private String origName = null;

    public String getOrigName() {
        return this.origName;
    }

    public void setOrigName(String name) {
        this.origName = name;
    }

    private String updateViews = "datadocs"; // "datadocs" or "both" are valid values

    public String getUpdateViews() {
        return this.updateViews;
    }

    public void setUpdateViews(String updateViews) {
        this.updateViews = updateViews;
    }

    private boolean historyLocked = false;

    public boolean isHistoryLocked() {
        return this.historyLocked;
    }

    public void setHistoryLocked(boolean historyLocked) {
        this.historyLocked = historyLocked;
    }

    private String copyName = null;
    private String copyComment = null;

    /*
     * Class tab specific validation method
     */
    public ActionErrors validate(ActionMapping mapping,
                                 HttpServletRequest request) {

        ActionErrors errors = new ActionErrors();
        String project = getFrameworkProject();
        // replacement parameters (up to 4) are allowed in resources file such as resources/itnav.properties
        if ((null == project) || ("".equals(project))) {
            errors.add(ActionErrors.GLOBAL_ERROR,
                    new ActionError("errors.required", "Project"));
        }
        String resourceType = getClassEntity().getResourceType();
        String patt = DepoConstants.TYPE_REGEXP_MATCH;
        if ((null == resourceType) || ("".equals(resourceType))) {
            errors.add(ActionErrors.GLOBAL_ERROR,
                    new ActionError("errors.required", "Type"));
        } else {
            if (!resourceType.matches(patt)) {
                errors.add(ActionErrors.GLOBAL_ERROR,
                        new ActionError("error.class.invalid", resourceType));
            }

        }
        if (null != getCopyName()) {
            if (!getCopyName().matches(patt)) {
                errors.add(ActionErrors.GLOBAL_ERROR,
                        new ActionError("error.class.invalid", getCopyName()));
            }
        }

        return (errors);
    }


    public void reset(ActionMapping mapping, HttpServletRequest request) {
        super.reset(mapping, request);
        if (getContext().isTypeContext()) {
            setResourceType(getContext().getClassName());
        }
        setCopyName(null);
        setCopyComment(null);
        setTypeCreate(false);
        setAttributeName(null);
        setAttributePropertyURI(null);
        setAttributeDefaultValue(null);
        setSelectedResourceTypees(null);
        setModuleBean(new com.networkgps.mbuilder.Bean());
    }

    public void processColonyInput(final Marshallable bean) {
        if (bean instanceof ClassDefImpl) {
            final ClassDefImpl cdi = (ClassDefImpl) bean;
            setFrameworkProject(cdi.getFrameworkProject());
            setDescription(cdi.getDescription());
            setResourceType(cdi.getName());
            setResourceSupertype(cdi.getResourceSuperType());
            final ClassEntity res = new ClassEntity(cdi.getMaprefUri(), cdi.getFrameworkProject());
            res.setComment(cdi.getComment());
            if (cdi.getRole() != null) {
                res.setRole(cdi.getRole());
            }
            res.setDescription(cdi.getDescription());
            res.setResourceType(cdi.getName());
            res.setResourceSupertype(cdi.getResourceSuperType());
            res.setIsUniqueInstanceNames(cdi.getUniqueInstanceNames());
            if (null != cdi.getAllowedTypes()) {
                /**
                 * Ensure type exists and repend name space prefix
                 */
                logger.debug("cdi.allowedTypes() = " + cdi.getAllowedTypes());
                final StringTokenizer st = new StringTokenizer(cdi.getAllowedTypes(), ",");
                final Collection allowedTypes = new ArrayList();
                final ExtMap map;
                try {
                    map = MetadataFacility.instance().getProject(cdi.getFrameworkProject());
                    while (st.hasMoreTokens()) {
                        final String tok = st.nextToken();
                        if (map.clsExists(map.getTypeURI(tok))) {
                            allowedTypes.add(map.getTypeURI(tok));
                            logger.debug("added to allowedTypesArr: " + map.getTypeURI(tok));
                        }
                        res.setAllowedTypes(allowedTypes);
                    }
                } catch (DepoException e) {
                }
            }
            setHistoryLocked(cdi.isHistoryLocked());
            setMaprefUri(cdi.getMaprefUri());
            setClassEntity(res);
        }
    }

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

    public String getHistoryComment() {
        return historyComment;
    }

    public void setHistoryComment(String historyComment) {
        this.historyComment = historyComment;
    }
}
