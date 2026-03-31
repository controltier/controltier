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
 * ClassEntityBean.java
 *
 * Created on September 15, 2003, 4:03 PM
 * $Id: ClassEntityBean.java 9673 2010-01-10 18:09:08Z ahonor $
 */

package org.opendepo.entity;

import java.util.Collection;
import java.util.HashMap;

/**
 * Mutable bean interface for ClassEntity
 * @author  greg
 */
public interface ClassEntityBean extends ClassEntity, ResourceEntityBean {
    public void setAbstract(boolean isAbstract);
    public void setUniqueInstanceNames(boolean isUnique);
    public void setDirectSubclasses(Collection subclasses);
    public void setResourceSupertype(String superclass);
    public void setPropertiesMap(HashMap propertiesMap);
    public void setPropertiesUris(String[] propertiesUris);
    public void setRole(String role);
}
