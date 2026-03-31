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
// $Id: Doc.java 9673 2010-01-10 18:09:08Z ahonor $
//
package org.opendepo.services.context;


import org.opendepo.depo.DepoException;


/**
* Interface definition for view-based documents
 *
 * @author        Alex Honor
 * @version       %I%, %G%
 */

public interface Doc {

    String getName();
    void setName(String name);

    String getDescription();
    void setDescription(String desc);

    String getCreateTime();
    void setCreateTime(String time);

    String getAuthor();
    void setAuthor(String author);

    String getFrameworkProject();
    void setFrameworkProject(String project);

    String getResourceId();
    void setResourceId(String id);

    String getMaprefUri();
    void setMaprefUri(String uri);

    String getResourceName();
    void setResourceName(String name);

    String getResourceType();
    void setResourceType(String clsName);

    String getResourceOrder();
    void setResourceOrder(String clsName);
}
