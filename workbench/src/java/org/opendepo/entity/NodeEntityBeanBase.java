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
 * NodeEntityBeanBase.java
 * 
 * User: greg
 * Created: Feb 27, 2004 10:36:56 AM
 * $Id: NodeEntityBeanBase.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.entity;

/**
 * NodeEntityBeanBase is ...
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public class NodeEntityBeanBase extends NodeEntityBase implements NodeEntityBean {

    /**
     * Create a NodeEntityBeanBase
     */
    public NodeEntityBeanBase() {
        super();
    }

    /**
     * Create a NodeEntityBeanBase
     *
     * @param maprefUri URI of the entity
     */
    public NodeEntityBeanBase(String maprefUri) {
        super(maprefUri);
    }

    /**
     * Create a NodeEntityBeanBase
     *
     * @param maprefUri URI of the entity
     * @param project   name of the project
     */
    public NodeEntityBeanBase(String maprefUri, String project) {
        super(maprefUri, project);
    }
}
