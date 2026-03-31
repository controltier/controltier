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
 * TaskDesc.java
 * 
 * User: greg
 * Created: Aug 17, 2004 11:01:12 AM
 * $Id: TaskDesc.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.services.tasks;


import java.util.Collection;
import java.util.Date;


/**
 * TaskDesc is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface TaskDesc {
    public String getName();

    public String getDescription();

    public String getStatus();

    public int getPriority();

    public boolean isLocked();

    public Date getCreationDate();

    public Date getLastStatusChangeDate();

    public String getTargetUri();

    public String getLogMessage();

    public Collection/*<EventDesc>*/ getEventDescs();


}
