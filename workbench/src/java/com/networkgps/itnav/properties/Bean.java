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
// $Id: Bean.java 5688 2006-01-14 20:00:28Z connary_scott $
//
package com.networkgps.itnav.properties;

import java.util.Collection;
import java.util.HashMap;
import java.util.Vector;

import org.apache.commons.scaffold.text.ConvertUtils;
import org.apache.commons.scaffold.util.ProcessBeanBase;
import org.apache.commons.scaffold.util.LabelValueBean;
import org.apache.commons.scaffold.lang.Tokens;

import com.networkgps.itnav.instances.PropertyEntity;

/**
* Base class for property queries.
* @author Alex Honor
* @version $Revision: 5688 $ $Date: 2006-01-14 21:00:28 +0100 (Sat, 14 Jan 2006) $
*/
public class Bean extends com.networkgps.itnav.instances.Bean {

    private PropertyEntity resourceEntity = new PropertyEntity(null);
    public PropertyEntity getPropertyEntity() {return resourceEntity;}
    public void setPropertyEntity(PropertyEntity re) {this.resourceEntity = re;}

}
