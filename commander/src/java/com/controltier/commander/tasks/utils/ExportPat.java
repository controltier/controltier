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
 * ExportPat.java
 * 
 * User: greg
 * Created: Aug 9, 2005 3:55:25 PM
 * $Id: ExportPat.java 9657 2010-01-09 23:08:48Z ahonor $
 */
package com.controltier.commander.tasks.utils;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.EntityReference;
import com.networkgps.itnav.colony.wrap.ExportPatRequestImpl;
import com.networkgps.itnav.colony.Marshallable;

import java.util.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;

import com.controltier.ctl.CtlException;
import com.controltier.ctl.types.Context;
import org.apache.log4j.Logger;


/**
 * ExportPat task creates a pattern and downloads the archive.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9657 $
 * @ant.task name="export-pat"
 */
public class ExportPat extends CommanderTaskBase{
    private static Logger logger = Logger.getLogger(ExportPat.class);
    private static String ITNAV_PATH = "/patterns/CommanderCreate.do";
    private static String CONTENT_TYPE = "application/X-controltier-PAT";

    private String patternName;
    private String targetUri;
    private Context.Direction direction;
    private Context.Proximity proximity;
    private boolean includeModules;
    private boolean includeTransforms;
    private String description;
    private String businessGroup;
    private String technicalGroup;
    private String maintainer;
    private String maintainerAddress;
    private boolean automaticPublicObjects;
    private File outputFile;

    protected List entityRefs = new ArrayList();

    public EntityReference createEntityReference() {
        EntityReference er = new EntityReference();
        entityRefs.add(er);
        return er;
    }
    protected void validateAttributes() throws CtlException {
        super.validateAttributes();
        if(null==getTargetUri()){
            throw new CtlException("targetUri cannot be null");
        }
        if(null==getPatternName()){
            throw new CtlException("patternName must be specified");
        }
        if(null==getDirection() || "bidirectional".equals(getDirection().getValue()) ){
            throw new CtlException("direction attribute must be either internal or external");
        }
        if(null==getProximity() ){
            throw new CtlException("missing or invalid proximity (1-4)");
        }

        if(!isAutomaticPublicObjects() && entityRefs.size()==0){
            logger.warn(
                "automaticPublicObjects is not true, yet no entity references were included: pattern will have no public objects");
        }
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {
        ExportPatRequestImpl bean = new ExportPatRequestImpl();
        bean.setProject(getFrameworkProject());
        bean.setPatternName(getPatternName());
        bean.setPatternDesc(getDescription());
        bean.setPatternBizGroup(getBusinessGroup());
        bean.setPatternTechGroup(getTechnicalGroup());
        bean.setPatternMaintainer(getMaintainer());
        bean.setPatternMaintainerAddress(getMaintainerAddress());
        bean.setProximity(getProximity().intValue());
        bean.setDirection(getDirection().getValue());
        bean.setTargetUri(getTargetUri());
        ArrayList uris = new ArrayList();
        for (Iterator i = entityRefs.iterator(); i.hasNext();) {
            EntityReference reference = (EntityReference) i.next();
            uris.add(reference.getMaprefUri());
        }
        bean.setPublicObjectUris((String[]) uris.toArray(new String[0]));
        bean.setAutomaticPublicObjects(isAutomaticPublicObjects());
        bean.setIncludeModules(isIncludeModules());
        bean.setIncludeTransforms(isIncludeTransforms());
        bean.setIncludeTasks(false); //XXX: not yet an option on the WB side


        boolean success = false;
        try {
            HashMap params = new HashMap();
            params.put("project", getFrameworkProject());
            makeCommanderRequestForFile(ITNAV_PATH, params, bean, new FileOutputStream(outputFile), CONTENT_TYPE);
            success = true;
            setResponse(RESULT_SUCCESS_CODE);
        } catch (FileNotFoundException e) {
            throw new CtlException("Unable to write to given filepath: " + outputFile.getAbsolutePath(), e);
        } finally {
            if (!success & outputFile.exists()) {
                outputFile.delete();
            }
        }

    }

    public String getPatternName() {
        return patternName;
    }

    public void setPatternName(String patternName) {
        this.patternName = patternName;
    }

    public String getTargetUri() {
        return targetUri;
    }

    public void setTargetUri(String targetUri) {
        this.targetUri = targetUri;
    }

    public Context.Direction getDirection() {
        return direction;
    }

    public void setDirection(Context.Direction direction) {
        this.direction = direction;
    }

    public Context.Proximity getProximity() {
        return proximity;
    }

    public void setProximity(Context.Proximity proximity) {
        this.proximity = proximity;
    }

    public boolean isIncludeModules() {
        return includeModules;
    }

    public void setIncludeModules(boolean includeModules) {
        this.includeModules = includeModules;
    }

    public boolean isIncludeTransforms() {
        return includeTransforms;
    }

    public void setIncludeTransforms(boolean includeTransforms) {
        this.includeTransforms = includeTransforms;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBusinessGroup() {
        return businessGroup;
    }

    public void setBusinessGroup(String businessGroup) {
        this.businessGroup = businessGroup;
    }

    public String getTechnicalGroup() {
        return technicalGroup;
    }

    public void setTechnicalGroup(String technicalGroup) {
        this.technicalGroup = technicalGroup;
    }

    public String getMaintainer() {
        return maintainer;
    }

    public void setMaintainer(String maintainer) {
        this.maintainer = maintainer;
    }

    public String getMaintainerAddress() {
        return maintainerAddress;
    }

    public void setMaintainerAddress(String maintainerAddress) {
        this.maintainerAddress = maintainerAddress;
    }

    public boolean isAutomaticPublicObjects() {
        return automaticPublicObjects;
    }

    public void setAutomaticPublicObjects(boolean automaticPublicObjects) {
        this.automaticPublicObjects = automaticPublicObjects;
    }

    public File getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(File outputFile) {
        this.outputFile = outputFile;
    }
}
