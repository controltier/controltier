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
* ColonyCreate.java
* 
* User: greg
* Created: Aug 2, 2007 3:41:55 PM
* $Id$
*/
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;
import org.apache.commons.scaffold.lang.ParameterException;
import org.opendepo.services.project.ProjectCreateListener;


/**
 * ColonyCreate process bean creates a project via ant based colony request.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class ColonyCreate extends Bean implements ProjectCreateListener {
    static Logger logger = Logger.getLogger(Store.class.getName());

    public Object go() throws Exception {
        String name = getName();
        if (null == name || "".equals(name)) {
            throw new ParameterException("Project name not specified");
        }
        setAuthor(getContext().getUserName());

        String author = getAuthor();
        if (null == author || author.equals("")) {
            logger.debug(" getAuthor returned null or empty string");
            throw new ParameterException("Author not specified");
        }

        Access.createProject(this,this);
        addColonyResponse(Boolean.TRUE, "Successfully created project: " + name);
        return null;
    }

    long startTime = 0;
    long stepTime = 0;

    public void beginProjectCreation(String name) {
        logger.warn("Begin: project creation: " + name);
        startTime = System.currentTimeMillis();
        stepTime = startTime;
    }

    public void finishProjectCreation(String name) {
        logger.warn("Done: project creation: " + name);
        stepTime = System.currentTimeMillis();
        logger.info("Total project creation time: " + (stepTime - startTime) + "ms");
    }


    public void beginModelCreation(String name) {
        logger.warn("Begin: project model initialization: " + name);
        stepTime = System.currentTimeMillis();
    }

    public void finishModelCreation(String name) {
        logger.warn("Done: project model initialization: " + name);
        long prevTime = stepTime;
        stepTime = System.currentTimeMillis();
        logger.info("model creation time: " + (stepTime - prevTime) + "ms");
    }

    public void beginSeedExtraction() {
        logger.warn("Begin: extract seed archive: " + getName());
        stepTime = System.currentTimeMillis();
    }

    public void finishSeedExtraction() {
        logger.warn("Done: extract seed archive: " + getName());
        long prevTime = stepTime;
        stepTime = System.currentTimeMillis();
        logger.info("Seed extraction time: " + (stepTime - prevTime) + "ms");
    }

    public void beginSeedInstallation() {
        logger.warn("Begin: install seed archive: " + getName());
        stepTime = System.currentTimeMillis();
    }

    public void finishSeedInstallation() {
        logger.warn("Done: install seed archive: " + getName());
    }

    long stageStart;

    public void beginModuleRestaging() {
        long prevTime = stepTime;
        stepTime = System.currentTimeMillis();
        logger.info("Seed installation time: " + (stepTime - prevTime) + "ms");
        logger.warn("Begin: stage all modules: " + getName());
        stageStart = System.currentTimeMillis();
    }

    public void finishModuleRestaging() {
        logger.warn("Done: stage all modules: " + getName());
        long markTime = System.currentTimeMillis();
        logger.info("Module restaging time: " + (markTime - stageStart) + "ms");
    }

    public void failProjectCreation(String name, Throwable err) {
        logger.error("Error: failed to create project: " + name + ": " + err.getMessage(), err);
    }
}
