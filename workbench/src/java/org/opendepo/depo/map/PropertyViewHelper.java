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
 * PropertyViewHelper.java
 * 
 * User: greg
 * Created: Jun 14, 2005 11:36:13 AM
 * $Id: PropertyViewHelper.java 8467 2008-07-22 22:23:54Z ahonor $
 */
package org.opendepo.depo.map;


import com.hp.hpl.jena.rdf.model.Model;
import com.hp.hpl.jena.rdf.model.Resource;
import com.hp.hpl.jena.rdf.model.Statement;
import com.hp.hpl.jena.vocabulary.RDF;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.vocabulary.KM;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.utils.Mapper;
import org.dom4j.Element;

import java.util.*;


/**
 * PropertyViewHelper creates a Properties view of the target entities.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 8467 $
 */
public class PropertyViewHelper {
    private static Logger logger = Logger.getLogger(PropertyViewHelper.class);
    private ExtMap knowledgeMap;
    private Model oMod;
    private Model histMod;
    private Properties properties;
    private HashMap cachedEntities;

    public PropertyViewHelper(ExtMap knowledgeMap, Model model, Model histMod, Properties properties) {
        this.knowledgeMap = knowledgeMap;
        this.oMod = model;
        this.histMod=histMod;
        this.properties = properties;
        cachedEntities = new HashMap();
    }

    public void addProperties(Collection refs) throws DepoException {
        for (Iterator i = refs.iterator(); i.hasNext();) {
            InstanceRef ref = (InstanceRef) i.next();
            addProperties(ref);
        }
    }

    public void addProperties(InstanceRef inst) throws DepoException {
        if(null==inst || null==inst.getMaprefUri()){
            throw new NullPointerException("inst or maprefUri is null");
        }
        writeTarget(findResource(inst.getMaprefUri()));
    }


    /**
     * a Mapper that maps Resources to cached {@link org.opendepo.depo.map.ResourceWrap} objects.
     */
    private Mapper wrapper = new Mapper() {
        public Object map(Object o) {
            Resource r = (Resource) o;
            return findResource(r);
        }
    };

    /**
     * effectively cache a resourceWrap object if it wasn't cached before
     */
    private ResourceWrap findResource(ResourceWrap res) {
        if (!cachedEntities.containsKey(res.getURI())) {
            cachedEntities.put(res.getURI(), res);
        }
        return res;
    }

    /**
     * create and then cache, or retrieve from the cache, a resourceWrap object for the Resource
     */
    private ResourceWrap findResource(Resource res) {
        return findResource(res.getURI(), res);
    }

    /**
     * create and then cache, or retrieve from the cache, a resourceWrap object for the Resource given by the URI
     */
    private ResourceWrap findResource(String uri) {
        return findResource(uri, null);
    }

    /**
     * create and then cache, or retrieve from the cache, a resourceWrap object for the Resource
     */
    private ResourceWrap findResource(String uri, Resource res) {
        if (!cachedEntities.containsKey(uri)) {
            if (res == null) {
                res = oMod.getResource(uri);
            }
            ResourceWrap rw = new ResourceWrap(res);
            cachedEntities.put(res.getURI(), rw);
            return rw;
        } else {
            return (ResourceWrap) cachedEntities.get(uri);
        }
    }


    /**
     * add elements for a Setting given the target instance
     */
    private void addTargetSettingProperties(String prefix, ResourceWrap instance) {

        getProperties().setProperty(prefix + "value", instance.getStringNotNull(Types.settingValue));
        getProperties().setProperty(prefix + "settingType", instance.getStringNotNull(Types.settingType));
        getProperties().setProperty(prefix + "encrypted",
                               instance.getResource().hasProperty(Types.settingValueEncrypted, true)
                               ? "true" : "false");
    }

    /**
     * add elements for a Command given the target instance
     */
    private void addTargetCommandProperties(String prefix, ResourceWrap instance) {

        getProperties().setProperty(prefix + "controller", instance.getStringNotNull(Types.controller));
        getProperties().setProperty(prefix + "execution-string", instance.getStringNotNull(Types.executionString));
        getProperties().setProperty(prefix + "argument-string", instance.getStringNotNull(Types.argumentString));
    }

    /**
     * add elements for a Statistic given the target instance
     */
    private void addTargetStatisticProperties(String prefix, ResourceWrap instance) {

        getProperties().setProperty(prefix + "metric-name", instance.getStringNotNull(Types.metricName));
        getProperties().setProperty(prefix + "metric-type", instance.getStringNotNull(Types.metricType));
    }

    /**
     * add elements for a Node given the target instance
     */
    private void addTargetNodeProperties(String prefix, ResourceWrap instance) {

        getProperties().setProperty(prefix + "ctl-base", instance.getStringNotNull(Types.ctl_base));
        getProperties().setProperty(prefix + "ctl-home", instance.getStringNotNull(Types.ctl_home));
        getProperties().setProperty(prefix + "ctl-username", instance.getStringNotNull(Types.ctl_username));
        getProperties().setProperty(prefix + "ctl-password-set",
                                    Boolean.toString(null != instance.getString(Types.ctl_password)));
        getProperties().setProperty(prefix + "os-family", instance.getStringNotNull(Types.os_family));
        getProperties().setProperty(prefix + "os-name", instance.getStringNotNull(Types.os_name));
        getProperties().setProperty(prefix + "os-arch", instance.getStringNotNull(Types.os_arch));
        getProperties().setProperty(prefix + "os-version", instance.getStringNotNull(Types.os_version));
        getProperties().setProperty(prefix + "hostname", instance.getStringNotNull(Types.hostname));
    }

    /**
     * add elements for a Package given the target instance
     */
    private void addTargetPackageProperties(String prefix, ResourceWrap instance) {
        getProperties().setProperty(prefix + "package-filename", instance.getStringNotNull(Types.package_filename));
        getProperties().setProperty(prefix + "package-filetype", instance.getStringNotNull(Types.package_filetype));
        getProperties().setProperty(prefix + "package-base", instance.getStringNotNull(Types.package_base));
        getProperties().setProperty(prefix + "package-version", instance.getStringNotNull(Types.package_version));
        getProperties().setProperty(prefix + "package-release", instance.getStringNotNull(Types.package_release));
        getProperties().setProperty(prefix + "package-arch", instance.getStringNotNull(Types.package_arch));
        getProperties().setProperty(prefix + "package-buildtime", instance.getStringNotNull(Types.package_buildtime));
        getProperties().setProperty(prefix + "package-vendor", instance.getStringNotNull(Types.package_vendor));
        getProperties().setProperty(prefix + "package-restart", instance.getStringNotNull(Types.package_restart));
        getProperties().setProperty(prefix + "package-repo-url", instance.getStringNotNull(Types.package_repo_url));
    }

    /**
     * add elements for a Deployment given the target instance
     */
    private void addTargetDeploymentProperties(String prefix, ResourceWrap instance) {
        getProperties().setProperty(prefix + "basedir", instance.getStringNotNull(Types.deployment_basedir));
        getProperties().setProperty(prefix + "runlevel", instance.getStringNotNull(Types.deployment_runlevel));
        getProperties().setProperty(prefix + "manages", instance.getStringNotNull(Types.manages_deployments));
        Resource r = instance.getObjectResource(Types.controller_module);
        if (null != r) {
            getProperties().setProperty(prefix + "controller-module", r.getLocalName());
            getProperties().setProperty(prefix + "controller-module-uri", r.getURI());
        }

    }

    private void addTargetAttributeProperties(String prefix, ResourceWrap instance) throws DepoException {        
        java.util.Map attrsMap = knowledgeMap.lookupEntityAttributes(Utility.instanceRef(instance.getURI()));

        for (Iterator i = attrsMap.keySet().iterator(); i.hasNext();) {
            String attr = (String) i.next();
            ArrayList vals = (ArrayList) attrsMap.get(attr);
            String precedentValue = (String) vals.get(0);
            boolean exportMultipleValues=false;
            if(vals.size()>1) {
                exportMultipleValues=true;
            }
            getProperties().setProperty(prefix+ "attribute."+attr, precedentValue);

            if (vals.size()>1 && exportMultipleValues){
                StringBuffer list=new StringBuffer();
                int count=1;
                for (Iterator j = vals.iterator(); j.hasNext();count++) {
                    String val = (String) j.next();
                    getProperties().setProperty(prefix+ "attribute."+attr+"."+count, val);

                    if(list.length()>0) {
                        list.append(",");
                    }
                    list.append(val);
                }
                getProperties().setProperty(prefix+"attribute."+attr+".size",
                        Integer.toString(vals.size()));

                getProperties().setProperty(prefix+"attribute."+attr+".list",
                                        list.toString());
            }
        }

    }

    private  ExtMap getKnowledgeMap() {
        return knowledgeMap;
    }

    HashMap orders = new HashMap();

    /**
     * method to retrieve the order name for a type, and to cache the result to be used later
     */
    private String getOrder(Resource type) throws DepoException {
        if (orders.containsKey(type.getURI())) {
            return (String) orders.get(type.getURI());
        } else {
            Cls ord = getKnowledgeMap().getOrder(Utility.clsRef(type.getLocalName()));
            orders.put(type.getURI(), ord.getName());
            return ord.getName();
        }
    }

    HashMap supers = new HashMap();

    /**
     * method to retrieve the superclass name for a type, and to cache the result to be used later
     */
    private String getSuper(Resource type) {
        if (supers.containsKey(type.getURI())) {
            return (String) supers.get(type.getURI());
        } else {
            Cls ord = getKnowledgeMap().getSuperclass(Utility.clsRef(type.getLocalName()));
            supers.put(type.getURI(), ord.getName());
            return ord.getName();
        }
    }

    /**
     * Get a string for the HEAD revision of the given resource
     */
    private String getRevisionString(ResourceWrap inst) {
        Resource instres = inst.getResource();
        Statement vhstm = histMod.getProperty(instres, KM.version_history);
        if (null == vhstm) {
            return "";
        }
        Resource r = vhstm.getResource();
        if (null == r) {
            return "";
        }
        Statement s = r.getProperty(KM.head_revision);
        if (null == s) {
            return "";
        }
        r = s.getResource();
        if (null == r) {
            return "";
        }
        s = r.getProperty(KM.revision_serial);
        if (null == s) {
            return "";
        }
        int i = s.getInt();
        return Integer.toString(i);
    }

    /*
    * write correct elements to a parent Element, for the resource and depth and role.
    */
    private  void writeTarget(ResourceWrap entityInstance)
        throws DepoException {
        String order = getOrder(entityInstance.getObjectResource(RDF.type));

        String prefix = order.toLowerCase() + "." + entityInstance.getObjectResource(RDF.type).getLocalName() + "."
                        + entityInstance.getName()
                        + ".";
        getProperties().setProperty(prefix + "class", entityInstance.getObjectResource(RDF.type).getURI());
        getProperties().setProperty(prefix + "classname", entityInstance.getObjectResource(RDF.type).getLocalName());
        getProperties().setProperty(prefix + "mapref-uri", entityInstance.getURI());
        getProperties().setProperty(prefix + "name", entityInstance.getString(RDFS.label));
//        properties.setProperty(prefix + "role", role);
        getProperties().setProperty(prefix + "revision", getRevisionString(entityInstance));
        getProperties().setProperty(prefix + "order", getOrder(entityInstance.getObjectResource(RDF.type)));
        getProperties().setProperty(prefix + "superclass", getSuper(entityInstance.getObjectResource(RDF.type)));
        getProperties().setProperty(prefix + "doc", entityInstance.getString(RDFS.comment));

        addTargetAttributeProperties(prefix, entityInstance);

        if (order.equals(Types.Setting.getLocalName())) {
            addTargetSettingProperties(prefix,entityInstance);
        } else if (order.equals(Types.Command.getLocalName())) {
            addTargetCommandProperties(prefix, entityInstance);
        } else if (order.equals(Types.Statistic.getLocalName())) {
            addTargetStatisticProperties(prefix, entityInstance);
        } else if (order.equals(Types.Node.getLocalName())) {
            addTargetNodeProperties(prefix, entityInstance);
        } else if (order.equals(Types.Package.getLocalName())) {
            addTargetPackageProperties(prefix, entityInstance);
        } else if (order.equals(Types.Deployment.getLocalName())
                   || order.equals(Types.Service.getLocalName())
                   || order.equals(Types.Mediator.getLocalName())) {
            addTargetDeploymentProperties(prefix, entityInstance);
        } else if (order.equals(Types.Assembly.getLocalName())) {
        } else {
            logger.warn("No specialized order recognized for instance: " + order);
        }

    }

    public Properties getProperties() {
        return properties;
    }
}
