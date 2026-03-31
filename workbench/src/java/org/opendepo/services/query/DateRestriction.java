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
 * DateRestriction.java
 * 
 * User: greg
 * Created: Jun 8, 2005 3:39:57 PM
 * $Id: DateRestriction.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.Property;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;


/**
 * DateRestriction defines a restriction of a property based on a date.  The property
 * must actually have a value that is a long integer equivalent to the milliseconds since the epoch.
 * The parameters are a java Date object representing the date, the RDF property, a direction to represent
 * the comparison (&lt; 0 is less-than, ==0 is equality, &gt; 0 is greater-than), and whether the
 * comparison is negated.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class DateRestriction implements Restriction{
    private Date date;
    private Property prop;
    private int direction;
    private boolean negated;
    private String key;

     DateRestriction(Date date, Property prop, int direction, boolean negated) {
        this.date = date;
        this.prop = prop;
        this.direction = direction;
        this.negated = negated;
    }

    public Collection apply(BuilderContext ctx) {

        ArrayList r = new ArrayList();

        String var = ctx.createVar();

        r.add(QueryBuilder.wherePart("?"+ctx.getEntityVarName(), prop, "?" + var));
        long time = date.getTime();
        r.add(QueryBuilder.andPart(
            (negated ? "!( " : "")
            + "?" + var + " "
            + (direction == 0 ? "==" : direction > 0 ? ">" : "<")
            + time
            + (negated ? " )" : "")
        ));



        return r;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
}
