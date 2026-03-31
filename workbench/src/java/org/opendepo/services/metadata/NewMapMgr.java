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
// $Id: NewMapMgr.java 7989 2008-03-26 23:30:52Z gschueler $
//

package org.opendepo.services.metadata;


import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;


/**
 * NewMapMgr replaces MapMgr and provides methods for retrieving and creating Projects in the workbench, in the form of
 * ExtMap instances.
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 7989 $
 * @since JDK1.3
 */
public class NewMapMgr {

    static Logger logger = Logger.getLogger(NewMapMgr.class.getName());


    private static NewMapMgr _instance;


    /**
     * No arg constructor
     */
    public NewMapMgr() {

    }


    /**
     * Get a KnowledgeMap object
     *
     * @param project name for knowledge base
     *
     * @return knowledgemap
     */
    public ExtMap getProject(String project, final String author, final String comment)
            throws DepoException {
        return getProject(project, new DeltaContext() {
            public String getAuthor() { return author;}

            public String getComment() { return comment;}
        });
    }

    /**
     * Get a KnowledgeMap object
     *
     * @param project name for knowledge base
     *
     * @return knowledgemap
     */
    public ExtMap getProject(String project, DeltaContext context) throws DepoException {
        return Workbench.getProject(project, context);
    }

    /**
     * Get a KnowledgeMap object
     *
     * @param project name for knowledge base
     *
     * @return knowledgemap
     */
    public ExtMap getProject(String project)
            throws DepoException {
        return getProject(project, new DeltaContext() {
            public String getAuthor() { return "NONE";}

            public String getComment() { return "NONE";}
        });
    }

    /**
     * @param blah
     * @param name
     *
     * @return
     *
     * @throws DepoException
     * @deprecated {@link #getProject(String)} or other getProject method should be used.
     */
    public ExtMap getKnowledgeMap(String blah, String name) throws DepoException {
        return getProject(name);
    }


    /**
     * Return a list of project names
     *
     * @return list of names
     */
    public String[] getProjects() throws DepoException {
        // call the storage manager and ask what child collections are under maps
        return Workbench.getProjectNames();
    }


}
