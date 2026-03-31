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
 * TextRestriction.java
 * 
 * User: greg
 * Created: Jun 3, 2005 5:20:07 PM
 * $Id: TextRestriction.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.query;


import com.hp.hpl.jena.rdf.model.Property;
import org.opendepo.utils.rdql.QueryBuilder;

import java.util.ArrayList;
import java.util.Collection;


/**
 * TextRestriction implements Restriction, and provides a basic literal-oriented restriction for a single property
 * of an entity.
 * TextRestrictions can be for equality to a value, or can be for regular expression matching of a value.  They can
 * also be negated.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class TextRestriction implements Restriction {
    private Property prop;
    private String value;
    private String key;
    boolean regex;
    boolean negated;


    TextRestriction(Property prop, String value, boolean regex, boolean negated) {
        this.prop = prop;
        this.value = value;
        this.regex = regex;
        this.negated = negated;
    }

    public void setKey(String key){
        this.key=key;
    }
    public String getKey() {
        return key;
    }


    public Collection apply(BuilderContext ctx) {
        ArrayList r = new ArrayList();

        //if the restriction is a regular expression, or a negation,
        //it requires use of an extra variable with an additional AND query part.
        if(regex||negated){
            String var = ctx.createVar();

            r.add(QueryBuilder.wherePart("?" + ctx.getEntityVarName(), prop, "?" + var));

            String valEscaped = value.replaceAll("/", "\\\\/");
            String valQuoted = value.replaceAll("'", "\\'");

            r.add(QueryBuilder.andPart((negated ? "!( " : "")
                                       + "?" + var + " "
                                       + (regex
                                          ? "=~ "
                                            + " /" + valEscaped + "/"
                                          : "eq"
                                            + " '" + valQuoted + "'"
                                          )
                                       + (negated ? " )" : "")));


        }else{
            //basic equality can be in a simple WHERE value
            r.add(QueryBuilder.wherePart("?" + ctx.getEntityVarName(), prop, value));
        }

        return r;
    }

}
