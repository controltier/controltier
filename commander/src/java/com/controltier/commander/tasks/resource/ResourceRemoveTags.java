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
 * $Id: ResourceRemoveTags.java 9681 2010-01-12 20:44:40Z ahonor $
 *
 */
package com.controltier.commander.tasks.resource;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.Assembly;
import com.controltier.commander.types.Deployment;
import com.controltier.commander.types.Node;
import com.controltier.commander.types.Pkg;
import com.controltier.commander.types.Resource;
import com.controltier.commander.types.Setting;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import org.apache.log4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;


/**
 * Removes resource or referrer tags to an instance.  The 'resourceTag' and 'referrerTag' attributes
 * declare a single tag.  The 'resourceTags' and 'referrerTags' attributes contain comma-separated lists
 * of tags.
 *
 * @ant.task name="resource-removetags"
 */
public class ResourceRemoveTags extends CommanderTaskBase {

    static Logger logger = Logger.getLogger(ResourceRemoveTags.class.getName());

    public static final String ITNAV_ACTION_PATH = "/instances/ColonyRemoveTags.do";

    private Resource resource = null;
    private HashSet tags = null;
    private HashSet referrerTags = null;

    public void setReferrertags(String tags) {
        String[] list = tags.split("\\s*,\\s*");
        if (null != list && list.length > 0) {
            for (int i = 0; i < list.length; i++) {
                String tag = list[i];
                if (!"".equals(tag.trim())) {
                    setReferrertag(tag);
                }
            }
        }
    }

    public void setTags(String tags) {
        String[] list = tags.split("\\s*,\\s*");
        if (null != list && list.length > 0) {
            for (int i = 0; i < list.length; i++) {
                String tag = list[i];
                if (!"".equals(tag.trim())) {
                    setTag(tag);
                }
            }
        }
    }

    public void setReferrertag(String tag) {
        if (null == referrerTags) {
            referrerTags = new HashSet();
        }
        referrerTags.add(tag);
    }

    public void setTag(String tag) {
        if (null == tags) {
            tags = new HashSet();
        }
        tags.add(tag);
    }

    public Resource createSetting() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Setting();
        return this.resource;
    }

    public Resource createNode() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource resource");
            throw new CtlException("only one object allowed");
        }
        this.resource = new Node();
        return this.resource;
    }

    public Resource createPackage() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Pkg();
        return this.resource;
    }

    public Resource createAssembly() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Assembly();
        return this.resource;
    }

    public Resource createDeployment() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Deployment();
        return this.resource;
    }


    public Resource createResource() throws CtlException {
        if (null != this.resource) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        this.resource = new Resource();
        return this.resource;
    }

    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == this.resource) {
            throw new CtlException("No object supplied.");
        }
        super.validateAttributes();
        if ((null == resource.getMaprefUri() || "".equals(resource.getMaprefUri().trim()))
            && ((null == resource.getName() || "".equals(resource.getName().trim()))
            || (null == resource.getType() || "".equals(resource.getType().trim())))) {
            throw new CtlException("The resource requires a maprefUri or a name and type.");
        }
        if ((null == this.tags || 0 == this.tags.size()) && (null == this.referrerTags || 0 == this.referrerTags
            .size())) {
            throw new CtlException("tags attribute required");
        }
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        this.validateAttributes();

        this.resource.setFrameworkProject(getFrameworkProject());
        this.resource.setAuthor(getAuthor());
        this.resource.setComment(getComment());

        ResourceEntImpl rei = this.resource.populateEnt();
        ArrayList resTaglist = null;
        if (null != tags && tags.size() > 0) {
            resTaglist = new ArrayList(tags);
        }

        if (null != referrerTags && referrerTags.size() > 0) {
            rei.setSelectedReferrerTags(new ArrayList(referrerTags));
        }else{
            rei.setSelectedReferrerTags(new ArrayList());
        }


        if (null != resTaglist) {
            rei.setSelectedResourceTags(resTaglist);
        }

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, rei);
        if (result != null) {
            if (result instanceof Wrapper) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {

                    if (wrap.booleanValue()) {
                        logger.debug("ResponseMessage: " + getResponseMessage());
                        setResponse(RESULT_SUCCESS_CODE);
                    } else {
                        logger.info("Failed to remove tags from resource.");
                        setResponse(RESULT_FAILURE_CODE);
                    }
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                                          + result.getClass());
            }
        } else {
            logger.debug("Failed to remove tags from resource: " + this.resource.getMaprefUri());
            setResponse(RESULT_FAILURE_CODE);
        }
    }


}
