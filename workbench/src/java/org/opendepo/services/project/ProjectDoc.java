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
//  ProjectDoc.java
//
//  $Id: ProjectDoc.java 9659 2010-01-09 23:24:18Z ahonor $
//  Copyright (c) 2002 networkGPS. All rights reserved.


package org.opendepo.services.project;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.io.IOException;

import org.dom4j.DocumentHelper;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.Node;

import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoErrorCodes;



/**
 * ProjectDoc provides methods to create and store project definitions
 *
 * @author <a href="mailto:alexh@hoho-Ti.local.">Alex Honor</a>
 * @version 1.0
 */
public class ProjectDoc {

    /**
     * Creates a new <code>ProjectDoc</code> instance.
     *
     * @param name a <code>String</code> value
     * @param project a <code>String</code> value
     * @param author a <code>String</code> value
     * @param description a <code>String</code> value
     * @param subject a <code>String</code> value
     * @param organization a <code>String</code> value
     * @param mapCollectionUri a <code>String</code> value
     * @param viewCollectionUri a <code>String</code> value
     * @param docCollectionUri a <code>String</code> value
     * @param versionCollectionUri a <code>String</code> value
     */
    public ProjectDoc(String name, String project, String author, String description,
		      String subject, String organization,
		      String mapCollectionUri,
		      String viewCollectionUri,
		      String docCollectionUri,
		      String versionCollectionUri) {
	setName(name);
	setFrameworkProject(project);
	setAuthor(author);
	setDescription(description);
	setSubject(subject);
	setOrganization(organization);
	setMapCollectionUri(mapCollectionUri);
	setViewCollectionUri(viewCollectionUri);
	setDocCollectionUri(docCollectionUri);
	setVersionCollectionUri(versionCollectionUri);
    }

    /**
     * The name of the project. Name also used as project name.
     *
     */
    private String name = null;
    /**
     * Getter for name
     *
     * @return a <code>String</code> value
     */
    public String getName() {return this.name;}
    /**
     * Setter for name
     *
     * @param name a <code>String</code> value
     */
    public void setName(String name) {this.name = name;}

    /**
     * Breif comment about purpose of project.
     *
     */
    private String description = null;
    /**
     * Getter of description
     *
     * @return a <code>String</code> value
     */
    public String getDescription() {return this.description;}
    /**
     * Setter of description
     *
     * @param desc a <code>String</code> value
     */
    public void setDescription(String desc) {this.description = desc;}

    /**
     * Date project definition was generated and stored
     *
     */
    private String createDate = null;
    /**
     * Getter for createDate
     *
     * @return a <code>String</code> value
     */
    public String getCreateDate() {return this.createDate;}
    /**
     * Setter for createDate
     *
     * @param utime a <code>String</code> value
     */
    public void setCreateDate(String utime) {this.createDate = utime;}

    /**
     * User's login id that creates the project. Default value is "nobody".
     *
     */
    private String author = "nobody";
    /**
     * getter for author
     *
     * @return a <code>String</code> value
     */
    public String getAuthor() {return this.author;}
    /**
     * Setter for author
     *
     * @param name a <code>String</code> value
     */
    public void setAuthor(String name) {this.author = name;}

    /**
     * alias for getName()
     *
     * @return a <code>String</code> value
     */
    public String getFrameworkProject() {return this.name;}
    /**
     * alias for setName()
     *
     * @param project a <code>String</code> value
     */
    public void setFrameworkProject(String project) {this.name = project;}

    /**
     * The URI string to access the map RDF
     *
     */
    private String mapCollectionUri = null;
    /**
     * gets the mapCollectionUri
     *
     * @return a <code>String</code> value
     */
    public String getMapCollectionUri() {return this.mapCollectionUri;}
    /**
     * setter for the mapCollectionUri
     *
     * @param uri a <code>String</code> value
     */
    public void setMapCollectionUri(String uri) {this.mapCollectionUri = uri;}

    /**
     * The URI string to access the saved views
     *
     */
    private String viewCollectionUri = null;
    /**
     * getter for the viewCollectinUri
     *
     * @return a <code>String</code> value
     */
    public String getViewCollectionUri() {return this.viewCollectionUri;}
    /**
     * setter for the viewCollectionUri
     *
     * @param uri a <code>String</code> value
     */
    public void setViewCollectionUri(String uri) {this.viewCollectionUri = uri;}

    /**
     * The URI string to access the transform definitons
     *
     */
    private String docCollectionUri = null;
    /**
     * getter for docCollectionUri
     *
     * @return a <code>String</code> value
     */
    public String getDocCollectionUri() {return this.docCollectionUri;}
    /**
     * setter for docCollectionUri
     *
     * @param uri a <code>String</code> value
     */
    public void setDocCollectionUri(String uri) {this.docCollectionUri = uri;}

    /**
     * The URI string to access the version histories
     *
     */
    private String versionCollectionUri = null;
    /**
     * getter for versionCollectionUri
     *
     * @return a <code>String</code> value
     */
    public String getVersionCollectionUri() {return this.versionCollectionUri;}
    /**
     * setter for versionCollectionUri
     *
     * @param uri a <code>String</code> value
     */
    public void setVersionCollectionUri(String uri) {this.versionCollectionUri = uri;}


    /**
     * The subject domain for the project. The category of information.
     *
     */
    private String subject = null;
    /**
     * getter for subject
     *
     * @return a <code>String</code> value
     */
    public String getSubject() {return this.subject;}
    /**
     * setter for subject
     *
     * @param subject a <code>String</code> value
     */
    public void setSubject(String subject) {this.subject = subject;}

    /**
     * The name of the organization (e.g, dept, team, group) for the project
     *
     */
    private String organization = null;
    /**
     * getter for organization
     *
     * @return a <code>String</code> value
     */
    public String getOrganization() {return this.organization;}
    /**
     * setter for organization
     *
     * @param org a <code>String</code> value
     */
    public void setOrganization(String org) {this.organization = org;}

    /**
     * Internal Document instance that contains the XML data used to instantiate this obj
     *
     */
    private Document document = null;
    /**
     * getter for document
     *
     * @return a <code>Document</code> value
     */
    public Document getDocument() {return this.document;}
    /**
     * setter for document
     *
     * @param d a <code>Document</code> value
     */
    private void setDocument(Document d) {this.document = d;}



    /**
     * Factory method for creating a ProjectDoc object from data in StoredResource
     *
     * @param sr a <code>StoredResource</code> object containing XML
     * @return a <code>ProjectDoc</code> object
     * @exception DepoException if an error occurs
     */
    public static ProjectDoc getInstance(StoredResource sr) throws DepoException {
       Document doc = sr.getContentsAsDOM();

       Node rnode = doc.selectSingleNode( "/project" );
       String createDate =  rnode.valueOf("@create-date");
       String author = rnode.valueOf("@author");
       String name =  rnode.valueOf("@name") ;
       String description = rnode.valueOf("description");
       String subject = rnode.valueOf("subject");
       String organization = rnode.valueOf("organization");

       Node vrnode = doc.selectSingleNode( "/project/project-resources" );
       String mapCollectionUri = vrnode.valueOf("map-collection");
       String docCollectionUri = vrnode.valueOf("doc-collection");
       String versionCollectionUri = vrnode.valueOf("version-collection");
       String viewCollectionUri = vrnode.valueOf("view-collection");
       ProjectDoc projectdoc = new ProjectDoc(name, name, author, description,
					      subject, organization,
					      mapCollectionUri,
					      viewCollectionUri,
					      docCollectionUri,
					      versionCollectionUri);
       projectdoc.setCreateDate(createDate);
       projectdoc.setDocument(doc);

        return projectdoc;
    }
    
}    
