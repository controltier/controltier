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
 * EntityResultInterpreter.java
 * 
 * User: greg
 * Created: Aug 25, 2004 3:38:27 PM
 * $Id: EntityResultInterpreter.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.RDFNode;
import com.hp.hpl.jena.rdql.QueryResults;
import com.hp.hpl.jena.rdql.ResultBinding;
import com.hp.hpl.jena.rdql.Value;
import org.opendepo.utils.rdql.ResultInterpreter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;


/**
 * EntityResultInterpreter returns EntityInstance objects using the "key" string as the result binding to use for the
 * result instance refs.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
class EntityResultInterpreter implements ResultInterpreter {
    private DefaultObjMapStrategy strategy;
    private String key;

    public EntityResultInterpreter(DefaultObjMapStrategy strat, String key) {
        strategy = strat;
        this.key = key;
    }

    public Collection interpretResults(QueryResults result) {
        HashSet seen = new HashSet();
        ArrayList list = new ArrayList();
        while (result.hasNext()) {
            ResultBinding rb = (ResultBinding) result.next();
            RDFNode val = (RDFNode) rb.get(key);
            if (null == val) {
                throw new NullPointerException("expected result value is missing");
            }
            if (val.canAs(Resource.class)) {
                Resource res = (Resource) val.as(Resource.class);
                String uri = res.getURI();
                if (seen.contains(uri)) {
                    continue;
                }
                list.add(new EntityInstance(strategy.getKnowledgeMap(), uri, strategy.rdfslabel(res)));
                seen.add(uri);
            }

        }
        return list;
    }
}
