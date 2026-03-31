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
// $Id: DocumentEntity.java 5688 2006-01-14 20:00:28Z connary_scott $
//
package org.opendepo.entity;

/**
 * DocumentEntity
 * @author Alex Honor
 * @version $Revision: 5688 $ $Date: 2006-01-14 21:00:28 +0100 (Sat, 14 Jan 2006) $
 */
public interface DocumentEntity extends ResourceEntity {
    
    public String getCreateDate() ;
    public String getDocName();
    public String getDocType() ;
    public String getProximityConstraint() ;
    public String getDirectionConstraint();
    public String getAbout();
    public String getTargetClass() ;
    public String getTargetInstance();
    
    
    
    
}

