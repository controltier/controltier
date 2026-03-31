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
// $Id: RegexClassPropertyValueQuery.java 8192 2008-06-03 18:12:49Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Property;
import org.apache.log4j.Logger;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.PropertyRef;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.Collection;


/**
 * Query the Map for any direct instances of specified class, using a regular expression to match the value.
 *
 * @author Alex Honor
 * @version $Version$
 */
public class RegexClassPropertyValueQuery extends ClassPropertyValueQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(RegexClassPropertyValueQuery.class.getName());

    private boolean ignorecase;

    /**
     * Create new query, with regular expression value and ignoring case.
     *
     * @param map      project map
     * @param model    project model
     * @param cls      ref to cls
     * @param property ref to property
     * @param regexp   regular expression value to query for
     */
    public RegexClassPropertyValueQuery(final ExtMap map,
                                        final Model model,
                                        final ClsMapRef cls,
                                        final PropertyRef property,
                                        final String regexp) {
        super(map, model, cls, property, regexp);
        this.ignorecase = true;
    }


    /**
     * Create new query, specifying ignorecase parameter
     *
     * @param map        project map
     * @param model      project model
     * @param cls        ref to cls
     * @param property   ref to property
     * @param regexp     regular expression value to query for
     * @param ignorecase if true, ignore case in query, otherwise do not.
     */
    public RegexClassPropertyValueQuery(final ExtMap map,
                                        final Model model,
                                        final ClsMapRef cls,
                                        final PropertyRef property,
                                        final String regexp,
                                        final boolean ignorecase) {
        super(map, model, cls, property, regexp);
        this.ignorecase = ignorecase;
    }


    /**
     * Create new query, looking for any instances of any of the types specifed by the clses parameter.
     *
     * @param map        project map
     * @param model      project model
     * @param clses      collection of {@link org.opendepo.depo.map.ClsMapRef} instances
     * @param property   ref to property
     * @param regexp     regular expression value to query for
     * @param ignorecase if true, ignore case in query, otherwise do not.
     */
    public RegexClassPropertyValueQuery(final ExtMap map,
                                        final Model model,
                                        final Collection clses,
                                        final Property property,
                                        final String regexp,
                                        final boolean ignorecase) {
        super(map, model, clses, property, regexp);
        this.ignorecase = ignorecase;
    }


    /**
     * Create new query
     *
     * @param map        project map
     * @param model      project model
     * @param cls        ref to cls
     * @param property   ref to property
     * @param regexp     regular expression value to query for
     * @param ignorecase if true, ignore case in query, otherwise do not.
     */
    public RegexClassPropertyValueQuery(final ExtMap map,
                                        final Model model,
                                        final ClsMapRef cls,
                                        final Property property,
                                        final String regexp,
                                        final boolean ignorecase) {
        super(map, model, cls, property, regexp);
        this.ignorecase = ignorecase;
    }

    protected void addPropertyValueClause(final QueryBuilder qb,
                                          final String name,
                                          final String propUri,
                                          final String value) {
        final String escaped = value.replaceAll("/", "\\\\/");
        qb.where("?instanceUri", propUri, "?literal").and("?literal =~ /" + escaped + (ignorecase ? "/i" : "/"));

    }
}

