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
 * RelationshipRestriction.java
 * 
 * User: greg
 * Created: Jun 3, 2005 5:20:20 PM
 * $Id: RelationshipRestriction.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.Property;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;


/**
 * RelationshipRestriction is a restriction which introduces a new variable to the query for another entity, and
 * applies further restrictions on that entity.
 * Parameters are the RDF property relating to the new entity resource, and whether the relationship is reversed.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class RelationshipRestriction implements Restriction {
    private Property prop;
    private Collection restrictions;
    boolean reversed;
    private String key;


    RelationshipRestriction(Property prop, boolean reversed) {
        this.prop = prop;
        this.reversed = reversed;
    }
    public String getKey() {
        return key;
    }

    public Collection apply(BuilderContext ctx) {
        ArrayList list = new ArrayList();

        String var = ctx.getQueryEntityParam(this);


        list.add(reversed
                 ? QueryBuilder.wherePart("?" + var, prop, "?" + ctx.getEntityVarName())
                 : QueryBuilder.wherePart("?" + ctx.getEntityVarName(), prop, "?" + var));

        if(null!=restrictions && restrictions.size()>0){
            //apply sub restrictions to the new entity context
            BuilderContext subctx = ctx.getEntitySubContext(this);
            for (Iterator i = restrictions.iterator(); i.hasNext();) {
                Restriction r = (Restriction) i.next();
                list.addAll(r.apply(subctx));
            }
        }
        return list;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Collection getRestrictions() {
        return restrictions;
    }

    public void setRestrictions(Collection restrictions) {
        this.restrictions = restrictions;
    }
}
