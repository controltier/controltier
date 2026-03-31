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
 * Range.java
 * 
 * User: greg
 * Created: Feb 26, 2004 6:05:25 PM
 * $Id: PropertyRange.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;

/**
 * PropertyRange is a range of a Property
 * 
 * @author Greg Schueler <a href="mailto:greg@networkgps.com">greg@networkgps.com</a>
 * @version $Revision: 5688 $
 */
public interface PropertyRange {

    /**
     * @return The Cls which is the range, or null if the range is not a particular Cls
     */
    public Cls getRangeCls();

    /**
     * @return true if the range of the Property is Literal
     */
    public boolean isLiteralRange();

    /**
     * @return true if the range of the Property is any class
     */
    public boolean isClassRange();

    /**
     * @return true if the range of the property is a particular Cls
     */
    public boolean isClsRange();
}
