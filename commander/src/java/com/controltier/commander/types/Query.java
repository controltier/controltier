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
 * Query.java
 * 
 * User: greg
 * Created: Jun 14, 2005 1:34:05 PM
 * $Id: Query.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;
import org.apache.tools.ant.ProjectComponent;

import java.util.ArrayList;
import java.util.Iterator;


/**
 * Query type is a container for a set of query restrictions.  It can also (instead) be used with a simple
 * textual query language using the "queryString" attribute.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public class Query extends ProjectComponent implements CanValidate{
    private ArrayList restrictions = new ArrayList();
    private String queryString;

    public void add(RestrictionProducer prod){
        getRestrictions().add(prod);
    }

    public ResourceRestriction createResourceRestriction(){
        ResourceRestriction rr = new ResourceRestriction();
        getRestrictions().add(rr);
        return rr;
    }

    public TextRestriction createTextRestriction() {
        TextRestriction rr = new TextRestriction();
        getRestrictions().add(rr);
        return rr;
    }

    public RelationRestriction createRelationRestriction() {
        RelationRestriction rr = new RelationRestriction();
        getRestrictions().add(rr);
        return rr;
    }

    public DateRestriction createDateRestriction() {
        DateRestriction rr = new DateRestriction();
        getRestrictions().add(rr);
        return rr;
    }

    public ArrayList getRestrictions() {
        return restrictions;
    }
    public void validate() throws CtlException{
        if( null==queryString &&restrictions.size() <1){
            throw new CtlException("Query requires at least one restriction, or the queryString attribute");
        }
        int tCount=0;
        if(null!=queryString){
            tCount++;
        }
        if(restrictions.size()>0){
            tCount++;
        }
        if(tCount>1){
            throw new CtlException(
                "Query accepts only one of: embedded restriction elements, or queryString attribute");
        }
        for (Iterator i = restrictions.iterator(); i.hasNext();) {
            CanValidate restriction = (CanValidate) i.next();
            restriction.validate();
        }
    }


    public String getQueryString() {
        return queryString;
    }

    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }
}
