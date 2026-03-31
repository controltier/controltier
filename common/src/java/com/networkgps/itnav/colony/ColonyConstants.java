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
 * ColonyConstants.java
 *
 * Created on January 5, 2004, 10:46 AM
 * $Id: ColonyConstants.java 7769 2008-02-07 00:50:23Z gschueler $
 */

package com.networkgps.itnav.colony;

/**
 * @author greg
 */
public class ColonyConstants {
    
    public static final String COLONY_REPLY="COLONY_REPLY";
    public static final String COLONY_REPLY_BEAN="COLONY_REPLY_BEAN";
    public static final String COLONY_REPLY_STATUS="COLONY_REPLY_STATUS";
    public static final String COLONY_REPLY_MESSAGE="COLONY_REPLY_MESSAGE";
    public static final String COLONY_REQ_BEAN="COLONY_REQ_BEAN";
    
    public static final String COLONY_STATUS_HEADER="X-NGPS-Colony-Response-Status";
    public static final String COLONY_MSG_HEADER="X-NGPS-Colony-Response-Message";
    public static final String COLONY_BEAN_HEADER="X-NGPS-Colony-Response-Bean-Present";
    public static final String COLONY_REQ_HEADER="X-NGPS-Colony-Request";
    
    public static final String COLONY_RESPONSE_FORWARD="colonyResponse";
    public static final String COLONY_RESPONSE_FORWARD_BYPASS = "colonyResponseForwardBypass";

}
