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
 * ResRestriction.java
 * 
 * User: greg
 * Created: Jun 8, 2005 12:01:03 PM
 * $Id: ResRestriction.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.rdf.model.Resource;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;


/**
 * ResRestriction  is a restriction with a Resource value.  Its parameters
 * are the RDF Property, the Resource value, and whether the statement exists or not (negation),
 * and whether it is forward or backward (reversed).
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class ResRestriction implements Restriction {
    private Property prop;
    private Resource value;
    private String key;
    boolean negated;
    boolean reversed;


    ResRestriction(Property prop, Resource value, boolean negated, boolean reversed) {
        this.prop = prop;
        this.value = value;
        this.negated = negated;
        this.reversed = reversed;
    }


    public void setKey(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    public Collection apply(BuilderContext ctx) {
        ArrayList r = new ArrayList();



        //if it is negated, use a variable, and include addtional AND clause
        if (negated) {
            String var = ctx.createVar();

            //XXX - negation will only evaluate correctly if some 'prop' statement exists
            //TODO - fix the semantics here

            if(reversed){
                r.add(QueryBuilder.wherePart("?" + var, prop, "?" + ctx.getEntityVarName()));
            }else{
                r.add(QueryBuilder.wherePart("?" + ctx.getEntityVarName(), prop, "?" + var));
            }


            String uri = value.getURI();

            r.add(QueryBuilder.andPart("!( ?" + var + " eq <" + uri + "> )"));


        } else if(reversed){
            r.add(QueryBuilder.wherePart(value, prop, "?" + ctx.getEntityVarName()));
        }else{
            r.add(QueryBuilder.wherePart("?" + ctx.getEntityVarName(), prop, value));
        }

        return r;
    }

}