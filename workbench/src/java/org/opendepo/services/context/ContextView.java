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
 * ContextView.java
 *
 * Created on November 26, 2003, 4:30 PM
 * $Id: ContextView.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.services.context;
import org.opendepo.depo.context.ContextPath;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.InstanceRef;

/**
 *
 * @author  greg
 */
public interface ContextView extends InstanceRef {
    
    /** Describe <code>getMaprefUri</code> method here.
     *
     * @return a <code>String</code> value
     *
     */
    public String getMaprefUri();
    
    /** Describe <code>getDirectionConstraint</code> method here.
     *
     * @return a <code>String</code> value
     *
     */
    public String getDirectionConstraint();
    
    /** Describe <code>getProximityConstraint</code> method here.
     *
     * @return an <code>int</code> value
     *
     */
    public int getProximityConstraint();
    
    /** <code>getFrameworkProject</code> project getter method
     *
     * @return a <code>String</code> value
     *
     */
    public String getFrameworkProject();
    
    
}
