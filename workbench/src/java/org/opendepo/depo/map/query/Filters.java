/*
 * Copyright 2003-2008 ControlTier Software, Inc. (http://www.controltier.com)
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
* Filters.java
* 
* User: greg
* Created: Jun 2, 2008 1:54:04 PM
* $Id$
*/
package org.opendepo.depo.map.query;

import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.vocabulary.RDFS;
import com.hp.hpl.jena.vocabulary.RDF;

import java.util.*;

import org.opendepo.utils.rdql.QueryBuilder;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.ClsMapRef;


/**
 * Filters factory class provides creation of different kinds of filters.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class Filters {
    /**
     * Return a filter that selects a based on matching a property value.
     * @param prop property to match
     * @param value value to match
     * @param negate if true, negate the matching test
     * @param regex if true, use a regular expression match
     * @param ignorecase if true and regex is true, ignore case when matching
     * @return QueryFilter to use.
     */
    public static QueryFilter propertyValueFilter(String prop, String value, boolean negate, boolean regex, boolean ignorecase) {
        return new QueryFilterImpl(prop, value, regex, negate, ignorecase);
    }
    /**
     * Return a filter that selects a based on matching a property value.
     * @param prop property to match
     * @param value value to match
     * @param negate if true, negate the matching test
     * @param regex if true, use a regular expression match
     * @param ignorecase if true and regex is true, ignore case when matching
     * @return QueryFilter to use.
     */
    public static QueryFilter propertyValueFilter(Property prop, String value, boolean negate, boolean regex, boolean ignorecase) {
        return new QueryFilterImpl(prop.getURI(), value, regex, negate, ignorecase);
    }

    /**
     * Return a filter that constrains to a particular tag match (for either resource or referrer tags).
     *
     * @param type
     *
     * @return
     */
    public static QueryFilter tagFilter(final String value) {
        if (null == value) {
            throw new IllegalArgumentException("value cannot be null");
        }
        return new QueryFilter() {
            private String uniq;
            private String uniq2;
            public void applyWhereClause(QueryBuilder qb, String key) {
                uniq=qb.generateUniqueSelectVar();
                uniq2=qb.generateUniqueSelectVar();
                qb.where(key, uniq2, uniq);

            }

            public void applyAndClause(QueryBuilder qb, String key) {
                String escaped=value.replaceAll("/", "\\\\/");
                qb.and("( " + uniq2 + " eq <" + KM.resource_tag.getURI() + "> || " 
                       + uniq2+" eq <"+KM.referrer_tag.getURI()+"> ) && \n "
                       + "( " + uniq + " =~ /" + escaped + "/i ) "
                );
            }

            public String toString() {
                return "Filters.tagFilter{" +
                       "uniq='" + uniq + '\'' +
                       ", uniq2='" + uniq2 + '\'' +
                       ", value='" + value + '\'' +
                       '}';
            }
        };
    }


    /**
     * Return a filter that constrains to a particular type.
     * @param type
     * @return
     */
    public static QueryFilter rdfsClassFilter(final Resource type) {
        if (null == type) {
            throw new IllegalArgumentException("type cannot be null");
        }
        return new QueryFilter(){

            public void applyWhereClause(QueryBuilder qb, String key) {
                qb.where(key, RDF.type, "<" + type.getURI() + ">");
            }

            public void applyAndClause(QueryBuilder qb, String key) {

            }
            public String toString(){

                return "Filters.rdfsClassFilter{" +
                       "type='" + type + '\'' +
                       '}';
            }
        };
    }
    /**
     * Return a filter that constrains to a set of types.
     * @param types a Collection of Strings, Resources or ClsMapRefs.
     * @return
     */
    public static QueryFilter rdfsClassFilter(final Collection types) {
        if(null==types) {
            throw new IllegalArgumentException("types cannot be null");
        }
        if(types.size()<1){
            throw new IllegalArgumentException("types cannot be empty");
        }

        final ArrayList typelist = new ArrayList(types);
        return new QueryFilter() {
            String uniqkey;

            public void applyWhereClause(QueryBuilder qb, String key) {
                if(types.size()>1){
                    uniqkey = qb.generateUniqueSelectVar();
                    qb.where(key, RDF.type, uniqkey);
                }else {
                    Object o = types.iterator().next();
                    if(o instanceof String){
                        qb.where(key, RDF.type, "<" + o + ">");
                    }else if(o instanceof Resource){
                        qb.where(key, RDF.type, "<" + ((Resource)o).getURI() + ">");
                    }else if(o instanceof ClsMapRef){
                        qb.where(key, RDF.type, "<" + ((ClsMapRef)o).getMaprefUri() + ">");
                    }
                }
            }

            public void applyAndClause(QueryBuilder qb, String key) {
                if(types.size()>1){
                    StringBuffer sb = new StringBuffer();
                    for (Iterator iterator = typelist.iterator(); iterator.hasNext();) {
                        Object o = iterator.next();
                        if(sb.length()>0) {
                            sb.append(" || \n");
                        }
                        if(o instanceof String) {
                            sb.append(uniqkey + " eq <" + o + ">");
                        }else if(o instanceof Resource){
                            sb.append(uniqkey + " eq <" + ((Resource)o).getURI() + ">");
                        }else if(o instanceof ClsMapRef){
                            sb.append(uniqkey + " eq <" + ((ClsMapRef)o).getMaprefUri() + ">");
                        }
                    }
                    qb.and(sb.toString());
                }
            }

            public String toString() {

                return "Filters.rdfsClassFilter{" +
                       "types='" + types + '\'' +
                       '}';
            }
        };
    }
}
