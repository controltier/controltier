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
// $Id: ClassEntity.java 9744 2010-01-23 00:10:34Z gschueler $
//
package com.networkgps.itnav.instances;


import com.networkgps.itnav.colony.wrap.ClassDefImpl;
import com.networkgps.itnav.colony.wrap.IResourceEnt;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.Cls;
import org.opendepo.depo.map.ClsMapRef;
import org.opendepo.depo.map.ClsRef;
import org.opendepo.depo.map.ExtMap;
import org.opendepo.depo.map.Property;
import org.opendepo.depo.map.Utility;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.entity.EntityFacility;
import org.opendepo.services.entity.EntityManager;
import org.opendepo.services.entity.EntityManagerException;

import java.util.*;


/**
 * ClassEntity
 *
 * @author Alex Honor
 * @version $Revision: 9744 $ $Date: 2010-01-23 01:10:34 +0100 (Sat, 23 Jan 2010) $
 */
public class ClassEntity extends ResourceEntity implements ClsRef {

    // the log4j logging object
    static Logger logger = Logger.getLogger(ClassEntity.class.getName());

    private Cls clsInstance;
    private java.util.Map propertyAttributesMap;
    private java.util.Map inheritedPropertyAttributesMap;
    private java.util.Map importedAttributesMap;
    private java.util.Map inheritedImportedAttributeDefaultsMap;
    private java.util.Map importedAttributeDefaultsMap;
    private java.util.List superclassList = new ArrayList();
    private String moduleUri;

    /**
     * Return the name of the class.
     *
     * @return the classname
     */
    public String getName() {
        return getResourceType();
    }

    /**
     * Cls based constructor.  This constructor automatically fills various properties about the Type from the Cls
     * instance.
     *
     * @param cls a Cls instance
     *
     * @since			JDK1.3
     */
    public ClassEntity(Cls cls) {
        this(cls.getMaprefUri());
        this.clsInstance = cls;
        setMaprefUri(cls.getMaprefUri());
        setResourceType(cls.getName());
        setResourceOrder(cls.getOrderName());
        setDescription(cls.getComment());
        setResourceSupertype(cls.getSuperclassName());
    }

    /**
     * Constructor
     *
     * @param maprefUri the URI of the type
     *
     * @since			JDK1.3
     */
    public ClassEntity(String maprefUri) {
        super(maprefUri);
        // default
        setResourceType("Resource");
    }

    public ClassEntity(String maprefUri, String project) {
        super(maprefUri, project);
    }

    public IResourceEnt toResourceEnt() {
        logger.debug("Converting to ResourceEnt object");
        ClassDefImpl ent = new ClassDefImpl();
        super.populateResourceEnt(ent);
        ent.setResourceSuperType(getResourceSupertype());
        ent.setRole(getRole());
        ent.setUniqueInstanceNames(isUniqueInstanceNames);
        return (IResourceEnt) ent;
    }
    /**
     * ---------------------------------------------------------------------------------------------
     * setVersionHistoryLocked ---------------------------------------------------------------------------------------------
     */
    public void setVersionHistoryLocked(ExtMap map, boolean locked) throws ResourceException {
        String resourceTypeName = getResourceType();

        try {
            String label = "";
            map.setVersionHistoryLocked((ClsRef) this, locked);
        } catch (DepoException e) {
            throw new ResourceException("Failed locking type, '" + resourceTypeName + "': " + e.getMessage(), e);
        }
    }

    private boolean isAbstract = false;

    public boolean getIsAbstract() {return this.isAbstract;}

    public void setIsAbstract(boolean b) { this.isAbstract = b; }

    private String role = "concrete"; // concrete or abstract

    public String getRole() { return this.role; }

    public void setRole(String roleName) {
        this.role = roleName;
        if (roleName != null) {
            if (roleName.equals("abstract")) {
                setIsAbstract(true);
            }
        }
    }

    private boolean isUniqueInstanceNames = true;

    public boolean getIsUniqueInstanceNames() {return this.isUniqueInstanceNames;}

    public void setIsUniqueInstanceNames(boolean b) {this.isUniqueInstanceNames = b;}

    private String resourceSupertype = null;

    public String getResourceSupertype() {return this.resourceSupertype;}

    public void setResourceSupertype(String name) {this.resourceSupertype = name;}

    private Collection directSubclasses = null;

    public Collection getDirectSubclasses() {return this.directSubclasses;}

    public void setDirectSubclasses(Collection clsCol) {this.directSubclasses = clsCol;}

    private String[] propertiesUris = {};

    public String[] getPropertiesUris() {return this.propertiesUris;}

    public void setPropertiesUris(String[] uriStringArr) {this.propertiesUris = uriStringArr;}

    private Map propertiesMap = null;

    public Map getPropertiesMap() {return this.propertiesMap;}

    public void setPropertiesMap(Map propMap) {this.propertiesMap = propMap;}

    private static HashSet ignoredProperties = new HashSet();
    static {
        ignoredProperties.addAll(Arrays.asList(
            new String[]{
                Types.order.getURI(),
                Types.controller_module.getURI(),
                Types.references.getURI(),
                Types.assemblies.getURI(),
                Types.deployments.getURI(),
                Types.depends_on.getURI(),
                Types.nodes.getURI(),
                Types.packages.getURI(),
                Types.settings.getURI(),
                Types.statistics.getURI(),
                Types.services.getURI(),
                Types.mediators.getURI(),
                Types.manages_deployments.getURI()
            }));
    }
    /*
     * Called from the Access tier. Don't call this method from inside populateProperties(Map map)
     * or it will loop infinitely.
     */
    public void setPropertiesMap(ExtMap map) throws ResourceException {
        HashMap hm = new HashMap();
        // Get property objects
        try {
            Cls cls = null;
            if (null == clsInstance) {
                clsInstance = map.getCls(getMaprefUri());
            }
            cls = clsInstance;
            Collection properties = map.getProperties(cls);
            for (Iterator piter = properties.iterator(); piter.hasNext();) {
                Property p = (Property) piter.next();
                if(ignoredProperties.contains(p.getMaprefUri())){
                    continue; // skip order as it is an internal property
                }
                PropertyEntity pe = new PropertyEntity(p.getMaprefUri(), cls, getProject());
                pe.load(map);
                hm.put(p.getMaprefUri(), pe);
            }
            setPropertiesMap(new TreeMap(hm));
        } catch (DepoException e) {
            logger.error("error getting class definition: ", e);
            throw new ResourceException("Error getting class definition: " + e.getMessage());
        }
    }

    /**
     * Return true if this class has has the settingValueEncrypted property with a default value of true.
     * @return
     */
    public boolean isSettingValueEncryptedDefaultTrue(){
        Object o = getPropertiesMap().get(Types.settingValueEncrypted.getURI());
        if(null==o){
            return false;
        }
        PropertyEntity pe = (PropertyEntity) o;
        return "true".equals(pe.getDefaultStringValue());
    }

    public Collection getDirectSubclassesCollection(Collection entClses) {
        Collection classes = new ArrayList();
        for (Iterator iter = entClses.iterator(); iter.hasNext();) {
            Cls cls = (Cls) iter.next();
            // avoid circular loops
            if ((getMaprefUri()).equals(cls.getMaprefUri())) {
                continue;
            }
            ClassEntity ce = new ClassEntity(cls);
            classes.add(ce);
            logger.debug("subclass: " + ce.getResourceType());
        }

        return classes;

    }

    /*
     * Retrieve the properties collection and iterate over each item
     * setting member attributes from the map data. This method should
     * be overridden by subclasses to add their own specific data.
     */

    
    protected void populatePropertiesMinimal(ExtMap map) throws ResourceException {
        String resourceType = getName();
        if (null == resourceType && null == getMaprefUri()) {
            logger.error("ClassEntity resourceType and maprefUri are null.");
            throw new NullPointerException("ClassEntity resourceType and maprefUri fields are null");
        }
        String maprefUri = null == getMaprefUri() ? map.getTypeURI(resourceType) : getMaprefUri();
        try {
            if (null == clsInstance) {
                clsInstance = map.getCls(maprefUri);
            }
            Cls cls = clsInstance;
            setResourceType(cls.getName());
            setMaprefUri(cls.getMaprefUri());
            setIsAbstract(cls.isAbstract());
            if (getIsAbstract()) {
                setRole("abstract");
            }
            setIsUniqueInstanceNames(cls.isUniqueInstanceNames());
            setDescription(cls.getComment());
            setResourceOrder(cls.getOrderName());
            setResourceSupertype(cls.getSuperclassName());
            setSuperclassList(cls.getSuperclassList());
        } catch (DepoException e) {
            logger.debug("Error getting class description: " + e.toString(), e);
            throw new ResourceException("Error getting class description: " + e.getMessage());
        }
    }

    protected void populateProperties(ExtMap map) throws ResourceException {
        String resourceType = getName();
        if (null == resourceType && null == getMaprefUri()) {
            logger.error("ClassEntity resourceType and maprefUri are null.");
            throw new NullPointerException("ClassEntity resourceType and maprefUri fields are null");
        }
        String maprefUri = null == getMaprefUri() ? map.getTypeURI(resourceType) : getMaprefUri();
        try {
            Cls cls = null;
            if (null == clsInstance) {
                clsInstance = map.getCls(getMaprefUri());
            }
            cls = clsInstance;
            setIsAssembly(map.isAssemblySubtype(cls));
            setResourceType(cls.getName());
            setMaprefUri(cls.getMaprefUri());
            setIsAbstract(cls.isAbstract());
            if (getIsAbstract()) {
                setRole("abstract");
            }
            setIsUniqueInstanceNames(cls.isUniqueInstanceNames());
            setDescription(cls.getComment());
            setResourceSupertype(cls.getSuperclassName());
            setSuperclassList(cls.getSuperclassList());
            setDirectSubclasses(getDirectSubclassesCollection(cls.getDirectSubclasses()));
            setResourceOrder(cls.getOrderName());
        } catch (DepoException e) {
            throw new ResourceException("Error populating properties for type: "+getName(), e);
        }
    }

    /**
     * Fills the importedPropertyAttributes property by querying the ExtMap.
     * @param map the knowledge map
     * @param cls the Cls object for this type
     * @throws ResourceException
     */
    public void setImportedAttributes(final ExtMap map, Cls cls) throws ResourceException{

        try {
            final HashMap importedAttributes = new HashMap();
            final HashSet seenTypes = new HashSet();
            seenTypes.add(cls.getMaprefUri());
            class Pump {
                public void process(Collection input) throws DepoException {
                    for (Iterator i = input.iterator(); i.hasNext();) {
                        Cls allowed = (Cls) i.next();
                        ArrayList c = new ArrayList(map.getSubClsList(allowed));
                        c.add(allowed);
                        for (Iterator j = c.iterator(); j.hasNext();) {
                            ClsMapRef ref = (ClsMapRef) j.next();
                            if (seenTypes.contains(ref.getMaprefUri())) {
                                logger.debug("skip type: " + ref.getName());
                                continue;
                            }
                            logger.debug("checking Type: " + ref.getName());
                            Map m = map.getPropertyAttributesMap(ref);
                            for (Iterator k = m.values().iterator(); k.hasNext();) {
                                String attr = (String) k.next();
                                if (!importedAttributes.containsKey(attr)) {
                                    ArrayList l = new ArrayList();
                                    l.add(ref.getName());
                                    importedAttributes.put(attr, l);
                                } else {
                                    ArrayList l = (ArrayList) importedAttributes.get(attr);
                                    l.add(ref.getName());
                                }
                            }
                            seenTypes.add(ref.getMaprefUri());
                        }

                    }
                }
            }
            Pump myPump = new Pump();

            logger.debug("isAssembly? " + isAssembly());
            if(isAssembly()){
                Collection allowedResTypes = map.getAllowedClses(Utility.propertyRef(Types.resources), cls);
                Collection singletonResTypes = map.getSingletonAllowedClses(Utility.propertyRef(Types.resources), cls);
                logger.debug("singletons found: " + singletonResTypes);
                myPump.process(allowedResTypes);
                myPump.process(singletonResTypes);
            }
            Collection allowedRefTypes = map.getAllowedClses(Utility.propertyRef(Types.referrers), cls);
            myPump.process(allowedRefTypes);

            setImportedAttributesMap(new TreeMap(importedAttributes));

        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }


    /* ---------------------------------------------------------------------------------------------
     * load
     * ---------------------------------------------------------------------------------------------
     */
    public void load(ExtMap map) throws ResourceException {
        populateProperties(map);
    }

    public void loadMinimal(ExtMap map) throws ResourceException {
        populatePropertiesMinimal(map);
    }

    /* ---------------------------------------------------------------------------------------------
     * store
     * ---------------------------------------------------------------------------------------------
     */
    public void store(ExtMap map) throws ResourceException {
        String resourceTypeName = getResourceType();
        try {
            EntityManager em = EntityFacility.getInstance(map);
            if (!map.clsExists(map.getTypeURI(resourceTypeName))) {
                em.create(this);
            } else {
                em.store(this);
            }
            //load(map);

        } catch (EntityManagerException e) {
            throw new ResourceException("Failed creating type, '" + resourceTypeName + "': " + e.getMessage());
        }
    }

    /**
     * Delete the item represented by this Entity in the map.
     *
     * @param map the map
     *
     * @throws ResourceException
     */
    public void remove(ExtMap map) throws ResourceException {

        try {
            EntityManager em = EntityFacility.getInstance(map);
            em.delete(this);
            logger.info("Removed type: " + getMaprefUri()
                        + " from project: " + getProject());
        } catch (EntityManagerException e) {
            logger.error("Failed removing type: " + e.getMessage());
            throw new ResourceException("Failed removing type: "
                                        + e.getMessage());
        }
    }

    private Collection allowedTypes;
    public Collection allowedClasses() {
        return allowedTypes;
    }
    public void setAllowedTypes(Collection allowedTypesCol) {
        allowedTypes = allowedTypesCol;
    }

    public Map getPropertyAttributesMap() {
        return propertyAttributesMap;
    }

    public void setPropertyAttributesMap(Map propertyAttributesMap) {
        this.propertyAttributesMap = propertyAttributesMap;
    }

    public java.util.Map getImportedAttributesMap() {
        return importedAttributesMap;
    }

    public void setImportedAttributesMap(java.util.Map importedAttributesMap) {
        this.importedAttributesMap = importedAttributesMap;
    }

    public Map getImportedAttributeDefaultsMap() {
        return importedAttributeDefaultsMap;
    }

    public void setImportedAttributeDefaultsMap(Map importedAttributeDefaultsMap) {
        this.importedAttributeDefaultsMap = importedAttributeDefaultsMap;
    }

    public String getModuleUri() {
        return moduleUri;
    }

    public void setModuleUri(String moduleUri) {
        this.moduleUri = moduleUri;
    }

    private HashMap inputEnforcedDefaults = new HashMap();
    private HashMap inputDefaults = new HashMap();

    public HashMap getInputDefaults() {
        return inputDefaults;
    }

    public void setInputDefaults(HashMap inputDefaults) {
        this.inputDefaults = inputDefaults;
    }

    public HashMap getInputEnforcedDefaults() {
        return inputEnforcedDefaults;
    }

    public void setInputEnforcedDefaults(HashMap inputEnforcedDefaults) {
        this.inputEnforcedDefaults = inputEnforcedDefaults;
    }

    public java.util.List getSuperclassList() {
        return superclassList;
    }

    public void setSuperclassList(java.util.List superclassList) {
        this.superclassList = superclassList;
    }

    public boolean getMemberOfClass(String name) {
        return getResourceType().equals(name) || superclassList.contains(name);
    }

    public Map getInheritedPropertyAttributesMap() {
        return inheritedPropertyAttributesMap;
    }

    public void setInheritedPropertyAttributesMap(Map inheritedPropertyAttributesMap) {
        this.inheritedPropertyAttributesMap = inheritedPropertyAttributesMap;
    }

    public Map getInheritedImportedAttributeDefaultsMap() {
        return inheritedImportedAttributeDefaultsMap;
    }

    public void setInheritedImportedAttributeDefaultsMap(Map inheritedImportedAttributeDefaultsMap) {
        this.inheritedImportedAttributeDefaultsMap = inheritedImportedAttributeDefaultsMap;
    }
}

