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
 * ModelHelper.java
 * 
 * User: greg
 * Created: Aug 17, 2004 11:27:25 AM
 * $Id: ModelHelper.java 8009 2008-03-31 21:19:40Z gschueler $
 */
package org.opendepo.utils;


import com.hp.hpl.jena.datatypes.xsd.XSDDatatype;
import com.hp.hpl.jena.datatypes.xsd.XSDDateTime;
import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDFS;

import java.util.*;


/**
 * ModelHelper is a wrapper for a Jena Model which provides numerous convenience methods.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8009 $
 */
public class ModelHelper {
    private Model model;

    public ModelHelper(Model model) {
        this.model = model;
    }

    public Model getModel() {
        return model;
    }

    /**
     * Return true if the resource has the property with a string literal object (typed), or an untyped literal. Return
     * false if the object is not a string literal or untyped literal, or if not statement is found with that property.
     *
     * @param r
     * @param p
     *
     * @return
     */
    public boolean hasString(Resource r, Property p) {
        return getString(r, p) != null;
    }

    /**
     * Return the String value of the literal object of the statement, if {@link #hasString(com.hp.hpl.jena.rdf.model.Resource,
        * com.hp.hpl.jena.rdf.model.Property) hasString()} would evaluate to true, otherwise return null.
     *
     * @param r
     * @param p
     *
     * @return a String, or null
     */
    public String getString(Resource r, Property p) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Literal.class)) {
                Literal l = (Literal) node.as(Literal.class);
                if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDstring)) {
                    return l.getString();
                }
            }
        }
        return null;
    }

    /**
     * Return the String returned by {@link #getString(com.hp.hpl.jena.rdf.model.Resource,
        * com.hp.hpl.jena.rdf.model.Property) getString()} or a default value if null would be returned.
     *
     * @param r
     * @param p
     * @param def value to return instead of null
     *
     * @return Statement string value, or def
     */
    public String getStringOr(Resource r, Property p, String def) {
        String s = getString(r, p);
        if (s == null) {
            return def;
        }
        return s;
    }

    /**
     * Return the string value, or the empty string if it is not found.
     *
     * @param r
     * @param p
     *
     * @return Statement string value, or ""
     */
    public String getStringOrBlank(Resource r, Property p) {
        return getStringOr(r, p, "");
    }

    /**
     * Return the rdfs:comment property string
     *
     * @param r
     *
     * @return
     */
    public String getComment(Resource r) {
        return getString(r, RDFS.comment);
    }

    /**
     * Return the rdfs:label property string
     *
     * @param r
     *
     * @return
     */
    public String getName(Resource r) {
        return getString(r, RDFS.label);
    }

    /**
     * Return an int value from the statement, or 0 (zero).
     *
     * @param r
     * @param p
     *
     * @return
     */
    public int getInt(Resource r, Property p) {
        return getIntOr(r, p, 0);
    }

    /**
     * Return true if a statement exists which has a integer typed literal object, or an untyped literal object.
     *
     * @param r
     * @param p
     *
     * @return
     */
    public boolean hasInt(Resource r, Property p) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Literal.class)) {
                Literal l = (Literal) node.as(Literal.class);
                if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDint)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Return the int value for the statement, or a default value.
     *
     * @param r
     * @param p
     * @param def value to return if an int is not found.
     *
     * @return
     */
    public int getIntOr(Resource r, Property p, int def) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Literal.class)) {
                Literal l = (Literal) node.as(Literal.class);
                if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDint)) {
                    return l.getInt();
                }
            }
        }
        return def;
    }

    /**
     * Return a boolean value for the statement, or the default boolean.
     *
     * @param r
     * @param p
     * @param def value to return if no boolean object is found
     *
     * @return boolean value of the statement object, or the default
     */
    public boolean getBooleanOr(Resource r, Property p, boolean def) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Literal.class)) {
                Literal l = (Literal) node.as(Literal.class);
                if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDboolean)) {
                    return l.getBoolean();
                }
            }
        }
        return def;
    }


    /**
     * Return the boolean value for the statement, or false.
     *
     * @param r
     * @param p
     *
     * @return
     */
    public boolean getBoolean(Resource r, Property p) {
        return getBooleanOr(r, p, false);
    }

    /**
     * Return true if the statement has a boolean-typed literal value, or an untyped literal.
     *
     * @param r
     * @param p
     *
     * @return the boolean value of the literal object for the statement.
     */
    public boolean hasBoolean(Resource r, Property p) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Literal.class)) {
                Literal l = (Literal) node.as(Literal.class);
                if (null == l.getDatatype() || l.getDatatype().equals(XSDDatatype.XSDboolean)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Return the Date value for the statement, or the default value.
     *
     * @param r
     * @param p
     * @param def value to return if no Date is found
     *
     * @return Date value, or def
     */
    public Date getDateOr(Resource r, Property p, Date def) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Literal.class)) {
                Literal l = (Literal) node.as(Literal.class);
                if (l.getDatatype().equals(XSDDatatype.XSDdateTime)) {
                    XSDDateTime dt = (XSDDateTime) l.getValue();
                    Calendar revDate = dt.asCalendar();
                    return revDate.getTime();
                }
            }
        }
        return def;
    }

    /**
     * Return the Date value for the statement, or the current time.
     *
     * @param r
     * @param p
     *
     * @return Date value, or new Date()
     */
    public Date getDateOrNow(Resource r, Property p) {
        return getDateOr(r, p, new Date());
    }

    /**
     * Return the Date value for the statement if found, otherwise return null.
     *
     * @param r
     * @param p
     *
     * @return the Date value, or null.
     */
    public Date getDate(Resource r, Property p) {
        return getDateOr(r, p, null);
    }

    /**
     * Return true if a Date value exists for the statement.
     *
     * @param r
     * @param p
     *
     * @return
     */
    public boolean hasDate(Resource r, Property p) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Literal.class)) {
                Literal l = (Literal) node.as(Literal.class);
                if (l.getDatatype().equals(XSDDatatype.XSDdateTime)) {
                    return true;
                }
            }
        }
        return false;

    }

    /**
     * Return true if the statement has a Resource object
     *
     * @param r
     * @param p
     *
     * @return
     */
    public boolean hasResource(Resource r, Property p) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Resource.class)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Return true if the statement has a resource object and it is anonymous
     *
     * @param r
     * @param p
     *
     * @return
     */
    public boolean hasResourceAnon(Resource r, Property p) {
        Resource res = getResource(r, p);
        return res != null && res.isAnon();
    }

    /**
     * Return a Resource object of the statement, or null.
     *
     * @param r
     * @param p
     *
     * @return
     */
    public Resource getResource(Resource r, Property p) {
        return getResourceOr(r, p, null);
    }

    /**
     * Return a resource object of the statement, or the default resource.
     *
     * @param r
     * @param p
     * @param def Resource to return if no Resource is found
     *
     * @return
     */
    public Resource getResourceOr(Resource r, Property p, Resource def) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Resource.class)) {
                return (Resource) node.as(Resource.class);
            }
        }
        return def;

    }

    /**
     * Return the URI of a Resource object of the statement, or null.
     *
     * @param r
     * @param p
     *
     * @return
     */
    public String getResourceURI(Resource r, Property p) {
        return getResourceURIOr(r, p, null);
    }

    /**
     * Return the URI of a Resource object of the statement if it exists, or the default URI.
     *
     * @param r
     * @param p
     * @param def URI to return if no Resource exists or it is anonymous
     *
     * @return
     */
    public String getResourceURIOr(Resource r, Property p, String def) {
        if (r.hasProperty(p)) {
            RDFNode node = r.getProperty(p).getObject();
            if (node.canAs(Resource.class)) {

                Resource res = (Resource) node.as(Resource.class);
                if (!res.isAnon()) {
                    return res.getURI();
                }
            }
        }
        return def;

    }

    /**
     * Add a property to a resource with a typed DateTime literal as the object.
     *
     * @param r
     * @param p
     * @param d
     */
    public void addProperty(Resource r, Property p, Date d) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        c.setTime(d);

        r.addProperty(p, getModel().createTypedLiteral(c));
    }

    /**
     * Change or dd a property to a resource with a typed DateTime literal as the object.
     *
     * @param r
     * @param p
     * @param d
     */
    public void changeProperty(Resource r, Property p, Date d) {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
        c.setTime(d);
        if (r.hasProperty(p)) {
            r.getProperty(p).changeObject(getModel().createTypedLiteral(c));
        } else {
            r.addProperty(p, getModel().createTypedLiteral(c));
        }
    }

    /**
     * Changes the object resources for a set of statements, based on a map of old to new URIs.  Resource objects found
     * with their URI as a key in the map are replaced with the Resource for the URI value for that key.
     *
     * @param sel    selector to find statements to be changed
     * @param uriMap Map of String to String.
     */
    public static void remapObjectResources(Model model, Selector sel, Map uriMap) {
        new ModelHelper(model).remapObjectResources(sel, uriMap);
    }

    /**
     * Changes the object resources for a set of statements, based on a map of old to new URIs.  Resource objects found
     * with their URI as a key in the map are replaced with the Resource for the URI value for that key.
     *
     * @param pred find all statements of the given property
     * @param uriMap Map of String to String.
     */
    public static void remapObjectResources(Model model, Property pred, Map uriMap) {
        new ModelHelper(model).remapObjectResources(pred, uriMap);
    }

    /**
     * Changes the object resources for a set of statements, based on a map of old to new URIs.  Resource objects found
     * with their URI as a key in the map are replaced with the Resource for the URI value for that key.
     *
     * @param pred find all statements of the given property
     * @param uriMap Map of String to String.
     */
    public void remapObjectResources(Property pred, Map uriMap) {
        remapObjectResources(new SimpleSelector(null, pred, (RDFNode) null), uriMap);
    }
    /**
     * Changes the object resources for a set of statements, based on a map of old to new
     * URIs.  Resource objects found with their URI as a key in the map are replaced with
     * the Resource for the URI value for that key.
     * @param sel selector to find statements to be changed
     * @param uriMap Map of String to String.
     */
    public void remapObjectResources(Selector sel, Map uriMap){
        ArrayList rem = new ArrayList();
        ArrayList add = new ArrayList();
        for (StmtIterator sti = getModel().listStatements(sel); sti.hasNext();) {
            Statement stm = sti.nextStatement();
            RDFNode sobj = stm.getObject();
            if (sobj.canAs(Resource.class)) {
                Resource r = (Resource) sobj.as(Resource.class);
                if (uriMap.get(r.getURI()) != null) {
                    rem.add(stm);
                    add.add(ResourceFactory.createStatement(stm.getSubject(),
                                                            stm.getPredicate(),
                                                            getModel().getResource((String) uriMap.get(r.getURI()))));
                }
            }
        }
        getModel().remove(rem);
        getModel().add(add);
    }
}
