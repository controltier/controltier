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
 * ResourceWrap.java
 * 
 * User: greg
 * Created: Jun 14, 2005 11:11:16 AM
 * $Id: ResourceWrap.java 8462 2008-07-19 17:01:58Z ahonor $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.datatypes.xsd.XSDDatatype;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;

import java.util.*;

import org.opendepo.depo.map.vocabulary.Types;
import org.apache.log4j.Logger;


/**
 * A wrapper for a Jena Resource.  This class will cache the statements where the resource is the subject, as well
 * as depo:resources statements where the resource is the object.  The statements will be read from the model once
 * on demand. This class has convenience methods for accessing string literal statements and Resource statements. It
 * also defines equality based on the Resource URI, so can be used stored as hash keys.
 */
class ResourceWrap {
    private static Logger logger = Logger.getLogger(ResourceWrap.class);
    Resource res;
    HashMap stmts;
    HashMap refStmts;

    public boolean equals(Object o) {
        return (o != null) && (o instanceof ResourceWrap)
               && (((ResourceWrap) o).getResource().getURI().equals(getResource().getURI()));
    }

    public int hashCode() {
        int x = 17;
        x = x * 37 + getResource().getURI().hashCode();
        return x;
    }

    /**
     * create wrapper for a resource
     */
    public ResourceWrap(Resource r) {
        this.res = r;
    }

    /**
     * return the HashMap of statements.  Each key is the URI String for a property, and the value is a HashSet of
     * RDFNodes.
     */
    public HashMap getStatements() {
        return stmts();
    }

    /**
     * return a HashSet of RDFNodes which are objects of the given property.
     */
    public HashSet getStatements(com.hp.hpl.jena.rdf.model.Property p) {
        return getStatements(p.getURI());
    }

    /**
     * return a HashSet of RDFNodes which are objects of the given property URI.
     */
    public HashSet getStatements(String uri) {
        return (HashSet) stmts().get(uri);
    }

    /**
     * return a String which is the object of the sole statement of the given property.
     */
    public String getString(com.hp.hpl.jena.rdf.model.Property p) {
        return getString(p.getURI());
    }

    /**
     * return a String which is the object of the sole statement of the given property.
     */
    public String getString(String uri) {
        HashSet hs = getStatements(uri);
        if (null == hs) {
            return null;
        }
        if (hs.size() == 1) {
            RDFNode n = (RDFNode) hs.iterator().next();
            if (n.canAs(Literal.class)) {
                Literal l = (Literal) n.as(Literal.class);
                if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDstring)) {
                    return l.getString();
                }
            }
        } else {
            logger.warn(
                "instance " + getURI() + " has multiple statements for property " + uri + ", returning null");
        }
        return null;
    }

    /**
     * return a non-null String which is the object of the sole statement of the given property. "" (the empty
     * string) will be returned if the property does not exist.
     */
    public String getStringNotNull(com.hp.hpl.jena.rdf.model.Property p) {
        return getStringNotNull(p.getURI());
    }

    /**
     * return a non-null String which is the object of the sole statement of the given property. "" (the empty
     * string) will be returned if the property does not exist.
     */
    public String getStringNotNull(String uri) {
        String s = getString(uri);
        if (null == s) {
            return "";
        }
        return s;
    }

    /**
     * return the RDF:type resource
     */
    public Resource getType() {
        Resource type = getObjectResource(RDF.type);
        if (null == type) {
            throw new RuntimeException("Unable to determine type for resource: " + getURI());
        }
        return type;
    }

    /**
     * return the RDFS:label string
     */
    public String getName() {
        return getString(RDFS.label);
    }

    /**
     * return the RDFS:comment string
     */
    public String getComment() {
        return getString(RDFS.comment);
    }

    /**
     * return the resource object for the statement property, or null
     */
    public Resource getObjectResource(com.hp.hpl.jena.rdf.model.Property p) {
        return getObjectResource(p.getURI());
    }

    /**
     * return the resource object for the statement property, or null
     */
    public Resource getObjectResource(String uri) {
        HashSet hs = getStatements(uri);
        if (null == hs) {
            return null;
        }
        if (hs.size() == 1) {
            RDFNode n = (RDFNode) hs.iterator().next();
            if (n.canAs(Resource.class)) {
                return (Resource) n.as(Resource.class);
            }
        } else {
            logger.warn(
                "instance " + getURI() + " has multiple statements for property " + uri + ", returning null");
        }
        return null;
    }

    /**
     * return the collection of resource objects for the statement property, or an empty collection
     */
    public Collection getObjectResources(com.hp.hpl.jena.rdf.model.Property p) {
        return getObjectResources(p.getURI());
    }

    /**
     * return the collection of resource objects for the statement property, or an empty collection
     */
    public Collection getObjectResources(String uri) {
        HashSet hs = getStatements(uri);
        ArrayList l = new ArrayList();
        if (null == hs) {
            return l;
        }
        for (Iterator i = hs.iterator(); i.hasNext();) {

            RDFNode n = (RDFNode) i.next();
            if (n.canAs(Resource.class)) {
                l.add((Resource) n.as(Resource.class));
            }
        }
        return l;
    }

    /**
     * Get a collection of strings referenced by a property
     *
     * @param prop The predicate to search for
     * @return  a Collection of {@link String) values
     */
    public Collection getStringsProperty(com.hp.hpl.jena.rdf.model.Property prop) {
        final ArrayList result = new ArrayList();
        for (Iterator iter = getObjectLiterals(prop).iterator(); iter.hasNext();) {
            Literal l = (Literal) iter.next();
            if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDstring)) {
                result.add(l.getString());
            }
        }        
        return result;
    }

    /**
     * return the collection of literals for the statement property, or an empty collection
     * @param p Property uri
     * @return Returns a Collection of {@link Literal} values
     */
    public Collection getObjectLiterals(com.hp.hpl.jena.rdf.model.Property p) {
        return getObjectLiterals(p.getURI());
    }

    /**
     * return the collection of literals objects for the statement property, or an empty collection
     * @param uri Property uri
     * @return Returns a Collection of {@link Literal} values
     */
    public Collection getObjectLiterals(String uri) {
        HashSet hs = getStatements(uri);
        ArrayList l = new ArrayList();
        if (null == hs) {
            return l;
        }
        for (Iterator i = hs.iterator(); i.hasNext();) {

            RDFNode n = (RDFNode) i.next();
            if (n.canAs(Literal.class)) {
                l.add((Literal) n.as(Literal.class));
            }
        }
        return l;
    }

    /**
     * return the HashMap of reference statements.  Each key is the URI String for a property, and the value is a
     * HashSet of Resources which are the Subject of the statements.
     */
    public HashMap getRefStatements() {
        return refStmts();
    }

    /**
     * return  a HashSet of Resources which are the Subject of the statements for the given property.
     */
    public HashSet getRefStatements(com.hp.hpl.jena.rdf.model.Property p) {
        return getRefStatements(p.getURI());
    }

    /**
     * return  a HashSet of Resources which are the Subject of the statements for the given property URI.
     */
    public HashSet getRefStatements(String uri) {
        return (HashSet) refStmts().get(uri);
    }

    /**
     * return  a Collection of Resources which are the Subject of the statements for the given property.
     */
    public Collection getSubjectReferers(com.hp.hpl.jena.rdf.model.Property p) {
        return getSubjectReferers(p.getURI());
    }

    /**
     * return  a Collection of Resources which are the Subject of the statements for the given property.
     */
    public Collection getSubjectReferers(String uri) {
        HashSet hs = getRefStatements(uri);
        ArrayList l = new ArrayList();
        if (null == hs) {
            return l;
        }
        for (Iterator i = hs.iterator(); i.hasNext();) {

            Resource n = (Resource) i.next();
            l.add(n);
        }
        return l;
    }

    /**
     * get the Resource wrapped by this wrapper
     */
    public Resource getResource() {
        return res;
    }

    /**
     * get the URI of the resource wrapped by this wrapper
     */
    public String getURI() {
        return res.getURI();
    }

    /**
     * get the HashMap of statements about this resource
     */
    HashMap stmts() {
        if (stmts == null) {
            readStatements();
        }
        return stmts;
    }

    /**
     * read the HashMap of statements about this resource from the model and then cache them
     */
    void readStatements() {
        HashMap stmts = new HashMap();
        StmtIterator stmi = res.listProperties();
        while (stmi.hasNext()) {
            Statement stm = stmi.nextStatement();
            HashSet hs;
            if (stmts.containsKey(stm.getPredicate().getURI())) {
                hs = (HashSet) stmts.get(stm.getPredicate().getURI());
            } else {
                hs = new HashSet();
                stmts.put(stm.getPredicate().getURI(), hs);
            }
            hs.add(stm.getObject());
        }
        this.stmts = stmts;
    }

    /**
     * get the HashMap of depo:resources statements referring to this Resource
     */
    HashMap refStmts() {
        if (refStmts == null) {
            readRefStatements();
        }
        return refStmts;
    }

    /**
     * read the HashMap of depo:resources statements referring to this Resource and then cache them
     */
    void readRefStatements() {
        HashMap refStmts = new HashMap();
        StmtIterator stmi = res.getModel().listStatements(null, Types.resources, res);
        while (stmi.hasNext()) {
            Statement stm = stmi.nextStatement();
            HashSet hs;
            if (refStmts.containsKey(stm.getPredicate().getURI())) {
                hs = (HashSet) refStmts.get(stm.getPredicate().getURI());
            } else {
                hs = new HashSet();
                refStmts.put(stm.getPredicate().getURI(), hs);
            }
            hs.add(stm.getSubject());
        }
        this.refStmts = refStmts;
    }
}
