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
// $Id: MaprefUri.java 9673 2010-01-10 18:09:08Z ahonor $
//
package com.networkgps.itnav.instances;

import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Colony action bean for determining existance of an instance.
 *
 * @author alex
 */

public class MaprefUri extends Bean {

    // the log4j logging object
    static Logger logger = Logger.getLogger(MaprefUri.class.getName());

    public Object go() throws Exception {

        final String resourceName = getResourceName();
        final String resourceType = getResourceType();
        final String project = getFrameworkProject();

        if (null == project)
            throw new ParameterException("project param not set");

        final List resultAggregation = new ArrayList();

        if (null != resourceName && null != resourceType) {
            logger.info("looking up mapref uri for : " + this);
            if (Access.existsInstance(resourceName, resourceType, project)) {
                final String mapref = Access.getMaprefUri(resourceName, resourceType, project);
                final ResourceEntImpl rei = new ResourceEntImpl();
                rei.setName(resourceName);
                rei.setType(resourceType);
                rei.setMaprefUri(mapref);
                addColonyResponse(rei, null, resultAggregation);

            } else {
                addColonyErrorResponse("no object exists by that name and type: " +
                        "type: "+resourceType+", name: "+resourceName, resultAggregation);
            }
        } else {
            throw new ParameterException("improper param combination used."
                    + ", resourceName:" + resourceName
                    + ", resourceType:" + resourceType);
        }

        final ProcessResult results = new ProcessResultBase(resultAggregation);
        results.setAggregate(true);
        return results;

    }

    public String toString() {
        return "MaprefUri{" +
                "resourceName='" + getResourceName() + "'" +
                ", resourceType='" + getResourceType() + "'" +
                ", project='" + getFrameworkProject() + "'" +
                "}";
    }


}

