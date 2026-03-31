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
 * ResourceTypePredicate.java
 * 
 * User: greg
 * Created: Aug 19, 2004 1:54:45 PM
 * $Id: ResourcePropertyPredicate.java 7989 2008-03-26 23:30:52Z gschueler $
 */
package org.opendepo.services.tasks.utils;


import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.ResourceFactory;
import org.apache.commons.collections.Predicate;
import org.apache.log4j.Logger;


/**
 * ResourcePropertyPredicate checks that a certain property of the input resource points to a certain other resource
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7989 $
 */
public class ResourcePropertyPredicate implements Predicate {
    public static Logger logger = Logger.getLogger(ResourcePropertyPredicate.class);
    private Resource value;
    private Property prop;


    /**
     * @param res  resource to compare with the property value of the evaluated resource
     * @param prop property of the evaluated resource to check
     */
    public ResourcePropertyPredicate(Property prop, Resource res) {
        this.value = res;
        this.prop = prop;
    }

    /**
     * @param URI  URI of the resource to compare with the property value of the evaluated resource
     * @param prop property of the evaluated resource to check
     */
    public ResourcePropertyPredicate(Property prop, String URI) {
        this(prop, ResourceFactory.createResource(URI));
    }

    public boolean evaluate(Object input) {
        Resource res = (Resource) input;
        if (res.hasProperty(prop) && res.getProperty(prop).getObject().canAs(Resource.class)) {
            Resource val = (Resource) res.getProperty(prop).getObject().as(Resource.class);
            boolean eq = value.equals(val);
            logger.debug("evaluate input:" + val + ", equals to: " + value + " ? " + eq);
            return eq;
        } else {
            return false;
        }
    }

}
