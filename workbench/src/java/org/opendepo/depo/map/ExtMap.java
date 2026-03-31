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
 * ExtMap.java
 *
 * Created on January 29, 2004, 4:06 PM
 * $Id: ExtMap.java 6107 2006-05-26 19:09:21Z gschueler $
 */

package org.opendepo.depo.map;


import org.opendepo.services.metadata.DeltaContext;


/**
 * Interface for extended knowledge map
 *
 * @author greg
 */
public interface ExtMap extends Map, XformMapStrategy {

    /**
     * return the Project description
     *
     * @return a Project instance
     */
    public Project getProject();

    /**
     * return the ModelFinder used by this ExtMap
     *
     * @return the ModelFinder used by this ExtMap
     */
    public ModelFinder getModelFinder();

    /**
     * return the DeltaContext for any changes in this ExtMap
     */
    public DeltaContext getDeltaContext();

    /**
     * begin to make a change to the map
     */
    public void beginWriteObject();

    /**
     * Finish writing to the map.
     *
     * @param commit true to commit, or false to cancel changes.
     */
    public void endWriteObject(boolean commit);

    /**
     * begin to make a change to the map
     */
    public void beginWriteType();

    /**
     * Finish writing to the map.
     *
     * @param commit true to commit, or false to cancel changes.
     */
    public void endWriteType(boolean commit);

    /**
     * begin to make a change to the map
     */
    public void beginWriteXform();

    /**
     * Finish writing to the map.
     *
     * @param commit true to commit, or false to cancel changes.
     */
    public void endWriteXform(boolean commit);

    /**
     * abort a change to the map
     */
    void endWriteMap(boolean commit);

    /**
     * Acquire a write lock on the map.
     */
    void beginWriteMap();
}
