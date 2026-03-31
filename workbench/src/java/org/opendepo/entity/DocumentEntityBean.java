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
 * DocumentEntityBean.java
 *
 * Created on September 15, 2003, 4:57 PM
 * $Id: DocumentEntityBean.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.entity;

/**
 *
 * @author  greg
 */
public interface DocumentEntityBean extends DocumentEntity, ResourceEntityBean {
    public void setAbout(String about);
    public void setCreateDate(String createDate);
    public void setDirectionConstraint(String directionConstraint);
    public void setDocName(String docName);
    public void setDocType(String docType);
    public void setProximityConstraint(String proximityConstraint);
    public void setTargetClass(String targetClass);
    public void setTargetInstance(String targetInstance);
    
}
