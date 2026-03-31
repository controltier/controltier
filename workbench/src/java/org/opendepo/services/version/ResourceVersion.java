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
//  ResourceVersion.java
//
//  $Id: ResourceVersion.java 8007 2008-03-29 01:06:19Z gschueler $
//  Copyright (c) 2002 networkGPS. All rights reserved.


package org.opendepo.services.version;


import java.io.File;
import java.io.StringWriter;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.dom4j.Node;
import org.dom4j.DocumentHelper;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.DocumentException;
import org.dom4j.QName;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.XMLWriter;

import org.apache.log4j.Logger;

import org.opendepo.depo.storedresource.StoredResource;
import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;




/**
* ResourceVersion is the ...
 *
 * @author	Alex Honor
 * @version	%I%, %G%
 * @since	JDK1.3
 */

public class ResourceVersion {

    static Logger logger = Logger.getLogger(ResourceVersion.class.getName());


    // XML Tags
    public static String XPATH_EXPR_VERSION = "/version";
    public static String XPATH_EXPR_VERSIONS =
	"/versionhistory/*[starts-with(name(),'versio')]";

    // Possible versioning commands
    public static String OPERATION_CREATE = "CREATE"; // create a resource
    public static String OPERATION_DELETE = "DELETE"; // remove a  resource
    public static String OPERATION_UPDATE = "UPDATE"; // edit/update a resource
    public static String OPERATION_PROPERTY = "PROPERTY"; // change the property of a class
    public static String OPERATION_LOCK = "LOCK"; // lock a resource
    public static String OPERATION_UNLOCK = "UNLOCK"; // unlock a resource
    public static String OPERATION_UNKNOWN = "UNKNOWN"; // default action but shouldn't be used.
    /**
     * Constructor
     *
     * @since			JDK1.3
     */

    public ResourceVersion(String name, String author, String description) {
        setName(name);
        setAuthor(author);
        setDescription(description);
    }

    /*
     * getMapSnXPath - returns a string containing an xpath expression selecting the map serial number node
     */
    public static String getMapSnXPath(int sn) { return XPATH_EXPR_VERSIONS+"[@map-sn='"+sn+"']"; }

    /*
     * name - the name (i.e, the revision id) of the versioned resource object
     */
    private String name = null;
    public String getName() {return this.name;}
    public void setName(String name) {this.name = name;}

    /*
     * label - the logical name of a revision id. used for tagging.
     */
    private String label = null;
    public String getLabel() {return this.label;}
    public void setLabel(String label) {this.label = label;}
    /*
     * description - descriptive comment about the change
     */
    private String description = "NONE";
    public String getDescription() {return this.description;}
    public void setDescription(String desc) {this.description = desc;}

    /*
     * createDate - date revision was created. Initializes if not defined
     */    
    private String createDate = null;
    public String getCreateDate() {
        if ( null == this.createDate ) {
            Date dNow = new Date();
            setCreateDate( dNow.toString() );
        } 
        return this.createDate;
    }
    public void setCreateDate(String utime) {this.createDate = utime;}

    /*
     * author - user who is making the new version
     */    
    private String author = "";
    public String getAuthor() {return this.author;}
    public void setAuthor(String name) {this.author = name;}

    /*
     * opration - the name of the action against the versioned resource.
     */    
    private String operation = null;
    public String getOperation() {
        if ( null == this.operation ) {
            setOperation(OPERATION_UNKNOWN);
        }
        return this.operation;
    }
    public void setOperation(String operation) {this.operation = operation;}

    /*
     * mapSn - The map's serial-number aka it's version id
     */
    private int mapSn = 00; // initializing to a bogus value
    public int getMapSn() {return this.mapSn;}
    public void setMapSn(int i) {this.mapSn = i;}

    /*
     * rdfXml - a variable containing a string representation of the RDF for this resource
     */    
    private String rdfXml = "";
    public String getRdfXml() {return this.rdfXml;}
    public void setRdfXml(String xml) {this.rdfXml = xml;}
    /*
     * history - a reference to the ResourceVersionHistory object that is the container of this instance
     */    
    private ResourceVersionHistory history = null;
    public ResourceVersionHistory getHistory() {return this.history;}
    public void setHistory(ResourceVersionHistory rvh) {this.history = rvh;}
    /*
     * rdfElement - a reference to the document element containing the data for this object
     */
    private Element rdfElement = null;
    public Element getRdfElement() {return this.rdfElement;}
    public void setRdfElement(Element e) {this.rdfElement = e;}

    /*
     * getMapSn - a procedure to return the XPath expression to the map serial number
     */
    public static String getMapSn(Document d) {
        Node node = d.selectSingleNode( "/version" );
        return node.valueOf("@map-sn");
    }

    /*
     * getRdfHtml - returns RDF-XML formatted as HTML
     */
    public String getRdfHtml() {

        StringWriter sw = new StringWriter();
        try {
            OutputFormat format = OutputFormat.createPrettyPrint();

            /*
             * needs dom4j 1.4
               format.setNewLineAfterNTags(2); 
               format.setXHTML(true);  //Default is false, this produces XHTML
             */
            
            XMLWriter writer = new XMLWriter(sw, format);
            Document document = DocumentHelper.parseText( getRdfXml() );
            writer.write(document);
            writer.flush();
        } catch (DocumentException e) {
            logger.error("getRdfHtml() got DocumentException: "+e.getMessage());
        } catch (IOException e) {
            logger.error("getRdfHtml() got IOException: "+e.getMessage());
        }
        return sw.toString();
    }

    /*
     * writeRdfElement - takes RDF data passed inside a StoredResource and sets the rdfElement property
     */
    public void writeRdfElement(StoredResource sr) throws DepoException {
        // access the XML data inside the stored resource
        Document rdf = sr.getContentsAsDOM();
        // retrieve the root node of the xml doc
        Element rdfRootElement = rdf.getRootElement();
        setRdfElement( rdfRootElement );
    }

    /*
     * writeElement - called by ResourceRevisionHistory to write the RDF data into a versionhistory document
     */
    public void writeElement(Element e) {

        Element versionElement = e.addElement( "version" )
            .addAttribute( "id", getName() )
            .addAttribute( "label", getLabel() )
            .addAttribute( "map-sn", Integer.toString(getMapSn()));

        versionElement.addElement( "author" )
            .addText( getAuthor() );
        versionElement.addElement( "date" )
            .addText( getCreateDate() );
        versionElement.addElement( "comment" )
            .addText( getDescription() );
        versionElement.addElement( "operation" )
            .addText( getOperation() );

        // set model element to contain the RDF-XML data
        Element modelElm = versionElement.addElement( "model" );

        /*
         * check to see RDF data has been populated
         */
        Node rdfElm = (Node) getRdfElement();
        if ( null != rdfElm ) {
            /*
             * insert the element containing the rdf in this node
             * detach() method used to remove node from its source document and add it to modelElm
             */
            modelElm.add( rdfElm.detach() );
        }
         
    }

    /*
     * getInstance - parses a dom4j document node and reads data fields, returning an instance
     * with those values.
     */
    public static ResourceVersion getInstance(Node versionNode) throws DepoException {
        if (null==versionNode)
            throw new DepoException(DepoErrorCodes.NO_SUCH_VERSION, 0, "Document node null");
        String name = versionNode.valueOf( "@id" );
        String label = versionNode.valueOf( "@label" );
        String author = versionNode.valueOf( "author" );
        String desc = versionNode.valueOf( "comment" );
        ResourceVersion rv = new ResourceVersion(name, author, desc);
        rv.setLabel( label );
        rv.setCreateDate( versionNode.valueOf( "date" ) );
        rv.setOperation( versionNode.valueOf( "operation" ) );
        String sn =  versionNode.valueOf("@map-sn");
        if ( null != sn && ! "".equals(sn) )  {
            rv.setMapSn(Integer.parseInt(sn));
        } else {
            logger.error("getInstance() did not find a serial number from Document node. id:"+name);
            throw new DepoException(DepoErrorCodes.NO_SUCH_VERSION, 0, "No map serial number for version");
        }

        
        Node n = versionNode.selectSingleNode( "model" );
        if ( null != n && n.getNodeType()==Node.ELEMENT_NODE) {
            Element e = ((Element)n).element(QName.get("RDF","rdf","http://www.w3.org/1999/02/22-rdf-syntax-ns#"));
            //logger.info("add rdf node: "+e.getName()+", ns: "+e.getNamespace());
            if(null !=e ){
                rv.setRdfElement( (Element)e.detach() );
                rv.setRdfXml( e.asXML() );
            }else{
                //logger.info("RDF element is null: \n"+n.asXML());
            }
        }else{
            //logger.info("model element is null");
        }
        logger.debug("Returning instance of ResourceVersion: "+name);
        return rv;
    }

}
