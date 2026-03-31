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
* ResourceChangeSet.java
* 
* User: greg
* Created: Oct 25, 2007 3:02:08 PM
* $Id$
*/
package org.opendepo.services.cmdr;

import org.apache.log4j.Logger;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;


/**
 * ResourceChangeSet is used to remember a set of resource changes
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision$
 */
public class ResourceChangeSet {
    public static final Logger logger = Logger.getLogger(ResourceChangeSet.class);
    private HashMap refs = new HashMap();
    private static final String ADDED = "added";
    private static final String REMOVED = "removed";

    public ResourceChangeSet(){

    }
    private Map getMap(String parentUri){
        if(null==refs.get(parentUri)) {
            refs.put(parentUri, new HashMap());
        }
        return (Map) refs.get(parentUri);
    }
    Set getAddedSet(String parentUri) {
        Map map = getMap(parentUri);
        if(null==map.get(ADDED)) {
            map.put(ADDED, new HashSet());
        }
        return (Set) map.get(ADDED);
    }
    Set getRemovedSet(String parentUri){
        Map map = getMap(parentUri);
        if (null == map.get(REMOVED)) {
            map.put(REMOVED, new HashSet());
        }
        return (Set) map.get(REMOVED);

    }
    public void resourceAdded(String parentUri, String resourceUri) {
        getAddedSet(parentUri).add(resourceUri);
    }
    public void resourcesAdded(String parentUri, Collection resourceUris) {
        getAddedSet(parentUri).addAll(resourceUris);
    }
    public void resourceRemoved(String parentUri, String resourceUri){
        getRemovedSet(parentUri).add(resourceUri);
    }

    public String toString() {
        return "ResourceChangeSet:[" + refs + "]";
    }

    public void resourcesRemoved(String parentUri, Collection resourceUris) {
        getRemovedSet(parentUri).addAll(resourceUris);
    }

    /**
     * Add the changes between two sets of resources.
     * @param parentUri
     * @param oldresources
     * @param newresources
     */
    public void resourcesChanged(String parentUri, Collection oldresources, Collection newresources){
        HashSet added = new HashSet();
        HashSet removed = new HashSet();
        for (Iterator iterator = oldresources.iterator(); iterator.hasNext();) {
            String mapref = (String) iterator.next();
            if (!newresources.contains(mapref)) {
                removed.add(mapref);
            }
        }
        for (Iterator iterator = newresources.iterator(); iterator.hasNext();) {
            String mapref = (String) iterator.next();
            if (!oldresources.contains(mapref)) {
                added.add(mapref);
            }
        }
        if(added.size()>0){
            resourcesAdded(parentUri, added);
        }
        if(removed.size()>0){
            resourcesRemoved(parentUri, removed);
        }
    }

    /**
     * Add the changes between two sets of referrers.
     *
     * @param childUri
     * @param oldrefs
     * @param newrefs
     */
    public void referrersChanged(String childUri, Collection oldrefs, Collection newrefs) {
        HashSet added = new HashSet();
        HashSet removed = new HashSet();
        for (Iterator iterator = oldrefs.iterator(); iterator.hasNext();) {
            String mapref = (String) iterator.next();
            if (!newrefs.contains(mapref)) {
                removed.add(mapref);
            }
        }
        for (Iterator iterator = newrefs.iterator(); iterator.hasNext();) {
            String mapref = (String) iterator.next();
            if (!oldrefs.contains(mapref)) {
                added.add(mapref);
            }
        }
        if (added.size() > 0) {
            for (Iterator i = added.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                resourceAdded(uri, childUri);
            }
        }
        if (removed.size() > 0) {
            for (Iterator i = removed.iterator(); i.hasNext();) {
                String uri = (String) i.next();
                resourceRemoved(uri, childUri);
            }
        }
    }

    HashMap getRefs() {
        return refs;
    }
}
