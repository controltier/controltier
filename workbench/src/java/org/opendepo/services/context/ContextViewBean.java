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
 * ContextViewBean.java
 *
 * Created on November 26, 2003, 6:21 PM
 * $Id: ContextViewBean.java 9659 2010-01-09 23:24:18Z ahonor $
 */

package org.opendepo.services.context;

/**
 * @author greg
 */
public class ContextViewBean implements ContextView {
    String project;
    String directionConstraint;
    String maprefUri;
    int proximityConstraint;
    /** Creates a new instance of ContextViewBean */
    public ContextViewBean() {
    }
    public ContextViewBean(String project, String directionConstraint, String maprefUri, int proximityConstraint){
        setFrameworkProject(project);
        setDirectionConstraint(directionConstraint);
        setMaprefUri(maprefUri);
        setProximityConstraint(proximityConstraint);
    }
    
    public String getFrameworkProject() {
        return project;
    }
    
    public String getDirectionConstraint() {
        return directionConstraint;
    }
    
    public String getMaprefUri() {
        return maprefUri;
    }
    
    public int getProximityConstraint() {
        return proximityConstraint;
    }
    
    /** Setter for property project.
     * @param project New value of property project.
     *
     */
    public void setFrameworkProject(String project) { this.project=project;}
    
    /** Setter for property directionConstraint.
     * @param directionConstraint New value of property directionConstraint.
     *
     */
    public void setDirectionConstraint(String directionConstraint) {this.directionConstraint=directionConstraint;}
    
    /** Setter for property maprefUri.
     * @param maprefUri New value of property maprefUri.
     *
     */
    public void setMaprefUri(String maprefUri) {this.maprefUri=maprefUri;}
    
    /** Setter for property proximityConstraint.
     * @param proximityConstraint New value of property proximityConstraint.
     *
     */
    public void setProximityConstraint(int proximityConstraint) {this.proximityConstraint=proximityConstraint;}
    
}
