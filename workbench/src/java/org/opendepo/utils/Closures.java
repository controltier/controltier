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
 * Closures.java
 * 
 * User: greg
 * Created: Jul 19, 2005 5:38:04 PM
 * $Id: Closures.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.utils;


import com.hp.hpl.jena.rdf.model.*;
import com.hp.hpl.jena.vocabulary.RDF;

import java.util.*;

import org.opendepo.services.metadata.Workbench;


/**
 * <p>
 * Closures provides a way to traverse part of an RDF graph and retrieve a certain set of statements according
 * to some restrictions.  The default mechanism is to start at a certain Resource, and include all of its direct
 * statements (depth 1).  If the depth is &gt; 1, then it will branch out and include the statements for each Resource
 * that was the object of a statement for the original resource.  Higher depth will continue in that manner.
 * </p>
 * <p>
 * Additionally, the following of resources can be restricted to only certain properties, by using a Profile.
 * Profiles can be created by the {@link #profile()} factory method.  A profile can contain Properties, which define the
 * properties that should be traversed, and they can contain sub-profiles, which not only define a property to traverse,
 * but a further profile that will be used on the lower-level Resource.  <br>
 * If a call to {@link #resourceClosure(com.hp.hpl.jena.rdf.model.Resource, int, org.opendepo.utils.Closures.Profile) resourceClosure(...)}  or
 * {@link #statementClosure(com.hp.hpl.jena.rdf.model.Resource, int, org.opendepo.utils.Closures.Profile) statementClosure(...)} contains
 * a non-null Profile, then any statements which match properties/subprofiles of that profile are traversed, even if the
 * depth value for the method call would imply otherwise.
 * </p>
 * <p>
 * Example: to retrieve all statements for a Resource 'res', and then all statements about resources referenced by either
 * the 'prop1' or 'prop2' properties, and further, any level-2 statements from the 'prop2' resources.
 *</p>
 * <pre><code>
 *

     Collection col = Closures.statementClosure(res, 1,
        Closures.profile()
            .addProperty(prop1, 1)
            .addProperty(prop2, 2));
 * </code></pre>
 * <p>
 * Note: when not using profiles, all rdf:type statements are implicitly not traversed.  To do so would require
 * using a profile which allows it.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class Closures {
    private static final Mapper statement2resourceMapper = new Mapper(){
        public Object map(Object a) {
            Statement stm = (Statement) a;
            if(stm.getObject().canAs(Resource.class)){
                return stm.getObject().as(Resource.class);
            }
            return null;
        }
    };


    public static final class Profile{
        HashMap properties = new HashMap();
        HashMap subprofiles = new HashMap();

        public Profile addProperty(Property prop) {
            return addProperty(prop, 1);
        }
        public Profile addProperty(Property prop, int depth){
            properties.put(prop,new Integer(depth));
            return this;
        }
        public Profile addProfile(Property prop, Profile prof){
            subprofiles.put(prop, prof);
            return this;
        }
        private int depth(Property prop){
            if(!properties.containsKey(prop)){
                return -1;
            }
            return ((Integer) properties.get(prop)).intValue();
        }
        private boolean hasProperty(Property prop){
            return properties.keySet().contains(prop) || subprofiles.keySet().contains(prop);
        }
        private boolean hasSubprofile(Property prop){
            return subprofiles.keySet().contains(prop);
        }
        private Profile subprofile(Property prop){
            if(null!=subprofiles.get(prop)){
                return (Profile) subprofiles.get(prop);
            }else{
                return null;
            }
        }
        private Profile(){

        }
    }

    public static Profile profile(){
        return new Profile();
    }
    /**
     * Returns the collection of Statements that make up the closure of all Resources of the given Resource, up to a
     * certain depth. <br> A depth of 1 will include only those statements of the root Resource. A depth of 2 will also
     * include all the statements of any Resources that are the objects of the root Resource's statements.  (This
     * excludes RDF.type statements.)
     *
     * @param res   The Resource to start with
     * @param depth how far to traverse
     *
     * @return Collection of Jena Resources
     */
    public static Collection resourceClosure(Resource res, int depth, Profile profile) {
        List list = new ArrayList();
        closure(res, depth, list, statement2resourceMapper,profile);
        return list;
    }

    public static Collection resourceClosure(Resource res, int depth) {
        return resourceClosure(res, depth, null);
    }

    /**
     * Returns the collection of Statements that make up the closure of all Resources of the given Resource, up to a
     * certain depth. <br> A depth of 1 will include only those statements of the root Resource. A depth of 2 will also
     * include all the statements of any Resources that are the objects of the root Resource's statements.  (This
     * excludes RDF.type statements.)
     *
     * @param res   The Resource to start with
     * @param depth how far to traverse
     *
     * @return Collection of Jena Statements
     */
    public static Collection statementClosure(Resource res, int depth, Profile profile) {
        List list = new ArrayList();
        closure(res, depth, list, null,profile);
        return list;
    }

    public static Collection statementClosure(Resource res, int depth) {
        return statementClosure(res, depth, null);
    }

    private static void closure(Resource res, int depth, List list, Mapper mapper, Profile profile) {

        StmtIterator stm3 = res.getModel().listStatements(Workbench.safeSelector(res, null, (RDFNode) null));
        while (stm3.hasNext()) {
            Statement stm3m = stm3.nextStatement();
            Property property = stm3m.getPredicate();
            list.add(mapper == null ? stm3m : mapper.map(stm3m));
            if (null != profile) {
                if (!profile.hasProperty(property)) {
                    continue;
                }
            } else if (RDF.type.equals(stm3m.getPredicate())) {
                continue;
            }
            RDFNode node = stm3m.getObject();
            //skip rdf:type statements when following the closure
            if (null != profile && (profile.hasSubprofile(property) || profile.hasProperty(property)) || depth > 1) {
                if (node.canAs(Resource.class)) {
                    closure((Resource) node.as(Resource.class),
                            profile != null && profile.hasProperty(property) ? profile.depth(property) : depth - 1,
                            list,
                            mapper,
                            profile == null ? null : profile.subprofile(property));
                }
            }
        }

    }
}
