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
 * Access.java
 * 
 * User: greg
 * Created: Oct 7, 2005 6:06:50 PM
 * $Id: Access.java 10256 2010-08-13 01:51:12Z gschueler $
 */
package com.networkgps.itnav.ops;


import com.controltier.shared.reports.Constants;
import com.controltier.shared.reports.ReportAgent;
import com.hp.hpl.jena.rdf.model.Property;
import com.hp.hpl.jena.vocabulary.RDFS;
import org.apache.commons.scaffold.lang.ResourceException;
import org.apache.log4j.Logger;
import org.opendepo.depo.DepoException;
import org.opendepo.depo.map.*;
import org.opendepo.depo.map.query.Filters;
import org.opendepo.depo.map.query.QueryFilter;
import org.opendepo.depo.map.vocabulary.Types;
import org.opendepo.services.cmdr.CtlIntegration;
import org.opendepo.services.cmdr.CtlIntegrationException;
import org.opendepo.services.cmdr.IntegrationService;
import org.opendepo.services.cmdr.ResourceChangeSet;
import org.opendepo.services.correlation.ReportsQueryException;
import org.opendepo.services.metadata.MetadataFacility;
import org.opendepo.services.query.*;
import org.opendepo.utils.Mapper;

import java.io.IOException;
import java.util.*;
import java.util.Map;


/**
 * Access provides the logic for the operations interface.
 *
 * @author Greg Schueler <a href="mailto:greg@controltier.com">greg@controltier.com</a>
 * @version $Revision: 10256 $
 */
public class Access {
    ExtMap map;
    String project;
    com.networkgps.itnav.report.Access reportAccess;

    private static Logger log = Logger.getLogger(Access.class);

    /**
     * Create Access instance for given project (read-only operations)
     * @param project
     * @throws DepoException
     */
    public Access(final String project) throws DepoException {
        this.project = project;
        map = MetadataFacility.instance().getProject(project);
        reportAccess = new com.networkgps.itnav.report.Access(map);
    }

    /**
     * Create Access instance for the project, with the given author and history comment (write operation)
     * @param project
     * @param author
     * @param comment
     * @throws DepoException
     */
    public Access(final String project, final String author, final String comment) throws DepoException {
        this.project = project;
        map = MetadataFacility.instance().getProject(project, author, comment);
        reportAccess = new com.networkgps.itnav.report.Access(map);
    }

    /**
     * Returns a Collection of URI strings of referrers of maprefUri that are
     * resources of referrerUri.  The result will also include maprefUri if it
     * is a direct resource of referrerUri.
     * @param maprefUri
     * @param referrerUri
     * @return
     * @throws ResourceException
     */
    public Collection findIntermediateReferrers(final String maprefUri, final String referrerUri) throws ResourceException {
        try {
            final Instance inst = map.getInstance(Utility.instanceRef(maprefUri));
            final Collection refs = inst.getReferers();
            final HashSet found = new HashSet();
            for (Iterator i = refs.iterator(); i.hasNext();) {
                final Instance resinst = (Instance) i.next();
                final Collection subres = resinst.getReferers();
                if(referrerUri.equals(resinst.getMaprefUri())){
                    found.add(maprefUri);
                    continue;
                }
                for (Iterator j = subres.iterator(); j.hasNext();) {
                    final Instance instance = (Instance) j.next();
                    if (referrerUri.equals(instance.getMaprefUri())) {
                        found.add(resinst.getMaprefUri());
                        break;
                    }

                }
            }
            return found;
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Returns a Collection of URI strings of resources of maprefUri that are referrers of resourceUri.  The result will
     * also include maprefUri if it is a direct referrer of resourceUri.
     *
     * @param maprefUri
     * @param resourceUri
     *
     * @return
     *
     * @throws ResourceException
     */
    public Collection findIntermediateResources(final String maprefUri, final String resourceUri) throws ResourceException{
        try {
            final Instance inst = map.getInstance(Utility.instanceRef(maprefUri));
            final Collection refs = inst.getResources();
            final HashSet found = new HashSet();
            for (Iterator i = refs.iterator(); i.hasNext();) {
                final Instance resinst = (Instance) i.next();
                final Collection subres = resinst.getResources();
                if (resourceUri.equals(resinst.getMaprefUri())) {
                    found.add(maprefUri);
                    continue;
                }
                for (Iterator j = subres.iterator(); j.hasNext();) {
                    final Instance instance = (Instance) j.next();
                    if (resourceUri.equals(instance.getMaprefUri())) {
                        found.add(resinst.getMaprefUri());
                        break;
                    }

                }
            }
            return found;
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Create and return a Collection of QueryFilter instances, as specified in the input bean's properties queryKey
     * and queryValue, and the list of given key-&gt;rdf property mappings.
     * @param input input bean
     * @param propmap map of key to {@link Property} instances
     * @return collection of filters, or null if queryKey/queryValue is null or blank
     * @throws ResourceException if queryKey is unknown and not in the propmap
     */
    private Collection getFilters(final Bean input, final Map propmap) throws ResourceException {
        final ArrayList filters = new ArrayList();
        final String queryKey = input.getQueryKey();
        final String queryValue = input.getQueryValue();
        log.debug("queryKey: " + queryKey + ", queryValue: " + queryValue);
        if (null == queryKey || null == queryValue || "".equals(queryKey.trim())
            || "".equals(queryValue.trim())) {
            return null;
        }
        if (queryKey.equals("any")) {
            filters.add(Filters.propertyValueFilter("?propUri", queryValue, false, true, true));
        } else if ("name".equals(queryKey)) {
            filters.add(Filters.propertyValueFilter(RDFS.label, queryValue, false, true, true));
        } else if ("description".equals(queryKey)) {
            filters.add(Filters.propertyValueFilter(RDFS.comment, queryValue, false, true, true));
        } else if ("tag".equals(queryKey)) {
            filters.add(Filters.tagFilter( queryValue));
        }else if(propmap.containsKey(queryKey)) {
            final Property prop = (Property) propmap.get(queryKey);
            filters.add(Filters.propertyValueFilter(prop, queryValue, false, true, true));
        } else {
            throw new ResourceException("Unknown query: " + queryKey);
        }
        log.debug("returning filters: " + filters);
        return filters;
    }

    public static final HashMap NODE_FILTER_KEYS=new HashMap();
    static {
        NODE_FILTER_KEYS.put("hostname", Types.hostname);
        NODE_FILTER_KEYS.put("ctl-base", Types.ctl_base);
        NODE_FILTER_KEYS.put("ctl-home", Types.ctl_home);
        NODE_FILTER_KEYS.put("ctl-username", Types.ctl_username);
        NODE_FILTER_KEYS.put("os-name", Types.os_name);
        NODE_FILTER_KEYS.put("os-family", Types.os_family);
        NODE_FILTER_KEYS.put("os-arch", Types.os_arch);
        NODE_FILTER_KEYS.put("os-version", Types.os_version);
    }
    public static final HashMap DEP_FILTER_KEYS=new HashMap();
    static {
        DEP_FILTER_KEYS.put("deployment-basedir", Types.deployment_basedir);
        DEP_FILTER_KEYS.put("deployment-install-root", Types.deployment_install_root);
//        DEP_FILTER_KEYS.put("deployment-runlevel", Types.deployment_runlevel);
        DEP_FILTER_KEYS.put("deployment-startup-rank", Types.deployment_startup_rank);
    }
    public static final HashMap PACKAGE_FILTER_KEYS=new HashMap();
    static {
        PACKAGE_FILTER_KEYS.put("filename", Types.package_filename);
        PACKAGE_FILTER_KEYS.put("filetype", Types.package_filetype);
        PACKAGE_FILTER_KEYS.put("base", Types.package_base);
        PACKAGE_FILTER_KEYS.put("repo-url", Types.package_repo_url);
        PACKAGE_FILTER_KEYS.put("version", Types.package_version);
        PACKAGE_FILTER_KEYS.put("release", Types.package_release);
        PACKAGE_FILTER_KEYS.put("release-tag", Types.package_release_tag);
        PACKAGE_FILTER_KEYS.put("buildtime", Types.package_buildtime);
        PACKAGE_FILTER_KEYS.put("arch", Types.package_arch);
        PACKAGE_FILTER_KEYS.put("install-rank", Types.package_install_rank);
        PACKAGE_FILTER_KEYS.put("install-root", Types.package_install_root);
        PACKAGE_FILTER_KEYS.put("restart", Types.package_restart);
        PACKAGE_FILTER_KEYS.put("vendor", Types.package_vendor);
    }
    /**
     * Queries the map for Nodes and associated Packages and Services.  Sets the
     * summaryNodes, nodeSummaryMap and summaryLogsMap properties of the input bean.
     * @param input
     * @throws ResourceException
     * @throws DepoException
     */
    public void getNodesSummary(final Bean input) throws ResourceException, DepoException {

        final HashMap allnodes = new HashMap();
        final HashMap entcache = new HashMap();
        HashMap type2orders = new HashMap();
        final ExtMap map = MetadataFacility.instance().getProject(project);
        Cls nodeCls = map.getCls(map.getTypeURI("Node"));
        Collection inst = map.getInstances(nodeCls, getFilters(input, NODE_FILTER_KEYS));
        for (Iterator i = inst.iterator(); i.hasNext();) {
            Instance nodeInst = (Instance) i.next();
            String nodeuri = nodeInst.getMaprefUri();
            if (null == allnodes.get(nodeuri)) {
                allnodes.put(nodeuri, new HashMap());
            }
            cacheEntity(entcache, map, nodeInst, true);
            final HashMap nodedet = (HashMap) allnodes.get(nodeuri);
            if (null == nodedet.get("deployments")) {
                nodedet.put("deployments", new HashSet());
            }
            if (null == nodedet.get("packages")) {
                nodedet.put("packages", new HashSet());
            }
            if (null == nodedet.get("direct")) {
                nodedet.put("direct", new HashSet());
            }

            Collection rescol = nodeInst.getResources();
            for (Iterator j = rescol.iterator(); j.hasNext();) {
                Instance nres = (Instance) j.next();
                final Cls nresCls = nres.getType();
                if (!type2orders.containsKey(nresCls)) {
                    type2orders.put(nresCls, nres.getOrder());
                }
                final Cls nresOrder = (Cls) type2orders.get(nresCls);
                // Filter out Node and Setting objects as a precaution.
                if("Package".equals(nresOrder.getName())){
                    final HashSet pkgs = (HashSet) nodedet.get("packages");
                    pkgs.add(nres.getMaprefUri());
                    cacheEntity(entcache, map,nres, false);
                }else if (!nresOrder.getName().equals("Node")
                    && !nresOrder.getName().equals("Setting")) {
                    final HashSet deploys = (HashSet) nodedet.get("deployments");
                    deploys.add(nres.getMaprefUri());
                    cacheEntity(entcache, map,nres, false);
                }
            }
        }

        input.setEntityMap(entcache);
        input.setProject(project);
        final Collection sumnodes = Mapper.map(new Mapper() {

            public Object map(final Object a) {
                return entcache.get(a);
            }
        }, allnodes.keySet());

//        configureSummaryLogs(input, allnodes.keySet(), 5, 0);

        input.setSummaryEntities(com.networkgps.itnav.instances.Access.sortedBeanList(sumnodes));
        input.setEntitySummaryMap(allnodes);
    }
    /**
     * Queries the map for Nodes and associated Packages and Services.  Sets the
     * summaryNodes, nodeSummaryMap and summaryLogsMap properties of the input bean.
     * @param input
     * @throws ResourceException
     * @throws DepoException
     * @deprecated 
     */
    public void getNodesSummary2(final Bean input) throws ResourceException, DepoException {
        final QueryEngine qe = QueryEngineService.forProject(project);

        final HashMap allnodes = new HashMap();
        final HashMap entcache = new HashMap();
        try {
            final String PKG_KEY = "pkgs";
            final String DEP_KEY = "deps";
            final String MED_KEY = "meds";

            //TODO: Query service should be changed to use SPARQL, reducing this to one query
            final Query baseQuery = QParser.parse("order:<Node>");
            final Query depQuery = QParser.parse("order:<Node>\n"
                                           + "services:" + DEP_KEY + "{\n"
                                           + "}");
            final Query pkgs1Query = QParser.parse("order:<Node>\n"
                                           + "packages:" + PKG_KEY + "{\n"
                                           + "}");
            final Query pkgsQuery = QParser.parse("order:<Node>\n"
                                            + "services:" + DEP_KEY + "{\n"
                                            + "packages:" + PKG_KEY + "{\n"
                                            + "}\n"
                                            + "}");
//            final Query medsQuery = QParser.parse("order:<Node>\n"
//                                             + "mediators:" + MED_KEY + "{\n"
//                                             + "}");

            final ArrayList results = new ArrayList(qe.processQuery(baseQuery));
            results.addAll(qe.processQuery(depQuery));
            results.addAll(qe.processQuery(pkgs1Query));
            results.addAll(qe.processQuery(pkgsQuery));
//            results.addAll(qe.processQuery(medsQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final java.util.Map resset = (java.util.Map) i.next();
                final String nodeuri = (String) resset.get("default");
                final String pkguri = (String) resset.get(PKG_KEY);
                final String depuri = (String) resset.get(DEP_KEY);
//                final String meduri = (String) resset.get(MED_KEY);
                if (null == entcache.get(nodeuri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(nodeuri));
                    entcache.put(nodeuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));

                }
                if (null != pkguri && null == entcache.get(pkguri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(pkguri));
                    entcache.put(pkguri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                if (null != depuri && null == entcache.get(depuri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(depuri));
                    entcache.put(depuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
//                if (null != meduri && null == entcache.get(meduri)) {
//
//                    final Instance in = map.getInstance(Utility.instanceRef(meduri));
//                    entcache.put(meduri,
//                                 com.networkgps.itnav.instances.Access.getInstance(map,
//                                                                                   in,
//                                                                                   project,
//                                                                                   new com.networkgps.itnav.instances.Bean(),
//                                                                                   true));
//                }
                if (null == allnodes.get(nodeuri)) {
                    allnodes.put(nodeuri, new HashMap());
                }
                final HashMap nodedet = (HashMap) allnodes.get(nodeuri);
                if (null == nodedet.get("services")) {
                    nodedet.put("services", new HashSet());
                }
                if (null == nodedet.get("packages")) {
                    nodedet.put("packages", new HashSet());
                }
                if (null == nodedet.get("mediators")) {
                    nodedet.put("mediators", new HashSet());
                }
                if(null == nodedet.get("direct")){
                    nodedet.put("direct",new HashSet());
                }
                if(null==nodedet.get("indirect")){
                    nodedet.put("indirect", new HashMap());
                }
                if (null != pkguri && null != depuri) {
                    //mark packages that are related through a service
                    final HashMap indirects = (HashMap) nodedet.get("indirect");
                    if(null== indirects.get(pkguri)){
                        indirects.put(pkguri, new HashSet());
                    }
                    final HashSet deplist = (HashSet) indirects.get(pkguri);
                    deplist.add(depuri);
                    log.debug("Found indirect relationship, pkg: " + pkguri + ", dep: " + depuri);
                } else if (null != pkguri ) {
                    //remember packages that are directly related
                    final HashSet direct = (HashSet) nodedet.get("direct");
                    direct.add(pkguri);
                }
                if ( null != depuri) {
                    final HashSet direct = (HashSet) nodedet.get("direct");
                    direct.add(depuri);
                }
                if (null != depuri) {
                    final HashSet deps = (HashSet) nodedet.get("services");
                    deps.add(depuri);
                }
                if (null != pkguri) {
                    final HashSet pkgs = (HashSet) nodedet.get("packages");
                    pkgs.add(pkguri);
                }
//                if (null != meduri) {
//                    final HashSet pkgs = (HashSet) nodedet.get("mediators");
//                    pkgs.add(meduri);
//                    final HashSet direct = (HashSet) nodedet.get("direct");
//                    direct.add(meduri);
//                }
            }
            input.setEntityMap(entcache);
            input.setProject(project);
            final Collection sumnodes = Mapper.map(new Mapper() {

                public Object map(final Object a) {
                    return entcache.get(a);
                }
            }, allnodes.keySet());
            final HashMap logsMap = reportAccess.getSummaryLogsMap(allnodes.keySet(), 5);


            input.setSummaryNodes(com.networkgps.itnav.instances.Access.sortedBeanList(sumnodes));
            input.setNodeSummaryMap(allnodes);
            input.setSummaryLogsMap(logsMap);

        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (IOException e) {
            throw new ResourceException(e);
        } catch (ReportsQueryException e) {
            throw new ResourceException(e);
        }
    }


    /**
     * Queries the map for Nodes and associated Packages and Services.  Sets the summaryNodes, nodeSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getUpdatersSummary(final Bean input) throws ResourceException, DepoException {
        HashMap refOrders = new HashMap();
        refOrders.put("Node", "nodes");
        getSummaryForType(input, "Updater", null, refOrders, DEP_FILTER_KEYS);
    }
    /**
     * Queries the map for Nodes and associated Packages and Services.  Sets the summaryNodes, nodeSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getServicesSummary(final Bean input) throws ResourceException, DepoException {
        HashMap refOrders = new HashMap();
        refOrders.put("Node", "nodes");
        HashMap resOrders = new HashMap();
        resOrders.put("Package", "packages");
        getSummaryForType(input,"Service",resOrders,refOrders, DEP_FILTER_KEYS);
    }
    /**
     * Queries the map for Nodes and associated Packages and Services.  Sets the summaryNodes, nodeSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getSitesSummary(final Bean input) throws ResourceException, DepoException {
        getSummaryForType(input,"Site",null,null, DEP_FILTER_KEYS);
    }

    /**
     * Generic method for getting summary information for a particular resource type.
     * iterates through the entities of the given type, and retrieves resources and referrers that are of
     * the specified orders.  resOrders parameter is a map of orderName-&gt; key, such as "Service"-&gt;"services".  The
     * returned map has the structure:
     * <pre>
     *  uri -&gt; [Map:  key -> Set ]
     *</pre>
     * Where each "key" is as specified in resOrders or refOrders, and the Set is a collection of uri's of the
     * resources/referrers of the particular order specified.
     *
     * @param filterParamsMap
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public Map getSummaryForType(final Bean input,
                                 final String typename,
                                 final Map resOrders,
                                 final Map refOrders, final HashMap filterParamsMap) throws ResourceException, DepoException {


        final HashMap allents = new HashMap();
        final HashMap entcache = new HashMap();
        HashMap type2orders = new HashMap();
        final ExtMap map = MetadataFacility.instance().getProject(project);
        Cls nodeCls = map.getCls(map.getTypeURI(typename));
        Collection inst = map.getInstances(nodeCls,getFilters(input, filterParamsMap));
        for (Iterator i = inst.iterator(); i.hasNext();) {
            Instance entInst = (Instance) i.next();
            String enturi = entInst.getMaprefUri();
            if (null == allents.get(enturi)) {
                allents.put(enturi, new HashMap());
            }
            cacheEntity(entcache, map, entInst, true);
            final HashMap pkgdet = (HashMap) allents.get(enturi);
            
            if (null == pkgdet.get("direct")) {
                pkgdet.put("direct", new HashSet());
            }
            if(null!=resOrders && resOrders.size()>0){
                Collection rescol = entInst.getResources();
                for (Iterator k = resOrders.keySet().iterator(); k.hasNext();) {
                    String ordName = (String) k.next();
                    String ordKey = (String) resOrders.get(ordName);
                    if (null == pkgdet.get(ordKey)) {
                        pkgdet.put(ordKey, new HashSet());
                    }
                }
                for (Iterator j = rescol.iterator(); j.hasNext();) {
                    Instance nres = (Instance) j.next();
                    final Cls nresCls = nres.getType();
                    if (!type2orders.containsKey(nresCls)) {
                        type2orders.put(nresCls, nres.getOrder());
                    }
                    final Cls nresOrder = (Cls) type2orders.get(nresCls);
                    // Filter out Node and Setting objects as a precaution.
                    for (Iterator k = resOrders.keySet().iterator(); k.hasNext();) {
                        String ordName = (String) k.next();
                        String ordKey = (String) resOrders.get(ordName);

                        final HashSet ordEnts = (HashSet) pkgdet.get(ordKey);
                        if (ordName.equals(nresOrder.getName())) {
                            ordEnts.add(nres.getMaprefUri());
                            cacheEntity(entcache, map, nres, false);
                        }

                    }
                }
            }
            if(null!=refOrders && refOrders.size()>0){
                Collection rescol = entInst.getReferers();
                for (Iterator k = refOrders.keySet().iterator(); k.hasNext();) {
                    String ordName = (String) k.next();
                    String ordKey = (String) refOrders.get(ordName);
                    if (null == pkgdet.get(ordKey)) {
                        pkgdet.put(ordKey, new HashSet());
                    }
                }
                for (Iterator j = rescol.iterator(); j.hasNext();) {
                    Instance nres = (Instance) j.next();
                    final Cls nresCls = nres.getType();
                    if (!type2orders.containsKey(nresCls)) {
                        type2orders.put(nresCls, nres.getOrder());
                    }
                    final Cls nresOrder = (Cls) type2orders.get(nresCls);
                    // Filter out Node and Setting objects as a precaution.
                    for(Iterator k = refOrders.keySet().iterator();k.hasNext();) {
                        String ordName = (String) k.next();
                        String ordKey = (String) refOrders.get(ordName);

                        final HashSet ordEnts = (HashSet) pkgdet.get(ordKey);
                        if(ordName.equals(nresOrder.getName())){
                            ordEnts.add(nres.getMaprefUri());
                            cacheEntity(entcache, map, nres, false);
                        }

                    }
                }
            }
        }

        input.setEntityMap(entcache);
        input.setProject(project);
        final Collection suments = Mapper.map(new Mapper() {

            public Object map(final Object a) {
                return entcache.get(a);
            }
        }, allents.keySet());

        try {
            final HashMap logsMap = reportAccess.getSummaryLogsMap(allents.keySet(), 5);
            input.setSummaryLogsMap(logsMap);
        } catch (IOException e) {
            throw new ResourceException(e);
        } catch (ReportsQueryException e) {
            throw new ResourceException(e);
        }

        input.setSummaryEntities(com.networkgps.itnav.instances.Access.sortedBeanList(suments));
        input.setEntitySummaryMap(allents);
        return allents;
    }

    /**
     * Queries the map for Services and associated Packages and Nodes.  Sets the summaryServices, serviceSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getServicesSummary2(final Bean input) throws ResourceException, DepoException {
        final QueryEngine qe = QueryEngineService.forProject(project);

        final HashMap alldeps = new HashMap();
        final HashMap entcache = new HashMap();
        try {
            final String PKG_KEY = "pkgs";
            final String MED_KEY = "meds";
            final String NOD_KEY = "nods";

            final Query baseQuery = QParser.parse("order:<Service>");
            final Query depQuery = QParser.parse("order:<Service>\n"
                                           + "packages:" + PKG_KEY + "{\n"
                                           + "}");
            final Query nodeQuery = QParser.parse("order:<Service>\n"
                                            + "resources:-" + NOD_KEY + "{\n"
                                            + "order:<Node>\n"
                                            + "}");
            final Query medQuery = QParser.parse("order:<Service>\n"
                                            + "resources:-" + MED_KEY + "{\n"
                                            + "order:<Mediator>\n"
                                            + "}");
            final ArrayList results = new ArrayList(qe.processQuery(baseQuery));
            results.addAll(qe.processQuery(depQuery));
            results.addAll(qe.processQuery(nodeQuery));
            results.addAll(qe.processQuery(medQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final java.util.Map resset = (java.util.Map) i.next();
                final String nodeuri = (String) resset.get(NOD_KEY);
                final String pkguri = (String) resset.get(PKG_KEY);
                final String meduri = (String) resset.get(MED_KEY);
                final String depuri = (String) resset.get("default");
                if (null != nodeuri && null == entcache.get(nodeuri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(nodeuri));
                    entcache.put(nodeuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));

                }
                if (null != pkguri && null == entcache.get(pkguri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(pkguri));
                    entcache.put(pkguri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                if (null != depuri && null == entcache.get(depuri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(depuri));
                    entcache.put(depuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                if (null != meduri && null == entcache.get(meduri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(meduri));
                    entcache.put(meduri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                //
                //Note: there are no indirect resources or referrers for Services.
                //
                if (null == alldeps.get(depuri)) {
                    alldeps.put(depuri, new HashMap());
                }
                final HashMap depdet = (HashMap) alldeps.get(depuri);
                if (null == depdet.get("packages")) {
                    depdet.put("packages", new HashSet());
                }
                if (null == depdet.get("nodes")) {
                    depdet.put("nodes", new HashSet());
                }
                if (null == depdet.get("mediators")) {
                    depdet.put("mediators", new HashSet());
                }
                if (null != pkguri) {
                    final HashSet deps = (HashSet) depdet.get("packages");
                    deps.add(pkguri);
                }
                if (null != nodeuri) {
                    final HashSet nods = (HashSet) depdet.get("nodes");
                    nods.add(nodeuri);
                }
                if (null != meduri) {
                    final HashSet nods = (HashSet) depdet.get("mediators");
                    nods.add(meduri);
                }
            }
            input.setEntityMap(entcache);
            input.setProject(project);
            final Collection sumnodes = Mapper.map(new Mapper() {

                public Object map(final Object a) {
                    return entcache.get(a);
                }
            }, alldeps.keySet());
            final HashMap logsMap = reportAccess.getSummaryLogsMap(alldeps.keySet(), 5);


            input.setSummaryServices(com.networkgps.itnav.instances.Access.sortedBeanList(sumnodes));
            input.setServiceSummaryMap(alldeps);
            input.setSummaryLogsMap(logsMap);

        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (IOException e) {
            throw new ResourceException(e);
        } catch (ReportsQueryException e) {
            throw new ResourceException(e);
        }
    }


    /**
     * Queries the map for Services and associated Packages and Nodes.  Sets the summaryServices, serviceSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getMediatorsSummary(final Bean input) throws ResourceException, DepoException {
        final QueryEngine qe = QueryEngineService.forProject(project);

        final HashMap allfound = new HashMap();
        final HashMap entcache = new HashMap();
        try {
            final String SVC_KEY = "servs";
            final String NOD_KEY = "nods";

            final Query baseQuery = QParser.parse("order:<Mediator>");
            final Query depQuery = QParser.parse("order:<Mediator>\n"
                                           + "services:" + SVC_KEY + "{\n"
                                           + "}");
            final Query nodeQuery = QParser.parse("order:<Mediator>\n"
                                            + "resources:-" + NOD_KEY + "{\n"
                                            + "order:<Node>\n"
                                            + "}");
            final ArrayList results = new ArrayList(qe.processQuery(baseQuery));
            results.addAll(qe.processQuery(depQuery));
            results.addAll(qe.processQuery(nodeQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final java.util.Map resset = (java.util.Map) i.next();
                final String nodeuri = (String) resset.get(NOD_KEY);
                final String svcuri = (String) resset.get(SVC_KEY);
                final String meduri = (String) resset.get("default");
                if (null != nodeuri && null == entcache.get(nodeuri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(nodeuri));
                    entcache.put(nodeuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));

                }
                if (null != meduri && null == entcache.get(meduri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(meduri));
                    entcache.put(meduri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                if (null != svcuri && null == entcache.get(svcuri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(svcuri));
                    entcache.put(svcuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                //
                //Note: there are no indirect resources or referrers for Services.
                //
                if (null == allfound.get(meduri)) {
                    allfound.put(meduri, new HashMap());
                }
                final HashMap depdet = (HashMap) allfound.get(meduri);
                final String servicesResultKey = "services";
                if (null == depdet.get(servicesResultKey)) {
                    depdet.put(servicesResultKey, new HashSet());
                }
                final String nodesResultKey = "nodes";
                if (null == depdet.get(nodesResultKey)) {
                    depdet.put(nodesResultKey, new HashSet());
                }
                if (null != svcuri) {
                    final HashSet deps = (HashSet) depdet.get(servicesResultKey);
                    deps.add(svcuri);
                }
                if (null != nodeuri) {
                    final HashSet nods = (HashSet) depdet.get(nodesResultKey);
                    nods.add(nodeuri);
                }
            }
            input.setEntityMap(entcache);
            input.setProject(project);
            final Collection summed = Mapper.map(new Mapper() {

                public Object map(final Object a) {
                    return entcache.get(a);
                }
            }, allfound.keySet());
            final HashMap logsMap = reportAccess.getSummaryLogsMap(allfound.keySet(), 5);


            input.setSummaryMediators(com.networkgps.itnav.instances.Access.sortedBeanList(summed));
            input.setMediatorSummaryMap(allfound);
            input.setSummaryLogsMap(logsMap);

        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (IOException e) {
            throw new ResourceException(e);
        } catch (ReportsQueryException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Sets the properties: entityMap, summaryServices, summaryNodes, summaryPackages, and summaryMediators
     * by querying for all instances of the appropriate orders.
     * @param input
     * @throws ResourceException
     * @throws DepoException
     */
    public void getOperationsObjectsSummary(final Bean input) throws ResourceException, DepoException{
        final QueryEngine qe = QueryEngineService.forProject(project);

        final HashMap entcache = new HashMap();
        try {

            final Query pkgQuery = QParser.parse("order:<Package>");
            final Query nodeQuery = QParser.parse("order:<Node>");
            final Query servQuery = QParser.parse("order:<Service>");
            final Query medQuery = QParser.parse("order:<Mediator>");
            final ArrayList pkgs= new ArrayList();
            final ArrayList nodes = new ArrayList();
            final ArrayList services = new ArrayList();
            final ArrayList mediators = new ArrayList();

            ArrayList results = new ArrayList(qe.processQuery(pkgQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final Map map1 = (Map) i.next();
                final String uri = (String) map1.get("default");
                if(null!=uri && !entcache.containsKey(uri)){
                    final Instance in = map.getInstance(Utility.instanceRef(uri));
                    entcache.put(uri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                pkgs.add(uri);
            }
            results = new ArrayList(qe.processQuery(nodeQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final Map map1 = (Map) i.next();
                final String uri = (String) map1.get("default");
                if (null != uri && !entcache.containsKey(uri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(uri));
                    entcache.put(uri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                nodes.add(uri);
            }
            results = new ArrayList(qe.processQuery(servQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final Map map1 = (Map) i.next();
                final String uri = (String) map1.get("default");
                if (null != uri && !entcache.containsKey(uri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(uri));
                    entcache.put(uri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                services.add(uri);
            }
            results = new ArrayList(qe.processQuery(medQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final Map map1 = (Map) i.next();
                final String uri = (String) map1.get("default");
                if (null != uri && !entcache.containsKey(uri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(uri));
                    entcache.put(uri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                mediators.add(uri);
            }

            input.setEntityMap(entcache);
            input.setSummaryNodes(nodes);
            input.setSummaryPackages(pkgs);
            input.setSummaryServices(services);
            input.setSummaryMediators(mediators);


        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }


    /**
     * Queries the map for Nodes and associated Packages and Services.  Sets the summaryNodes, nodeSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getPackagesSummary(final Bean input) throws ResourceException, DepoException {

        final HashMap allpkgs = new HashMap();
        final HashMap entcache = new HashMap();
        HashMap type2orders = new HashMap();
        final ExtMap map = MetadataFacility.instance().getProject(project);
        Cls nodeCls = map.getCls(map.getTypeURI("Package"));
        Collection inst = map.getInstances(nodeCls, getFilters(input, PACKAGE_FILTER_KEYS));
        for (Iterator i = inst.iterator(); i.hasNext();) {
            Instance pkgInst = (Instance) i.next();
            String pkguri = pkgInst.getMaprefUri();
            if (null == allpkgs.get(pkguri)) {
                allpkgs.put(pkguri, new HashMap());
            }
            cacheEntity(entcache, map, pkgInst, true);
            final HashMap pkgdet = (HashMap) allpkgs.get(pkguri);
            if (null == pkgdet.get("deployments")) {
                pkgdet.put("deployments", new HashSet());
            }
            if (null == pkgdet.get("nodes")) {
                pkgdet.put("nodes", new HashSet());
            }
            if (null == pkgdet.get("direct")) {
                pkgdet.put("direct", new HashSet());
            }

            Collection rescol = pkgInst.getReferers();
            for (Iterator j = rescol.iterator(); j.hasNext();) {
                Instance nres = (Instance) j.next();
                final Cls nresCls = nres.getType();
                if (!type2orders.containsKey(nresCls)) {
                    type2orders.put(nresCls, nres.getOrder());
                }
                final Cls nresOrder = (Cls) type2orders.get(nresCls);
                // Filter out Node and Setting objects as a precaution.
                if ("Node".equals(nresOrder.getName())) {
                    final HashSet pkgs = (HashSet) pkgdet.get("nodes");
                    pkgs.add(nres.getMaprefUri());
                    cacheEntity(entcache, map,nres, false);
                } else if (!nresOrder.getName().equals("Node") && !nresOrder.getName().equals("Setting")) {
                    final HashSet deploys = (HashSet) pkgdet.get("deployments");
                    deploys.add(nres.getMaprefUri());
                    cacheEntity(entcache, map,nres, false);
                    //now find all referers for the deployment and add any other nodes
                    Collection refrefs = nres.getReferers();
                    for (Iterator k = refrefs.iterator(); k.hasNext();) {
                        Instance refref = (Instance) k.next();
                        final Cls nresCls2 = nres.getType();
                        if (!type2orders.containsKey(nresCls2)) {
                            type2orders.put(nresCls2, nres.getOrder());
                        }
                        final Cls nresOrder2 = (Cls) type2orders.get(nresCls2);
                        if ("Node".equals(nresOrder2.getName())) {
                            final HashSet pkgs = (HashSet) pkgdet.get("nodes");
                            pkgs.add(refref.getMaprefUri());
                            cacheEntity(entcache, map,refref, false);
                        }
                    }
                }
            }
        }

        input.setEntityMap(entcache);
        input.setProject(project);
        final Collection sumnodes = Mapper.map(new Mapper() {

            public Object map(final Object a) {
                return entcache.get(a);
            }
        }, allpkgs.keySet());

//        configureSummaryLogs(input, allpkgs.keySet(), 5, 0);

        input.setSummaryEntities(com.networkgps.itnav.instances.Access.sortedBeanList(sumnodes));
        input.setEntitySummaryMap(allpkgs);
    }

    /**
     * Queries the map for Nodes and associated Packages and Services.  Sets the summaryNodes, nodeSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getBuilderSummary(final Bean input) throws ResourceException, DepoException {
        HashMap refOrders = new HashMap();
        refOrders.put("Node", "nodes");
        getSummaryForType(input, "Builder", null, refOrders, DEP_FILTER_KEYS);
    }

    private void cacheEntity(Map entcache, ExtMap map, Instance entity, final boolean loadBasic) throws ResourceException {
        if (null == entcache.get(entity.getMaprefUri())) {
            com.networkgps.itnav.instances.Bean bean = com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                                         entity,
                                                                                                         project,
                                                                                                         new com.networkgps.itnav.instances.Bean(),
                                                                                                         true);
            entcache.put(entity.getMaprefUri(), bean);
            if (loadBasic) {
                bean.getResourceEntity().loadBasic(map);
            }
        }
    }

    /**
     * Queries the map for Packages and associated Nodes and Services.  Sets the summaryPackages, packageSummaryMap and
     * summaryLogsMap properties of the input bean.
     *
     * @param input
     *
     * @throws ResourceException
     * @throws DepoException
     */
    public void getPackagesSummary2(final Bean input) throws ResourceException, DepoException {
        final QueryEngine qe = QueryEngineService.forProject(project);

        final HashMap allpkgs = new HashMap();
        final HashMap entcache = new HashMap();
        try {
            final String DEP_KEY = "deps";
            final String NOD_KEY = "nods";

            final Query baseQuery = QParser.parse("order:<Package>");
            final Query depQuery = QParser.parse("order:<Package>\n"
                                           + "resources:-" + DEP_KEY + "{\n"
                                           + "order:<Service>\n"
                                           + "}");
            final Query node2Query = QParser.parse("order:<Package>\n"
                                           + "resources:-" + NOD_KEY + "{\n"
                                           + "order:<Node>\n"
                                           + "}");
            final Query nodeQuery = QParser.parse("order:<Package>\n"
                                            + "resources:-" + DEP_KEY + "{\n"
                                            + "order:<Service>\n"
                                            + "resources:-" + NOD_KEY + "{\n"
                                            + "order:<Node>\n"
                                            + "}\n"
                                            + "}");
            final ArrayList results = new ArrayList(qe.processQuery(baseQuery));
            results.addAll(qe.processQuery(depQuery));
            results.addAll(qe.processQuery(node2Query));
            results.addAll(qe.processQuery(nodeQuery));
            for (Iterator i = results.iterator(); i.hasNext();) {
                final java.util.Map resset = (java.util.Map) i.next();
                final String nodeuri = (String) resset.get(NOD_KEY);
                final String pkguri = (String) resset.get("default");
                final String depuri = (String) resset.get(DEP_KEY);
                if (null != nodeuri && null == entcache.get(nodeuri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(nodeuri));
                    entcache.put(nodeuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));

                }
                if (null != pkguri && null == entcache.get(pkguri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(pkguri));
                    entcache.put(pkguri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                if (null != depuri && null == entcache.get(depuri)) {

                    final Instance in = map.getInstance(Utility.instanceRef(depuri));
                    entcache.put(depuri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
                if (null == allpkgs.get(pkguri)) {
                    allpkgs.put(pkguri, new HashMap());
                }
                final HashMap pkgdet = (HashMap) allpkgs.get(pkguri);
                if (null == pkgdet.get("services")) {
                    pkgdet.put("services", new HashSet());
                }
                if (null == pkgdet.get("nodes")) {
                    pkgdet.put("nodes", new HashSet());
                }

                if (null == pkgdet.get("direct")) {
                    pkgdet.put("direct", new HashSet());
                }
                if (null == pkgdet.get("indirect")) {
                    pkgdet.put("indirect", new HashMap());
                }
                if (null != nodeuri && null != depuri) {
                    //mark packages that are related through a service
                    final HashMap indirects = (HashMap) pkgdet.get("indirect");
                    if (null == indirects.get(nodeuri)) {
                        indirects.put(nodeuri, new HashSet());
                    }
                    final HashSet deplist = (HashSet) indirects.get(nodeuri);
                    deplist.add(depuri);
                    log.debug("Found indirect relationship, node: " + nodeuri + ", dep: " + depuri);
                } else if (null != nodeuri) {
                    //remember packages that are directly related
                    final HashSet direct = (HashSet) pkgdet.get("direct");
                    direct.add(nodeuri);
                }
                if (null != depuri) {
                    final HashSet direct = (HashSet) pkgdet.get("direct");
                    direct.add(depuri);
                }

                if (null != depuri) {
                    final HashSet deps = (HashSet) pkgdet.get("services");
                    deps.add(depuri);
                }
                if (null != nodeuri) {
                    final HashSet nods = (HashSet) pkgdet.get("nodes");
                    nods.add(nodeuri);
                }
            }
            input.setEntityMap(entcache);
            input.setProject(project);
            final Collection sumnodes = Mapper.map(new Mapper() {

                public Object map(final Object a) {
                    return entcache.get(a);
                }
            }, allpkgs.keySet());
            final HashMap logsMap = reportAccess.getSummaryLogsMap(allpkgs.keySet(), 5);


            input.setSummaryPackages(com.networkgps.itnav.instances.Access.sortedBeanList(sumnodes));
            input.setPackageSummaryMap(allpkgs);
            input.setSummaryLogsMap(logsMap);

        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (IOException e) {
            throw new ResourceException(e);
        } catch (ReportsQueryException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Queries for all etities in the map of a certain type, and fills the entityMap and summaryNodes properties of the input bean.
     *
     * @param input
     *
     * @throws DepoException
     * @throws ResourceException
     */
    public void fillObjectList(final Bean input, final String typeName) throws DepoException, ResourceException {

        final HashMap entities = new HashMap();
        Cls entCls = map.getCls(map.getTypeURI(typeName));
        Collection inst = map.getInstances(entCls);
        for (Iterator i = inst.iterator(); i.hasNext();) {
            final Instance ent = (Instance) i.next();
            cacheEntity(entities, map, ent, false);
        }

        input.setEntityMap(entities);
        final Collection suments = Mapper.map(new Mapper() {

            public Object map(final Object a) {
                return entities.get(((Instance)a).getMaprefUri());
            }
        }, inst);
        input.setSummaryEntities(com.networkgps.itnav.instances.Access.sortedBeanList(suments));

    }
    /**
     * Queries for all nodes in the map, and fills the entityMap and summaryNodes
     * properties of the input bean.
     * @param input
     * @throws DepoException
     * @throws ResourceException
     */
    public void fillNodeList(final Bean input) throws DepoException, ResourceException {

        Map entities = input.getEntityMap();
        if(null==entities){
            entities = new HashMap();
        }
        final Collection result = getListForQuery("order:<Node>", entities);
        input.setEntityMap(entities);
        input.setSummaryNodes(result);

    }

    /**
     * Queries for all packages in the map, and fills the entityMap and summaryPackages properties of the input bean.
     *
     * @param input
     *
     * @throws DepoException
     * @throws ResourceException
     */
    public void fillPackageList(final Bean input) throws DepoException, ResourceException {

        Map entities = input.getEntityMap();
        if (null == entities) {
            entities = new HashMap();
        }
        final Collection result = getListForQuery("order:<Package>", entities);
        input.setEntityMap(entities);
        input.setSummaryPackages(result);
    }

    /**
     * Queries for all services in the map, and fills the entityMap and summaryServices properties of the input bean.
     *
     * @param input
     *
     * @throws DepoException
     * @throws ResourceException
     */
    public void fillServiceList(final Bean input) throws DepoException, ResourceException {

        Map entities = input.getEntityMap();
        if (null == entities) {
            entities = new HashMap();
        }
        final Collection result = getListForQuery("order:<Service>", entities);
        input.setEntityMap(entities);
        input.setSummaryServices(result);
    }

    /**
     * Queries for all mediators in the map, and fills the entityMap and summaryMediators properties of the input bean.
     *
     * @param input
     *
     * @throws DepoException
     * @throws ResourceException
     */
    public void fillMediatorList(final Bean input) throws DepoException, ResourceException {

        Map entities = input.getEntityMap();
        if (null == entities) {
            entities = new HashMap();
        }
        final Collection result = getListForQuery("order:<Mediator>", entities);
        input.setEntityMap(entities);
        input.setSummaryMediators(result);
    }


    /**
     * Returns a collection of com.networkgps.itnav.instances.Bean instances, by
     * querying the map and using the result uris.
     * @param query
     * @param entities
     * @return
     * @throws DepoException
     * @throws ResourceException
     */
    private Collection getListForQuery(final String query, final Map entities) throws DepoException, ResourceException {
        final QueryEngine qe = QueryEngineService.forProject(project);

        try {

            final Query baseQuery = QParser.parse(query);
            final ArrayList results = new ArrayList(qe.processQuery(baseQuery));
            final ArrayList uris = new ArrayList();
            for (Iterator i = results.iterator(); i.hasNext();) {
                final Map map1 = (Map) i.next();
                final String uri = (String) map1.get("default");
                uris.add(uri);
                if(!entities.containsKey(uri)){
                    final Instance in = map.getInstance(Utility.instanceRef(uri));
                    entities.put(uri,
                                 com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                   in,
                                                                                   project,
                                                                                   new com.networkgps.itnav.instances.Bean(),
                                                                                   true));
                }
            }
            return uris;
        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Uses the selectedMaprefUris to create com.networkgps.itnav.instances.Bean instances,
     * filling the entityMap from the input Bean.
     * Returns a guess (based on the first URI seen) as to whether the entities are
     * "nodes", "packages" or "services", or null.
     * @param input
     * @return
     * @throws ResourceException
     */
    public String fillSelectedMaprefUris(final Bean input) throws ResourceException {
        Map entities = input.getEntityMap();
        if(null==entities){
            entities = new HashMap();
            input.setEntityMap(entities);

        }
        final String[] selectedMaprefs = input.getSelectedMaprefUris();
        if (null == selectedMaprefs || 0 == selectedMaprefs.length) {
            throw new IllegalArgumentException("selectedMaprefUris is empty or null");
        }
        String pickedcharacter=null;
        try {
            for (int i = 0; i < selectedMaprefs.length; i++) {
                final String uri = selectedMaprefs[i];
                if (!entities.containsKey(uri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(uri));

                    final com.networkgps.itnav.instances.Bean bean = com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                                                 in,
                                                                                                                 project,
                                                                                                                 new com.networkgps.itnav.instances.Bean(),
                                                                                                                 true);

                    if (null == pickedcharacter) {
                        if ("Node".equals(bean.getResourceOrder())){
                            pickedcharacter = "nodes";
                        }else if("Package".equals(bean.getResourceOrder())){
                            pickedcharacter = "packages";
                        }else if("Service".equals(bean.getResourceOrder())){
                            pickedcharacter = "services";
                        } else if ("Mediator".equals(bean.getResourceOrder())) {
                            pickedcharacter = "mediators";
                        }else{
                            pickedcharacter = "nodes";
                        }
                    }
                    entities.put(uri, bean);
                }
            }
            return pickedcharacter;
        } catch (DepoException e) {
            throw new ResourceException(e);
        }

    }

    /**
     * Uses the selectedMaprefUris to create com.networkgps.itnav.instances.Bean instances, filling the entityMap from
     * the input Bean. Returns a guess (based on the first URI seen) as to whether the entities are "nodes", "packages"
     * or "services", or null.
     *
     * @param input
     *
     * @return
     *
     * @throws ResourceException
     */
    public String fillChosenMaprefUris(final Bean input) throws ResourceException {
        Map entities = input.getEntityMap();
        if (null == entities) {
            entities = new HashMap();
            input.setEntityMap(entities);

        }
        final String[] maprefs = input.getChosenMaprefUris();
        if (null == maprefs || 0 == maprefs.length) {
            throw new IllegalArgumentException("selectedMaprefUris is empty or null");
        }
        String pickedcharacter = null;
        try {
            for (int i = 0; i < maprefs.length; i++) {
                final String uri = maprefs[i];
                if (!entities.containsKey(uri)) {
                    final Instance in = map.getInstance(Utility.instanceRef(uri));

                    final com.networkgps.itnav.instances.Bean bean = com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                                                 in,
                                                                                                                 project,
                                                                                                                 new com.networkgps.itnav.instances.Bean(),
                                                                                                                 true);

                    if (null == pickedcharacter) {
                        if ("Node".equals(bean.getResourceOrder())) {
                            pickedcharacter = "nodes";
                        } else if ("Package".equals(bean.getResourceOrder())) {
                            pickedcharacter = "packages";
                        } else if ("Deployment".equals(bean.getResourceOrder())) {
                            pickedcharacter = "services";
                        }
                    }
                    entities.put(uri, bean);
                }
            }
            return pickedcharacter;
        } catch (DepoException e) {
            throw new ResourceException(e);
        }

    }
    /**
     * Removes the chosenEntities as resources from all of the given entities
     *
     * @param entities       string[] of entity URIs to be the referrers
     * @param chosenEntities string[] of entity URIs to remove as resources.
     */
    public void removeChosenEntitiesAsResources(final String[] entities, final String[] chosenEntities) throws ResourceException{
        ResourceChangeSet changes = new ResourceChangeSet();
        try {
            final Collection resources = Utility.instanceRefMapper.apply(chosenEntities);
            final Collection resourcesList = Arrays.asList(chosenEntities);
            for (int i = 0; i < entities.length; i++) {
                final String uri = entities[i];
                final InstanceRef ref = Utility.instanceRef(uri);
                map.removeResources(ref, resources);
                changes.resourcesRemoved(uri, resourcesList);
                final Instance inst = map.getInstance(ref);

                ReportAgent.logObjectInfo(uri,
                                         map.getProject().getName(),
                                         map.getDeltaContext().getAuthor(),
                                         inst.getResourceName(),
                                         inst.getResourceType(),
                                         "Update Object Resources",
                                         Constants.ActionType.UPDATE,
                                         map.getDeltaContext().getComment());
            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }

        if (com.networkgps
            .itnav
            .instances
            .Access
            .checkAndGenerateDeploymentProperties(map.getProject().getName(), entities)) {
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    log.warn("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }
    }

    /**
     * Adds the chosenEntities as resources to all of the given entities
     * @param entities string[] of entity URIs to be the referrers
     * @param chosenEntities string[] of entity URIs to be the added resources.
     */
    public void addChosenEntitiesAsResources(final String[] entities, final String[] chosenEntities) throws ResourceException {
        ResourceChangeSet changes = new ResourceChangeSet();
        try {
            final Collection resources = Utility.instanceRefMapper.apply(chosenEntities);
            final Collection resList = Arrays.asList(chosenEntities);
            for (int i = 0; i < entities.length; i++) {
                final String uri = entities[i];
                final InstanceRef ref = Utility.instanceRef(uri);
                map.addResources(ref, resources, true);
                changes.resourcesAdded(uri, resList);
                final Instance inst = map.getInstance(ref);

                ReportAgent.logObjectInfo(uri,
                                         map.getProject().getName(),
                                         map.getDeltaContext().getAuthor(),
                                         inst.getResourceName(),
                                         inst.getResourceType(),
                                         "Update Object Resources",
                                         Constants.ActionType.UPDATE,
                                         map.getDeltaContext().getComment());
            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
        if(com.networkgps
                    .itnav
                    .instances
                    .Access
                    .checkAndGenerateDeploymentProperties(map.getProject().getName(), entities)){
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    log.warn("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }
    }

    /**
     * Removes the chosenEntities as referrers from all of the given entities
     *
     * @param entities       string[] of entity URIs to be the resources
     * @param chosenEntities string[] of entity URIs to be the added referrers.
     */
    public void removeChosenEntitiesAsReferrers(final String[] entities, final String[] chosenEntities) throws ResourceException {
        ResourceChangeSet changes = new ResourceChangeSet();
        try {
            final Collection resources = Utility.instanceRefMapper.apply(entities);
            final Collection resourcesList = Arrays.asList(chosenEntities);
            for (int i = 0; i < chosenEntities.length; i++) {
                final String uri = chosenEntities[i];
                final InstanceRef ref = Utility.instanceRef(uri);
                map.removeResources(ref, resources);
                changes.resourcesRemoved(uri, resourcesList);
                final Instance inst = map.getInstance(ref);

                ReportAgent.logObjectInfo(uri,
                                         map.getProject().getName(),
                                         map.getDeltaContext().getAuthor(),
                                         inst.getResourceName(),
                                         inst.getResourceType(),
                                         "Update Object Resources",
                                         Constants.ActionType.UPDATE,
                                         map.getDeltaContext().getComment());
            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }

        if (com.networkgps
            .itnav
            .instances
            .Access
            .checkAndGenerateDeploymentProperties(map.getProject().getName(), chosenEntities)) {
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    log.warn("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }
    }
    /**
     * Adds the chosenEntities as referrers to all of the given entities
     *
     * @param entities       string[] of entity URIs to be the resources
     * @param chosenEntities string[] of entity URIs to remove as referrers.
     */
    public void addChosenEntitiesAsReferrers(final String[] entities, final String[] chosenEntities) throws ResourceException {
        ResourceChangeSet changes = new ResourceChangeSet();
        try {
            final Collection resources = Utility.instanceRefMapper.apply(entities);
            final List resList = Arrays.asList(entities);
            for (int i = 0; i < chosenEntities.length; i++) {
                final String uri = chosenEntities[i];
                final InstanceRef ref = Utility.instanceRef(uri);
                map.addResources(ref, resources, true);
                changes.resourcesAdded(uri, resList);
                final Instance inst = map.getInstance(ref);

                ReportAgent.logObjectInfo(uri,
                                         map.getProject().getName(),
                                         map.getDeltaContext().getAuthor(),
                                         inst.getResourceName(),
                                         inst.getResourceType(),
                                         "Update Object Resources",
                                         Constants.ActionType.UPDATE,
                                         map.getDeltaContext().getComment());
            }
        } catch (DepoException e) {
            throw new ResourceException(e);
        }
        if(com.networkgps
            .itnav
            .instances
            .Access
            .checkAndGenerateDeploymentProperties(map.getProject().getName(), chosenEntities)){
            if (IntegrationService.isIntegrationEnabled()) {
                CtlIntegration ctl = IntegrationService.instance();
                try {
                    ctl.processResourceChanges(map, changes);
                } catch (CtlIntegrationException e) {
                    log.warn("Unable to process changes for CTL integration: " + e.getMessage(), e);
                }

            }
        }
    }

    /**
     * Perform the query to find dependent Nodes and Packages of the Site input entities.
     * The query logic is as follows:<br>
     * <ol>
     * <li> For each input resource, query for all Deployment dependencies.<br>
     * <li> For each deployment, look for Node referrers, and Package resources.
     * <li> Store the discovered nodes, and packages grouped by the Type of the deployment.
     * <li> Store the results for that input resource.
     * </ol>
     *
     * <p>
     * Return a Map containing the results of the query.  Top level keys and values are:
     *  <ul>
     * <li>"entities":  a Map containing URI to entity Bean mapping.<br>
     * <li>"types": A Map containing type name to type Bean mapping.<br>
     * <li>"result": a Map containing the query results.<br>
     * </ul>
     * </p>
     * <p>
     * <p>
     * The query results map contains the results for each input resource.  Key is the resource URI, and
     * value is another Map.
     *  <ul>
     * <li>"PKG_COUNT": Integer number of package resources found<br>
     * <li>"NODE_COUNT": Integer number of node referrers found<br>
     * <li>"RESULT": result map for the resource.<br>
     * </ul>
     * <p>
     * <p>
     * This result map contains an entry for each Deployment subtype found, keyed by the type name.  The value
     * is a Map containing these keys:
     * <ul>
     * <li>"packages": a List of package URIs
     * <li>"nodes": a List of node URIs.
     * </ul>
     * </p>
     * The "packages" or "nodes" entry may be empty or nonexistent, but one of them will be present.
     *
     * @param instances  a collection of InstanceRefs
     * @return
     * @throws ResourceException
     */
    public Map getSiteSummaryForEntities(final Collection instances) throws ResourceException {
        final HashMap result = new HashMap();
        try {
            final QueryEngine qe = QueryEngineService.forProject(project);
            //for each instance
            final long start = System.currentTimeMillis();
            final HashMap entMap=new HashMap();
            final HashMap typeMap = new HashMap();

            //TODO: Query service should be changed to use SPARQL, reducing this to one query
            for (Iterator i = instances.iterator(); i.hasNext();) {
                final InstanceRef ref = (InstanceRef) i.next();
                //query for the Deployment dependencies.
                final Query baseQuery = QParser.parse("type:<Deployment>\n"
                                                + "depends-on:-<"+ref.getMaprefUri()+">"
                                                );
                final Collection results=qe.processQuery(baseQuery);
                final HashMap depres = new HashMap();
                final HashSet pkgcnt = new HashSet();
                final HashSet nodecnt = new HashSet();

                for (Iterator j = results.iterator(); j.hasNext();) {
                    final Map resmap = (Map) j.next();
                    final String resuri = (String) resmap.get("default");
                    log.debug("found deployment: " + resuri);
                    final Instance res = map.getInstance(Utility.instanceRef(resuri));
                    final Cls type = res.getType();
                    final HashSet noderefs = new HashSet();
                    final HashSet pkgreses = new HashSet();
                    //find Deployment resources (dependencies?)
                    final Collection refs = map.getReferers(res);
                    for (Iterator k = refs.iterator(); k.hasNext();) {
                        final Instance nref = (Instance) k.next();
                        //find all node Referrers for those dependencies
                        if ("Node".equals(nref.getType().getOrderName())) {
                            noderefs.add(nref.getMaprefUri());
                            nodecnt.add(nref.getMaprefUri());
                            if (null == entMap.get(nref.getMaprefUri())) {
                                final com.networkgps.itnav.instances.Bean bean =
                                    com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                      nref,
                                                                                      project,
                                                                                      new com.networkgps.itnav.instances.Bean(),
                                                                                      true);
                                entMap.put(nref.getMaprefUri(), bean);
                            }

                            log.debug("found node: " + nref.getMaprefUri());
                        }
                    }

                    final Collection reses = map.getResources(res);
                    for (Iterator k = reses.iterator(); k.hasNext();) {
                        final Instance nref = (Instance) k.next();
                        //find all node Referrers for those dependencies
                        if ("Package".equals(nref.getType().getOrderName())) {
                            pkgreses.add(nref.getMaprefUri());
                            pkgcnt.add(nref.getMaprefUri());
                            if (null == entMap.get(nref.getMaprefUri())) {
                                final com.networkgps.itnav.instances.Bean bean =
                                    com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                      nref,
                                                                                      project,
                                                                                      new com.networkgps.itnav.instances.Bean(),
                                                                                      true);
                                entMap.put(nref.getMaprefUri(), bean);
                            }

                            log.debug("found pkg: " + nref.getMaprefUri());
                        }
                    }
                    if (noderefs.size() > 0) {
                        if (null == depres.get(type.getName())) {
                            depres.put(type.getName(), new HashMap());
                            if (null == typeMap.get(type.getName())) {
                                final com.networkgps.itnav.classes.Bean tbean = com.networkgps.itnav.classes.Access.getCls(
                                    map, type, project);
                                typeMap.put(type.getName(), tbean);
                            }
                        }
                        final HashMap set = (HashMap) depres.get(type.getName());
                        if(null==set.get("nodes")){
                            set.put("nodes", new HashSet());
                        }
                        final HashSet pset = (HashSet) set.get("nodes");
                        pset.addAll(noderefs);

                        log.debug("dep type: " + type.getName() + " has nodes: " + noderefs.size());
                    }
                    if (pkgreses.size() > 0) {
                        if (null == depres.get(type.getName())) {
                            depres.put(type.getName(), new HashMap());
                            if (null == typeMap.get(type.getName())) {
                                final com.networkgps.itnav.classes.Bean tbean = com.networkgps.itnav.classes.Access.getCls(map, type, project);
                                typeMap.put(type.getName(), tbean);
                            }
                        }
                        final HashMap set = (HashMap) depres.get(type.getName());
                        if(null==set.get("packages")){
                            set.put("packages", new HashSet());
                        }
                        final HashSet pset = (HashSet) set.get("packages");
                        pset.addAll(pkgreses);

                        log.debug("dep type: " + type.getName() + " has packages: " + pkgreses.size());
                    }
                }
                //group nodes by Deployment type
                if(nodecnt.size()>0 || pkgcnt.size()>0){

                    final HashMap instres = new HashMap();
                    instres.put("RESULT", depres);
                    HashMap invert = invertMap(depres, new HashMap());
                    instres.put("RESULT_REVERSE", invert);
                    instres.put("NODE_COUNT", new Integer(nodecnt.size()));
                    instres.put("PKG_COUNT", new Integer(pkgcnt.size()));
                    result.put(ref.getMaprefUri(), instres);
                }
            }
            log.debug("getNodeRefGroupSummaryForEntities time: " + (System.currentTimeMillis() - start) + "ms");
            final HashMap res = new HashMap();
            res.put("entities", entMap);
            res.put("types", typeMap);
            res.put("result", result);
            return res;
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        }

    }

    /**
     * Get the node summary info for a specific site instance.  Returns the same
     * result format as {@link #getSiteSummaryForEntities(java.util.Collection)} but for only
     * one instance and only Node results.
     * @param ref site ref
     * @return
     * @throws ResourceException
     */
    public Map getSiteNodeSummaryForInstance(final InstanceRef ref) throws ResourceException {
        final HashMap result = new HashMap();
        try {
            final QueryEngine qe = QueryEngineService.forProject(project);
            //for each instance
            final long start = System.currentTimeMillis();
            final HashMap entMap = new HashMap();
            final HashMap typeMap = new HashMap();

            //TODO: Query service should be changed to use SPARQL, reducing this to one query
                //query for the Deployment dependencies.
                final Query baseQuery = QParser.parse("type:<Deployment>\n"
                                                + "depends-on:-<" + ref.getMaprefUri() + ">"
                );
                final Collection results = qe.processQuery(baseQuery);
                final HashMap depres = new HashMap();
                final HashSet nodecnt = new HashSet();

                for (Iterator j = results.iterator(); j.hasNext();) {
                    final Map resmap = (Map) j.next();
                    final String resuri = (String) resmap.get("default");
                    log.debug("found deployment: " + resuri);
                    final Instance res = map.getInstance(Utility.instanceRef(resuri));
                    final Cls type = res.getType();
                    final HashSet noderefs = new HashSet();
                    //find Deployment resources (dependencies?)
                    final Collection refs = map.getReferers(res);
                    for (Iterator k = refs.iterator(); k.hasNext();) {
                        final Instance nref = (Instance) k.next();
                        //find all node Referrers for those dependencies
                        if ("Node".equals(nref.getType().getOrderName())) {
                            noderefs.add(nref.getMaprefUri());
                            nodecnt.add(nref.getMaprefUri());
                            if (null == entMap.get(nref.getMaprefUri())) {
                                final com.networkgps.itnav.instances.Bean bean =
                                    com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                      nref,
                                                                                      project,
                                                                                      new com.networkgps.itnav.instances.Bean(),
                                                                                      true);
                                entMap.put(nref.getMaprefUri(), bean);
                            }

                            log.debug("found node: " + nref.getMaprefUri());
                        }
                    }

                    if (noderefs.size() > 0) {
                        if (null == depres.get(type.getName())) {
                            depres.put(type.getName(), new HashMap());
                            if (null == typeMap.get(type.getName())) {
                                final com.networkgps.itnav.classes.Bean tbean = com.networkgps.itnav.classes.Access.getCls(
                                    map, type, project);
                                typeMap.put(type.getName(), tbean);
                            }
                        }
                        final HashMap set = (HashMap) depres.get(type.getName());
                        if (null == set.get("nodes")) {
                            set.put("nodes", new HashSet());
                        }
                        final HashSet pset = (HashSet) set.get("nodes");
                        pset.addAll(noderefs);

                        log.debug("dep type: " + type.getName() + " has nodes: " + noderefs.size());
                    }

                }
                //group nodes by Deployment type
                if (nodecnt.size() > 0 ) {

                    final HashMap instres = new HashMap();
                    instres.put("RESULT", depres);
                    HashMap invert = invertMap(depres, new HashMap());
                    instres.put("RESULT_REVERSE", invert);
                    instres.put("NODE_COUNT", new Integer(nodecnt.size()));
                    result.put(ref.getMaprefUri(), instres);
                }
            log.debug("getNodeRefGroupSummaryForEntities time: " + (System.currentTimeMillis() - start) + "ms");
            final HashMap res = new HashMap();
            res.put("entities", entMap);
            res.put("types", typeMap);
            res.put("result", result);
            return res;
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        }
    }


    /**
     * Get info on dependencies or dependents of a specific type for a specific instance.  Returns the same result format as {@link
     * #getSiteSummaryForEntities(java.util.Collection)} but for only one instance .
     * Will look for all instances of the intermediateType that are dependencies of or dependent on, the target instance.  then it will
     * look for either resources or referrers of those objects that are of the target type.
     * If no intermediateType is specified (null) then only dependencies of the target type are found.
     *
     * @param ref site ref
     * @param children if true, look for dependencies. if false, look for dependents (context direction)
     * @param targetType, type of entities that are targetted
     * @param intermediateType type of intermediate entities
     * @param intermediateChildren if true, then the target entity is a child of the intermediate, otherwise it is a referrer
     * @param directOnly if true, only find immediat child/parent dependencies
     * @return
     *
     * @throws ResourceException
     */
    public Map getRelationSummaryForInstance(final InstanceRef ref,
                                             boolean children,
                                             String targetType,
                                             String intermediateType,
                                             boolean intermediateChildren, final boolean directOnly) throws ResourceException {

        final HashMap result = new HashMap();
        try {
            final QueryEngine qe = QueryEngineService.forProject(project);
            final long start = System.currentTimeMillis();
            final HashMap entMap = new HashMap();
            final HashMap typeMap = new HashMap();

            final Cls targetCls = map.getCls(map.getTypeURI(targetType));

            final HashMap depres = new HashMap();
            final HashSet direct = new HashSet();
            final HashSet nodecnt = new HashSet();

            final Collection types = map.getSubclasses(targetCls);
            types.add(targetCls);
            final QueryFilter filter = Filters.rdfsClassFilter(types);
            final ArrayList filters = new ArrayList();
            filters.add(filter);

            //get immediate children/parents of the targetType

            final Collection directRefs = children
                                    ? map.getResources(ref, filters)
                                    : map.getReferers(ref, filters);
            for (Iterator i = directRefs.iterator(); i.hasNext();) {
                Instance nref = (Instance) i.next();

                direct.add(nref.getMaprefUri());
                nodecnt.add(nref.getMaprefUri());

                cacheEntity(entMap, map, nref, false);

                log.debug("found direct entity: " + nref.getMaprefUri());
            }
            if(!directOnly){
                //TODO: Query service should be changed to use SPARQL, reducing this to one query
                //query for the Deployment dependencies.
                String interTypeUsed = null != intermediateType ? intermediateType : targetType;
                String qstring = "type:<" + interTypeUsed + ">\n"
                                 + "depends-on:" + (children ? "-" : "") + "<" + ref.getMaprefUri() + ">";
                log.debug("query string: " + qstring);
                final Query baseQuery = QParser.parse(qstring);
                final Collection results = qe.processQuery(baseQuery);
                log.debug("found results: " + results.size());
                for (Iterator j = results.iterator(); j.hasNext();) {
                    final Map resmap = (Map) j.next();
                    final String resuri = (String) resmap.get("default");
                    log.debug("found deployment: " + resuri);
                    final Instance res = map.getInstance(Utility.instanceRef(resuri));
                    final Cls type = res.getType();
                    final HashSet noderefs = new HashSet();
                    cacheEntity(entMap, map, res, false);
                    //find Deployment resources (dependencies?)
                    if (null != intermediateType) {
                        final Collection refs = intermediateChildren
                                                ? map.getResources(res, filters)
                                                : map.getReferers(res, filters);
                        for (Iterator k = refs.iterator(); k.hasNext();) {
                            final Instance nref = (Instance) k.next();
                            noderefs.add(nref.getMaprefUri());
                            nodecnt.add(nref.getMaprefUri());

                            cacheEntity(entMap, map, nref, false);

                            log.debug("found entity: " + nref.getMaprefUri());
                        }
                    } else {
                        noderefs.add(res.getMaprefUri());
                        nodecnt.add(res.getMaprefUri());

                        log.debug("found entity: " + res.getMaprefUri());
                    }

                    if (noderefs.size() > 0) {
                        if (null == depres.get(type.getName())) {
                            depres.put(res.getMaprefUri(), new HashSet());
                            if (null == typeMap.get(type.getName())) {
                                final com.networkgps.itnav.classes.Bean tbean = com.networkgps
                                    .itnav
                                    .classes
                                    .Access
                                    .getCls(
                                        map, type, project);
                                typeMap.put(type.getName(), tbean);
                            }
                        }
                        final HashSet pset = (HashSet) depres.get(res.getMaprefUri());
                        pset.addAll(noderefs);

                        log.debug("dep type: " + type.getName() + " has nodes: " + noderefs.size());
                    }

                }
            }
            //group nodes by Deployment type
            if (nodecnt.size() > 0) {
                final HashMap instres = new HashMap();
                instres.put("DIRECT", direct);
                instres.put("RESULT", depres);
                //make inverse map
                final HashMap invert = new HashMap();
                invertMap(depres, invert);
                for (Iterator i = direct.iterator(); i.hasNext();) {
                    String s = (String) i.next();
                    if (null == invert.get(s)) {
                        invert.put(s, new HashSet());
                    }
                }
                instres.put("RESULT_REVERSE", invert);
                instres.put("COUNT", new Integer(nodecnt.size()));
                result.put(ref.getMaprefUri(), instres);
            }
            log.debug("getNodeRefGroupSummaryForEntities time: " + (System.currentTimeMillis() - start) + "ms");
            final HashMap res = new HashMap();
            res.put("entities", entMap);
            res.put("types", typeMap);
            res.put("result", result);
            return res;
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Take a map of String-&gt;Set&lt;String&gt; and reverse it, using
     * the values of the Set as the keys, and for each new key using the original key as entries in
     * a Set used as the value.
     * @param depres map of String -&gt; Set&lt;String&gt;
     * @param invertMap
     * @return map of String -&gt; Set&lt;String&gt;
     */
    private HashMap invertMap(final HashMap depres, final HashMap invertMap) {
        for (Iterator i = depres.keySet().iterator(); i.hasNext();) {
            final String type = (String) i.next();
            final Set refs = (Set) depres.get(type);
            for (Iterator j = refs.iterator(); j.hasNext();) {
                final String uri = (String) j.next();
                if(null== invertMap.get(uri)) {
                    invertMap.put(uri, new HashSet());
                }
                final HashSet vals = (HashSet) invertMap.get(uri);
                vals.add(type);
            }
        }
        return invertMap;
    }


    /**
     * Get the package summary info for a specific site instance.  Returns the same
     * result format as {@link #getSiteSummaryForEntities(java.util.Collection)} but for only
     * one instance and only package results.
     * @param ref site ref
     * @return
     * @throws ResourceException
     */
    public Map getSitePackageSummaryForInstance(final InstanceRef ref) throws ResourceException {
        final HashMap result = new HashMap();
        try {
            final QueryEngine qe = QueryEngineService.forProject(project);
            //for each instance
            final long start = System.currentTimeMillis();
            final HashMap entMap = new HashMap();
            final HashMap typeMap = new HashMap();

            //TODO: Query service should be changed to use SPARQL, reducing this to one query
            //query for the Deployment dependencies.
            final Query baseQuery = QParser.parse("type:<Deployment>\n"
                                            + "depends-on:-<" + ref.getMaprefUri() + ">"
            );
            final Collection results = qe.processQuery(baseQuery);
            final HashMap depres = new HashMap();
            final HashSet pkgcnt = new HashSet();

            for (Iterator j = results.iterator(); j.hasNext();) {
                final Map resmap = (Map) j.next();
                final String resuri = (String) resmap.get("default");
                log.debug("found deployment: " + resuri);
                final Instance res = map.getInstance(Utility.instanceRef(resuri));
                final Cls type = res.getType();
                final HashSet pkgreses = new HashSet();
                //find Deployment resources (dependencies?)


                final Collection reses = map.getResources(res);
                for (Iterator k = reses.iterator(); k.hasNext();) {
                    final Instance nref = (Instance) k.next();
                    //find all node Referrers for those dependencies
                    if ("Package".equals(nref.getType().getOrderName())) {
                        pkgreses.add(nref.getMaprefUri());
                        pkgcnt.add(nref.getMaprefUri());
                        if (null == entMap.get(nref.getMaprefUri())) {
                            final com.networkgps.itnav.instances.Bean bean =
                                com.networkgps.itnav.instances.Access.getInstance(map,
                                                                                  nref,
                                                                                  project,
                                                                                  new com.networkgps.itnav.instances.Bean(),
                                                                                  true);
                            entMap.put(nref.getMaprefUri(), bean);
                        }

                        log.debug("found pkg: " + nref.getMaprefUri());
                    }
                }

                if (pkgreses.size() > 0) {
                    if (null == depres.get(type.getName())) {
                        depres.put(type.getName(), new HashMap());
                        if (null == typeMap.get(type.getName())) {
                            final com.networkgps.itnav.classes.Bean tbean = com.networkgps
                                .itnav
                                .classes
                                .Access
                                .getCls(map, type, project);
                            typeMap.put(type.getName(), tbean);
                        }
                    }
                    final HashMap set = (HashMap) depres.get(type.getName());
                    if (null == set.get("packages")) {
                        set.put("packages", new HashSet());
                    }
                    final HashSet pset = (HashSet) set.get("packages");
                    pset.addAll(pkgreses);

                    log.debug("dep type: " + type.getName() + " has packages: " + pkgreses.size());
                }
            }
            //group nodes by Deployment type
            if (pkgcnt.size() > 0) {

                final HashMap instres = new HashMap();
                instres.put("RESULT", depres);
                HashMap invert = invertMap(depres, new HashMap());
                instres.put("RESULT_REVERSE", invert);
                instres.put("PKG_COUNT", new Integer(pkgcnt.size()));
                result.put(ref.getMaprefUri(), instres);
            }
            log.debug("getNodeRefGroupSummaryForEntities time: " + (System.currentTimeMillis() - start) + "ms");
            final HashMap res = new HashMap();
            res.put("entities", entMap);
            res.put("types", typeMap);
            res.put("result", result);
            return res;
        } catch (DepoException e) {
            throw new ResourceException(e);
        } catch (QParser.ParserException e) {
            throw new ResourceException(e);
        } catch (QueryService.InvalidQueryException e) {
            throw new ResourceException(e);
        }
    }

    /**
     * Generate statistical summary data about nodes
     * @return
     */
    public Map getNodesSummaryData(Bean input) throws ResourceException, DepoException {
        return getSummaryDataForType(input, "Node");
    }
    /**
     * Generate statistical summary data about nodes
     * @return
     */
    public Map getPackagesSummaryData(Bean input) throws ResourceException, DepoException {
        return getSummaryDataForType(input, "Package");
    }

    /**
     * Returns a map of statistical summary data for existing entities of the given type
     * @param input
     * @param type
     * @return
     * @throws ResourceException
     * @throws DepoException
     */
    public Map getSummaryDataForType(Bean input,String type) throws ResourceException, DepoException {

        HashMap data = new HashMap();
        //summary node data:
        //
        final HashSet alluris = new HashSet();
        HashMap type2orders = new HashMap();
        final ExtMap map = MetadataFacility.instance().getProject(project);
        Cls entCls = map.getCls(map.getTypeURI(type));
        Collection inst = map.getInstances(entCls);
        HashMap instMap = new HashMap();
        for (Iterator i = inst.iterator(); i.hasNext();) {
            Instance entInst = (Instance) i.next();
            alluris.add(entInst.getMaprefUri());
            instMap.put(entInst.getMaprefUri(), entInst);
        }
        data.put("totalCount", Integer.valueOf(inst.size()));

        //disabled//
//        configureSummaryLogs(input, alluris, 5, 0);
        //disabled//
        
        if (null == input.getEntityMap()) {
            input.setEntityMap(new HashMap());
        }
        final Map entcache = input.getEntityMap();
        HashSet updated = new HashSet();
        int created=0;
        int removed=0;
        if(null!=input.getSummaryLogs()){
            for (Iterator i = input.getSummaryLogs().iterator(); i.hasNext();) {
                Map log = (Map) i.next();
                if(null== log.get(Constants.LUC_MAPREF_FIELD)){
                    continue;
                }
                if ("update".equals(log.get(Constants.LUC_ACTION_TYPE_FIELD))) {
                    String uri = (String) log.get(Constants.LUC_MAPREF_FIELD);
                    updated.add(uri);
                    Instance in = (Instance) instMap.get(uri);
                    cacheEntity(entcache, map, in, false);
                }
                if ("create".equals(log.get(Constants.LUC_ACTION_TYPE_FIELD))) {
                    created++;
                    String uri = (String) log.get(Constants.LUC_MAPREF_FIELD);
                    Instance in = (Instance) instMap.get(uri);
                    cacheEntity(entcache, map, in, false);
                }
                if ("remove".equals(log.get(Constants.LUC_ACTION_TYPE_FIELD))) {
                    removed++;
                    String uri = (String) log.get(Constants.LUC_MAPREF_FIELD);
                    updated.add(uri);
                    Instance in = (Instance) instMap.get(uri);
                    cacheEntity(entcache, map, in, false);
                }
            }
        }
        data.put("updatedCount", Integer.valueOf(updated.size()));
        data.put("createdCount", Integer.valueOf(created));
        data.put("removedCount", Integer.valueOf(removed));

        input.setSummaryData(data);

        final Collection suments = Mapper.map(new Mapper() {

            public Object map(final Object a) {
                return entcache.get(a);
            }
        }, alluris);
        input.setSummaryEntities(com.networkgps.itnav.instances.Access.sortedBeanList(suments));
        
        return data;
    }

    /**
     * Gets the logs for the specified entities, and sets the summaryLogs and summaryLogsMap properties of the input bean
     * @param input bean
     * @param allents collection of URIs for entities to query about
     * @param count number of entries to get
     * @param page page number
     * @throws ResourceException
     */
    private void configureSummaryLogs(Bean input, Collection allents, final int count, final int page) throws ResourceException {
        try {
            Collection logs = reportAccess.getObjectLogs(allents, count, page);
            input.setSummaryLogs(logs);
            final HashMap logsMap = reportAccess.summarizeLogsByEntity(logs);
            input.setSummaryLogsMap(logsMap);

        } catch (IOException e) {
            throw new ResourceException(e);
        } catch (ReportsQueryException e) {
            throw new ResourceException(e);
        }
    }
}
