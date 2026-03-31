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
// $Id: Store.java 9659 2010-01-09 23:24:18Z ahonor $
//
package com.networkgps.itnav.projects;

import org.apache.log4j.Logger;

import org.apache.regexp.RE;
import org.apache.regexp.RESyntaxException;

import java.util.ArrayList;


import org.apache.commons.scaffold.lang.ParameterException;
import org.apache.commons.scaffold.util.ProcessResultBase;
import org.apache.commons.scaffold.util.ProcessResult;
import org.apache.commons.scaffold.util.ResultList;
import org.apache.commons.scaffold.util.ResultListBase;
import org.apache.commons.scaffold.util.LabelValueBean;

import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.DepoConstants;
import org.opendepo.services.project.ProjectCreateListener;


/**
* Insert or update a ViewDoc 
*
* @author Alex Honor
*/
public class Store extends Bean implements ProjectCreateListener {

    // the log4j logging object
    static Logger logger = Logger.getLogger(Store.class.getName());
    public static String MESSAGES_BASE = "com.networkgps.itnav.project.Store";

    public String getProcessTitle() {
        return "Creating Project: "+getName();
    }

    public String getProcessDescription() {
        return "Creating Project, and importing initial Types: " + getName();
    }

    public boolean shouldForkProcess() {
        return true;
    }

    public boolean isProcessProgressable() {
        return true;
    }


    int step = 1;
    int lastStep = 5;


    public int getProcessProgress() {
        int tot = getStepTotal()-1;
        int s = getStep() - 1;
        if (s < 0) {
            s = 0;
        }
        if(s>tot){
            s=tot;
        }
        return (int) Math.floor(s * 100.D / (tot * 1.D));
    }



    private synchronized void setStep(int val) {
        step = val;
    }

    private synchronized int getStep() {
        return step;
    }

    /** return a message key for the icon path */
    public String getProcessMessagesIconKey() {
        return MESSAGES_BASE + ".icon." + getStep();
    }


    private int getStepTotal() {
        return  lastStep;
    }

    public String getProcessMessagesDescriptionKey() {
        return MESSAGES_BASE + getDescStepPath(getStep());
    }

    private String getDescStepPath(int step) {
        return ".description.step." + step;
    }


    /**
    *  Store project and build projects
    */
    public Object go() throws Exception {
        String name = getName();
        if ( null==name || "".equals(name) ) {
            throw new ParameterException("Project name not specified");
        }
        setAuthor(getContext().getUserName());

        String author = getAuthor();
        if ( null==author || author.equals("") ) {
            logger.debug(" getAuthor returned null or empty string");
            throw new ParameterException("Author not specified");
        }

        Access.createProject(this, this);
        getContext().updateContext(name);
        Bean docbean = Access.deserializeProjectDoc(name);

        Integer nAutoDocs = new Integer( Access.countAutoDocs(name) );
        LabelValueBean autodocCountBean = new LabelValueBean("Transforms",
							     nAutoDocs.toString());

        ArrayList resultList = new ArrayList();
        saveResult("autodocCount", autodocCountBean, resultList);

        // Reset the PROJECT list
        saveResult("PROJECT", Access.getFrameworkProjects(), resultList);
        
        ProcessResult result = new ProcessResultBase(docbean);
        result.setName("projectForm");
        result.setData( docbean );
        result.setScope("request");
        resultList.add( result );

       ProcessResult bldNumLvb =
	    new ProcessResultBase(new LabelValueBean("Build",
						      DepoConstants.DEPO_BUILDNUMBER));
        bldNumLvb.setName("BUILD_NUMBER");
        bldNumLvb.setScope("session");
	resultList.add(bldNumLvb);

	ProcessResult bldVerLvb =
	    new ProcessResultBase(new LabelValueBean("Version",
						     DepoConstants.DEPO_VERSION));
	bldVerLvb.setName("BUILD_VERSION");
	bldVerLvb.setScope("session");
	resultList.add(bldVerLvb);
        
        ProcessResult results = new ProcessResultBase(resultList);
        results.setAggregate(true);

        return results;
    }

    private void saveResult(String name, java.util.List items, java.util.List list) {
        ProcessResult result = new ProcessResultBase(items);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.APPLICATION);
        list.add(result);
    }

    private void saveResult(String name, LabelValueBean bean, java.util.List list) {
        ProcessResult result = new ProcessResultBase(bean);
        result.setName(name);
        result.setScope(org.apache.commons.scaffold.lang.Tokens.REQUEST);
        list.add(result);
    }

    long startTime=0;
    long stepTime=0;
    public void beginProjectCreation(String name) {
        logger.warn("Begin: project creation: " + name);
        setStep(1);
        startTime = System.currentTimeMillis();
        stepTime = startTime;
    }

    public void finishProjectCreation(String name) {
        logger.warn("Done: project creation: " + name);
        setStep(5);
        stepTime = System.currentTimeMillis();
        logger.info("Total project creation time: "+(stepTime-startTime)+"ms");
    }


    public void beginModelCreation(String name) {
        logger.warn("Begin: project model initialization: " + name);
        setStep(1);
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
        setStep(2);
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
        setStep(3);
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
        setStep(4);
        stageStart = System.currentTimeMillis();
    }

    public void finishModuleRestaging() {
        logger.warn("Done: stage all modules: " + getName());
        setStep(5);
        long markTime =System.currentTimeMillis();
        logger.info("Module restaging time: " + (markTime - stageStart) + "ms");
    }

    public void failProjectCreation(String name, Throwable err) {
        logger.error("Error: failed to create project: " + name + ": " + err.getMessage(), err);
    }
}

