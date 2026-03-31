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

package com.controltier.commander.tasks.resource;

import com.controltier.commander.ExtensionLookup;
import com.controltier.commander.tasks.CommanderTaskBase;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.RevisionQueryImpl;
import com.networkgps.itnav.colony.wrap.RevisionQueryResultImpl;
import com.controltier.ctl.common.Framework;
import org.apache.log4j.Category;
import org.apache.tools.ant.Project;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;


/**
 * ControlTier Software Inc.
 * User: alexh
 * Date: Aug 16, 2005
 * Time: 9:35:11 AM
 */
public class CheckLatestVersions {
    static Category logger = Category.getInstance(CheckLatestVersions.class.getName());

    private final List uris;
    private final List revs;
    private final Map typerevs;
    private final String projectName;
    private final Project project;

    private CheckLatestVersions(final List uris, final List revs, final Map typerevs, final String projectName, final Project project) {
        this.uris = uris;
        this.revs = revs;
        this.typerevs = typerevs;
        this.project = project;
        this.projectName = projectName;
    }

    public static boolean isLatest(final List uris, final List revs,
                                   final Map typerevs, final String projectName, final Project project) {
        return new CheckLatestVersions(uris, revs, typerevs, projectName, project).isQueryLatest();
    }

    private boolean isQueryLatest() {
        final RevisionQueryImpl rq = new RevisionQueryImpl();
        rq.setComparisonNumberList(revs);
        rq.setMaprefUriList(uris);
        rq.setProject(projectName);
        ArrayList typenames = new ArrayList(typerevs.keySet());
        ArrayList trevnums = new ArrayList();
        for (Iterator i = typenames.iterator(); i.hasNext();) {
            String type = (String) i.next();
            Object num = (Object) typerevs.get(type);
            trevnums.add(num);
        }
        rq.setTypeNames(typenames);
        rq.setTypeComparisonNumberList(trevnums);
        

        String serverUrl = ExtensionLookup.lookupServerUrl(Framework.getInstanceOrCreate(project));
        logger.debug("checkLatestVersions.  Project: " + projectName + ", serverUrl: " + serverUrl
                + ".  Uris: " + uris + ", revs: " + revs);
        Marshallable result = CommanderTaskBase.makeCommanderRequest(serverUrl, LatestVersionCheck.ITNAV_ACTION_PATH, null,
                rq,project);
        if (result != null && result instanceof RevisionQueryResultImpl) {
            RevisionQueryResultImpl rqresult = (RevisionQueryResultImpl) result;
            if (rqresult.isQueryLatest()) {
                //server says that all referenced uris are up to date, so no need to update properties
                return true;
            }
        }
        return false;
    }
}
