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
 * Revis.java
 *
 * Created on January 29, 2004, 4:22 PM
 * $Id: Revis.java 5688 2006-01-14 20:00:28Z connary_scott $
 */

package org.opendepo.depo.map;


import org.opendepo.services.metadata.DeltaType;

import java.util.Date;


/**
 * Abstraction of a revision object
 *
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface Revis extends MapRef {

    /**
     * @return the revision number of this revision
     */
    public RevNum getRevisionNumber();

    /**
     * @return the tag of this revision, if one exists.
     */
    public String getRevisionTag();

    /**
     * @return the date of this revision
     */
    public Date getRevisionDate();

    /**
     * @return the comment for this revision
     */
    public String getRevisionComment();

    /**
     * @return the author for this revision
     */
    public String getRevisionAuthor();

    /**
     * @return the URI for this revision
     */
    public String getURI();

    /**
     * @return the URI for the version history
     */
    public String getVersionHistoryURI();

    /**
     * @return true if this revision is the head
     */
    public boolean isHead();

    /**
     * @return the type of operation this revision represents
     */
    public DeltaType getType();

}
