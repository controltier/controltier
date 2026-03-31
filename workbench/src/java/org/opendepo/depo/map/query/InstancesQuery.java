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

//
// $Id: InstancesQuery.java 7989 2008-03-26 23:30:52Z gschueler $
//
package org.opendepo.depo.map.query;


import com.hp.hpl.jena.rdf.model.Model;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.ClsRef;
import org.opendepo.depo.map.ExtMap;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;


/**
 * Query the Map for any instances of specified class and its subclasses
 *
 * @author Chuck Scott
 * @version %I%, %G%
 */

public class InstancesQuery extends DefaultRdfQuery implements RdfQuery {
    static Logger logger = Logger.getLogger(InstancesQuery.class.getName());

    // Class object we'll use to use as point of reference for query
    private ClsMapRef rootCls = null;

    private List instances = null;


    // Constructor
    public InstancesQuery(ExtMap map, Model model, ClsMapRef rootCls) {
        super(map, model);
        this.rootCls = rootCls;
        this.instances = Collections.synchronizedList(new ArrayList());
    }


    public Collection exec() throws DepoException {
        Collection subclasses = getMap().getSubclasses(this.rootCls);
        logger.debug("Looking for instances " + subclasses.size()
                     + " subclasses");
        ArrayList subcls = new ArrayList(subclasses);
        subcls.add(rootCls);
        for (Iterator iter = subcls.iterator(); iter.hasNext();) {
            ClsRef subCls = (ClsRef) iter.next();
            List subInstances = new ArrayList(getMap().getDirectInstances(subCls));
            logger.debug("Subclass, " + subCls.getName() + " has "
                         + subInstances.size() + " instances.");
            this.instances.addAll(subInstances);
        }
        //        return new InstancesSortFilter(this.instances).getResults();
        logger.debug("found " + this.instances.size() + " matching instances.");
        return this.instances;
    }
}
