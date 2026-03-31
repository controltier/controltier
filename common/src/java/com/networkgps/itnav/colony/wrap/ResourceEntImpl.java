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
 * ResourceEnt.java
 *
 * Created on December 15, 2003, 3:17 PM
 * $Id: ResourceEntImpl.java 9656 2010-01-09 23:05:58Z ahonor $
 */

package com.networkgps.itnav.colony.wrap;


import java.util.List;
import java.util.ArrayList;


/**
 * @author greg
 */
public class ResourceEntImpl implements IResourceEnt{
    
    /** Holds value of property name. */
    private String name;
    
    /** Holds value of property type. */
    private String type;
    
    /** Holds value of property maprefUri. */
    private String maprefUri;
    
    /** Holds value of property description. */
    private String description;
    
    /** Holds value of property project. */
    private String project;
    
    /** Holds value of property comment. */
    private String comment;

    /** Holds value of property author. */
    private String author;

    private List selectedReferrerTags;
    /**
     * holds selected resource tags
     */
    protected List selectedResourceTags;

    /** Creates a new instance of ResourceEnt */
    public ResourceEntImpl() {
        selectedReferrerTags = new ArrayList();
        selectedResourceTags = new ArrayList();
    }
    
    /** Getter for property name.
     * @return Value of property name.
     *
     */
    public String getName() {
        return this.name;
    }
    
    /** Setter for property name.
     * @param name New value of property name.
     *
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /** Getter for property type.
     * @return Value of property type.
     *
     */
    public String getType() {
        return this.type;
    }
    
    /** Setter for property type.
     * @param type New value of property type.
     *
     */
    public void setType(String type) {
        this.type = type;
    }
    
    /** Getter for property maprefUri.
     * @return Value of property maprefUri.
     *
     */
    public String getMaprefUri() {
        return this.maprefUri;
    }
    
    /** Setter for property maprefUri.
     * @param maprefUri New value of property maprefUri.
     *
     */
    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }
    
    /** Getter for property description.
     * @return Value of property description.
     *
     */
    public String getDescription() {
        return this.description;
    }

    public String getAuthor() {
	return this.author;
    }
    
    /** Setter for property description.
     * @param description New value of property description.
     *
     */
    public void setDescription(String description) {
        this.description = description;
    }
    public String toString(){
        return 
            "name: "+getName()
            +", mapref: "+getMaprefUri()
            +", desc: "+getDescription()
            +", type: "+getType();
    }
    
    /** Getter for property project.
     * @return Value of property project.
     *
     */
    public String getFrameworkProject() {
        return this.project;
    }
    
    /** Setter for property project.
     * @param project New value of property project.
     *
     */
    public void setFrameworkProject(String project) {
        this.project = project;
    }
    
    /** Getter for property comment.
     * @return Value of property comment.
     *
     */
    public String getComment() {
        return this.comment;
    }
    
    /** Setter for property comment.
     * @param comment New value of property comment.
     *
     */
    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setAuthor(String author) {
	this.author = author;
    }

    public List getSelectedReferrerTags() {
        return selectedReferrerTags;
    }

    public void setSelectedReferrerTags(List selectedReferrerTags) {
        if (selectedReferrerTags == null)
            this.selectedReferrerTags = new ArrayList();
        else
            this.selectedReferrerTags = selectedReferrerTags;
    }

    public List getSelectedResourceTags() {
        return selectedResourceTags;
    }

    public void setSelectedResourceTags(List selectedResourceTags) {
        if (selectedResourceTags == null)
            this.selectedResourceTags = new ArrayList();
        else
            this.selectedResourceTags = selectedResourceTags;
    }
}
