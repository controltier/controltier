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
 * SettingGet.java
 *
 * User: greg
 * Created: Jan 4, 2005 11:12:58 AM
 * $Id: SettingGet.java 7796 2008-02-12 22:15:33Z ahonor $
 */
package com.controltier.commander.tasks.resource;


import com.controltier.commander.tasks.CommanderTaskBase;
import com.controltier.ctl.CtlException;
import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.networkgps.itnav.colony.wrap.IDeploymentEnt;
import com.networkgps.itnav.colony.Marshallable;


import org.apache.log4j.Category;


/**
 * DeploymentGet task gets the entity definition for a deployment object.  Attributes maprefUri, and id required.
 *
 * @author Alex Honor <a href="mailto:alex@controltier.com">alex@controltier.com</a>
 * @version $Revision: 7796 $
 * @ant.task name="deployment-get"
 */
public class DeploymentGet  extends CommanderTaskBase {

    static Category logger = Category.getInstance(NodeGet.class.getName());

    public static final String ITNAV_ACTION_PATH = "/instances/View.do";

    private String maprefUri;
    private String id;

    protected void validateAttributes() throws CtlException {
        if(null==getMaprefUri()){
            throw new CtlException("maprefUri required");
        }
        if(null==getFrameworkProject()){
            throw new CtlException("project required");
        }
        if(null==getId()){
            throw new CtlException("id required");
        }
        super.validateAttributes();
    }

    // The method executing the task, implemented in concrete class
    public void executeTask() throws CtlException {

        ResourceEntImpl res = new ResourceEntImpl();
        res.setMaprefUri(getMaprefUri());
        res.setFrameworkProject(getFrameworkProject());

        Marshallable bean = this.makeCommanderRequest(ITNAV_ACTION_PATH, null, res);
        if (null != bean && bean instanceof IDeploymentEnt) {
            IDeploymentEnt entity = (IDeploymentEnt) bean;
            getProject().addReference(getId(), entity);
        } else {
            logger.warn("Request failed or response was invalid:" + getResponseMessage());
        }
    }

    public String getMaprefUri() {
        return maprefUri;
    }

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
