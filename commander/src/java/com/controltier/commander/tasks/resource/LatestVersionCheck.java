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
 * LatestVersionCheck.java
 * 
 * User: greg
 * Created: Nov 12, 2004 3:01:15 PM
 * $Id: LatestVersionCheck.java 9681 2010-01-12 20:44:40Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.tasks.TaskBase;
import com.controltier.ctl.CtlException;
import com.controltier.ctl.Constants;
import com.controltier.commander.types.EntityReference;
import com.controltier.commander.types.VersionEntityReference;
import com.controltier.commander.CommanderConstants;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.wrap.RevisionQueryImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.networkgps.itnav.colony.wrap.IRevisionQueryResult;
import com.networkgps.itnav.colony.wrap.RevisionQueryResultImpl;
import com.networkgps.itnav.colony.Marshallable;

import java.util.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import org.apache.log4j.Category;
import org.apache.tools.ant.Project;
import org.opendepo.utils.Mapper;
import com.controltier.ctl.CtlException;


/**
 * LatestVersionCheck queries for the latest version numbers of the included entities, and also returns a boolean
 * declaring whether the included revision numbers were the latest for those entities.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9681 $
 * @ant.task name="latest-version-check"
 */
public class LatestVersionCheck extends CommanderTaskBase{


    static final Category logger = Category.getInstance(LatestVersionCheck.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/VersionQuery";

    private List entityReferences = new ArrayList();
    private String revisionsProperty;

    public VersionEntityReference createEntity() throws CtlException{
        VersionEntityReference entityReference = new VersionEntityReference();
        entityReference.setRevision(-1);
        entityReferences.add(entityReference);
        return entityReference;
    }

    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if (null == entityReferences || entityReferences.size() < 1) {
            throw new CtlException("At least one entity reference is required");
        }else{
            for (Iterator i = entityReferences.iterator(); i.hasNext();) {
                VersionEntityReference reference = (VersionEntityReference) i.next();
                reference.validAttributes();
            }
        }

    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        validateAttributes();
        RevisionQueryImpl query = new RevisionQueryImpl();
        query.setProject(getFrameworkProject());
        String[] uris = new String[entityReferences.size()];
        Integer[] revs = new Integer[entityReferences.size()];
        for(int i=0;i<entityReferences.size();i++){
            VersionEntityReference ref = (VersionEntityReference) entityReferences.get(i);
            uris[i] = ref.getMaprefUri();
            revs[i] = new Integer(ref.getRevision());
        }
        query.setComparisonNumberList(Arrays.asList(revs));
        query.setMaprefUriList(Arrays.asList(uris));

        Marshallable result = this.makeCommanderRequest(ITNAV_ACTION_PATH, null, query);
        logger.info(getResponseMessage());
        if (result != null) {
            if (result instanceof IRevisionQueryResult) {
                final IRevisionQueryResult queryRes = (IRevisionQueryResult) result;
                setResponse(queryRes.isQueryLatest() ? RESULT_SUCCESS_CODE : RESULT_FAILURE_CODE);
                logger.debug("revision uris is: " + queryRes.getMaprefUriList());
                logger.debug("revision vals is: " + queryRes.getRevisionList());
                if(null!=getRevisionsProperty()){
                    final StringBuffer sb = new StringBuffer();
                    for (int i=0;i<queryRes.getMaprefUriList().size();i++) {
                        String key = (String) queryRes.getMaprefUriList().get(i);
                        Object val = queryRes.getRevisionList().get(i);
                        if (0 != i) {
                            sb.append(",");
                        }
                        sb.append(val).append(":").append(key);

                    }
                    getProject().setProperty(getRevisionsProperty(), sb.toString());
                }


            } else {
                throw new CtlException("Unexpected result type received from server: "
                                          + result.getClass());
            }
        } else {
            logger.debug("Failed querying revisions: " + getResponseMessage());
            setResponse(RESULT_FAILURE_CODE);
        }

    }


    public String getRevisionsProperty() {
        return revisionsProperty;
    }

    public void setRevisionsProperty(String revisionsProperty) {
        this.revisionsProperty = revisionsProperty;
    }
}
