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
 * DocumentEntityBeanBase.java
 *
 * Created on September 15, 2003, 4:59 PM
 * $Id: DocumentEntityBeanBase.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.entity;

/**
 * Mutable bean implementation of DocumentEntity
 * @author greg
 */
public class DocumentEntityBeanBase extends ResourceEntityBeanBase implements DocumentEntityBean {
    
    /** Creates a new instance of DocumentEntityBeanBase */
    public DocumentEntityBeanBase(String maprefUri) {
        super(maprefUri);
    }
    
    /** Creates a new instance of DocumentEntityBeanBase */
    public DocumentEntityBeanBase(String maprefUri, String project) {
        super(maprefUri, project);
    }
    
    String about;
    public String getAbout() {
        return about;
    }
    
    public void setAbout(String about) {
        this.about=about;
    }
    
    String createDate;
    public String getCreateDate() {
        return createDate;
    }
    public void setCreateDate(String createDate) {
        this.createDate=createDate;
    }
    
    String directionConstraint;
    public String getDirectionConstraint() {
        return directionConstraint;
    }
    public void setDirectionConstraint(String directionConstraint) {
        this.directionConstraint=directionConstraint;
    }
    
    
    String docName;
    public String getDocName() {
        return docName;
    }
    public void setDocName(String docName) {
        this.docName=docName;
    }
    
    String docType;
    public String getDocType() {
        return docType;
    }
    public void setDocType(String docType) {
        this.docType=docType;
    }
    
    String proximityConstraint;
    public String getProximityConstraint() {
        return proximityConstraint;
    }
    public void setProximityConstraint(String proximityConstraint) {
        this.proximityConstraint=proximityConstraint;
    }
    
    String targetClass;
    public String getTargetClass() {
        return targetClass;
    }
    public void setTargetClass(String targetClass) {
        this.targetClass=targetClass;
    }
    
    String targetInstance;
    public String getTargetInstance() {
        return targetInstance;
    }
    public void setTargetInstance(String targetInstance) {
        this.targetInstance=targetInstance;
    }
     
}
