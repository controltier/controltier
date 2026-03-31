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
* QueryFilterImpl.java
* 
* User: greg
* Created: May 30, 2008 9:36:39 PM
* $Id$
*/
package org.opendepo.depo.map.query;

import org.opendepo.utils.rdql.QueryBuilder;


/**
 * QueryFilterImpl is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
class QueryFilterImpl implements QueryFilter {
    private String propertyURI;
    private String value;
    private boolean regex;
    private boolean negated;
    private String selectVar;
    private boolean ignorecase = false;
    public QueryFilterImpl(String propUri, String value, boolean regex, boolean negated, boolean ignorecase) {
        this.propertyURI = propUri;
        this.value = value;
        this.regex = regex;
        this.negated = negated;
        this.ignorecase = ignorecase;
    }

    public String getPropertyURI() {
        return propertyURI;
    }

    public String getValue() {
        return value;
    }

    public boolean isRegex() {
        return regex;
    }

    public boolean isNegated() {
        return negated;
    }

    public void applyWhereClause(QueryBuilder qb,String key) {
        selectVar = qb.generateUniqueSelectVar();
        qb.where(key, propertyURI, !isRegex() && !isNegated() ? value : selectVar);
    }

    public void applyAndClause(QueryBuilder qb, String key) {
        String op = "";
        String newvalue = this.value;
        if(!isRegex()) {
            newvalue = getQuoteEscapedValue();
            if (isNegated()) {
                op = "neq";
            } else {
                op = "eq";
            }
            newvalue = "\"" + newvalue + "\"";
        }else {
            newvalue = getRegexEscapedValue();
            if (isNegated()) {
                op = "!~";
            } else {
                op = "=~";
            }
            newvalue = "/" + newvalue + "/" + (isIgnorecase() ? "i" : "");

        }
        qb.and(selectVar + " " + op + " " + newvalue);
    }
    private String getRegexEscapedValue() {
        return value.replaceAll("/", "\\\\/");
    }
    private String getQuoteEscapedValue() {
        return value.replaceAll("\"", "\\\\\"");
    }

    public boolean isIgnorecase() {
        return ignorecase;
    }

    public void setIgnorecase(boolean ignorecase) {
        this.ignorecase = ignorecase;
    }

    public String toString() {
        return "QueryFilterImpl{" +
               "propertyURI='" + propertyURI + '\'' +
               ", value='" + value + '\'' +
               ", regex=" + regex +
               ", negated=" + negated +
               ", selectVar='" + selectVar + '\'' +
               ", ignorecase=" + ignorecase +
               '}';
    }
}
