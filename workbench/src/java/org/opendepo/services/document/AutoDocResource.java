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

package org.opendepo.services.document;

import java.net.URI;


/**
 * Describe class <code>AutoDocResource</code> here.
 *
 * @author <a href="mailto:alexh@hoho-Ti.local.">Alex Honor</a>
 * @version 1.0
 */
public class AutoDocResource {
    /**
     * Describe variable <code>name</code> here.
     *
     */
    private String name;
    /**
     * Describe <code>getName</code> method here.
     *
     * @return a <code>String</code> value
     */
    public String getName() {return this.name;}
    /**
     * Describe <code>setName</code> method here.
     *
     * @param name a <code>String</code> value
     */
    public void setName(String name) {this.name = name;}
    
    /**
     * Describe variable <code>collection</code> here.
     *
     */
    private String collection;
    /**
     * Describe <code>getCollection</code> method here.
     *
     * @return an <code>String</code> value
     */
    public String getCollection() {return this.collection;}
    /**
     * Describe <code>setCollection</code> method here.
     *
     * @param uri an <code>String</code> value
     */
    public void setCollection(String uri) {this.collection = uri;}

    /**
     * Describe variable <code>type</code> here.
     *
     */
    private String type = null;
    /**
     * Describe <code>getType</code> method here.
     *
     * @return a <code>String</code> value
     */
    public String getType() {return this.type;}
    /**
     * Describe <code>setType</code> method here.
     *
     * @param type a <code>String</code> value
     */
    public void setType(String type) {this.type = type;}

    /**
     * Creates a new <code>AutoDocResource</code> instance.
     *
     * @param name a <code>String</code> value
     * @param collection an <code>String</code> value
     * @param type a <code>String</code> value
     */
    private AutoDocResource(String name, String collection, String type) {
	setName(name);
	setCollection(collection);
	setType(type);
    }

    /**
     * Describe <code>create</code> method here.
     *
     * @param name a <code>String</code> value
     * @param collection an <code>String</code> value
     * @param type a <code>String</code> value
     * @return an <code>AutoDocResource</code> value
     */
    public static AutoDocResource create(String name,
					 String collection, String type) {
	return new AutoDocResource(name, collection, type);
    }
}