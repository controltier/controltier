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
 * QueryConstants.java
 * 
 * User: greg
 * Created: Jun 14, 2005 2:45:51 PM
 * $Id: QueryConstants.java 7769 2008-02-07 00:50:23Z gschueler $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;

import java.util.HashMap;
import java.util.HashSet;


/**
 * QueryConstants has constants used for naming common RDF properties used in queries of various value-types.
 * Key values are "Xname", where X is a character representing the type of the value.  Properties can be
 * retrieved via {@link #datePropertyForName(String)}, etc, using a 'name' as parameter, or via
 * {@link #getDateProperty(String)}, etc., using a key as parameter.
 *
 * @todo might be better as properties file loaded dynamically
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7769 $
 */
public class QueryConstants {
    public static final String TEXT_LABEL = "Tlabel";
    public static final String TEXT_DESCRIPTION = "Tdescription";
    public static final String RES_TYPE = "Rtype";
    public static final String RES_ORDER = "Rorder";
    public static final String RES_RESOURCES = "Rresources";
    public static final String RES_DEPENDS = "Rdepends-on";
    public static final String REL_RESOURCES = "Eresources";
    public static final String REL_DEPENDS = "Edepends-on";
    public static final String REL_NODES = "Enodes";
    public static final String REL_DEPLOYMENTS = "Edeployments";
    public static final String REL_SERVICES = "Eservices";
    public static final String REL_MEDIATORS = "Emediators";
    public static final String REL_SETTINGS = "Esettings";
    public static final String REL_PACKAGES = "Epackages";
    public static final String REL_ASSEMBLIES = "Eassemblies";
    public static final String REL_STATISTICS = "Estatistics";
    public static final String RES_NODES = "Rnodes";
    public static final String RES_DEPLOYMENTS = "Rdeployments";
    public static final String RES_SERVICES = "Rservices";
    public static final String RES_MEDIATORS = "Rmediators";
    public static final String RES_SETTINGS = "Rsettings";
    public static final String RES_PACKAGES = "Rpackages";
    public static final String RES_ASSEMBLIES = "Rassemblies";
    public static final String RES_STATISTICS = "Rstatistics";
    public static final String TEXT_RESOURCE_TAG = "Tresource-tag";
    public static final String TEXT_REFERRER_TAG = "Treferrer-tag";
    public static final String TEXT_LAST_AUTHOR = "Tlast-author";
    public static final String TEXT_LAST_COMMENT = "Tlast-comment";
    public static final String TEXT_ORIGINAL_AUTHOR = "Toriginal-author";
    public static final String DATE_LAST_MODIFIED = "Dlast-modified";
    public static final String DATE_CREATION_DATE = "Dcreation-date";
    public static final String TEXT_PACKAGE_VERSION = "Tpackage-version";

    private static HashMap textParams = new HashMap();
    private static HashMap resParams = new HashMap();
    private static HashMap relParams = new HashMap();
    private static HashMap dateParams = new HashMap();
    private static HashSet relProperties = new HashSet();
    private static final String TEXT_PREFIX = "T";
    private static final String DATE_PREFIX = "D";
    private static final String RESOURCE_PREFIX = "R";
    private static final String RELATION_PREFIX = "E";

    static {
        //textual
        textParams.put(TEXT_LABEL, RDFS.label);
        textParams.put(TEXT_DESCRIPTION, RDFS.comment);
        textParams.put(TEXT_RESOURCE_TAG, KM.resource_tag);
        textParams.put(TEXT_REFERRER_TAG, KM.referrer_tag);
        textParams.put(TEXT_LAST_AUTHOR, KM.last_author);
        textParams.put(TEXT_LAST_COMMENT, KM.last_comment);
        textParams.put(TEXT_ORIGINAL_AUTHOR, KM.original_author);
        textParams.put(TEXT_PACKAGE_VERSION, Types.package_version);

        //date
        dateParams.put(DATE_LAST_MODIFIED, KM.last_modified);
        dateParams.put(DATE_CREATION_DATE, KM.creation_date);

        //resource
        resParams.put(RES_TYPE, RDF.type);
        resParams.put(RES_ORDER, Types.order);
        resParams.put(RES_RESOURCES, Types.resources);
        resParams.put(RES_DEPENDS, Types.depends_on);
        resParams.put(RES_NODES, Types.nodes);
        resParams.put(RES_DEPLOYMENTS, Types.deployments);
        resParams.put(RES_SERVICES, Types.services);
        resParams.put(RES_MEDIATORS, Types.mediators);
        resParams.put(RES_SETTINGS, Types.settings);
        resParams.put(RES_PACKAGES, Types.packages);
        resParams.put(RES_ASSEMBLIES, Types.assemblies);
        resParams.put(RES_STATISTICS, Types.statistics);

        //relations
        relParams.put(REL_RESOURCES, Types.resources);
        relParams.put(REL_DEPENDS, Types.depends_on);
        relParams.put(REL_NODES, Types.nodes);
        relParams.put(REL_DEPLOYMENTS, Types.deployments);
        relParams.put(REL_SERVICES, Types.services);
        relParams.put(REL_MEDIATORS, Types.mediators);
        relParams.put(REL_SETTINGS, Types.settings);
        relParams.put(REL_PACKAGES, Types.packages);
        relParams.put(REL_ASSEMBLIES, Types.assemblies);
        relParams.put(REL_STATISTICS, Types.statistics);
        relProperties.addAll(relParams.values());
    }
    /** get the RDF Property for the given key */
    public static Property getTextProperty(String key){
        return (Property) textParams.get(key);
    }

    /**
     * get the RDF Property for the given key
     */
    public static Property getDateProperty(String key){
        return (Property) dateParams.get(key);
    }

    /**
     * get the RDF Property for the given key
     */
    public static Property getResourceProperty(String key){
        return (Property) resParams.get(key);
    }

    /**
     * get the RDF Property for the given key
     */
    public static Property getRelationProperty(String key){
        return (Property) relParams.get(key);
    }

    /**
     * get the RDF Property for the given name
     */
    public static Property textPropertyForName(String name){
        return (Property) textParams.get(TEXT_PREFIX + name);
    }

    /**
     * get the RDF Property for the given name
     */
    public static Property datePropertyForName(String name) {
        return (Property) dateParams.get(DATE_PREFIX + name);
    }

    /**
     * get the RDF Property for the given name
     */
    public static Property resourcePropertyForName(String name) {
        return (Property) resParams.get(RESOURCE_PREFIX + name);
    }

    /**
     * get the RDF Property for the given name
     */
    public static Property relationPropertyForName(String name) {
        return (Property) relParams.get(RELATION_PREFIX + name);
    }
}
