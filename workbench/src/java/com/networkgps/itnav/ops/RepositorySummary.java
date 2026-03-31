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
// $Id: RepositorySummary.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.ops;


import org.opendepo.utils.Mapper;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;


/**
 * Retrive the summary information for the Repository view.
 * Gets the subclasses of Package for display as a Type tree, and retrieves the instance count for each type.
 *
 * @author Greg Schueler
 */

public class RepositorySummary extends Bean {
    public Object go() throws Exception {
        validProject();
        String project = getProject();
        //Don't update context
        final Collection subtypes = com.networkgps.itnav.classes.Access.getDirectSubclasses("Package", project);

        addToRequest("SUBTYPES", subtypes);

        Mapper classEntityMapper = new Mapper() {
            public Object map(Object a) {
                return ((com.networkgps.itnav.instances.Bean) a).getClassEntity();
            }
        };
        HashSet set = new HashSet(classEntityMapper.apply(subtypes));
        Map objectcounts = com.networkgps.itnav.instances.Access.countByType(project, set);
        addToRequest("INSTANCE_COUNT_BY_TYPE", objectcounts);
        return null;

    }

}

