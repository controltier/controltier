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
//  ViewDoc.java
//
//  $Id: ViewDoc.java 9673 2010-01-10 18:09:08Z ahonor $
//  Copyright (c) 2002 networkGPS. All rights reserved.


package org.opendepo.services.context;

import org.apache.log4j.Logger;

import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.storedresource.XMLResource;



/** 
 * ViewDoc
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 * @since         JDK1.3
 *
 */

//public  class ViewDoc extends StoredResource implements Doc {
public  class ViewDoc extends XMLResource implements Doc {

    static Logger logger = Logger.getLogger(ViewDoc.class.getName());

    protected ContextPath contextPath = null;

    private  String name = null;
    private  String createTime = null;
    private  String author = null;
    private String project = null;
    private String resourceId = null;
    private String maprefUri = null;
    private String resourceName = null;
    private String resourceType = null;
    private String resourceOrder = null;

    /**
    * Constructor
     */

    public ViewDoc() {
       super("XMLResource");
    }

    public ViewDoc(String docKey, String colUri, String docType) {
        super(docKey, colUri, docType);
    }

    /**
     * setters/getters
     */
    public String getName() {return this.name;}
    public void setName(String name) {this.name = name;}

    public String getDescription() {return this.name;}
    public void setDescription(String desc) {}

    public String getCreateTime() {return this.createTime;}
    public void setCreateTime(String t) {this.createTime = t;}
    
    public String getAuthor() {return this.author;}
    public void setAuthor(String author) {this.author = author;}

    public String getFrameworkProject() {return this.project;}
    public void setFrameworkProject(String project) {this.project = project;}

    public String getResourceId() {return this.resourceId;}
    public void setResourceId(String id) {this.resourceId = id;}

    public String getMaprefUri() {return this.maprefUri;}
    public void setMaprefUri(String uri) {this.maprefUri = uri;}

    public String getResourceName() {return this.resourceName;}
    public void setResourceName(String name) {this.resourceName = name;}

    public String getResourceType() {return this.resourceType;}
    public void setResourceType(String clsName) {this.resourceType = clsName;}

    public String getResourceOrder() {return this.resourceOrder;}
    public void setResourceOrder(String clsName) {this.resourceOrder = clsName;}
    
}
