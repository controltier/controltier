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
 * $Id: ResourceRemove.java 9681 2010-01-12 20:44:40Z ahonor $
 *
 */
package com.controltier.commander.tasks.resource;

import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.commander.types.EntityReference;
import com.networkgps.itnav.colony.Marshallable;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.Wrapper;
import com.controltier.ctl.CtlException;
import org.apache.log4j.Category;

/**
 * Remove an object from the map.
 *
 * @ant.task name="resource-remove"
 */
public class ResourceRemove extends CommanderTaskBase {

    static Category logger = Category.getInstance(ResourceRemove.class.getName());

    public static final String ITNAV_ACTION_PATH = "/do/instances/ColonyRemove";

    private EntityReference entityReference;

    public EntityReference createEntityReference() throws CtlException {
        if (null != entityReference) {
            logger.error("only one resource allowed");
            throw new CtlException("only one resource allowed");
        }
        entityReference = new EntityReference();
        return entityReference;
    }


    /**
     * validate the attributes of this task
     */
    protected void validateAttributes() throws CtlException {
        if (null == entityReference) {
            throw new CtlException("No resource supplied.");
        }
        super.validateAttributes();
        entityReference.validAttributes();
    }

    /**
     * let Ant process this task
     */
    public void executeTask() throws CtlException {
        validateAttributes();

        ResourceEntImpl rei = new ResourceEntImpl();
        rei.setFrameworkProject(getFrameworkProject());
        rei.setMaprefUri(entityReference.getMaprefUri());
        rei.setAuthor(getAuthor());
        rei.setComment(getComment());

        Marshallable result = makeCommanderRequest(ITNAV_ACTION_PATH, null, rei);
        if (result != null) {
            if (result instanceof Wrapper) {
                Wrapper wrap = (Wrapper) result;
                if (wrap.booleanType()) {
                    logger.debug("wrap.booleanValue(): " + wrap.booleanValue());
                    if (!wrap.booleanValue()) {
                        logger.error("Failed removing resource: " + entityReference.getMaprefUri());
                        throw new CtlException("Failed removing resource. Error: "
                                + getResponseMessage());
                    }
                }
            } else {
                throw new CtlException("Unexpected result type received from server: "
                        + result.getClass());
            }
        } else {
            throw new CtlException("Server response was empty");
        }
        setResponse(RESULT_SUCCESS_CODE);
        logger.info("Successfully removed resource from model: "
                + entityReference.getMaprefUri());
    }
}
