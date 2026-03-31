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
 * SingletonAllowedClsesQuery.java
 * 
 * User: greg
 * Created: Jun 4, 2004 4:37:54 PM
 * $Id: SingletonAllowedClsesQuery.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Property;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.PropertyRef;
import org.opendepo.depo.map.vocabulary.KM;


/**
 * SingletonAllowedClsesQuery extends AllowedClsesQuery to search for singletonAllowedClasses.
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class SingletonAllowedClsesQuery extends AllowedClsesQuery {
    public SingletonAllowedClsesQuery(ExtMap map, Model model, PropertyRef prop, ClsMapRef cls) {
        super(map, model, prop, cls);
    }

    public Property getOverriddenConstraintPredicate() {
        return KM.singletonAllowedClasses;
    }
}
