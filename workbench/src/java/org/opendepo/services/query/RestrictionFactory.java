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
 * RestrictionFactory.java
 * 
 * User: greg
 * Created: Jun 9, 2005 6:51:20 PM
 * $Id: RestrictionFactory.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.rdf.model.Resource;

import java.util.*;


/**
 * RestrictionFactory is a factory class to create various Restriction instances.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public class RestrictionFactory {

    public static DateRestriction createDateRestriction(Date date, Property prop, int direction, boolean negated) {
        return new DateRestriction(date, prop, direction, negated);
    }


    /**
     * Create a TextRestriction.
     */
    public static TextRestriction createTextRestriction(boolean matching, boolean negated, Property prop, String value) {
        return new TextRestriction(prop, value, matching, negated);
    }

    /**
     * Create a TextRestriction. Restricts property to be equal to the value.
     */
    public static TextRestriction textEquals(Property prop, String value) {
        return new TextRestriction(prop, value, false, false);
    }

    /**
     * Create a TextRestriction. Restricts property to be not equal to the value.
     */
    public static TextRestriction textNotEquals(Property prop, String value) {
        return new TextRestriction(prop, value, false, true);
    }

    /**
     * Create a TextRestriction. Restricts property to match the regular expression.
     */
    public static TextRestriction textMatches(Property prop, String regex) {
        return new TextRestriction(prop, regex, true, false);
    }

    /**
     * Create a TextRestriction. Restricts property to not match the regular expression
     */
    public static TextRestriction textNotMatches(Property prop, String regex) {
        return new TextRestriction(prop, regex, true, true);
    }


    /**
     * Create a ResRestriction.
     */
    public static ResRestriction createResourceRestriction(Property prop, Resource value, boolean negated, boolean reversed) {
        return new ResRestriction(prop, value, negated, reversed);
    }

    /**
     * Create a ResRestriction. Restricts property to be equal to the value.
     */
    public static ResRestriction resEquals(Property prop, Resource value) {
        return new ResRestriction(prop, value, false, false);
    }

    /**
     * Create a ResRestriction.  Restricts property to be not equal to the value.
     */
    public static ResRestriction resNotEquals(Property prop, Resource value) {
        return new ResRestriction(prop, value, true, false);
    }

    /**
     * Create a ResRestriction.  Restricts property to be equal to the value, and for the target to be the Object of the statement.
     */
    public static ResRestriction resObject(Property prop, Resource value) {
        return new ResRestriction(prop, value, false, true);
    }

    /**
     * Create a ResRestriction. Restricts property to be not equal to the value, and for the target to be the Object of the statement.
     */
    public static ResRestriction resNotObject(Property prop, Resource value) {
        return new ResRestriction(prop, value, true, true);
    }


    /**
     * Create a RelationshipRestriction
     * @param prop the Jena RDF property
     * @param reversed whether the property is reversed
     * @param restrictions collection of further Restrictions to apply to the related entity
     * @return
     */
    public static RelationshipRestriction createRelationshipRestriction(Property prop, boolean reversed, Collection restrictions) {
        RelationshipRestriction r = new RelationshipRestriction(prop, reversed);
        r.setRestrictions(restrictions);
        return r;
    }
}
