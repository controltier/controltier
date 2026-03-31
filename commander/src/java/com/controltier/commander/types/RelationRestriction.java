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
 * RelationRestriction.java
 * 
 * User: greg
 * Created: Jun 14, 2005 1:34:58 PM
 * $Id: RelationRestriction.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.types;


import com.controltier.ctl.CtlException;

import java.util.*;


/**
 * RelationRestriction is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 7796 $
 */
public class RelationRestriction extends BaseRestriction {
    private ArrayList restrictions = new ArrayList();
    private boolean reverse;
    private String matchKey;

    public void add(RestrictionProducer prod) {
        getRestrictions().add(prod);
    }
    
    public ResourceRestriction createResourceRestriction() {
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

    public boolean isReverse() {
        return reverse;
    }

    public void setReverse(boolean reverse) {
        this.reverse = reverse;
    }

    public String getMatchKey() {
        return matchKey;
    }

    public void setMatchKey(String matchKey) {
        this.matchKey = matchKey;
    }

    public ArrayList getRestrictions() {
        return restrictions;
    }

    public void validate() throws CtlException {
        super.validate();
        if(restrictions.size()<1){
            throw new CtlException("RelationRestriction must have at least one internal restriction");
        }
        for (Iterator i = restrictions.iterator(); i.hasNext();) {
            CanValidate restriction = (CanValidate) i.next();
            restriction.validate();
        }
    }
}
