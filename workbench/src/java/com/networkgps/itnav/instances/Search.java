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
 * Search.java
 * 
 * User: greg
 * Created: Sep 8, 2004 5:42:30 PM
 * $Id: Search.java 9673 2010-01-10 18:09:08Z ahonor $
 */
package com.networkgps.itnav.instances;


import org.apache.commons.scaffold.lang.ResourceException;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Instance;
import org.opendepo.depo.map.TargetMatchResult;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.metadata.MetadataFacility;

import java.util.*;


/**
 * Search is ...
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 9673 $
 */
public class Search {


    public static Collection parseReplacements(String replacementResources) {
        ArrayList replacements = new ArrayList();
        if (null == replacementResources || "".equals(replacementResources.trim())) {
            return replacements;
        }
        String[] repsA = replacementResources.split(",");

        for (int i = 0; i < repsA.length; i++) {
            String s = repsA[i];
            replacements.add(s.trim());
        }
        return replacements;
    }

    /**
     * Search for matching targets based on the input. The returned Map is keyed by the URI of the matched target.  The
     * value in the map is a Collection of match Maps.  Each map has the following entries: <ul> <li>targetEntity -- the
     * bean of the target entity</li> <li>intermedEntity -- the bean of the intermediate entity if the proximity==2</li>
     * <li>replacedEntity -- the bean of the (sub)resource to be replaced</li> <li>replacementEntity -- the bean of the
     * resource that will replace it</li>
     *
     * @param input the input bean
     *
     * @return
     *
     * @throws DepoException
     * @throws C1TaskException
     * @throws ResourceException
     */
    public static Map targetSearch(SearchBean input) throws DepoException, ResourceException {
        Collection replacements = parseReplacements(input.getReplacementResources());
        ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());

        Collection insts = null;
        if (null != input.getReplacementResources()) {
            insts = map.searchResourcesToBeReplaced(input.getTargetType(),
                                                    replacements,
                                                    input.getParentRelationDegrees());
        } else {
            insts = map.searchForReplacementResources(input.getTargetType(),
                                                      input.getParentRelationDegrees(),
                                                      input.getTargetUri());
        }
        HashMap results = new HashMap();
        HashMap entities = new HashMap();

        for (Iterator i = insts.iterator(); i.hasNext();) {
            TargetMatchResult target = (TargetMatchResult) i.next();
            HashMap m = new HashMap();
            if (entities.get(target.getTargetURI()) == null) {
                entities.put(target.getTargetURI(),
                             Access.getInstance(map,
                                                map
                                                .getInstance(Utility.instanceRef(target.getTargetURI())),
                                                input.getFrameworkProject(),
                                                new Bean(),
                                                true));
            }
            m.put("targetEntity", entities.get(target.getTargetURI()));

            if (target.getIntermedURI() != null) {
                if (null == entities.get(target.getIntermedURI())) {
                    entities.put(target.getIntermedURI(),
                                 Access.getInstance(map,
                                                    map
                                                    .getInstance(Utility.instanceRef(target.getIntermedURI())),
                                                    input.getFrameworkProject(),
                                                    new Bean(),
                                                    true));
                }
                m.put("intermedEntity", entities.get(target.getIntermedURI()));

            }
            if (null == entities.get(target.getReplacementEntity().getMaprefUri())) {
                entities.put(target.getReplacementEntity().getMaprefUri(),
                             Access.getInstance(map,
                                                target.getReplacementEntity(),
                                                input.getFrameworkProject(),
                                                new Bean(),
                                                true));
            }
            m.put("replacementEntity", entities.get(target.getReplacementEntity().getMaprefUri()));
            if (null == entities.get(target.getReplacedResourceURI())) {
                entities.put(target.getReplacedResourceURI(),
                             Access.getInstance(map,
                                                map
                                                .getInstance(Utility.instanceRef(target.getReplacedResourceURI())),
                                                input.getFrameworkProject(),
                                                new Bean(),
                                                true));
            }
            m.put("replacedEntity", entities.get(target.getReplacedResourceURI()));


            if (null == results.get(target.getTargetURI())) {
                results.put(target.getTargetURI(), new TreeSet(targetSearchResultComparator));
            }
            TreeSet matchlist = (TreeSet) results.get(target.getTargetURI());
            matchlist.add(m);
        }
        return results;
    }

    private static Bean getInstance(Instance in, ExtMap map) throws DepoException, ResourceException {
        return Access.getInstance(map,
                                  in,
                                  map.getProject().getName(),
                                  new Bean(),
                                  true);
    }

    private static Bean getInstance(String maprefUri, ExtMap map) throws DepoException, ResourceException {
        Instance in = map.getInstance(Utility.instanceRef(maprefUri));
        return getInstance(in, map);
    }

    public static SearchBean getTargetForTask(SearchBean input) throws DepoException,
                                                                       ResourceException {

        ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject());
        Instance targetInst = map.getInstance(Utility.instanceRef(input.getTargetUri()));
        HashMap entitiesMap = new HashMap();
        input.setTargetEntity(getInstance(targetInst, map));
        entitiesMap.put(input.getTargetUri(), input.getTargetEntity());
        fillReplacements(input, map);


        for (Iterator i = input.getParentUris().iterator(); i.hasNext();) {
            String parentUri = (String) i.next();

            if (!entitiesMap.containsKey(parentUri)) {
                entitiesMap.put(parentUri, getInstance(parentUri, map));
            }

            ArrayList replaced = (ArrayList) input.getRemovingEntitiesMap().get(parentUri);
            ArrayList replacement = (ArrayList) input.getReplacingEntitiesMap().get(parentUri);
            for (Iterator j = replaced.iterator(); j.hasNext();) {
                String uri = (String) j.next();
                if (!entitiesMap.containsKey(uri)) {
                    entitiesMap.put(uri, getInstance(uri, map));
                }
            }
            for (Iterator j = replacement.iterator(); j.hasNext();) {
                String uri = (String) j.next();

                if (!entitiesMap.containsKey(uri)) {
                    entitiesMap.put(uri, getInstance(uri, map));
                }
            }
        }


        input.setEntitiesMap(entitiesMap);
        return input;
    }

    /**
     * If the replacementTask field is true, search for replacement entities using the bean's input parameters, and fill
     * the parentUris, replacingEntitiesMap, and removingEntitiesMap fields.
     *
     * @param input
     *
     * @throws DepoException
     * @throws C1TaskException
     * @throws ResourceException
     */
    static void fillReplacements(SearchBean input, ExtMap map) throws DepoException, ResourceException {

        Collection replacements = parseReplacements(input.getReplacementResources());
        Collection insts = map.searchResourcesToBeReplaced(input.getTargetType(),
                                                           replacements,
                                                           input.getParentRelationDegrees(),
                                                           input.getTargetUri());
        ArrayList parentList = new ArrayList();
        HashMap removingMap = new HashMap();
        HashMap replacingMap = new HashMap();
        for (Iterator i = insts.iterator(); i.hasNext();) {
            TargetMatchResult result = (TargetMatchResult) i.next();
            if (!result.getTargetURI().equals(input.getTargetUri())) {
                continue;
            }
            String parentUri = null;
            if (null == result.getIntermedURI()) {
                parentUri = result.getTargetURI();
            } else {
                parentUri = result.getIntermedURI();
            }
            if (!parentList.contains(parentUri)) {
                parentList.add(parentUri);
            }
            if (null == removingMap.get(parentUri) || null == replacingMap.get(parentUri)) {
                ArrayList reml = new ArrayList();
                ArrayList repl = new ArrayList();
                removingMap.put(parentUri, reml);
                replacingMap.put(parentUri, repl);
            }
            ArrayList replaced = (ArrayList) removingMap.get(parentUri);
            ArrayList replacement = (ArrayList) replacingMap.get(parentUri);
            if (!replaced.contains(result.getReplacedResourceURI())) {
                replaced.add(result.getReplacedResourceURI());

            }
            if (!replacement.contains(result.getReplacementEntity().getMaprefUri())) {
                replacement.add(result.getReplacementEntity().getMaprefUri());

            }
        }
        input.setParentUris(parentList);
        input.setReplacingEntitiesMap(replacingMap);
        input.setRemovingEntitiesMap(removingMap);


    }

    /**
     * Comparator for sorting the search result list items, which are maps containing various entities. Sort by
     * intermediate Entity name (if available), replacementEntity name, then replaced resource name
     */
    public static Comparator targetSearchResultComparator = new Comparator() {
        public int compare(Object o, Object o1) {
            Map a = (Map) o;
            Map b = (Map) o1;
            int comp;
            if (a.containsKey("intermedEntity")) {
                comp
                = ((com.networkgps.itnav.instances.Bean) a.get("intermedEntity")).getResourceName().compareTo(
                    ((com.networkgps.itnav.instances.Bean) b.get("intermedEntity")).getResourceName());
                if (comp != 0) {
                    return comp;
                }
            }
            comp
            = ((com.networkgps.itnav.instances.Bean) a.get("replacementEntity")).getResourceName().compareTo(
                ((com.networkgps.itnav.instances.Bean) b.get("replacementEntity")).getResourceName());
            if (comp != 0) {
                return comp;
            }
            comp
            = ((com.networkgps.itnav.instances.Bean) a.get("replacedEntity")).getResourceName().compareTo(
                ((com.networkgps.itnav.instances.Bean) b.get("replacedEntity")).getResourceName());
            return comp;

        }
    };


    /**
     * Perform changes to the model based on the input from the search bean.
     *
     * @param input
     * @param author
     *
     * @return true if all changes completed successfully
     *
     * @throws DepoException
     * @throws ResourceException
     */
    public static boolean performChanges(SearchBean input, String author) throws DepoException, ResourceException {
        ExtMap map = MetadataFacility.instance().getProject(input.getFrameworkProject(), author, input.getHistoryComment());
        fillReplacements(input, map);
        ArrayList changes = new ArrayList();
        String targetUri = input.getTargetUri();
        if (null != input.getParentUris()) {
            for (Iterator j = input.getParentUris().iterator(); j.hasNext();) {
                String parUri = (String) j.next();
                if (null != input.getRemovingEntitiesMap().get(parUri)) {
                    Object remobj = input.getRemovingEntitiesMap().get(parUri);
                    Iterator i = null;
                    if (remobj instanceof Collection) {
                        i = ((Collection) remobj).iterator();
                    } else if (remobj instanceof String[]) {
                        i = Arrays.asList((String[]) remobj).iterator();
                    } else {
                        throw new ClassCastException();
                    }
                    while (i.hasNext()) {
                        String origUri = (String) i.next();
                        changes.add(Utility.modelChangeRemove(parUri, Types.resources.getURI(), origUri));
                    }
                }
                if (null != input.getReplacingEntitiesMap().get(parUri)) {
                    Object remobj = input.getReplacingEntitiesMap().get(parUri);
                    Iterator i = null;
                    if (remobj instanceof Collection) {
                        i = ((Collection) remobj).iterator();
                    } else if (remobj instanceof String[]) {
                        i = Arrays.asList((String[]) remobj).iterator();
                    } else {
                        throw new ClassCastException();
                    }
                    while (i.hasNext()) {
                        String origUri = (String) i.next();
                        changes.add(Utility.modelChangeAdd(parUri, Types.resources.getURI(), origUri));
                    }
                }
            }
        }
        return map.performChanges(changes, true, true, null);
    }
}
