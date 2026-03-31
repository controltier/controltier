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
//  ResourceVersionHistory.java
//
//  $Id: ResourceVersionHistory.java 9673 2010-01-10 18:09:08Z ahonor $
//  Copyright (c) 2002 networkGPS. All rights reserved.


package org.opendepo.services.version;


import java.util.HashMap;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;

import org.dom4j.Node;
import org.dom4j.DocumentHelper;
import org.dom4j.Document;
import org.dom4j.Element;

import org.apache.log4j.Logger;

import org.opendepo.depo.DepoConstants;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.DepoErrorCodes;



/**
 * ResourceVersionHistory - a collection of ResourceVersion objects and interface to managing them
 * @author        Alex Honor
 * @version       %I%, %G%
 * @since         JDK1.3
 *
 */

public class ResourceVersionHistory  {

    static Logger logger = Logger.getLogger(ResourceVersionHistory.class.getName());

    // XPath expressions for the versionhistory document
    public static String XPATH_ROOT_ELEMENT = "/versionhistory";
    public static String XPATH_EXPR_VERSIONS = XPATH_ROOT_ELEMENT+"/version";
    public static String RESOURCE_NAME_TAG = "entity-name";

    /*
     * A reference to a hashmap containing ResourceVersion objects
     */
    private HashMap versions = new HashMap();

    /*
     * project - name of the project this resource belongs to
     */
    private String project = null;
    public String getProject() {return this.project;}
    public void setProject(String name) {this.project = name;}

    /*
     * id - the entity id this history represents. Should be the local name of an object.
     */
    private String id = null;
    public String getId() {return this.id;}
    public void setId(String id) {this.id = id;}

    /*
     * nsPrefix - the ontology's namespace prefix. Info obtained from Map metadata
     */
    private String nsPrefix = null;
    public String getNsPrefix() {return this.nsPrefix;}
    public void setNsPrefix(String pfx) {this.nsPrefix = pfx;}

    /*
     * maprefUri - the entity's map reference URI. Uniquely identifies a subject in the map
     */
    private String maprefUri = null;
    public String getMaprefUri() {return this.maprefUri;}
    public void setMaprefUri(String uri) {this.maprefUri = uri;}

    /*
     * resourceName - the name of an instance
     */
    private String resourceName = null;
    public String getResourceName() {return this.resourceName;}
    public void setResourceName(String name) {this.resourceName = name;}

    /*
     * resourceType - the type of an instance
     */
    private String resourceType = null;
    public String getResourceType() {return this.resourceType;}
    public void setResourceType(String className) {this.resourceType = className;}

    /*
     * nextId - a counter incremented for the next revision name
     */
    private int nextId ;
    public int getNextId() {return this.nextId;}
    public void setNextId(int i) {this.nextId = i;}


    /*
     * nextId - a counter incremented for the next revision name
     */
    private boolean locked=false ;
    public boolean isLocked() {return this.locked;}
    public void setLocked(boolean l) {this.locked = l;}

    /*
     * getNextIdString - returns a string represnetation of the nextId
     */
    public String getNextIdString() {
        Integer i = new Integer( getNextId() );
        return i.toString();
    }

    /*
     * incrementVersion - increment the nextId property
     */
    public int incrementVersion() {
        setNextId( getNextId() + 1 );
        return getNextId();
    }

        
    /**
     * Constructor
     *
     * @since			JDK1.3
     */

    public ResourceVersionHistory(String project, String id, String prefix, String maprefUri) {
        setProject(project);
        setId(id);
        setNsPrefix(prefix);
        setMaprefUri(maprefUri);
    }

    /*
     * getMaprefXPath - an XPath expression selecting a ResourceVersionHistory document by maprefUri
     */
    public static String getMaprefXPath(String mapref) { return XPATH_ROOT_ELEMENT+"[@mapref-uri='"+mapref+"']"; }

    /*
     * getInstance - return an instance of a ResourceVersionHistory object representing the XML document
     */
    public static ResourceVersionHistory getInstance(Node n) throws DepoException {
        String project = n.valueOf( XPATH_ROOT_ELEMENT+"/@project" );
        String id = n.valueOf( XPATH_ROOT_ELEMENT+"/@id" );
        String prefix = n.valueOf( XPATH_ROOT_ELEMENT+"/@ns-prefix" );
        String uri = n.valueOf( XPATH_ROOT_ELEMENT+"/@mapref-uri" );
        String resourceName = n.valueOf( XPATH_ROOT_ELEMENT+"/@"+RESOURCE_NAME_TAG );
        String resourceType = n.valueOf( XPATH_ROOT_ELEMENT+"/@entity-type" );

        ResourceVersionHistory rvh = new ResourceVersionHistory(project, id, prefix, uri);
        rvh.setResourceName( resourceName );
        rvh.setResourceType( resourceType );

        String currentVers = n.valueOf( XPATH_ROOT_ELEMENT+"/next-id" );
        if ( null == currentVers || "".equals(currentVers) ) {
            rvh.setNextId( 1 );
        } else {
            Integer i = new Integer( currentVers );
            rvh.setNextId( i.intValue() );

        }

        boolean locked = n.selectSingleNode(XPATH_ROOT_ELEMENT+"/version-locked")!=null;
        rvh.setLocked(locked);
        
        return rvh;
    }

    /*
     * add - add a new ResourceVersion object to this history
     */
    public void add(ResourceVersion rv) {
        this.versions.put( rv.getName(), rv );
    }

    /*
     * getResourceVersion - return a ResourceVersion object by it's revision name
     */
    public ResourceVersion getResourceVersion(String name) throws DepoException {
        ResourceVersion rv = null;
        if ( this.versions.containsKey(name) ) {
            rv = (ResourceVersion) this.versions.get(name);
        } else {
            throw new DepoException(DepoErrorCodes.NO_SUCH_VERSION,0, "No such version for name: "+name);
        }
        return rv;
    }

    /*
     * getResourceVersionForSn - selects a ResourceVersion by a map serial number id
     */
    public ResourceVersion getResourceVersionForSn(Node n, int id) throws DepoException {
        String xpath = ResourceVersion.getMapSnXPath(id);

        Node node = n.selectSingleNode( xpath );
        if ( null==node ) {
            throw new DepoException(DepoErrorCodes.NO_SUCH_VERSION, 0, "No version found for map-sn: "+id);
        } 
        return ResourceVersion.getInstance(node);
    }

    /*
     * newResourceVersion - creates a new ResourceVersion object and adds to self
     */
    public ResourceVersion newResourceVersion(int mapSn, String label, String author, String comment) {
        ResourceVersion rv = new ResourceVersion(getNextIdString(), author, comment);
        rv.setMapSn( mapSn );
        rv.setLabel( label  );
        rv.setHistory( this );
        // add it to this collection
        add( rv );

        // update the counter
        incrementVersion();
        
        return rv;
    }

    /*
     * load - loads a vershionhistory document node and populates self with all instances of the revision objects
     */
    public void load(Node n) throws DepoException {
        if ( null == n )
            throw new DepoException(DepoErrorCodes.RESOURCE_CONTENT_ERROR,0,"Document node was null.");
        List nodes = n.selectNodes( XPATH_EXPR_VERSIONS );
        logger.debug("Found "+nodes.size()+" matching nodes");

        for (Iterator iter = nodes.iterator(); iter.hasNext(); ) {
            Node node = (Node) iter.next();
            ResourceVersion rv = ResourceVersion.getInstance( node );
            rv.setHistory(this);
            add( rv );
        }
    }

    /*
     * list - returns the collection of contained ResourceVersion obejcts
     */
    public Collection list() {
        return this.versions.values();
    }

    /*
     * getLast - return the ResourceVersion objects last added up to "num" times ago
     */
    public Collection getLast(int num) {
        Collection last = new ArrayList();

        // First list all the version ids within this history
        HashMap hm = new HashMap();
        List idList = new ArrayList(); // to contain a set of Integer objects

        Collection versions = list();
        for (Iterator iter = versions.iterator(); iter.hasNext(); ) {
            ResourceVersion rv = (ResourceVersion) iter.next();
            Integer idInt = new Integer( rv.getName() );
            if ( idList.contains( idInt ) ) {
            } else {
                idList.add( idInt );
                hm.put( idInt, rv );
            }
        }
        // Sort then reverse the order of the keys
        Collections.sort( idList );
        Collections.reverse( idList );
        //  count back num times and add each selected rv to the list
        for (Iterator siter = idList.iterator(); siter.hasNext(); ) {
            if ( last.size() >= num ) break;
            Integer rvIdInt = (Integer) siter.next();
            last.add( hm.get( rvIdInt ) );
        }
        return last;
    }
    
    /*
     * toDocument - serialize this ResourceVersionHistory object to a Dom4j document.
     */
    public Document toDocument() {
        Document document = DocumentHelper.createDocument();

        Element rootElement = document.addElement( "versionhistory" )
            .addAttribute( "project", getProject() )
            .addAttribute( "id", getId() )
            .addAttribute( "ns-prefix", getNsPrefix() )
            .addAttribute( "mapref-uri", getMaprefUri() )
            .addAttribute( "entity-type", getResourceType() )
            .addAttribute( RESOURCE_NAME_TAG, getResourceName() );
        rootElement.addElement( "next-id" )
            .addText( getNextIdString() );
        if(locked)
            rootElement.addElement("version-locked");
        // write out all the versions to the doc too
        Collection versions = list();
        for (Iterator iter = versions.iterator(); iter.hasNext(); ) {
            ResourceVersion rv = (ResourceVersion) iter.next();
            rv.writeElement(rootElement);
        }

        return document;

    }
    
}
