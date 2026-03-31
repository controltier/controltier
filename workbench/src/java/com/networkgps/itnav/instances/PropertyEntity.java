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

//
// $Id: PropertyEntity.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import com.hp.hpl.jena.vocabulary.XSD;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.entity.EntityFacility;
import org.opendepo.services.entity.EntityManager;
import org.opendepo.services.entity.EntityManagerException;

import java.util.*;
import java.util.List;


/**
 * PropertyEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class PropertyEntity extends ResourceEntity {

    // the log4j logging object
    static Logger logger = Logger.getLogger(PropertyEntity.class.getName());
    Property propInst = null;
    Cls domainCls = null;

    /**
     * Constructor
     *
     * @param maprefUri
     *
     * @since JDK1.3
     */

    public PropertyEntity(String maprefUri) {
        super(maprefUri);
        // default
        setResourceType("Property");
    }

    public PropertyEntity(String maprefUri, Cls domainCls, String project) {
        super(maprefUri, project);
        this.domainCls = domainCls;
        setDomainCls(domainCls.getName());
        // default
        setResourceType("Property");
    }

    public HashMap getParamsByClass() {
        HashMap params = new HashMap();
        params.put("maprefUri", getMaprefUri());
        params.put("resourceType", getDomainCls());
        params.put("project", getProject());
        return params;
    }

    public HashMap getParamsByDomainClass() {
        HashMap params = new HashMap();
        params.put("maprefUri", getMaprefUri());
        params.put("domainCls", getDomainCls());
        params.put("project", getProject());
        return params;
    }

    private Property getProp(ExtMap map) throws DepoException {
        if (propInst == null) {
            propInst = map.getProp(getMaprefUri());
        }
        return propInst;
    }

    private Cls getDomain(ExtMap map) throws DepoException {
        if (null == domainCls) {
            Property p = getProp(map);
            domainCls = p.getDomain();
        }
        return domainCls;
    }

    private HashMap cachedClassEntities = new HashMap();

    private ClassEntity getMinimalClassEntity(ExtMap map, String uri) throws ResourceException {

        if (cachedClassEntities.containsKey(uri)) {
            return (ClassEntity) cachedClassEntities.get(uri);
        } else {
            ClassEntity ce = new ClassEntity(uri, map.getProject().getName());
            ce.loadMinimal(map);
            cachedClassEntities.put(uri, ce);
            return ce;
        }
    }

    private ClassEntity getMinimalClassEntity(ExtMap map, ClsRef cls) throws ResourceException {
        String uri = map.getTypeURI(cls.getName());
        if (cachedClassEntities.containsKey(uri)) {
            return (ClassEntity) cachedClassEntities.get(uri);
        } else {
            ClassEntity ce = new ClassEntity(uri, map.getProject().getName());
            ce.loadMinimal(map);
            cachedClassEntities.put(uri, ce);
            return ce;
        }
    }

    private ClassEntity getMinimalClassEntity(ExtMap map, Cls cls) throws ResourceException {
        if (cachedClassEntities.containsKey(cls.getMaprefUri())) {
            return (ClassEntity) cachedClassEntities.get(cls.getMaprefUri());
        } else {
            ClassEntity ce = new ClassEntity(cls);
            ce.loadMinimal(map);
            cachedClassEntities.put(cls.getMaprefUri(), ce);
            return ce;
        }
    }

    public void setIsaSingletonAllowedClassesBoolean(String key, boolean value) {
        setIsaSingletonAllowedClasses(key, value ? "true" : "false");
    }

    public boolean getIsaSingletonAllowedClassesBoolean(String key) {
        Object o = getIsaSingletonAllowedClasses(key);
        if (null != o && o instanceof String) {
            String s = (String) o;
            return "true".equals(s);
        }
        return false;
    }

    public Object getIsaSingletonAllowedClasses(String key) {
        return isSingletonAllowedClasses.get(key);
    }

    public void setIsaSingletonAllowedClasses(String key, Object value) {
        isSingletonAllowedClasses.put(key, value);
    }


    public HashMap getIsaSingletonAllowedClassesMap() {
        return isSingletonAllowedClasses;
    }

    public void setIsaSingletonAllowedClassesMap(HashMap map) {
        this.isSingletonAllowedClasses = map;
    }

    private HashMap isSingletonAllowedClasses = new HashMap();

    private Collection singletonAllowedClasses = null;

    public void setSingletonAllowedClasses(Collection clses) {this.singletonAllowedClasses = clses;}

    public Collection getSingletonAllowedClasses() { return this.singletonAllowedClasses;}

    public void setSingletonAllowedClasses(ExtMap map) throws DepoException, ResourceException {
        Property p = getProp(map);
        Cls cls = getDomain(map);
        logger.debug("get singleton allowed classes for property " + getResourceName() + " for domain " + cls.getName());
        Collection allowedClses = map.getSingletonAllowedClses(p, cls);
        Collection aclses = new ArrayList();
        for (Iterator iter = allowedClses.iterator(); iter.hasNext();) {
            Cls acls = (Cls) iter.next();
            aclses.add(acls.getName());
            ClassEntity ce = getMinimalClassEntity(map, acls);
            setIsaSingletonAllowedClasses(acls.getName(), "true");
            logger.debug("added singleton allowed class to list: " + acls.getName());
        }
        setSingletonAllowedClasses(aclses);
    }

    private Collection allowedClasses = null;

    public Collection getAllowedClasses() {return this.allowedClasses;}

    public void setAllowedClasses(Collection clses) {this.allowedClasses = clses;}

    public void setAllowedClasses(ExtMap map) throws DepoException, ResourceException {
        Property p = getProp(map);
        Cls cls = getDomain(map);
        logger.debug("get allowed classes for property " + getResourceName() + " for domain " + cls.getName());
        Collection allowedClses = map.getAllowedClses(p, cls);
        Collection aclses = new ArrayList();
        HashMap m = new HashMap();
        for (Iterator iter = allowedClses.iterator(); iter.hasNext();) {
            Cls acls = (Cls) iter.next();
            aclses.add(acls.getName());
            ClassEntity ce = getMinimalClassEntity(map, acls);
            m.put(acls.getMaprefUri(), ce);
            logger.debug("added allowed class to list: " + acls.getName());
        }
        setSortedAllowedClasses(ResourceEntity.sortTypesList(m.values()));
        setAllowedClasses(aclses);
        setAllowedClassMap(m);
        setSelectedAllowedClasses((String[]) m.keySet().toArray(new String[m.keySet().size()]));
        setSingletonAllowedClasses(map);
    }

    private String[] allowedClassesUris = null;

    public String[] getAllowedClassesUris() {
        Arrays.sort(this.allowedClassesUris);
        return this.allowedClassesUris;
    }

    public void setAllowedClassesUris(String[] clses) {this.allowedClassesUris = clses;}

    private String[] selectedAllowedClasses = {};

    /**
     * Used by {@link com.networkgps.itnav.properties.ColonySetConstraint}
     */
    private Collection selectedAllowedClassesNames = new ArrayList();

    public String[] getSelectedAllowedClasses() {
        Arrays.sort(this.selectedAllowedClasses);
        return this.selectedAllowedClasses;
    }


    public void setSelectedAllowedClasses(String[] clses) {this.selectedAllowedClasses = clses;}

    private HashMap allowedClassMap = new HashMap();

    public HashMap getAllowedClassMap() {return this.allowedClassMap;}

    public void setAllowedClassMap(HashMap map) {this.allowedClassMap = map;}

    private Collection sortedAllowedClasses = null;

    public void setSortedAllowedClasses(Collection sclasses) {
        sortedAllowedClasses = sclasses;
    }

    public Collection getSortedAllowedClasses() {
        return sortedAllowedClasses;
    }

    /*
    * Allowed Parents
    */


    private Collection allowedParents = null;

    public Collection getAllowedParents() {return this.allowedParents;}

    public void setAllowedParents(Collection clses) {this.allowedParents = clses;}

    public void setAllowedParents(ExtMap map) throws ResourceException {
        try {
            Property p = getProp(map);
            Cls cls = getDomain(map);
            Collection allowedPrts = map.getAllowedParents(p, cls);
            Collection pclses = new ArrayList();
            HashMap m = new HashMap();
            for (Iterator iter = allowedPrts.iterator(); iter.hasNext();) {
                Cls pcls = (Cls) iter.next();
                pclses.add(pcls.getName());
                ClassEntity ce = getMinimalClassEntity(map, pcls);
                m.put(pcls.getMaprefUri(), ce);
                logger.debug("added allowed parent class to list: " + pcls.getName());
            }
            setAllowedParents(pclses);
            setAllowedParentsMap(m);
            setSelectedAllowedParents((String[]) m.keySet().toArray(new String[m.keySet().size()]));
        } catch (DepoException e) {
            logger.debug(e.getMessage(), e);
            throw new ResourceException(e.getMessage(), e);
        }
    }

    private String[] allowedParentsUris = null;

    public String[] getAllowedParentsUris() {
        Arrays.sort(this.allowedParentsUris);
        return this.allowedParentsUris;
    }

    public void setAllowedParentsUris(String[] clses) {this.allowedParentsUris = clses;}

    private String[] selectedAllowedParents = {};

    public String[] getSelectedAllowedParents() {
        Arrays.sort(this.selectedAllowedParents);
        return this.selectedAllowedParents;
    }

    public void setSelectedAllowedParents(String[] clses) {this.selectedAllowedParents = clses;}

    /**
     * Used by {@link com.networkgps.itnav.properties.ColonySetConstraint}
     */
    private Collection selectedAllowedParentsNames = new ArrayList();

    private HashMap allowedParentsMap = new HashMap();

    public HashMap getAllowedParentsMap() {return this.allowedParentsMap;}

    public void setAllowedParentsMap(HashMap map) {this.allowedParentsMap = map;}


    private String[] allowedValues = {};

    public String[] getAllowedValues() {
        Arrays.sort(this.allowedValues);
        return this.allowedValues;
    }

    public void setAllowedValues(String[] vals) {this.allowedValues = vals;}

    /**
     * Sets the allowedValues property after merging in new values
     *
     * @param values
     */
    public void mergeDefaultValues(final String[] values) {

        final List existValues = Arrays.asList(getDefaultValues());
        final List newValues = Arrays.asList(values);
        final List mergedValues = new ArrayList(existValues);
        for (Iterator iter = newValues.iterator(); iter.hasNext();) {
            final String value = (String) iter.next();
            if (!existValues.contains(value)) {
                mergedValues.add(value);
            }
        }
        setDefaultValues((String[]) mergedValues.toArray(new String[mergedValues.size()]));
    }

    public String getAllowedValuesDisplay() {
        String formattedString = "";
        final String[] allowedValuesArr = getAllowedValues();
        if (allowedValuesArr.length > 0) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < allowedValuesArr.length; i++) {
                sb.append(allowedValuesArr[i]);
                sb.append(' ');
            }
            formattedString =  sb.toString();
        }

        return formattedString;
    }


    public Collection getAllowedValuesCollection() {
        Collection c = new ArrayList();
        String[] allowedValuesArr = getAllowedValues();
        if (allowedValuesArr.length > 0) {
            c.addAll(Arrays.asList(allowedValuesArr));
        }
        return c;
    }


    private String[] defaultValues = {};

    public String[] getDefaultValues() {
        Arrays.sort(this.defaultValues);
        return this.defaultValues;
    }

    public String[] getDefaultValues(ExtMap map) throws ResourceException {
        List defaultValues = null;
        Collection clses = new ArrayList();
        try {
            defaultValues =
                new ArrayList(map.getDefaultValues(Utility.propertyRef(getMaprefUri(), getResourceName()),
                                                   Utility.clsRef(getDomainCls())));
        } catch (DepoException e) {
            logger.debug("Error getDefaultValues: " + e.getMessage(), e);
            throw new ResourceException(e);
        }
        return (String[]) defaultValues.toArray(new String[defaultValues.size()]);
    }

    public void setDefaultValues(String[] vals) {this.defaultValues = vals;}

    public String getDefaultValuesDisplay() {
        String defaultValues = "";
        String[] defaultValuesArr = getDefaultValues();
        if (defaultValuesArr.length > 0) {
            StringBuffer sb = new StringBuffer();
            for (int i = 0; i < defaultValuesArr.length; i++) {
                sb.append(defaultValuesArr[i]);
                sb.append(' ');
            }
            defaultValues = sb.toString();
        }
        return defaultValues;
    }

    public Collection getDefaultValuesCollection() {
        Collection c = new ArrayList();
        String[] defaultValuesArr = getDefaultValues();
        if (defaultValuesArr.length > 0) {
            c.addAll(Arrays.asList(defaultValuesArr));
        }
        return c;
    }


    public String getDefaultStringValue() {
        if (this.defaultValues.length > 0) {
            return this.defaultValues[0];
        } else {
            return "";
        }
    }

    public void setDefaultStringValue(String val) {
        Vector rv = new Vector();
        rv.add(val);
        setDefaultValues((String[]) rv.toArray(new String[rv.size()]));
    }

    private HashMap defaultValuesMap = null;

    public HashMap getDefaultValuesMap() { return this.defaultValuesMap; }

    public void setDefaultValuesMap(HashMap hm) {this.defaultValuesMap = hm;}

    public void setDefaultValuesMap(ExtMap kmap) throws ResourceException {
        String[] defaults = getDefaultValues();
        HashMap hm = new HashMap();
        if ("Instance".equals(getRangeDataType())) {
            for (int i = 0; i < defaults.length; i++) {
                // should be a mapref... FIXME: should validate for URL syntax.
                String mapref = defaults[i];
                // ensure object exists in map
                try {
                    if (kmap.instanceExists(Utility.instanceRef(mapref))) {
                        ResourceEntity re = new ResourceEntity(mapref);
                        re.setProject(getProject());
                        re.load(kmap);
                        hm.put(mapref, re);
                        setSingletonDefaultValue(re.getResourceType(), re.getMaprefUri());

                    } else {
                        logger.warn("Object does not exist in map: " + mapref);
                    }
                } catch (DepoException e) {
                    throw new ResourceException(e);
                }

            }
        }
        setSortedDefaultValues(ResourceEntity.sortInstancesList(hm.values()));
        setDefaultValuesMap(hm);
    }

    private Collection sortedDefaultInstances = null;

    public void setSortedDefaultValues(Collection c) {
        sortedDefaultInstances = c;
    }

    public Collection getSortedDefaultValues() {
        return sortedDefaultInstances;
    }

    private HashMap singletonDefaultValue = new HashMap();

    public HashMap getSingletonDefaultValueMap() {
        return singletonDefaultValue;
    }

    public Object getSingletonDefaultValue(String key) {
        return singletonDefaultValue.get(key);
    }

    public void setSingletonDefaultValue(String key, Object value) {
        this.singletonDefaultValue.put(key, value);
    }

    private String newAllowedValue = null;

    public String getNewAllowedValue() {return this.newAllowedValue;}

    public void setNewAllowedValue(String newval) {this.newAllowedValue = newval;}

    private String maxCardinality = "";

    public String getMaxCardinality() {return this.maxCardinality;}

    public void setMaxCardinality(String max) {this.maxCardinality = max;}

    private String minCardinality = "";

    public String getMinCardinality() {return this.minCardinality;}

    public void setMinCardinality(String min) {this.minCardinality = min;}

    private String rangeCls = null;

    public String getRangeCls() {return this.rangeCls;}

    public void setRangeCls(String cls) {this.rangeCls = cls;}

    private String domainClsName = null;

    public String getDomainCls() {return this.domainClsName;}

    public void setDomainCls(String cls) {this.domainClsName = cls;}

    private String rangeDataType = "String";

    public String getRangeDataType() {return this.rangeDataType;}

    public void setRangeDataType(String type) {this.rangeDataType = type;}

    private String minimum = "";

    public String getMinimum() {return this.minimum;}

    public void setMinimum(String min) {this.minimum = min;}

    private String maximum = "";

    public String getMaximum() {return this.maximum;}

    public void setMaximum(String max) {this.maximum = max;}

    public boolean enforceConstrainedValues = false;

    public boolean isEnforceConstrainedValues() {return this.enforceConstrainedValues;}

    public void setEnforceConstrainedValues(boolean b) {this.enforceConstrainedValues = b;}

    private String inheritedConstraintTypeURI = null;

    /*
     * Return all classes possible for this property facet
     */

    public void fillPossibleAllowedClasses(ExtMap map) throws ResourceException {
        //TODO: is this correct?
        Vector rv = new Vector();

        HashMap hm = new HashMap();
        try {
            Collection clses = map.getSubClsList();
            clses.add(Utility.clsMapRef("Resource", Types.Resource.getURI()));
            for (Iterator iter = clses.iterator(); iter.hasNext();) {
                ClsMapRef cls = (ClsMapRef) iter.next();
                ArrayList subs = new ArrayList(map.getSubclasses(cls));
                Cls c = map.getCls(cls.getMaprefUri());
                rv.add(c.getMaprefUri());
                ClassEntity ce = getMinimalClassEntity(map, c);
                hm.put(ce.getMaprefUri(), ce);
                logger.debug("adding cls to possibleAllowedClasses: " + c.getName());
            }
        } catch (DepoException e) {
            throw new ResourceException(e.getMessage(), e);
        }
        String[] possible = (String[]) rv.toArray(new String[rv.size()]);
        setPossibleAllowedClassesMap(hm);
        setSortedPossibleAllowedClasses(ResourceEntity.sortTypesList(hm.values()));
    }

    public void fillPossibleAllowedClasses2(ExtMap map) throws ResourceException {
        //TODO: is this correct?
        Vector rv = new Vector();
        Collection clses = new ArrayList();
        clses.add(Utility.clsMapRef("Assembly", Types.Assembly.getURI()));
        clses.add(Utility.clsMapRef("Setting", Types.Setting.getURI()));
        clses.add(Utility.clsMapRef("Command", Types.Command.getURI()));
        clses.add(Utility.clsMapRef("Statistic", Types.Statistic.getURI()));
        clses.add(Utility.clsMapRef("Node", Types.Node.getURI()));

        HashMap hm = new HashMap();
        try {
            for (Iterator iter = clses.iterator(); iter.hasNext();) {
                ClsMapRef cls = (ClsMapRef) iter.next();
                ArrayList subs = new ArrayList(map.getSubclasses(cls));
                Cls c = map.getCls(cls.getMaprefUri());
                subs.add(c);
                for (Iterator siter = subs.iterator(); siter.hasNext();) {
                    Cls sub = (Cls) siter.next();
                    rv.add(sub.getMaprefUri());
                    ClassEntity ce = getMinimalClassEntity(map, sub);
                    hm.put(ce.getMaprefUri(), ce);
                    logger.debug("adding cls to possibleAllowedClasses: " + sub.getName());
                }
            }
        } catch (DepoException e) {
            throw new ResourceException(e.getMessage(), e);
        }
        String[] possible = (String[]) rv.toArray(new String[rv.size()]);
        setPossibleAllowedClassesMap(hm);
        setSortedPossibleAllowedClasses(ResourceEntity.sortTypesList(hm.values()));
    }

    private HashMap possibleAllowedClassesMap = null;

    public HashMap getPossibleAllowedClassesMap() { return this.possibleAllowedClassesMap; }

    public void setPossibleAllowedClassesMap(HashMap hm) {this.possibleAllowedClassesMap = hm;}

    private Collection sortedPossibleAllowedClasses = null;

    public Collection getSortedPossibleAllowedClasses() { return this.sortedPossibleAllowedClasses; }

    public void setSortedPossibleAllowedClasses(Collection c) {this.sortedPossibleAllowedClasses = c;}


    /*
     * Allowed Parents
     */
    /*
     * Return all classes possible for this property facet
     */
    public void fillPossibleAllowedParents(ExtMap map) throws ResourceException {
        Collection clses = new ArrayList();
        try {
            clses.add(map.getCls(Types.Module.getURI()));
            HashMap classMap = new HashMap();
            for (Iterator iter = clses.iterator(); iter.hasNext();) {
                Cls cls = (Cls) iter.next();
                Collection subs = map.getSubClsList(cls);
                for (Iterator siter = subs.iterator(); siter.hasNext();) {
                    ClsMapRef sub = (ClsMapRef) siter.next();

                    ClassEntity ce = getMinimalClassEntity(map, sub);
                    classMap.put(ce.getMaprefUri(), ce);
                    //logger.debug("adding cls to possibleAllowedParents: " + sub.getName());
                }
            }
            setPossibleAllowedParentsMap(classMap);
            setSortedPossibleAllowedParents(sortTypesList(classMap.values()));
        } catch (DepoException e) {
            logger.debug(e.getMessage(), e);
            throw new ResourceException(e.getMessage(), e);
        }

    }

    private Collection sortedPossibleAllowedParents = null;

    public Collection getSortedPossibleAllowedParents() { return this.sortedPossibleAllowedParents; }

    public void setSortedPossibleAllowedParents(Collection c) {this.sortedPossibleAllowedParents = c;}

    private HashMap possibleAllowedParentsMap = null;

    public HashMap getPossibleAllowedParentsMap() { return this.possibleAllowedParentsMap; }

    public void setPossibleAllowedParentsMap(HashMap hm) {this.possibleAllowedParentsMap = hm;}

    /*
    * Allowed Values
    */

    public String[] getPossibleAllowedValues(ExtMap map) throws ResourceException {
        try {
            Property p = getProp(map);
            ClsRef domainCls = Utility.clsRef(getDomainCls());
            HashSet allowedValues = new HashSet(map.getAllowedValues(p));
            Collection ownAllowedValues = map.getAllowedValues(p, domainCls);
            for (Iterator iter = ownAllowedValues.iterator(); iter.hasNext();) {
                allowedValues.add((String) iter.next());
            }
            return (String[]) allowedValues.toArray(new String[allowedValues.size()]);
        } catch (DepoException e) {
            logger.debug(e.getMessage(), e);
            throw new ResourceException("Error retrieving property: " + e.getMessage(), e);
        }
    }

/*
    public String[] getPossibleInstanceValues(ExtMap kmap) throws ResourceException {
        Vector possibleInstances = new Vector();
        Collection found = getAllowedClasses();
        try {
            // for each allowed class found, get it's subclasses and direct instances
            for (Iterator iter = found.iterator(); iter.hasNext();) {
                String allowedClsName = (String) iter.next();
                ClsRef allowedCls = Utility.clsRef(allowedClsName);
                logger.debug("looking for instances of allowedClass: " + allowedCls.getName());
                Collection allowedInstances = kmap.getInstances(allowedCls);
                for (Iterator diter = allowedInstances.iterator(); diter.hasNext();) {
                    Instance inst = (Instance) diter.next();
                    possibleInstances.add(inst.getMaprefUri());
                    logger.debug("added allowed instance: " + inst.getMaprefUri());
                }
            }
        } catch (DepoException e) {
            throw new ResourceException(e.getMessage(), e);
        }
        // Also lookup the current default Instance values and add them
        String[] defaults = getDefaultValues(kmap);
        for (int i = 0; i < defaults.length; i++) {
            possibleInstances.add(defaults[i]);
        }

        return (String[]) possibleInstances.toArray(new String[0]);
    }*/


    private HashMap possibleInstanceValuesMap = null;

    public HashMap getPossibleInstanceValuesMap() { return this.possibleInstanceValuesMap; }

    public void setPossibleInstanceValuesMap(HashMap hm) {this.possibleInstanceValuesMap = hm;}

    public void setPossibleInstanceValuesMap(ExtMap kmap) throws ResourceException {
        HashMap hm = new HashMap();
        if ("Instance".equals(getRangeDataType())) {

            try {
                Collection found = getSingletonAllowedClasses();
                HashSet seenClses = new HashSet();
                // for each allowed class found, get it's subclasses and direct instances
                for (Iterator iter = found.iterator(); iter.hasNext();) {
                    String allowedClsName = (String) iter.next();
                    seenClses.add(allowedClsName);
                    ClsRef allowedCls = Utility.clsRef(allowedClsName);
                    logger.debug("looking for instances of allowedClass: " + allowedCls.getName());
                    Collection allowedInstances = kmap.getInstances(allowedCls);
                    for (Iterator diter = allowedInstances.iterator(); diter.hasNext();) {
                        Instance inst = (Instance) diter.next();
                        if (hm.containsKey(inst.getMaprefUri())) {
                            continue;
                        }
                        logger.debug("added allowed instance: " + inst.getMaprefUri());

                        ResourceEntity re = new ResourceEntity(inst.getMaprefUri());
                        re.setProject(getProject());
                        re.load(inst);
                        re.setExclusionGroup(allowedClsName);
                        hm.put(inst.getMaprefUri(), re);
                    }
                }
                found = getAllowedClasses();
                // for each allowed class found, get it's subclasses and direct instances
                for (Iterator iter = found.iterator(); iter.hasNext();) {
                    String allowedClsName = (String) iter.next();
                    if (seenClses.contains(allowedClsName)) {
                        continue;
                    }
                    ClsRef allowedCls = Utility.clsRef(allowedClsName);
                    logger.debug("looking for instances of allowedClass: " + allowedCls.getName());
                    Collection allowedInstances = kmap.getInstances(allowedCls);
                    for (Iterator diter = allowedInstances.iterator(); diter.hasNext();) {
                        Instance inst = (Instance) diter.next();
                        if (hm.containsKey(inst.getMaprefUri())) {
                            continue;
                        }
                        logger.debug("added allowed instance: " + inst.getMaprefUri());

                        ResourceEntity re = new ResourceEntity(inst.getMaprefUri());
                        re.setProject(getProject());
                        re.load(inst);
                        hm.put(inst.getMaprefUri(), re);
                    }
                }
                // Also lookup the current default Instance values and add them
                String[] defaults = getDefaultValues(kmap);
                for (int i = 0; i < defaults.length; i++) {
                    String uri = defaults[i];
                    if (hm.containsKey(uri)) {
                        continue;
                    }
                    if (kmap.instanceExists(Utility.instanceRef(uri))) {
                        Instance instance = kmap.getInstance(Utility.instanceRef(uri));

                        ResourceEntity re = new ResourceEntity(instance.getMaprefUri());
                        re.setProject(getProject());
                        re.load(instance);
                        hm.put(instance.getMaprefUri(), re);
                    } else {
                        logger.warn("default object dangling reference: " + uri);
                    }
                }
            } catch (DepoException e) {
                throw new ResourceException(e);
            }
        }
        setSortedPossibleInstanceValues(ResourceEntity.sortInstancesList(hm.values()));
        setPossibleInstanceValuesMap(hm);
    }

    private Collection sortedPossibleInstances = null;

    public void setSortedPossibleInstanceValues(Collection c) {
        sortedPossibleInstances = c;
    }

    public Collection getSortedPossibleInstanceValues() {
        return sortedPossibleInstances;
    }

    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */
    protected void populateProperties(ExtMap map) throws ResourceException {
        try {
            Property p = getProp(map);
            setResourceName(p.getName());
            PropertyRange prange = p.getRange();
            if (prange.isClsRange()) {
                Cls range = prange.getRangeCls();
                setRangeCls(range.getName());
                setRangeDataType("Instance");
                setAllowedClasses(map);
            } else if (prange.isLiteralRange()) {
                setRangeCls("Literal");
                setRangeDataType("String");
                logger.debug("property " + getResourceName() + " is range: Literal");
                if (prange instanceof LiteralPropertyRange) {
                    if (XSD.xboolean.equals(((LiteralPropertyRange) prange).getDatatype())) {
                        setRangeDataType("Boolean");
                    }
                }
            } else if (prange.isClassRange()) {
                setRangeCls("Class");
                setRangeDataType("Type");
                logger.debug("property " + getResourceName() + " is range: Class");
                setAllowedClasses(map);
                setAllowedParents(map);
            }

            setEnforceConstrainedValues(p.isEnforceConstrainedValues(this.domainCls));
            setInheritedConstraintTypeURI(p.findInheritedPropertyOverride(this.domainCls));
            setAllowedValues(getPossibleAllowedValues(map));
            setDefaultValues(getDefaultValues(map));
            setDefaultValuesMap(map);

        } catch (DepoException e) {
            logger.debug("Error populateProperties: " + e.getMessage(), e);
            throw new ResourceException(e);
        }

    }

    /* ------------------------------------------------------------------------------------
    * Standard ResourceEntity interfaces
    * ------------------------------------------------------------------------------------
    */

    /*
     * load
     */

    public void load(ExtMap map) throws ResourceException {

        populateProperties(map);
    }

    /*
     * store
     */
    public void store(ExtMap map) throws ResourceException {
        try {
            EntityManager em = EntityFacility.getInstance(map);
            em.store(this);


        } catch (EntityManagerException e) {
            logger.debug("Err: store: " + e.getMessage(), e);
            throw new ResourceException("Failed storing Property: " + e.getMessage());
        }
    }


    public Collection getSelectedAllowedClassesNames() {
        return selectedAllowedClassesNames;
    }

    public void setSelectedAllowedClassesNames(Collection selectedAllowedClassesNames) {
        this.selectedAllowedClassesNames = selectedAllowedClassesNames;
    }

    public Collection getSelectedAllowedParentsNames() {
        return selectedAllowedParentsNames;
    }

    public void setSelectedAllowedParentsNames(Collection selectedAllowedParentsNames) {
        this.selectedAllowedParentsNames = selectedAllowedParentsNames;
    }

    public String getInheritedConstraintTypeURI() {
        return inheritedConstraintTypeURI;
    }

    public void setInheritedConstraintTypeURI(String inheritedConstraintTypeURI) {
        this.inheritedConstraintTypeURI = inheritedConstraintTypeURI;
    }
}

