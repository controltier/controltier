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
 * Util.java
 * 
 * User: greg
 * Created: Jun 14, 2005 2:22:41 PM
 * $Id: Util.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.tasks.query;


import com.controltier.commander.types.DateRestriction;
import com.controltier.commander.types.Query;
import com.controltier.commander.types.RelationRestriction;
import com.controltier.commander.types.ResourceRestriction;
import com.controltier.commander.types.RestrictionProducer;
import com.controltier.commander.types.TextRestriction;
import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.ModelFactory;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.ResourceFactory;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.controltier.ctl.CtlException;
import org.opendepo.depo.map.vocabulary.DepoQuery;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.query.QueryConstants;

import java.util.Collection;
import java.util.Iterator;


/**
 * Util class creates the RDF query model from an ant Query type.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public class Util {
    /** build a query model from the Query type. */
    public static Model makeModel(Query query){
        Model mod = ModelFactory.createDefaultModel();
        mod.setNsPrefix("q", DepoQuery.getURI());
        Resource r = mod.createResource(DepoQuery.Query);
        addRestrictions(r, mod,query.getRestrictions());
        return mod;
    }
    private static void addRestrictions(Resource r, Model mod, Collection restrictions){
        for (Iterator i = restrictions.iterator(); i.hasNext();) {
            Object o = i.next();
            if(o instanceof RestrictionProducer){
                o = ((RestrictionProducer) o).produceRestriction();
            }
            if (o instanceof TextRestriction){
                TextRestriction t = (TextRestriction) o;
                Property prop = null;
                if (null != t.getRdfProperty()) {
                    String rdfprop = t.getRdfProperty();
                    rdfprop = resolveUriWithPrefix(rdfprop);
                    prop = ResourceFactory.createProperty(rdfprop);
                } else {
                    prop = QueryConstants.textPropertyForName(t.getName());
                    if (null == prop) {
                        throw new CtlException("Restriction name was not valid: " + t.getName());
                    }
                }
                Resource tr = mod.createResource(DepoQuery.Restriction);
                tr.addProperty(DepoQuery.restriction_negate, t.isNegate());
                tr.addProperty(DepoQuery.restriction_property, ResourceFactory.createResource(prop.getURI()));
                tr.addProperty(DepoQuery.restriction_operator, t.isRegex() ? "~" : "=");
                tr.addProperty(DepoQuery.restriction_value, t.getValue());

                r.addProperty(DepoQuery.restriction, tr);
            }else if (o instanceof DateRestriction){

                DateRestriction t = (DateRestriction) o;
                Property prop=null;
                if (null != t.getRdfProperty()) {
                    String rdfprop = t.getRdfProperty();
                    rdfprop = resolveUriWithPrefix(rdfprop);
                    prop = ResourceFactory.createProperty(rdfprop);
                } else {
                    prop = QueryConstants.datePropertyForName(t.getName());
                    if (null == prop) {
                        throw new CtlException("Restriction name was not valid: " + t.getName());
                    }
                }
                Resource tr = mod.createResource(DepoQuery.Restriction);
                tr.addProperty(DepoQuery.restriction_negate, t.isNegate());
                tr.addProperty(DepoQuery.restriction_property, ResourceFactory.createResource(prop.getURI()));
                tr.addProperty(DepoQuery.restriction_operator, t.isLessthan() ? "<" : t.isGreaterthan() ? ">" : "=");
                tr.addProperty(DepoQuery.restriction_value, mod.createTypedLiteral(new Long(t.getDate().getTime())));

                r.addProperty(DepoQuery.restriction, tr);
            }else if(o instanceof ResourceRestriction){

                ResourceRestriction t = (ResourceRestriction) o;
                Property prop = null;
                String resourceuri = t.getResourceUri();
                if (null != t.getRdfProperty()) {
                    String rdfprop = t.getRdfProperty();
                    rdfprop = resolveUriWithPrefix(rdfprop);
                    prop = ResourceFactory.createProperty(rdfprop);

                } else {
                    prop = QueryConstants.resourcePropertyForName(t.getName());
                    if (null == prop) {
                        throw new CtlException("Restriction name was not valid: " + t.getName());
                    }
                }
                resourceuri = resolveUriWithPrefix(resourceuri);
                if ("Node".equals(resourceuri)) {
                    resourceuri = Types.Node.getURI();
                } else if ("Assembly".equals(resourceuri)) {
                    resourceuri = Types.Assembly.getURI();
                }else if("Package".equals(resourceuri)){
                    resourceuri = Types.Package.getURI();
                }else if("Deployment".equals(resourceuri)){
                    resourceuri = Types.Deployment.getURI();
                }else if("Resource".equals(resourceuri)){
                    resourceuri = Types.Resource.getURI();
                } else if ("Setting".equals(resourceuri)) {
                    resourceuri = Types.Setting.getURI();
                } else if ("Service".equals(resourceuri)) {
                    resourceuri = Types.Service.getURI();
                } else if ("Mediator".equals(resourceuri)) {
                    resourceuri = Types.Mediator.getURI();
                }
                Resource tr = mod.createResource(DepoQuery.Restriction);
                tr.addProperty(DepoQuery.restriction_negate, t.isNegate());
                tr.addProperty(DepoQuery.restriction_reverse, t.isReverse());
                tr.addProperty(DepoQuery.restriction_property, ResourceFactory.createResource(prop.getURI()));
                tr.addProperty(DepoQuery.restriction_operator, t.isReverse() ? "-" : "=");
                tr.addProperty(DepoQuery.restriction_value, ResourceFactory.createResource(resourceuri));

                r.addProperty(DepoQuery.restriction, tr);
            }else if (o instanceof RelationRestriction){

                RelationRestriction t = (RelationRestriction) o;
                Property prop = null;
                if (null != t.getRdfProperty()) {
                    String rdfprop = t.getRdfProperty();
                    rdfprop = resolveUriWithPrefix(rdfprop);
                    prop = ResourceFactory.createProperty(rdfprop);
                } else {
                    prop = QueryConstants.relationPropertyForName(t.getName());
                    if (null == prop) {
                        throw new CtlException("Restriction name was not valid: " + t.getName());
                    }
                }
                Resource tr = mod.createResource(DepoQuery.RelationRestriction);
                tr.addProperty(DepoQuery.restriction_reverse, t.isReverse());
                tr.addProperty(DepoQuery.restriction_property, ResourceFactory.createResource(prop.getURI()));
                tr.addProperty(DepoQuery.restriction_operator, t.isReverse() ? "-" : "=");
                if(null!=t.getMatchKey()){
                    tr.addProperty(RDFS.label, t.getMatchKey());
                }
                r.addProperty(DepoQuery.restriction, tr);
                addRestrictions(tr,mod,t.getRestrictions());
            }
        }
    }

    /**
     * Returns the full URI of a RDF Property using one of a set of prefixes:
     * either "rdf:", "rdfs:", "depo:", or "dsys:".
     * @param uri The prefixed URI, e.g. "rdf:type", or "depo:setting-value"
     * @return the full URI of the RDF property, or the original input if no matching prefix was found.
     */
    public static String resolveUriWithPrefix(String uri){
        if (uri.startsWith("rdf:") && uri.length() > 4) {
            uri = RDF.getURI() + uri.substring(4);
        } else if (uri.startsWith("rdfs:") && uri.length() > 5) {
            uri = RDFS.getURI() + uri.substring(5);
        } else if (uri.startsWith("depo:") && uri.length() > 5) {
            uri = Types.getURI() + uri.substring(5);
        } else if (uri.startsWith("dsys:") && uri.length() > 5) {
            uri = KM.getURI() + uri.substring(5);
        }
        return uri;
    }
}
