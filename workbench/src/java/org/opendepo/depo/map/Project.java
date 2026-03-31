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
 * Project.java
 *
 * Created on February 2, 2004, 2:23 PM
 * $Id: Project.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;
import java.util.Date;
/**
 * Interface for describing a Project as defined in the workbench.
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface Project {
    /** return name of the project
     * @return name of the project
     */    
    public String getName();
    /** return base URI for the project
     * @return base URI for the project
     */    
    public String getNSUriString();
    /** return URI for the project resource
     * @return URI for the project resource
     */    
    public String getURI();
    /** return original author of the project
     * @return original author of the project
     */    
    public String getAuthor();
    /** return creation date
     * @return creation date
     */    
    public Date getCreateDate();
    /** return group name
     * @return group name
     */    
    public String getGroup();
    /** return description of the project
     * @return description of the project
     */    
    public String getDescription();
}
