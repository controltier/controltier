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
 * Pattern.java
 * 
 * User: greg
 * Created: Mar 10, 2005 11:45:04 AM
 * $Id: Pattern.java 5688 2006-01-14 20:00:28Z connary_scott $
 */
package org.opendepo.depo.map;


import java.util.Collection;


/**
 * Pattern defines a pattern installed in the model.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 5688 $
 */
public interface Pattern {
    /** pattern name*/
    public String getName();
    /** pattern description */
    public String getDescription();
    /** pattern business group */
    public String getBusinessGroup();
    /** pattern technical group */
    public String getTechnicalGroup();
    /** pattern maintainer name */
    public String getMaintainer();
    /** pattern maintainer address */
    public String getMaintainerAddress();
    /** pattern target instance */
    public String getTargetUri();
    /** collection of included instances uris */
    public Collection getObjects();
    /** collection of include type uris */
    public Collection getTypes();
    /** collection of included xform uris */
    public Collection getXforms();
    /** collection of included module uris */
    public Collection getModules();
    /** collection of public object uris */
    public Collection getPublicObjects();
    /** proximity value */
    public int getProximity();
    /** direction constraint */
    public String getDirection();

}
