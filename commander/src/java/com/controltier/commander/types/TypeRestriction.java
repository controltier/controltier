/*
 * ResourceTypeRestriction.java
 * 
 * User: greg
 * Created: Jan 20, 2006 7:53:11 PM
 * $Id: TypeRestriction.java 9668 2010-01-10 17:19:12Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;


/**
 * TypeRestriction is RestrictionProducer.  The produced Restriction restricts the rdf:type of the target entity to have
 * either a name equal to the "typeName" attribute, an order equal to the "orderName" attribute, or the exact type given
 * by the "typeUri" attribute. The "regex" attribute applies if the "typeName" attribute is specified.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9668 $
 * @ant.type name="typerestriction"
 */
public class TypeRestriction implements RestrictionProducer, CanValidate {
    private String typeName;
    private String typeUri;
    private String orderName;
    private boolean regex = false;

    public void validate() throws CtlException {
        if ((null == getTypeName() || "".equals(getTypeName().trim()))
            && (null == getTypeUri() || "".equals(getTypeUri().trim()))
            && (null == getOrderName() || "".equals(getOrderName().trim()))
            ) {

            throw new CtlException("TypeRestriction requires typeName or typeUri or orderName");
        }
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public Restriction produceRestriction() {
        if (null != getOrderName()) {
            ResourceRestriction rr = new ResourceRestriction();
            rr.setName("order");
            rr.setResourceUri("depo:" + getOrderName());
            return rr;
        } else if (null != getTypeUri()) {
            ResourceRestriction rr = new ResourceRestriction();
            rr.setResourceUri(getTypeUri());
            rr.setReverse(false);
            rr.setRdfProperty("rdf:type");
            return rr;
        } else if (null != getTypeName()) {
            RelationRestriction rr = new RelationRestriction();
            rr.setRdfProperty("rdf:type");
            rr.setReverse(false);
            ResourceRestriction trr = rr.createResourceRestriction();
            trr.setRdfProperty("rdf:type");
            trr.setResourceUri("rdfs:Class");
            trr.setReverse(false);
            TextRestriction tr = rr.createTextRestriction();
            tr.setName("label");
            tr.setValue(getTypeName());
            tr.setRegex(isRegex());
            return rr;
        } else {
            throw new CtlException("TypeRestriction requires typeName or typeUri or orderName");
        }
    }

    public String getTypeUri() {
        return typeUri;
    }

    public void setTypeUri(String typeUri) {
        this.typeUri = typeUri;
    }

    public String getOrderName() {
        return orderName;
    }

    public void setOrderName(String orderName) {
        this.orderName = orderName;
    }

    public boolean isRegex() {
        return regex;
    }

    public void setRegex(boolean regex) {
        this.regex = regex;
    }
}
