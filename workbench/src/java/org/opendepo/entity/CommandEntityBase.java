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
 * CommandEntityBeanBase.java
 *
 * Created on September 15, 2003, 4:53 PM
 * $Id: CommandEntityBase.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;

/**
 * @author greg
 */
abstract class CommandEntityBase extends ResourceEntityBase implements CommandEntity {
    
    /** Creates a new instance of CommandEntityBeanBase */
    public CommandEntityBase() {
        super();
        setResourceOrder( "Command" );
    }
    
    /** Creates a new instance of CommandEntityBeanBase */
    public CommandEntityBase(String maprefUri) {
        super(maprefUri);
        setResourceOrder( "Command" );
    }
    
    /** Creates a new instance of CommandEntityBeanBase */
    public CommandEntityBase(String maprefUri, String project) {
        super(maprefUri, project);
        setResourceOrder( "Command" );
    }
    
    String controller;
    public String getController() {
        return this.controller;
    }
    public void setController(String controller) {
        this.controller=controller;
    }
    
    Collection controllerDefaults;
    public java.util.Collection getControllerDefaultsCollection() {
        return this.controllerDefaults;
    }
    public void setControllerDefaultsCollection(java.util.Collection controllerDefaults) {
        this.controllerDefaults=controllerDefaults;
    }
    
    String executionString;
    public String getExecutionString() {
        return this.executionString;
    }
    public void setExecutionString(String executionString) {
        this.executionString=executionString;
    }
    
    Collection executionStringDefaults;
    public java.util.Collection getExecutionStringDefaultsCollection() {
        return executionStringDefaults;
    }
    public void setExecutionStringDefaultsCollection(java.util.Collection executionStringDefaults) {
        this.executionStringDefaults=executionStringDefaults;
    }
    
    String orderName;
    public String getOrderName() {
        return this.orderName;
    }
    public void setOrderName(String orderName) {
        this.orderName=orderName;
    }
    
    
    
    
    
}
