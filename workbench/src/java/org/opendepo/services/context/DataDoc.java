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
//  DataDoc.java
//
//  $Id: DataDoc.java 9673 2010-01-10 18:09:08Z ahonor $
//  Copyright (c) 2002 networkGPS. All rights reserved.


package org.opendepo.services.context;

import java.util.Date;
import java.text.SimpleDateFormat;
import java.io.IOException;

import org.apache.log4j.Logger;

import org.dom4j.Node;
import org.dom4j.DocumentHelper;
import org.dom4j.Document;
import org.dom4j.Element;

import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.map.Map;
import org.opendepo.depo.map.Instance;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;



/**
 * Creates and manages view documents.
 * @author        Alex Honor
 * @version       $Revision: 9673 $
 * @since         JDK1.3
 *
 */

public class DataDoc implements ContextView{

    /**
     * Variable <code>logger</code> containing log4j category
     *
     */
    private static Logger logger = Logger.getLogger(DataDoc.class.getName());


    /**
     * Creates a new <code>DataDoc</code> instance.
     *
     * @param map a <code>Map</code> value
     * @param instance an <code>Instance</code> value
     * @param cp a <code>ContextPath</code> value
     * @param name a <code>String</code> value
     * @param author a <code>String</code> value
     * @param resourceVersion an <code>int</code> value
     */
    public DataDoc(Map map, Instance instance, ContextPath cp,
                   String name, String author, int resourceVersion) {
        setMap(map);
        setInstance(instance);
        setMaprefUri(instance.getMaprefUri());
        setName(name);
        setAuthor(author);
        setContextPathNode(new ContextPathNode(cp));
        setFrameworkProject(cp.lookupKBKey());
        setResourceType(cp.lookupTargetClassName());
        setResourceName(cp.lookupConstraintInstanceName());
        setDirectionConstraint(cp.getDirectionConstraint());
        setProximityConstraint(cp.getProximityConstraint());
        setResourceVersion(resourceVersion);
    }

    /**
     * Creates a new <code>DataDoc</code> instance from the StoredResource
     * @param sr a <code>StoredResource</code> value
     * @exception DepoException if an error occurs
     */
    public DataDoc(StoredResource sr) throws DepoException {
        this(sr.getContentsAsDOM());
    }
    /**
     * Creates a new <code>DataDoc</code> instance from the StoredResource
     * @param doc a <code>Document</code> 
     * @exception DepoException if an error occurs
     */
    public DataDoc(Document doc) throws DepoException {
        setDocument(doc);
        Node rnode = getDocument().selectSingleNode("/viewdoc");
        setCreateDate(rnode.valueOf("@create-date"));
        setAuthor(rnode.valueOf("@author"));
        setName(rnode.valueOf("@name"));
        setFrameworkProject(rnode.valueOf("@project"));

        Node vrnode =  getDocument().selectSingleNode("/viewdoc/view/entities/entity");
        setResourceType(vrnode.valueOf("@class"));
        setResourceName(vrnode.valueOf("@name"));
        setMaprefUri(vrnode.valueOf("@mapref-uri"));
        String revision = vrnode.valueOf("@revision");
        if (null == revision || "".equals(revision)) {
            revision = "0";
            logger.warn("DataDoc found with no version. name: " + getName() 
			+ " Setting revision value '0'");
        }
        setResourceVersion(Integer.parseInt(revision));
        vrnode =  getDocument().selectSingleNode("/viewdoc/view/constraints");
        vrnode.valueOf("entity-constraint/@class");
        vrnode.valueOf("entity-constraint/@name");
        setProximityConstraint(Integer.parseInt(vrnode.valueOf("proximity-constraint")));
        setDirectionConstraint(vrnode.valueOf("direction-constraint"));
        setContextPathNode(new ContextPathNode(getContextPath()));
    }

    /**
     * Creates an instance of DataDoc fro the supplied data from
     * specified StoredResource object.
     * @param sr a <code>StoredResource</code> value
     * @return a <code>DataDoc</code> value
     * @exception DepoException if an error occurs
     */
    public static DataDoc getInstance(StoredResource sr) throws DepoException {
        return new DataDoc(sr);
    }
    /**
     * Creates an instance of DataDoc fro the supplied data from
     * specified StoredResource object.
     * @param doc <code>Document</code> value
     * @return a <code>DataDoc</code> value
     * @exception DepoException if an error occurs
     */
    public static DataDoc getInstance(Document doc) throws DepoException {
        return new DataDoc(doc);
    }
    
    /**
     * Variable <code>map</code> holds reference to Map object 
     * containing RDF data
     */
    private Map map = null;

    /**
     *  <code>getMap</code> returns the map instance
     *
     * @return a <code>Map</code> value
     */
    protected Map getMap() { return this.map; }

    /**
     * <code>setMap</code> sets the map object.
     *
     * @param map a <code>Map</code> value
     */
    protected void setMap(Map map) { this.map = map;}

    /**
     * Variable <code>instance</code> holds reference to the
     * target entity.
     */
    private Instance instance = null;

    /**
     * <code>getInstance</code> returns the entity object
     *
     * @return an <code>Instance</code> value
     */
    protected Instance getInstance() { return this.instance; }

    /**
     * <code>setInstance</code> setter for instance
     *
     * @param in an <code>Instance</code> value
     */
    protected void setInstance(Instance in) { this.instance = in; }
    
    /**
     * The variable <code>name</code> is the name of the document.
     *
     */
    private String name = null;

    /**
     *  <code>getName</code> is getter method for doc name
     *
     * @return a <code>String</code> value
     */
    public String getName() { return this.name; }

    /**
     *<code>setName</code> method is setter for doc name
     *
     * @param name a <code>String</code> value
     */
    public void setName(String name) { this.name = name;}

    /**
     * The variable <code>description</code> contains the descripton.
     *for document.
     */
    private String description = null;

    /**
     *  <code>getDescription</code> description getter method.
     *
     * @return a <code>String</code> value
     */
    public String getDescription() { return this.description; }

    /**
     * <code>setDescription</code> description setter method.
     *
     * @param desc a <code>String</code> value
     */
    public void setDescription(String desc) { this.description = desc;}

    /**
     * Variable <code>createDate</code> contains the date
     * the document was generated.
     */
    private String createDate = null;

    /**
     *  <code>getCreateDate</code> createDate getter method.
     *
     * @return a <code>String</code> value
     */
    public String getCreateDate() { return this.createDate; }

    /**
     * <code>setCreateDate</code> createDate setter method.
     *
     * @param utime a <code>String</code> value
     */
    public void setCreateDate(String utime) { this.createDate = utime;}

    /**
     * Variable <code>author</code> contains the document author
     * defaults to nobody.
     */
    private String author = "nobody";

    /**
     * <code>getAuthor</code> author getter method.
     *
     * @return a <code>String</code> value
     */
    public String getAuthor() { return this.author; }

    /**
     * <code>setAuthor</code> author setter method
     *
     * @param name a <code>String</code> value
     */
    public void setAuthor(String name) { this.author = name;}

    /**
     * variable <code>project</code> where document is stored.
     *
     */
    private String project = null;

    /**
     * <code>getFrameworkProject</code> project getter method
     *
     * @return a <code>String</code> value
     */
    public String getFrameworkProject() { return this.project; }

    /**
     * <code>setDepot</code> project setter method.
     *
     * @param project a <code>String</code> value
     */
    public void setFrameworkProject(String project) { this.project = project;}

    /**
     * Variable <code>maprefUri</code> contains the maprefUri of target entity.
     *
     */
    private String maprefUri = null;

    /**
     * Describe <code>getMaprefUri</code> method here.
     *
     * @return a <code>String</code> value
     */
    public String getMaprefUri() { return this.maprefUri;}

    /**
     * Describe <code>setMaprefUri</code> method here.
     *
     * @param uri a <code>String</code> value
     */
    public void setMaprefUri(String uri) { this.maprefUri = uri;}
    
    /**
     * Describe variable <code>resourceType</code> here.
     *
     */
    private String resourceType = null;

    /**
     * Describe <code>getResourceType</code> method here.
     *
     * @return a <code>String</code> value
     */
    public String getResourceType() { return this.resourceType;}

    /**
     * Describe <code>setResourceType</code> method here.
     *
     * @param type a <code>String</code> value
     */
    public void setResourceType(String type) { this.resourceType = type;}

    /**
     * Describe variable <code>resourceOrder</code> here.
     *
     */
    private String resourceOrder = null;

    /**
     * Describe <code>getResourceOrder</code> method here.
     *
     * @return a <code>String</code> value
     */
    public String getResourceOrder() { return this.resourceOrder;}

    /**
     * Describe <code>setResourceOrder</code> method here.
     *
     * @param order a <code>String</code> value
     */
    public void setResourceOrder(String order) { this.resourceOrder = order;}

    /**
     * Describe variable <code>resourceName</code> here.
     *
     */
    private String resourceName = null;

    /**
     * Describe <code>getResourceName</code> method here.
     *
     * @return a <code>String</code> value
     */
    public String getResourceName() { return this.resourceName;}

    /**
     * Describe <code>setResourceName</code> method here.
     *
     * @param name a <code>String</code> value
     */
    public void setResourceName(String name) { this.resourceName = name;}

    /**
     * Describe variable <code>resourceVersion</code> here.
     *
     */
    private int resourceVersion;

    /**
     * Describe <code>getResourceVersion</code> method here.
     *
     * @return an <code>int</code> value
     */
    public int getResourceVersion() { return this.resourceVersion;}

    /**
     * Describe <code>setResourceVersion</code> method here.
     *
     * @param version an <code>int</code> value
     */
    public void setResourceVersion(int version) { this.resourceVersion = version;}
    
    /**
     * Describe variable <code>proximityConstraint</code> here.
     *
     */
    private int proximityConstraint = 1;

    /**
     * Describe <code>getProximityConstraint</code> method here.
     *
     * @return an <code>int</code> value
     */
    public int getProximityConstraint() { return this.proximityConstraint;}

    /**
     * Describe <code>setProximityConstraint</code> method here.
     *
     * @param length an <code>int</code> value
     */
    public void setProximityConstraint(int length) { this.proximityConstraint = length;}

    /**
     * Describe variable <code>directionConstraint</code> here.
     *
     */
    private String directionConstraint = DepoConstants.INTERNAL;
    /**
     * Describe <code>getDirectionConstraint</code> method here.
     *
     * @return a <code>String</code> value
     */
    public String getDirectionConstraint() { return this.directionConstraint;}
    /**
     * Describe <code>setDirectionConstraint</code> method here.
     *
     * @param constraint a <code>String</code> value
     */
    public void setDirectionConstraint(String constraint) { 
	this.directionConstraint = constraint;
    }

    /**
     * Describe <code>getContextPath</code> method here.
     *
     * @return a <code>ContextPath</code> value
     * @exception DepoException if an error occurs
     */
    public ContextPath getContextPath() throws DepoException {
        ContextPath cp = new ContextPath("/Domain=" + getFrameworkProject(),
                                         "/Resource=" + getResourceType(),
                                         "/Instance=" + getResourceName());
        cp.setDirectionConstraint(getDirectionConstraint());
        cp.setProximityConstraint(getProximityConstraint());
        return cp;
    }
    
    
    /**
     * Describe variable <code>contextPathNode</code> here.
     *
     */
    private ContextPathNode contextPathNode = null;
    /**
     * Describe <code>getContextPathNode</code> method here.
     *
     * @return a <code>ContextPathNode</code> value
     */
    public ContextPathNode getContextPathNode() { return this.contextPathNode; }
    /**
     * Describe <code>setContextPathNode</code> method here.
     *
     * @param cpn a <code>ContextPathNode</code> value
     */
    public void setContextPathNode(ContextPathNode cpn) {
	this.contextPathNode = cpn;
    }

    /**
     * Describe variable <code>document</code> here.
     *
     */
    private Document document = null;
    /**
     * Describe <code>getDocument</code> method here.
     *
     * @return a <code>Document</code> value
     */
    public Document getDocument() { return this.document;}
    /**
     * Describe <code>setDocument</code> method here.
     *
     * @param doc a <code>Document</code> value
     */
    public void setDocument(Document doc) { this.document = doc;}
    

    /**
     * Generates a Document object containing the view data.
     *
     * @return a <code>Document</code> value
     * @exception DepoException if an error occurs
     */
    public Document createDocument() throws DepoException {
        Document document = DocumentHelper.createDocument();
        Date dNow = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat ("yyyyMMddHHmmss");

        setCreateDate(formatter.format(dNow));
        Element rootElement = document.addElement("viewdoc")
            .addAttribute("create-date", getCreateDate())
            .addAttribute("author", getAuthor())
            .addAttribute("name", getName())
            .addAttribute("project", getFrameworkProject())
            .addAttribute("server", DepoConstants.SERVER_URI)
            .addAttribute("version", "1.0");

        insertElements(rootElement);
        setDocument(document);
        return document;
    }
    public Element insertElements(Element rootElement) throws DepoException{
        
        Element viewElement = rootElement.addElement("view");

        getContextPathNode().writeElement(viewElement);
        
        Element entities = viewElement.addElement("entities");
        Element entityElement = entities.addElement("entity")
            .addAttribute("name", instance.getName())
            .addAttribute("class", instance.getType().getName())
            .addAttribute("mapref-uri", instance.getMaprefUri())
            .addAttribute("revision",
                          Integer.toString(getResourceVersion()));

        Element entitiesElement = rootElement.addElement("entities");
        String role = "target";
        EntityNode en = new EntityNode(map, instance, entitiesElement, role,
                                       getDirectionConstraint(),
                                       getProximityConstraint());
        en.writeToElement(entitiesElement);
        return rootElement;
    }



}
