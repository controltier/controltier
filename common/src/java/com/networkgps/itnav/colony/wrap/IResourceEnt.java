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
 * IResourceEnt.java
 *
 * Created on December 15, 2003, 3:55 PM
 * $Id: IResourceEnt.java 9656 2010-01-09 23:05:58Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;
import com.networkgps.itnav.colony.Marshallable;

import java.util.List;

/**
 *
 * @author  greg
 */
public interface IResourceEnt extends Marshallable{
    
    /** Getter for property description.
     * @return Value of property description.
     *
     *
     */
    public String getDescription();
    
    /** Getter for property maprefUri.
     * @return Value of property maprefUri.
     *
     *
     */
    public String getMaprefUri();
    
    /** Getter for property name.
     * @return Value of property name.
     *
     *
     */
    public String getName();
    
    /** Getter for property type.
     * @return Value of property type.
     *
     *
     */
    public String getType();
    
    /** Setter for property description.
     * @param description New value of property description.
     *
     *
     */
    public void setDescription(String description);
    
    /** Setter for property maprefUri.
     * @param maprefUri New value of property maprefUri.
     *
     *
     */
    public void setMaprefUri(String maprefUri);
    
    /** Setter for property name.
     * @param name New value of property name.
     *
     *
     */
    public void setName(String name);
    
    /** Setter for property type.
     * @param type New value of property type.
     *
     *
     */
    public void setType(String type);
    
    /** Getter for property project.
     * @return Value of property project.
     *
     */
    public String getFrameworkProject();
    
    /** Setter for property project.
     * @param project New value of property project.
     *
     */
    public void setFrameworkProject(String project);
    
    /** Getter for property comment.
     * @return Value of property comment.
     *
     */
    public String getComment();
    
    /** Setter for property comment.
     * @param comment New value of property comment.
     *
     */
    public void setComment(String comment);
    
    public String getAuthor();
    public void setAuthor(String author);
    
    /** return a list of chosen referrer tags */
    public List getSelectedReferrerTags();

    /**
     * return a list of chosen referrer tags
     */
    List getSelectedResourceTags();
}
