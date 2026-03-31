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

package com.controltier.commander.types;

import com.networkgps.itnav.colony.wrap.ResourceEntImpl;
import com.controltier.ctl.utils.StringArrayUtil;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashSet;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;

import org.apache.tools.ant.ProjectComponent;


/**
 * Defines a generic instance of a type in the model
 * All fields default to a value of an empty string
 */
public class Resource  {

    private String name = "";

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    private String type = "";

    public void setType(String type) {
        this.type = type;
    }

    public String getType() {
        return this.type;
    }

    /**
     * Description message used to describe instance
     */
    private String description = "";

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

    private String maprefUri = null;

    public void setMaprefUri(String maprefUri) {
        this.maprefUri = maprefUri;
    }

    public String getMaprefUri() {
        return this.maprefUri;
    }

    private String author = "unknown-user";

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthor() {
        return this.author;
    }

    /**
     * Comment field used in revision message
     */
    private String comment = "NONE";

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getComment() {
        return this.comment;
    }

    private String frameworkProject = "";


    public void setFrameworkProject(String project) {
        this.frameworkProject=project;
    }

    public String getFrameworkProject() {
        return frameworkProject;
    }

    public String getProject() {
        return getFrameworkProject();
    }

    /**
     * @deprecated Use setFrameworkProject
     * @param project
     */
    public void setDepot(final String project) {
        setFrameworkProject(project);
    }

    private HashSet tags = new HashSet();

    public void setTags(String input) {
        String[] list = input.split("\\s*,\\s*");
        if (null != list && list.length > 0) {
            for (int i = 0; i < list.length; i++) {
                String tag = list[i];
                if (!"".equals(tag.trim())) {
                    tags.add(tag);

                }
            }
        }
    }

    public Collection getTags() {
        return tags;
    }

    public String getTagsAsString() {
        List l = new ArrayList();
        l.addAll(getTags());
        return StringArrayUtil.asString((String[])l.toArray(new String[0]),",");
    }

    public boolean validateMaprefUri() {
        if (null == maprefUri) return false;
        try {
            new URL(maprefUri);
        } catch (MalformedURLException e) {
            return false;
        }
        return true;
    }

    public boolean validate() {
        return null != name && null != description;
    }

    public ResourceEntImpl populateEnt() {
        ResourceEntImpl rei = new ResourceEntImpl();
        rei.setMaprefUri(this.getMaprefUri());
        rei.setName(this.getName());
        rei.setType(this.getType());
        rei.setDescription(this.getDescription());
        rei.setFrameworkProject(this.getFrameworkProject());
        rei.setComment(this.getComment());
        rei.setAuthor(this.getAuthor());
        return  rei;
    }
}

